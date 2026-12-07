/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.core.client.render;

import org.clwn.interactivity.core.physics.body.store.PhysicsStateContainer;
import org.jetbrains.annotations.Nullable;

/**
 * The two states a body is drawn between: the newest one and the one before it.
 */
public final class RenderStatePair {
    public PhysicsStateContainer current;
    public int currentIndex;

    /**
     * {@code null} or a slot with tick {@code 0} when there is no previous state.
     */
    public @Nullable PhysicsStateContainer previous;
    public int previousIndex;

    public void set(PhysicsStateContainer current, int currentIndex, @Nullable PhysicsStateContainer previous, int previousIndex) {
        this.current = current;
        this.currentIndex = currentIndex;
        this.previous = previous;
        this.previousIndex = previousIndex;
    }
}
