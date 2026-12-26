package dev.muon.dynamic_difficulty.client.render;

import dev.muon.dynamic_difficulty.DynamicDifficulty;
import dev.muon.dynamic_difficulty.client.LevelPlateHandler;
import dev.muon.dynamic_difficulty.config.ConfigClient;
import dev.muon.dynamic_difficulty.config.Configs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class LevelInfoRenderer extends TitleRenderer<Void> {
    private static final int NO_RECENT_ENTRY_TRACKING = 0;

    private Component displayedLevelInfo = null;
    private Component persistentLevelInfo = null;
    private int persistentLevel = Integer.MIN_VALUE;
    private long levelChangeAnimationStart = 0L;
    private static final long LEVEL_CHANGE_ANIMATION_MS = 450L;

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

    // Pixel-art textures keep the full frame and all four crystals tier-colored.
    private static final int MEDALLION_SIZE = 40;
    private static final int MEDALLION_TEXTURE_SIZE = 32;
    private static final int MEDALLION_X = 8;
    private static final int MEDALLION_Y = 8;
    private static final Identifier MEDALLION_GREEN = Identifier.fromNamespaceAndPath(
            "dynamic_difficulty", "textures/gui/medallion_green.png");
    private static final Identifier MEDALLION_GOLD = Identifier.fromNamespaceAndPath(
            "dynamic_difficulty", "textures/gui/medallion_gold.png");
    private static final Identifier MEDALLION_ORANGE = Identifier.fromNamespaceAndPath(
            "dynamic_difficulty", "textures/gui/medallion_orange.png");
    private static final Identifier MEDALLION_RED = Identifier.fromNamespaceAndPath(
            "dynamic_difficulty", "textures/gui/medallion_red.png");
    private static final Identifier MEDALLION_PURPLE = Identifier.fromNamespaceAndPath(
            "dynamic_difficulty", "textures/gui/medallion_purple.png");

    /**
     * Draws the supplied 32x32 pixel-art rank texture. The metal remains bronze;
     * the inner ring and all four gems use only the selected tier color.
     * The medallion is static. Only the number performs one heartbeat on change.
     */
    public void renderPersistentLevel(GuiGraphicsExtractor guiGraphics) {
        if (!Configs.CLIENT.showPersistentLevel.get() || persistentLevelInfo == null) {
            return;
        }

        guiGraphics.nextStratum();
        Font fontRenderer = Minecraft.getInstance().font;
        Identifier texture = getMedallionTexture(persistentLevel);

        int centerX = MEDALLION_X + MEDALLION_SIZE / 2;
        int centerY = MEDALLION_Y + MEDALLION_SIZE / 2;

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(centerX, centerY);
        guiGraphics.pose().scale(MEDALLION_SIZE / (float) MEDALLION_TEXTURE_SIZE,
                MEDALLION_SIZE / (float) MEDALLION_TEXTURE_SIZE);
        guiGraphics.pose().translate(-MEDALLION_TEXTURE_SIZE / 2.0F,
                -MEDALLION_TEXTURE_SIZE / 2.0F);
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture,
                0, 0, 0.0F, 0.0F,
                MEDALLION_TEXTURE_SIZE, MEDALLION_TEXTURE_SIZE,
                MEDALLION_TEXTURE_SIZE, MEDALLION_TEXTURE_SIZE);
        guiGraphics.pose().popMatrix();

        // Exactly one heartbeat: scale up once and smoothly return to normal.
        long elapsed = System.currentTimeMillis() - levelChangeAnimationStart;
        float progress = elapsed >= 0L && elapsed < LEVEL_CHANGE_ANIMATION_MS
                ? (float) elapsed / LEVEL_CHANGE_ANIMATION_MS : 1.0F;
        float beat = progress < 1.0F ? (float) Math.sin(progress * Math.PI) : 0.0F;

        int textWidth = fontRenderer.width(persistentLevelInfo);
        int textHeight = fontRenderer.lineHeight;
        float numberScale = 1.0F + beat * 0.32F;

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(centerX, centerY);
        guiGraphics.pose().scale(numberScale, numberScale);
        guiGraphics.text(fontRenderer, persistentLevelInfo,
                -textWidth / 2, -textHeight / 2, 0xFFFFFFFF, true);
        guiGraphics.pose().popMatrix();
    }

    private Identifier getMedallionTexture(int level) {
        return switch (LevelPlateHandler.getLevelColor(level)) {
            case 0xFF55FF55 -> MEDALLION_GREEN;
            case 0xFFFFAA00 -> MEDALLION_GOLD;
            case 0xFFFF5500 -> MEDALLION_ORANGE;
            case 0xFFFF2222 -> MEDALLION_RED;
            default -> MEDALLION_PURPLE;
        };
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

