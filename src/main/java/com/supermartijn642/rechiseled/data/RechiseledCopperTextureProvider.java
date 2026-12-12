package com.supermartijn642.rechiseled.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.texture.TextureMappingTool;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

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
    private static final double SHIFT_CHANCE = 0.12;
    private static final String[] TEXTURES = {"bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth"};
    private static final String[] STAGES = {"exposed", "weathered", "oxidized"};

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
        Path path = this.generator.getPackOutput().getOutputFolder();
        List<CompletableFuture<?>> tasks = new ArrayList<>();

        // Load the palettes of vanilla's cut copper stages
        ColorRamp[] palettes = new ColorRamp[STAGES.length];
        for(int stage = 0; stage < STAGES.length; stage++)
            palettes[stage] = new ColorRamp(loadImage(Identifier.withDefaultNamespace("block/" + STAGES[stage] + "_cut_copper")));

        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            Identifier location = Rechiseled.identifier("block/" + name);
            BufferedImage source = loadImage(location);
            JsonObject metadata = loadMetadata(location);
            ColorRamp sourceRamp = new ColorRamp(source);

            for(int stage = 0; stage < STAGES.length; stage++){
                String outputName = STAGES[stage] + "_" + name;
                BufferedImage image = convert(source, sourceRamp, palettes[stage], name + ":" + STAGES[stage]);
                tasks.add(saveTexture(cache, image, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputName + ".png")));
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputName + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static BufferedImage convert(BufferedImage source, ColorRamp sourceRamp, ColorRamp palette, String seed){
        int[] table = sourceRamp.createTable(palette);
        Random random = new Random((SEED + ":" + seed).hashCode());
        BufferedImage image = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for(int y = 0; y < source.getHeight(); y++){
            for(int x = 0; x < source.getWidth(); x++){
                int argb = source.getRGB(x, y);
                int alpha = argb >>> 24;
                if(alpha == 0){
                    image.setRGB(x, y, argb);
                    continue;
                }
                int rank = sourceRamp.getRank(argb & 0xffffff);
                // Draw for every pixel, so the stream does not depend on the data
                double roll = random.nextDouble();
                if(roll < SHIFT_CHANCE && sourceRamp.colors.length > 1)
                    rank = Math.max(0, Math.min(sourceRamp.colors.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                image.setRGB(x, y, alpha << 24 | table[rank]);
            }
        }
        return image;
    }

    private static BufferedImage loadImage(Identifier location){
        Identifier fullLocation = Identifier.fromNamespaceAndPath(location.getNamespace(), "textures/" + location.getPath() + ".png");
        if(!TextureMappingTool.exists(fullLocation))
            throw new IllegalStateException("Could not find existing texture: " + location);

        BufferedImage image;
        try(InputStream stream = TextureMappingTool.getResource(fullLocation).open()){
            image = ImageIO.read(stream);
        }catch(Exception e){
            throw new RuntimeException("Encountered an exception when trying to load texture: " + location, e);
        }

        // Convert image to ARGB
        BufferedImage newImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = newImage.createGraphics();
        graphics.drawImage(image, 0, 0, null);
        graphics.dispose();
        return newImage;
    }

    private static JsonObject loadMetadata(Identifier location){
        Identifier metadataLocation = Identifier.fromNamespaceAndPath(location.getNamespace(), "textures/" + location.getPath() + ".png.mcmeta");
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

    // The distinct opaque colors of an image, darkest first, with the number of pixels using each
    private static class ColorRamp {

        private final int[] colors;
        private final int[] counts;
        private final double[] positions;
        private final Map<Integer,Integer> ranks = new HashMap<>();

        private ColorRamp(BufferedImage image){
            Map<Integer,Integer> countMap = new HashMap<>();
            for(int y = 0; y < image.getHeight(); y++){
                for(int x = 0; x < image.getWidth(); x++){
                    int argb = image.getRGB(x, y);
                    if((argb >>> 24) > 0)
                        countMap.merge(argb & 0xffffff, 1, Integer::sum);
                }
            }
            List<Integer> sorted = new ArrayList<>(countMap.keySet());
            sorted.sort(Comparator.<Integer>comparingDouble(ColorRamp::luminance).thenComparingInt(color -> color));
            this.colors = new int[sorted.size()];
            this.counts = new int[sorted.size()];
            this.positions = new double[sorted.size()];
            double total = 0;
            for(int count : countMap.values())
                total += count;
            double before = 0;
            for(int i = 0; i < this.colors.length; i++){
                this.colors[i] = sorted.get(i);
                this.counts[i] = countMap.get(this.colors[i]);
                this.positions[i] = (before + this.counts[i] / 2d) / total;
                before += this.counts[i];
                this.ranks.put(this.colors[i], i);
            }
        }

        private static double luminance(int color){
            return 0.299 * (color >> 16 & 255) + 0.587 * (color >> 8 & 255) + 0.114 * (color & 255);
        }

        private int getRank(int color){
            return this.ranks.get(color);
        }

        // Gives for each color in this ramp the color in the palette at the same pixel quantile
        private int[] createTable(ColorRamp palette){
            int[] table = new int[this.colors.length];
            for(int i = 0; i < table.length; i++)
                table[i] = palette.colorAtPosition(this.positions[i]);
            return table;
        }

        private int colorAtPosition(double t){
            if(t <= this.positions[0])
                return this.colors[0];
            for(int i = 1; i < this.colors.length; i++){
                if(t <= this.positions[i]){
                    double factor = (t - this.positions[i - 1]) / (this.positions[i] - this.positions[i - 1]);
                    int result = 0;
                    for(int shift = 16; shift >= 0; shift -= 8){
                        double from = this.colors[i - 1] >> shift & 255;
                        double to = this.colors[i] >> shift & 255;
                        result |= (int)Math.rint(from * (1 - factor) + to * factor) << shift;
                    }
                    return result;
                }
            }
            return this.colors[this.colors.length - 1];
        }
    }
}
