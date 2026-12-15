package ru.seacurse;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class TomeItem extends Item {
    public TomeItem() {
        super(new Properties().stacksTo(1).fireResistant());
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 30; // 1,5 секунды
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && !Heir.has(player)) {
            player.hurt(player.damageSources().magic(), 7.0F); // 3,5 сердца
            player.getCooldowns().addCooldown(this, 40);
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof ServerPlayer player && Heir.has(player)) {
            if (player.isShiftKeyDown()) drain(player);
            else hearts(player);
            player.getCooldowns().addCooldown(this, 20);
        }
        return stack;
    }

    private void hearts(ServerPlayer player) {
        MobEffectInstance shield = player.getEffect(SeaCurse.SHIELD.get());
        if (shield != null && shield.getAmplifier() >= 5) {
            say(player, "Теневые сердца уже с тобой");
            return;
        }
        if (!pay(player, "heartsReady", 1200, 1)) return;
        player.removeEffect(SeaCurse.SHIELD.get());
        player.addEffect(new MobEffectInstance(SeaCurse.SHIELD.get(), -1, 5, false, false, true));
        sounds(player, SeaCurse.HEARTS_SOUND.get());
    }

    private void drain(ServerPlayer player) {
        if (!pay(player, "drainReady", 2400, 3)) return;
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(10.0),
                e -> e != player && e.distanceTo(player) <= 10.0F && (e instanceof Player || e instanceof Enemy))) {
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 0), player);
        }
        ((ServerLevel) player.level()).sendParticles(ParticleTypes.PORTAL,
                player.getX(), player.getY() + 1, player.getZ(), 200, 4.0, 1.0, 4.0, 0.1);
        souls(player);
        sounds(player, SeaCurse.DRAIN_SOUND.get());
    }

    /* души вылетают из пола по всему радиусу заклинания */
    private static void souls(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        for (int i = 0; i < 120; i++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2;
            double dist = Math.sqrt(player.getRandom().nextDouble()) * 10.0;
            double x = player.getX() + Math.cos(angle) * dist;
            double z = player.getZ() + Math.sin(angle) * dist;
            BlockPos pos = BlockPos.containing(x, player.getY() + 3, z);
            // ищем ближайший пол под этой точкой
            for (int down = 0; down < 8; down++, pos = pos.below()) {
                BlockPos below = pos.below();
                if (level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                        && !level.getBlockState(below).getCollisionShape(level, below).isEmpty()) {
                    // количество 0: последние три числа задают направление полёта
                    level.sendParticles(ParticleTypes.SOUL, x, pos.getY() + 0.1, z, 0, 0.0, 1.0, 0.0, 0.08);
                    break;
                }
            }
        }
    }

    /* проверяет перезарядку и энергию, списывает и то и другое */
    private boolean pay(ServerPlayer player, String key, int cooldown, int cost) {
        long now = player.server.overworld().getGameTime();
        CompoundTag data = Heir.data(player);
        long left = data.getLong(key) - now;
        if (left > 0) {
            say(player, "Заклинание перезаряжается: " + (left / 20 + 1) + " с");
            return false;
        }
        if (!player.getAbilities().instabuild) {
            int have = player.getInventory().countItem(SeaCurse.VOID_ENERGY.get());
            if (have < cost) {
                say(player, "Нужно энергии пустоты: " + cost + " (есть " + have + ")");
                return false;
            }
            player.getInventory().clearOrCountMatchingItems(s -> s.is(SeaCurse.VOID_ENERGY.get()), cost,
                    player.inventoryMenu.getCraftSlots());
        }
        data.putLong(key, now + cooldown);
        Heir.save(player, data);
        return true;
    }

    private static void say(ServerPlayer player, String text) {
        player.displayClientMessage(Component.literal(text), true);
    }

    private static void sounds(ServerPlayer player, SoundEvent spell) {
        for (SoundEvent sound : new SoundEvent[]{spell, SeaCurse.ENCHANT_SOUND.get()}) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    sound, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }
}
