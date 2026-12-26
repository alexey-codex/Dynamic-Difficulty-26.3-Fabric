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
     * Draws a compact medieval pixel-art level plate in the top-left corner.
     * The layered rectangular bevel recreates the visual language of the
     * reference HUD without copying its original texture artwork.
     */
    public void renderPersistentLevel(GuiGraphicsExtractor guiGraphics) {
        if (!Configs.CLIENT.showPersistentLevel.get() || persistentLevelInfo == null) {
            return;
        }

        guiGraphics.nextStratum();
        Font fontRenderer = Minecraft.getInstance().font;

        int textWidth = fontRenderer.width(persistentLevelInfo);
        int textHeight = fontRenderer.lineHeight;
        int x = 8;
        int y = 8;
        int left = x;
        int top = y;
        int right = left + textWidth + 18;
        int bottom = top + textHeight + 10;

        // Drop shadow and stepped pixel corners.
        guiGraphics.fill(left + 2, top + 3, right + 2, bottom + 3, 0x90000000);
        guiGraphics.fill(left + 3, top, right - 3, top + 1, 0xFF1A0B08);
        guiGraphics.fill(left + 1, top + 2, right - 1, bottom - 2, 0xFF1A0B08);
        guiGraphics.fill(left + 3, bottom - 1, right - 3, bottom, 0xFF1A0B08);
        guiGraphics.fill(left, top + 3, left + 1, bottom - 3, 0xFF1A0B08);
        guiGraphics.fill(right - 1, top + 3, right, bottom - 3, 0xFF1A0B08);

        // Outer warm bronze frame.
        guiGraphics.fill(left + 3, top + 1, right - 3, top + 2, 0xFFFFD18A);
        guiGraphics.fill(left + 1, top + 3, left + 2, bottom - 3, 0xFFFFD18A);
        guiGraphics.fill(right - 2, top + 3, right - 1, bottom - 3, 0xFF8A421F);
        guiGraphics.fill(left + 3, bottom - 2, right - 3, bottom - 1, 0xFF8A421F);
        guiGraphics.fill(left + 2, top + 2, right - 2, top + 3, 0xFFB96B32);
        guiGraphics.fill(left + 2, bottom - 3, right - 2, bottom - 2, 0xFF5B2819);

        // Recessed dark wine-brown face.
        guiGraphics.fill(left + 4, top + 3, right - 4, bottom - 3, 0xFF32130F);
        guiGraphics.fill(left + 5, top + 4, right - 5, bottom - 4, 0xFF4A1D16);
        guiGraphics.fill(left + 5, top + 4, right - 5, top + 5, 0xFF71321F);
        guiGraphics.fill(left + 5, bottom - 5, right - 5, bottom - 4, 0xFF260D0A);

        // Small gold pixel glints at the stepped corners.
        guiGraphics.fill(left + 2, top + 3, left + 3, top + 4, 0xFFFFE0A5);
        guiGraphics.fill(right - 3, top + 3, right - 2, top + 4, 0xFFD58A45);
        guiGraphics.fill(left + 2, bottom - 4, left + 3, bottom - 3, 0xFF8A421F);
        guiGraphics.fill(right - 3, bottom - 4, right - 2, bottom - 3, 0xFFFFC477);

        int textX = left + (right - left - textWidth) / 2;
        int textY = top + (bottom - top - textHeight) / 2;
        guiGraphics.text(fontRenderer, persistentLevelInfo, textX, textY, 0xFFFFE2B0, true);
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

