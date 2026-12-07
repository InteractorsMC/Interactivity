package org.clwn.interactivity.core.physics.body.store;

import lombok.Getter;

public class ServerBodyDataStore extends SimulatedBodyDataStore {
    @Getter
    SimulatedPhysicsStateContainer physicsStateContainer;

    @Getter
    HistoricalPhysicsStateContainer history;

    public ServerBodyDataStore() {
        super();
    }

    protected int getHistorySize() {
        return 0;
    }

    @Override
    protected void allocate(int newCapacity) {
        SimulatedPhysicsStateContainer newContainer = new SimulatedPhysicsStateContainer(newCapacity);

        if (physicsStateContainer != null) {
            physicsStateContainer.copyTo(newContainer);
        }

        if (history == null) {
            history = new HistoricalPhysicsStateContainer(getHistorySize(), newCapacity);
        } else {
            history.allocate(newCapacity);
        }

        this.physicsStateContainer = newContainer;
        this.capacity = newCapacity;
    }
}
