package com.titammods.titamlib.client;

import com.titammods.titamlib.fluid.FluidSet;
import com.titammods.titamlib.fluid.HotFluidType;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;

public class FluidModels {

    private FluidModels() {}

    public static FluidModel.Unbaked model(Identifier still, Identifier flowing) {
        return new FluidModel.Unbaked(new Material(still), new Material(flowing), null, null);
    }

    public static FluidModel.Unbaked tinted(Identifier still, Identifier flowing) {
        return new FluidModel.Unbaked(new Material(still), new Material(flowing), null,
                fluid -> fluid.getFluidType() instanceof HotFluidType type ? type.tintColor : -1);
    }

    public static void register(RegisterFluidModelsEvent event, FluidModel.Unbaked model, FluidSet set) {
        event.register(model, set.source, set.flowing);
    }

    public static void register(RegisterFluidModelsEvent event, FluidSet set, Identifier base) {
        register(event, model(base.withSuffix("/still"), base.withSuffix("/flowing")), set);
    }
}
