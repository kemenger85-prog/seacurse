package ru.seacurse;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SandwichItem extends Item {
    public SandwichItem() {
        super(new Properties().food(new FoodProperties.Builder().nutrition(5).saturationMod(0.6F)
                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 60, 0), 1.0F).build()));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide) {
            if (entity.isPassenger()) entity.stopRiding();
            Vec3 from = entity.position();
            for (int i = 0; i < 16; i++) {
                double x = entity.getX() + (entity.getRandom().nextDouble() - 0.5) * 16.0;
                double y = entity.getY() + (entity.getRandom().nextInt(16) - 8);
                double z = entity.getZ() + (entity.getRandom().nextDouble() - 0.5) * 16.0;
                if (entity.randomTeleport(x, y, z, true)) {
                    level.playSound(null, from.x, from.y, from.z, SoundEvents.CHORUS_FRUIT_TELEPORT,
                            SoundSource.PLAYERS, 1.0F, 1.0F);
                    break;
                }
            }
        }
        return result;
    }
}
