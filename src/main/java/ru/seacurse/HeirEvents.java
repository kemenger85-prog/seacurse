package ru.seacurse;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Iterator;

@Mod.EventBusSubscriber(modid = SeaCurse.ID)
public class HeirEvents {
    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)
                || !player.isAlive()) return;
        boolean heir = Heir.has(player);
        boolean holding = player.getMainHandItem().is(SeaCurse.TOME.get())
                || player.getOffhandItem().is(SeaCurse.TOME.get());

        if ((heir || holding) && player.tickCount % 5 == 0 && !player.isSpectator()) {
            player.serverLevel().sendParticles(ParticleTypes.PORTAL,
                    player.getX(), player.getY() + 0.8, player.getZ(), holding ? 8 : 2, 0.3, 0.5, 0.3, 0.3);
        }
        if (heir && !player.hasEffect(SeaCurse.HEIR_MARK.get())) {
            player.addEffect(new MobEffectInstance(SeaCurse.HEIR_MARK.get(), -1, 0, false, false, false));
        } else if (!heir && player.hasEffect(SeaCurse.HEIR_MARK.get())) {
            player.removeEffect(SeaCurse.HEIR_MARK.get());
        }
        if (holding && !heir) {
            refresh(player, MobEffects.WITHER, 1, 45);
            refresh(player, MobEffects.BLINDNESS, 80, 100);
        }
        if (heir) {
            if (player.isInWaterOrRain()) refresh(player, MobEffects.WEAKNESS, 20, 40);
            if (player.getInventory().contains(new ItemStack(Items.DRAGON_EGG))) {
                refresh(player, MobEffects.DAMAGE_RESISTANCE, 20, 40);
            }
        }
    }

    private static void refresh(ServerPlayer player, MobEffect effect, int when, int duration) {
        MobEffectInstance current = player.getEffect(effect);
        if (current == null || (current.getDuration() >= 0 && current.getDuration() <= when)) {
            player.addEffect(new MobEffectInstance(effect, duration, 0));
        }
    }

    /* наследник не может бить тех, у кого на голове тыква */
    @SubscribeEvent
    public static void attack(LivingAttackEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player && Heir.has(player)
                && event.getEntity().getItemBySlot(EquipmentSlot.HEAD).is(Items.CARVED_PUMPKIN)) {
            event.setCanceled(true);
        }
    }

    /* теневые сердца принимают урон на себя */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void damage(LivingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        MobEffectInstance shield = entity.getEffect(SeaCurse.SHIELD.get());
        if (shield == null || event.getAmount() <= 0) return;
        float points = shield.getAmplifier() + 1;
        float absorbed = Math.min(points, event.getAmount());
        int rest = (int) (points - absorbed);
        entity.removeEffect(SeaCurse.SHIELD.get());
        if (rest > 0) {
            entity.addEffect(new MobEffectInstance(SeaCurse.SHIELD.get(), -1, rest - 1, false, false, true));
        }
        event.setAmount(event.getAmount() - absorbed);
    }

    @SubscribeEvent
    public static void drops(LivingDropsEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead instanceof ServerPlayer player && Heir.has(player)) {
            keepTomes(event, player);
            return;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer killer) || !Heir.has(killer)) return;
        int amount = 0;
        if (dead instanceof EnderMan) amount = 1 + dead.getRandom().nextInt(2);
        else if (dead instanceof Endermite) amount = 1;
        else if (dead instanceof Shulker) amount = 2 + dead.getRandom().nextInt(2);
        if (amount > 0) {
            event.getDrops().add(new ItemEntity(dead.level(), dead.getX(), dead.getY(), dead.getZ(),
                    new ItemStack(SeaCurse.VOID_ENERGY.get(), amount)));
        }
    }

    private static void keepTomes(LivingDropsEvent event, ServerPlayer player) {
        CompoundTag data = Heir.data(player);
        ListTag kept = data.getList("tomes", Tag.TAG_COMPOUND);
        for (Iterator<ItemEntity> it = event.getDrops().iterator(); it.hasNext(); ) {
            ItemStack stack = it.next().getItem();
            if (stack.is(SeaCurse.TOME.get())) {
                kept.add(stack.save(new CompoundTag()));
                it.remove();
            }
        }
        data.put("tomes", kept);
        Heir.save(player, data);
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        CompoundTag data = Heir.data(event.getEntity());
        for (Tag tag : data.getList("tomes", Tag.TAG_COMPOUND)) {
            event.getEntity().getInventory().add(ItemStack.of((CompoundTag) tag));
        }
        data.remove("tomes");
        Heir.save(event.getEntity(), data);
    }

    /* выброшенный том нельзя уничтожить, и он не исчезает */
    @SubscribeEvent
    public static void protectTome(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof ItemEntity item
                && item.getItem().is(SeaCurse.TOME.get())) {
            item.setInvulnerable(true);
            item.setUnlimitedLifetime();
        }
    }
}
