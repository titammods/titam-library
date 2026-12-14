package com.titammods.titamlib.client;

import net.minecraft.client.gui.screens.Screen;

public class ClientKeys {

    private ClientKeys() {}

    public static boolean shift() {
        return Screen.hasShiftDown();
    }

    public static boolean ctrl() {
        return Screen.hasControlDown();
    }
}
