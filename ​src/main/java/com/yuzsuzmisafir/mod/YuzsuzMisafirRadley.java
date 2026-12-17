package com.yuzsuzmisafir.mod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Rarity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class YuzsuzMisafirRadley implements ModInitializer {
    public static final String MOD_ID = "yuzsuzmisafir";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // Korku ve Ritüel Eşyaları
    public static final Item FENER_MUSKASI = registerItem("fener_muskasi",
            new FenerMuskasiItem(new Item.Settings().maxCount(1).rarity(Rarity.RARE)));

    public static final Item KORKU_PUSULASI = registerItem("korku_pusulasi",
            new KorkuPusulasıItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC)));

    public static final Item UYKU_IKSIRI = registerItem("uyku_iksiri",
            new UykuIksiriItem(new Item.Settings().maxCount(8).rarity(Rarity.UNCOMMON)));

    public static final Item RITUEL_MUMU = registerItem("rituel_mumu",
            new RituelMumuItem(new Item.Settings().maxCount(4).rarity(Rarity.EPIC)));

    // Oyuncu başına misafir takip sayacı (0 -> 100) ve ritüel ilerlemesi (0 -> 3)
    private static final Map<UUID, Integer> MISAFIR_YAKINLIGI = new HashMap<>();
    private static final Map<UUID, Integer> RITUEL_ASAMASI = new HashMap<>();

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name), item);
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Yuzsuz Misafir 0.2.0 baslatildi - Ritueller ve gece varliklari aktif!");

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(FENER_MUSKASI);
            entries.add(KORKU_PUSULASI);
            entries.add(UYKU_IKSIRI);
            entries.add(RITUEL_MUMU);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                tickMisafirVeVarliklar(player);
            }
        });
    }

    private void tickMisafirVeVarliklar(ServerPlayerEntity player) {
        World world = player.getWorld();
        UUID id = player.getUuid();
        int yakinlik = MISAFIR_YAKINLIGI.getOrDefault(id, 0);
        int rituel = RITUEL_ASAMASI.getOrDefault(id, 0);

        boolean isNight = !world.isDay();
        boolean isDark = world.getLightLevel(player.getBlockPos()) < 7;
        boolean muskaAktif = player.getMainHandStack().isOf(FENER_MUSKASI)
                || player.getOffHandStack().isOf(FENER_MUSKASI);

        if (world.getTime() % 40 == 0) {
            if (isNight || isDark) {
                int artis = muskaAktif ? 1 : (isDark && isNight ? 5 : 3);
                yakinlik = Math.min(100, yakinlik + artis);
            } else {
                yakinlik = Math.max(0, yakinlik - 4);
            }
            MISAFIR_YAKINLIGI.put(id, yakinlik);

            // 1. Yüzsüz Gölgelik: Karanlık/gece yakınlık 35+ olduğunda gölge ve karanlık baskısı kurar
            if (yakinlik >= 35 && (isDark || isNight) && !muskaAktif) {
                tetikleYuzsuzGolgelik(player, world, yakinlik);
            }

            // 2. Fısıltısız Gezgini: Yakınlık 60+ olduğunda sessiz/hızlı takip ve yavaşlatma/gerilim verir
            if (yakinlik >= 60 && !muskaAktif) {
                tetikleFısıltısızGezgini(player, world, yakinlik);
            }

            // 3. Aynalı Nöbetçi: Yakınlık 80+ veya ritüel aşaması aktifken gözetleme ve ağır uyarı verir
            if ((yakinlik >= 80 || rituel >= 1) && !muskaAktif) {
                tetikleAynaliNobetci(player, world, yakinlik, rituel);
            }
        }
    }

    private void tetikleYuzsuzGolgelik(ServerPlayerEntity player, World world, int yakinlik) {
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 65, 0, false, false, true));
        world.playSound(null, player.getBlockPos(), SoundEvents.AMBIENT_CAVE.value(),
                SoundCategory.AMBIENT, 0.65f, 0.75f);
        player.sendMessage(Text.literal("Yüzsüz Gölgelik karanlıktan süzülüyor... (%" + yakinlik + ")")
                .formatted(Formatting.DARK_PURPLE), true);
    }

    private void tetikleFısıltısızGezgini(ServerPlayerEntity player, World world, int yakinlik) {
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 0, false, false, true));
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PHANTOM_AMBIENT,
                SoundCategory.HOSTILE, 0.55f, 0.6f);
        player.sendMessage(Text.literal("Fısıltısız Gezgini ses çıkarmadan peşinde! (%" + yakinlik + ")")
                .formatted(Formatting.RED), true);
    }

    private void tetikleAynaliNobetci(ServerPlayerEntity player, World world, int yakinlik, int rituel) {
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 75, 0, false, false, true));
        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_STARE,
                SoundCategory.HOSTILE, 0.8f, 0.65f);
        player.sendMessage(Text.literal("Aynalı Nöbetçi seni izliyor! Ritüel: " + rituel + "/3 | Yakınlık: %" + yakinlik)
                .formatted(Formatting.DARK_RED, Formatting.BOLD), true);
    }

    // Ritüel Eşyası: Ritüel Mumu (3 aşamalı ritüeli ilerletir, 3/3 olunca misafiri bastırır)
    private static class RituelMumuItem extends Item {
        public RituelMumuItem(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient) {
                int asama = RITUEL_ASAMASI.getOrDefault(user.getUuid(), 0) + 1;
                world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE,
                        SoundCategory.PLAYERS, 0.9f, 0.8f + (asama * 0.15f));

                if (asama >= 3) {
                    RITUEL_ASAMASI.put(user.getUuid(), 0);
                    MISAFIR_YAKINLIGI.put(user.getUuid(), 0);
                    user.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, true));
                    user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 160, 0, false, false, true));
                    user.sendMessage(Text.literal("Ritüel tamamlandı (3/3)! Yüzsüz Gölgelik, Fısıltısız Gezgini ve Aynalı Nöbetçi geri çekildi.")
                            .formatted(Formatting.GOLD, Formatting.BOLD), false);
                } else {
                    RITUEL_ASAMASI.put(user.getUuid(), asama);
                    int yeniYakinlik = Math.max(0, MISAFIR_YAKINLIGI.getOrDefault(user.getUuid(), 0) - 20);
                    MISAFIR_YAKINLIGI.put(user.getUuid(), yeniYakinlik);
                    user.sendMessage(Text.literal("Ritüel mumu yandı (" + asama + "/3). Varlıklar tedirgin oldu.")
                            .formatted(Formatting.LIGHT_PURPLE), true);
                }

                if (!user.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
                user.getItemCooldownManager().set(this, 60);
            }
            return new TypedActionResult<>(ActionResult.SUCCESS, stack);
        }
    }

    // 1. Korku Eşyası: Fener Muskası
    private static class FenerMuskasiItem extends Item {
        public FenerMuskasiItem(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient) {
                int mevcut = MISAFIR_YAKINLIGI.getOrDefault(user.getUuid(), 0);
                int yeni = Math.max(0, mevcut - 25);
                MISAFIR_YAKINLIGI.put(user.getUuid(), yeni);

                user.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 300, 0, false, false, true));
                world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_BEACON_AMBIENT,
                        SoundCategory.PLAYERS, 0.8f, 1.3f);
                user.sendMessage(Text.literal("Fener Muskası parladı! Misafir uzaklaştı (%" + yeni + ").")
                        .formatted(Formatting.GOLD), true);
                user.getItemCooldownManager().set(this, 100);
            }
            return new TypedActionResult<>(ActionResult.SUCCESS, stack);
        }
    }

    // 2. Korku Eşyası: Korku Pusulası
    private static class KorkuPusulasıItem extends Item {
        public KorkuPusulasıItem(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient) {
                int yakinlik = MISAFIR_YAKINLIGI.getOrDefault(user.getUuid(), 0);
                int rituel = RITUEL_ASAMASI.getOrDefault(user.getUuid(), 0);
                world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(),
                        SoundCategory.PLAYERS, 0.9f, 0.7f);
                user.sendMessage(Text.literal("Korku Pusulası: Yakınlık %" + yakinlik + " | Ritüel " + rituel + "/3")
                        .formatted(yakinlik >= 60 ? Formatting.RED : Formatting.AQUA), false);
                user.getItemCooldownManager().set(this, 40);
            }
            return new TypedActionResult<>(ActionResult.SUCCESS, stack);
        }
    }

    // 3. Korku Eşyası: Uyku İksiri
    private static class UykuIksiriItem extends Item {
        public UykuIksiriItem(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient) {
                MISAFIR_YAKINLIGI.put(user.getUuid(), 0);
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 240, 0, false, false, true));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 240, 0, false, false, true));
                world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_GENERIC_DRINK,
                        SoundCategory.PLAYERS, 0.9f, 1.0f);
                user.sendMessage(Text.literal("Uyku İksiri içildi. Misafir izi silindi ve sinirlerin yatıştı.")
                        .formatted(Formatting.GREEN), true);

                if (!user.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
                user.getItemCooldownManager().set(this, 60);
            }
            return new TypedActionResult<>(ActionResult.SUCCESS, stack);
        }
    }
}
