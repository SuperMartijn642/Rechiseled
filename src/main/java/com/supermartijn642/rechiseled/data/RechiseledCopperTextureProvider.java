package com.supermartijn642.rechiseled.data;

import com.google.gson.JsonObject;
import com.supermartijn642.core.util.Pair;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.api.ChiseledTextureProvider;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class RechiseledCopperTextureProvider extends ChiseledTextureProvider {

    private static final String SEED = "642";
    private static final String[] TEXTURES = {"bars", "circles", "cone", "gears", "lines", "pattern", "pillar_end", "pillar_side", "polished", "shafts", "small_bricks", "smooth"};
    private static final String[] STAGES = {"exposed", "weathered", "oxidized"};
    // Chance per pixel to move one color rank up or down
    private static final double SHIFT_CHANCE = 0.12;

    private final DataGenerator generator;

    public RechiseledCopperTextureProvider(DataGenerator generator, ExistingFileHelper existingFileHelper){
        super(Rechiseled.MODID, generator, existingFileHelper);
        this.generator = generator;
    }

    @Override
    protected void createTextures(){
    }

    @Override
    public String getName(){
        return "Chiseled Copper Textures: " + Rechiseled.MODID;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache){
        // Load the palettes of the vanilla stages
        Map<String,Palette> palettes = new HashMap<>();
        for(String stage : STAGES)
            palettes.put(stage, Palette.of(this.loadTexture(ResourceLocation.withDefaultNamespace("block/" + stage + "_cut_copper")).left()));

        List<CompletableFuture<?>> tasks = new ArrayList<>();
        Path path = this.generator.getPackOutput().getOutputFolder();
        for(String texture : TEXTURES){
            String name = "copper_block_" + texture;
            Pair<BufferedImage,JsonObject> source = this.loadTexture(Rechiseled.identifier("block/" + name));
            Map<String,BufferedImage> images = convert(source.left(), name, palettes);
            for(String stage : STAGES){
                String outputLocation = "block/" + stage + "_" + name;
                this.trackTexture(outputLocation);
                tasks.add(saveTexture(cache, images.get(stage), path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png")));
                if(source.right() != null)
                    tasks.add(DataProvider.saveStable(cache, source.right(), path.resolve("assets/" + Rechiseled.MODID + "/textures/" + outputLocation + ".png.mcmeta")));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private static Map<String,BufferedImage> convert(BufferedImage source, String name, Map<String,Palette> palettes){
        Palette sourcePalette = Palette.of(source);
        Map<Integer,Integer> rankOf = new HashMap<>();
        for(int i = 0; i < sourcePalette.colors.length; i++)
            rankOf.put(sourcePalette.colors[i], i);

        Map<String,BufferedImage> result = new HashMap<>();
        for(String stage : STAGES){
            int[] table = sourcePalette.createRankTable(palettes.get(stage));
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
                    int rank = rankOf.get(argb & 0xFFFFFF);
                    // Roll for every pixel so the stream does not depend on the data
                    double roll = random.nextDouble();
                    if(roll < SHIFT_CHANCE && sourcePalette.colors.length > 1)
                        rank = Math.max(0, Math.min(sourcePalette.colors.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                    image.setRGB(x, y, (alpha << 24) | table[rank]);
                }
            }
            result.put(stage, image);
        }
        return result;
    }

    // The distinct opaque colors of a texture, darkest first, with the number of pixels using each color
    private record Palette(int[] colors, int[] counts) {

        private static Palette of(BufferedImage image){
            Map<Integer,Integer> counts = new HashMap<>();
            for(int y = 0; y < image.getHeight(); y++){
                for(int x = 0; x < image.getWidth(); x++){
                    int argb = image.getRGB(x, y);
                    if((argb >>> 24) > 0)
                        counts.merge(argb & 0xFFFFFF, 1, Integer::sum);
                }
            }
            List<Integer> colors = new ArrayList<>(counts.keySet());
            colors.sort(Comparator.<Integer>comparingDouble(Palette::luminance).thenComparingInt(color -> color));
            int[] colorArray = new int[colors.size()];
            int[] countArray = new int[colors.size()];
            for(int i = 0; i < colorArray.length; i++){
                colorArray[i] = colors.get(i);
                countArray[i] = counts.get(colors.get(i));
            }
            return new Palette(colorArray, countArray);
        }

        private static double luminance(int color){
            return 0.299 * (color >> 16 & 0xFF) + 0.587 * (color >> 8 & 0xFF) + 0.114 * (color & 0xFF);
        }

        private double[] quantilePositions(){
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

        // For each color of this palette the color of the target palette at the same pixel quantile
        private int[] createRankTable(Palette target){
            double[] targetPositions = target.quantilePositions();
            double[] positions = this.quantilePositions();
            int[] table = new int[positions.length];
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
                    int color = 0;
                    for(int shift = 16; shift >= 0; shift -= 8){
                        double before = this.colors[i - 1] >> shift & 0xFF;
                        double after = this.colors[i] >> shift & 0xFF;
                        color |= (int)Math.round(before * (1 - f) + after * f) << shift;
                    }
                    return color;
                }
            }
            return this.colors[this.colors.length - 1];
        }
    }
}
