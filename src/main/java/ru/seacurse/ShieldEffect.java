package ru.seacurse;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/* Теневые сердца: уровень эффекта + 1 = сколько полусердец осталось */
public class ShieldEffect extends MobEffect {
    public ShieldEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x6A1B9A);
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        return new ArrayList<>();
    }
}
