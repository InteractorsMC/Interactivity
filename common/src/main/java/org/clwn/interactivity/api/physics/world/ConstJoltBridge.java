/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.api.physics.world;

import com.github.stephengold.joltjni.readonly.*;
import org.jetbrains.annotations.ApiStatus;

/**
 * Read-only access to the Jolt physics system of a {@link PhysicsWorld}.
 * <p>
 * Every physics world has one, including worlds that do not simulate (their bodies are kinematic copies of the server bodies).
 * <p>
 * Queries are best run on the thread that owns the world ({@link PhysicsWorld#execute(Runnable)},
 * or a physics tick event for simulated worlds).
 */
public interface ConstJoltBridge {
    @ApiStatus.Experimental
    ConstPhysicsSystem getPhysicsSystem();

    /**
     * @apiNote Can be used on any thread, even when simulation step is running.
     */
    ConstBroadPhaseQuery getBroadPhaseQuery();

    /**
     * @apiNote Can be used on any thread, but locks the bodies it touches.
     */
    ConstNarrowPhaseQuery getNarrowPhaseQuery();

    /**
     * @apiNote Must be used on physics thread.
     */
    ConstNarrowPhaseQuery getNarrowPhaseQueryNoLock();

    /**
     * @apiNote Can be used on any thread, but locks the bodies it touches.
     */
    ConstBodyLockInterfaceLocking getBodyLockInterface();

    /**
     * @apiNote Must be used on physics thread.
     */
    ConstBodyLockInterfaceNoLock getBodyLockInterfaceNoLock();
}
