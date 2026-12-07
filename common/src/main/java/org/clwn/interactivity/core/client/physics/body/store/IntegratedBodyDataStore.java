/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.core.client.physics.body.store;

import lombok.Getter;
import org.clwn.interactivity.api.physics.body.Body;
import org.clwn.interactivity.core.client.render.RenderStatePair;
import org.clwn.interactivity.core.client.render.RenderStateView;
import org.clwn.interactivity.core.physics.body.store.PhysicsStateContainer;
import org.clwn.interactivity.core.physics.body.store.ServerBodyDataStore;
import org.clwn.interactivity.core.physics.body.store.SimulatedPhysicsStateContainer;

public class IntegratedBodyDataStore extends ServerBodyDataStore implements RenderStateView {
    public static final int HISTORY_SIZE = 3;

    /**
     * Newest tick whose entries are completely written.
     */
    @Getter
    private volatile int publishedTick;

    /**
     * {@link System#nanoTime()} at which {@link #publishedTick} was published.
     */
    @Getter
    private volatile long publishedNanos;

    private volatile PhysicsStateContainer publishedHistory;

    @Override
    protected int getHistorySize() {
        return HISTORY_SIZE;
    }

    public void record(int index, int tick) {
        SimulatedPhysicsStateContainer container = getPhysicsStateContainer();
        container.stateTick.put(index, tick);
        getHistory().write(index, container);
    }

    /**
     * Records every body that changed in the step and publishes the tick. Called on the physics thread after the sync.
     */
    public void recordStep(int tick) {
        SimulatedPhysicsStateContainer container = getPhysicsStateContainer();

        int count = container.getDirtyCount();
        for (int k = 0; k < count; k++) {
            record(container.dirtyIndices.get(k), tick);
        }

        this.publishedNanos = System.nanoTime();
        this.publishedHistory = getHistory().getData();
        this.publishedTick = tick;
    }

    @Override
    public Body getBody(int slot) {
        PhysicsStateContainer container = getPhysicsStateContainer();
        return slot < container.capacity ? container.bodies[slot] : null;
    }

    /**
     * Picks the newest entry up to the published tick and the newest entry before it.
     */
    @Override
    public boolean resolve(int slot, RenderStatePair out) {
        int published = this.publishedTick;
        PhysicsStateContainer history = this.publishedHistory;
        if (history == null) {
            return false;
        }

        // The buffer holds HISTORY_SIZE ticks of equal size
        int capacity = history.capacity / HISTORY_SIZE;
        if (slot >= capacity) {
            return false;
        }

        int currentEntry = -1, currentTick = 0;
        int previousEntry = -1, previousTick = 0;

        for (int k = 0; k < HISTORY_SIZE; k++) {
            int entry = capacity * k + slot;
            int tick = history.stateTick.get(entry);
            if (tick <= 0 || tick > published) {
                continue;
            }

            if (tick > currentTick) {
                previousEntry = currentEntry;
                previousTick = currentTick;
                currentEntry = entry;
                currentTick = tick;
            } else if (tick > previousTick) {
                previousEntry = entry;
                previousTick = tick;
            }
        }

        if (currentEntry == -1) {
            return false;
        }

        out.set(history, currentEntry, previousEntry == -1 ? null : history, previousEntry);
        return true;
    }
}
