/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.core.client.physics.body;

import com.github.stephengold.joltjni.Jolt;
import com.github.stephengold.joltjni.Quat;
import com.github.stephengold.joltjni.RVec3;
import com.github.stephengold.joltjni.Vec3;
import com.github.stephengold.joltjni.enumerate.EActivation;
import com.github.stephengold.joltjni.enumerate.EMotionType;
import com.github.stephengold.joltjni.readonly.QuatArg;
import com.github.stephengold.joltjni.readonly.RVec3Arg;
import com.github.stephengold.joltjni.readonly.Vec3Arg;
import lombok.Getter;
import org.clwn.interactivity.api.physics.body.AddReason;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.body.BodyType;
import org.clwn.interactivity.api.physics.body.RemovalReason;
import org.clwn.interactivity.core.client.physics.body.store.EstimatedClientBodyDataStore;
import org.clwn.interactivity.core.client.physics.world.EstimatedClientPhysicsWorldImpl;
import org.clwn.interactivity.core.physics.body.AbstractBodyManager;
import org.clwn.interactivity.core.physics.body.BodyDataCodec;
import org.clwn.interactivity.core.physics.body.store.PhysicsStateContainer;
import org.clwn.interactivity.core.physics.body.type.BodyTypeImpl;
import org.clwn.interactivity.core.physics.network.BodyStateCodec;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.Consumer;

public class EstimatedClientBodyManager extends AbstractBodyManager implements ClientBodyManager {
    @Getter
    private final EstimatedClientBodyDataStore bodyDataStore = new EstimatedClientBodyDataStore();

    private final EstimatedClientPhysicsWorldImpl physicsWorld;

    public EstimatedClientBodyManager(EstimatedClientPhysicsWorldImpl physicsWorld) {
        super(physicsWorld);
        this.physicsWorld = physicsWorld;
    }

    @Override
    public void addRemote(int networkId, UUID uuid, BodyType<? extends Body> type, BodyStateCodec.Record state, byte[] data, int tick) {
        if (bodyDataStore.getIndexByNetworkId(networkId) != -1) {
            removeRemote(networkId);
        }

        Body body = type.create(physicsWorld, uuid);
        BodyDataCodec.read(body, data);

        int index = bodyDataStore.addBody(body);
        PhysicsStateContainer container = bodyDataStore.getPhysicsStateContainer();

        container.networkId.put(index, networkId);
        container.behaviorFlags.put(index, ((BodyTypeImpl<?>) type).getBehaviorMask());
        state.applyTo(container, index);
        container.stateTick.put(index, tick);

        bodyDataStore.getHistory().write(index, container);

        bodyDataStore.getNetworkIdToIndex().put(networkId, index);

        addJoltBody(body, index, container);

        onBodyAdd(body, index, AddReason.TRACKED);
    }

    /**
     * Adds a kinematic copy of the body to the Jolt system of the world, so it can be found by queries.
     */
    private void addJoltBody(Body body, int index, PhysicsStateContainer container) {
        int joltBodyId = physicsWorld.getJoltBridge().createAndAddJoltRigidBody(
                body,
                new RVec3(container.posX.get(index), container.posY.get(index), container.posZ.get(index)),
                new Quat(container.rotX.get(index), container.rotY.get(index), container.rotZ.get(index), container.rotW.get(index)),
                new Vec3(),
                new Vec3(),
                EActivation.DontActivate,
                EMotionType.Kinematic
        );

        if (joltBodyId == -1) {
            return;
        }

        container.joltBodyId.put(index, joltBodyId);
        joltIdToBody.put(joltBodyId, body);
        physicsWorld.markBroadPhaseDirty();
    }

    private void removeJoltBody(int index) {
        PhysicsStateContainer container = bodyDataStore.getPhysicsStateContainer();
        int joltBodyId = container.joltBodyId.get(index);
        if (joltBodyId == Jolt.cInvalidBodyId) {
            return;
        }

        joltIdToBody.remove(joltBodyId);
        physicsWorld.getJoltBridge().destroyJoltBody(joltBodyId);
        physicsWorld.markBroadPhaseDirty();
    }

    /**
     * Drops every body. The Jolt bodies are freed together with the Jolt system of the world.
     */
    public void close() {
        bodyDataStore.clear();
        joltIdToBody.clear();
    }

    @Override
    public void removeRemote(int networkId) {
        int index = bodyDataStore.getNetworkIdToIndex().remove(networkId);
        if (index == -1) {
            return;
        }

        onBodyRemove(bodyDataStore.getPhysicsStateContainer().bodies[index], index, RemovalReason.UNTRACKED);

        removeJoltBody(index);

        UUID uuid = bodyDataStore.getUuidByIndex(index);
        if (uuid != null) {
            bodyDataStore.removeBody(uuid);
        }
    }

    @Override
    public void applyState(BodyStateCodec.Record state, int tick) {
        int index = bodyDataStore.getIndexByNetworkId(state.networkId);
        if (index == -1) {
            return;
        }

        PhysicsStateContainer container = bodyDataStore.getPhysicsStateContainer();
        if (tick <= container.stateTick.get(index)) {
            return;
        }

        bodyDataStore.getHistory().write(index, container);

        state.applyTo(container, index);
        container.stateTick.put(index, tick);

        int joltBodyId = container.joltBodyId.get(index);
        if (joltBodyId != Jolt.cInvalidBodyId) {
            physicsWorld.getJoltBridge().getBodyInterface().setPositionAndRotation(
                    joltBodyId,
                    container.posX.get(index), container.posY.get(index), container.posZ.get(index),
                    container.rotX.get(index), container.rotY.get(index), container.rotZ.get(index), container.rotW.get(index),
                    EActivation.DontActivate
            );
            physicsWorld.markBroadPhaseDirty();
        }
    }

    @Override
    public @Nullable Body getBodyByNetworkId(int networkId) {
        int index = bodyDataStore.getIndexByNetworkId(networkId);
        return index == -1 ? null : bodyDataStore.getPhysicsStateContainer().bodies[index];
    }

    @Override
    public <T extends Body> T spawnBody(BodyType<T> bodyType, RVec3Arg position, QuatArg rotation, Consumer<T> configurator) {
        throw new UnsupportedOperationException("Bodies of a non-simulated client world can only be spawned by the server");
    }

    @Override
    public <T extends Body> void spawnConstructedBody(T body, RVec3Arg position, QuatArg rotation, Vec3Arg linearVelocity, Vec3Arg angularVelocity) {
        throw new UnsupportedOperationException("Bodies of a non-simulated client world can only be spawned by the server");
    }

    @Override
    public void removeBody(UUID id, RemovalReason removalReason) {
        throw new UnsupportedOperationException("Bodies of a non-simulated client world can only be removed by the server");
    }
}
