package com.yelf42.paradise.network;

import com.yelf42.paradise.client.ParadiseClientDimensionData;

import com.yelf42.paradise.registry.ModPackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

public final class FabricClientDimensionNetworking {

    private FabricClientDimensionNetworking() {}

    public static void register() {
        // Initial synchronization
        ClientPlayNetworking.registerGlobalReceiver(
                ModPackets.SyncParadiseDimensionsPayload.ID,
                (payload, context) -> context.client().execute(() ->
                        ParadiseClientDimensionData.replace(payload.dimensions())
                )
        );

        // Individual dimension update
        ClientPlayNetworking.registerGlobalReceiver(
                ModPackets.UpdateParadiseDimensionPayload.ID,
                (payload, context) -> context.client().execute(() -> {
                            ParadiseClientDimensionData.update(
                                    payload.dimensionId(),
                                    payload.settings()
                            );

                            Minecraft client = context.client();
                            ClientLevel level = client.level;
                            if (level != null && level.dimension().location().equals(payload.dimensionId())) {
                                client.levelRenderer.allChanged();
                            }
                        }
                )
        );

        // Individual dimension removal
        ClientPlayNetworking.registerGlobalReceiver(
                ModPackets.RemoveParadiseDimensionPayload.ID,
                (payload, context) -> context.client().execute(() ->
                        ParadiseClientDimensionData.remove(payload.dimensionId())
                )
        );

        // Clear cached data when disconnecting from a server.
        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) ->
                        ParadiseClientDimensionData.clear()
        );
    }
}