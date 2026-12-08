package com.titammods.titamlib;

import net.minecraft.resources.Identifier;
import net.neoforged.fml.common.Mod;

@Mod(TitamLib.MOD_ID)
public class TitamLib {

    public static final String MOD_ID = "titamlib";

    public TitamLib() {}

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
