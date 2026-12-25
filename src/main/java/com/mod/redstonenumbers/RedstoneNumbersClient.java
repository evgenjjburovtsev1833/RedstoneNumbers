package com.mod.redstonenumbers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class RedstoneNumbersClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(this::renderRedstonePower);
    }

    private void renderRedstonePower(WorldRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        Level level = client.level;

        if (player == null || level == null || !player.isShiftKeyDown()) {
            return;
        }

        Camera camera = context.camera();
        Vec3 camPos = camera.getPosition();
        PoseStack poseStack = context.matrixStack();
        MultiBufferSource bufferSource = context.consumers();
        Font font = client.font;

        if (poseStack == null || bufferSource == null) return;

        BlockPos playerPos = player.blockPosition();
        int radius = 10;

        for (BlockPos pos : BlockPos.betweenClosed(
                playerPos.offset(-radius, -radius, -radius),
                playerPos.offset(radius, radius, radius))) {

            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.REDSTONE_WIRE)) {
                int power = state.getValue(RedStoneWireBlock.POWER);
                renderTextAt(poseStack, bufferSource, font, camera, camPos, pos, power);
            }
        }
    }

    private void renderTextAt(PoseStack poseStack, MultiBufferSource bufferSource, Font font,
                              Camera camera, Vec3 camPos, BlockPos pos, int power) {
        poseStack.pushPose();

        double x = pos.getX() + 0.5 - camPos.x;
        double y = pos.getY() + 0.35 - camPos.y;
        double z = pos.getZ() + 0.5 - camPos.z;

        poseStack.translate(x, y, z);
        poseStack.mulPose(camera.rotation());
        poseStack.scale(-0.025f, -0.025f, 0.025f);

        Matrix4f matrix = poseStack.last().pose();
        Component text = Component.literal(String.valueOf(power));
        float textWidth = font.width(text) / 2.0f;

        int color = (power == 0) ? 0x888888 : (0xFF0000 | ((15 - power) * 10 << 8));

        font.drawInBatch(
                text,
                -textWidth,
                0,
                color,
                false,
                matrix,
                bufferSource,
                Font.DisplayMode.SEE_THROUGH,
                0x80000000,
                15728880
        );

        poseStack.popPose();
    }
}


