package com.titammods.titamlib.recipe;

import com.titammods.titamlib.TitamLib;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

@EventBusSubscriber(modid = TitamLib.MOD_ID)
public class RecipeSync {

    private static final List<Supplier<? extends RecipeType<?>>> TYPES = new CopyOnWriteArrayList<>();

    private RecipeSync() {}

    public static void register(Supplier<? extends RecipeType<?>> type) {
        TYPES.add(type);
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        for (Supplier<? extends RecipeType<?>> type : TYPES) event.sendRecipes(type.get());
    }
}
