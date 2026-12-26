package dev.muon.dynamic_difficulty.client.render;

import dev.muon.dynamic_difficulty.DynamicDifficulty;
import dev.muon.dynamic_difficulty.client.LevelPlateHandler;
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
    private int persistentLevel = Integer.MIN_VALUE;
    private long levelChangeAnimationStart = 0L;
    private static final long LEVEL_CHANGE_ANIMATION_MS = 850L;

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
        if (persistentLevel != displayedLevel) {
            persistentLevel = displayedLevel;
            levelChangeAnimationStart = System.currentTimeMillis();
        }
        persistentLevelInfo = Component.literal(Integer.toString(displayedLevel));
    }

    /**
     * Compact rendering inspired by the selected ornate medieval medallion:
     * bronze/silver frame, dark stone face, four crystal settings and a
     * difficulty-colored inner ring. The geometry stays fixed for every level.
     */
    public void renderPersistentLevel(GuiGraphicsExtractor guiGraphics) {
        if (!Configs.CLIENT.showPersistentLevel.get() || persistentLevelInfo == null) {
            return;
        }

        guiGraphics.nextStratum();
        Font fontRenderer = Minecraft.getInstance().font;

        final int x = 8;
        final int y = 8;
        final int size = 36;
        final int centerX = x + size / 2;
        final int centerY = y + size / 2;

        int levelColor = getLevelFrameColor(persistentLevel);
        long elapsed = System.currentTimeMillis() - levelChangeAnimationStart;
        float animationProgress = elapsed >= 0 && elapsed < LEVEL_CHANGE_ANIMATION_MS
                ? 1.0F - (float) elapsed / LEVEL_CHANGE_ANIMATION_MS : 0.0F;
        float pulse = animationProgress > 0.0F
                ? (float) Math.sin(animationProgress * Math.PI) : 0.0F;

        // Deep drop shadow and layered bronze/silver outer housing.
        drawMedallionLayer(guiGraphics, x + 2, y + 3, 0x90000000);
        drawMedallionLayer(guiGraphics, x, y, 0xFF17110F);
        drawMedallionLayer(guiGraphics, x + 1, y + 1, 0xFF563A2B);
        drawMedallionLayer(guiGraphics, x + 2, y + 2, 0xFFC49A70);
        drawMedallionLayer(guiGraphics, x + 3, y + 3, 0xFF655044);
        drawMedallionLayer(guiGraphics, x + 4, y + 4, 0xFF211B1B);

        // The inner ring is the exact same five-step color as mob nameplates.
        int animatedRingColor = pulse > 0.0F ? brightenColor(levelColor, 0.45F * pulse) : levelColor;
        drawMedallionLayer(guiGraphics, x + 5, y + 5, animatedRingColor);

        // Recessed charcoal stone center.
        drawMedallionLayer(guiGraphics, x + 7, y + 7, 0xFF171719);
        drawMedallionLayer(guiGraphics, x + 8, y + 8, 0xFF202023);

        // Four small crystal settings at the cardinal points.
        int crystal = pulse > 0.0F ? 0xFFFFFFFF : 0xFFE6D9FF;
        drawCrystal(guiGraphics, centerX, y + 5, crystal);
        drawCrystal(guiGraphics, centerX, y + size - 5, crystal);
        drawCrystal(guiGraphics, x + 5, centerY, crystal);
        drawCrystal(guiGraphics, x + size - 5, centerY, crystal);

        // Center the number independently of its digit count.
        int textWidth = fontRenderer.width(persistentLevelInfo);
        int textHeight = fontRenderer.lineHeight;
        int textX = centerX - textWidth / 2;
        int textY = centerY - textHeight / 2;
        guiGraphics.text(fontRenderer, persistentLevelInfo, textX, textY, 0xFFF5F0E8, true);
    }

    private int brightenColor(int argb, float amount) {
        int red = (argb >> 16) & 0xFF;
        int green = (argb >> 8) & 0xFF;
        int blue = argb & 0xFF;
        red += Math.round((255 - red) * amount);
        green += Math.round((255 - green) * amount);
        blue += Math.round((255 - blue) * amount);
        return 0xFF000000 | (Math.min(255, red) << 16) | (Math.min(255, green) << 8) | Math.min(255, blue);
    }

    private int getLevelFrameColor(int level) {
        return LevelPlateHandler.getLevelColor(level);
    }

    private void drawCrystal(GuiGraphicsExtractor guiGraphics, int centerX, int centerY, int color) {
        // Tiny diamond-shaped crystal with a dark metal setting.
        guiGraphics.fill(centerX - 3, centerY - 2, centerX + 3, centerY + 2, 0xFF30231D);
        guiGraphics.fill(centerX - 2, centerY - 3, centerX + 2, centerY + 3, 0xFF8F735B);
        guiGraphics.fill(centerX - 1, centerY - 2, centerX + 1, centerY + 2, color);
        guiGraphics.fill(centerX - 1, centerY - 2, centerX, centerY, 0xFFFFFFFF);
    }

    /**
     * Draws a fixed 36px stepped circle. Nested layers create the beveled
     * metal silhouette while keeping the HUD crisp at Minecraft GUI scale.
     */
    private void drawMedallionLayer(GuiGraphicsExtractor guiGraphics, int x, int y, int color) {
        guiGraphics.fill(x + 13, y, x + 23, y + 2, color);
        guiGraphics.fill(x + 8, y + 2, x + 28, y + 4, color);
        guiGraphics.fill(x + 4, y + 4, x + 32, y + 7, color);
        guiGraphics.fill(x + 2, y + 7, x + 34, y + 11, color);
        guiGraphics.fill(x + 1, y + 11, x + 35, y + 25, color);
        guiGraphics.fill(x + 2, y + 25, x + 34, y + 29, color);
        guiGraphics.fill(x + 4, y + 29, x + 32, y + 32, color);
        guiGraphics.fill(x + 8, y + 32, x + 28, y + 34, color);
        guiGraphics.fill(x + 13, y + 34, x + 23, y + 36, color);
    }

    public void clearAll() {
        clearTimer();
        persistentLevelInfo = null;
        persistentLevel = Integer.MIN_VALUE;
        levelChangeAnimationStart = 0L;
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

