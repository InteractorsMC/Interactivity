/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.core.client.physics.body;

import org.clwn.interactivity.api.physics.body.AddReason;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.core.client.physics.body.store.IntegratedBodyDataStore;
import org.clwn.interactivity.core.physics.body.ServerBodyManager;
import org.clwn.interactivity.core.physics.world.ServerPhysicsWorldImpl;

/**
 * Body manager of an integrated world. Same as on a dedicated server, but the store also feeds the local renderer.
 */
public class IntegratedBodyManager extends ServerBodyManager {
    public IntegratedBodyManager(ServerPhysicsWorldImpl physicsWorld) {
        super(physicsWorld, new IntegratedBodyDataStore());
    }

    @Override
    public IntegratedBodyDataStore getBodyDataStore() {
        return (IntegratedBodyDataStore) bodyDataStore;
    }

    @Override
    protected void onBodyAdd(Body body, int index, AddReason addReason) {
        super.onBodyAdd(body, index, addReason);
        getBodyDataStore().record(index, physicsWorld.getTick() + 1); // will be read on the next tick if body is asleep
    }
}
