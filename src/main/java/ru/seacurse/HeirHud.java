package ru.seacurse;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/* Фиолетовые сердца над обычными */
@Mod.EventBusSubscriber(modid = SeaCurse.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class HeirHud {
    private static final ResourceLocation HEART =
            new ResourceLocation(SeaCurse.ID, "textures/gui/shadow_heart.png");

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.ARMOR_LEVEL.id(), "shadow_hearts",
                (gui, g, partial, width, height) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player == null || mc.options.hideGui || !gui.shouldDrawSurvivalElements()) return;
                    MobEffectInstance shield = mc.player.getEffect(SeaCurse.SHIELD.get());
                    if (shield == null) return;
                    int points = shield.getAmplifier() + 1;
                    int left = width / 2 - 91;
                    int y = height - gui.leftHeight;
                    for (int i = 0; i * 2 < points; i++) {
                        int w = points - i * 2 >= 2 ? 9 : 5;
                        g.blit(HEART, left + i * 8, y, 0, 0, w, 9, 9, 9);
                    }
                    gui.leftHeight += 10;
                });
    }
}
