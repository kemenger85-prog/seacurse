package ru.seacurse;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(SeaCurse.ID)
public class SeaCurse {
    public static final String ID = "seacurse";

    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ID);

    public static final RegistryObject<Block> DOCKS = BLOCKS.register("docks",
            () -> new DocksBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)));
    public static final RegistryObject<Item> DOCKS_ITEM = ITEMS.register("docks",
            () -> new BlockItem(DOCKS.get(), new Item.Properties()));

    public static final RegistryObject<EntityType<SeaBoat>> SEA_BOAT = boat("sea_boat");
    public static final RegistryObject<EntityType<SeaBoat>> FURNACE_BOAT = boat("furnace_boat");
    public static final RegistryObject<EntityType<SeaBoat>> BIG_BOAT = boat("big_boat");
    public static final RegistryObject<EntityType<SeaBoat>> BANNER_BOAT = boat("banner_boat");
    public static final RegistryObject<EntityType<SeaChestBoat>> CHEST_BOAT = ENTITIES.register("chest_boat",
            () -> EntityType.Builder.<SeaChestBoat>of(SeaChestBoat::new, MobCategory.MISC)
                    .sized(1.375F, 0.5625F).clientTrackingRange(10).build("chest_boat"));

    public static final RegistryObject<Item> SEA_BOAT_ITEM = boatItem("sea_boat", SEA_BOAT);
    public static final RegistryObject<Item> FURNACE_BOAT_ITEM = boatItem("furnace_boat", FURNACE_BOAT);
    public static final RegistryObject<Item> BIG_BOAT_ITEM = boatItem("big_boat", BIG_BOAT);
    public static final RegistryObject<Item> BANNER_BOAT_ITEM = boatItem("banner_boat", BANNER_BOAT);
    public static final RegistryObject<Item> CHEST_BOAT_ITEM = boatItem("chest_boat", CHEST_BOAT);

    public static final RegistryObject<Item> SABER = ITEMS.register("saber", SaberItem::new);

    public static final RegistryObject<MenuType<DocksMenu>> DOCKS_MENU = MENUS.register("docks",
            () -> new MenuType<>(DocksMenu::new, FeatureFlags.VANILLA_SET));

    static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ID);
    static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);

    public static final RegistryObject<Item> TOME = ITEMS.register("ancient_tome", TomeItem::new);
    public static final RegistryObject<Item> ENDER_SOUL = ITEMS.register("ender_soul",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> VOID_ENERGY = ITEMS.register("void_energy", VoidEnergyItem::new);
    public static final RegistryObject<Item> SANDWICH = ITEMS.register("void_sandwich", SandwichItem::new);
    public static final RegistryObject<MobEffect> SHIELD = EFFECTS.register("shadow_shield", ShieldEffect::new);
    public static final RegistryObject<Item> CASH_BUNDLE = ITEMS.register("cash_bundle", CashBundleItem::new);
    static final DeferredRegister<RecipeSerializer<?>> RECIPES = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ID);
    public static final RegistryObject<RecipeSerializer<BundleRecipe>> BUNDLE_RECIPE = RECIPES.register("cash_bundle",
            () -> new SimpleCraftingRecipeSerializer<>(BundleRecipe::new));
    public static final RegistryObject<MobEffect> HEIR_MARK = EFFECTS.register("heir_mark", HeirMarkEffect::new);
    public static final RegistryObject<SoundEvent> HEARTS_SOUND = sound("spell_hearts");
    public static final RegistryObject<SoundEvent> DRAIN_SOUND = sound("spell_drain");
    public static final RegistryObject<SoundEvent> ENCHANT_SOUND = sound("spell_enchant");

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, name)));
    }

    private static RegistryObject<EntityType<SeaBoat>> boat(String name) {
        float width = name.equals("big_boat") ? 2.0F : 1.375F;
        return ENTITIES.register(name, () -> EntityType.Builder.<SeaBoat>of(SeaBoat::new, MobCategory.MISC)
                .sized(width, 0.5625F).clientTrackingRange(10).build(name));
    }

    private static <T extends Boat> RegistryObject<Item> boatItem(String name, RegistryObject<EntityType<T>> type) {
        return ITEMS.register(name, () -> new SeaBoatItem(type, new Item.Properties().stacksTo(1)));
    }

    public SeaCurse() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        MENUS.register(bus);
        RECIPES.register(bus);
        EFFECTS.register(bus);
        SOUNDS.register(bus);
        bus.addListener(this::tabs);
    }

    private void tabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            ITEMS.getEntries().forEach(item -> event.accept(item.get()));
        }
    }
}
