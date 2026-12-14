package ru.seacurse;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public final class Heir {
    private static final String KEY = "enderheir";

    public static boolean has(Player player) {
        return data(player).getBoolean(KEY);
    }

    public static void set(Player player, boolean value) {
        CompoundTag tag = data(player);
        tag.putBoolean(KEY, value);
        save(player, tag);
    }

    static CompoundTag data(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
    }

    static void save(Player player, CompoundTag tag) {
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, tag);
    }
}
