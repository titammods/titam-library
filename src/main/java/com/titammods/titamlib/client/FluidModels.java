package com.titammods.titamlib.client;

import com.titammods.titamlib.fluid.FluidSet;
import com.titammods.titamlib.fluid.HotFluidType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.FluidType;

public class FluidModels {

    public record Unbaked(ResourceLocation still, ResourceLocation flowing, boolean tinted) {

        public IClientFluidTypeExtensions bake(FluidType type) {
            int tint = tinted && type instanceof HotFluidType hot ? hot.tintColor : -1;
            return new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return still;
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return flowing;
                }

                @Override
                public int getTintColor() {
                    return tint;
                }
            };
        }
    }

    private FluidModels() {}

    public static Unbaked model(ResourceLocation still, ResourceLocation flowing) {
        return new Unbaked(still, flowing, false);
    }

    public static Unbaked tinted(ResourceLocation still, ResourceLocation flowing) {
        return new Unbaked(still, flowing, true);
    }

    public static void register(RegisterClientExtensionsEvent event, Unbaked model, FluidSet set) {
        FluidType type = set.type.get();
        event.registerFluidType(model.bake(type), type);
    }

    public static void register(RegisterClientExtensionsEvent event, FluidSet set, ResourceLocation base) {
        register(event, model(base.withSuffix("/still"), base.withSuffix("/flowing")), set);
    }
}
