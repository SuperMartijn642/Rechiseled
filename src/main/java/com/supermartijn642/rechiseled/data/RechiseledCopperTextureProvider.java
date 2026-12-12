package com.supermartijn642.rechiseled.data;

import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.texture.TextureMappingTool;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.*;

/**
 * Generates the exposed, weathered, and oxidized versions of the copper block textures by mapping the colors of the
 * orange textures onto the colors of the vanilla cut copper textures of the matching stage.
 */
public class RechiseledCopperTextureProvider implements DataProvider {

    private static final String SEED = "642";
    private static final List<String> TEXTURES = List.of("bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth");
    private static final List<String> STAGES = List.of("exposed", "weathered", "oxidized");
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
    public void run(HashCache cache) throws IOException{
        Path path = this.generator.getOutputFolder();

        Map<String,Palette> palettes = new HashMap<>();
        for(String stage : STAGES)
            palettes.put(stage, new Palette(loadImage(new ResourceLocation("minecraft", "textures/block/" + stage + "_cut_copper.png"))));

        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            ResourceLocation source = Rechiseled.identifier("textures/block/" + name + ".png");
            BufferedImage image = loadImage(source);
            Palette sourcePalette = new Palette(image);

            for(String stage : STAGES){
                BufferedImage result = convert(image, sourcePalette, palettes.get(stage), name + ":" + stage);
                String output = stage + "_" + name;
                save(cache, toBytes(result), path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + output + ".png"));

                // Copy the animation metadata
                ResourceLocation metadata = Rechiseled.identifier("textures/block/" + name + ".png.mcmeta");
                if(TextureMappingTool.exists(metadata))
                    save(cache, readBytes(metadata), path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + output + ".png.mcmeta"));
            }
        }
    }

    private static BufferedImage convert(BufferedImage image, Palette sourcePalette, Palette stagePalette, String randomName){
        List<Integer> colors = sourcePalette.colors;
        List<Integer> table = sourcePalette.map(stagePalette);
        Random random = new Random((SEED + ":" + randomName).hashCode());

        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int argb = image.getRGB(x, y);
                int alpha = argb >>> 24;
                if(alpha == 0){
                    result.setRGB(x, y, argb);
                    continue;
                }

                int rank = colors.indexOf(argb & 0xffffff);
                // Drawn for every pixel so the stream does not depend on the data
                double roll = random.nextDouble();
                if(roll < SHIFT_CHANCE && colors.size() > 1)
                    rank = Math.max(0, Math.min(colors.size() - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                result.setRGB(x, y, (alpha << 24) | table.get(rank));
            }
        }
        return result;
    }

    private static BufferedImage loadImage(ResourceLocation location){
        if(!TextureMappingTool.exists(location))
            throw new IllegalStateException("Could not find existing texture: " + location);

        BufferedImage image;
        try(Resource resource = TextureMappingTool.getResource(location)){
            image = ImageIO.read(resource.getInputStream());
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

    private static byte[] readBytes(ResourceLocation location) throws IOException{
        try(Resource resource = TextureMappingTool.getResource(location); InputStream stream = resource.getInputStream()){
            return stream.readAllBytes();
        }
    }

    private static byte[] toBytes(BufferedImage image) throws IOException{
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        ImageIO.write(image, "png", stream);
        return stream.toByteArray();
    }

    private static void save(HashCache cache, byte[] bytes, Path path) throws IOException{
        String hash = SHA1.hashBytes(bytes).toString();
        if(!Objects.equals(cache.getHash(path), hash) || !Files.exists(path)){
            Files.createDirectories(path.getParent());

            try(OutputStream outputStream = Files.newOutputStream(path)){
                outputStream.write(bytes);
            }
        }

        cache.putNew(path, hash);
    }

    /**
     * The distinct opaque colors of a texture, darkest first, and the number of pixels with each color.
     */
    private static class Palette {

        private final List<Integer> colors = new ArrayList<>();
        private final List<Integer> counts = new ArrayList<>();

        private Palette(BufferedImage image){
            Map<Integer,Integer> pixelCounts = new HashMap<>();
            for(int y = 0; y < image.getHeight(); y++){
                for(int x = 0; x < image.getWidth(); x++){
                    int argb = image.getRGB(x, y);
                    if((argb >>> 24) != 0)
                        pixelCounts.merge(argb & 0xffffff, 1, Integer::sum);
                }
            }
            this.colors.addAll(pixelCounts.keySet());
            this.colors.sort(Comparator.comparingDouble(Palette::luminance).thenComparingInt(color -> color));
            for(int color : this.colors)
                this.counts.add(pixelCounts.get(color));
        }

        private static double luminance(int color){
            return 0.299 * (color >> 16 & 0xff) + 0.587 * (color >> 8 & 0xff) + 0.114 * (color & 0xff);
        }

        private List<Double> positions(){
            double total = 0;
            for(int count : this.counts)
                total += count;
            List<Double> positions = new ArrayList<>();
            double before = 0;
            for(int count : this.counts){
                positions.add((before + count / 2d) / total);
                before += count;
            }
            return positions;
        }

        /**
         * Maps each color of this palette to the color of {@code target} at the same share of pixels.
         */
        private List<Integer> map(Palette target){
            List<Double> targetPositions = target.positions();
            List<Integer> table = new ArrayList<>();
            for(double position : this.positions())
                table.add(target.colorAt(targetPositions, position));
            return table;
        }

        private int colorAt(List<Double> positions, double position){
            if(position <= positions.get(0))
                return this.colors.get(0);
            for(int i = 1; i < this.colors.size(); i++){
                if(position <= positions.get(i)){
                    double factor = (position - positions.get(i - 1)) / (positions.get(i) - positions.get(i - 1));
                    int result = 0;
                    for(int shift = 16; shift >= 0; shift -= 8){
                        int from = this.colors.get(i - 1) >> shift & 0xff;
                        int to = this.colors.get(i) >> shift & 0xff;
                        result |= (int)Math.round(from * (1 - factor) + to * factor) << shift;
                    }
                    return result;
                }
            }
            return this.colors.get(this.colors.size() - 1);
        }
    }
}
