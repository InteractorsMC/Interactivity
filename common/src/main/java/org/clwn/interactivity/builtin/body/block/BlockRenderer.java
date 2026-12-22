/*
 * This file is dedicated to the public domain worldwide using the
 * Creative Commons CC0 1.0 Universal waiver.
 *
 * To the extent possible under law, the author(s) have waived all
 * copyright and related or neighboring rights to this file.
 * You can copy, modify, distribute, and perform the work, even for
 * commercial purposes, all without asking permission.
 *
 * For full legal text, see: https://creativecommons.org
 */
package org.clwn.interactivity.builtin.body.block;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.clwn.interactivity.api.client.physics.render.BodyRenderer;
import org.clwn.interactivity.api.client.physics.world.ClientPhysicsWorld;
import org.clwn.interactivity.api.client.render.ExtractionContext;
import org.clwn.interactivity.api.client.render.RenderContext;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.util.math.Conversions;
import org.joml.Vector3fc;

public class BlockRenderer implements BodyRenderer<BlockRenderer.BlockRenderState> {
    @Override
    public BlockRenderState createState() {
        return new BlockRenderState();
    }

    @Override
    public void extract(ExtractionContext context, Body body, BlockRenderState state) {
        state.blockState = ((BlockRigidBody) body).getBlockState();
        state.size = ((BlockRigidBody) body).getSize();
        ClientLevel level = ((ClientPhysicsWorld) body.getPhysicsWorld()).getClientLevel();
        int color = Minecraft.getInstance().getBlockColors().getColor(state.blockState, level, BlockPos.containing(Conversions.toMinecraft(context.getPose().getPosition())), 0);
        state.r = (color >> 16 & 255) / 255.0f;
        state.g = (color >> 8 & 255) / 255.0f;
        state.b = (color & 255) / 255.0f;
        state.packedLight = context.getPackedLight();
    }

    @Override
    public void submit(BlockRenderState state, RenderContext context) {
        context.lowLevel().getPoseStack().scale(state.size.x(), state.size.y(), state.size.z());
        context.lowLevel().getPoseStack().translate(-0.5, -0.5, -0.5);

        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(
                context.lowLevel().getPoseStack().last(),
                context.lowLevel().getBufferSource().getBuffer(ItemBlockRenderTypes.getRenderType(state.blockState, false)),
                state.blockState,
                Minecraft.getInstance().getBlockRenderer().getBlockModel(state.blockState),
                state.r, state.g, state.b,
                state.packedLight,
                OverlayTexture.NO_OVERLAY
        );
    }

    public static class BlockRenderState {
        public float r;
        public float g;
        public float b;
        public int packedLight;
        public BlockState blockState;
        public Vector3fc size;

        public BlockRenderState() {}
    }
}
