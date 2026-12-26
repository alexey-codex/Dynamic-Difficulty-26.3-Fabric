package dev.muon.dynamic_difficulty.client.render;

import dev.muon.dynamic_difficulty.DynamicDifficulty;
import dev.muon.dynamic_difficulty.config.ConfigClient;
import dev.muon.dynamic_difficulty.config.Configs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

public class LevelInfoRenderer extends TitleRenderer<Void> {
    private static final int NO_RECENT_ENTRY_TRACKING = 0;

    private Component displayedLevelInfo = null;
    private Component persistentLevelInfo = null;

    public LevelInfoRenderer() {
        super(
                NO_RECENT_ENTRY_TRACKING,
                Configs.CLIENT.showLevelInfo,
                Configs.CLIENT.levelInfoFadeInTime,
                Configs.CLIENT.levelInfoDisplayTime,
                Configs.CLIENT.levelInfoFadeOutTime,
                Configs.CLIENT.levelInfoTextColor,
                Configs.CLIENT.levelInfoRenderShadow,
                Configs.CLIENT.levelInfoTextSize,
                Configs.CLIENT.levelInfoAnchor,
                Configs.CLIENT.levelInfoXOffset,
                Configs.CLIENT.levelInfoYOffset
        );
    }

    @Override
    protected int getTitleTextColor() {
        String colorStr = textColor.get();
        try {
            return (int) Long.parseLong(colorStr, 16);
        } catch (Exception e) {
            DynamicDifficulty.LOGGER.error("Level info text color {} is not a valid RGB color. Defaulting to white...", colorStr);
            return 0xFFFFFF;
        }
    }

    public void renderText(float partialTicks, GuiGraphicsExtractor guiGraphics,
                           DimensionTitleRenderer dimensionRenderer,
                           BiomeTitleRenderer biomeRenderer,
                           StructureTitleRenderer<?> structureRenderer) {
        // Render level info independently - it doesn't require a title to be active
        // Level info displays whenever we have it, regardless of whether titles are showing
        if (!Configs.CLIENT.showLevelInfo.get() || displayedLevelInfo == null || titleTimer <= 0) {
            return;
        }

        int opacity = getOpacity(partialTicks);
        if (opacity > 8) {
            guiGraphics.nextStratum();
            guiGraphics.pose().pushMatrix();

            // Calculate anchor position
            float[] anchorPos = getAnchorPosition(guiGraphics, anchor.get());
            guiGraphics.pose().translate(anchorPos[0], anchorPos[1]);

            int color = ARGB.color(opacity, getTitleTextColor());
            Font fontRenderer = Minecraft.getInstance().font;

            renderLevelInfo(guiGraphics, fontRenderer, color);
            guiGraphics.pose().popMatrix();
        }
    }

    private void renderLevelInfo(GuiGraphicsExtractor guiGraphics, Font fontRenderer, int color) {
        guiGraphics.pose().pushMatrix();
        float textSizeValue = textSize.get().floatValue();
        guiGraphics.pose().scale(textSizeValue, textSizeValue);

        int levelInfoWidth = fontRenderer.width(displayedLevelInfo);
        // Note: alignmentOffset needs to account for scaled width
        ConfigClient.AnchorPoint anchorPoint = anchor.get();
        float alignmentOffset = getAlignmentOffset(anchorPoint, levelInfoWidth) * textSizeValue;

        int xOffsetValue = (int) ((alignmentOffset + xOffset.get()) / textSizeValue);
        // For TOP anchors, negative Y offset means "down from top", so flip sign
        // For BOTTOM/CENTER anchors, keep as is
        int rawYOffset = yOffset.get();
        int adjustedYOffset = isTopAnchor(anchorPoint) ? -rawYOffset : rawYOffset;
        int yOffsetValue = (int) (adjustedYOffset / textSizeValue);

        guiGraphics.text(fontRenderer, displayedLevelInfo, xOffsetValue, yOffsetValue,
                color, renderShadow.get());
        guiGraphics.pose().popMatrix();
    }

    /**
     * Stores the latest area level for the always-visible HUD.
     */
    public void setPersistentLevel(int displayedLevel) {
        persistentLevelInfo = Component.literal("Lv. " + displayedLevel);
    }

    /**
     * Draws a fixed-size circular medieval level medallion in the top-left.
     * Its dimensions never change when the displayed level gains digits.
     */
    public void renderPersistentLevel(GuiGraphicsExtractor guiGraphics) {
        if (!Configs.CLIENT.showPersistentLevel.get() || persistentLevelInfo == null) {
            return;
        }

        guiGraphics.nextStratum();
        Font fontRenderer = Minecraft.getInstance().font;

        final int size = 32;
        final int x = 8;
        final int y = 8;
        final int cx = x + size / 2;
        final int cy = y + size / 2;

        // Compact pixel-stepped circular silhouette: shadow, outline and bronze rim.
        drawCompactMedallionLayer(guiGraphics, x + 2, y + 2, 0x90000000);
        drawCompactMedallionLayer(guiGraphics, x, y, 0xFF160A08);
        drawCompactMedallionLayer(guiGraphics, x + 1, y + 1, 0xFF8A421F);
        drawCompactMedallionLayer(guiGraphics, x + 2, y + 2, 0xFFFFD18A);
        drawCompactMedallionLayer(guiGraphics, x + 4, y + 4, 0xFF32130F);
        drawCompactMedallionLayer(guiGraphics, x + 5, y + 5, 0xFF4A1D16);

        int textWidth = fontRenderer.width(persistentLevelInfo);
        int textHeight = fontRenderer.lineHeight;
        int textX = cx - textWidth / 2;
        int textY = cy - textHeight / 2;
        guiGraphics.text(fontRenderer, persistentLevelInfo, textX, textY, 0xFFFFE2B0, true);
    }

    /**
     * Draws a pixel-art circle using horizontal bands. The same fixed
     * dimensions are used for every layer to keep the medallion perfectly round.
     */
    private void drawCompactMedallionLayer(GuiGraphicsExtractor guiGraphics, int x, int y, int color) {
        guiGraphics.fill(x + 11, y, x + 21, y + 2, color);
        guiGraphics.fill(x + 6, y + 2, x + 26, y + 4, color);
        guiGraphics.fill(x + 3, y + 4, x + 29, y + 7, color);
        guiGraphics.fill(x + 1, y + 7, x + 31, y + 11, color);
        guiGraphics.fill(x, y + 11, x + 32, y + 21, color);
        guiGraphics.fill(x + 1, y + 21, x + 31, y + 25, color);
        guiGraphics.fill(x + 3, y + 25, x + 29, y + 28, color);
        guiGraphics.fill(x + 6, y + 28, x + 26, y + 30, color);
        guiGraphics.fill(x + 11, y + 30, x + 21, y + 32, color);
    }

    public void clearAll() {
        clearTimer();
        persistentLevelInfo = null;
    }

    public void displayLevelInfo(int displayedLevel) {
        displayedLevelInfo = Component.literal("Lv. " + displayedLevel);
        titleTimer = fadeInTime.get() + displayTime.get() + fadeOutTime.get();
    }

    @Override
    public void clearTimer() {
        super.clearTimer();
        displayedLevelInfo = null;
    }
}

