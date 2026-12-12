package com.supermartijn642.rechiseled.api;

import com.google.common.hash.Hashing;
import com.google.common.hash.HashingOutputStream;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.supermartijn642.core.util.Pair;
import com.supermartijn642.rechiseled.Rechiseled;
import com.supermartijn642.rechiseled.texture.TextureMappingTool;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Util;
import net.minecraftforge.common.data.ExistingFileHelper;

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

/**
 * Created 24/01/2022 by SuperMartijn642
 */
public abstract class ChiseledTextureProvider implements DataProvider {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

    private final String modid;
    private final DataGenerator generator;
    private final ExistingFileHelper existingFileHelper;
    private final Map<Pair<Identifier,Identifier>,PaletteMap> textures = new HashMap<>();
    private final Map<String,RecoloredTexture> recoloredTextures = new HashMap<>();
    private final Set<String> outputLocations = new HashSet<>();
    private final List<String> oakPlankSuffixes;

    public ChiseledTextureProvider(String modid, DataGenerator generator, ExistingFileHelper existingFileHelper){
        this.modid = modid;
        this.generator = generator;
        this.existingFileHelper = existingFileHelper;
        this.oakPlankSuffixes = TextureMappingTool.getSuffixes("oak_planks", existingFileHelper);
    }

    @Override
    public String getName(){
        return "Chiseled Textures: " + this.modid;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache){
        this.createTextures();

        List<CompletableFuture<?>> tasks = new ArrayList<>();
        Path path = this.generator.getPackOutput().getOutputFolder();
        for(Map.Entry<Pair<Identifier,Identifier>,PaletteMap> entry : this.textures.entrySet()){
            if(entry.getValue().targets.isEmpty())
                continue;

            Pair<BufferedImage,JsonObject> oldPalette = this.loadTexture(entry.getKey().left());
            Pair<BufferedImage,JsonObject> newPalette = this.loadTexture(entry.getKey().right());
            Map<String,Identifier> targets = entry.getValue().targets;
            boolean ignoreMissingColors = entry.getValue().ignoreMissingColors;

            Map<Integer,Integer> colorMap = TextureMappingTool.createPaletteMap(oldPalette.left(), newPalette.left());
            for(Map.Entry<String,Identifier> target : targets.entrySet()){
                Pair<BufferedImage,JsonObject> targetTexture = this.loadTexture(target.getValue());
                String outputLocation = target.getKey();

                TextureMappingTool.applyPaletteMap(targetTexture.left(), colorMap, ignoreMissingColors, outputLocation);

                Path texturePath = path.resolve("assets/" + this.modid + "/textures/" + outputLocation + ".png");
                tasks.add(saveTexture(cache, targetTexture.left(), texturePath));
                if(targetTexture.right() != null){
                    Path textureMetadataPath = path.resolve("assets/" + this.modid + "/textures/" + outputLocation + ".png.mcmeta");
                    tasks.add(DataProvider.saveStable(cache, targetTexture.right(), textureMetadataPath));
                }
            }
        }
        for(Map.Entry<String,RecoloredTexture> entry : this.recoloredTextures.entrySet()){
            Pair<BufferedImage,JsonObject> texture = this.loadTexture(entry.getValue().texture());
            Pair<BufferedImage,JsonObject> palette = this.loadTexture(entry.getValue().palette());
            String outputLocation = entry.getKey();

            TextureMappingTool.applyPalette(texture.left(), palette.left(), new Random(entry.getValue().seed().hashCode()));

            Path texturePath = path.resolve("assets/" + this.modid + "/textures/" + outputLocation + ".png");
            tasks.add(saveTexture(cache, texture.left(), texturePath));
            if(texture.right() != null){
                Path textureMetadataPath = path.resolve("assets/" + this.modid + "/textures/" + outputLocation + ".png.mcmeta");
                tasks.add(DataProvider.saveStable(cache, texture.right(), textureMetadataPath));
            }
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    /**
     * Forge's {@link ExistingFileHelper} also contains the built-in vanilla packs (e.g. programmer art) on top of the vanilla pack,
     * whose textures use different colors. Vanilla textures are always taken from the vanilla pack itself.
     */
    private Resource getResource(Identifier location, String suffix) throws IOException{
        Identifier fullLocation = location.withPath(path -> "textures/" + path + suffix);
        if(location.getNamespace().equals("minecraft")){
            for(Resource resource : this.existingFileHelper.getResourceStack(fullLocation, PackType.CLIENT_RESOURCES)){
                if(resource.sourcePackId().equals("vanilla"))
                    return resource;
            }
        }
        return this.existingFileHelper.getResource(location, PackType.CLIENT_RESOURCES, suffix, "textures");
    }

    private Pair<BufferedImage,JsonObject> loadTexture(Identifier location){
        if(!this.existingFileHelper.exists(location, PackType.CLIENT_RESOURCES, ".png", "textures"))
            throw new IllegalStateException("Could not find existing texture: " + location);

        // Get the metadata
        boolean hasMetadata = this.existingFileHelper.exists(location, PackType.CLIENT_RESOURCES, ".png.mcmeta", "textures");
        JsonObject metadata = null;
        if(hasMetadata){
            try(BufferedReader reader = this.getResource(location, ".png.mcmeta").openAsReader()){
                metadata = GSON.fromJson(reader, JsonObject.class);
            }catch(Exception e){
                throw new RuntimeException("Encountered an exception when trying to load texture metadata: " + location, e);
            }
        }

        // Get the texture
        BufferedImage image;
        try(InputStream stream = this.getResource(location, ".png").open()){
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

        return Pair.of(image, metadata);
    }

    @SuppressWarnings("UnstableApiUsage")
    private static CompletableFuture<?> saveTexture(CachedOutput cache, BufferedImage image, Path path){
        return CompletableFuture.runAsync(() -> {
            try{
                ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
                HashingOutputStream hashingStream = new HashingOutputStream(Hashing.sha1(), byteStream);
                ImageIO.write(image, "png", hashingStream);
                cache.writeIfNeeded(path, byteStream.toByteArray(), hashingStream.hash());
            }catch(IOException iOException){
                LOGGER.error("Couldn't save texture to {}", path, iOException);
            }
        }, Util.backgroundExecutor());
    }

    private boolean validateTexture(Identifier texture){
        return this.existingFileHelper.exists(texture, PackType.CLIENT_RESOURCES, ".png", "textures");
    }

    private void trackTexture(String outputLocation){
        this.existingFileHelper.trackGenerated(Identifier.fromNamespaceAndPath(this.modid, outputLocation), PackType.CLIENT_RESOURCES, ".png", "textures");
    }

    /**
     * A palette map generates a map of colors from one texture to another. The map
     * can then be applied to a variant of the 'from texture' to generate a similar
     * variant of the 'to texture'.<br>
     * The 'from' and 'to' texture need to have a similar pattern. For example,
     * a palette map can map variants of oak planks to variants of birch planks.
     *
     *
     * <p>A palette map can be obtained using {@link #createPaletteMap(Identifier, Identifier)}
     * and applied using {@link PaletteMap#applyToTexture(Identifier, String)}.
     * All mapped textures will be saved and written to file automatically.
     *
     * <p>{@link #createPlankTextures(Identifier, String)} will map all rechiseled's
     * oak plank variants to the given plank texture.
     */
    protected abstract void createTextures();

    /**
     * Creates a map from colors in {@code oldPalette} to {@code newPalette}.
     * The palette map can be applied to any texture using the old palette
     * to generate a texture with the new palette.
     * @param oldPalette colors to map from
     * @param newPalette colors to map to
     * @throws IllegalArgumentException when {@code oldPalette} or {@code newPalette} is {@code null}
     */
    protected PaletteMap createPaletteMap(Identifier oldPalette, Identifier newPalette){
        if(!this.validateTexture(oldPalette))
            throw new IllegalStateException("Could not find texture '" + oldPalette + "'!");
        if(!this.validateTexture(newPalette))
            throw new IllegalStateException("Could not find texture '" + newPalette + "'!");

        return this.textures.computeIfAbsent(Pair.of(oldPalette, newPalette), o -> new PaletteMap());
    }

    /**
     * Maps all oak plank variants in rechiseled to the given plank texture.
     * The textures will be saved with the same suffixes as rechiseled's oak plank
     * textures suffixes.<br>
     * For example, the mapped texture of <i>'assets/rechiseled/textures/oak_planks_bricks.png'</i>
     * will be saved at <i>'assets/<b>modid</b>/textures/<b>outputLocation</b>_bricks.png'</i>.
     */
    protected void createPlankTextures(Identifier plankTexture, String outputLocation){
        if(!this.validateTexture(plankTexture))
            throw new IllegalStateException("Could not find texture '" + plankTexture + "'!");
        if(outputLocation == null || outputLocation.trim().isEmpty())
            throw new IllegalArgumentException("Output location must not be empty!");
        if(!ChiseledTextureProvider.this.outputLocations.add(outputLocation))
            throw new IllegalStateException("Two or more textures have the same output location: " + outputLocation);

        PaletteMap paletteMap = this.createPaletteMap(Identifier.fromNamespaceAndPath("minecraft", "block/oak_planks"), plankTexture);

        for(String suffix : this.oakPlankSuffixes){
            paletteMap.applyToTexture(Rechiseled.identifier("block/oak_planks" + suffix), outputLocation + suffix);
        }
    }

    /**
     * Recolors the given texture with the colors of the given palette texture. The colors of both
     * textures are sorted from dark to light and matched by their share of pixels, i.e. the darkest
     * 10% of the texture will get the darkest 10% of the palette's colors. A small random part of the
     * pixels is shifted one color lighter or darker.
     * <p>
     * The recolored texture will be saved at <i>assets/<b>modid</b>/textures/<b>outputLocation</b>.png</i>.
     * @param texture        the texture to recolor
     * @param palette        the texture to take the colors from
     * @param seed           seed for the random color shifts, such that the result is the same every time
     * @param outputLocation location to save the recolored texture at
     * @throws IllegalArgumentException when {@code outputLocation.trim()} is {@code null} or empty
     * @throws IllegalStateException    when {@code texture} or {@code palette} does not exist, or when there is already a texture to be generated for {@code outputLocation}
     */
    protected void recolorTexture(Identifier texture, Identifier palette, String seed, String outputLocation){
        if(!this.validateTexture(texture))
            throw new IllegalStateException("Could not find texture '" + texture + "'!");
        if(!this.validateTexture(palette))
            throw new IllegalStateException("Could not find texture '" + palette + "'!");
        if(outputLocation == null || outputLocation.trim().isEmpty())
            throw new IllegalArgumentException("Output location must not be empty!");
        if(!this.outputLocations.add(outputLocation))
            throw new IllegalStateException("Two or more textures have the same output location: " + outputLocation);

        this.recoloredTextures.put(outputLocation.toLowerCase(Locale.ROOT).trim(), new RecoloredTexture(texture, palette, seed));
        this.trackTexture(outputLocation);
    }

    private record RecoloredTexture(Identifier texture, Identifier palette, String seed) {
    }

    protected class PaletteMap {

        private final Map<String,Identifier> targets = new HashMap<>();
        private boolean ignoreMissingColors = false;

        private PaletteMap(){
        }

        /**
         * Applies this palette map to the given texture, i.e. colors in the given
         * texture will be swapped for the corresponding color in this palette map.
         * The given texture should consist of exclusively colors used in the
         * 'from palette' of this palette map.
         * <p>
         * The mapped texture will be saved at <i>assets/<b>modid</b>/textures/<b>outputLocation</b>.png</i>.
         * @param texture        the texture to apply this palette map to
         * @param outputLocation location to save the mapped texture at
         * @throws IllegalArgumentException when {@code texture} is {@code null}, or when {@code outputLocation.trim()} is {@code null} or empty
         * @throws IllegalStateException    when there is already a texture to be generated for {@code outputLocation}
         */
        public PaletteMap applyToTexture(Identifier texture, String outputLocation){
            if(!ChiseledTextureProvider.this.validateTexture(texture))
                throw new IllegalStateException("Could not find texture '" + texture + "'!");
            if(outputLocation == null || outputLocation.trim().isEmpty())
                throw new IllegalArgumentException("Output location must not be empty!");
            if(!ChiseledTextureProvider.this.outputLocations.add(outputLocation))
                throw new IllegalStateException("Two or more textures have the same output location: " + outputLocation);

            this.targets.put(outputLocation.toLowerCase(Locale.ROOT).trim(), texture);
            ChiseledTextureProvider.this.trackTexture(outputLocation);
            return this;
        }

        /**
         * When the palette map is applied, any pixels with missing colors will be kept.
         */
        public PaletteMap ignoreMissing(){
            this.ignoreMissingColors = true;
            return this;
        }
    }
}
