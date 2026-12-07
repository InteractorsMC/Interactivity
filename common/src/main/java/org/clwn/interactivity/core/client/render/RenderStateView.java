/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.core.client.render;

import org.clwn.interactivity.api.physics.body.Body;
import org.jetbrains.annotations.Nullable;

/**
 * The body states a client world offers to the renderer. Only used on the client main thread.
 */
public interface RenderStateView {
    /**
     * Number of slots to iterate, slots without a body return {@code null} from {@link #getBody(int)}.
     */
    int getSlotCount();

    @Nullable Body getBody(int slot);

    boolean resolve(int slot, RenderStatePair out);
}
