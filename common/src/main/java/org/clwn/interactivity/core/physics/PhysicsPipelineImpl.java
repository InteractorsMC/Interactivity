/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.core.physics;

import com.github.stephengold.joltjni.Jolt;
import com.github.stephengold.joltjni.JoltPhysicsObject;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.clwn.interactivity.Interactivity;
import org.clwn.interactivity.api.physics.PhysicsPipeline;
import org.clwn.interactivity.api.physics.event.PhysicsWorldLifecycleEvent;
import org.clwn.interactivity.api.physics.world.PhysicsWorld;
import org.clwn.interactivity.core.event.external.EventBusImpl;
import org.clwn.interactivity.core.event.internal.lifecycle.LevelLifecycleEvents;
import org.clwn.interactivity.core.event.internal.lifecycle.LevelTickEvents;
import org.clwn.interactivity.core.event.internal.lifecycle.PlayerLifecycleEvents;
import org.clwn.interactivity.core.network.packet.s2c.S2CPhysicsConfigPacket;
import org.clwn.interactivity.core.physics.world.PhysicsSimulationConfig;
import org.clwn.interactivity.core.physics.world.PhysicsWorldImpl;
import org.clwn.interactivity.core.physics.world.ServerPhysicsWorldImpl;
import org.clwn.interactivity.core.util.platform.Services;
import org.clwn.interactivity.core.util.platform.services.INetworkingHelper;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PhysicsPipelineImpl implements PhysicsPipeline {
    public static PhysicsPipelineImpl INSTANCE;
    private static final Map<Level, PhysicsWorldImpl> physicsWorlds = new ConcurrentHashMap<>();

    @Getter
    private final PhysicsLayerRegistryImpl physicsLayerRegistry;

    @Getter @Setter
    private PhysicsSimulationConfig physicsSimulationConfig;

    public PhysicsPipelineImpl() {
        LevelLifecycleEvents.LEVEL_LOAD_EVENT.subscribe((event) -> createServerPhysicsWorld(event.level()));
        LevelLifecycleEvents.LEVEL_UNLOAD_EVENT.subscribe((event) -> removePhysicsWorld(event.level()));
        LevelTickEvents.END.subscribe(this::publishPlayers);
        PlayerLifecycleEvents.PLAYER_JOIN_EVENT.subscribe(this::notifyConfig);

        JoltPhysicsObject.startCleaner();
        Jolt.registerDefaultAllocator();

        Jolt.installDefaultTraceCallback();
        Jolt.installDefaultAssertCallback();

        boolean success = Jolt.newFactory();
        assert success;

        Jolt.registerTypes();

        this.physicsLayerRegistry = new PhysicsLayerRegistryImpl();
        this.physicsSimulationConfig = new PhysicsSimulationConfig(this.physicsLayerRegistry);
    }

    // todo: reset config on client on disconnect

    public void handleConfig(S2CPhysicsConfigPacket syncPacket) {
        this.physicsSimulationConfig = new PhysicsSimulationConfig(
                this.physicsLayerRegistry,
                syncPacket,
                this.physicsSimulationConfig.tempAllocatorSize()
        );
    }

    @Override
    public @Nullable PhysicsWorld getPhysicsWorld(Level level) {
        return physicsWorlds.get(level);
    }

    public PhysicsWorldImpl createServerPhysicsWorld(ServerLevel level) {
        PhysicsWorldImpl physicsWorld = newServerPhysicsWorld(level);

        Interactivity.LOGGER.info("Initializing physics world for level: {}", level.dimension().location());
        registerWorld(level, physicsWorld);
        return physicsWorld;
    }

    protected ServerPhysicsWorldImpl newServerPhysicsWorld(ServerLevel level) {
        return new ServerPhysicsWorldImpl(level, physicsSimulationConfig);
    }

    /**
     * Registers an already constructed world for a level and initializes it.
     */
    public void registerWorld(Level level, PhysicsWorldImpl physicsWorld) {
        physicsWorlds.put(level, physicsWorld);
        physicsWorld.init();
        EventBusImpl.INSTANCE.publishEvent(new PhysicsWorldLifecycleEvent.Created(physicsWorld));
    }

    /**
     * Register an alias for existing physics world.
     */
    protected void registerAlias(Level level, PhysicsWorldImpl physicsWorld) {
        physicsWorlds.put(level, physicsWorld);
    }

    public void removePhysicsWorld(Level level) {
        PhysicsWorldImpl physicsWorld = physicsWorlds.remove(level);
        if (physicsWorld == null) {
            return;
        }

        if (physicsWorld.getLevel() != level) {
            onAliasRemoved(level, physicsWorld);
            return;
        }

        // Remove all aliases for this physics world
        physicsWorlds.entrySet().removeIf(entry -> {
            if (entry.getValue() != physicsWorld) {
                return false;
            }
            onAliasRemoved(entry.getKey(), physicsWorld);
            return true;
        });

        Interactivity.LOGGER.info("Removing physics world for level: {}", level.dimension().location());
        EventBusImpl.INSTANCE.publishEvent(new PhysicsWorldLifecycleEvent.Removed(physicsWorld));
        physicsWorld.close();
    }

    protected void onAliasRemoved(Level level, PhysicsWorldImpl physicsWorld) {
    }

    // todo: this is not really appropriate place for networking
    private void publishPlayers(LevelTickEvents.ServerLevelTickEvent event) {
        if (physicsWorlds.get(event.level()) instanceof ServerPhysicsWorldImpl serverWorld) {
            serverWorld.getNetworkDispatcher().publishPlayers(event.level());
        }
    }

    private void notifyConfig(PlayerLifecycleEvents.PlayerJoinEvent event) {
        if (physicsWorlds.get(event.player().serverLevel()) instanceof ServerPhysicsWorldImpl world && world.isLocalPlayer(event.player())) {
            return;
        }

        Services.PLATFORM_NETWORK.sendPacketToPlayer(
                event.player(),
                new S2CPhysicsConfigPacket(physicsSimulationConfig),
                INetworkingHelper.PacketStageType.PLAY,
                null
        );
    }
}
