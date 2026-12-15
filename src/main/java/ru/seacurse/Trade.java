package ru.seacurse;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/*
 * Торговля с жителями.
 * - Пачка в руке при открытии торговли: все цены заменяются на пачку (1 покупка).
 * - Бизнесмен без пачки: изумрудные цены на 10% выше, округление вверх.
 */
@Mod.EventBusSubscriber(modid = SeaCurse.ID)
public class Trade {
    private static final int COOLDOWN = 6000; // 5 минут

    private static class Session {
        final MerchantOffers offers;
        final List<MerchantOffer> originals = new ArrayList<>();
        final ItemStack pack;
        final int cost;

        Session(MerchantOffers offers, ItemStack pack, int cost) {
            this.offers = offers;
            this.pack = pack;
            this.cost = cost;
        }
    }

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    @SubscribeEvent
    public static void open(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getContainer() instanceof MerchantMenu)) return;
        Villager villager = player.level().getEntitiesOfClass(Villager.class,
                player.getBoundingBox().inflate(8.0), v -> v.getTradingPlayer() == player)
                .stream().findFirst().orElse(null);
        if (villager == null) return; // странствующий торговец сюда не попадает
        MerchantOffers offers = villager.getOffers();
        boolean business = Business.has(player);

        ItemStack pack = findPack(player);
        int cost = business ? 3 : 5;
        if (pack != null) {
            long wait = CashBundleItem.cooldownLeft(pack, player.level().getGameTime());
            if (wait > 0) {
                player.displayClientMessage(Component.literal("Эта пачка перезаряжается: " + (wait / 20 + 1) + " с"), true);
                pack = null;
            } else if (pack.getMaxDamage() - pack.getDamageValue() < cost) {
                player.displayClientMessage(Component.literal("В пачке мало купюр для тебя"), true);
                pack = null;
            }
        }

        if (pack != null) {
            ItemStack single = pack.copy();
            single.setCount(1);
            Session session = new Session(offers, single, cost);
            for (int i = 0; i < offers.size(); i++) {
                MerchantOffer original = offers.get(i);
                session.originals.add(original);
                CompoundTag tag = original.createTag();
                tag.put("buy", single.save(new CompoundTag()));
                tag.put("buyB", ItemStack.EMPTY.save(new CompoundTag()));
                tag.putInt("specialPrice", 0);
                offers.set(i, new MerchantOffer(tag));
            }
            SESSIONS.put(player.getUUID(), session);
        } else if (business) {
            for (MerchantOffer offer : offers) {
                if (offer.getBaseCostA().is(Items.EMERALD)) {
                    offer.addToSpecialPriceDiff((int) Math.ceil(offer.getCostA().getCount() * 0.1));
                }
            }
        }
    }

    @SubscribeEvent
    public static void close(PlayerContainerEvent.Close event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getContainer() instanceof MerchantMenu) {
            finish(player);
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) finish(player);
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) finish(player);
    }

    private static void finish(ServerPlayer player) {
        Session session = SESSIONS.remove(player.getUUID());
        if (session == null) return;
        int trades = 0;
        for (int i = 0; i < session.originals.size() && i < session.offers.size(); i++) {
            MerchantOffer modified = session.offers.get(i);
            MerchantOffer original = session.originals.get(i);
            int diff = modified.getUses() - original.getUses();
            for (int k = 0; k < diff; k++) original.increaseUses();
            trades += Math.max(diff, 0);
            session.offers.set(i, original);
        }
        if (trades == 0) return;
        int damage = session.pack.getDamageValue() + session.cost * trades;
        if (damage >= session.pack.getMaxDamage()) {
            player.displayClientMessage(Component.literal("Пачка купюр закончилась"), true);
            return;
        }
        ItemStack rest = session.pack.copy();
        rest.setCount(1);
        rest.setDamageValue(damage);
        rest.getOrCreateTag().putLong(CashBundleItem.READY, player.level().getGameTime() + COOLDOWN);
        if (!player.getInventory().add(rest)) player.drop(rest, false);
    }

    private static ItemStack findPack(ServerPlayer player) {
        if (player.getMainHandItem().is(SeaCurse.CASH_BUNDLE.get())) return player.getMainHandItem();
        if (player.getOffhandItem().is(SeaCurse.CASH_BUNDLE.get())) return player.getOffhandItem();
        return null;
    }
}
