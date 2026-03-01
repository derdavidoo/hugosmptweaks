package de.derdavidoo.hugosmptweaks.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

public class ServerCheck {

    public static final String SERVER_IP = "hugosmp.net";

    public static boolean isHugoSMP() {
        ServerData server = Minecraft.getInstance().getCurrentServer();
        if (server == null) return false;
        if (server.ip == null) return false;

        return server.ip.toLowerCase().contains(SERVER_IP);
    }
}
