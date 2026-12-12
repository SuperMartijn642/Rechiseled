package com.supermartijn642.rechiseled.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.texture.TextureMappingTool;
import net.minecraft.Util;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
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
import java.util.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class RechiseledCopperTextureProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

    private static final String SEED = "642";
    private static final String[] TEXTURES = {"bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth"};
    private static final String[] STAGES = {"exposed", "weathered", "oxidized"};
    // Chance per pixel to move one color rank up or down
    private static final double SHIFT_CHANCE = 0.12;

    private final DataGenerator generator;

    public RechiseledCopperTextureProvider(DataGenerator generator){
        this.generator = generator;
    }

    @Override
    public String getName(){
        return "Copper Textures: " + Rechiseled.MODID;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache){
        List<CompletableFuture<?>> tasks = new ArrayList<>();
        Path path = this.generator.getPackOutput().getOutputFolder();

        ColorRanking[] palettes = new ColorRanking[STAGES.length];
        for(int i = 0; i < STAGES.length; i++)
            palettes[i] = new ColorRanking(loadTexture(ResourceLocation.withDefaultNamespace("block/" + STAGES[i] + "_cut_copper")));

        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            ResourceLocation location = Rechiseled.identifier("block/" + name);
            BufferedImage image = loadTexture(location);
            JsonObject metadata = loadMetadata(location);
            ColorRanking source = new ColorRanking(image);

            for(int i = 0; i < STAGES.length; i++){
                BufferedImage result = convert(image, source, palettes[i], name + ":" + STAGES[i]);
                String output = STAGES[i] + "_" + name;
                tasks.add(saveTexture(cache, result, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + output + ".png")));
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + output + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static BufferedImage convert(BufferedImage image, ColorRanking source, ColorRanking palette, String name){
        int[] table = createTable(source, palette);
        Random random = new Random((SEED + ":" + name).hashCode());

        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                int alpha = argb >>> 24;
                if(alpha == 0){
                    result.setRGB(x, y, argb);
                    continue;
                }
                int rank = source.rankOf.get(argb & 0xffffff);
                // Always draw both numbers so the stream does not depend on the data
                double roll = random.nextDouble();
                boolean up = random.nextDouble() < 0.5;
                if(roll < SHIFT_CHANCE && source.colors.length > 1)
                    rank = Math.max(0, Math.min(source.colors.length - 1, rank + (up ? 1 : -1)));
                result.setRGB(x, y, (alpha << 24) | table[rank]);
            }
        }
        return result;
    }

    // Maps each color of the source to the color of the palette at the same position by pixel count
    private static int[] createTable(ColorRanking source, ColorRanking palette){
        double[] sourcePositions = source.positions();
        double[] palettePositions = palette.positions();
        int[] table = new int[source.colors.length];
        for(int i = 0; i < table.length; i++)
            table[i] = quantileColor(palette.colors, palettePositions, sourcePositions[i]);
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
                    double from = (palette[i - 1] >> shift) & 0xff;
                    double to = (palette[i] >> shift) & 0xff;
                    color |= (int)Math.round(from * (1 - f) + to * f) << shift;
                }
                return color;
            }
        }
        return palette[palette.length - 1];
    }

    private static double luminance(int color){
        return 0.299 * ((color >> 16) & 0xff) + 0.587 * ((color >> 8) & 0xff) + 0.114 * (color & 0xff);
    }

    private static BufferedImage loadTexture(ResourceLocation location){
        ResourceLocation fullLocation = ResourceLocation.fromNamespaceAndPath(location.getNamespace(), "textures/" + location.getPath() + ".png");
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
        ResourceLocation metadataLocation = ResourceLocation.fromNamespaceAndPath(location.getNamespace(), "textures/" + location.getPath() + ".png.mcmeta");
        if(!TextureMappingTool.exists(metadataLocation))
            return null;

        try(BufferedReader reader = TextureMappingTool.getResource(metadataLocation).openAsReader()){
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

    // The distinct opaque colors of an image, darkest first, with the number of pixels using each color
    private static class ColorRanking {

        private final int[] colors;
        private final int[] counts;
        private final Map<Integer,Integer> rankOf = new HashMap<>();

        private ColorRanking(BufferedImage image){
            Map<Integer,Integer> colorCounts = new HashMap<>();
            for(int y = 0; y < image.getHeight(); y++){
                for(int x = 0; x < image.getWidth(); x++){
                    int argb = image.getRGB(x, y);
                    if((argb >>> 24) > 0)
                        colorCounts.merge(argb & 0xffffff, 1, Integer::sum);
                }
            }
            List<Integer> sorted = new ArrayList<>(colorCounts.keySet());
            sorted.sort(Comparator.<Integer>comparingDouble(RechiseledCopperTextureProvider::luminance).thenComparingInt(color -> color));
            this.colors = new int[sorted.size()];
            this.counts = new int[sorted.size()];
            for(int i = 0; i < this.colors.length; i++){
                this.colors[i] = sorted.get(i);
                this.counts[i] = colorCounts.get(this.colors[i]);
                this.rankOf.put(this.colors[i], i);
            }
        }

        private double[] positions(){
            double total = 0;
            for(int count : this.counts)
                total += count;
            double[] positions = new double[this.counts.length];
            int before = 0;
            for(int i = 0; i < positions.length; i++){
                positions[i] = (before + this.counts[i] / 2d) / total;
                before += this.counts[i];
            }
            return positions;
        }
    }
}
