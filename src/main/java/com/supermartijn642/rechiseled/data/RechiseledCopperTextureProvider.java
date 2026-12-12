package com.supermartijn642.rechiseled.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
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
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class RechiseledCopperTextureProvider implements DataProvider {

    private static final long SEED = 642;
    private static final String[] TEXTURES = {"bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth"};
    private static final String[] STAGES = {"exposed", "weathered", "oxidized"};
    // Chance per pixel to move one source color rank up or down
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
        Path path = this.generator.getOutputFolder();
        List<CompletableFuture<?>> tasks = new ArrayList<>();

        // Get the palettes of the vanilla stages
        Palette[] stagePalettes = new Palette[STAGES.length];
        for(int stage = 0; stage < STAGES.length; stage++)
            stagePalettes[stage] = new Palette(this.loadTexture(ResourceLocation.withDefaultNamespace("block/" + STAGES[stage] + "_cut_copper")));

        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            BufferedImage source = this.loadTexture(Rechiseled.identifier("block/" + name));
            Palette sourcePalette = new Palette(source);
            byte[] metadata = this.loadMetadata(Rechiseled.identifier("block/" + name));

            for(int stage = 0; stage < STAGES.length; stage++){
                String output = STAGES[stage] + "_" + name;
                Random random = new Random((SEED + ":" + name + ":" + STAGES[stage] + ":a").hashCode());
                BufferedImage image = convert(source, sourcePalette, sourcePalette.createTable(stagePalettes[stage]), random);

                tasks.add(saveTexture(cache, image, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + output + ".png")));
                if(metadata != null)
                    tasks.add(CompletableFuture.runAsync(() -> this.saveMetadata(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + output + ".png.mcmeta")), Util.backgroundExecutor()));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static BufferedImage convert(BufferedImage source, Palette sourcePalette, int[] table, Random random){
        BufferedImage image = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for(int y = 0; y < source.getHeight(); y++){
            for(int x = 0; x < source.getWidth(); x++){
                int color = source.getRGB(x, y);
                int alpha = color >>> 24;
                if(alpha == 0){
                    image.setRGB(x, y, color);
                    continue;
                }
                int rank = sourcePalette.rankOf.get(color & 0xffffff);
                if(random.nextDouble() < SHIFT_CHANCE && sourcePalette.colors.length > 1)
                    rank = Math.max(0, Math.min(sourcePalette.colors.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                image.setRGB(x, y, alpha << 24 | table[rank]);
            }
        }
        return image;
    }

    private BufferedImage loadTexture(ResourceLocation location){
        ResourceLocation fullLocation = ResourceLocation.fromNamespaceAndPath(location.getNamespace(), "textures/" + location.getPath() + ".png");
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

    private byte[] loadMetadata(ResourceLocation location){
        ResourceLocation metadataLocation = ResourceLocation.fromNamespaceAndPath(location.getNamespace(), "textures/" + location.getPath() + ".png.mcmeta");
        if(!TextureMappingTool.exists(metadataLocation))
            return null;
        try(InputStream stream = TextureMappingTool.getResource(metadataLocation).open()){
            return stream.readAllBytes();
        }catch(Exception e){
            throw new RuntimeException("Encountered an exception when trying to load texture metadata: " + metadataLocation, e);
        }
    }

    private void saveMetadata(CachedOutput cache, byte[] metadata, Path path){
        try{
            cache.writeIfNeeded(path, metadata, Hashing.sha1().hashBytes(metadata));
        }catch(IOException e){
            Rechiseled.LOGGER.error("Failed to save texture metadata to '" + path + "'!", e);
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

    // The distinct opaque colors of a texture sorted by luminance, and the number of pixels using each color
    private static class Palette {

        private final int[] colors, counts;
        private final Map<Integer,Integer> rankOf = new HashMap<>();
        private final double total;

        private Palette(BufferedImage image){
            Map<Integer,Integer> colorCounts = new HashMap<>();
            for(int y = 0; y < image.getHeight(); y++){
                for(int x = 0; x < image.getWidth(); x++){
                    int color = image.getRGB(x, y);
                    if(color >>> 24 > 0)
                        colorCounts.merge(color & 0xffffff, 1, Integer::sum);
                }
            }
            List<Integer> sorted = new ArrayList<>(colorCounts.keySet());
            sorted.sort(Comparator.comparingDouble(Palette::luminance).thenComparingInt(color -> color));
            this.colors = new int[sorted.size()];
            this.counts = new int[sorted.size()];
            int total = 0;
            for(int i = 0; i < sorted.size(); i++){
                this.colors[i] = sorted.get(i);
                this.counts[i] = colorCounts.get(sorted.get(i));
                this.rankOf.put(this.colors[i], i);
                total += this.counts[i];
            }
            this.total = total;
        }

        private static double luminance(int color){
            return 0.299 * (color >> 16 & 0xff) + 0.587 * (color >> 8 & 0xff) + 0.114 * (color & 0xff);
        }

        private double[] positions(){
            double[] positions = new double[this.counts.length];
            int before = 0;
            for(int i = 0; i < this.counts.length; i++){
                positions[i] = (before + this.counts[i] / 2d) / this.total;
                before += this.counts[i];
            }
            return positions;
        }

        private int[] createTable(Palette target){
            double[] targetPositions = target.positions();
            double[] positions = this.positions();
            int[] table = new int[this.colors.length];
            for(int i = 0; i < table.length; i++)
                table[i] = target.colorAt(targetPositions, positions[i]);
            return table;
        }

        private int colorAt(double[] positions, double t){
            if(t <= positions[0])
                return this.colors[0];
            for(int i = 1; i < this.colors.length; i++){
                if(t <= positions[i]){
                    double f = (t - positions[i - 1]) / (positions[i] - positions[i - 1]);
                    return mix(this.colors[i - 1], this.colors[i], f);
                }
            }
            return this.colors[this.colors.length - 1];
        }

        private static int mix(int first, int second, double f){
            int red = (int)Math.rint((first >> 16 & 0xff) * (1 - f) + (second >> 16 & 0xff) * f);
            int green = (int)Math.rint((first >> 8 & 0xff) * (1 - f) + (second >> 8 & 0xff) * f);
            int blue = (int)Math.rint((first & 0xff) * (1 - f) + (second & 0xff) * f);
            return red << 16 | green << 8 | blue;
        }
    }
}
