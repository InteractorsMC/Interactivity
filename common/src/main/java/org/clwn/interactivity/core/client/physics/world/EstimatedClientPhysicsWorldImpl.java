/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.core.client.physics.world;

import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.clwn.interactivity.api.client.physics.world.EstimatedClientPhysicsWorld;
import org.clwn.interactivity.core.client.event.lifecycle.ClientTickEvents;
import org.clwn.interactivity.core.client.physics.ClientPhysicsClock;
import org.clwn.interactivity.core.client.physics.body.EstimatedClientBodyManager;
import org.clwn.interactivity.core.client.render.RenderStateView;
import org.clwn.interactivity.core.event.internal.Event;
import org.clwn.interactivity.core.physics.PhysicsPipelineImpl;
import org.clwn.interactivity.core.physics.world.PhysicsWorldImpl;
import org.jetbrains.annotations.NotNull;

/**
 * Client world that does not simulate anything.
 */
public class EstimatedClientPhysicsWorldImpl extends PhysicsWorldImpl implements EstimatedClientPhysicsWorld, RemoteClientPhysicsWorldInternal {
    @Getter
    private final ClientLevel clientLevel;

    @Getter
    private final EstimatedClientBodyManager bodyManager;

    @Getter
    private final ClientPhysicsClock clock = new ClientPhysicsClock();

    private Event.Subscription tickSubscription;

    private boolean broadPhaseDirty;


    public EstimatedClientPhysicsWorldImpl(ClientLevel level) {
        super(level, PhysicsPipelineImpl.INSTANCE.getPhysicsSimulationConfig());
        this.clientLevel = level;
        this.bodyManager = new EstimatedClientBodyManager(this);
    }

    @Override
    public void init() {
        super.init();
        this.tickSubscription = ClientTickEvents.END.subscribe(event -> optimizeBroadPhase());
        this.isRunning = true;
    }

    @Override
    public void close() {
        this.isRunning = false;
        if (this.tickSubscription != null) {
            this.tickSubscription.close();
            this.tickSubscription = null;
        }
        this.bodyManager.close();
        super.close();
    }

    @Override
    public RenderStateView getRenderStateView() {
        return bodyManager.getBodyDataStore();
    }

    public void markBroadPhaseDirty() {
        this.broadPhaseDirty = true;
    }

    private void optimizeBroadPhase() {
        if (!broadPhaseDirty) {
            return;
        }
        broadPhaseDirty = false;
        getJoltBridge().getPhysicsSystem().optimizeBroadPhase();
    }

    @Override
    public void onServerTick(int serverTick) {
        if (serverTick <= this.tick) {
            return;
        }

        this.tick = serverTick;
        this.clock.onPhysicsUpdate(serverTick);
    }

    /**
     * Runs the command on the client main thread, the only thread that touches this world.
     */
    @Override
    public void execute(@NotNull Runnable command) {
        Minecraft.getInstance().execute(command);
    }
}
