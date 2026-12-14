package com.titammods.titamlib;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.common.Mod;

@Mod(TitamLib.MOD_ID)
public class TitamLib {

    public static final String MOD_ID = "titamlib";

    public TitamLib() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
