package com.supermartijn642.rechiseled.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.supermartijn642.core.util.Pair;
import com.supermartijn642.rechiseled.Rechiseled;
import net.minecraft.Util;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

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
 * Creates the exposed, weathered and oxidized copper textures by mapping the colors of the copper textures to the colors of vanilla's cut copper stages.
 */
public class RechiseledCopperTextureProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

    private static final String SEED = "642";
    private static final String[] TEXTURES = {"bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth"};
    private static final String[] STAGES = {"exposed", "weathered", "oxidized"};
    // Chance per pixel to move one color rank up or down
    private static final double SHIFT_CHANCE = 0.12;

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

        // Get the palettes of vanilla's cut copper stages
        Palette[] stagePalettes = new Palette[STAGES.length];
        for(int i = 0; i < STAGES.length; i++)
            stagePalettes[i] = createPalette(this.loadTexture(ResourceLocation.withDefaultNamespace("block/" + STAGES[i] + "_cut_copper")).left());

        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            Pair<BufferedImage,JsonObject> source = this.loadTexture(Rechiseled.identifier("block/" + name));
            BufferedImage[] images = convert(source.left(), name, stagePalettes);
            for(int i = 0; i < STAGES.length; i++){
                String outputLocation = "block/" + STAGES[i] + "_" + name;
                this.existingFileHelper.trackGenerated(Rechiseled.identifier(outputLocation), PackType.CLIENT_RESOURCES, ".png", "textures");
                tasks.add(saveTexture(cache, images[i], path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png")));
                if(source.right() != null)
                    tasks.add(DataProvider.saveStable(cache, source.right(), path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static BufferedImage[] convert(BufferedImage image, String name, Palette[] stagePalettes){
        Palette source = createPalette(image);
        Map<Integer,Integer> rankOf = new HashMap<>();
        for(int i = 0; i < source.colors.length; i++)
            rankOf.put(source.colors[i], i);
        double[] sourcePositions = quantilePositions(source.counts);

        BufferedImage[] result = new BufferedImage[STAGES.length];
        for(int stage = 0; stage < STAGES.length; stage++){
            // Map each color rank to the color at the same pixel quantile of the stage's palette
            Palette palette = stagePalettes[stage];
            double[] palettePositions = quantilePositions(palette.counts);
            int[] table = new int[source.colors.length];
            for(int i = 0; i < table.length; i++)
                table[i] = quantileColor(palette.colors, palettePositions, sourcePositions[i]);

            Random random = new Random((SEED + ":" + name + ":" + STAGES[stage]).hashCode());
            BufferedImage output = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for(int y = 0; y < image.getHeight(); y++){
                for(int x = 0; x < image.getWidth(); x++){
                    int argb = image.getRGB(x, y);
                    int alpha = argb >>> 24;
                    if(alpha == 0){
                        output.setRGB(x, y, argb);
                        continue;
                    }
                    int rank = rankOf.get(argb & 0xffffff);
                    // Draw for every pixel so the stream does not depend on the data
                    double roll = random.nextDouble();
                    if(roll < SHIFT_CHANCE && source.colors.length > 1)
                        rank = Math.max(0, Math.min(source.colors.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                    output.setRGB(x, y, (alpha << 24) | table[rank]);
                }
            }
            result[stage] = output;
        }
        return result;
    }

    private static Palette createPalette(BufferedImage image){
        Map<Integer,Integer> counts = new HashMap<>();
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                if((argb >>> 24) > 0)
                    counts.merge(argb & 0xffffff, 1, Integer::sum);
            }
        }
        // Darkest color first
        List<Integer> colors = new ArrayList<>(counts.keySet());
        colors.sort(Comparator.comparingDouble(RechiseledCopperTextureProvider::luminance).thenComparingInt(color -> color));
        int[] colorArray = new int[colors.size()], countArray = new int[colors.size()];
        for(int i = 0; i < colorArray.length; i++){
            colorArray[i] = colors.get(i);
            countArray[i] = counts.get(colors.get(i));
        }
        return new Palette(colorArray, countArray);
    }

    private static double luminance(int color){
        return 0.299 * (color >> 16 & 255) + 0.587 * (color >> 8 & 255) + 0.114 * (color & 255);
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

    private static int quantileColor(int[] palette, double[] positions, double t){
        if(t <= positions[0])
            return palette[0];
        for(int i = 1; i < palette.length; i++){
            if(t <= positions[i]){
                double f = (t - positions[i - 1]) / (positions[i] - positions[i - 1]);
                int color = 0;
                for(int shift = 16; shift >= 0; shift -= 8){
                    int channel = (int)Math.round((palette[i - 1] >> shift & 255) * (1 - f) + (palette[i] >> shift & 255) * f);
                    color |= channel << shift;
                }
                return color;
            }
        }
        return palette[palette.length - 1];
    }

    private Pair<BufferedImage,JsonObject> loadTexture(ResourceLocation location){
        if(!this.existingFileHelper.exists(location, PackType.CLIENT_RESOURCES, ".png", "textures"))
            throw new IllegalStateException("Could not find existing texture: " + location);

        // Get the metadata
        JsonObject metadata = null;
        if(this.existingFileHelper.exists(location, PackType.CLIENT_RESOURCES, ".png.mcmeta", "textures")){
            try(BufferedReader reader = this.existingFileHelper.getResource(location, PackType.CLIENT_RESOURCES, ".png.mcmeta", "textures").openAsReader()){
                metadata = GSON.fromJson(reader, JsonObject.class);
            }catch(Exception e){
                throw new RuntimeException("Encountered an exception when trying to load texture metadata: " + location, e);
            }
        }

        // Get the texture
        BufferedImage image;
        try(InputStream stream = this.existingFileHelper.getResource(location, PackType.CLIENT_RESOURCES, ".png", "textures").open()){
            image = ImageIO.read(stream);
        }catch(Exception e){
            throw new RuntimeException("Encountered an exception when trying to load texture: " + location, e);
        }

        // Convert image to ARGB
        if(image.getType() != BufferedImage.TYPE_INT_ARGB){
            BufferedImage newImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = newImage.createGraphics();
            graphics.drawImage(image, 0, 0, null);
            graphics.dispose();
            image = newImage;
        }

        return Pair.of(image, metadata);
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
                LOGGER.error("Failed to save texture to '" + path + "'!", e);
            }
        }, Util.backgroundExecutor());
    }

    private record Palette(int[] colors, int[] counts) {
    }
}
