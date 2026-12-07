/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.core.client.physics;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.clwn.interactivity.Interactivity;
import org.clwn.interactivity.api.client.physics.ClientPhysicsPipeline;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;
import org.clwn.interactivity.core.client.event.lifecycle.ClientLevelLifecycleEvents;
import org.clwn.interactivity.core.client.physics.world.ClientPhysicsWorldInternal;
import org.clwn.interactivity.core.client.physics.world.EstimatedClientPhysicsWorldImpl;
import org.clwn.interactivity.core.client.physics.world.IntegratedPhysicsWorldImpl;
import org.clwn.interactivity.core.config.InteractivityConfig;
import org.clwn.interactivity.core.physics.PhysicsPipelineImpl;
import org.clwn.interactivity.core.physics.world.PhysicsWorldImpl;
import org.clwn.interactivity.core.physics.world.ServerPhysicsWorldImpl;
import org.jetbrains.annotations.Nullable;

public final class ClientPhysicsPipelineImpl extends PhysicsPipelineImpl implements ClientPhysicsPipeline {
    public static ClientPhysicsPipelineImpl INSTANCE;

    public ClientPhysicsPipelineImpl() {
        super();

        ClientLevelLifecycleEvents.LEVEL_LOAD_EVENT.subscribe(event -> createClientPhysicsWorld(event.level()));
        ClientLevelLifecycleEvents.LEVEL_UNLOAD_EVENT.subscribe(event -> removePhysicsWorld(event.level()));
    }

    @Override
    protected ServerPhysicsWorldImpl newServerPhysicsWorld(ServerLevel level) {
        if (InteractivityConfig.integratedPhysicsWorld && !level.getServer().isDedicatedServer()) {
            return new IntegratedPhysicsWorldImpl(level, getPhysicsSimulationConfig());
        }
        return super.newServerPhysicsWorld(level);
    }


    private void createClientPhysicsWorld(ClientLevel level) {
        IntegratedPhysicsWorldImpl integratedWorld = getIntegratedPhysicsWorld(level);
        if (integratedWorld != null) {
            Interactivity.LOGGER.info("Attaching client level to integrated physics world: {}", level.dimension().location());
            integratedWorld.attach(level);
            registerAlias(level, integratedWorld);
            return;
        }

        Interactivity.LOGGER.info("Initializing client physics world for level: {}", level.dimension().location());

        // todo: use the simulated world when client-side prediction is enabled and implemented
        EstimatedClientPhysicsWorldImpl world = new EstimatedClientPhysicsWorldImpl(level);
        registerWorld(level, world);
    }

    @Override
    public @Nullable IntegratedPhysicsWorldImpl getIntegratedPhysicsWorld(ClientLevel level) {
        IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
        if (server == null) {
            return null;
        }

        ServerLevel serverLevel = server.getLevel(level.dimension());
        if (serverLevel == null) {
            return null;
        }

        return getPhysicsWorld(serverLevel) instanceof IntegratedPhysicsWorldImpl world ? world : null;
    }

    @Override
    protected void onAliasRemoved(Level level, PhysicsWorldImpl physicsWorld) {
        if (physicsWorld instanceof IntegratedPhysicsWorldImpl integratedWorld && integratedWorld.getClientLevel() == level) {
            Interactivity.LOGGER.info("Detaching client level from integrated physics world: {}", level.dimension().location());
            integratedWorld.detach();
        }
    }

    @Override
    public ClientPhysicsWorldInternal getCurrentClientPhysicsWorld() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return null;
        }

        PhysicsWorld world = getPhysicsWorld(level);
        return world instanceof ClientPhysicsWorldInternal clientPhysicsWorld ? clientPhysicsWorld : null;
    }
}
