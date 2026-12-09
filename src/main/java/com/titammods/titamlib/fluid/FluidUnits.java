package com.titammods.titamlib.fluid;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class FluidUnits {

    public static final int NUGGET = 10;
    public static final int INGOT = 9 * NUGGET;
    public static final int BLOCK = 9 * INGOT;

    private FluidUnits() {}

    public static MutableComponent breakdown(int amount) {
        return breakdown(amount, NUGGET, INGOT, BLOCK);
    }

    public static MutableComponent breakdown(int amount, int nugget, int ingot, int block) {
        int blocks = amount / block;
        int ingots = amount % block / ingot;
        int nuggets = amount % ingot / nugget;
        int remainder = amount % nugget;
        MutableComponent result = Component.empty();
        appendUnit(result, blocks, "unit.titamlib.blocks");
        appendUnit(result, ingots, "unit.titamlib.ingots");
        appendUnit(result, nuggets, "unit.titamlib.nuggets");
        if (remainder > 0 || amount == 0) {
            if (!result.getSiblings().isEmpty()) result.append(" ");
            result.append(remainder + " mB");
        }
        return result;
    }

    private static void appendUnit(MutableComponent result, int count, String key) {
        if (count > 0) {
            if (!result.getSiblings().isEmpty()) result.append(" ");
            result.append(count + " ").append(Component.translatable(key));
        }
    }
}
