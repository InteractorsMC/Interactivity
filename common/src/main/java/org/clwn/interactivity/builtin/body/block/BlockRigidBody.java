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

import com.github.stephengold.joltjni.BodyCreationSettings;
import com.github.stephengold.joltjni.BoxShapeSettings;
import com.github.stephengold.joltjni.ShapeSettings;
import com.github.stephengold.joltjni.enumerate.EMotionType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import lombok.Getter;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.clwn.interactivity.api.event.ContactNotifierEvent;
import org.clwn.interactivity.api.physics.ObjectLayer;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.body.BodyType;
import org.clwn.interactivity.api.physics.body.RigidBodyFactory;
import org.clwn.interactivity.api.physics.event.contact.ContactAddedEvent;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.UUID;

public class BlockRigidBody extends Body {
    private static final String BLOCK_STATE_KEY = "block_state";

    private static final String SIZE_KEY = "size";

    /**
     * Jolt rejects boxes with a half extent below its default convex radius (0.05).
     */
    private static final float MIN_SIZE = 0.1f;
    private static final float MAX_SIZE = 32.0f;

    private static final float IMPACT_SOUND_SPEED = 4.0f;

    @Getter
    private volatile BlockState blockState = Blocks.STONE.defaultBlockState();

    /**
     * Edge lengths in blocks. Fixed once the body was added to the world.
     */
    @Getter
    private volatile Vector3fc size = new Vector3f(1.0f);

    public BlockRigidBody(BodyType<? extends Body> type, PhysicsWorld world, UUID uuid) {
        super(type, world, uuid);
    }

    public static int createJoltBody(Body body, RigidBodyFactory factory) {
        Vector3fc size = ((BlockRigidBody) body).size;
        try (
                ShapeSettings shapeSettings = new BoxShapeSettings(size.x() * 0.5f, size.y() * 0.5f, size.z() * 0.5f);
                BodyCreationSettings bcs = new BodyCreationSettings()
        ) {
            bcs.setMotionType(EMotionType.Dynamic);
            bcs.setObjectLayer(ObjectLayer.MOVING.getValue());
            return factory.create(shapeSettings, bcs);
        }
    }

    public void setBlockState(BlockState blockState) {
        this.blockState = blockState;
        requestDataSync();
    }

    public static void writeData(Body body, FriendlyByteBuf buf) {
        BlockRigidBody block = (BlockRigidBody) body;
        buf.writeNbt(NbtUtils.writeBlockState(block.blockState));
        buf.writeVector3f(new Vector3f(block.size));
    }

    public static void readData(Body body, FriendlyByteBuf buf) {
        BlockRigidBody block = (BlockRigidBody) body;
        CompoundTag tag = buf.readNbt();
        if (tag != null) {
            block.blockState = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag);
        }

        if (buf.isReadable()) {
            block.size = buf.readVector3f();
        }
    }

    public static void configureSummon(Body body, CompoundTag data) {
        BlockRigidBody block = (BlockRigidBody) body;

        if (data.contains(BLOCK_STATE_KEY, Tag.TAG_STRING)) {
            try {
                block.blockState = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), data.getString(BLOCK_STATE_KEY), false).blockState();
            } catch (CommandSyntaxException e) {
                throw new IllegalArgumentException(e.getMessage(), e);
            }
        }

        Tag size = data.get(SIZE_KEY);
        if (size != null) {
            block.size = parseSize(size);
        }
    }

    private static Vector3fc parseSize(Tag tag) {
        if (tag instanceof CollectionTag<?> list && list.size() == 3) {
            return new Vector3f(parseEdge(list.get(0)), parseEdge(list.get(1)), parseEdge(list.get(2)));
        }
        return new Vector3f(parseEdge(tag));
    }

    private static float parseEdge(Tag tag) {
        if (!(tag instanceof NumericTag number)) {
            throw new IllegalArgumentException("size must be a number or a list of 3 numbers");
        }

        float edge = number.getAsFloat();
        if (!(edge >= MIN_SIZE && edge <= MAX_SIZE)) {
            throw new IllegalArgumentException("size must be between " + MIN_SIZE + " and " + MAX_SIZE);
        }
        return edge;
    }

    @ContactNotifierEvent(minApproachSpeed = IMPACT_SOUND_SPEED)
    public void onContactAdded(ContactAddedEvent event) {
        if (!(getPhysicsWorld() instanceof ServerPhysicsWorld serverWorld)) {
            return;
        }

        SoundType soundType = blockState.getSoundType();
        float volume = soundType.getVolume() * Math.min(1.0f, event.getApproachSpeed() / (8 * IMPACT_SOUND_SPEED));
        double x = event.getPoint().xx(), y = event.getPoint().yy(), z = event.getPoint().zz();

        ServerLevel level = serverWorld.getServerLevel();
        level.getServer().execute(() ->
                level.playSound(null, x, y, z, soundType.getHitSound(), SoundSource.BLOCKS, volume, soundType.getPitch())
        );
    }
}