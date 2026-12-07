/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.core.client.physics.world;

import org.clwn.interactivity.api.client.physics.world.ClientPhysicsWorld;
import org.clwn.interactivity.core.client.physics.ClientPhysicsClock;
import org.clwn.interactivity.core.client.render.RenderStateView;

public interface ClientPhysicsWorldInternal extends ClientPhysicsWorld {
    ClientPhysicsClock getClock();

    RenderStateView getRenderStateView();

    /**
     * Called at the start of every frame, before {@link #getClock()} and {@link #getRenderStateView()} are used.
     */
    default void prepareRender() {
    }
}