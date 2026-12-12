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
    private static final String[] TEXTURES = {"bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth"};
    private static final String[] STAGES = {"exposed", "weathered", "oxidized"};
    private static final double SHIFT_CHANCE = 0.12;

    private final FabricPackOutput output;

    public RechiseledCopperTextureProvider(FabricPackOutput output){
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache){
        // Load the palettes of the vanilla stages
        Palette[] stagePalettes = new Palette[STAGES.length];
        for(int i = 0; i < STAGES.length; i++)
            stagePalettes[i] = createPalette(this.loadTexture(Identifier.withDefaultNamespace("block/" + STAGES[i] + "_cut_copper")));

        List<CompletableFuture<?>> tasks = new ArrayList<>();
        Path path = this.output.getOutputFolder();
        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            Identifier location = Rechiseled.identifier("block/" + name);
            BufferedImage source = this.loadTexture(location);
            JsonObject metadata = this.loadMetadata(location);
            Palette sourcePalette = createPalette(source);
            Map<Integer,Integer> ranks = new HashMap<>();
            for(int i = 0; i < sourcePalette.colors().length; i++)
                ranks.put(sourcePalette.colors()[i], i);

            for(int stage = 0; stage < STAGES.length; stage++){
                int[] table = createTable(sourcePalette, stagePalettes[stage]);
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
                        int rank = ranks.get(argb & 0xffffff);
                        // Drawn for every pixel so the stream does not depend on the data
                        double roll = random.nextDouble();
                        if(roll < SHIFT_CHANCE && sourcePalette.colors().length > 1)
                            rank = Math.max(0, Math.min(sourcePalette.colors().length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                        image.setRGB(x, y, (alpha << 24) | table[rank]);
                    }
                }

                String outputName = STAGES[stage] + "_" + name;
                tasks.add(saveTexture(cache, image, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputName + ".png")));
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputName + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private BufferedImage loadTexture(Identifier location){
        Identifier fullLocation = location.withPath("textures/" + location.getPath() + ".png");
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

    private JsonObject loadMetadata(Identifier location){
        Identifier metadataLocation = location.withPath("textures/" + location.getPath() + ".png.mcmeta");
        if(!TextureMappingTool.exists(metadataLocation))
            return null;
        try(BufferedReader reader = TextureMappingTool.getResource(metadataLocation).openAsReader()){
            return GSON.fromJson(reader, JsonObject.class);
        }catch(Exception e){
            throw new RuntimeException("Encountered an exception when trying to load texture metadata: " + metadataLocation, e);
        }
    }

    private static Palette createPalette(BufferedImage image){
        Map<Integer,Integer> counts = new HashMap<>();
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                if((argb >>> 24) > 0)
                    counts.merge(argb & 0xffffff, 1, Integer::sum);
            }
        }
        List<Integer> colors = new ArrayList<>(counts.keySet());
        colors.sort(Comparator.<Integer>comparingDouble(RechiseledCopperTextureProvider::luminance).thenComparingInt(color -> color));
        int[] colorArray = new int[colors.size()];
        int[] countArray = new int[colors.size()];
        for(int i = 0; i < colorArray.length; i++){
            colorArray[i] = colors.get(i);
            countArray[i] = counts.get(colors.get(i));
        }
        return new Palette(colorArray, countArray);
    }

    private static double luminance(int color){
        return 0.299 * ((color >> 16) & 0xff) + 0.587 * ((color >> 8) & 0xff) + 0.114 * (color & 0xff);
    }

    private static int[] createTable(Palette source, Palette target){
        double[] sourcePositions = quantilePositions(source.counts());
        double[] targetPositions = quantilePositions(target.counts());
        int[] table = new int[source.colors().length];
        for(int i = 0; i < table.length; i++)
            table[i] = quantileColor(target.colors(), targetPositions, sourcePositions[i]);
        return table;
    }

    private static double[] quantilePositions(int[] counts){
        double total = 0;
        for(int count : counts)
            total += count;
        double[] positions = new double[counts.length];
        double before = 0;
        for(int i = 0; i < counts.length; i++){
            positions[i] = (before + counts[i] / 2d) / total;
            before += counts[i];
        }
        return positions;
    }

    private static int quantileColor(int[] palette, double[] positions, double t){
        if(t <= positions[0])
            return palette[0];
        for(int i = 1; i < palette.length; i++){
            if(t <= positions[i])
                return mix(palette[i - 1], palette[i], (t - positions[i - 1]) / (positions[i] - positions[i - 1]));
        }
        return palette[palette.length - 1];
    }

    private static int mix(int first, int second, double factor){
        int result = 0;
        for(int shift = 16; shift >= 0; shift -= 8){
            int a = (first >> shift) & 0xff;
            int b = (second >> shift) & 0xff;
            result |= (int)Math.round(a * (1 - factor) + b * factor) << shift;
        }
        return result;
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
        return "Copper Stage Textures: " + Rechiseled.MODID;
    }

    private record Palette(int[] colors, int[] counts) {
    }
}
