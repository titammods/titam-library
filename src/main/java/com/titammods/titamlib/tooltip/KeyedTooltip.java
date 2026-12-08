package com.titammods.titamlib.tooltip;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class KeyedTooltip {

    private KeyedTooltip() {}

    public static List<Component> select(TooltipFlag flag, Supplier<List<Component>> shift,
                                         Supplier<List<Component>> ctrl, Supplier<List<Component>> normal) {
        if (TooltipKey.SHIFT.isDown(flag)) return shift.get();
        if (TooltipKey.CTRL.isDown(flag)) return ctrl.get();
        return normal.get();
    }

    @SafeVarargs
    public static List<Component> join(List<Component>... sections) {
        List<Component> out = new ArrayList<>();
        for (List<Component> section : sections) {
            if (section.isEmpty()) continue;
            if (!out.isEmpty()) out.add(Component.empty());
            out.addAll(section);
        }
        return out;
    }

    public static List<Component> hints(Component... hints) {
        List<Component> out = new ArrayList<>();
        out.add(Component.empty());
        out.addAll(List.of(hints));
        return out;
    }
}
