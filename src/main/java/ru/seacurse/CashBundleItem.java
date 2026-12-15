package ru.seacurse;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/* Прочность 15: бизнесмен тратит 3 за покупку (5 покупок), остальные 5 (3 покупки) */
public class CashBundleItem extends Item {
    public CashBundleItem() {
        super(new Properties().durability(15));
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return false;
    }

    @Override
    public boolean isRepairable(ItemStack stack) {
        return false;
    }
}
