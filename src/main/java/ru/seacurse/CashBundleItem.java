package ru.seacurse;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/* Прочность 15: бизнесмен тратит 3 за покупку (5 покупок), остальные 5 (3 покупки) */
public class CashBundleItem extends Item {
    /* у каждой пачки своя перезарядка: игровое время, когда ею снова можно платить */
    public static final String READY = "ReadyAt";

    public static long cooldownLeft(ItemStack stack, long now) {
        return stack.hasTag() ? stack.getTag().getLong(READY) - now : 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        if (level != null) {
            long left = cooldownLeft(stack, level.getGameTime());
            if (left > 0) {
                tooltip.add(Component.literal("Перезарядка: " + (left / 20 + 1) + " с").withStyle(ChatFormatting.GRAY));
            }
        }
    }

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
