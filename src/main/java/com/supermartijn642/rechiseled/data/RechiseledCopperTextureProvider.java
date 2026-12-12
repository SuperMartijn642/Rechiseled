package com.supermartijn642.rechiseled.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.supermartijn642.core.util.Pair;
import com.supermartijn642.rechiseled.Rechiseled;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.SimpleResource;
import net.minecraftforge.common.data.ExistingFileHelper;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.List;

/**
 * Generates the exposed, weathered, and oxidized versions of the copper block textures by mapping the colors of the
 * original textures onto the colors of vanilla's cut copper stages.
 */
public class RechiseledCopperTextureProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

    private static final int SEED = 642;
    private static final double SHIFT_CHANCE = 0.12;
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
    public void run(HashCache cache) throws IOException{
        // Get the colors of vanilla's stages
        List<Palette> palettes = new ArrayList<>();
        for(String stage : STAGES)
            palettes.add(createPalette(this.loadTexture(new ResourceLocation("minecraft", "block/" + stage + "_cut_copper")).left()));

        Path path = this.generator.getOutputFolder();
        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            Pair<BufferedImage,JsonObject> source = this.loadTexture(Rechiseled.identifier("block/" + name));
            for(int i = 0; i < STAGES.size(); i++){
                String stage = STAGES.get(i);
                String outputLocation = "block/" + stage + "_" + name;
                this.existingFileHelper.trackGenerated(Rechiseled.identifier(outputLocation), PackType.CLIENT_RESOURCES, ".png", "textures");

                BufferedImage image = convert(source.left(), palettes.get(i), name, stage);
                saveTexture(cache, image, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png"));
                if(source.right() != null)
                    DataProvider.save(GSON, cache, source.right(), path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png.mcmeta"));
            }
        }
    }

    private static BufferedImage convert(BufferedImage source, Palette target, String name, String stage){
        Palette palette = createPalette(source);
        Map<Integer,Integer> ranks = new HashMap<>();
        for(int i = 0; i < palette.colors().size(); i++)
            ranks.put(palette.colors().get(i), i);
        int[] table = createTable(palette, target);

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

                int rank = ranks.get(argb & 0xffffff);
                // Always draw a number, so the stream does not depend on the colors
                double roll = random.nextDouble();
                if(roll < SHIFT_CHANCE && table.length > 1)
                    rank = Math.max(0, Math.min(table.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                image.setRGB(x, y, (alpha << 24) | table[rank]);
            }
        }
        return image;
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
        // Darkest color first
        List<Integer> colors = new ArrayList<>(counts.keySet());
        colors.sort(Comparator.<Integer>comparingDouble(RechiseledCopperTextureProvider::luminance).thenComparingInt(color -> color));
        int[] colorCounts = new int[colors.size()];
        for(int i = 0; i < colorCounts.length; i++)
            colorCounts[i] = counts.get(colors.get(i));
        return new Palette(colors, colorCounts);
    }

    private static double luminance(int color){
        return 0.299 * (color >> 16 & 255) + 0.587 * (color >> 8 & 255) + 0.114 * (color & 255);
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

    /**
     * For each color of {@code source} gets the color of {@code target} at the same share of pixels.
     */
    private static int[] createTable(Palette source, Palette target){
        double[] sourcePositions = quantilePositions(source.counts());
        double[] targetPositions = quantilePositions(target.counts());
        int[] table = new int[sourcePositions.length];
        for(int i = 0; i < table.length; i++)
            table[i] = quantileColor(target, targetPositions, sourcePositions[i]);
        return table;
    }

    private static int quantileColor(Palette palette, double[] positions, double t){
        List<Integer> colors = palette.colors();
        if(t <= positions[0])
            return colors.get(0);
        for(int i = 1; i < colors.size(); i++){
            if(t <= positions[i]){
                double f = (t - positions[i - 1]) / (positions[i] - positions[i - 1]);
                int color = 0;
                for(int shift = 16; shift >= 0; shift -= 8){
                    double previous = colors.get(i - 1) >> shift & 255, next = colors.get(i) >> shift & 255;
                    color |= (int)Math.rint(previous * (1 - f) + next * f) << shift;
                }
                return color;
            }
        }
        return colors.get(colors.size() - 1);
    }

    private Pair<BufferedImage,JsonObject> loadTexture(ResourceLocation location){
        if(!this.existingFileHelper.exists(location, PackType.CLIENT_RESOURCES, ".png", "textures"))
            throw new IllegalStateException("Could not find existing texture: " + location);

        BufferedImage image;
        JsonObject metadata;
        try(Resource resource = this.existingFileHelper.getResource(location, PackType.CLIENT_RESOURCES, ".png", "textures")){
            image = ImageIO.read(resource.getInputStream());
            resource.getMetadata(AnimationMetadataSection.SERIALIZER);
            metadata = resource instanceof SimpleResource ? ((SimpleResource)resource).metadata : null;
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

    private static void saveTexture(HashCache cache, BufferedImage image, Path path){
        try{
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "png", byteArrayOutputStream);
            byte[] bytes = byteArrayOutputStream.toByteArray();
            String hash = SHA1.hashBytes(bytes).toString();
            if(!Objects.equals(cache.getHash(path), hash) || !Files.exists(path)){
                Files.createDirectories(path.getParent());

                try(OutputStream outputStream = Files.newOutputStream(path)){
                    outputStream.write(bytes);
                }
            }

            cache.putNew(path, hash);
        }catch(IOException e){
            throw new RuntimeException("Failed to save texture '" + path + "'!", e);
        }
    }

    private record Palette(List<Integer> colors, int[] counts) {
    }
}
