package com.supermartijn642.rechiseled.texture;

import com.supermartijn642.rechiseled.Rechiseled;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.util.*;
import java.util.List;

/**
 * Created 24/01/2022 by SuperMartijn642
 */
public class TextureMappingTool {

    /**
     * {@link ExistingFileHelper#clientResources}
     */
    @SuppressWarnings("JavadocReference")
    private static final Field clientResources;

    static{
        Field clientResources_ = null;
        try{
            clientResources_ = ExistingFileHelper.class.getDeclaredField("clientResources");
        }catch(NoSuchFieldException e){
            e.printStackTrace();
        }
        clientResources = clientResources_;
    }

    public static Map<Integer,Integer> createPaletteMap(BufferedImage from, BufferedImage to){
        if(from.getWidth() != to.getWidth() || from.getHeight() != to.getHeight())
            throw new IllegalArgumentException("Old palette image must be the same size as new palette image!");

        Map<Integer,Integer> palette = new HashMap<>();
        for(int x = 0; x < from.getWidth(); x++){
            for(int y = 0; y < from.getHeight(); y++){
                palette.put(from.getRGB(x, y), to.getRGB(x, y));
            }
        }
        return palette;
    }

    public static void applyPaletteMap(BufferedImage image, Map<Integer,Integer> palette, boolean ignoreMissingColors, String name){
        for(int x = 0; x < image.getWidth(); x++){
            for(int y = 0; y < image.getHeight(); y++){
                int color = image.getRGB(x, y);
                if(color == 0)
                    continue;
                if(!ignoreMissingColors && !palette.containsKey(color))
                    throw new IllegalStateException("Palette is missing color '" + new Color(color) + "' for pattern '" + name + "'");

                image.setRGB(x, y, palette.getOrDefault(color, color));
            }
        }
    }

    public static void applyPalette(BufferedImage image, BufferedImage palette, Random random){
        // Sort the colors of both images from dark to light
        Map<Integer,Integer> imageCounts = countColors(image);
        Map<Integer,Integer> paletteCounts = countColors(palette);
        List<Integer> imageColors = sortColors(imageCounts.keySet());
        List<Integer> paletteColors = sortColors(paletteCounts.keySet());
        if(imageColors.isEmpty())
            return;
        if(paletteColors.isEmpty())
            throw new IllegalArgumentException("Palette image must contain at least one color!");

        // Give each color the palette color at the same share of pixels
        double[] imagePositions = getPositions(imageColors, imageCounts);
        double[] palettePositions = getPositions(paletteColors, paletteCounts);
        Map<Integer,Integer> ranks = new HashMap<>();
        int[] mappedColors = new int[imageColors.size()];
        for(int i = 0; i < imageColors.size(); i++){
            ranks.put(imageColors.get(i), i);
            mappedColors[i] = getColorAtPosition(paletteColors, palettePositions, imagePositions[i]);
        }

        // Recolor the image, randomly shifting some pixels one color lighter or darker
        for(int y = 0; y < image.getHeight(); y++){
            for(int x = 0; x < image.getWidth(); x++){
                int color = image.getRGB(x, y);
                if(color >>> 24 == 0)
                    continue;
                int rank = ranks.get(color & 0xffffff);
                if(random.nextDouble() < 0.12 && mappedColors.length > 1)
                    rank = Math.max(0, Math.min(mappedColors.length - 1, rank + (random.nextDouble() < 0.5 ? 1 : -1)));
                image.setRGB(x, y, (color & 0xff000000) | mappedColors[rank]);
            }
        }
    }

    private static Map<Integer,Integer> countColors(BufferedImage image){
        Map<Integer,Integer> counts = new HashMap<>();
        for(int x = 0; x < image.getWidth(); x++){
            for(int y = 0; y < image.getHeight(); y++){
                int color = image.getRGB(x, y);
                if(color >>> 24 != 0)
                    counts.merge(color & 0xffffff, 1, Integer::sum);
            }
        }
        return counts;
    }

    private static List<Integer> sortColors(Collection<Integer> colors){
        List<Integer> sorted = new ArrayList<>(colors);
        sorted.sort(Comparator.comparingDouble(TextureMappingTool::getLuminance).thenComparingInt(color -> color));
        return sorted;
    }

    private static double getLuminance(int color){
        return 0.299 * (color >> 16 & 0xff) + 0.587 * (color >> 8 & 0xff) + 0.114 * (color & 0xff);
    }

    private static double[] getPositions(List<Integer> colors, Map<Integer,Integer> counts){
        int total = 0;
        for(int color : colors)
            total += counts.get(color);
        // Place each color in the middle of its share of pixels
        double[] positions = new double[colors.size()];
        int before = 0;
        for(int i = 0; i < colors.size(); i++){
            int count = counts.get(colors.get(i));
            positions[i] = (before + count / 2d) / total;
            before += count;
        }
        return positions;
    }

    private static int getColorAtPosition(List<Integer> colors, double[] positions, double position){
        if(position <= positions[0])
            return colors.get(0);
        for(int i = 1; i < colors.size(); i++){
            if(position <= positions[i]){
                double fraction = (position - positions[i - 1]) / (positions[i] - positions[i - 1]);
                int from = colors.get(i - 1), to = colors.get(i);
                int red = (int)Math.round((from >> 16 & 0xff) * (1 - fraction) + (to >> 16 & 0xff) * fraction);
                int green = (int)Math.round((from >> 8 & 0xff) * (1 - fraction) + (to >> 8 & 0xff) * fraction);
                int blue = (int)Math.round((from & 0xff) * (1 - fraction) + (to & 0xff) * fraction);
                return red << 16 | green << 8 | blue;
            }
        }
        return colors.get(colors.size() - 1);
    }

    /**
     * Finds the suffixes of all rechiseled textures whose names start with {@code name}
     */
    public static List<String> getSuffixes(String name, ExistingFileHelper existingFileHelper){
        ResourceManager resourceManager;
        try{
            clientResources.setAccessible(true);
            resourceManager = (MultiPackResourceManager)clientResources.get(existingFileHelper);
        }catch(IllegalAccessException e){
            e.printStackTrace();
            return Collections.emptyList();
        }

        List<String> suffixes = new ArrayList<>();
        resourceManager.listPacks().filter(
            pack -> pack.getNamespaces(PackType.CLIENT_RESOURCES).size() == 1 && pack.getNamespaces(PackType.CLIENT_RESOURCES).contains(Rechiseled.MODID)
        ).forEach(
            pack -> {
                pack.listResources(PackType.CLIENT_RESOURCES, Rechiseled.MODID, "textures/block", (s, stream) -> {
                    if(s.getPath().startsWith("textures/block/" + name) && s.getPath().endsWith(".png")){
                        int beginOffset = s.getPath().indexOf(name) + name.length();
                        int end = s.getPath().length() - ".png".length();
                        suffixes.add(s.getPath().substring(beginOffset, end));
                    }
                });
            }
        );
        return suffixes;
    }
}
