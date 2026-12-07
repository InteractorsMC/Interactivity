/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.api.client.physics.world;

import net.minecraft.client.multiplayer.ClientLevel;
import org.clwn.interactivity.api.physics.world.ServerPhysicsWorld;
import org.clwn.interactivity.api.util.Side;
import org.jetbrains.annotations.Nullable;

/**
 * The physics world of a dimension in singleplayer or on a LAN host.
 * <p>
 * Acts as server and client physics world at the same time.
 */
public interface IntegratedPhysicsWorld extends ServerPhysicsWorld, ClientPhysicsWorld {
    @Override
    @Nullable ClientLevel getClientLevel();

    @Override
    default Side getSide() {
        return Side.BOTH;
    }
}
