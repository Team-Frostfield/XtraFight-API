package team.frostfield.xtrafight.client.gui;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public record InteractionType(
        ResourceLocation id,
        ParameterizedHandler handler,
        List<Object> arguments
) {
    // 6 blocks
    public static final double MAX_INTERACTION_DISTANCE_SQR = 6.0 * 6.0;

    private static final Map<ResourceLocation, InteractionType> REGISTRY = new ConcurrentHashMap<>();

    @FunctionalInterface
    public interface ParameterizedHandler {
        void execute(ServerPlayer player, Entity target, IPayloadContext context, List<Object> args);
    }

    @FunctionalInterface
    public interface InteractionHandler {
        void handle(ServerPlayer player, Entity target, IPayloadContext context);
    }

    public InteractionType {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(handler, "handler must not be null");
        arguments = arguments == null ? List.of() : List.copyOf(arguments);
    }

    public static InteractionType register(InteractionType type) {
        Objects.requireNonNull(type, "type must not be null");
        REGISTRY.put(type.id(), type);
        return type;
    }

    public static InteractionType of(ResourceLocation id, ParameterizedHandler handler) {
        return register(new InteractionType(id, handler, List.of()));
    }

    public static InteractionType of(ResourceLocation id, InteractionHandler handler) {
        Objects.requireNonNull(handler, "handler must not be null");
        return register(new InteractionType(id, (player, target, ctx, args) -> handler.handle(player, target, ctx), List.of()));
    }

    public static InteractionType byId(ResourceLocation id) {
        return REGISTRY.getOrDefault(id, NONE);
    }

    public InteractionType withArgs(@Nullable Object... arguments) {
        List<Object> safeArgs = arguments == null ? List.of() : Arrays.asList(arguments);
        return new InteractionType(this.id, this.handler, safeArgs);
    }

    public void execute(ServerPlayer player, Entity target, IPayloadContext context) {
        this.execute(player, target, context, this.arguments);
    }

    public void execute(ServerPlayer player, Entity target, IPayloadContext context, List<Object> overrideArgs) {
        if (!target.isAlive() || player.distanceToSqr(target) > MAX_INTERACTION_DISTANCE_SQR) {
            return;
        }
        List<Object> resolvedArgs = (overrideArgs != null && !overrideArgs.isEmpty()) ? overrideArgs : this.arguments;
        this.handler.execute(player, target, context, resolvedArgs);
    }

    public void encodeToBuf(FriendlyByteBuf buf) {
        buf.writeResourceLocation(this.id);
        buf.writeVarInt(this.arguments.size());
        for (Object arg : this.arguments) {
            switch (arg) {
                case Float f -> {
                    buf.writeByte(1);
                    buf.writeFloat(f);
                }
                case Double d -> {
                    buf.writeByte(2);
                    buf.writeDouble(d);
                }
                case Integer i -> {
                    buf.writeByte(3);
                    buf.writeVarInt(i);
                }
                case Boolean b -> {
                    buf.writeByte(4);
                    buf.writeBoolean(b);
                }
                case String s -> {
                    buf.writeByte(5);
                    buf.writeUtf(s);
                }
                case ResourceLocation rl -> {
                    buf.writeByte(6);
                    buf.writeResourceLocation(rl);
                }
                case ItemStack stack when buf instanceof RegistryFriendlyByteBuf regBuf -> {
                    buf.writeByte(7);
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(regBuf, stack);
                }
                default -> buf.writeByte(0);
            }
        }
    }

    public static InteractionType decodeFromBuf(FriendlyByteBuf buf) {
        ResourceLocation id = buf.readResourceLocation();
        InteractionType base = byId(id);
        int count = buf.readVarInt();
        if (count <= 0) {
            return base;
        }

        List<Object> decodedArgs = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            byte tag = buf.readByte();
            switch (tag) {
                case 1 -> decodedArgs.add(buf.readFloat());
                case 2 -> decodedArgs.add(buf.readDouble());
                case 3 -> decodedArgs.add(buf.readVarInt());
                case 4 -> decodedArgs.add(buf.readBoolean());
                case 5 -> decodedArgs.add(buf.readUtf());
                case 6 -> decodedArgs.add(buf.readResourceLocation());
                case 7 -> {
                    if (buf instanceof RegistryFriendlyByteBuf regBuf) {
                        decodedArgs.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(regBuf));
                    }
                }
                default -> {}
            }
        }
        return new InteractionType(base.id(), base.handler(), decodedArgs);
    }

    // --- Built-in Interaction Types ---

    public static final InteractionType TALK = of(
            ResourceLocation.fromNamespaceAndPath("xtrafight", "talk"),
            (player, target, ctx) ->
                    player.sendSystemMessage(Component.literal("Interacted with " + target.getName().getString()))
    );

    public static final InteractionType ATTACK = of(
            ResourceLocation.fromNamespaceAndPath("xtrafight", "attack"),
            (player, target, ctx) ->
                    target.hurt(player.damageSources().playerAttack(player), 2.0F)
    );

    public static final InteractionType HEAL = of(
            ResourceLocation.fromNamespaceAndPath("xtrafight", "heal"),
            (player, target, ctx, args) -> {
                float amount = (!args.isEmpty() && args.getFirst() instanceof Number n) ? n.floatValue() : 4.0F;
                if (target instanceof LivingEntity living) {
                    living.heal(amount);
                }
            }
    );

    public static final InteractionType OPEN_TRADE = of(
            ResourceLocation.fromNamespaceAndPath("xtrafight", "open_trade"),
            (player, target, ctx) -> {
                if (target instanceof Villager villager && villager.getTradingPlayer() == null && !villager.isBaby()) {
                    villager.setTradingPlayer(player);
                    villager.openTradingScreen(player, villager.getDisplayName(), villager.getVillagerData().getLevel());
                }
            }
    );

    public static final InteractionType GIVE_ITEM = of(
            ResourceLocation.fromNamespaceAndPath("xtrafight", "give_item"),
            (player, target, ctx, args) -> {
                if (!args.isEmpty() && args.getFirst() instanceof ItemStack stack) {
                    ItemHandlerHelper.giveItemToPlayer(player, stack.copy());
                }
            }
    );

    public static final InteractionType NONE = of(
            ResourceLocation.fromNamespaceAndPath("xtrafight", "none"),
            (player, target, ctx) -> {}
    );
}