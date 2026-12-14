package ru.seacurse;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class SeaChestBoat extends ChestBoat implements SeaVessel {
    public SeaChestBoat(EntityType<? extends Boat> type, Level level) {
        super(type, level);
    }

    @Override
    public Item getDropItem() {
        return SeaCurse.CHEST_BOAT_ITEM.get();
    }
}
