package ru.seacurse;

import net.minecraft.world.entity.player.Player;

public final class Roles {
    /* у игрока может быть только одна роль */
    public static boolean any(Player player) {
        return Curse.has(player) || Heir.has(player) || Business.has(player) || WolfRole.has(player);
    }
}
