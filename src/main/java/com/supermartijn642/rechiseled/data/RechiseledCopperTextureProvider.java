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
import java.util.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Generates the exposed, weathered, and oxidized versions of the chiseled copper textures.
 * Every copper texture is mapped onto the colors of the matching vanilla cut copper stage.
 */
public class RechiseledCopperTextureProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

    private static final String SEED = "642";
    private static final List<String> TEXTURES = List.of("bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth");
    private static final String TEXTURE_PREFIX = "copper_block_";
    private static final List<String> STAGES = List.of("exposed", "weathered", "oxidized");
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

        // Load the palettes of the vanilla stages
        Map<String,Palette> palettes = new HashMap<>();
        for(String stage : STAGES)
            palettes.put(stage, new Palette(this.loadTexture(new ResourceLocation("minecraft", "block/" + stage + "_cut_copper"))));

        for(String texture : TEXTURES){
            String name = TEXTURE_PREFIX + texture;
            ResourceLocation location = Rechiseled.identifier("block/" + name);
            BufferedImage source = this.loadTexture(location);
            JsonObject metadata = this.loadMetadata(location);

            Palette sourcePalette = new Palette(source);
            for(String stage : STAGES){
                BufferedImage image = convert(source, sourcePalette, palettes.get(stage), name, stage);
                String outputLocation = "block/" + stage + "_" + name;
                this.existingFileHelper.trackGenerated(Rechiseled.identifier(outputLocation), PackType.CLIENT_RESOURCES, ".png", "textures");

                tasks.add(saveTexture(cache, image, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png")));
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static BufferedImage convert(BufferedImage source, Palette sourcePalette, Palette stagePalette, String name, String stage){
        // Map every color of the source to the color at the same pixel quantile of the stage palette
        int[] table = new int[sourcePalette.colors.length];
        double[] sourcePositions = sourcePalette.quantilePositions();
        double[] stagePositions = stagePalette.quantilePositions();
        for(int i = 0; i < table.length; i++)
            table[i] = stagePalette.quantileColor(stagePositions, sourcePositions[i]);

        Random random = new Random((SEED + ":" + name + ":" + stage).hashCode());
        BufferedImage image = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for(int y = 0; y < source.getHeight(); y++){
            for(int x = 0; x < source.getWidth(); x++){
                int argb = source.getRGB(x, y);
                int alpha = argb >>> 24;
                if(alpha == 0){
                    image.setRGB(x, y, argb);
                    continue;
                }

                int rank = sourcePalette.rankOf(argb & 0xffffff);
                // Always draw the roll, such that the stream does not depend on the image data
                double roll = random.nextDouble();
                if(roll < SHIFT_CHANCE && table.length > 1)
                    rank = Math.max(0, Math.min(table.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                image.setRGB(x, y, alpha << 24 | table[rank]);
            }
        }
        return image;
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
                Rechiseled.LOGGER.error("Failed to save texture to '{}'!", path, e);
            }
        }, Util.backgroundExecutor());
    }

    /**
     * The distinct opaque colors of a texture, sorted by brightness, and how often they are used.
     */
    private static class Palette {

        private final int[] colors;
        private final int[] counts;
        private final Map<Integer,Integer> ranks = new HashMap<>();

        private Palette(BufferedImage image){
            Map<Integer,Integer> usage = new HashMap<>();
            for(int y = 0; y < image.getHeight(); y++){
                for(int x = 0; x < image.getWidth(); x++){
                    int argb = image.getRGB(x, y);
                    if(argb >>> 24 > 0)
                        usage.merge(argb & 0xffffff, 1, Integer::sum);
                }
            }

            List<Integer> sorted = new ArrayList<>(usage.keySet());
            sorted.sort(Comparator.comparingDouble(Palette::luminance).thenComparingInt(color -> color));
            this.colors = new int[sorted.size()];
            this.counts = new int[sorted.size()];
            for(int i = 0; i < this.colors.length; i++){
                this.colors[i] = sorted.get(i);
                this.counts[i] = usage.get(sorted.get(i));
                this.ranks.put(this.colors[i], i);
            }
        }

        private static double luminance(int color){
            return 0.299 * (color >> 16 & 0xff) + 0.587 * (color >> 8 & 0xff) + 0.114 * (color & 0xff);
        }

        private int rankOf(int color){
            return this.ranks.get(color);
        }

        private double[] quantilePositions(){
            double total = 0;
            for(int count : this.counts)
                total += count;
            double[] positions = new double[this.counts.length];
            int before = 0;
            for(int i = 0; i < positions.length; i++){
                positions[i] = (before + this.counts[i] / 2.0) / total;
                before += this.counts[i];
            }
            return positions;
        }

        private int quantileColor(double[] positions, double t){
            if(t <= positions[0])
                return this.colors[0];
            for(int i = 1; i < this.colors.length; i++){
                if(t <= positions[i]){
                    double f = (t - positions[i - 1]) / (positions[i] - positions[i - 1]);
                    int red = (int)Math.round((this.colors[i - 1] >> 16 & 0xff) * (1 - f) + (this.colors[i] >> 16 & 0xff) * f);
                    int green = (int)Math.round((this.colors[i - 1] >> 8 & 0xff) * (1 - f) + (this.colors[i] >> 8 & 0xff) * f);
                    int blue = (int)Math.round((this.colors[i - 1] & 0xff) * (1 - f) + (this.colors[i] & 0xff) * f);
                    return red << 16 | green << 8 | blue;
                }
            }
            return this.colors[this.colors.length - 1];
        }
    }
}
