package com.supermartijn642.rechiseled.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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

    private static final int SEED = 642;
    private static final double SHIFT_CHANCE = 0.12;
    private static final List<String> STAGES = List.of("exposed", "weathered", "oxidized");
    private static final List<String> TEXTURES = List.of("bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth");

    private final FabricDataOutput output;

    public RechiseledCopperTextureProvider(FabricDataOutput output){
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache){
        List<CompletableFuture<?>> tasks = new ArrayList<>();
        Path path = this.output.getOutputFolder();

        for(String stage : STAGES){
            // Get the palette of the vanilla texture for this stage
            BufferedImage palette = this.loadTexture(new ResourceLocation("minecraft", "block/" + stage + "_cut_copper"));
            for(String texture : TEXTURES){
                String name = "copper_block_" + texture;
                ResourceLocation source = Rechiseled.identifier("block/" + name);
                BufferedImage image = this.loadTexture(source);
                BufferedImage result = convert(image, palette, new Random((SEED + ":" + name + ":" + stage).hashCode()));

                String outputLocation = "block/" + stage + "_" + name;
                tasks.add(saveTexture(cache, result, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png")));
                JsonObject metadata = this.loadMetadata(source);
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png.mcmeta")));
            }
        }

        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static BufferedImage convert(BufferedImage source, BufferedImage palette, Random random){
        // Rank the source colors and the palette colors from dark to light
        List<Integer> sourceColors = rankedColors(source);
        List<Integer> paletteColors = rankedColors(palette);
        double[] sourcePositions = quantilePositions(source, sourceColors);
        double[] palettePositions = quantilePositions(palette, paletteColors);

        // Map each source color to the palette color at the same share of pixels
        int[] table = new int[sourceColors.size()];
        for(int i = 0; i < table.length; i++)
            table[i] = quantileColor(paletteColors, palettePositions, sourcePositions[i]);

        BufferedImage result = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for(int y = 0; y < source.getHeight(); y++){
            for(int x = 0; x < source.getWidth(); x++){
                int argb = source.getRGB(x, y);
                int alpha = argb >>> 24;
                if(alpha == 0){
                    result.setRGB(x, y, argb);
                    continue;
                }
                int rank = sourceColors.indexOf(argb & 0xffffff);
                // Draw for every pixel such that the stream doesn't depend on the data
                if(random.nextDouble() < SHIFT_CHANCE && sourceColors.size() > 1)
                    rank = Math.max(0, Math.min(sourceColors.size() - 1, rank + (random.nextBoolean() ? 1 : -1)));
                result.setRGB(x, y, alpha << 24 | table[rank]);
            }
        }
        return result;
    }

    private static List<Integer> rankedColors(BufferedImage image){
        Set<Integer> colors = new HashSet<>();
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                if((argb >>> 24) != 0)
                    colors.add(argb & 0xffffff);
            }
        }
        List<Integer> sorted = new ArrayList<>(colors);
        sorted.sort(Comparator.<Integer>comparingDouble(RechiseledCopperTextureProvider::luminance).thenComparingInt(color -> color));
        return sorted;
    }

    private static double luminance(int color){
        return 0.299 * (color >> 16 & 255) + 0.587 * (color >> 8 & 255) + 0.114 * (color & 255);
    }

    private static double[] quantilePositions(BufferedImage image, List<Integer> colors){
        Map<Integer,Integer> counts = new HashMap<>();
        int total = 0;
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                if((argb >>> 24) != 0){
                    counts.merge(argb & 0xffffff, 1, Integer::sum);
                    total++;
                }
            }
        }
        double[] positions = new double[colors.size()];
        int before = 0;
        for(int i = 0; i < positions.length; i++){
            int count = counts.get(colors.get(i));
            positions[i] = (before + count / 2d) / total;
            before += count;
        }
        return positions;
    }

    private static int quantileColor(List<Integer> palette, double[] positions, double position){
        if(position <= positions[0])
            return palette.get(0);
        for(int i = 1; i < palette.size(); i++){
            if(position <= positions[i]){
                double factor = (position - positions[i - 1]) / (positions[i] - positions[i - 1]);
                int low = palette.get(i - 1), high = palette.get(i);
                int color = 0;
                for(int shift = 16; shift >= 0; shift -= 8)
                    color |= (int)Math.round((low >> shift & 255) * (1 - factor) + (high >> shift & 255) * factor) << shift;
                return color;
            }
        }
        return palette.get(palette.size() - 1);
    }

    private BufferedImage loadTexture(ResourceLocation location){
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

    private JsonObject loadMetadata(ResourceLocation location){
        ResourceLocation metadataLocation = new ResourceLocation(location.getNamespace(), "textures/" + location.getPath() + ".png.mcmeta");
        if(!TextureMappingTool.exists(metadataLocation))
            return null;
        try(BufferedReader reader = TextureMappingTool.getResource(metadataLocation).openAsReader()){
            return JsonParser.parseReader(reader).getAsJsonObject();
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

    @Override
    public String getName(){
        return "Copper Textures: " + Rechiseled.MODID;
    }
}
