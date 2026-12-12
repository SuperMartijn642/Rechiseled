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
import net.minecraftforge.common.data.ExistingFileHelper;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

/**
 * Generates the exposed, weathered, and oxidized textures of the copper blocks
 * by mapping the colors of the copper textures onto the palettes of vanilla's cut copper stages.
 */
public class RechiseledCopperTextureProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();
    private static final int SEED = 642;
    private static final double SHIFT_CHANCE = 0.12;
    private static final String TEXTURE_PREFIX = "copper_block_";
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

        // Load the palettes of vanilla's cut copper stages
        Map<String,Palette> stagePalettes = new HashMap<>();
        for(String stage : STAGES)
            stagePalettes.put(stage, createPalette(this.loadTexture(ResourceLocation.withDefaultNamespace("block/" + stage + "_cut_copper"))));

        for(String texture : TEXTURES){
            String name = TEXTURE_PREFIX + texture;
            ResourceLocation location = Rechiseled.identifier("block/" + name);
            BufferedImage source = this.loadTexture(location);
            JsonObject metadata = this.loadMetadata(location);

            Palette palette = createPalette(source);
            Map<Integer,Integer> ranks = new HashMap<>();
            for(int i = 0; i < palette.colors.length; i++)
                ranks.put(palette.colors[i], i);

            for(String stage : STAGES){
                int[] table = createRankTable(palette, stagePalettes.get(stage));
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
                        int rank = ranks.get(argb & 0xFFFFFF);
                        // Roll for every pixel such that the sequence does not depend on the colors
                        double roll = random.nextDouble();
                        if(roll < SHIFT_CHANCE && palette.colors.length > 1)
                            rank = Math.max(0, Math.min(palette.colors.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                        image.setRGB(x, y, (alpha << 24) | table[rank]);
                    }
                }

                String outputLocation = "block/" + stage + "_" + name;
                this.existingFileHelper.trackGenerated(Rechiseled.identifier(outputLocation), PackType.CLIENT_RESOURCES, ".png", "textures");
                tasks.add(saveTexture(cache, image, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png")));
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static Palette createPalette(BufferedImage image){
        Map<Integer,Integer> counts = new HashMap<>();
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                if((argb >>> 24) > 0)
                    counts.merge(argb & 0xFFFFFF, 1, Integer::sum);
            }
        }
        // Darkest color first
        int[] colors = counts.keySet().stream().mapToInt(Integer::intValue).toArray();
        Integer[] sorted = Arrays.stream(colors).boxed().sorted((a, b) -> {
            int comparison = Double.compare(luminance(a), luminance(b));
            return comparison != 0 ? comparison : Integer.compare(a, b);
        }).toArray(Integer[]::new);
        int[] sortedColors = new int[sorted.length];
        int[] sortedCounts = new int[sorted.length];
        for(int i = 0; i < sorted.length; i++){
            sortedColors[i] = sorted[i];
            sortedCounts[i] = counts.get(sorted[i]);
        }
        return new Palette(sortedColors, sortedCounts);
    }

    private static double luminance(int color){
        return 0.299 * (color >> 16 & 0xFF) + 0.587 * (color >> 8 & 0xFF) + 0.114 * (color & 0xFF);
    }

    private static double[] quantilePositions(int[] counts){
        double total = Arrays.stream(counts).sum();
        double[] positions = new double[counts.length];
        int before = 0;
        for(int i = 0; i < counts.length; i++){
            positions[i] = (before + counts[i] / 2d) / total;
            before += counts[i];
        }
        return positions;
    }

    /**
     * Maps every color in {@code source} to the color in {@code target} at the same share of pixels.
     */
    private static int[] createRankTable(Palette source, Palette target){
        double[] sourcePositions = quantilePositions(source.counts);
        double[] targetPositions = quantilePositions(target.counts);
        int[] table = new int[source.colors.length];
        for(int i = 0; i < table.length; i++){
            double position = sourcePositions[i];
            int color = target.colors[target.colors.length - 1];
            if(position <= targetPositions[0])
                color = target.colors[0];
            else{
                for(int j = 1; j < target.colors.length; j++){
                    if(position <= targetPositions[j]){
                        double factor = (position - targetPositions[j - 1]) / (targetPositions[j] - targetPositions[j - 1]);
                        color = mix(target.colors[j - 1], target.colors[j], factor);
                        break;
                    }
                }
            }
            table[i] = color;
        }
        return table;
    }

    private static int mix(int first, int second, double factor){
        int result = 0;
        for(int shift = 16; shift >= 0; shift -= 8){
            int channel = (int)Math.round((first >> shift & 0xFF) * (1 - factor) + (second >> shift & 0xFF) * factor);
            result |= channel << shift;
        }
        return result;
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

    private record Palette(int[] colors, int[] counts) {
    }
}
