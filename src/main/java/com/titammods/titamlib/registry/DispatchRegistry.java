package com.titammods.titamlib.registry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;
import java.util.function.Supplier;

public class DispatchRegistry<T> {

    private final ResourceKey<Registry<MapCodec<? extends T>>> key;
    private final DeferredRegister<MapCodec<? extends T>> register;
    private final Registry<MapCodec<? extends T>> registry;
    private final Codec<T> codec;

    private DispatchRegistry(ResourceLocation id, String modId, Function<? super T, ? extends MapCodec<? extends T>> type) {
        this.key = ResourceKey.createRegistryKey(id);
        this.register = DeferredRegister.create(key, modId);
        this.registry = register.makeRegistry(builder -> {});
        this.codec = registry.byNameCodec().dispatch(type, Function.identity());
    }

    public static <T> DispatchRegistry<T> create(ResourceLocation id, Function<? super T, ? extends MapCodec<? extends T>> type) {
        return new DispatchRegistry<>(id, id.getNamespace(), type);
    }

    public <C extends T> Supplier<MapCodec<C>> register(String name, Supplier<MapCodec<C>> codec) {
        return register.register(name, codec);
    }

    public ResourceKey<Registry<MapCodec<? extends T>>> key() {
        return key;
    }

    public DeferredRegister<MapCodec<? extends T>> deferred() {
        return register;
    }

    public Registry<MapCodec<? extends T>> registry() {
        return registry;
    }

    public Codec<T> codec() {
        return codec;
    }

    public void register(IEventBus modBus) {
        register.register(modBus);
    }
}
