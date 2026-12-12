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
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Creates the exposed, weathered, and oxidized versions of the copper block textures by mapping their colors onto the palettes of vanilla's cut copper stages.
 */
public class RechiseledCopperTextureProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();
    private static final int SEED = 642;
    private static final String[] STAGES = {"exposed", "weathered", "oxidized"};
    private static final String[] TEXTURES = {"bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth"};
    // Chance per pixel to move one source color rank up or down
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

        // Load the palettes of the vanilla stages
        Palette[] palettes = new Palette[STAGES.length];
        for(int i = 0; i < STAGES.length; i++)
            palettes[i] = new Palette(loadImage(Identifier.withDefaultNamespace("block/" + STAGES[i] + "_cut_copper")));

        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            Identifier location = Rechiseled.identifier("block/" + name);
            BufferedImage source = loadImage(location);
            JsonObject metadata = loadMetadata(location);

            BufferedImage[] images = this.convert(source, name, palettes);
            for(int i = 0; i < STAGES.length; i++){
                String output = "block/" + STAGES[i] + "_" + name;
                tasks.add(saveTexture(cache, images[i], path.resolve("assets/" + Rechiseled.MODID + "/textures/" + output + ".png")));
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + output + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private BufferedImage[] convert(BufferedImage source, String name, Palette[] palettes){
        Palette sourcePalette = new Palette(source);
        BufferedImage[] images = new BufferedImage[STAGES.length];
        for(int stage = 0; stage < STAGES.length; stage++){
            int[] table = sourcePalette.createTable(palettes[stage]);
            Random random = new Random((SEED + ":" + name + ":" + STAGES[stage] + ":a").hashCode());
            BufferedImage image = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for(int y = 0; y < source.getHeight(); y++){
                for(int x = 0; x < source.getWidth(); x++){
                    int argb = source.getRGB(x, y);
                    int alpha = argb >>> 24;
                    if(alpha == 0){
                        image.setRGB(x, y, argb);
                        continue;
                    }
                    int rank = sourcePalette.ranks.get(argb & 0xffffff);
                    // Drawn for every pixel so the stream does not depend on the data
                    double roll = random.nextDouble();
                    if(roll < SHIFT_CHANCE && sourcePalette.colors.length > 1)
                        rank = Math.max(0, Math.min(sourcePalette.colors.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                    image.setRGB(x, y, (alpha << 24) | table[rank]);
                }
            }
            images[stage] = image;
        }
        return images;
    }

    private static BufferedImage loadImage(Identifier location){
        Identifier fullLocation = Identifier.fromNamespaceAndPath(location.getNamespace(), "textures/" + location.getPath() + ".png");
        if(!TextureMappingTool.exists(fullLocation))
            throw new IllegalStateException("Could not find existing texture: " + location);
        try(InputStream stream = TextureMappingTool.getResource(fullLocation).open()){
            return ImageIO.read(stream);
        }catch(Exception e){
            throw new RuntimeException("Encountered an exception when trying to load texture: " + location, e);
        }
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
                LOGGER.error("Failed to save texture to '{}'!", path, e);
            }
        }, Util.backgroundExecutor());
    }

    /**
     * The distinct opaque colors of an image, darkest first, with the number of pixels using each of them.
     */
    private static class Palette {

        private final int[] colors;
        private final int[] counts;
        private final Map<Integer,Integer> ranks = new HashMap<>();

        private Palette(BufferedImage image){
            Map<Integer,Integer> countMap = new HashMap<>();
            for(int y = 0; y < image.getHeight(); y++){
                for(int x = 0; x < image.getWidth(); x++){
                    int argb = image.getRGB(x, y);
                    if((argb >>> 24) > 0)
                        countMap.merge(argb & 0xffffff, 1, Integer::sum);
                }
            }
            List<Integer> sorted = new ArrayList<>(countMap.keySet());
            sorted.sort((a, b) -> {
                int result = Double.compare(luminance(a), luminance(b));
                return result != 0 ? result : Integer.compare(a, b);
            });
            this.colors = new int[sorted.size()];
            this.counts = new int[sorted.size()];
            for(int i = 0; i < this.colors.length; i++){
                this.colors[i] = sorted.get(i);
                this.counts[i] = countMap.get(this.colors[i]);
                this.ranks.put(this.colors[i], i);
            }
        }

        private static double luminance(int color){
            return 0.299 * (color >> 16 & 255) + 0.587 * (color >> 8 & 255) + 0.114 * (color & 255);
        }

        /**
         * For each color of this palette, the color at the same pixel quantile in the target palette.
         */
        private int[] createTable(Palette target){
            double[] targetPositions = target.getQuantilePositions();
            double[] positions = this.getQuantilePositions();
            int[] table = new int[this.colors.length];
            for(int i = 0; i < table.length; i++)
                table[i] = target.getColor(targetPositions, positions[i]);
            return table;
        }

        private double[] getQuantilePositions(){
            double total = 0;
            for(int count : this.counts)
                total += count;
            double[] positions = new double[this.counts.length];
            double before = 0;
            for(int i = 0; i < positions.length; i++){
                positions[i] = (before + this.counts[i] / 2d) / total;
                before += this.counts[i];
            }
            return positions;
        }

        private int getColor(double[] positions, double t){
            if(t <= positions[0])
                return this.colors[0];
            for(int i = 1; i < this.colors.length; i++){
                if(t <= positions[i]){
                    double f = (t - positions[i - 1]) / (positions[i] - positions[i - 1]);
                    return interpolate(this.colors[i - 1], this.colors[i], f);
                }
            }
            return this.colors[this.colors.length - 1];
        }

        private static int interpolate(int from, int to, double f){
            int result = 0;
            for(int shift = 16; shift >= 0; shift -= 8){
                int a = from >> shift & 255, b = to >> shift & 255;
                result |= (int)Math.rint(a * (1 - f) + b * f) << shift;
            }
            return result;
        }
    }
}
