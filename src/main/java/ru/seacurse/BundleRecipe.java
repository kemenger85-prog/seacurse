package ru.seacurse;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/* Бумага x3 / блоки изумруда x3 / бумага x3. Крафтит только бизнесмен. */
public class BundleRecipe extends CustomRecipe {
    public BundleRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer grid, Level level) {
        if (grid.getWidth() != 3 || grid.getHeight() != 3 || level.getServer() == null) return false;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = grid.getItem(i);
            boolean ok = (i >= 3 && i <= 5) ? stack.is(Items.EMERALD_BLOCK) : stack.is(Items.PAPER);
            if (!ok) return false;
        }
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            for (Slot slot : player.containerMenu.slots) {
                if (slot.container == grid) return Business.has(player);
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(CraftingContainer grid, RegistryAccess access) {
        return new ItemStack(SeaCurse.CASH_BUNDLE.get());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SeaCurse.BUNDLE_RECIPE.get();
    }
}
