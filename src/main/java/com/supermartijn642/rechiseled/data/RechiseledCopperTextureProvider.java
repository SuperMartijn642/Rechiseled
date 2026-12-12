package com.supermartijn642.rechiseled.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.supermartijn642.rechiseled.Rechiseled;
import net.minecraft.Util;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.common.data.ExistingFileHelper;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Generates the exposed, weathered, and oxidized versions of the copper block textures by mapping the colors of the
 * original textures onto the palettes of vanilla's cut copper stages.
 */
public class RechiseledCopperTextureProvider implements DataProvider {

    private static final Gson GSON = new Gson();
    private static final int SEED = 642;
    private static final double SHIFT_CHANCE = 0.12;
    private static final List<String> TEXTURES = List.of("bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth");
    private static final List<String> STAGES = List.of("exposed", "weathered", "oxidized");

    private final DataGenerator generator;
    private final ExistingFileHelper existingFileHelper;

    public RechiseledCopperTextureProvider(DataGenerator generator, ExistingFileHelper existingFileHelper){
        this.generator = generator;
        this.existingFileHelper = existingFileHelper;
    }

    @Override
    public String getName(){
        return "Copper Textures: " + Rechiseled.MODID;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache){
        List<CompletableFuture<?>> tasks = new ArrayList<>();
        Path path = this.generator.getPackOutput().getOutputFolder();

        // Load the palettes of the vanilla stages
        Map<String,Palette> palettes = new HashMap<>();
        for(String stage : STAGES)
            palettes.put(stage, createPalette(this.loadTexture(ResourceLocation.withDefaultNamespace("block/" + stage + "_cut_copper"))));

        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            ResourceLocation location = Rechiseled.identifier("block/" + name);
            BufferedImage source = this.loadTexture(location);
            JsonObject metadata = this.loadMetadata(location);

            Palette sourcePalette = createPalette(source);
            Map<Integer,Integer> ranks = new HashMap<>();
            for(int i = 0; i < sourcePalette.colors().length; i++)
                ranks.put(sourcePalette.colors()[i], i);
            double[] sourcePositions = quantilePositions(sourcePalette.counts());

            for(String stage : STAGES){
                int[] table = createRankTable(sourcePositions, palettes.get(stage));
                Random random = new Random((SEED + ":" + name + ":" + stage + ":a").hashCode());
                BufferedImage image = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
                for(int y = 0; y < source.getHeight(); y++){
                    for(int x = 0; x < source.getWidth(); x++){
                        int argb = source.getRGB(x, y);
                        int alpha = argb >>> 24;
                        if(alpha == 0){
                            image.setRGB(x, y, argb);
                            continue;
                        }

                        int rank = ranks.get(argb & 0xffffff);
                        // Drawn for every pixel so the stream does not depend on the data
                        double roll = random.nextDouble();
                        if(roll < SHIFT_CHANCE && sourcePalette.colors().length > 1)
                            rank = Math.max(0, Math.min(sourcePalette.colors().length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                        image.setRGB(x, y, alpha << 24 | table[rank]);
                    }
                }

                String outputLocation = stage + "_" + name;
                this.existingFileHelper.trackGenerated(Rechiseled.identifier("block/" + outputLocation), PackType.CLIENT_RESOURCES, ".png", "textures");
                tasks.add(saveTexture(cache, image, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputLocation + ".png")));
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputLocation + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private BufferedImage loadTexture(ResourceLocation location){
        if(!this.existingFileHelper.exists(location, PackType.CLIENT_RESOURCES, ".png", "textures"))
            throw new IllegalStateException("Could not find existing texture '" + location + "'!");

        BufferedImage image;
        try(InputStream stream = this.existingFileHelper.getResource(location, PackType.CLIENT_RESOURCES, ".png", "textures").open()){
            image = ImageIO.read(stream);
        }catch(Exception e){
            throw new RuntimeException("Encountered an exception when trying to load texture '" + location + "'!", e);
        }

        // Convert image to ARGB
        if(image.getType() != BufferedImage.TYPE_INT_ARGB){
            BufferedImage newImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = newImage.createGraphics();
            graphics.drawImage(image, 0, 0, null);
            graphics.dispose();
            image = newImage;
        }
        return image;
    }

    private JsonObject loadMetadata(ResourceLocation location){
        if(!this.existingFileHelper.exists(location, PackType.CLIENT_RESOURCES, ".png.mcmeta", "textures"))
            return null;

        try(BufferedReader reader = this.existingFileHelper.getResource(location, PackType.CLIENT_RESOURCES, ".png.mcmeta", "textures").openAsReader()){
            return GSON.fromJson(reader, JsonObject.class);
        }catch(Exception e){
            throw new RuntimeException("Encountered an exception when trying to load texture metadata '" + location + "'!", e);
        }
    }

    @SuppressWarnings("UnstableApiUsage")
    private static CompletableFuture<?> saveTexture(CachedOutput cache, BufferedImage image, Path path){
        return CompletableFuture.runAsync(() -> {
            try{
                ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
                HashingOutputStream hashingStream = new HashingOutputStream(Hashing.sha1(), byteStream);
                ImageIO.write(image, "png", hashingStream);
                cache.writeIfNeeded(path, byteStream.toByteArray(), hashingStream.hash());
            }catch(IOException e){
                LOGGER.error("Failed to save texture to '{}'!", path, e);
            }
        }, Util.backgroundExecutor());
    }

    private static double luminance(int color){
        return 0.299 * (color >> 16 & 0xff) + 0.587 * (color >> 8 & 0xff) + 0.114 * (color & 0xff);
    }

    /**
     * Collects the distinct opaque colors of the image, darkest first, together with their pixel counts.
     */
    private static Palette createPalette(BufferedImage image){
        Map<Integer,Integer> counts = new HashMap<>();
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                if(argb >>> 24 > 0)
                    counts.merge(argb & 0xffffff, 1, Integer::sum);
            }
        }

        List<Integer> sorted = new ArrayList<>(counts.keySet());
        sorted.sort(Comparator.<Integer>comparingDouble(RechiseledCopperTextureProvider::luminance).thenComparingInt(color -> color));
        int[] colors = new int[sorted.size()];
        int[] colorCounts = new int[sorted.size()];
        for(int i = 0; i < colors.length; i++){
            colors[i] = sorted.get(i);
            colorCounts[i] = counts.get(colors[i]);
        }
        return new Palette(colors, colorCounts);
    }

    private static double[] quantilePositions(int[] counts){
        double total = 0;
        for(int count : counts)
            total += count;
        double[] positions = new double[counts.length];
        int before = 0;
        for(int i = 0; i < counts.length; i++){
            positions[i] = (before + counts[i] / 2d) / total;
            before += counts[i];
        }
        return positions;
    }

    /**
     * Maps every source color to the palette color at the same share of pixels.
     */
    private static int[] createRankTable(double[] sourcePositions, Palette palette){
        double[] palettePositions = quantilePositions(palette.counts());
        int[] table = new int[sourcePositions.length];
        for(int i = 0; i < table.length; i++)
            table[i] = quantileColor(palette.colors(), palettePositions, sourcePositions[i]);
        return table;
    }

    private static int quantileColor(int[] palette, double[] positions, double t){
        if(t <= positions[0])
            return palette[0];
        for(int i = 1; i < palette.length; i++){
            if(t <= positions[i]){
                double f = (t - positions[i - 1]) / (positions[i] - positions[i - 1]);
                int color = 0;
                for(int shift = 16; shift >= 0; shift -= 8){
                    int from = palette[i - 1] >> shift & 0xff;
                    int to = palette[i] >> shift & 0xff;
                    color |= (int)Math.round(from * (1 - f) + to * f) << shift;
                }
                return color;
            }
        }
        return palette[palette.length - 1];
    }

    private record Palette(int[] colors, int[] counts) {
    }
}
