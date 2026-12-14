package com.titammods.titamlib.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.titammods.titamlib.network.SyncedDataPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import javax.annotation.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

public class SyncedJsonManager<K, V> {

    private static final Logger LOGGER = LoggerFactory.getLogger(SyncedJsonManager.class);
    private static final String CONDITIONS_KEY = "neoforge:conditions";

    @FunctionalInterface
    public interface Collector<K, V, T> {
        void accept(Map<K, V> target, ResourceLocation fileId, T parsed);
    }

    private final ResourceLocation id;
    private final Runnable onReplace;
    private final String networkVersion;
    private final CustomPacketPayload.Type<SyncedDataPayload<K, V>> payloadType;
    private final StreamCodec<RegistryFriendlyByteBuf, SyncedDataPayload<K, V>> payloadCodec;
    private final Loader<?> loaderTemplate;

    private volatile Map<K, V> entries = Map.of();
    private volatile Map<K, Integer> fingerprints = Map.of();
    private volatile int fingerprint = 1;

    private <T> SyncedJsonManager(Builder<K, V, T> builder) {
        this.id = builder.id;
        this.onReplace = builder.onReplace;
        this.networkVersion = builder.networkVersion;
        this.payloadType = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "sync_" + id.getPath()));
        this.payloadCodec = SyncedDataPayload.codec(payloadType, builder.keyCodec, builder.valueCodec);
        this.loaderTemplate = new Loader<>(FileToIdConverter.json(builder.directory), builder.fileCodec, builder.collector, null);
    }

    public static <K, V, T> Builder<K, V, T> builder(ResourceLocation id, String directory, Codec<T> fileCodec,
                                                     StreamCodec<? super RegistryFriendlyByteBuf, K> keyCodec,
                                                     StreamCodec<? super RegistryFriendlyByteBuf, V> valueCodec) {
        return new Builder<>(id, directory, fileCodec, keyCodec, valueCodec);
    }

    public static <V> Builder<ResourceLocation, V, V> byFileId(ResourceLocation id, String directory, Codec<V> fileCodec,
                                                         StreamCodec<? super RegistryFriendlyByteBuf, V> valueCodec) {
        Builder<ResourceLocation, V, V> builder = new Builder<>(id, directory, fileCodec, ResourceLocation.STREAM_CODEC, valueCodec);
        builder.collector = (target, fileId, parsed) -> target.put(fileId, parsed);
        return builder;
    }

    public ResourceLocation id() {
        return id;
    }

    public @Nullable V get(K key) {
        return entries.get(key);
    }

    public Optional<V> find(K key) {
        return Optional.ofNullable(entries.get(key));
    }

    public V getOrDefault(K key, V fallback) {
        return entries.getOrDefault(key, fallback);
    }

    public Map<K, V> all() {
        return entries;
    }

    public int size() {
        return entries.size();
    }

    public int fingerprint() {
        return fingerprint;
    }

    public OptionalInt fingerprint(K key) {
        Integer value = fingerprints.get(key);
        return value == null ? OptionalInt.empty() : OptionalInt.of(value);
    }

    public void register(IEventBus modBus) {
        modBus.addListener(RegisterPayloadHandlersEvent.class, this::onRegisterPayloads);
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, this::onAddReloadListeners);
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, this::onDatapackSync);
    }

    private void replace(Map<K, V> source) {
        Map<K, Integer> hashes = new HashMap<>();
        int hash = 1;
        for (Map.Entry<K, V> entry : source.entrySet()) {
            int part = entry.getValue().toString().hashCode();
            hashes.put(entry.getKey(), part);
            hash = 31 * hash + entry.getKey().hashCode();
            hash = 31 * hash + part;
        }
        entries = Collections.unmodifiableMap(new LinkedHashMap<>(source));
        fingerprints = Map.copyOf(hashes);
        fingerprint = hash;
        onReplace.run();
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar(networkVersion).versioned(networkVersion)
                .playToClient(payloadType, payloadCodec, this::handleSync);
    }

    private void handleSync(SyncedDataPayload<K, V> payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            replace(payload.entries());
            LOGGER.info("[{}] {} received from the server: {}", id.getNamespace(), id.getPath(), payload.entries().size());
        });
    }

    private void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(loaderTemplate.withContext(event.getConditionContext()));
    }

    private void onDatapackSync(OnDatapackSyncEvent event) {
        SyncedDataPayload<K, V> payload = new SyncedDataPayload<>(payloadType, entries);
        if (event.getPlayer() != null) {
            PacketDistributor.sendToPlayer(event.getPlayer(), payload);
        } else {
            PacketDistributor.sendToAllPlayers(payload);
        }
    }

    private class Loader<T> implements ResourceManagerReloadListener {

        private final FileToIdConverter files;
        private final Codec<T> codec;
        private final Collector<K, V, T> collector;
        private final @Nullable ICondition.IContext context;

        private Loader(FileToIdConverter files, Codec<T> codec, Collector<K, V, T> collector, @Nullable ICondition.IContext context) {
            this.files = files;
            this.codec = codec;
            this.collector = collector;
            this.context = context;
        }

        private Loader<T> withContext(ICondition.IContext context) {
            return new Loader<>(files, codec, collector, context);
        }

        @Override
        public void onResourceManagerReload(ResourceManager manager) {
            Map<K, V> loaded = new LinkedHashMap<>();
            int ok = 0;
            int failed = 0;
            int skipped = 0;

            for (Map.Entry<ResourceLocation, Resource> entry : files.listMatchingResources(manager).entrySet()) {
                ResourceLocation file = entry.getKey();
                try (Reader reader = entry.getValue().openAsReader()) {
                    JsonElement json = JsonParser.parseReader(reader);
                    if (!conditionsMet(json)) {
                        skipped++;
                        continue;
                    }
                    T parsed = codec.parse(JsonOps.INSTANCE, json).getOrThrow(IllegalStateException::new);
                    collector.accept(loaded, files.fileToId(file), parsed);
                    ok++;
                } catch (Exception e) {
                    LOGGER.error("[{}] Could not load {} {}: {}", id.getNamespace(), id.getPath(), file, e.getMessage());
                    failed++;
                }
            }

            replace(loaded);
            LOGGER.info("[{}] {} loaded: {} OK, {} failed, {} skipped by condition", id.getNamespace(), id.getPath(), ok, failed, skipped);
        }

        private boolean conditionsMet(JsonElement json) {
            if (context == null || !json.isJsonObject() || !json.getAsJsonObject().has(CONDITIONS_KEY)) return true;
            List<ICondition> conditions = ICondition.LIST_CODEC.parse(JsonOps.INSTANCE, json.getAsJsonObject().get(CONDITIONS_KEY))
                    .getOrThrow(IllegalStateException::new);
            for (ICondition condition : conditions) {
                if (!condition.test(context)) return false;
            }
            return true;
        }

        @Override
        public String getName() {
            return id.toString();
        }
    }

    public static class Builder<K, V, T> {

        private final ResourceLocation id;
        private final String directory;
        private final Codec<T> fileCodec;
        private final StreamCodec<? super RegistryFriendlyByteBuf, K> keyCodec;
        private final StreamCodec<? super RegistryFriendlyByteBuf, V> valueCodec;
        private @Nullable Collector<K, V, T> collector;
        private Runnable onReplace = () -> {};
        private String networkVersion = "1";

        private Builder(ResourceLocation id, String directory, Codec<T> fileCodec,
                        StreamCodec<? super RegistryFriendlyByteBuf, K> keyCodec,
                        StreamCodec<? super RegistryFriendlyByteBuf, V> valueCodec) {
            this.id = id;
            this.directory = directory;
            this.fileCodec = fileCodec;
            this.keyCodec = keyCodec;
            this.valueCodec = valueCodec;
        }

        public Builder<K, V, T> collect(Collector<K, V, T> collector) {
            this.collector = collector;
            return this;
        }

        public Builder<K, V, T> onReplace(Runnable onReplace) {
            this.onReplace = onReplace;
            return this;
        }

        public Builder<K, V, T> networkVersion(String networkVersion) {
            this.networkVersion = networkVersion;
            return this;
        }

        public SyncedJsonManager<K, V> build() {
            if (collector == null) throw new IllegalStateException("No collector set for " + id);
            return new SyncedJsonManager<>(this);
        }
    }
}
