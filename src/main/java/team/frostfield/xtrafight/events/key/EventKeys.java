package team.frostfield.xtrafight.events.key;

import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventParameters;
import team.frostfield.xtrafight.events.dispatch.dispatchers.impls.ParameterizedEvent;
import team.frostfield.xtrafight.events.mc.client.ClientInitializeDispatchEvent;
import team.frostfield.xtrafight.events.mc.client.ClientTickDispatchEvent;
import team.frostfield.xtrafight.events.mc.client.WorldLoadDispatchEvent;
import team.frostfield.xtrafight.events.mc.entity.EntityPlaySoundDispatchEvent;
import team.frostfield.xtrafight.events.mc.entity.EntitySummonDispatchEvent;
import team.frostfield.xtrafight.events.mc.player.PlayerJoinDispatchEvent;
import team.frostfield.xtrafight.events.mc.player.PlayerTickDispatchEvent;
import team.frostfield.xtrafight.events.mc.server.ServerInitializeDispatchEvent;
import team.frostfield.xtrafight.events.mc.server.ServerStopDispatchEvent;
import team.frostfield.xtrafight.events.mc.server.ServerTickDispatchEvent;
import team.frostfield.xtrafight.events.xtrafight.dispatch.DispatchingEvent;
import team.frostfield.xtrafight.events.xtrafight.entity.EntityInteractDispatchEvent;
import team.frostfield.xtrafight.events.xtrafight.player.AddPlayerMotionsDispatchEvent;
import team.frostfield.xtrafight.events.xtrafight.player.CounterAttackDispatchEvent;
import team.frostfield.xtrafight.events.xtrafight.player.HeavyAttackDispatchEvent;
import team.frostfield.xtrafight.events.xtrafight.registry.CameraAnimationRegistryDispatchEvent;
import team.frostfield.xtrafight.events.xtrafight.skill.AddGuardMotionsDispatchEvent;

public interface EventKeys {
    // XtraFight keys
    EventKey<DispatchingEvent, DispatchingEvent.DispatchingParams> DISPATCHING = create(DispatchingEvent.class, DispatchingEvent.DispatchingParams.class);
    EventKey<EntityInteractDispatchEvent, EntityInteractDispatchEvent.EntityInteractParams> ENTITY_INTERACTION = create(EntityInteractDispatchEvent.class, EntityInteractDispatchEvent.EntityInteractParams.class);
    EventKey<AddPlayerMotionsDispatchEvent, AddPlayerMotionsDispatchEvent.AddPlayerMotionParams> ADD_PLAYER_MOTION = create(AddPlayerMotionsDispatchEvent.class, AddPlayerMotionsDispatchEvent.AddPlayerMotionParams.class);
    EventKey<CounterAttackDispatchEvent, CounterAttackDispatchEvent.CounterAttackParams> COUNTER_ATTACK = create(CounterAttackDispatchEvent.class, CounterAttackDispatchEvent.CounterAttackParams.class);
    EventKey<HeavyAttackDispatchEvent, HeavyAttackDispatchEvent.HeavyAttackParams> HEAVY_ATTACK = create(HeavyAttackDispatchEvent.class, HeavyAttackDispatchEvent.HeavyAttackParams.class);
    EventKey<CameraAnimationRegistryDispatchEvent, CameraAnimationRegistryDispatchEvent.CameraRegistryParams> CAMERA_ANIMATION_REGISTRY = create(CameraAnimationRegistryDispatchEvent.class, CameraAnimationRegistryDispatchEvent.CameraRegistryParams.class);
    EventKey<AddGuardMotionsDispatchEvent.Normal, AddGuardMotionsDispatchEvent.AddGuardMotionParams> ADD_GUARD_NORMAL = create(AddGuardMotionsDispatchEvent.Normal.class, AddGuardMotionsDispatchEvent.AddGuardMotionParams.class);
    EventKey<AddGuardMotionsDispatchEvent.Parry, AddGuardMotionsDispatchEvent.AddGuardMotionParams> ADD_GUARD_PARRY = create(AddGuardMotionsDispatchEvent.Parry.class, AddGuardMotionsDispatchEvent.AddGuardMotionParams.class);

    // Minecraft keys
    EventKey<ClientInitializeDispatchEvent.Pre, ClientInitializeDispatchEvent.ClientInitParams> CLIENT_INIT_PRE = create(ClientInitializeDispatchEvent.Pre.class, ClientInitializeDispatchEvent.ClientInitParams.class);
    EventKey<ClientInitializeDispatchEvent.Post, ClientInitializeDispatchEvent.ClientInitParams> CLIENT_INIT_POST = create(ClientInitializeDispatchEvent.Post.class, ClientInitializeDispatchEvent.ClientInitParams.class);
    EventKey<ClientTickDispatchEvent, ClientTickDispatchEvent.ClientTickParams> CLIENT_TICK = create(ClientTickDispatchEvent.class, ClientTickDispatchEvent.ClientTickParams.class);

    EventKey<WorldLoadDispatchEvent.Join, WorldLoadDispatchEvent.WorldLoadParams> WORLD_JOIN = create(WorldLoadDispatchEvent.Join.class, WorldLoadDispatchEvent.WorldLoadParams.class);
    EventKey<WorldLoadDispatchEvent.Create, WorldLoadDispatchEvent.WorldLoadParams> WORLD_CREATE = create(WorldLoadDispatchEvent.Create.class, WorldLoadDispatchEvent.WorldLoadParams.class);
    EventKey<WorldLoadDispatchEvent.Initialize, WorldLoadDispatchEvent.WorldLoadParams> WORLD_INIT = create(WorldLoadDispatchEvent.Initialize.class, WorldLoadDispatchEvent.WorldLoadParams.class);

    EventKey<EntityPlaySoundDispatchEvent, EntityPlaySoundDispatchEvent.EntityPlaySoundParams> ENTITY_PLAY_SOUND = create(EntityPlaySoundDispatchEvent.class, EntityPlaySoundDispatchEvent.EntityPlaySoundParams.class);
    EventKey<EntitySummonDispatchEvent.Client, EntitySummonDispatchEvent.EntitySummonParams> ENTITY_SUMMON_CLIENT = create(EntitySummonDispatchEvent.Client.class, EntitySummonDispatchEvent.EntitySummonParams.class);
    EventKey<EntitySummonDispatchEvent.Server, EntitySummonDispatchEvent.EntitySummonParams> ENTITY_SUMMON_SERVER = create(EntitySummonDispatchEvent.Server.class, EntitySummonDispatchEvent.EntitySummonParams.class);

    EventKey<PlayerJoinDispatchEvent.Client, PlayerJoinDispatchEvent.PlayerJoinWorldParams> PLAYER_JOIN_CLIENT = create(PlayerJoinDispatchEvent.Client.class, PlayerJoinDispatchEvent.PlayerJoinWorldParams.class);
    EventKey<PlayerJoinDispatchEvent.Server, PlayerJoinDispatchEvent.PlayerJoinWorldParams> PLAYER_JOIN_SERVER = create(PlayerJoinDispatchEvent.Server.class, PlayerJoinDispatchEvent.PlayerJoinWorldParams.class);
    EventKey<PlayerTickDispatchEvent, PlayerTickDispatchEvent.PlayerTickParams> PLAYER_TICK = create(PlayerTickDispatchEvent.class, PlayerTickDispatchEvent.PlayerTickParams.class);

    EventKey<ServerInitializeDispatchEvent.Pre, ServerInitializeDispatchEvent.ServerInitParams> SERVER_INIT_PRE = create(ServerInitializeDispatchEvent.Pre.class, ServerInitializeDispatchEvent.ServerInitParams.class);
    EventKey<ServerInitializeDispatchEvent.Post, ServerInitializeDispatchEvent.ServerInitParams> SERVER_INIT_POST = create(ServerInitializeDispatchEvent.Post.class, ServerInitializeDispatchEvent.ServerInitParams.class);
    EventKey<ServerStopDispatchEvent, ServerStopDispatchEvent.ServerStopParams> SERVER_STOP = create(ServerStopDispatchEvent.class, ServerStopDispatchEvent.ServerStopParams.class);
    EventKey<ServerTickDispatchEvent, ServerTickDispatchEvent.ServerTickParams> SERVER_TICK = create(ServerTickDispatchEvent.class, ServerTickDispatchEvent.ServerTickParams.class);

    static <E extends DispatchEvent & ParameterizedEvent, P extends EventParameters> EventKey<E, P> create(Class<E> eventCls, Class<P> paramsCls) {
        return EventKey.of(eventCls, paramsCls);
    }
}