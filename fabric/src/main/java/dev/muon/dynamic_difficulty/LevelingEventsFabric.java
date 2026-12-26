package dev.muon.dynamic_difficulty;

import dev.muon.dynamic_difficulty.command.ModCommands;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

public class LevelingEventsFabric {

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            ModCommands.register(dispatcher);
        });

        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof LivingEntity living) {
                LevelingEvents.onEntityJoinLevel(living);
            }
        });

        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof LivingEntity living) {
                LevelingEvents.syncEntityOnJoin(living);
            }
        });

        // Experience modification is handled in LivingEntityMixin#modifyExperienceReward
        // Loot modification is handled in LootTableMixin#modifyLoot

        EntityTrackingEvents.START_TRACKING.register((trackedEntity, trackingPlayer) -> {
            if (trackedEntity instanceof LivingEntity living) {
                LevelingEvents.onStartTracking(living, trackingPlayer);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            LevelingEvents.onPlayerLoggedIn(handler.player);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            LevelingEvents.onPlayerLoggedOut(handler.player);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                LevelingEvents.onPlayerTick(player);
            }
            LevelingEvents.onServerTick(server);
        });

        // Config reload is handled by ConfigSync overrides (onSyncServer / onUpdateServer)
        // which invoke the common LevelingEvents.onConfigReload() logic via static helpers.
    }
}
