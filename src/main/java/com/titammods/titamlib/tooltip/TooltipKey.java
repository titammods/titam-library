package com.titammods.titamlib.tooltip;

import com.titammods.titamlib.client.ClientKeys;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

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
        if (FMLEnvironment.dist != Dist.CLIENT) return false;
        return this == SHIFT ? ClientKeys.shift() : ClientKeys.ctrl();
    }

    public Component keyName() {
        return Component.translatable(nameKey).withStyle(color, ChatFormatting.ITALIC);
    }

    public Component hint(String translationKey) {
        return Component.translatable(translationKey, keyName());
    }
}
