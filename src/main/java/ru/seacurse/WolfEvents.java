package ru.seacurse;

import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.function.Predicate;

@Mod.EventBusSubscriber(modid = SeaCurse.ID)
public class WolfEvents {
    /* ПКМ косточкой по дикому волку: приручение с первого раза */
    @SubscribeEvent
    public static void tame(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (!WolfRole.has(player) || !(event.getTarget() instanceof Wolf wolf) || wolf.isTame()
                || !event.getItemStack().is(Items.BONE)) return;
        if (!event.getLevel().isClientSide) {
            if (!player.getAbilities().instabuild) event.getItemStack().shrink(1);
            wolf.tame(player);
            wolf.getNavigation().stop();
            wolf.setTarget(null);
            wolf.setOrderedToSit(true);
            event.getLevel().broadcastEntityEvent(wolf, (byte) 7);
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        event.setCanceled(true);
    }

    /* ПКМ косточкой в воздухе: съесть, 3 секунды регенерации, голод не восстанавливается */
    @SubscribeEvent
    public static void eat(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !WolfRole.has(player)
                || !event.getItemStack().is(Items.BONE)) return;
        if (player.hasEffect(MobEffects.REGENERATION)) {
            player.displayClientMessage(Component.literal("Регенерация ещё действует"), true);
            return;
        }
        if (!player.getAbilities().instabuild) event.getItemStack().shrink(1);
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0));
        ServerLevel level = player.serverLevel();
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.8F, 1.0F);
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.BONE)),
                player.getX(), player.getEyeY() - 0.2, player.getZ(), 8, 0.2, 0.1, 0.2, 0.05);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    /* дикие волки не нападают на игрока-волка */
    @SubscribeEvent
    public static void calm(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Wolf wolf && !wolf.isTame()
                && event.getNewTarget() instanceof Player player && WolfRole.has(player)) {
            event.setNewTarget(null);
        }
    }

    /* скелеты, овцы и кролики боятся игрока-волка, как обычного волка */
    @SubscribeEvent
    public static void fear(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof PathfinderMob mob)) return;
        if (!(mob instanceof AbstractSkeleton || mob instanceof Sheep || mob instanceof Rabbit)) return;
        Predicate<LivingEntity> isWolf = e -> e instanceof Player p && WolfRole.has(p);
        mob.goalSelector.addGoal(3, new AvoidEntityGoal<>(mob, Player.class, 6.0F, 1.0, 1.2,
                isWolf.and(EntitySelector.NO_CREATIVE_OR_SPECTATOR::test)));
    }

    /* в ночь полнолуния спать нельзя, но точка возрождения ставится */
    @SubscribeEvent
    public static void sleep(PlayerSleepInBedEvent event) {
        Player player = event.getEntity();
        if (!WolfRole.has(player) || player.level().getMoonPhase() != 0) return;
        if (player instanceof ServerPlayer server && event.getPos() != null) {
            server.setRespawnPosition(server.level().dimension(), event.getPos(), server.getYRot(), false, true);
        }
        player.displayClientMessage(Component.literal("Полнолуние: волк не может уснуть"), true);
        event.setResult(Player.BedSleepingProblem.OTHER_PROBLEM);
    }
}
