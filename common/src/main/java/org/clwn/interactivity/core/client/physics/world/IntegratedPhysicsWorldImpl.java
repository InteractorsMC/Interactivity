/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.core.client.physics.world;

import lombok.Getter;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.clwn.interactivity.api.client.physics.world.IntegratedPhysicsWorld;
import org.clwn.interactivity.core.client.physics.ClientPhysicsClock;
import org.clwn.interactivity.core.client.physics.body.IntegratedBodyManager;
import org.clwn.interactivity.core.client.physics.body.store.IntegratedBodyDataStore;
import org.clwn.interactivity.core.client.render.RenderStateView;
import org.clwn.interactivity.core.physics.body.ServerBodyManager;
import org.clwn.interactivity.core.physics.world.PhysicsSimulationConfig;
import org.clwn.interactivity.core.physics.world.ServerPhysicsWorldImpl;
import org.jetbrains.annotations.Nullable;

public class IntegratedPhysicsWorldImpl extends ServerPhysicsWorldImpl implements IntegratedPhysicsWorld, ClientPhysicsWorldInternal {
    private volatile @Nullable ClientLevel clientLevel;

    @Getter
    private final ClientPhysicsClock clock = new ClientPhysicsClock();

    /**
     * Newest published tick fed into {@link #clock}.
     */
    private int clockTick;

    public IntegratedPhysicsWorldImpl(ServerLevel level, PhysicsSimulationConfig physicsSimulationConfig) {
        super(level, physicsSimulationConfig);
    }

    @Override
    protected ServerBodyManager createBodyManager() {
        return new IntegratedBodyManager(this);
    }

    @Override
    public IntegratedBodyManager getBodyManager() {
        return (IntegratedBodyManager) bodyManager;
    }

    @Override
    public @Nullable ClientLevel getClientLevel() {
        return clientLevel;
    }

    public void attach(ClientLevel level) {
        this.clientLevel = level;
    }

    public void detach() {
        this.clientLevel = null;
    }

    /**
     * The host of a singleplayer or LAN world renders this world itself.
     */
    @Override
    public boolean isLocalPlayer(ServerPlayer player) {
        return serverLevel.getServer().isSingleplayerOwner(player.getGameProfile());
    }

    @Override
    public void close() {
        super.close();
        this.clientLevel = null;
    }

    @Override
    protected void afterSync(int tick) {
        getBodyManager().getBodyDataStore().recordStep(tick);
        super.afterSync(tick);
    }

    @Override
    public RenderStateView getRenderStateView() {
        return getBodyManager().getBodyDataStore();
    }

    @Override
    public void prepareRender() {
        IntegratedBodyDataStore store = getBodyManager().getBodyDataStore();
        int published = store.getPublishedTick();

        if (published > clockTick) {
            clockTick = published;
            // We are updating clock here because this runs on the render thread
            clock.onPhysicsUpdate(published, store.getPublishedNanos());
        }
    }
}
