package com.supermartijn642.rechiseled.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.texture.TextureMappingTool;
import net.minecraft.Util;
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
import java.util.concurrent.CompletableFuture;

public class RechiseledCopperTextureProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();
    private static final int SEED = 642;
    private static final double SHIFT_CHANCE = 0.12;
    private static final List<String> TEXTURES = List.of(
        "bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth"
    );
    private static final List<String> STAGES = List.of("exposed", "weathered", "oxidized");

    private final DataGenerator generator;

    public RechiseledCopperTextureProvider(DataGenerator generator){
        this.generator = generator;
    }

    @Override
    public String getName(){
        return "Copper Textures: " + Rechiseled.MODID;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache){
        List<CompletableFuture<?>> tasks = new ArrayList<>();
        Path path = this.generator.getPackOutput().getOutputFolder();

        // Get the palettes of the vanilla stages
        Map<String,Palette> palettes = new HashMap<>();
        for(String stage : STAGES)
            palettes.put(stage, new Palette(loadTexture(ResourceLocation.withDefaultNamespace("block/" + stage + "_cut_copper"))));

        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            ResourceLocation location = Rechiseled.identifier("block/" + name);
            BufferedImage source = loadTexture(location);
            JsonObject metadata = loadMetadata(location);

            Map<String,BufferedImage> stages = convert(source, name, palettes);
            for(Map.Entry<String,BufferedImage> entry : stages.entrySet()){
                String outputLocation = "block/" + entry.getKey() + "_" + name;
                tasks.add(saveTexture(cache, entry.getValue(), path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png")));
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static Map<String,BufferedImage> convert(BufferedImage source, String name, Map<String,Palette> palettes){
        Palette sourcePalette = new Palette(source);
        Map<String,BufferedImage> result = new LinkedHashMap<>();
        for(String stage : STAGES){
            // Map every color of the source to the color of the stage with the same share of pixels
            Palette stagePalette = palettes.get(stage);
            int[] table = new int[sourcePalette.colors.length];
            for(int i = 0; i < table.length; i++)
                table[i] = stagePalette.colorAt(sourcePalette.positions[i]);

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
                    int rank = sourcePalette.rankOf.get(argb & 0xffffff);
                    // Drawn for every pixel so the stream does not depend on the data
                    double roll = random.nextDouble();
                    if(roll < SHIFT_CHANCE && table.length > 1)
                        rank = Math.max(0, Math.min(table.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                    image.setRGB(x, y, alpha << 24 | table[rank]);
                }
            }
            result.put(stage, image);
        }
        return result;
    }

    private static BufferedImage loadTexture(ResourceLocation location){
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

    private static JsonObject loadMetadata(ResourceLocation location){
        ResourceLocation metadataLocation = ResourceLocation.fromNamespaceAndPath(location.getNamespace(), "textures/" + location.getPath() + ".png.mcmeta");
        if(!TextureMappingTool.exists(metadataLocation))
            return null;
        try(BufferedReader reader = TextureMappingTool.getResource(metadataLocation).openAsReader()){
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
                LOGGER.error("Failed to save texture to '{}'!", path, e);
            }
        }, Util.backgroundExecutor());
    }

    private static class Palette {

        private final int[] colors;
        private final double[] positions;
        private final Map<Integer,Integer> rankOf = new HashMap<>();

        private Palette(BufferedImage image){
            Map<Integer,Integer> counts = new HashMap<>();
            for(int y = 0; y < image.getHeight(); y++){
                for(int x = 0; x < image.getWidth(); x++){
                    int argb = image.getRGB(x, y);
                    if((argb >>> 24) > 0)
                        counts.merge(argb & 0xffffff, 1, Integer::sum);
                }
            }

            List<Integer> sorted = new ArrayList<>(counts.keySet());
            sorted.sort(Comparator.<Integer>comparingDouble(Palette::luminance).thenComparingInt(color -> color));
            this.colors = new int[sorted.size()];
            this.positions = new double[sorted.size()];
            double total = 0;
            for(int count : counts.values())
                total += count;
            double before = 0;
            for(int i = 0; i < this.colors.length; i++){
                int color = sorted.get(i);
                int count = counts.get(color);
                this.colors[i] = color;
                this.positions[i] = (before + count / 2d) / total;
                this.rankOf.put(color, i);
                before += count;
            }
        }

        private static double luminance(int color){
            return 0.299 * (color >> 16 & 0xff) + 0.587 * (color >> 8 & 0xff) + 0.114 * (color & 0xff);
        }

        private int colorAt(double position){
            if(position <= this.positions[0])
                return this.colors[0];
            for(int i = 1; i < this.colors.length; i++){
                if(position <= this.positions[i]){
                    double fraction = (position - this.positions[i - 1]) / (this.positions[i] - this.positions[i - 1]);
                    int result = 0;
                    for(int shift = 16; shift >= 0; shift -= 8){
                        int from = this.colors[i - 1] >> shift & 0xff;
                        int to = this.colors[i] >> shift & 0xff;
                        result |= (int)Math.round(from * (1 - fraction) + to * fraction) << shift;
                    }
                    return result;
                }
            }
            return this.colors[this.colors.length - 1];
        }
    }
}
