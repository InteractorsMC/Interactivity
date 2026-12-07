/*
 * Copyright (c) 2025-2026 xI-Mx-Ix
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.core.physics.world;

import com.github.stephengold.joltjni.*;
import com.github.stephengold.joltjni.enumerate.EActivation;
import com.github.stephengold.joltjni.enumerate.EMotionType;
import com.github.stephengold.joltjni.readonly.*;
import lombok.Getter;
import org.clwn.interactivity.Interactivity;
import org.clwn.interactivity.api.physics.behavior.RigidBehavior;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.api.physics.body.RigidBodyFactory;
import org.clwn.interactivity.api.physics.body.RigidProvider;
import org.clwn.interactivity.api.physics.world.JoltBridge;
import org.clwn.interactivity.core.physics.body.type.BodyTypeImpl;

import java.util.Optional;

public class JoltBridgeImpl implements JoltBridge {
    @Getter
    private final PhysicsSystem physicsSystem;

    public JoltBridgeImpl(PhysicsSystem physicsSystem) {
        this.physicsSystem = physicsSystem;
    }

    public <T extends Body> int createAndAddJoltRigidBody(T body, RVec3Arg position, QuatArg rotation, Vec3 linearVelocity, Vec3 angularVelocity, EActivation activation, EMotionType motionType) {
        try {
            Optional<RigidBehavior> behavior = body.getType().getBehavior(RigidBehavior.class);

            if (behavior.isEmpty()) {
                Interactivity.LOGGER.error("Body type {} has no rigid behavior", body.getType().getTypeId());
                return -1;
            }

            RigidProvider provider = behavior.get().rigidProvider();

            RigidBodyFactory factory = (shape, bcs) -> {
                bcs.setShape(shape.create().get());
                bcs.setPosition(position);
                bcs.setRotation(rotation);

                bcs.setLinearVelocity(linearVelocity);
                bcs.setAngularVelocity(angularVelocity);

                // Set the exact motion type requested by the body configuration
                bcs.setMotionType(motionType);

                // Ensure MotionProperties are created even for static bodies to allow future state transitions
                bcs.setAllowDynamicOrKinematic(true);

                bcs.setUserData(((BodyTypeImpl<?>) body.getType()).getNumericId() & 0xFFFFL);

                return this.physicsSystem.getBodyInterface().createAndAddBody(bcs, activation);
            };

            int bodyId = provider.createJoltBody(body, factory);

            if (bodyId == Jolt.cInvalidBodyId) {
                Interactivity.LOGGER.error("Jolt failed to create/add rigid body for {}", body.getPhysicsId());
                return -1;
            }

            body.setPhysicsId(bodyId);

            return bodyId;

        } catch (Exception e) {
            Interactivity.LOGGER.error("Failed to create/add rigid body {}", body.getPhysicsId(), e);
            return -1;
        }
    }

    public void destroyJoltBody(int bodyId) {
        BodyInterface bodyInterface = this.physicsSystem.getBodyInterface();

        bodyInterface.removeBody(bodyId);
        bodyInterface.destroyBody(bodyId);
    }

    @Override
    public BodyInterface getBodyInterface() {
        return this.physicsSystem.getBodyInterface();
    }

    @Override
    public BodyInterface getBodyInterfaceNoLock() {
        return this.physicsSystem.getBodyInterfaceNoLock();
    }

    @Override
    public ConstBodyLockInterfaceLocking getBodyLockInterface() {
        return this.physicsSystem.getBodyLockInterface();
    }

    @Override
    public ConstBodyLockInterfaceNoLock getBodyLockInterfaceNoLock() {
        return this.physicsSystem.getBodyLockInterfaceNoLock();
    }

    @Override
    public ConstBroadPhaseQuery getBroadPhaseQuery() {
        return this.physicsSystem.getBroadPhaseQuery();
    }

    @Override
    public ConstNarrowPhaseQuery getNarrowPhaseQuery() {
        return this.physicsSystem.getNarrowPhaseQuery();
    }

    @Override
    public ConstNarrowPhaseQuery getNarrowPhaseQueryNoLock() {
        return this.physicsSystem.getNarrowPhaseQueryNoLock();
    }
}
