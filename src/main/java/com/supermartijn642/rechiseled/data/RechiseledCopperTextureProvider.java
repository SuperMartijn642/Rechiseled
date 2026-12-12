package com.supermartijn642.rechiseled.data;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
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
    private static final double SHIFT_CHANCE = 0.12;
    private static final String[] STAGES = {"exposed", "weathered", "oxidized"};
    private static final String[] TEXTURES = {"bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth"};

    private final FabricDataOutput output;

    public RechiseledCopperTextureProvider(FabricDataOutput output){
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache){
        // Load the palettes of vanilla's stages
        Palette[] stagePalettes = new Palette[STAGES.length];
        for(int i = 0; i < STAGES.length; i++)
            stagePalettes[i] = new Palette(this.loadTexture(ResourceLocation.withDefaultNamespace("block/" + STAGES[i] + "_cut_copper")));

        List<CompletableFuture<?>> tasks = new ArrayList<>();
        Path path = this.output.getOutputFolder();
        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            ResourceLocation location = Rechiseled.identifier("block/" + name);
            BufferedImage source = this.loadTexture(location);
            JsonObject metadata = this.loadMetadata(location);
            Palette sourcePalette = new Palette(source);

            for(int stage = 0; stage < STAGES.length; stage++){
                int[] table = sourcePalette.createTable(stagePalettes[stage]);
                BufferedImage image = this.createStage(source, sourcePalette, table, name + ":" + STAGES[stage]);

                String outputName = STAGES[stage] + "_" + name;
                tasks.add(saveTexture(cache, image, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputName + ".png")));
                if(metadata != null)
                    tasks.add(DataProvider.saveStable(cache, metadata, path.resolve("assets/" + Rechiseled.MODID + "/textures/block/" + outputName + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private BufferedImage createStage(BufferedImage source, Palette sourcePalette, int[] table, String seedName){
        Random random = new Random((SEED + ":" + seedName + ":a").hashCode());
        BufferedImage image = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for(int y = 0; y < source.getHeight(); y++){
            for(int x = 0; x < source.getWidth(); x++){
                int color = source.getRGB(x, y);
                int alpha = color >>> 24;
                if(alpha == 0){
                    image.setRGB(x, y, color);
                    continue;
                }

                int rank = sourcePalette.rankOf(color & 0xffffff);
                // Always draw the roll, so the stream does not depend on the colors
                double roll = random.nextDouble();
                if(roll < SHIFT_CHANCE && sourcePalette.colors.length > 1)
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

    private JsonObject loadMetadata(ResourceLocation location){
        ResourceLocation metadataLocation = ResourceLocation.fromNamespaceAndPath(location.getNamespace(), "textures/" + location.getPath() + ".png.mcmeta");
        if(!TextureMappingTool.exists(metadataLocation))
            return null;

        try(BufferedReader reader = TextureMappingTool.getResource(metadataLocation).openAsReader()){
            return GSON.fromJson(reader, JsonObject.class);
        }catch(Exception e){
            throw new RuntimeException("Encountered an exception when trying to load texture metadata: " + metadataLocation, e);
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

    @Override
    public String getName(){
        return "Copper Textures: " + Rechiseled.MODID;
    }

    private static class Palette {

        private final int[] colors;
        private final double[] positions;
        private final Map<Integer,Integer> ranks = new HashMap<>();

        private Palette(BufferedImage image){
            Map<Integer,Integer> counts = new HashMap<>();
            int total = 0;
            for(int y = 0; y < image.getHeight(); y++){
                for(int x = 0; x < image.getWidth(); x++){
                    int color = image.getRGB(x, y);
                    if(color >>> 24 == 0)
                        continue;
                    counts.merge(color & 0xffffff, 1, Integer::sum);
                    total++;
                }
            }

            List<Integer> sorted = new ArrayList<>(counts.keySet());
            sorted.sort(Comparator.<Integer>comparingDouble(Palette::luminance).thenComparingInt(color -> color));
            this.colors = new int[sorted.size()];
            this.positions = new double[sorted.size()];
            int before = 0;
            for(int i = 0; i < this.colors.length; i++){
                int count = counts.get(sorted.get(i));
                this.colors[i] = sorted.get(i);
                this.positions[i] = (before + count / 2d) / total;
                this.ranks.put(this.colors[i], i);
                before += count;
            }
        }

        private static double luminance(int color){
            return 0.299 * (color >> 16 & 0xff) + 0.587 * (color >> 8 & 0xff) + 0.114 * (color & 0xff);
        }

        private int rankOf(int color){
            return this.ranks.get(color);
        }

        private int[] createTable(Palette target){
            int[] table = new int[this.colors.length];
            for(int i = 0; i < table.length; i++)
                table[i] = target.colorAt(this.positions[i]);
            return table;
        }

        private int colorAt(double position){
            if(position <= this.positions[0])
                return this.colors[0];
            for(int i = 1; i < this.colors.length; i++){
                if(position <= this.positions[i]){
                    double fraction = (position - this.positions[i - 1]) / (this.positions[i] - this.positions[i - 1]);
                    int red = (int)Math.round((this.colors[i - 1] >> 16 & 0xff) * (1 - fraction) + (this.colors[i] >> 16 & 0xff) * fraction);
                    int green = (int)Math.round((this.colors[i - 1] >> 8 & 0xff) * (1 - fraction) + (this.colors[i] >> 8 & 0xff) * fraction);
                    int blue = (int)Math.round((this.colors[i - 1] & 0xff) * (1 - fraction) + (this.colors[i] & 0xff) * fraction);
                    return red << 16 | green << 8 | blue;
                }
            }
            return this.colors[this.colors.length - 1];
        }
    }
}
