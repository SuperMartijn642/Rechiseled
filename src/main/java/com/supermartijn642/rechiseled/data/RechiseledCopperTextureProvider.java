package com.supermartijn642.rechiseled.data;

import com.google.common.hash.Hashing;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.supermartijn642.core.util.Pair;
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
 * Generates the exposed, weathered, and oxidized versions of the copper block textures by mapping them onto the colors of vanilla's cut copper stages.
 */
public class RechiseledCopperTextureProvider implements DataProvider {

    private static final int SEED = 642;
    // Chance per pixel to move one color rank up or down
    private static final double SHIFT_CHANCE = 0.12;
    private static final List<String> SHAPES = List.of("bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth");
    private static final List<String> STAGES = List.of("exposed", "weathered", "oxidized");

    private final DataGenerator generator;
    private final ExistingFileHelper existingFileHelper;

    public RechiseledCopperTextureProvider(DataGenerator generator, ExistingFileHelper existingFileHelper){
        this.generator = generator;
        this.existingFileHelper = existingFileHelper;
        for(String shape : SHAPES){
            for(String stage : STAGES)
                this.existingFileHelper.trackGenerated(Rechiseled.identifier("block/" + stage + "_copper_block_" + shape), PackType.CLIENT_RESOURCES, ".png", "textures");
        }
    }

    @Override
    public String getName(){
        return "Copper Textures: " + Rechiseled.MODID;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache){
        Path path = this.generator.getPackOutput().getOutputFolder();
        List<CompletableFuture<?>> tasks = new ArrayList<>();

        // Load the palettes of the vanilla stages
        Map<String,Palette> palettes = new HashMap<>();
        for(String stage : STAGES)
            palettes.put(stage, createPalette(this.loadTexture(new ResourceLocation("minecraft", "block/" + stage + "_cut_copper")).left()));

        for(String shape : SHAPES){
            String name = "copper_block_" + shape;
            Pair<BufferedImage,JsonObject> source = this.loadTexture(Rechiseled.identifier("block/" + name));
            for(String stage : STAGES){
                BufferedImage image = convert(source.left(), name, stage, palettes.get(stage));

                String outputLocation = "block/" + stage + "_" + name;
                tasks.add(saveTexture(cache, image, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png")));
                if(source.right() != null)
                    tasks.add(DataProvider.saveStable(cache, source.right(), path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static BufferedImage convert(BufferedImage source, String name, String stage, Palette palette){
        Palette sourcePalette = createPalette(source);
        int[] table = createRankTable(sourcePalette, palette);

        Map<Integer,Integer> ranks = new HashMap<>();
        for(int i = 0; i < sourcePalette.colors().length; i++)
            ranks.put(sourcePalette.colors()[i], i);

        // Seed the random with a string, such that the textures are the same for every run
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

                int rank = ranks.get(argb & 0xffffff);
                // Draw for every pixel such that the stream does not depend on the data
                double roll = random.nextDouble();
                if(roll < SHIFT_CHANCE && table.length > 1)
                    rank = Math.max(0, Math.min(table.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                image.setRGB(x, y, alpha << 24 | table[rank]);
            }
        }
        return image;
    }

    /**
     * Gives each color of the source palette the color of the target palette which has the same share of pixels in front of it.
     */
    private static int[] createRankTable(Palette source, Palette target){
        double[] sourcePositions = createQuantilePositions(source.counts());
        double[] targetPositions = createQuantilePositions(target.counts());
        int[] table = new int[sourcePositions.length];
        for(int i = 0; i < table.length; i++)
            table[i] = getQuantileColor(target.colors(), targetPositions, sourcePositions[i]);
        return table;
    }

    private static double[] createQuantilePositions(int[] counts){
        double total = 0;
        for(int count : counts)
            total += count;
        double[] positions = new double[counts.length];
        int before = 0;
        for(int i = 0; i < counts.length; i++){
            positions[i] = (before + counts[i] / 2d) / total;
            before += counts[i];
        }
        return positions;
    }

    private static int getQuantileColor(int[] palette, double[] positions, double t){
        if(t <= positions[0])
            return palette[0];
        for(int i = 1; i < palette.length; i++){
            if(t <= positions[i]){
                double f = (t - positions[i - 1]) / (positions[i] - positions[i - 1]);
                int red = (int)Math.rint((palette[i - 1] >> 16 & 255) * (1 - f) + (palette[i] >> 16 & 255) * f);
                int green = (int)Math.rint((palette[i - 1] >> 8 & 255) * (1 - f) + (palette[i] >> 8 & 255) * f);
                int blue = (int)Math.rint((palette[i - 1] & 255) * (1 - f) + (palette[i] & 255) * f);
                return red << 16 | green << 8 | blue;
            }
        }
        return palette[palette.length - 1];
    }

    /**
     * Collects the distinct opaque colors of the image, darkest first, with the number of pixels of each color.
     */
    private static Palette createPalette(BufferedImage image){
        Map<Integer,Integer> counts = new HashMap<>();
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                if(argb >>> 24 > 0)
                    counts.merge(argb & 0xffffff, 1, Integer::sum);
            }
        }

        List<Integer> colors = new ArrayList<>(counts.keySet());
        colors.sort(Comparator.comparingDouble(RechiseledCopperTextureProvider::getLuminance).thenComparingInt(color -> color));
        int[] sortedColors = new int[colors.size()];
        int[] sortedCounts = new int[colors.size()];
        for(int i = 0; i < sortedColors.length; i++){
            sortedColors[i] = colors.get(i);
            sortedCounts[i] = counts.get(sortedColors[i]);
        }
        return new Palette(sortedColors, sortedCounts);
    }

    private static double getLuminance(int color){
        return 0.299 * (color >> 16 & 255) + 0.587 * (color >> 8 & 255) + 0.114 * (color & 255);
    }

    private Pair<BufferedImage,JsonObject> loadTexture(ResourceLocation location){
        if(!this.existingFileHelper.exists(location, PackType.CLIENT_RESOURCES, ".png", "textures"))
            throw new IllegalStateException("Could not find existing texture: " + location);

        // Get the metadata
        JsonObject metadata = null;
        if(this.existingFileHelper.exists(location, PackType.CLIENT_RESOURCES, ".png.mcmeta", "textures")){
            try(BufferedReader reader = this.existingFileHelper.getResource(location, PackType.CLIENT_RESOURCES, ".png.mcmeta", "textures").openAsReader()){
                metadata = JsonParser.parseReader(reader).getAsJsonObject();
            }catch(Exception e){
                throw new RuntimeException("Encountered an exception when trying to load texture metadata: " + location, e);
            }
        }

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

        return Pair.of(image, metadata);
    }

    private static CompletableFuture<?> saveTexture(CachedOutput cache, BufferedImage image, Path path){
        return CompletableFuture.runAsync(() -> {
            try{
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                ImageIO.write(image, "png", stream);
                byte[] bytes = stream.toByteArray();
                cache.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
            }catch(IOException e){
                throw new RuntimeException("Failed to save texture '" + path + "'!", e);
            }
        }, Util.backgroundExecutor());
    }

    private record Palette(int[] colors, int[] counts) {
    }
}
