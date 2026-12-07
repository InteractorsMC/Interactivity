/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.core.client.physics.world;

import org.clwn.interactivity.core.client.physics.body.ClientBodyManager;
import org.clwn.interactivity.core.physics.body.AbstractBodyManager;

/**
 * A client world that receives its bodies from the server over the network.
 */
public interface RemoteClientPhysicsWorldInternal extends ClientPhysicsWorldInternal {
    <T extends AbstractBodyManager & ClientBodyManager> T getBodyManager();

    void onServerTick(int serverTick);
}
