package com.mod.redstonenumbers;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

public class RedstoneNumbersClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("redstonenumbers", "power_overlay"),
                this::renderHudOverlay
        );
    }

    private void renderHudOverlay(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        Player player = client.player;
        Level level = client.level;

        if (player == null || level == null || !player.isShiftKeyDown()) {
            return;
        }

        Camera camera = client.getEntityRenderDispatcher().camera;
        if (camera == null) {
            return;
        }

        Vec3 camPos = camera.position();
        Quaternionf camRot = new Quaternionf(camera.rotation()).conjugate();

        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();
        double fov = client.options.fov().get();
        float aspect = (float) screenWidth / (float) screenHeight;

        Matrix4f projMatrix = new Matrix4f().perspective((float) Math.toRadians(fov), aspect, 0.05f, 1000.0f);
        Matrix4f viewMatrix = new Matrix4f().rotation(camRot);

        Font font = client.font;
        BlockPos playerPos = player.blockPosition();
        int radius = 10;

        for (BlockPos pos : BlockPos.betweenClosed(
                playerPos.offset(-radius, -radius, -radius),
                playerPos.offset(radius, radius, radius))) {

            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.REDSTONE_WIRE)) {
                int power = state.getValue(BlockStateProperties.POWER);

                float relX = (float) (pos.getX() + 0.5 - camPos.x);
                float relY = (float) (pos.getY() + 0.25 - camPos.y);
                float relZ = (float) (pos.getZ() + 0.5 - camPos.z);

                Vector4f clip = new Vector4f(relX, relY, relZ, 1.0f);
                clip.mul(viewMatrix);
                clip.mul(projMatrix);

                if (clip.w <= 0.05f) {
                    continue;
                }

                float ndcX = clip.x / clip.w;
                float ndcY = clip.y / clip.w;

                if (ndcX < -1.1f || ndcX > 1.1f || ndcY < -1.1f || ndcY > 1.1f) {
                    continue;
                }

                int screenX = (int) ((ndcX + 1.0f) * 0.5f * screenWidth);
                int screenY = (int) ((1.0f - ndcY) * 0.5f * screenHeight);

                String text = String.valueOf(power);
                int textWidth = font.width(text);
                int color = (power == 0) ? 0xFF888888 : (0xFFFF0000 | ((15 - power) * 10 << 8));

                graphics.text(font, text, screenX - textWidth / 2, screenY - 4, color, true);
            }
        }
    }
}
