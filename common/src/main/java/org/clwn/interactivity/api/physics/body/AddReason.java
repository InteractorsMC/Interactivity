/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.api.physics.body;

public enum AddReason {
    /**
     * The body is new, for example spawned by a command or a mod.
     */
    SPAWNED,

    /**
     * The body was saved before and is restored because its chunks loaded.
     */
    LOADED,

    /**
     * The body is being added on estimated client because any reason.
     */
    TRACKED,
}
