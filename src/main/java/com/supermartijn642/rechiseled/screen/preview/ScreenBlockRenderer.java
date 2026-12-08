package com.supermartijn642.rechiseled.screen.preview;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.core.render.RenderUtils;
import com.supermartijn642.rechiseled.Rechiseled;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Created 25/12/2021 by SuperMartijn642
 */
public class ScreenBlockRenderer {

    private static final Set<Block> erroredBlocks = new HashSet<>();
    private static BlockCaptureLevel fakeLevel;

    public static void updateState(RenderState state, BlockCapture capture){
        AABB bounds = capture.getBounds();
        state.span = Math.sqrt(bounds.getXsize() * bounds.getXsize() + bounds.getYsize() * bounds.getYsize() + bounds.getZsize() * bounds.getZsize());

        if(fakeLevel == null)
            fakeLevel = new BlockCaptureLevel();
        fakeLevel.setCapture(capture);

        if(state.positions.length < capture.size()){
            state.positions = new BlockPos[capture.size()];
            state.blockRenderStates = Arrays.copyOf(state.blockRenderStates, capture.size());
        }

        int count = 0;
        for(Map.Entry<BlockPos,BlockState> entry : capture.getBlocks()){
            BlockState blockState = entry.getValue();
            if(blockState.getRenderShape() != RenderShape.MODEL)
                continue;
            if(erroredBlocks.contains(blockState.getBlock()))
                continue;
            BlockPos pos = entry.getKey();
            state.positions[count] = pos;
            BlockModelRenderState blockRenderState = state.blockRenderStates[count];
            if(blockRenderState == null)
                blockRenderState = state.blockRenderStates[count] = new BlockModelRenderState();
            try{
                updateBlockState(fakeLevel, pos, blockState, blockRenderState);
            }catch(Exception e){
                Rechiseled.LOGGER.error("Encountered an exception whilst rendering block '{}'!", BuiltInRegistries.BLOCK.getKey(blockState.getBlock()), e);
                erroredBlocks.add(blockState.getBlock());
                continue;
            }
            count++;
        }
        state.count = count;
    }

    private static void updateBlockState(BlockAndTintGetter level, BlockPos pos, BlockState blockState, BlockModelRenderState blockRenderState){
        BlockStateModel model = ClientUtils.getMinecraft().getModelManager().getBlockStateModelSet().get(blockState);
        RenderUtils.setupBlockModel(blockRenderState, model, level, pos, blockState, blockState.getSeed(pos));
    }

    public static void submit(SubmitNodeCollector output, PoseStack poseStack, RenderState state, double x, double y, double scale, float yaw, float pitch){
        scale /= state.span;

        poseStack.pushPose();
        poseStack.translate(x, y, 0);
        poseStack.scale((float)scale, (float)-scale, (float)-scale);
        poseStack.rotateDegrees(Axis.XP, pitch);
        poseStack.rotateDegrees(Axis.YP, yaw);

        for(int i = 0; i < state.count; i++){
            BlockPos pos = state.positions[i];
            BlockModelRenderState blockRenderState = state.blockRenderStates[i];
            poseStack.pushPose();
            poseStack.translate(pos.getX() - 0.5, pos.getY() - 0.5, pos.getZ() - 0.5);
            blockRenderState.submit(poseStack, output, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    public static class RenderState {
        private double span;
        private int count;
        private BlockPos[] positions = new BlockPos[0];
        private BlockModelRenderState[] blockRenderStates = new BlockModelRenderState[0];
    }
}
