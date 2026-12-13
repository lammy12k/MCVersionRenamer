package com.kyfstore.mcversionrenamer.gui.versionModal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

public class VersionCheckerScreen extends Screen {

    public enum VersionPopupModalType {
        OLD_VERSION,
        NEW_VERSION
    }

    private final VersionPopupModalType type;
    private final String latestVersion;

    private static final int GRID_SIZE = 18;
    private static final int INSET = 8;
    private int panelWidth;
    private int panelHeight;
    private int leftPos;
    private int topPos;

    private record LinkEntry(Component text, int color, int gridY, URI uri) {}
    private final List<LinkEntry> links = new ArrayList<>();

    public VersionCheckerScreen(VersionPopupModalType type, String latestVersion) {
        super(Component.literal("MCVersionRenamer Version Check"));
        this.type = type;
        this.latestVersion = latestVersion;
    }

    @Override
    protected void init() {
        super.init();
        links.clear();

        this.panelWidth = Math.max(300, (17 * GRID_SIZE) + (INSET * 2));
        this.panelHeight = Math.max(80, (10 * GRID_SIZE) + (INSET * 2));
        this.leftPos = (this.width - this.panelWidth) / 2;
        this.topPos = (this.height - this.panelHeight) / 2;

        int btnX = leftPos + INSET + (12 * GRID_SIZE);
        int btnY = topPos + INSET + (5 * GRID_SIZE);
        int btnWidth = 5 * GRID_SIZE;
        int btnHeight = 20;

        this.addRenderableWidget(Button.builder(Component.literal("   Close"), button -> {
            Minecraft.getInstance().setScreenAndShow(new TitleScreen());
        }).bounds(btnX, btnY, btnWidth, btnHeight).build());

        if (type == VersionPopupModalType.OLD_VERSION) {
            try {
                addLink("https://modrinth.com/mod/mcversionrenamer", 0xFF96FF2E, 7);
                addLink("https://github.com/lammy12k/MCVersionREnamer", 0xFF1C1C1C, 8);
                addLink("https://curseforge.com/minecraft/mc-mods/mcversionrenamer", 0xFFFFAB2E, 9);
            } catch (URISyntaxException e) {
                e.printStackTrace();
            }
        }
    }

    private void addLink(String url, int color, int gridY) throws URISyntaxException {
        URI uri = new URI(url);
        Component comp = Component.literal(url)
                .setStyle(Style.EMPTY.withClickEvent(new ClickEvent.OpenUrl(uri)));
        links.add(new LinkEntry(comp, color, gridY, uri));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        drawLibGuiPanel(graphics, leftPos, topPos, panelWidth, panelHeight);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);

        int iconX = leftPos + INSET + (12 * GRID_SIZE) + 4;
        int iconY = topPos + INSET + (5 * GRID_SIZE) + 2;
        try {
            graphics.item(new ItemStack(Items.WOOL.red()), iconX, iconY);
        } catch (Throwable ignored) {
            graphics.fill(iconX + 2, iconY + 2, iconX + 14, iconY + 14, 0xFF202020);
            graphics.fill(iconX + 3, iconY + 3, iconX + 13, iconY + 13, 0xFFA12722);
            graphics.fill(iconX + 3, iconY + 3, iconX + 13, iconY + 5, 0xFFC0392B);
        }

        int textStartX = leftPos + INSET + (1 * GRID_SIZE);

        if (type == VersionPopupModalType.OLD_VERSION) {
            drawGridLabel(graphics, "There is a newer version of MCVersionRenamer", textStartX, 1, 0xFF404040);
            drawGridLabel(graphics, String.format("available (%s)! If you would like to update", latestVersion), textStartX, 2, 0xFF404040);
            drawGridLabel(graphics, "please visit the Modrinth/GitHub/CurseForge page.", textStartX, 3, 0xFF404040);

            for (LinkEntry link : links) {
                int y = topPos + INSET + (link.gridY * GRID_SIZE);
                graphics.text(this.font, link.text, textStartX, y, link.color, false);
            }
        } else if (type == VersionPopupModalType.NEW_VERSION) {
            drawGridLabel(graphics, "It appears you have a version of MCVersionRenamer", textStartX, 1, 0xFF404040);
            drawGridLabel(graphics, String.format("that is newer than the latest version (%s).", latestVersion), textStartX, 2, 0xFF404040);
            drawGridLabel(graphics, "I will assume this is an early dev version and", textStartX, 3, 0xFF404040);
            drawGridLabel(graphics, "ignore this warning. To dismiss this message,", textStartX, 4, 0xFF404040);
            drawGridLabel(graphics, "please press the 'Close' button below.", textStartX, 5, 0xFF404040);
        }
    }

    private void drawGridLabel(GuiGraphicsExtractor graphics, String text, int x, int gridY, int color) {
        int y = topPos + INSET + (gridY * GRID_SIZE);
        graphics.text(this.font, text, x, y, color, false);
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
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && type == VersionPopupModalType.OLD_VERSION) {
            int textStartX = leftPos + INSET + (1 * GRID_SIZE);
            for (LinkEntry link : links) {
                int y = topPos + INSET + (link.gridY * GRID_SIZE);
                int width = this.font.width(link.text);
                if (event.x() >= textStartX && event.x() <= textStartX + width &&
                        event.y() >= y && event.y() <= y + this.font.lineHeight) {
                    ConfirmLinkScreen.confirmLinkNow(this, link.uri);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
