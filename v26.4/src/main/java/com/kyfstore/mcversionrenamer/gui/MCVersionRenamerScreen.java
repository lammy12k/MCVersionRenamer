package com.kyfstore.mcversionrenamer.gui;

import com.kyfstore.mcversionrenamer.MCVersionRenamerClient;
import com.kyfstore.mcversionrenamer.customlibs.yacl.MCVersionRenamerConfig;
import com.kyfstore.mcversionrenamer.util.MCVersionRenamerPublicData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class MCVersionRenamerScreen extends Screen implements RenamerScreenMarker {

    private final Screen lastScreen;
    private EditBox textField;

    private static final int GRID_SIZE = 18;
    private static final int INSET = 8;
    private int panelWidth;
    private int panelHeight;
    private int leftPos;
    private int topPos;

    public MCVersionRenamerScreen(Screen lastScreen) {
        super(Component.literal("MCVersionRenamer"));
        this.lastScreen = lastScreen instanceof RenamerScreenMarker ? null : lastScreen;
    }

    @Override
    protected void init() {
        super.init();

        this.panelWidth = Math.max(300, (17 * GRID_SIZE) + (INSET * 2));
        this.panelHeight = Math.max(80, (6 * GRID_SIZE) + (INSET * 2));
        this.leftPos = (this.width - this.panelWidth) / 2;
        this.topPos = (this.height - this.panelHeight) / 2;

        int btnWidth = 5 * GRID_SIZE;
        int btnHeight = 20;
        int row5Y = topPos + INSET + (5 * GRID_SIZE);

        this.addRenderableWidget(Button.builder(Component.literal("Open Config"), btn -> {
            Minecraft.getInstance().setScreenAndShow(MCVersionRenamerConfig.createConfigScreen(this));
        }).bounds(leftPos + INSET, topPos + INSET, btnWidth, btnHeight).build());

        int fieldX = leftPos + INSET + (3 * GRID_SIZE);
        int fieldY = topPos + INSET + (2 * GRID_SIZE) + 17;
        int fieldWidth = 11 * GRID_SIZE;
        String previousText = this.textField != null ? this.textField.getValue() : "";

        this.textField = new EditBox(this.font, fieldX, fieldY, fieldWidth, 20, Component.literal("Version Text"));
        this.textField.setMaxLength(50);
        this.textField.setValue(previousText);
        this.addRenderableWidget(this.textField);

        this.addRenderableWidget(Button.builder(Component.literal("   Set Text"), btn -> {
            String input = this.textField.getValue();
            MCVersionRenamerConfig.titleText = input;
            MCVersionRenamerConfig.versionText = input;
            MCVersionRenamerConfig.f3Text = input;
            MCVersionRenamerClient.setClientWindowName(MCVersionRenamerConfig.titleText);
            MCVersionRenamerPublicData.versionText = MCVersionRenamerConfig.versionText;
            MCVersionRenamerPublicData.f3Text = MCVersionRenamerConfig.f3Text;
            Minecraft.getInstance().setScreenAndShow(lastScreen);
        }).bounds(leftPos + INSET, row5Y, btnWidth, btnHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("   Default"), btn -> {
            MCVersionRenamerConfig.versionText = MCVersionRenamerPublicData.defaultVersionText;
            MCVersionRenamerConfig.titleText = MCVersionRenamerPublicData.defaultTitleText;
            MCVersionRenamerConfig.f3Text = MCVersionRenamerPublicData.defaultF3Text;
            MCVersionRenamerClient.setClientWindowName(MCVersionRenamerPublicData.defaultTitleText);
            MCVersionRenamerPublicData.titleText = MCVersionRenamerPublicData.defaultTitleText;
            MCVersionRenamerPublicData.versionText = MCVersionRenamerPublicData.defaultVersionText;
            MCVersionRenamerPublicData.f3Text = MCVersionRenamerPublicData.defaultF3Text;
            Minecraft.getInstance().setScreenAndShow(lastScreen);
        }).bounds(leftPos + INSET + (6 * GRID_SIZE), row5Y, btnWidth, btnHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("   Close"), btn -> {
            Minecraft.getInstance().setScreenAndShow(lastScreen);
        }).bounds(leftPos + INSET + (12 * GRID_SIZE), row5Y, btnWidth, btnHeight).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        drawLibGuiPanel(graphics, leftPos, topPos, panelWidth, panelHeight);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);

        int iconY = topPos + INSET + (5 * GRID_SIZE) + 2;
        drawWoolIcon(graphics, Items.WOOL.lime(), 0xFF70B919, 0xFF8CE024, leftPos + INSET + 4, iconY);
        drawWoolIcon(graphics, Items.WOOL.white(), 0xFFE9ECEC, 0xFFFFFFFF, leftPos + INSET + (6 * GRID_SIZE) + 4, iconY);
        drawWoolIcon(graphics, Items.WOOL.red(), 0xFFA12722, 0xFFC0392B, leftPos + INSET + (12 * GRID_SIZE) + 4, iconY);
    }

    private void drawWoolIcon(GuiGraphicsExtractor graphics, Item woolItem, int fallbackColor, int fallbackHighlight, int x, int y) {
        try {
            graphics.item(new ItemStack(woolItem), x, y);
        } catch (Throwable ignored) {
            int ix = x + 2;
            int iy = y + 2;
            graphics.fill(ix, iy, ix + 12, iy + 12, 0xFF202020);
            graphics.fill(ix + 1, iy + 1, ix + 11, iy + 11, fallbackColor);
            graphics.fill(ix + 1, iy + 1, ix + 11, iy + 3, fallbackHighlight);
        }
    }

    private void drawLibGuiPanel(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
        graphics.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFC6C6C6);
        graphics.fill(x + 1, y, x + w - 1, y + 1, 0xFF000000);
        graphics.fill(x + 1, y + h - 1, x + w - 1, y + h, 0xFF000000);
        graphics.fill(x, y + 1, x + 1, y + h - 1, 0xFF000000);
        graphics.fill(x + w - 1, y + 1, x + w, y + h - 1, 0xFF000000);
        graphics.fill(x + 1, y + 1, x + w - 2, y + 3, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + 3, y + h - 2, 0xFFFFFFFF);
        graphics.fill(x + 2, y + h - 3, x + w - 1, y + h - 1, 0xFF555555);
        graphics.fill(x + w - 3, y + 2, x + w - 1, y + h - 1, 0xFF555555);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreenAndShow(lastScreen);
    }
}
