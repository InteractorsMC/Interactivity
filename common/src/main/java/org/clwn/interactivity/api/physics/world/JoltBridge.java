package org.clwn.interactivity.api.physics.world;

import com.github.stephengold.joltjni.*;
import org.jetbrains.annotations.ApiStatus;

/**
 * Full access to the Jolt physics system of a {@link SimulatedPhysicsWorld}.
 * <p>
 * Modifications should be done on the physics thread, see {@link SimulatedPhysicsWorld#execute(Runnable)}.
 */
public interface JoltBridge extends ConstJoltBridge {
    @Override
    @ApiStatus.Experimental
    PhysicsSystem getPhysicsSystem();

    BodyInterface getBodyInterface();

    BodyInterface getBodyInterfaceNoLock();
}
