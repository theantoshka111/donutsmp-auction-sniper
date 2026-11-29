/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.Element
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.widget.ButtonWidget
 *  net.minecraft.client.gui.widget.TextFieldWidget
 *  net.minecraft.client.util.InputUtil
 *  net.minecraft.client.util.InputUtil$Key
 *  net.minecraft.text.Text
 */
package com.auctionsniper.client;

import com.auctionsniper.client.AuctionSniperClient;
import com.auctionsniper.client.AuctionSniperConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

public final class AuctionSniperScreen
extends Screen {
    private TextFieldWidget itemField;
    private TextFieldWidget priceField;
    private ButtonWidget keybindButton;
    private boolean waitingForKey;

    public AuctionSniperScreen() {
        super((Text)Text.literal((String)"Auction Sniper"));
    }

    protected void init() {
        AuctionSniperConfig config = AuctionSniperClient.getConfig();
        int center = this.width / 2;
        this.itemField = new TextFieldWidget(this.textRenderer, center - 100, this.height / 2 - 50, 200, 20, (Text)Text.literal((String)"Target item"));
        this.itemField.setText(config.targetItem);
        this.itemField.setMaxLength(100);
        this.addDrawableChild(this.itemField);
        this.priceField = new TextFieldWidget(this.textRenderer, center - 100, this.height / 2, 200, 20, (Text)Text.literal((String)"Maximum price"));
        this.priceField.setText(Long.toString(config.maximumPrice));
        this.priceField.setMaxLength(18);
        this.addDrawableChild(this.priceField);
        this.keybindButton = this.addDrawableChild(ButtonWidget.builder(this.keybindText(), button -> {
            this.waitingForKey = true;
            button.setMessage(Text.literal("Press a key..."));
        }).dimensions(center - 100, this.height / 2 + 35, 200, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Save"), button -> this.saveAndClose()).dimensions(center - 100, this.height / 2 + 70, 95, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Cancel"), button -> this.close()).dimensions(center + 5, this.height / 2 + 70, 95, 20).build());
    }

    private Text keybindText() {
        return Text.literal((String)("Start/Stop Key: " + AuctionSniperClient.getToggleKey().getBoundKeyLocalizedText().getString()));
    }

    private void saveAndClose() {
        AuctionSniperConfig config = AuctionSniperClient.getConfig();
        String normalizedItem = this.itemField.getText().trim().toLowerCase().replace(' ', '_');
        if (!normalizedItem.isBlank()) {
            config.targetItem = normalizedItem;
        }
        try {
            config.maximumPrice = Math.max(0L, Long.parseLong(this.priceField.getText().replaceAll("[^0-9]", "")));
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
        config.save();
        this.close();
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.waitingForKey) {
            InputUtil.Key key = keyCode == 256 ? InputUtil.UNKNOWN_KEY : InputUtil.fromKeyCode((int)keyCode, (int)scanCode);
            AuctionSniperClient.setToggleKey(key);
            this.waitingForKey = false;
            this.keybindButton.setMessage(this.keybindText());
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        int center = this.width / 2;
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, center, this.height / 2 - 100, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, (Text)Text.literal((String)"Target Item"), center - 100, this.height / 2 - 64, 0xA0A0A0);
        context.drawTextWithShadow(this.textRenderer, (Text)Text.literal((String)"Maximum Price"), center - 100, this.height / 2 - 14, 0xA0A0A0);
        context.drawCenteredTextWithShadow(this.textRenderer, (Text)Text.literal((String)"Press ESC while binding to remove the keybind."), center, this.height / 2 + 105, 0x707070);
    }

    public void close() {
        MinecraftClient.getInstance().setScreen(null);
    }
}
