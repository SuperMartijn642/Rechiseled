package com.supermartijn642.rechiseled.data;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.texture.TextureMappingTool;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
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
import java.util.*;
import java.util.List;

public class RechiseledCopperTextureProvider implements DataProvider {

    private static final int SEED = 642;
    private static final String TEXTURE_PREFIX = "copper_block_";
    private static final String[] TEXTURES = {"bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth"};
    private static final String[] STAGES = {"exposed", "weathered", "oxidized"};
    // Chance per pixel to move one source color rank up or down
    private static final double SHIFT_CHANCE = 0.12;

    private final DataGenerator generator;

    public RechiseledCopperTextureProvider(DataGenerator generator){
        this.generator = generator;
    }

    @Override
    public String getName(){
        return "Copper Block Textures: " + Rechiseled.MODID;
    }

    @Override
    public void run(CachedOutput cache) throws IOException{
        Path path = this.generator.getOutputFolder();

        // Palettes of the vanilla stages
        Map<String,Palette> palettes = new HashMap<>();
        for(String stage : STAGES)
            palettes.put(stage, new Palette(loadTexture(new ResourceLocation("minecraft", "block/" + stage + "_cut_copper"))));

        for(String texture : TEXTURES){
            String name = TEXTURE_PREFIX + texture;
            BufferedImage source = loadTexture(Rechiseled.identifier("block/" + name));
            JsonElement metadata = loadMetadata(Rechiseled.identifier("block/" + name));
            Palette sourcePalette = new Palette(source);
            for(String stage : STAGES){
                BufferedImage image = convert(source, sourcePalette, name, stage, palettes.get(stage));
                String outputName = stage + "_" + name;
                saveTexture(cache, image, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputName + ".png"));
                if(metadata != null)
                    DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputName + ".png.mcmeta"));
            }
        }
    }

    private static BufferedImage convert(BufferedImage source, Palette sourcePalette, String name, String stage, Palette stagePalette){
        int[] table = createRankTable(sourcePalette, stagePalette);
        Map<Integer,Integer> rankOf = new HashMap<>();
        for(int i = 0; i < sourcePalette.colors.length; i++)
            rankOf.put(sourcePalette.colors[i], i);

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
                int rank = rankOf.get(argb & 0xffffff);
                // Roll for every pixel so the random stream does not depend on the data
                double roll = random.nextDouble();
                if(roll < SHIFT_CHANCE && sourcePalette.colors.length > 1)
                    rank = Math.max(0, Math.min(sourcePalette.colors.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                image.setRGB(x, y, (alpha << 24) | table[rank]);
            }
        }
        return image;
    }

    /**
     * For each source color, finds the stage color at the same pixel quantile.
     */
    private static int[] createRankTable(Palette source, Palette stage){
        double[] stagePositions = quantilePositions(stage.counts);
        double[] sourcePositions = quantilePositions(source.counts);
        int[] table = new int[source.colors.length];
        for(int i = 0; i < table.length; i++)
            table[i] = quantileColor(stage.colors, stagePositions, sourcePositions[i]);
        return table;
    }

    private static double[] quantilePositions(int[] counts){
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

    private static int quantileColor(int[] palette, double[] positions, double t){
        if(t <= positions[0])
            return palette[0];
        for(int i = 1; i < palette.length; i++){
            if(t <= positions[i]){
                double f = (t - positions[i - 1]) / (positions[i] - positions[i - 1]);
                int color = 0;
                for(int shift = 16; shift >= 0; shift -= 8){
                    int from = (palette[i - 1] >> shift) & 0xff;
                    int to = (palette[i] >> shift) & 0xff;
                    color |= (int)Math.round(from * (1 - f) + to * f) << shift;
                }
                return color;
            }
        }
        return palette[palette.length - 1];
    }

    private static double luminance(int color){
        return 0.299 * ((color >> 16) & 0xff) + 0.587 * ((color >> 8) & 0xff) + 0.114 * (color & 0xff);
    }

    private static BufferedImage loadTexture(ResourceLocation location){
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

    private static JsonElement loadMetadata(ResourceLocation location){
        ResourceLocation metadataLocation = new ResourceLocation(location.getNamespace(), "textures/" + location.getPath() + ".png.mcmeta");
        if(!TextureMappingTool.exists(metadataLocation))
            return null;

        try(BufferedReader reader = TextureMappingTool.getResource(metadataLocation).openAsReader()){
            return JsonParser.parseReader(reader);
        }catch(Exception e){
            throw new RuntimeException("Encountered an exception when trying to load texture metadata: " + metadataLocation, e);
        }
    }

    private static void saveTexture(CachedOutput cache, BufferedImage image, Path path){
        try{
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "png", byteArrayOutputStream);
            byte[] bytes = byteArrayOutputStream.toByteArray();
            HashCode hash = Hashing.sha1().hashBytes(bytes);
            cache.writeIfNeeded(path, bytes, hash);
        }catch(IOException e){
            Rechiseled.LOGGER.error("Failed to save texture '" + path + "'!", e);
        }
    }

    /**
     * The distinct opaque colors of a texture, darkest first, with their pixel counts.
     */
    private static class Palette {

        private final int[] colors;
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
            List<Integer> sorted = new ArrayList<>(colorCounts.keySet());
            sorted.sort(Comparator.<Integer>comparingDouble(RechiseledCopperTextureProvider::luminance).thenComparingInt(color -> color));
            this.colors = new int[sorted.size()];
            this.counts = new int[sorted.size()];
            for(int i = 0; i < this.colors.length; i++){
                this.colors[i] = sorted.get(i);
                this.counts[i] = colorCounts.get(this.colors[i]);
            }
        }
    }
}
