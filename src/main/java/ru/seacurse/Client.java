package ru.seacurse;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = SeaCurse.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class Client {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(SeaCurse.DOCKS_MENU.get(), DocksScreen::new));
    }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BigBoatModel.LAYER, BigBoatModel::createLayer);
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(SeaCurse.SEA_BOAT.get(), ctx -> new SeaBoatRenderer(ctx, false));
        event.registerEntityRenderer(SeaCurse.FURNACE_BOAT.get(), ctx -> new SeaBoatRenderer(ctx, false));
        event.registerEntityRenderer(SeaCurse.BIG_BOAT.get(), ctx -> new SeaBoatRenderer(ctx, false));
        event.registerEntityRenderer(SeaCurse.BANNER_BOAT.get(), ctx -> new SeaBoatRenderer(ctx, false));
        event.registerEntityRenderer(SeaCurse.CHEST_BOAT.get(), ctx -> new SeaBoatRenderer(ctx, true));
    }
}
