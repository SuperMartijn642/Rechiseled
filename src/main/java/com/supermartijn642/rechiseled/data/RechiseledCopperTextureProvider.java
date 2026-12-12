package com.supermartijn642.rechiseled.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.texture.TextureMappingTool;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.Util;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Generates the exposed, weathered, and oxidized versions of the copper block textures,
 * by mapping the colors of the original textures onto the colors of the matching vanilla cut copper textures.
 */
public class RechiseledCopperTextureProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

    private static final String SEED = "642";
    private static final List<String> TEXTURES = List.of("bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth");
    private static final List<String> STAGES = List.of("exposed", "weathered", "oxidized");
    private static final double SHIFT_CHANCE = 0.12;

    private final FabricDataOutput generator;

    public RechiseledCopperTextureProvider(FabricDataOutput generator){
        this.generator = generator;
    }

    @Override
    public String getName(){
        return "Chiseled Copper Textures: " + Rechiseled.MODID;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache){
        // Load the palettes of the vanilla stages
        Map<String,BufferedImage> palettes = new HashMap<>();
        for(String stage : STAGES)
            palettes.put(stage, loadTexture(ResourceLocation.withDefaultNamespace("block/" + stage + "_cut_copper")));

        List<CompletableFuture<?>> tasks = new ArrayList<>();
        Path path = this.generator.getOutputFolder();
        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            ResourceLocation source = Rechiseled.identifier("block/" + name);
            BufferedImage image = loadTexture(source);
            JsonObject metadata = loadMetadata(source);
            for(String stage : STAGES){
                BufferedImage result = convert(image, name, stage, palettes.get(stage));
                String outputName = stage + "_" + name;
                tasks.add(saveTexture(cache, result, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputName + ".png")));
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputName + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static BufferedImage convert(BufferedImage source, String name, String stage, BufferedImage paletteImage){
        int[] colors = rankedColors(source);
        int[] counts = rankedCounts(source, colors);
        Map<Integer,Integer> rankOf = new HashMap<>();
        for(int i = 0; i < colors.length; i++)
            rankOf.put(colors[i], i);

        // Map every color of the source to the color of the vanilla palette at the same quantile
        int[] paletteColors = rankedColors(paletteImage);
        double[] paletteQuantiles = quantiles(rankedCounts(paletteImage, paletteColors));
        double[] sourceQuantiles = quantiles(counts);
        int[] table = new int[colors.length];
        for(int i = 0; i < table.length; i++)
            table[i] = quantileColor(paletteColors, paletteQuantiles, sourceQuantiles[i]);

        Random random = new Random((SEED + ":" + name + ":" + stage + ":a").hashCode());
        BufferedImage result = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for(int y = 0; y < source.getHeight(); y++){
            for(int x = 0; x < source.getWidth(); x++){
                int argb = source.getRGB(x, y);
                int alpha = argb >>> 24;
                if(alpha == 0){
                    result.setRGB(x, y, argb);
                    continue;
                }
                int rank = rankOf.get(argb & 0xffffff);
                // Draw for every pixel, such that the stream does not depend on the data
                double roll = random.nextDouble();
                if(roll < SHIFT_CHANCE && colors.length > 1)
                    rank = Math.max(0, Math.min(colors.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                result.setRGB(x, y, alpha << 24 | table[rank]);
            }
        }
        return result;
    }

    private static double luminance(int color){
        return 0.299 * (color >> 16 & 0xff) + 0.587 * (color >> 8 & 0xff) + 0.114 * (color & 0xff);
    }

    /**
     * Finds the distinct opaque colors, darkest first.
     */
    private static int[] rankedColors(BufferedImage image){
        Set<Integer> colors = new HashSet<>();
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                if(argb >>> 24 > 0)
                    colors.add(argb & 0xffffff);
            }
        }
        List<Integer> sorted = new ArrayList<>(colors);
        sorted.sort(Comparator.<Integer>comparingDouble(RechiseledCopperTextureProvider::luminance).thenComparingInt(color -> color));
        int[] result = new int[sorted.size()];
        for(int i = 0; i < result.length; i++)
            result[i] = sorted.get(i);
        return result;
    }

    private static int[] rankedCounts(BufferedImage image, int[] colors){
        Map<Integer,Integer> counts = new HashMap<>();
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                if(argb >>> 24 > 0)
                    counts.merge(argb & 0xffffff, 1, Integer::sum);
            }
        }
        int[] result = new int[colors.length];
        for(int i = 0; i < result.length; i++)
            result[i] = counts.get(colors[i]);
        return result;
    }

    private static double[] quantiles(int[] counts){
        double total = 0;
        for(int count : counts)
            total += count;
        double[] result = new double[counts.length];
        double before = 0;
        for(int i = 0; i < counts.length; i++){
            result[i] = (before + counts[i] / 2d) / total;
            before += counts[i];
        }
        return result;
    }

    private static int quantileColor(int[] palette, double[] quantiles, double t){
        if(t <= quantiles[0])
            return palette[0];
        for(int i = 1; i < palette.length; i++){
            if(t <= quantiles[i])
                return mix(palette[i - 1], palette[i], (t - quantiles[i - 1]) / (quantiles[i] - quantiles[i - 1]));
        }
        return palette[palette.length - 1];
    }

    private static int mix(int first, int second, double factor){
        int result = 0;
        for(int shift = 0; shift <= 16; shift += 8)
            result |= (int)Math.round((first >> shift & 0xff) * (1 - factor) + (second >> shift & 0xff) * factor) << shift;
        return result;
    }

    private static BufferedImage loadTexture(ResourceLocation location){
        ResourceLocation fullLocation = location.withPath("textures/" + location.getPath() + ".png");
        if(!TextureMappingTool.exists(fullLocation))
            throw new IllegalStateException("Could not find existing texture: " + location);

        BufferedImage image;
        try(InputStream stream = TextureMappingTool.getResource(fullLocation).open()){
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

    private static JsonObject loadMetadata(ResourceLocation location){
        ResourceLocation metadataLocation = location.withPath("textures/" + location.getPath() + ".png.mcmeta");
        if(!TextureMappingTool.exists(metadataLocation))
            return null;

        try(BufferedReader reader = TextureMappingTool.getResource(metadataLocation).openAsReader()){
            return GSON.fromJson(reader, JsonObject.class);
        }catch(Exception e){
            throw new RuntimeException("Encountered an exception when trying to load texture metadata: " + metadataLocation, e);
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
                Rechiseled.LOGGER.error("Failed to save texture to '" + path + "'!", e);
            }
        }, Util.backgroundExecutor());
    }
}
