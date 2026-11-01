package com.solarbiscuit.client.bard;

import com.solarbiscuit.entity.bard.BardFees;
import com.solarbiscuit.entity.bard.BardSongs;
import com.solarbiscuit.network.ModNetwork;
import com.solarbiscuit.network.RequestBardSongPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class BardCatalogScreen extends Screen {
    private static final int PANEL_WIDTH = 340;
    private static final int ROW_HEIGHT = 22;
    private static final int ROW_GAP = 4;
    private static final int VISIBLE_ROWS = 8;

    private record Row(String id, String name) {}

    private final int bardId;
    private final int cooldownTicks;
    private final int feeStacks;
    private final boolean hasPick;
    private final List<Row> songs = new ArrayList<>();
    private int scroll;

    public BardCatalogScreen(int bardId, int cooldownTicks, int feeStacks, boolean hasPick, List<String> songIds,
                             List<String> songNames) {
        super(Component.translatable("solarsmobs.bard.catalog.title"));
        this.bardId = bardId;
        this.cooldownTicks = cooldownTicks;
        this.feeStacks = feeStacks;
        this.hasPick = hasPick;
        for (int i = 0; i < songIds.size() && i < songNames.size(); i++) {
            this.songs.add(new Row(songIds.get(i), songNames.get(i)));
        }
    }

    @Override
    protected void init() {
        super.init();
        rebuildRows();
    }

    private boolean locked(int index) {
        return index >= BardSongs.UNLOCKED_DEFAULT && !this.hasPick;
    }

    private void rebuildRows() {
        this.clearWidgets();
        int maxScroll = Math.max(0, this.songs.size() - VISIBLE_ROWS);
        this.scroll = Math.min(this.scroll, maxScroll);
        int listHeight = Math.min(this.songs.size(), VISIBLE_ROWS) * (ROW_HEIGHT + ROW_GAP) - ROW_GAP;
        int panelHeight = 52 + Math.max(listHeight, ROW_HEIGHT);
        int panelX = (this.width - PANEL_WIDTH) / 2;
        int panelY = (this.height - panelHeight) / 2;
        String cost = BardFees.formatCost(this.feeStacks, this.hasPick);
        boolean resting = this.cooldownTicks > 0;
        int end = Math.min(this.songs.size(), this.scroll + VISIBLE_ROWS);
        int y = panelY + 44;
        for (int i = this.scroll; i < end; i++) {
            Row song = this.songs.get(i);
            boolean locked = locked(i);
            String right = locked
                    ? Component.translatable("solarsmobs.bard.catalog.locked_label").getString()
                    : cost;
            String id = song.id();
            SongRowButton button = new SongRowButton(panelX + 10, y, PANEL_WIDTH - 20, ROW_HEIGHT,
                    song.name(), right, locked, ignored -> {
                        ModNetwork.sendToServer(new RequestBardSongPacket(this.bardId, id));
                        this.onClose();
                    });
            button.active = !resting && !locked;
            this.addRenderableWidget(button);
            y += ROW_HEIGHT + ROW_GAP;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        int listHeight = Math.min(Math.max(this.songs.size(), 1), VISIBLE_ROWS) * (ROW_HEIGHT + ROW_GAP) - ROW_GAP;
        int panelHeight = 52 + Math.max(listHeight, ROW_HEIGHT);
        int panelX = (this.width - PANEL_WIDTH) / 2;
        int panelY = (this.height - panelHeight) / 2;
        graphics.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + panelHeight, 0xC0101010);
        graphics.fill(panelX + 1, panelY + 1, panelX + PANEL_WIDTH - 1, panelY + 38, 0xE01A1A1A);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, panelY + 8, 0xFFFFFF);
        graphics.drawCenteredString(this.font, statusLine(), this.width / 2, panelY + 22, statusColor());
        super.render(graphics, mouseX, mouseY, partialTick);
        if (this.songs.isEmpty()) {
            graphics.drawCenteredString(this.font, Component.translatable("solarsmobs.bard.catalog.empty"),
                    this.width / 2, panelY + 52, 0xAAAAAA);
        }
    }

    private Component statusLine() {
        if (this.cooldownTicks > 0) {
            return Component.translatable("solarsmobs.bard.catalog.rest");
        }
        if (this.feeStacks > 0) {
            return Component.translatable("solarsmobs.bard.catalog.rising_fee");
        }
        if (this.hasPick) {
            return Component.translatable("solarsmobs.bard.catalog.discount");
        }
        return Component.translatable("solarsmobs.bard.catalog.pick_hint");
    }

    private int statusColor() {
        if (this.cooldownTicks > 0) {
            return 0xFF8888;
        }
        if (this.feeStacks > 0) {
            return 0xFFD247;
        }
        return 0x88CC88;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int maxScroll = Math.max(0, this.songs.size() - VISIBLE_ROWS);
        int next = this.scroll - (int) Math.signum(delta);
        next = Math.max(0, Math.min(maxScroll, next));
        if (next != this.scroll) {
            this.scroll = next;
            rebuildRows();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static class SongRowButton extends Button {
        private final String left;
        private final String right;
        private final boolean locked;

        SongRowButton(int x, int y, int width, int height, String left, String right, boolean locked, OnPress onPress) {
            super(x, y, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
            this.left = left;
            this.right = right;
            this.locked = locked;
        }

        @Override
        public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int bg;
            int leftColor;
            int rightColor;
            if (!this.active || this.locked) {
                bg = 0xE0141414;
                leftColor = 0x666666;
                rightColor = 0x555555;
            } else if (this.isHoveredOrFocused()) {
                bg = 0xE03A3A3A;
                leftColor = 0xFFFFFF;
                rightColor = 0xFFD247;
            } else {
                bg = 0xE0282828;
                leftColor = 0xFFFFFF;
                rightColor = 0xFFD247;
            }
            graphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, bg);
            graphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + 1, 0x55FFFFFF);
            int textY = this.getY() + (this.height - 8) / 2;
            graphics.drawString(net.minecraft.client.Minecraft.getInstance().font, this.left,
                    this.getX() + 8, textY, leftColor);
            int rightWidth = net.minecraft.client.Minecraft.getInstance().font.width(this.right);
            graphics.drawString(net.minecraft.client.Minecraft.getInstance().font, this.right,
                    this.getX() + this.width - 8 - rightWidth, textY, rightColor);
        }
    }
}
