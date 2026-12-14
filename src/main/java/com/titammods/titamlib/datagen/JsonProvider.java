package com.titammods.titamlib.datagen;

import com.google.gson.JsonElement;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public abstract class JsonProvider implements DataProvider {

    protected final PackOutput output;
    protected final String modId;
    private final String name;
    private final Map<String, PackOutput.PathProvider> paths = new HashMap<>();
    private final List<CompletableFuture<?>> futures = new ArrayList<>();
    private @Nullable CachedOutput cache;

    protected JsonProvider(PackOutput output, String modId, String name) {
        this.output = output;
        this.modId = modId;
        this.name = name;
    }

    protected abstract void gather();

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        this.cache = cache;
        futures.clear();
        gather();
        this.cache = null;
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    protected void save(PackOutput.Target target, String folder, ResourceLocation id, JsonElement json) {
        if (cache == null) throw new IllegalStateException("save called outside gather in " + name);
        PackOutput.PathProvider path = paths.computeIfAbsent(target.name() + "|" + folder,
                key -> output.createPathProvider(target, folder));
        futures.add(DataProvider.saveStable(cache, json, path.json(id)));
    }

    protected void data(String folder, ResourceLocation id, JsonElement json) {
        save(PackOutput.Target.DATA_PACK, folder, id, json);
    }

    protected void data(String folder, String path, JsonElement json) {
        data(folder, id(path), json);
    }

    protected void assets(String folder, ResourceLocation id, JsonElement json) {
        save(PackOutput.Target.RESOURCE_PACK, folder, id, json);
    }

    protected void assets(String folder, String path, JsonElement json) {
        assets(folder, id(path), json);
    }

    protected ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(modId, path);
    }

    protected String ref(String path) {
        return modId + ":" + path;
    }

    @Override
    public String getName() {
        return name;
    }
}
