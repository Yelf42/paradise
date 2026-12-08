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
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.*;

public final class NeoForgeDimensionNetworking {

    private static final Map<MinecraftServer, Set<ResourceLocation>> PENDING_DIMENSION_SYNC = new WeakHashMap<>();

    private NeoForgeDimensionNetworking() {}

    public static void registerServer() {
        NeoForge.EVENT_BUS.addListener(NeoForgeDimensionNetworking::onPlayerLoggedIn);

        NeoForge.EVENT_BUS.addListener(NeoForgeDimensionNetworking::onServerTick);

        DimensionAddedCallback.register((key, level) -> queueDimensionSync(level.getServer(), key.location()));

        DimensionRemovedCallback.register((key, level) -> queueDimensionSync(level.getServer(), key.location()));
    }

    private static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        syncAll(player.getServer(), player);
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        flushDimensionSync(event.getServer());
    }

    // Visual settings editing
    public static void handleVisualSettingsUpdate(ModPackets.SetDimensionVisualSettingsPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }

        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }

        context.enqueueWork(() -> handleVisualSettingsUpdate(server, player, payload));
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
        if (level == null) {
            return;
        }

        ParadiseDimensionSettings settings = ParadiseDimensionUtil.getSettings(level);
        if (settings == null || !settings.gameplaySettings().canWhitelist()) {
            return;
        }

        VisualSettings visual = payload.settings();
        if (!isValidVisualSettings(visual)) {
            return;
        }

        ParadiseDimensionSettings updated = new ParadiseDimensionSettings(visual, current.settings().gameplaySettings());

        registry.setSettings(id, updated);

        broadcastUpdate(server, id);
    }

    private static boolean isValidVisualSettings(VisualSettings settings) {
        return VisualSettings.CODEC.encodeStart(NbtOps.INSTANCE, settings).result().isPresent();
    }

    // Synchronization
    public static void syncAll(MinecraftServer server, ServerPlayer player) {
        ParadiseDimensionSavedData savedData = ParadiseDimensionSavedData.getOrCreate(server.overworld());

        Map<ResourceLocation, ParadiseDimensionSettings> dimensions = new LinkedHashMap<>();

        savedData.getDimensions().forEach((id, data) -> dimensions.put(id, data.settings()));

        PacketDistributor.sendToPlayer(player, new ModPackets.SyncParadiseDimensionsPayload(dimensions));
    }

    public static void broadcastFullSync(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            syncAll(server, player);
        }
    }

    public static void broadcastUpdate(MinecraftServer server, ResourceLocation id) {
        ParadiseDimensionSavedData savedData = ParadiseDimensionSavedData.getOrCreate(server.overworld());

        ParadiseDimensionData data = savedData.getDimension(id);

        if (data == null) {
            return;
        }

        var payload = new ModPackets.UpdateParadiseDimensionPayload(id, data.settings());

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    public static void broadcastRemoval(MinecraftServer server, ResourceLocation id) {
        var payload = new ModPackets.RemoveParadiseDimensionPayload(id);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    // Deferred dimension synchronization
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
