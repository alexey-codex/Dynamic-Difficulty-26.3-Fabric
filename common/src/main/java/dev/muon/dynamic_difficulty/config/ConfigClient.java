package dev.muon.dynamic_difficulty.config;

import dev.muon.dynamic_difficulty.DynamicDifficulty;
import me.fzzyhmstrs.fzzy_config.annotations.Comment;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedList;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import net.minecraft.resources.Identifier;

import java.util.Collections;

/** Client-only; never synced from the server. @see ConfigSync */
public class ConfigClient extends Config {

    public ConfigClient() {
        super(Identifier.fromNamespaceAndPath(DynamicDifficulty.MODID, "client"));
    }

    public enum RenderBehavior {
        ALWAYS,
        NEVER,
        LOOKING_AT
    }

    public enum AnchorPoint {
        TOP_LEFT,
        TOP_CENTER,
        TOP_RIGHT,
        CENTER_LEFT,
        CENTER,
        CENTER_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_CENTER,
        BOTTOM_RIGHT
    }

    @Comment("--- Mob Levels / Уровни мобов ---\n" +
            "ALWAYS = always; LOOKING_AT = when targeted; NEVER = off.\n" +
            "ALWAYS = всегда; LOOKING_AT = при наведении; NEVER = выкл.")
    public ValidatedEnum<RenderBehavior> renderBehavior = new ValidatedEnum<>(RenderBehavior.LOOKING_AT);

    @Comment("Render distance in blocks.\n" +
            "Дальность отображения в блоках.")
    public ValidatedDouble renderDistance = new ValidatedDouble(64.0D);

    @Comment("Show Apotheosis tier, if installed.\n" +
            "Показывать тир Apotheosis, если установлен.")
    public ValidatedBoolean showApotheosisWorldTier = new ValidatedBoolean(true);

    @Comment("Show Dungeon Difficulty info, if installed.\n" +
            "Показывать сложность Dungeon Difficulty, если установлен.")
    public ValidatedBoolean showDungeonDifficultyInfo = new ValidatedBoolean(true);

    @Comment("Require line of sight.\n" +
            "Требовать прямую видимость.")
    public ValidatedBoolean enableLineOfSightCheck = new ValidatedBoolean(true);

    @Comment("Add levels to mob nameplates.\n" +
            "Добавлять уровни к именам мобов.")
    public ValidatedBoolean injectLevelIntoMobs = new ValidatedBoolean(false);

    @Comment("Override vanilla mob nameplate visibility.\n" +
            "Игнорировать стандартные правила видимости имён мобов.")
    public ValidatedBoolean overrideMobNameplateVisibility = new ValidatedBoolean(true);

    @Comment("\n--- Integrations / Интеграции ---\n" +
            "Show levels in Jade. / Показывать уровни в Jade.")
    public ValidatedBoolean enableJadeIntegration = new ValidatedBoolean(false);

    @Comment("\n--- Entity Filter / Фильтр существ ---\n" +
            "Entity IDs hidden from nameplates; supports 'modid:*'.\n" +
            "ID существ, скрытых в табличках; поддерживает 'modid:*'.")
    public ValidatedList<String> hiddenLevelEntities = ValidatedList.ofString(Collections.emptyList());

    @Comment("\n--- Structure Titles / Названия структур ---\n" +
            "Show structure names on entry. / Показывать название структуры при входе.")
    public ValidatedBoolean showStructureTitles = new ValidatedBoolean(!DynamicDifficulty.isModLoaded("structurecredits"));

    @Comment("Only show if structure changes difficulty.\n" +
            "Показывать только если структура меняет сложность.")
    public ValidatedBoolean structureTitleOnlyAnnounceIfModified = new ValidatedBoolean(true);

    @Comment("Fade-in time, ticks.\n" +
            "Появление, тики.")
    public ValidatedInt structureTitleFadeInTime = new ValidatedInt(10, 100, 0);

    @Comment("Display time, ticks.\n" +
            "Длительность, тики.")
    public ValidatedInt structureTitleDisplayTime = new ValidatedInt(60, 600, 0);

    @Comment("Fade-out time, ticks.\n" +
            "Исчезновение, тики.")
    public ValidatedInt structureTitleFadeOutTime = new ValidatedInt(20, 100, 0);

    @Comment("Text color (hex).\n" +
            "Цвет текста (hex).")
    public ValidatedString structureTitleTextColor = new ValidatedString("FFFFFF");

    @Comment("Text shadow.\n" +
            "Тень текста.")
    public ValidatedBoolean structureTitleRenderShadow = new ValidatedBoolean(true);

    @Comment("Text size.\n" +
            "Размер текста.")
    public ValidatedDouble structureTitleTextSize = new ValidatedDouble(2.0D, 5.0D, 0.5D);

    @Comment("Screen anchor.\n" +
            "Положение на экране.")
    public ValidatedEnum<AnchorPoint> structureTitleAnchor = new ValidatedEnum<>(AnchorPoint.BOTTOM_CENTER);

    @Comment("Horizontal offset.\n" +
            "Смещение по горизонтали.")
    public ValidatedInt structureTitleXOffset = new ValidatedInt(0);

    @Comment("Vertical offset.\n" +
            "Смещение по вертикали.")
    public ValidatedInt structureTitleYOffset = new ValidatedInt(-82);

    @Comment("\n--- Biome Titles / Названия биомов ---\n" +
            "Show biome names on entry. / Показывать название биома при входе.")
    public ValidatedBoolean showBiomeTitles = new ValidatedBoolean(false);

    @Comment("Only show if biome changes difficulty.\n" +
            "Показывать только если биом меняет сложность.")
    public ValidatedBoolean biomeTitleOnlyAnnounceIfModified = new ValidatedBoolean(false);

    @Comment("Fade-in time, ticks.\n" +
            "Появление, тики.")
    public ValidatedInt biomeTitleFadeInTime = new ValidatedInt(10, 100, 0);

    @Comment("Display time, ticks.\n" +
            "Длительность, тики.")
    public ValidatedInt biomeTitleDisplayTime = new ValidatedInt(60, 600, 0);

    @Comment("Fade-out time, ticks.\n" +
            "Исчезновение, тики.")
    public ValidatedInt biomeTitleFadeOutTime = new ValidatedInt(20, 100, 0);

    @Comment("Text color (hex).\n" +
            "Цвет текста (hex).")
    public ValidatedString biomeTitleTextColor = new ValidatedString("FFFFFF");

    @Comment("Text shadow.\n" +
            "Тень текста.")
    public ValidatedBoolean biomeTitleRenderShadow = new ValidatedBoolean(true);

    @Comment("Text size.\n" +
            "Размер текста.")
    public ValidatedDouble biomeTitleTextSize = new ValidatedDouble(1.4D, 5.0D, 0.5D);

    @Comment("Screen anchor.\n" +
            "Положение на экране.")
    public ValidatedEnum<AnchorPoint> biomeTitleAnchor = new ValidatedEnum<>(AnchorPoint.TOP_CENTER);

    @Comment("Horizontal offset.\n" +
            "Смещение по горизонтали.")
    public ValidatedInt biomeTitleXOffset = new ValidatedInt(0);

    @Comment("Vertical offset.\n" +
            "Смещение по вертикали.")
    public ValidatedInt biomeTitleYOffset = new ValidatedInt(-60);

    @Comment("Repeat cooldown, ticks.\n" +
            "Задержка повтора, тики.")
    public ValidatedInt biomeTitleCooldownTime = new ValidatedInt(20, 200, 0);

    @Comment("Recent biomes cached.\n" +
            "Количество запоминаемых биомов.")
    public ValidatedInt biomeRecentCacheSize = new ValidatedInt(5, 20, 0);

    @Comment("\n--- Dimension Titles / Названия измерений ---\n" +
            "Show dimension name on entry. / Показывать название измерения при входе.")
    public ValidatedBoolean showDimensionTitles = new ValidatedBoolean(!DynamicDifficulty.isModLoaded("travelerstitles"));

    @Comment("Only show if dimension changes difficulty.\n" +
            "Показывать только если измерение меняет сложность.")
    public ValidatedBoolean dimensionTitleOnlyAnnounceIfModified = new ValidatedBoolean(false);

    @Comment("Fade-in time, ticks.\n" +
            "Появление, тики.")
    public ValidatedInt dimensionTitleFadeInTime = new ValidatedInt(10, 100, 0);

    @Comment("Display time, ticks.\n" +
            "Длительность, тики.")
    public ValidatedInt dimensionTitleDisplayTime = new ValidatedInt(60, 600, 0);

    @Comment("Fade-out time, ticks.\n" +
            "Исчезновение, тики.")
    public ValidatedInt dimensionTitleFadeOutTime = new ValidatedInt(20, 100, 0);

    @Comment("Text color (hex).\n" +
            "Цвет текста (hex).")
    public ValidatedString dimensionTitleTextColor = new ValidatedString("FFFFFF");

    @Comment("Text shadow.\n" +
            "Тень текста.")
    public ValidatedBoolean dimensionTitleRenderShadow = new ValidatedBoolean(true);

    @Comment("Text size.\n" +
            "Размер текста.")
    public ValidatedDouble dimensionTitleTextSize = new ValidatedDouble(2.0D, 5.0D, 0.5D);

    @Comment("Screen anchor.\n" +
            "Положение на экране.")
    public ValidatedEnum<AnchorPoint> dimensionTitleAnchor = new ValidatedEnum<>(AnchorPoint.TOP_CENTER);

    @Comment("Horizontal offset.\n" +
            "Смещение по горизонтали.")
    public ValidatedInt dimensionTitleXOffset = new ValidatedInt(0);

    @Comment("Vertical offset.\n" +
            "Смещение по вертикали.")
    public ValidatedInt dimensionTitleYOffset = new ValidatedInt(-35);

    @Comment("\n--- Level Info / Сообщение об уровне ---\n" +
            "Show difficulty message on area entry. / Показывать уровень сложности при входе в область.")
    public ValidatedBoolean showLevelInfo = new ValidatedBoolean(false);

    @Comment("Do not show the temporary level notification when entering a biome. The persistent HUD still updates.\\n" +
            "Не показывать временное уведомление об уровне при переходе в новый биом. Постоянный индикатор продолжает обновляться.")
    public ValidatedBoolean disableBiomeLevelInfo = new ValidatedBoolean(true);

    @Comment("Keep the current area level visible in the top-left corner.\\n" +
            "Постоянно показывать текущий уровень области в левом верхнем углу.")
    public ValidatedBoolean showPersistentLevel = new ValidatedBoolean(true);

    @Comment("Fade-in time, ticks.\n" +
            "Появление, тики.")
    public ValidatedInt levelInfoFadeInTime = new ValidatedInt(10, 100, 0);

    @Comment("Display time, ticks.\n" +
            "Длительность, тики.")
    public ValidatedInt levelInfoDisplayTime = new ValidatedInt(60, 600, 0);

    @Comment("Fade-out time, ticks.\n" +
            "Исчезновение, тики.")
    public ValidatedInt levelInfoFadeOutTime = new ValidatedInt(20, 100, 0);

    @Comment("Text color (hex).\n" +
            "Цвет текста (hex).")
    public ValidatedString levelInfoTextColor = new ValidatedString("FFFFFF");

    @Comment("Text shadow.\n" +
            "Тень текста.")
    public ValidatedBoolean levelInfoRenderShadow = new ValidatedBoolean(true);

    @Comment("Text size.\n" +
            "Размер текста.")
    public ValidatedDouble levelInfoTextSize = new ValidatedDouble(1.4D, 5.0D, 0.5D);

    @Comment("Screen anchor.\n" +
            "Положение на экране.")
    public ValidatedEnum<AnchorPoint> levelInfoAnchor = new ValidatedEnum<>(AnchorPoint.BOTTOM_CENTER);

    @Comment("Horizontal offset.\n" +
            "Смещение по горизонтали.")
    public ValidatedInt levelInfoXOffset = new ValidatedInt(0);

    @Comment("Vertical offset.\n" +
            "Смещение по вертикали.")
    public ValidatedInt levelInfoYOffset = new ValidatedInt(-62);
}
