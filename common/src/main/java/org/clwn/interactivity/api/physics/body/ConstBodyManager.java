/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.api.physics.body;

import org.jetbrains.annotations.ApiStatus;

import java.util.UUID;

/**
 * A read-only interface for managing physics bodies in a simulation.
 */
public interface ConstBodyManager {
    Body getBody(UUID id);

    // todo: is under questionable state
    @ApiStatus.Experimental
    Body getBodyByJoltId(int joltBodyId);

    @ApiStatus.Experimental
    default int getJoltBodyId(Body body) {
        return getJoltBodyId(body.getUuid());
    }

    @ApiStatus.Experimental
    int getJoltBodyId(UUID id);
}
