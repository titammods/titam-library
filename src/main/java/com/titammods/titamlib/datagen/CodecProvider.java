package com.titammods.titamlib.datagen;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.function.Supplier;

public class CodecProvider<T> extends JsonProvider {

    private final String folder;
    private final Codec<T> codec;
    private final Supplier<Map<Identifier, T>> entries;

    public CodecProvider(PackOutput output, String name, String folder, Codec<T> codec, Supplier<Map<Identifier, T>> entries) {
        super(output, "minecraft", name);
        this.folder = folder;
        this.codec = codec;
        this.entries = entries;
    }

    @Override
    protected void gather() {
        for (Map.Entry<Identifier, T> entry : entries.get().entrySet()) {
            JsonElement json = codec.encodeStart(JsonOps.INSTANCE, entry.getValue())
                    .getOrThrow(message -> new IllegalStateException(entry.getKey() + ": " + message));
            data(folder, entry.getKey(), json);
        }
    }
}
