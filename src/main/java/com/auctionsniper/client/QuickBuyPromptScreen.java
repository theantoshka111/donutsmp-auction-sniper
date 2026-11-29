/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.Element
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.widget.ButtonWidget
 *  net.minecraft.text.Text
 */
package com.auctionsniper.client;

import com.auctionsniper.client.AuctionSniperClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class QuickBuyPromptScreen
extends Screen {
    private boolean dontShowAgain;
    private ButtonWidget dontShowButton;

    public QuickBuyPromptScreen() {
        super((Text)Text.literal((String)"Auction Sniper"));
        this.dontShowAgain = AuctionSniperClient.getConfig().dontShowQuickBuyPrompt;
    }

    protected void init() {
        int center = this.width / 2;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Yes"), button -> {
            this.savePreference();
            AuctionSniperClient.startSniper(MinecraftClient.getInstance());
        }).dimensions(center - 105, this.height / 2 + 5, 100, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("No (Turn On)"), button -> {
            this.savePreference();
            AuctionSniperClient.beginQuickBuySetup();
        }).dimensions(center + 5, this.height / 2 + 5, 100, 20).build());
        this.dontShowButton = this.addDrawableChild(ButtonWidget.builder(this.dontShowText(), button -> {
            this.dontShowAgain = !this.dontShowAgain;
            button.setMessage(this.dontShowText());
        }).dimensions(center - 105, this.height / 2 + 35, 210, 20).build());
    }

    private Text dontShowText() {
        return Text.literal((String)((this.dontShowAgain ? "[X] " : "[ ] ") + "Don't Show Again"));
    }

    private void savePreference() {
        AuctionSniperClient.getConfig().dontShowQuickBuyPrompt = this.dontShowAgain;
        AuctionSniperClient.getConfig().save();
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, (Text)Text.literal((String)"Do you have Quick Buy turned on?"), this.width / 2, this.height / 2 - 35, 0xFFFFFF);
    }
}
