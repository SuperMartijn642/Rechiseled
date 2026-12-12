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
        return "Copper Textures: " + Rechiseled.MODID;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache){
        List<CompletableFuture<?>> tasks = new ArrayList<>();
        Path path = this.generator.getOutputFolder();

        // Load the palettes of the vanilla cut copper stages
        Map<String,Palette> palettes = new HashMap<>();
        for(String stage : STAGES)
            palettes.put(stage, new Palette(loadImage(new ResourceLocation("minecraft", "block/" + stage + "_cut_copper"))));

        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            ResourceLocation location = Rechiseled.identifier("block/" + name);
            BufferedImage source = loadImage(location);
            JsonObject metadata = loadMetadata(location);
            Palette sourcePalette = new Palette(source);

            for(String stage : STAGES){
                BufferedImage image = convert(source, sourcePalette, palettes.get(stage), new Random((SEED + ":" + name + ":" + stage + ":a").hashCode()));
                String outputLocation = "block/" + stage + "_" + name;
                tasks.add(saveTexture(cache, image, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png")));
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static BufferedImage convert(BufferedImage source, Palette sourcePalette, Palette stagePalette, Random random){
        // Map every colour of the source to the colour at the same pixel quantile of the stage palette
        int[] table = new int[sourcePalette.colors.size()];
        double[] sourcePositions = sourcePalette.quantilePositions();
        double[] stagePositions = stagePalette.quantilePositions();
        for(int i = 0; i < table.length; i++)
            table[i] = stagePalette.quantileColor(stagePositions, sourcePositions[i]);

        BufferedImage image = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for(int y = 0; y < source.getHeight(); y++){
            for(int x = 0; x < source.getWidth(); x++){
                int argb = source.getRGB(x, y);
                int alpha = argb >>> 24;
                if(alpha == 0){
                    image.setRGB(x, y, argb);
                    continue;
                }
                int rank = sourcePalette.colors.indexOf(argb & 0xffffff);
                // Drawn for every pixel so the random stream does not depend on the data
                double roll = random.nextDouble();
                if(roll < SHIFT_CHANCE && table.length > 1)
                    rank = Math.max(0, Math.min(table.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                image.setRGB(x, y, (alpha << 24) | table[rank]);
            }
        }
        return image;
    }

    private static BufferedImage loadImage(ResourceLocation location){
        ResourceLocation fullLocation = new ResourceLocation(location.getNamespace(), "textures/" + location.getPath() + ".png");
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
        ResourceLocation metadataLocation = new ResourceLocation(location.getNamespace(), "textures/" + location.getPath() + ".png.mcmeta");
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
     * The distinct opaque colours of a texture, darkest first, with the number of pixels using each.
     */
    private static class Palette {

        private final List<Integer> colors;
        private final int[] counts;

        private Palette(BufferedImage image){
            Map<Integer,Integer> colorCounts = new HashMap<>();
            for(int y = 0; y < image.getHeight(); y++){
                for(int x = 0; x < image.getWidth(); x++){
                    int argb = image.getRGB(x, y);
                    if((argb >>> 24) > 0)
                        colorCounts.merge(argb & 0xffffff, 1, Integer::sum);
                }
            }
            this.colors = new ArrayList<>(colorCounts.keySet());
            this.colors.sort(Comparator.<Integer>comparingDouble(Palette::luminance).thenComparingInt(c -> c));
            this.counts = new int[this.colors.size()];
            for(int i = 0; i < this.counts.length; i++)
                this.counts[i] = colorCounts.get(this.colors.get(i));
        }

        private static double luminance(int color){
            return 0.299 * (color >> 16 & 255) + 0.587 * (color >> 8 & 255) + 0.114 * (color & 255);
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

        private int quantileColor(double[] positions, double t){
            if(t <= positions[0])
                return this.colors.get(0);
            for(int i = 1; i < this.colors.size(); i++){
                if(t <= positions[i]){
                    double f = (t - positions[i - 1]) / (positions[i] - positions[i - 1]);
                    int previous = this.colors.get(i - 1);
                    int next = this.colors.get(i);
                    int color = 0;
                    for(int shift = 16; shift >= 0; shift -= 8){
                        double channel = (previous >> shift & 255) * (1 - f) + (next >> shift & 255) * f;
                        color |= (int)Math.round(channel) << shift;
                    }
                    return color;
                }
            }
            return this.colors.get(this.colors.size() - 1);
        }
    }
}
