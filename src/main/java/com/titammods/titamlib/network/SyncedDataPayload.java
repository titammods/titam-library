package com.titammods.titamlib.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.LinkedHashMap;
import java.util.Map;

public record SyncedDataPayload<K, V>(CustomPacketPayload.Type<SyncedDataPayload<K, V>> type, Map<K, V> entries) implements CustomPacketPayload {

    public static <K, V> StreamCodec<RegistryFriendlyByteBuf, SyncedDataPayload<K, V>> codec(
            CustomPacketPayload.Type<SyncedDataPayload<K, V>> type,
            StreamCodec<? super RegistryFriendlyByteBuf, K> keyCodec,
            StreamCodec<? super RegistryFriendlyByteBuf, V> valueCodec) {
        StreamCodec<RegistryFriendlyByteBuf, Map<K, V>> mapCodec =
                ByteBufCodecs.<RegistryFriendlyByteBuf, K, V, Map<K, V>>map(LinkedHashMap::new, keyCodec, valueCodec);
        return mapCodec.map(map -> new SyncedDataPayload<>(type, map), SyncedDataPayload::entries);
    }
}
