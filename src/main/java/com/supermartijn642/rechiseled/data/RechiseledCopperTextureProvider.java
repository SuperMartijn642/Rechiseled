package com.supermartijn642.rechiseled.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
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
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class RechiseledCopperTextureProvider implements DataProvider {

    private static final String SEED = "642";
    private static final String[] SHAPES = {"bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth"};
    private static final String[] STAGES = {"exposed", "weathered", "oxidized"};
    // Chance per pixel to move one color rank up or down
    private static final double SHIFT_CHANCE = 0.12;

    private final FabricPackOutput generator;

    public RechiseledCopperTextureProvider(FabricPackOutput generator){
        this.generator = generator;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache){
        List<CompletableFuture<?>> tasks = new ArrayList<>();
        Path path = this.generator.getOutputFolder();

        List<Palette> palettes = new ArrayList<>();
        for(String stage : STAGES)
            palettes.add(new Palette(loadTexture(Identifier.withDefaultNamespace("block/" + stage + "_cut_copper"))));

        for(String shape : SHAPES){
            String name = "copper_block_" + shape;
            Identifier source = Rechiseled.identifier("block/" + name);
            BufferedImage image = loadTexture(source);
            Palette palette = new Palette(image);

            for(int stage = 0; stage < STAGES.length; stage++){
                int[] table = createColorTable(palette, palettes.get(stage));
                BufferedImage output = convert(image, palette, table, new Random((SEED + ":" + name + ":" + STAGES[stage] + ":a").hashCode()));
                String outputName = STAGES[stage] + "_" + name;
                tasks.add(saveTexture(cache, output, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputName + ".png")));

                // Copy the metadata
                Identifier metadataLocation = Rechiseled.identifier("textures/block/" + name + ".png.mcmeta");
                if(TextureMappingTool.exists(metadataLocation)){
                    try(InputStream stream = TextureMappingTool.getResource(metadataLocation).open()){
                        byte[] metadata = stream.readAllBytes();
                        Path metadataPath = path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputName + ".png.mcmeta");
                        tasks.add(CompletableFuture.runAsync(() -> {
                            try{
                                cache.writeIfNeeded(metadataPath, metadata, Hashing.sha1().hashBytes(metadata));
                            }catch(IOException e){
                                LOGGER.error("Couldn't save texture metadata to {}", metadataPath, e);
                            }
                        }, Util.backgroundExecutor()));
                    }catch(IOException e){
                        throw new RuntimeException("Encountered an exception when trying to load texture metadata: " + metadataLocation, e);
                    }
                }
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static BufferedImage loadTexture(Identifier location){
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

    private static int[] createColorTable(Palette source, Palette target){
        double[] sourcePositions = source.quantilePositions();
        double[] targetPositions = target.quantilePositions();
        int[] table = new int[source.colors.size()];
        for(int i = 0; i < table.length; i++)
            table[i] = target.colorAt(targetPositions, sourcePositions[i]);
        return table;
    }

    private static BufferedImage convert(BufferedImage image, Palette palette, int[] table, Random random){
        BufferedImage output = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int color = image.getRGB(x, y);
                int alpha = color >>> 24;
                if(alpha == 0){
                    output.setRGB(x, y, color);
                    continue;
                }
                int rank = palette.colors.indexOf(color & 0xffffff);
                // Always draw a roll, so the result does not depend on the colors in the texture
                if(random.nextDouble() < SHIFT_CHANCE && palette.colors.size() > 1)
                    rank = Math.max(0, Math.min(palette.colors.size() - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                output.setRGB(x, y, alpha << 24 | table[rank]);
            }
        }
        return output;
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
        return "Copper Block Stage Textures: " + Rechiseled.MODID;
    }

    // The distinct opaque colors of a texture, darkest first, and how often each is used
    private static class Palette {

        private final List<Integer> colors = new ArrayList<>();
        private final List<Integer> counts = new ArrayList<>();

        private Palette(BufferedImage image){
            Map<Integer,Integer> usage = new HashMap<>();
            for(int y = 0; y < image.getHeight(); y++){
                for(int x = 0; x < image.getWidth(); x++){
                    int color = image.getRGB(x, y);
                    if(color >>> 24 > 0)
                        usage.merge(color & 0xffffff, 1, Integer::sum);
                }
            }
            this.colors.addAll(usage.keySet());
            this.colors.sort((a, b) -> {
                int result = Double.compare(luminance(a), luminance(b));
                return result != 0 ? result : Integer.compare(a, b);
            });
            for(int color : this.colors)
                this.counts.add(usage.get(color));
        }

        private static double luminance(int color){
            return 0.299 * (color >> 16 & 0xff) + 0.587 * (color >> 8 & 0xff) + 0.114 * (color & 0xff);
        }

        // Position of each color in 0..1 by the share of pixels, so rare colors stay rare
        private double[] quantilePositions(){
            double total = 0;
            for(int count : this.counts)
                total += count;
            double[] positions = new double[this.counts.size()];
            double before = 0;
            for(int i = 0; i < positions.length; i++){
                positions[i] = (before + this.counts.get(i) / 2d) / total;
                before += this.counts.get(i);
            }
            return positions;
        }

        private int colorAt(double[] positions, double position){
            if(position <= positions[0])
                return this.colors.get(0);
            for(int i = 1; i < positions.length; i++){
                if(position <= positions[i]){
                    double fraction = (position - positions[i - 1]) / (positions[i] - positions[i - 1]);
                    int low = this.colors.get(i - 1), high = this.colors.get(i);
                    int red = (int)Math.round((low >> 16 & 0xff) * (1 - fraction) + (high >> 16 & 0xff) * fraction);
                    int green = (int)Math.round((low >> 8 & 0xff) * (1 - fraction) + (high >> 8 & 0xff) * fraction);
                    int blue = (int)Math.round((low & 0xff) * (1 - fraction) + (high & 0xff) * fraction);
                    return red << 16 | green << 8 | blue;
                }
            }
            return this.colors.get(this.colors.size() - 1);
        }
    }
}
