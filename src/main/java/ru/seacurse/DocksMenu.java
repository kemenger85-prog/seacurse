package ru.seacurse;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;

/* Слоты: 0 - лодка, 1 - добавка, 2 - результат */
public class DocksMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final SimpleContainer input = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            DocksMenu.this.slotsChanged(this);
        }
    };
    private final ResultContainer result = new ResultContainer();

    public DocksMenu(int id, Inventory inv) {
        this(id, inv, ContainerLevelAccess.NULL);
    }

    public DocksMenu(int id, Inventory inv, ContainerLevelAccess access) {
        super(SeaCurse.DOCKS_MENU.get(), id);
        this.access = access;
        addSlot(new Slot(input, 0, 39, 35));
        addSlot(new Slot(input, 1, 57, 35));
        addSlot(new Slot(result, 0, 124, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                input.removeItem(0, 1);
                input.removeItem(1, 1);
                super.onTake(player, stack);
            }
        });
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, 142));
    }

    @Override
    public void slotsChanged(Container container) {
        result.setItem(0, output(input.getItem(0), input.getItem(1)));
        broadcastChanges();
    }

    private static ItemStack output(ItemStack first, ItemStack second) {
        ItemStack out = combine(first, second);
        return out.isEmpty() ? combine(second, first) : out;
    }

    private static ItemStack combine(ItemStack boat, ItemStack extra) {
        // обычная морская лодка: любая лодка + еловая доска
        if (boat.getItem() instanceof BoatItem && extra.is(Items.SPRUCE_PLANKS)) {
            return new ItemStack(SeaCurse.SEA_BOAT_ITEM.get());
        }
        if (!boat.is(SeaCurse.SEA_BOAT_ITEM.get())) return ItemStack.EMPTY;
        if (extra.is(Items.FURNACE)) return new ItemStack(SeaCurse.FURNACE_BOAT_ITEM.get());
        if (extra.is(Items.CHEST)) return new ItemStack(SeaCurse.CHEST_BOAT_ITEM.get());
        if (extra.getItem() instanceof BoatItem || extra.is(SeaCurse.SEA_BOAT_ITEM.get())) {
            return new ItemStack(SeaCurse.BIG_BOAT_ITEM.get());
        }
        if (extra.getItem() instanceof BannerItem) {
            ItemStack out = new ItemStack(SeaCurse.BANNER_BOAT_ITEM.get());
            ItemStack banner = extra.copy();
            banner.setCount(1);
            out.getOrCreateTag().put("Banner", banner.save(new CompoundTag()));
            return out;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 3) {
            if (!moveItemStackTo(stack, 3, 39, true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, 0, 2, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        if (index == 2) {
            slot.onTake(player, copy);
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, SeaCurse.DOCKS.get());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        access.execute((level, pos) -> clearContainer(player, input));
    }
}
