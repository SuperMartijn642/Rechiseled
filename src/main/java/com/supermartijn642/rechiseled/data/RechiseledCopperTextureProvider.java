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

public class RechiseledCopperTextureProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

    private static final String SEED = "642";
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
        Path path = this.generator.getOutputFolder();

        // Load the palettes of the vanilla stages
        Map<String,Palette> stagePalettes = new HashMap<>();
        for(String stage : STAGES)
            stagePalettes.put(stage, Palette.of(this.loadTexture(new ResourceLocation("minecraft", "block/" + stage + "_cut_copper")).left()));

        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            Pair<BufferedImage,JsonObject> source = this.loadTexture(Rechiseled.identifier("block/" + name));
            Palette sourcePalette = Palette.of(source.left());
            for(String stage : STAGES){
                String outputLocation = "block/" + stage + "_" + name;
                BufferedImage image = convert(source.left(), sourcePalette, stagePalettes.get(stage), name + ":" + stage);
                saveTexture(cache, image, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png"));
                if(source.right() != null)
                    DataProvider.save(GSON, cache, source.right(), path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png.mcmeta"));
                this.existingFileHelper.trackGenerated(Rechiseled.identifier(outputLocation), PackType.CLIENT_RESOURCES, ".png", "textures");
            }
        }
    }

    private static BufferedImage convert(BufferedImage source, Palette sourcePalette, Palette stagePalette, String seed){
        int[] colors = sourcePalette.colors();
        Map<Integer,Integer> ranks = new HashMap<>();
        for(int i = 0; i < colors.length; i++)
            ranks.put(colors[i], i);

        // Map each source color to the color of the stage at the same position
        double[] sourcePositions = sourcePalette.positions();
        double[] stagePositions = stagePalette.positions();
        int[] table = new int[colors.length];
        for(int i = 0; i < table.length; i++)
            table[i] = quantileColor(stagePalette.colors(), stagePositions, sourcePositions[i]);

        Random random = new Random((SEED + ":" + seed).hashCode());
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
                // Randomly move some pixels one color up or down
                if(random.nextDouble() < SHIFT_CHANCE && colors.length > 1)
                    rank = Math.max(0, Math.min(colors.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                image.setRGB(x, y, alpha << 24 | table[rank]);
            }
        }
        return image;
    }

    private static int quantileColor(int[] palette, double[] positions, double t){
        if(t <= positions[0])
            return palette[0];
        for(int i = 1; i < palette.length; i++){
            if(t <= positions[i]){
                double fraction = (t - positions[i - 1]) / (positions[i] - positions[i - 1]);
                int red = (int)Math.round(channel(palette[i - 1], 16) * (1 - fraction) + channel(palette[i], 16) * fraction);
                int green = (int)Math.round(channel(palette[i - 1], 8) * (1 - fraction) + channel(palette[i], 8) * fraction);
                int blue = (int)Math.round(channel(palette[i - 1], 0) * (1 - fraction) + channel(palette[i], 0) * fraction);
                return red << 16 | green << 8 | blue;
            }
        }
        return palette[palette.length - 1];
    }

    private static int channel(int color, int shift){
        return color >> shift & 0xff;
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

    private static void saveTexture(HashCache cache, BufferedImage image, Path path) throws IOException{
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
    }

    // The distinct opaque colors of a texture, darkest first, with the number of pixels using each color
    private record Palette(int[] colors, int[] counts) {

        private static Palette of(BufferedImage image){
            Map<Integer,Integer> counts = new HashMap<>();
            for(int y = 0; y < image.getHeight(); y++){
                for(int x = 0; x < image.getWidth(); x++){
                    int argb = image.getRGB(x, y);
                    if(argb >>> 24 > 0)
                        counts.merge(argb & 0xffffff, 1, Integer::sum);
                }
            }
            List<Integer> colors = new ArrayList<>(counts.keySet());
            colors.sort(Comparator.comparingDouble((Integer color) -> 0.299 * channel(color, 16) + 0.587 * channel(color, 8) + 0.114 * channel(color, 0)).thenComparingInt(color -> color));
            int[] colorArray = new int[colors.size()];
            int[] countArray = new int[colors.size()];
            for(int i = 0; i < colorArray.length; i++){
                colorArray[i] = colors.get(i);
                countArray[i] = counts.get(colors.get(i));
            }
            return new Palette(colorArray, countArray);
        }

        private double[] positions(){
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
    }
}
