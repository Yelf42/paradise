package com.yelf42.paradise.mixin;

import com.mojang.datafixers.DataFixer;
import com.yelf42.paradise.Paradise;
import com.yelf42.paradise.config.ParadiseServerHolder;
import com.yelf42.paradise.dimensions.*;
import com.yelf42.paradise.dimensions.settings.ParadiseDimensionPreset;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.WorldStem;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.server.level.progress.ChunkProgressListenerFactory;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.net.Proxy;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin implements DimensionProvider {

    @Unique
    private static final List<String> PLACES_ALL = List.of("island", "isle", "islet", "enclave", "haven", "paradise", "eden", "shelter", "sanctuary", "refuge", "retreat", "sanctum", "asylum", "enclave", "reserve", "temple", "oasis", "escape");
    @Unique
    private static final List<String> ADJECTIVES_DAY = List.of("perfect", "cozy", "wonderful", "idyllic", "beautiful", "dreamy", "warm", "brilliant", "protective", "shielding", "restful", "relaxing", "silly", "gorgeous", "serene", "joyous", "cheerful", "merry", "jubilant", "blessed");
    @Unique
    private static final List<String> ADJECTIVES_NIGHT = List.of("safe", "enduring", "gentle", "quiet", "quaint", "peaceful", "silent", "calm", "soft", "mellow", "still", "halcyon", "tranquil", "starry");
    @Unique
    private static final Map<Character, Character> LEET_MAP = Map.of('a', '4', 'b', '8', 'e', '3', 'g', '9', 'i', '1', 'o', '0', 's', '5', 't', '7');
    @Unique
    private DimensionRegistry paradise$dimensions;

    @Unique
    private static String paradise$generateRandomChars(String candidateChars, int length) {
        StringBuilder sb = new StringBuilder();
        Random random = new Random();

        for (int i = 0; i < length; i++) {
            sb.append(candidateChars.charAt(random.nextInt(candidateChars.length())));
        }

        return sb.toString();
    }

    @Unique
    private static String paradise$generateDimensionName(ParadiseDimensionPreset type) {
        StringBuilder sb = new StringBuilder();
        Random random = new Random();

        switch (type) {
            case DAY -> sb.append(ADJECTIVES_DAY.get(random.nextInt(ADJECTIVES_DAY.size())));
            case NIGHT -> sb.append(ADJECTIVES_NIGHT.get(random.nextInt(ADJECTIVES_NIGHT.size())));
            default ->
                    sb.append(paradise$generateRandomChars("abcdefghijklmnopqrstuvwxyz0123456789", random.nextInt(6, 12)));
        }

        sb.append('_');
        sb.append(PLACES_ALL.get(random.nextInt(PLACES_ALL.size())));

        for (int i = sb.length() - 1; i >= 0; i--) {
            if (random.nextBoolean()) continue;

            char c = sb.charAt(i);

            if (LEET_MAP.containsKey(c)) {
                sb.setCharAt(i, LEET_MAP.get(c));
            }
        }

        return sb.toString().toLowerCase();
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void paradise$initDynamicDimensions(Thread thread, LevelStorageSource.LevelStorageAccess levelStorageAccess, PackRepository packRepository, WorldStem worldStem, Proxy proxy, DataFixer dataFixer, Services services, ChunkProgressListenerFactory chunkProgressListenerFactory, CallbackInfo ci) {
        MinecraftServer server = (MinecraftServer) (Object) this;

        this.paradise$dimensions = new DimensionRegistry(server);
        ParadiseServerHolder.set(server);
    }

    @Inject(method = "stopServer", at = @At("RETURN"))
    private void paradise$clearCurrentServer(CallbackInfo ci) {
        ParadiseServerHolder.clear();
    }

    @Inject(method = "prepareLevels", at = @At("HEAD"))
    private void paradise$initializeSavedData(ChunkProgressListener chunkProgressListener, CallbackInfo ci) {
        MinecraftServer server = (MinecraftServer) (Object) this;
        DataServerLocations.getOrCreate(server.overworld());
        DownloaderLocations.getOrCreate(server.overworld());
        BunkerSavedData.get(server);
    }

    @Override
    public @NotNull DimensionRegistry paradise$registry() {
        return this.paradise$dimensions;
    }

    @Override
    public ResourceLocation paradise$createIfAbsent(ParadiseDimensionPreset type) {
        ResourceLocation id;

        do {
            id = Paradise.identifier(paradise$generateDimensionName(type));
        } while (this.paradise$dimensions.anyDimensionExists(id));

        if (type != ParadiseDimensionPreset.ERROR) {
            this.paradise$dimensions.createIfAbsent(id, type);
        }

        return id;
    }
}
