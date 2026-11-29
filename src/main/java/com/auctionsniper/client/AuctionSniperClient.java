/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.command.v2.ClientCommandManager
 *  net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  net.minecraft.client.option.KeyBinding
 *  net.minecraft.client.util.InputUtil$Key
 *  net.minecraft.client.util.InputUtil$Type
 *  net.minecraft.component.DataComponentTypes
 *  net.minecraft.component.type.LoreComponent
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.registry.Registries
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.screen.slot.SlotActionType
 *  net.minecraft.text.Text
 *  net.minecraft.util.Formatting
 *  net.minecraft.util.Identifier
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.auctionsniper.client;

import com.auctionsniper.client.AuctionSniperConfig;
import com.auctionsniper.client.AuctionSniperScreen;
import com.auctionsniper.client.QuickBuyPromptScreen;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AuctionSniperClient
implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger((String)"auction_sniper");
    private static final Pattern PRICE_PATTERN = Pattern.compile("\\$\\s*([0-9]+(?:[.,][0-9]+)?)\\s*([kKmMbBtT]?)");
    private static AuctionSniperConfig config;
    private static KeyBinding toggleKey;
    private static boolean running;
    private static boolean waitingForAuctionScreen;
    private static int previousSyncId;
    private static int auctionSyncId;
    private static boolean auctionUpdatePending;
    private static QuickBuyState quickBuyState;
    private static int quickBuySlot;

    public void onInitializeClient() {
        config = AuctionSniperConfig.load();
        toggleKey = KeyBindingHelper.registerKeyBinding((KeyBinding)new KeyBinding("key.auction_sniper.toggle", InputUtil.Type.KEYSYM, 57, "category.auction_sniper"));
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register((LiteralArgumentBuilder)ClientCommandManager.literal((String)"auctionsniper").executes(context -> {
            MinecraftClient.getInstance().send(() -> MinecraftClient.getInstance().setScreen((Screen)new AuctionSniperScreen()));
            return 1;
        })));
        ClientTickEvents.END_CLIENT_TICK.register(AuctionSniperClient::onEndTick);
    }

    private static void onEndTick(MinecraftClient client) {
        Screen screen;
        while (toggleKey.wasPressed()) {
            if (client.currentScreen instanceof AuctionSniperScreen || client.currentScreen instanceof QuickBuyPromptScreen) continue;
            if (running || quickBuyState != QuickBuyState.IDLE) {
                AuctionSniperClient.stop(client);
                continue;
            }
            if (AuctionSniperClient.config.dontShowQuickBuyPrompt) {
                AuctionSniperClient.startSniper(client);
                continue;
            }
            client.setScreen((Screen)new QuickBuyPromptScreen());
        }
        if (client.player == null || client.interactionManager == null) {
            return;
        }
        if (quickBuyState != QuickBuyState.IDLE) {
            if (quickBuyState == QuickBuyState.STARTING_AFTER_CLOSE) {
                if (!(client.currentScreen instanceof HandledScreen)) {
                    quickBuyState = QuickBuyState.IDLE;
                    AuctionSniperClient.startSniper(client);
                }
                return;
            }
            AuctionSniperClient.handleQuickBuySetup(client);
            return;
        }
        if (!running) {
            return;
        }
        if (waitingForAuctionScreen) {
            if (!(client.currentScreen instanceof HandledScreen) || client.player.currentScreenHandler.syncId == previousSyncId) {
                return;
            }
            waitingForAuctionScreen = false;
            auctionSyncId = client.player.currentScreenHandler.syncId;
            AuctionSniperClient.processAuctionUpdate(client, (HandledScreen)client.currentScreen);
        }
        if ((screen = client.currentScreen) instanceof HandledScreen) {
            HandledScreen handledScreen = (HandledScreen)screen;
            if (handledScreen.getScreenHandler().syncId == auctionSyncId && auctionUpdatePending) {
                auctionUpdatePending = false;
                AuctionSniperClient.processAuctionUpdate(client, handledScreen);
            }
        }
    }

    private static void processAuctionUpdate(MinecraftClient client, HandledScreen<?> screen) {
        if (screen.getScreenHandler().slots.size() <= 49) {
            return;
        }
        int listingSlot = AuctionSniperClient.findCheapestMatchingListing(screen);
        if (listingSlot >= 0) {
            client.interactionManager.clickSlot(screen.getScreenHandler().syncId, listingSlot, 0, SlotActionType.PICKUP, (PlayerEntity)client.player);
        } else {
            client.interactionManager.clickSlot(screen.getScreenHandler().syncId, 49, 0, SlotActionType.QUICK_MOVE, (PlayerEntity)client.player);
        }
    }

    public static void onServerInventoryUpdate(int syncId, int slot) {
        if (!running || syncId != auctionSyncId) {
            return;
        }
        if (slot < 0 || slot < 45) {
            auctionUpdatePending = true;
        }
    }

    private static void handleQuickBuySetup(MinecraftClient client) {
        String text;
        Screen screen = client.currentScreen;
        if (!(screen instanceof HandledScreen)) {
            return;
        }
        HandledScreen screen2 = (HandledScreen)screen;
        if (quickBuyState == QuickBuyState.WAITING_FOR_SETTINGS) {
            if (screen2.getScreenHandler().syncId == previousSyncId) {
                return;
            }
            quickBuySlot = AuctionSniperClient.findQuickBuySlot(screen2);
            if (quickBuySlot < 0) {
                return;
            }
            text = AuctionSniperClient.searchableText(screen2.getScreenHandler().getSlot(quickBuySlot).getStack());
            if (AuctionSniperClient.isQuickBuyOn(text)) {
                AuctionSniperClient.finishQuickBuySetup(client);
                return;
            }
            client.interactionManager.clickSlot(screen2.getScreenHandler().syncId, quickBuySlot, 0, SlotActionType.PICKUP, (PlayerEntity)client.player);
            quickBuyState = QuickBuyState.WAITING_FOR_ON;
            return;
        }
        if (quickBuySlot >= 0 && quickBuySlot < screen2.getScreenHandler().slots.size() && AuctionSniperClient.isQuickBuyOn(text = AuctionSniperClient.searchableText(screen2.getScreenHandler().getSlot(quickBuySlot).getStack()))) {
            AuctionSniperClient.finishQuickBuySetup(client);
        }
    }

    private static int findQuickBuySlot(HandledScreen<?> screen) {
        for (int slotId = 0; slotId < screen.getScreenHandler().slots.size(); ++slotId) {
            String text = AuctionSniperClient.searchableText(screen.getScreenHandler().getSlot(slotId).getStack());
            if (!text.contains("auction quick buy")) continue;
            return slotId;
        }
        return -1;
    }

    private static boolean isQuickBuyOn(String text) {
        return text.matches("(?s).*auction quick buy\\s*:\\s*on\\b.*");
    }

    private static void finishQuickBuySetup(MinecraftClient client) {
        quickBuyState = QuickBuyState.STARTING_AFTER_CLOSE;
        quickBuySlot = -1;
        client.player.closeHandledScreen();
    }

    public static void beginQuickBuySetup() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.getNetworkHandler() == null) {
            return;
        }
        previousSyncId = client.player.currentScreenHandler.syncId;
        quickBuyState = QuickBuyState.WAITING_FOR_SETTINGS;
        client.setScreen(null);
        client.getNetworkHandler().sendChatCommand("settings");
        AuctionSniperClient.sendStatus(client, "opening settings to enable Auction Quick Buy...", Formatting.YELLOW);
    }

    public static void startSniper(MinecraftClient client) {
        if (client.player == null || client.getNetworkHandler() == null) {
            return;
        }
        client.setScreen(null);
        running = true;
        waitingForAuctionScreen = true;
        previousSyncId = client.player.currentScreenHandler.syncId;
        auctionSyncId = -1;
        auctionUpdatePending = false;
        client.getNetworkHandler().sendChatCommand("ah " + AuctionSniperClient.config.targetItem);
        AuctionSniperClient.sendStatus(client, "started: /ah " + AuctionSniperClient.config.targetItem, Formatting.GREEN);
    }

    private static void stop(MinecraftClient client) {
        running = false;
        waitingForAuctionScreen = false;
        auctionSyncId = -1;
        auctionUpdatePending = false;
        quickBuyState = QuickBuyState.IDLE;
        quickBuySlot = -1;
        AuctionSniperClient.sendStatus(client, "stopped", Formatting.RED);
    }

    private static int findCheapestMatchingListing(HandledScreen<?> screen) {
        int bestSlot = -1;
        double bestPrice = Double.MAX_VALUE;
        int listingSlots = Math.min(45, screen.getScreenHandler().slots.size());
        for (int slotId = 0; slotId < listingSlots; ++slotId) {
            double price;
            Slot slot = screen.getScreenHandler().getSlot(slotId);
            ItemStack stack = slot.getStack();
            if (stack.isEmpty() || !AuctionSniperClient.matchesTargetItem(stack) || !((price = AuctionSniperClient.readPrice(stack)) >= 0.0) || !(price <= (double)AuctionSniperClient.config.maximumPrice) || !(price < bestPrice)) continue;
            bestSlot = slotId;
            bestPrice = price;
        }
        return bestSlot;
    }

    private static boolean matchesTargetItem(ItemStack stack) {
        Identifier itemId = Registries.ITEM.getId(stack.getItem());
        String target = AuctionSniperClient.config.targetItem.toLowerCase(Locale.ROOT);
        String fullTarget = target.contains(":") ? target : "minecraft:" + target;
        String expectedName = target.substring(target.indexOf(58) + 1).replace('_', ' ');
        String displayedName = stack.getName().getString().trim().toLowerCase(Locale.ROOT);
        return itemId.toString().equals(fullTarget) && displayedName.equals(expectedName);
    }

    private static double readPrice(ItemStack stack) {
        Matcher matcher = PRICE_PATTERN.matcher(AuctionSniperClient.searchableText(stack));
        if (!matcher.find()) {
            return -1.0;
        }
        try {
            double value = Double.parseDouble(matcher.group(1).replace(',', '.'));
            return value * (switch (matcher.group(2).toLowerCase(Locale.ROOT)) {
                case "k" -> 1000.0;
                case "m" -> 1000000.0;
                case "b" -> 1.0E9;
                case "t" -> 1.0E12;
                default -> 1.0;
            });
        }
        catch (NumberFormatException ignored) {
            return -1.0;
        }
    }

    private static String searchableText(ItemStack stack) {
        if (stack.isEmpty()) {
            return "";
        }
        StringBuilder text = new StringBuilder(stack.getName().getString());
        LoreComponent lore = (LoreComponent)stack.get(DataComponentTypes.LORE);
        if (lore != null) {
            for (Text line : lore.lines()) {
                text.append('\n').append(line.getString());
            }
        }
        return text.toString().trim().toLowerCase(Locale.ROOT);
    }

    private static void sendStatus(MinecraftClient client, String message, Formatting color) {
        if (client.player != null) {
            client.player.sendMessage((Text)Text.literal((String)("[Auction Sniper] " + message)).formatted(color), true);
        }
    }

    public static AuctionSniperConfig getConfig() {
        return config;
    }

    public static KeyBinding getToggleKey() {
        return toggleKey;
    }

    public static void setToggleKey(InputUtil.Key key) {
        toggleKey.setBoundKey(key);
        KeyBinding.updateKeysByCode();
        MinecraftClient.getInstance().options.write();
    }

    static {
        previousSyncId = -1;
        auctionSyncId = -1;
        quickBuyState = QuickBuyState.IDLE;
        quickBuySlot = -1;
    }

    private static enum QuickBuyState {
        IDLE,
        WAITING_FOR_SETTINGS,
        WAITING_FOR_ON,
        STARTING_AFTER_CLOSE;

    }
}
