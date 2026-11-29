/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  net.fabricmc.loader.api.FabricLoader
 */
package com.auctionsniper.client;

import com.auctionsniper.client.AuctionSniperClient;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class AuctionSniperConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("auction_sniper.json");
    public String targetItem = "diamond";
    public long maximumPrice = 100000L;
    public boolean dontShowQuickBuyPrompt;

    public static AuctionSniperConfig load() {
        if (!Files.exists(PATH)) {
            AuctionSniperConfig config = new AuctionSniperConfig();
            config.save();
            return config;
        }

        try (BufferedReader reader = Files.newBufferedReader(PATH)) {
            AuctionSniperConfig config = GSON.fromJson(reader, AuctionSniperConfig.class);
            return config == null ? new AuctionSniperConfig() : config;
        } catch (IOException exception) {
            AuctionSniperClient.LOGGER.error("Could not load Auction Sniper config", exception);
            return new AuctionSniperConfig();
        }
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(PATH)) {
                GSON.toJson(this, writer);
            }
        }
        catch (IOException exception) {
            AuctionSniperClient.LOGGER.error("Could not save Auction Sniper config", exception);
        }
    }
}
