package ru.seacurse;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public final class Business {
    private static final String KEY = "businessman";

    public static boolean has(Player player) {
        return Heir.data(player).getBoolean(KEY);
    }

    public static void set(Player player, boolean value) {
        CompoundTag tag = Heir.data(player);
        tag.putBoolean(KEY, value);
        Heir.save(player, tag);
    }
}
