package ru.seacurse;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SeaCurse.ID)
public class Events {
    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("wolf")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("give")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> wolf(ctx, true))))
                .then(Commands.literal("remove")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> wolf(ctx, false)))));
        event.getDispatcher().register(Commands.literal("business")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("give")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> business(ctx, true))))
                .then(Commands.literal("remove")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> business(ctx, false)))));
        event.getDispatcher().register(Commands.literal("enderheir")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("give")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> heir(ctx, true))))
                .then(Commands.literal("remove")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> heir(ctx, false)))));
        event.getDispatcher().register(Commands.literal("seacurse")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("give")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> apply(ctx, true))))
                .then(Commands.literal("remove")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> apply(ctx, false)))));
    }

    private static int apply(CommandContext<CommandSourceStack> ctx, boolean value) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
        if (value && Roles.any(player)) {
            ctx.getSource().sendFailure(Component.literal("У игрока уже есть другая роль"));
            return 0;
        }
        Curse.set(player, value);
        String text = value ? "Проклятье моря наложено: " : "Проклятье моря снято: ";
        ctx.getSource().sendSuccess(() -> Component.literal(text + player.getGameProfile().getName()), true);
        return 1;
    }

    private static int wolf(CommandContext<CommandSourceStack> ctx, boolean value) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
        if (value && Roles.any(player)) {
            ctx.getSource().sendFailure(Component.literal("У игрока уже есть другая роль"));
            return 0;
        }
        WolfRole.set(player, value);
        String text = value ? "Волк: " : "Роль волка снята: ";
        ctx.getSource().sendSuccess(() -> Component.literal(text + player.getGameProfile().getName()), true);
        return 1;
    }

    private static int business(CommandContext<CommandSourceStack> ctx, boolean value) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
        if (value && Roles.any(player)) {
            ctx.getSource().sendFailure(Component.literal("У игрока уже есть другая роль"));
            return 0;
        }
        Business.set(player, value);
        String text = value ? "Бизнесмен: " : "Роль бизнесмена снята: ";
        ctx.getSource().sendSuccess(() -> Component.literal(text + player.getGameProfile().getName()), true);
        return 1;
    }

    private static int heir(CommandContext<CommandSourceStack> ctx, boolean value) throws CommandSyntaxException {
        ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
        if (value && Roles.any(player)) {
            ctx.getSource().sendFailure(Component.literal("У игрока уже есть другая роль"));
            return 0;
        }
        Heir.set(player, value);
        if (!value) player.removeEffect(SeaCurse.SHIELD.get());
        String text = value ? "Наследник энда: " : "Роль наследника снята: ";
        ctx.getSource().sendSuccess(() -> Component.literal(text + player.getGameProfile().getName()), true);
        return 1;
    }

    @SubscribeEvent
    public static void eat(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player && Curse.has(player)
                && (event.getItem().is(Items.PORKCHOP) || event.getItem().is(Items.COOKED_PORKCHOP))) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 0));
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
        }
    }

    @SubscribeEvent
    public static void pie(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player && Heir.has(player)
                && event.getItem().is(Items.PUMPKIN_PIE)) {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0));
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 260, 0));
        }
    }

    private static boolean forbidden(Entity entity) {
        return entity instanceof AbstractMinecart
                || (entity instanceof Boat && !(entity instanceof SeaVessel));
    }

    @SubscribeEvent
    public static void mount(EntityMountEvent event) {
        if (event.isMounting() && event.getEntityMounting() instanceof Player player
                && Curse.has(player) && forbidden(event.getEntityBeingMounted())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void interact(PlayerInteractEvent.EntityInteract event) {
        if (Curse.has(event.getEntity()) && forbidden(event.getTarget())) {
            event.setCancellationResult(InteractionResult.FAIL);
            event.setCanceled(true);
        }
    }
}
