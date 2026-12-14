package ru.seacurse;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public final class Curse {
    private static final String KEY = "seacurse";

    public static boolean has(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(KEY);
    }

    public static void set(Player player, boolean value) {
        CompoundTag tag = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        tag.putBoolean(KEY, value);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, tag);
    }
}
