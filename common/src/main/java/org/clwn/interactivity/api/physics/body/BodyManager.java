package org.clwn.interactivity.api.physics.body;

import com.github.stephengold.joltjni.readonly.QuatArg;
import com.github.stephengold.joltjni.readonly.RVec3Arg;
import com.github.stephengold.joltjni.readonly.Vec3Arg;

import java.util.UUID;
import java.util.function.Consumer;

public interface BodyManager extends ConstBodyManager {
    <T extends Body> T spawnBody(BodyType<T> bodyType, RVec3Arg position, QuatArg rotation, Consumer<T> configurator);

    <T extends Body> void spawnConstructedBody(T body, RVec3Arg position, QuatArg rotation, Vec3Arg linearVelocity, Vec3Arg angularVelocity);

    default void removeBody(Body body, RemovalReason removalReason) {
        removeBody(body.getUuid(), removalReason);
    }
    void removeBody(UUID id, RemovalReason removalReason);

    void requestDataSync(Body body);
}
