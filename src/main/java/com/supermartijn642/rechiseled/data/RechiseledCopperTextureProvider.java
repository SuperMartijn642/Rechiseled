package com.supermartijn642.rechiseled.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.texture.TextureMappingTool;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.data.CachedOutput;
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
import java.util.List;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class RechiseledCopperTextureProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

    private static final int SEED = 642;
    private static final String[] SHAPES = {"bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth"};
    private static final String[] STAGES = {"exposed", "weathered", "oxidized"};
    // Chance per pixel to move one source color up or down a rank
    private static final double SHIFT_CHANCE = 0.12;

    private final FabricPackOutput generator;

    public RechiseledCopperTextureProvider(FabricPackOutput generator){
        this.generator = generator;
    }

    @Override
    public String getName(){
        return "Copper Textures: " + Rechiseled.MODID;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache){
        List<CompletableFuture<?>> tasks = new ArrayList<>();
        Path path = this.generator.getOutputFolder();

        // Load the palettes of the vanilla stages
        Palette[] stagePalettes = new Palette[STAGES.length];
        for(int stage = 0; stage < STAGES.length; stage++)
            stagePalettes[stage] = new Palette(loadTexture(Identifier.withDefaultNamespace("block/" + STAGES[stage] + "_cut_copper")));

        for(String shape : SHAPES){
            String name = "copper_block_" + shape;
            BufferedImage source = loadTexture(Rechiseled.identifier("block/" + name));
            JsonObject metadata = loadMetadata(Rechiseled.identifier("block/" + name));
            Palette sourcePalette = new Palette(source);

            for(int stage = 0; stage < STAGES.length; stage++){
                BufferedImage target = convert(source, sourcePalette, stagePalettes[stage], name, STAGES[stage]);
                String outputLocation = STAGES[stage] + "_" + name;

                tasks.add(saveTexture(cache, target, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputLocation + ".png")));
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputLocation + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static BufferedImage convert(BufferedImage source, Palette sourcePalette, Palette stagePalette, String name, String stage){
        // Map every source color to the stage color at the same share of pixels
        double[] sourcePositions = sourcePalette.quantilePositions();
        int[] table = new int[sourcePalette.colors.length];
        for(int i = 0; i < table.length; i++)
            table[i] = stagePalette.colorAt(sourcePositions[i]);

        Random random = new Random((SEED + ":" + name + ":" + stage + ":a").hashCode());
        BufferedImage target = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for(int y = 0; y < source.getHeight(); y++){
            for(int x = 0; x < source.getWidth(); x++){
                int argb = source.getRGB(x, y);
                int alpha = argb >>> 24;
                if(alpha == 0){
                    target.setRGB(x, y, argb);
                    continue;
                }
                int rank = sourcePalette.rankOf.get(argb & 0xFFFFFF);
                // Drawn for every pixel so the stream does not depend on the data
                double roll = random.nextDouble();
                if(roll < SHIFT_CHANCE && table.length > 1)
                    rank = Math.max(0, Math.min(table.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                target.setRGB(x, y, (alpha << 24) | table[rank]);
            }
        }
        return target;
    }

    private static BufferedImage loadTexture(Identifier location){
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
        if(image.getType() != BufferedImage.TYPE_INT_ARGB){
            BufferedImage newImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = newImage.createGraphics();
            graphics.drawImage(image, 0, 0, null);
            graphics.dispose();
            image = newImage;
        }
        return image;
    }

    private static JsonObject loadMetadata(Identifier location){
        Identifier metadataLocation = Identifier.fromNamespaceAndPath(location.getNamespace(), "textures/" + location.getPath() + ".png.mcmeta");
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
                LOGGER.error("Couldn't save texture to {}", path, e);
            }
        }, Util.backgroundExecutor());
    }

    /**
     * The distinct opaque colors of a texture, darkest first, with the number of pixels using each color.
     */
    private static class Palette {

        private final int[] colors;
        private final int[] counts;
        private final Map<Integer,Integer> rankOf = new HashMap<>();

        private Palette(BufferedImage image){
            Map<Integer,Integer> colorCounts = new HashMap<>();
            for(int y = 0; y < image.getHeight(); y++){
                for(int x = 0; x < image.getWidth(); x++){
                    int argb = image.getRGB(x, y);
                    if((argb >>> 24) > 0)
                        colorCounts.merge(argb & 0xFFFFFF, 1, Integer::sum);
                }
            }

            List<Integer> sorted = new ArrayList<>(colorCounts.keySet());
            sorted.sort(Comparator.comparingDouble(Palette::luminance).thenComparingInt(color -> color));
            this.colors = new int[sorted.size()];
            this.counts = new int[sorted.size()];
            for(int i = 0; i < this.colors.length; i++){
                this.colors[i] = sorted.get(i);
                this.counts[i] = colorCounts.get(this.colors[i]);
                this.rankOf.put(this.colors[i], i);
            }
        }

        private static double luminance(int color){
            return 0.299 * (color >> 16 & 0xFF) + 0.587 * (color >> 8 & 0xFF) + 0.114 * (color & 0xFF);
        }

        private double[] quantilePositions(){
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

        private int colorAt(double position){
            double[] positions = this.quantilePositions();
            if(position <= positions[0])
                return this.colors[0];
            for(int i = 1; i < this.colors.length; i++){
                if(position <= positions[i]){
                    double factor = (position - positions[i - 1]) / (positions[i] - positions[i - 1]);
                    return mix(this.colors[i - 1], this.colors[i], factor);
                }
            }
            return this.colors[this.colors.length - 1];
        }

        private static int mix(int first, int second, double factor){
            int result = 0;
            for(int shift = 16; shift >= 0; shift -= 8){
                int a = first >> shift & 0xFF;
                int b = second >> shift & 0xFF;
                result |= (int)Math.round(a * (1 - factor) + b * factor) << shift;
            }
            return result;
        }
    }
}
