package com.titammods.titamlib.recipe;

import net.minecraft.world.item.crafting.RecipeType;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

public class RecipeSync {

    private static final List<Supplier<? extends RecipeType<?>>> TYPES = new CopyOnWriteArrayList<>();

    private RecipeSync() {}

    public static void register(Supplier<? extends RecipeType<?>> type) {
        TYPES.add(type);
    }

    public static List<Supplier<? extends RecipeType<?>>> types() {
        return List.copyOf(TYPES);
    }
}
