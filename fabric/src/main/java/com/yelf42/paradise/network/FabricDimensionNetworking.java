package com.yelf42.paradise.network;

import com.yelf42.paradise.dimensions.DimensionRegistry;
import com.yelf42.paradise.dimensions.ParadiseDimensionSavedData;
import com.yelf42.paradise.dimensions.WhitelistsSavedData;
import com.yelf42.paradise.dimensions.settings.ParadiseDimensionData;
import com.yelf42.paradise.dimensions.settings.ParadiseDimensionSettings;
import com.yelf42.paradise.dimensions.settings.VisualSettings;
import com.yelf42.paradise.registry.ModPackets;
import com.yelf42.paradise.util.ParadiseDimensionUtil;
import dev.galacticraft.dynamicdimensions.api.event.DimensionAddedCallback;
import dev.galacticraft.dynamicdimensions.api.event.DimensionRemovedCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.*;

public final class FabricDimensionNetworking {

    private static final Map<MinecraftServer, Set<ResourceLocation>> PENDING_DIMENSION_SYNC = new WeakHashMap<>();

    private FabricDimensionNetworking() {}

    public static void registerServer() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> syncAll(server, handler.player));

        DimensionAddedCallback.register((key, level) -> queueDimensionSync(level.getServer(), key.location()));
        DimensionRemovedCallback.register((key, level) -> queueDimensionSync(level.getServer(), key.location()));

        ServerTickEvents.END_SERVER_TICK.register(FabricDimensionNetworking::flushDimensionSync);

        ServerPlayNetworking.registerGlobalReceiver(
                ModPackets.SetDimensionVisualSettingsPayload.ID,
                (payload, context) -> context.server().execute(() ->
                        handleVisualSettingsUpdate(
                                context.server(),
                                context.player(),
                                payload
                        )
                )
        );
    }

    private static void handleVisualSettingsUpdate(MinecraftServer server, ServerPlayer player, ModPackets.SetDimensionVisualSettingsPayload payload) {
        ResourceLocation id = payload.dimensionId();
        DimensionRegistry registry = DimensionRegistry.from(server);
        ParadiseDimensionData current = registry.getDimensionData(id);
        if (current == null) {
            return;
        }

        WhitelistsSavedData whitelists = WhitelistsSavedData.getOrCreate(server.overworld());
        if (!whitelists.isWhitelisted(id, player.getGameProfile().getName()) && !player.isCreative()) {
            return;
        }

        Level level = server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
        if (level == null) return;

        ParadiseDimensionSettings settings = ParadiseDimensionUtil.getSettings(level);
        if (settings == null || !settings.gameplaySettings().canWhitelist()) return;

        VisualSettings visual = payload.settings();
        if (!isValidVisualSettings(visual)) {
            return;
        }

        ParadiseDimensionSettings updated = new ParadiseDimensionSettings(visual, current.settings().gameplaySettings());

        registry.setSettings(id, updated);

        broadcastUpdate(server, id);
    }

    private static boolean isValidVisualSettings(VisualSettings settings) {
        return VisualSettings.CODEC.encodeStart(NbtOps.INSTANCE, settings)
                .result()
                .isPresent();
    }

    public static void syncAll(MinecraftServer server, ServerPlayer player) {
        ParadiseDimensionSavedData savedData = ParadiseDimensionSavedData.getOrCreate(server.overworld());

        Map<ResourceLocation, ParadiseDimensionSettings> dimensions = new LinkedHashMap<>();

        savedData.getDimensions().forEach((id, data) -> dimensions.put(id, data.settings()));

        ServerPlayNetworking.send(player, new ModPackets.SyncParadiseDimensionsPayload(dimensions));
    }

    public static void broadcastFullSync(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            syncAll(server, player);
        }
    }

    public static void broadcastUpdate(MinecraftServer server, ResourceLocation id) {
        ParadiseDimensionSavedData savedData = ParadiseDimensionSavedData.getOrCreate(server.overworld());

        var data = savedData.getDimension(id);

        if (data == null) {
            return;
        }

        var payload = new ModPackets.UpdateParadiseDimensionPayload(id, data.settings());

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void broadcastRemoval(MinecraftServer server, ResourceLocation id) {
        var payload = new ModPackets.RemoveParadiseDimensionPayload(id);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    private static void queueDimensionSync(MinecraftServer server, ResourceLocation id) {
        PENDING_DIMENSION_SYNC.computeIfAbsent(server, ignored -> new HashSet<>()).add(id);
    }

    private static void flushDimensionSync(MinecraftServer server) {
        Set<ResourceLocation> pending = PENDING_DIMENSION_SYNC.remove(server);

        if (pending == null) {
            return;
        }

        ParadiseDimensionSavedData savedData = ParadiseDimensionSavedData.getOrCreate(server.overworld());

        for (ResourceLocation id : pending) {
            if (savedData.containsDimension(id)) {
                broadcastUpdate(server, id);
            } else {
                broadcastRemoval(server, id);
            }
        }
    }
}