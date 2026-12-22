# Changelog

## 0.2.2

### Added
- Setting block sizes: `/interactivity summon interactivity:block{size:2}` or `{size:[2.0,0.5,1.0]}`.

### Fixed
- Fixed issue with remote physics world where infinite recursion happened

## 0.2.1

### Changed
- Every physics world now comes with `ConstBodyManager`, read-only body manager.
- Body Added/Removed events are now fired on estimated client world

## 0.2.0

### Added
- Every physics world now owns a Jolt `PhysicsSystem`. A read-only `ConstJoltBridge` is available on every `PhysicsWorld`; the mutable `JoltBridge` stays on `SimulatedPhysicsWorld`. The client world mirrors server bodies as kinematic bodies.
- Integrated physics world for singleplayer and LAN hosts: one world per dimension, rendered directly by the local client without physics packets. Toggle with the `integratedPhysicsWorld` config option.
- Native contact listener and body pair ignore.
- `/interactivity collision` command.
- `PhysicsWorldLifecycleEvent.Created` / `Removed` events.
- `RegisterBehaviorsEvent` and `RegisterBodyTypesEvent`; behaviors, body types and renderers are now registered through events.
- `BodyManager#getBodyByJoltId` (experimental).
- `BodyManager#spawnConstructedBody` is now part of the public API.
- `InteractivityAPI#getBehaviorRegistry`.
- Jolt codecs in `InteractivityCodecs`.
- `RenderPassChecker` client utility with a fallback when no `RenderPassProvider` is present.

### Changed
- **Breaking:** renamed events: `BodyLifecycleEvent.BodyAddedEvent`/`BodyRemovedEvent`/`BodyActivatedEvent`/`BodyDeactivatedEvent` → `Added`/`Removed`/`Activated`/`Deactivated`, `PhysicsTickEvent.PrePhysicsTickEvent`/`PostPhysicsTickEvent` → `PreTick`/`PostTick`.
- **Breaking:** `BehaviorRegistry#registerBehavior` was removed, register behaviors from `RegisterBehaviorsEvent` instead.
- Custom event bus; body add/remove events now also fire on the client.
- `Conversions` accept Jolt/JOML argument types (`Vec3Arg`, `Vector3fc`, `Position`, ...).
- Shape debug renderer reads the current world, so it also works in multiplayer.
- Natives are shaded into the mod jar instead of being jar-in-jar'd.
- Sources and javadoc jars are generated from delomboked sources.

### Fixed
- Client clock not synced from body spawn packets.
- Wrong network transport sorting order.
