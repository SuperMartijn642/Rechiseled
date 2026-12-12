package com.supermartijn642.rechiseled.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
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

public class RechiseledCopperTextureProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();
    private static final long SEED = 642;
    private static final double SHIFT_CHANCE = 0.12;
    private static final String[] TEXTURES = {"bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth"};
    private static final String[] STAGES = {"exposed", "weathered", "oxidized"};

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
        List<List<Integer>> palettes = new ArrayList<>();
        List<List<Integer>> paletteCounts = new ArrayList<>();
        for(String stage : STAGES){
            BufferedImage palette = this.loadTexture(ResourceLocation.withDefaultNamespace("block/" + stage + "_cut_copper"));
            List<Integer> colors = rankedColors(palette);
            palettes.add(colors);
            paletteCounts.add(colorCounts(palette, colors));
        }

        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            ResourceLocation source = Rechiseled.identifier("block/" + name);
            BufferedImage image = this.loadTexture(source);
            JsonObject metadata = this.loadMetadata(source);

            List<Integer> colors = rankedColors(image);
            List<Integer> counts = colorCounts(image, colors);
            Map<Integer,Integer> rankOf = new HashMap<>();
            for(int i = 0; i < colors.size(); i++)
                rankOf.put(colors.get(i), i);
            double[] positions = quantilePositions(counts);

            for(int stage = 0; stage < STAGES.length; stage++){
                // Map every color to the color in the vanilla palette at the same quantile
                int[] table = new int[colors.size()];
                double[] palettePositions = quantilePositions(paletteCounts.get(stage));
                for(int i = 0; i < table.length; i++)
                    table[i] = quantileColor(palettes.get(stage), palettePositions, positions[i]);

                // Map the pixels, randomly shifting some to a neighbouring color
                Random random = new Random((SEED + ":" + name + ":" + STAGES[stage] + ":a").hashCode());
                BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
                for(int y = 0; y < image.getHeight(); y++){
                    for(int x = 0; x < image.getWidth(); x++){
                        int argb = image.getRGB(x, y);
                        int alpha = argb >>> 24;
                        if(alpha == 0){
                            result.setRGB(x, y, argb);
                            continue;
                        }
                        int rank = rankOf.get(argb & 0xFFFFFF);
                        // Drawn for every pixel so the stream does not depend on the data
                        double roll = random.nextDouble();
                        if(roll < SHIFT_CHANCE && colors.size() > 1)
                            rank = Math.max(0, Math.min(colors.size() - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                        result.setRGB(x, y, (alpha << 24) | table[rank]);
                    }
                }

                String outputLocation = "block/" + STAGES[stage] + "_" + name;
                this.existingFileHelper.trackGenerated(Rechiseled.identifier(outputLocation), PackType.CLIENT_RESOURCES, ".png", "textures");
                tasks.add(saveTexture(cache, result, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png")));
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static double luminance(int color){
        return 0.299 * (color >> 16 & 0xFF) + 0.587 * (color >> 8 & 0xFF) + 0.114 * (color & 0xFF);
    }

    // Distinct opaque colors, darkest first
    private static List<Integer> rankedColors(BufferedImage image){
        Set<Integer> colors = new HashSet<>();
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                if(argb >>> 24 > 0)
                    colors.add(argb & 0xFFFFFF);
            }
        }
        List<Integer> sorted = new ArrayList<>(colors);
        sorted.sort(Comparator.<Integer>comparingDouble(RechiseledCopperTextureProvider::luminance).thenComparingInt(color -> color));
        return sorted;
    }

    private static List<Integer> colorCounts(BufferedImage image, List<Integer> colors){
        Map<Integer,Integer> counts = new HashMap<>();
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                if(argb >>> 24 > 0)
                    counts.merge(argb & 0xFFFFFF, 1, Integer::sum);
            }
        }
        List<Integer> result = new ArrayList<>();
        for(int color : colors)
            result.add(counts.get(color));
        return result;
    }

    private static double[] quantilePositions(List<Integer> counts){
        double total = 0;
        for(int count : counts)
            total += count;
        double[] positions = new double[counts.size()];
        int before = 0;
        for(int i = 0; i < positions.length; i++){
            positions[i] = (before + counts.get(i) / 2.0) / total;
            before += counts.get(i);
        }
        return positions;
    }

    private static int quantileColor(List<Integer> palette, double[] positions, double t){
        if(t <= positions[0])
            return palette.get(0);
        for(int i = 1; i < palette.size(); i++){
            if(t <= positions[i]){
                double f = (t - positions[i - 1]) / (positions[i] - positions[i - 1]);
                int color = 0;
                for(int shift = 16; shift >= 0; shift -= 8){
                    double from = palette.get(i - 1) >> shift & 0xFF;
                    double to = palette.get(i) >> shift & 0xFF;
                    color |= (int)Math.round(from * (1 - f) + to * f) << shift;
                }
                return color;
            }
        }
        return palette.get(palette.size() - 1);
    }

    private BufferedImage loadTexture(ResourceLocation location){
        if(!this.existingFileHelper.exists(location, PackType.CLIENT_RESOURCES, ".png", "textures"))
            throw new IllegalStateException("Could not find existing texture: " + location);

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
        return image;
    }

    private JsonObject loadMetadata(ResourceLocation location){
        if(!this.existingFileHelper.exists(location, PackType.CLIENT_RESOURCES, ".png.mcmeta", "textures"))
            return null;
        try(BufferedReader reader = this.existingFileHelper.getResource(location, PackType.CLIENT_RESOURCES, ".png.mcmeta", "textures").openAsReader()){
            return GSON.fromJson(reader, JsonObject.class);
        }catch(Exception e){
            throw new RuntimeException("Encountered an exception when trying to load texture metadata: " + location, e);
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
                LOGGER.error("Couldn't save texture to {}", path, e);
            }
        }, Util.backgroundExecutor());
    }
}
