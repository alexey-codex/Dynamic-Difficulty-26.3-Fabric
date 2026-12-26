package dev.muon.dynamic_difficulty.client;

import dev.muon.dynamic_difficulty.api.LevelingAPI;
import dev.muon.dynamic_difficulty.config.ConfigClient;
import dev.muon.dynamic_difficulty.config.Configs;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Common level plate rendering logic.
 * Platform-specific code (NeoForge event / Fabric mixin) should call these methods.
 */
public class LevelPlateHandler {

    /** Mob-only nameplate injection. Player nameplates are never modified. */
    public static boolean shouldInjectLevel(LivingEntity entity) {
        return !(entity instanceof net.minecraft.world.entity.player.Player)
                && Configs.CLIENT.injectLevelIntoMobs.get()
                && LevelingAPI.hasLevel(entity)
                && LevelingAPI.shouldShowLevel(entity);
    }

    /** When false, vanilla decides when the nameplate is shown (sneaking, spectator, etc.). */
    public static boolean shouldOverrideNameplateVisibility(LivingEntity entity) {
        return !(entity instanceof net.minecraft.world.entity.player.Player)
                && Configs.CLIENT.overrideMobNameplateVisibility.get();
    }

    /**
     * Modifies the name tag component to include level information.
     * Called from platform-specific event handlers/mixins.
     * Visibility is controlled by the caller; this only handles content injection.
     *
     * @param originalName The original name component
     * @param entity The entity being rendered
     * @return The modified name component with level info appended, or original if injection is disabled
     */
    public static Component modifyNameTag(Component originalName, LivingEntity entity) {
        if (!shouldInjectLevel(entity)) {
            return originalName;
        }
        
        int entityLevel = LevelingAPI.getLevel(entity);

        MutableComponent fullDisplayName = originalName.copy();

        MutableComponent levelComponent = Component.literal(" ")
                .append(Component.translatable("dynamic_difficulty.level", entityLevel))
                .withStyle(style -> style.withColor(getLevelColor(entity)));

        fullDisplayName.append(levelComponent);
        return fullDisplayName;
    }

    /**
     * Returns ARGB format (0xAARRGGBB) for name tag rendering.
     * Public so other display systems (like Jade) can use the same color logic.
     */
    /**
     * Smooth level-only gradient. The effective level is clamped to [1, maxLevel],
     * so levels above the configured cap use exactly the max-level color.
     */
    public static int getGradientLevel(LivingEntity entity) {
        int maxLevel = Math.max(1, Configs.SYNC.maxLevel.get());
        return Math.max(1, Math.min(LevelingAPI.getLevel(entity), maxLevel));
    }

    public static int getLevelColor(LivingEntity entity) {
        return getLevelColor(LevelingAPI.getLevel(entity));
    }

    /**
     * Uses the exact same max-level-clamped green -> yellow -> red gradient
     * for any displayed level, including the persistent HUD medallion.
     */
    public static int getLevelColor(int rawLevel) {
        int maxLevel = Math.max(1, Configs.SYNC.maxLevel.get());
        int level = Math.max(1, Math.min(rawLevel, maxLevel));
        float progress = maxLevel <= 1 ? 1.0F : (level - 1.0F) / (maxLevel - 1.0F);

        // White -> red -> purple, smoothly interpolated across the full level range.
        final int white = 0xFFFFFF;
        final int red = 0xFF0000;
        final int purple = 0x8000FF;
        int rgb;
        if (progress <= 0.5F) {
            float segment = progress * 2.0F;
            rgb = interpolateRgb(white, red, segment);
        } else {
            float segment = (progress - 0.5F) * 2.0F;
            rgb = interpolateRgb(red, purple, segment);
        }
        return 0xFF000000 | rgb;
    }

    private static int interpolateRgb(int from, int to, float progress) {
        int red = Math.round(((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * progress);
        int green = Math.round(((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * progress);
        int blue = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * progress);
        return (red << 16) | (green << 8) | blue;
    }

    public static int getLevelColorRGB(LivingEntity entity) {
        return getLevelColor(entity) & 0x00FFFFFF;
    }

    public static int getTierColor(String tier) {
        // Color coding for Apotheosis tiers (ARGB format)
        return switch (tier) {
            case "Haven" -> 0xFF90EE90;     // Light green
            case "Frontier" -> 0xFF3CB371;   // Medium sea green
            case "Ascent" -> 0xFFFFD700;     // Gold
            case "Summit" -> 0xFFFF8C00;     // Dark orange
            case "Pinnacle" -> 0xFFDC143C;   // Crimson
            default -> 0xFFFFFFFF;          // White
        };
    }

    public static boolean shouldShowName(LivingEntity entity) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer clientPlayer = minecraft.player;

        if (!passesCheapGuards(entity, clientPlayer, minecraft)) return false;
        if (!isWithinRenderDistance(entity, clientPlayer)) return false;

        ConfigClient.RenderBehavior behavior = Configs.CLIENT.renderBehavior.get();
        if (behavior == ConfigClient.RenderBehavior.NEVER) {
            return false;
        }

        if (!passesLevelAndHiddenFilters(entity)) return false;
        if (!hasLineOfSight(clientPlayer, entity)) return false;

        return matchesRenderBehavior(behavior, minecraft, entity);
    }

    private static boolean passesCheapGuards(LivingEntity entity, LocalPlayer clientPlayer, Minecraft minecraft) {
        if (clientPlayer == null) return false;
        if (minecraft.gui.hud.isHidden()) return false;
        if (entity.isVehicle()) return false;
        if (entity == minecraft.getCameraEntity()) return false;
        if (entity.isInvisibleTo(clientPlayer)) return false;
        return true;
    }

    private static boolean isWithinRenderDistance(LivingEntity entity, LocalPlayer clientPlayer) {
        double maxDistSq = Configs.CLIENT.renderDistance.get() * Configs.CLIENT.renderDistance.get();
        return entity.distanceToSqr(clientPlayer) <= maxDistSq;
    }

    private static boolean passesLevelAndHiddenFilters(LivingEntity entity) {
        if (!LevelingAPI.shouldShowLevel(entity)) return false;

        String entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        if (Configs.CLIENT.hiddenLevelEntities.get().contains(entityId)) return false;
        return true;
    }

    private static boolean hasLineOfSight(LocalPlayer clientPlayer, LivingEntity entity) {
        if (Configs.CLIENT.enableLineOfSightCheck.get()) {
            return clientPlayer.hasLineOfSight(entity);
        }
        return true;
    }

    private static boolean matchesRenderBehavior(ConfigClient.RenderBehavior behavior, Minecraft minecraft, LivingEntity entity) {
        switch (behavior) {
            case NEVER:
                return false;
            case ALWAYS:
                return true;
            case LOOKING_AT:
                HitResult hitResult = minecraft.hitResult;
                if (hitResult != null && hitResult.getType() == HitResult.Type.ENTITY) {
                    EntityHitResult entityHitResult = (EntityHitResult) hitResult;
                    return entityHitResult.getEntity() == entity;
                }
                return false;
            default:
                return false;
        }
    }
}
