package com.supermartijn642.rechiseled.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.supermartijn642.rechiseled.Rechiseled;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.Util;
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
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

public class RechiseledCopperTextureProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();
    private static final int SEED = 642;
    private static final String[] TEXTURES = {"bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth"};
    private static final String[] STAGES = {"exposed", "weathered", "oxidized"};
    private static final String TEXTURE_PREFIX = "copper_block_";
    // Chance per pixel to move one color up or down
    private static final double SHIFT_CHANCE = 0.12;

    private final DataGenerator generator;
    private final ExistingFileHelper existingFileHelper;

    public RechiseledCopperTextureProvider(DataGenerator generator, ExistingFileHelper existingFileHelper){
        this.generator = generator;
        this.existingFileHelper = existingFileHelper;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache){
        List<CompletableFuture<?>> tasks = new ArrayList<>();
        Path path = this.generator.getPackOutput().getOutputFolder();

        // Load the vanilla palettes
        Palette[] palettes = new Palette[STAGES.length];
        for(int i = 0; i < STAGES.length; i++)
            palettes[i] = createPalette(this.loadTexture(Identifier.withDefaultNamespace("block/" + STAGES[i] + "_cut_copper")));

        for(String texture : TEXTURES){
            String name = TEXTURE_PREFIX + texture;
            Identifier source = Rechiseled.identifier("block/" + name);
            BufferedImage image = this.loadTexture(source);
            JsonObject metadata = this.loadMetadata(source);

            Palette sourcePalette = createPalette(image);
            for(int i = 0; i < STAGES.length; i++){
                String outputLocation = "block/" + STAGES[i] + "_" + name;
                BufferedImage result = convert(image, name, STAGES[i], sourcePalette, palettes[i]);

                tasks.add(saveTexture(cache, result, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png")));
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png.mcmeta")));
                this.existingFileHelper.trackGenerated(Rechiseled.identifier(outputLocation), PackType.CLIENT_RESOURCES, ".png", "textures");
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static BufferedImage convert(BufferedImage image, String name, String stage, Palette sourcePalette, Palette stagePalette){
        List<Integer> colors = sourcePalette.colors();
        Map<Integer,Integer> rankOf = new HashMap<>();
        for(int i = 0; i < colors.size(); i++)
            rankOf.put(colors.get(i), i);
        int[] table = createRankTable(sourcePalette, stagePalette);

        // Seed the random with the texture and stage, such that the textures are the same on every run
        Random random = new Random((SEED + ":" + name + ":" + stage).hashCode());
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                int alpha = argb >>> 24;
                if(alpha == 0){
                    result.setRGB(x, y, argb);
                    continue;
                }
                int rank = rankOf.get(argb & 0xffffff);
                // Always draw the numbers, such that the stream does not depend on the data
                double roll = random.nextDouble();
                if(roll < SHIFT_CHANCE && colors.size() > 1)
                    rank = Math.max(0, Math.min(colors.size() - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                result.setRGB(x, y, (alpha << 24) | table[rank]);
            }
        }
        return result;
    }

    // Maps each color of the source palette to the color of the stage palette at the same share of pixels
    private static int[] createRankTable(Palette source, Palette stage){
        double[] sourcePositions = quantilePositions(source.counts());
        double[] stagePositions = quantilePositions(stage.counts());
        int[] table = new int[sourcePositions.length];
        for(int i = 0; i < table.length; i++)
            table[i] = quantileColor(stage.colors(), stagePositions, sourcePositions[i]);
        return table;
    }

    private static double[] quantilePositions(List<Integer> counts){
        double total = 0;
        for(int count : counts)
            total += count;
        double[] positions = new double[counts.size()];
        int before = 0;
        for(int i = 0; i < positions.length; i++){
            positions[i] = (before + counts.get(i) / 2d) / total;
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
                int red = (int)Math.round(channel(palette.get(i - 1), 16) * (1 - f) + channel(palette.get(i), 16) * f);
                int green = (int)Math.round(channel(palette.get(i - 1), 8) * (1 - f) + channel(palette.get(i), 8) * f);
                int blue = (int)Math.round(channel(palette.get(i - 1), 0) * (1 - f) + channel(palette.get(i), 0) * f);
                return (red << 16) | (green << 8) | blue;
            }
        }
        return palette.get(palette.size() - 1);
    }

    private static int channel(int color, int shift){
        return (color >> shift) & 0xff;
    }

    private static double luminance(int color){
        return 0.299 * channel(color, 16) + 0.587 * channel(color, 8) + 0.114 * channel(color, 0);
    }

    // Collects the distinct opaque colors of the image, darkest first, with the number of pixels of each color
    private static Palette createPalette(BufferedImage image){
        Map<Integer,Integer> counts = new HashMap<>();
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                if((argb >>> 24) != 0)
                    counts.merge(argb & 0xffffff, 1, Integer::sum);
            }
        }
        List<Integer> colors = new ArrayList<>(counts.keySet());
        colors.sort(Comparator.comparingDouble(RechiseledCopperTextureProvider::luminance).thenComparingInt(color -> color));
        List<Integer> colorCounts = new ArrayList<>();
        for(int color : colors)
            colorCounts.add(counts.get(color));
        return new Palette(colors, colorCounts);
    }

    private BufferedImage loadTexture(Identifier location){
        if(!this.existingFileHelper.exists(location, PackType.CLIENT_RESOURCES, ".png", "textures"))
            throw new IllegalStateException("Could not find existing texture: " + location);

        // Get the texture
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

    private JsonObject loadMetadata(Identifier location){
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

    @Override
    public String getName(){
        return "Copper Stage Textures: " + Rechiseled.MODID;
    }

    private record Palette(List<Integer> colors, List<Integer> counts) {
    }
}
