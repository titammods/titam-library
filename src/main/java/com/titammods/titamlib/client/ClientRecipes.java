package com.titammods.titamlib.client;

import com.titammods.titamlib.TitamLib;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;

@EventBusSubscriber(modid = TitamLib.MOD_ID, value = Dist.CLIENT)
public class ClientRecipes {

    private static volatile @Nullable RecipeMap recipes;

    private ClientRecipes() {}

    @SubscribeEvent
    public static void onRecipesReceived(RecipesReceivedEvent event) {
        recipes = event.getRecipeMap();
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        recipes = null;
    }

    public static @Nullable RecipeMap get() {
        return recipes;
    }

    public static boolean isReady() {
        return recipes != null;
    }

    public static <I extends RecipeInput, T extends Recipe<I>> Collection<RecipeHolder<T>> byType(RecipeType<T> type) {
        RecipeMap map = recipes;
        return map == null ? List.of() : map.byType(type);
    }
}
