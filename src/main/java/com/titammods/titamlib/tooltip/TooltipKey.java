package com.titammods.titamlib.tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;

public enum TooltipKey {

    SHIFT("key.titamlib.shift", ChatFormatting.YELLOW),
    CTRL("key.titamlib.ctrl", ChatFormatting.AQUA);

    private final String nameKey;
    private final ChatFormatting color;

    TooltipKey(String nameKey, ChatFormatting color) {
        this.nameKey = nameKey;
        this.color = color;
    }

    public boolean isDown(TooltipFlag flag) {
        return this == SHIFT ? flag.hasShiftDown() : flag.hasControlDown();
    }

    public Component keyName() {
        return Component.translatable(nameKey).withStyle(color, ChatFormatting.ITALIC);
    }

    public Component hint(String translationKey) {
        return Component.translatable(translationKey, keyName());
    }
}
