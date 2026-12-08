package com.titammods.titamlib.tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.awt.Color;
import java.text.DecimalFormat;

public class TooltipFormat {

    private static final DecimalFormat COMMA = new DecimalFormat("#,##0");
    private static final DecimalFormat DECIMAL = new DecimalFormat("#,##0.##");
    private static final int[] ROMAN_VALUES = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
    private static final String[] ROMAN_SYMBOLS = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};

    public static final int FULL_COLOR = ratioColor(1f, 1f);

    private TooltipFormat() {}

    public static MutableComponent number(float value) {
        return Component.literal(DECIMAL.format(value));
    }

    public static MutableComponent integer(long value) {
        return Component.literal(COMMA.format(value));
    }

    public static MutableComponent signed(float value) {
        return Component.literal((value >= 0f ? "+" : "") + DECIMAL.format(value));
    }

    public static MutableComponent percent(float multiplier) {
        int value = Math.round(multiplier * 100f);
        return Component.literal((value >= 0 ? "+" : "") + value + "%");
    }

    public static MutableComponent roman(int value) {
        if (value <= 0 || value >= 4000) return Component.literal(Integer.toString(value));
        StringBuilder numeral = new StringBuilder();
        int rest = value;
        for (int i = 0; i < ROMAN_VALUES.length; i++) {
            while (rest >= ROMAN_VALUES[i]) {
                numeral.append(ROMAN_SYMBOLS[i]);
                rest -= ROMAN_VALUES[i];
            }
        }
        return Component.literal(numeral.toString());
    }

    public static MutableComponent level(int value) {
        return Component.translatableWithFallback("enchantment.level." + value, roman(value).getString());
    }

    public static int ratioColor(float value, float max) {
        float ratio = max <= 0 ? 0f : value / max;
        float hue = Math.max(0.01f, Math.min(0.5f, ratio / 3f));
        return Color.HSBtoRGB(hue, 0.65f, 0.8f) & 0xFFFFFF;
    }

    public static Component labeled(MutableComponent label, MutableComponent value, int rgb) {
        return label.withStyle(ChatFormatting.GRAY).append(value.withStyle(s -> s.withColor(rgb)));
    }

    public static Component labeled(MutableComponent label, Component value) {
        return label.withStyle(ChatFormatting.GRAY).append(value);
    }

    public static Component fraction(MutableComponent label, int current, int max) {
        return label.withStyle(ChatFormatting.GRAY)
                .append(integer(current).withStyle(s -> s.withColor(ratioColor(current, max))))
                .append(Component.literal(" / ").withStyle(ChatFormatting.GRAY))
                .append(integer(max).withStyle(s -> s.withColor(FULL_COLOR)));
    }

    public static Component description(Component text) {
        return Component.literal("  ").append(text.copy().withStyle(ChatFormatting.DARK_GRAY));
    }
}
