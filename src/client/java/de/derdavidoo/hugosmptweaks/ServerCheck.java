package de.derdavidoo.hugosmptweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

public class ServerCheck {

    public static final String SERVER_IP = "hugosmp.net";

    public static boolean isHugoSMP(){
        ServerData server = Minecraft.getInstance().getCurrentServer();
        if (server == null) return true; //TODO: nur debug bitte wieder auf false setzen!
        if (server.ip == null) return false;

        return server.ip.toLowerCase().contains(SERVER_IP);
    }
}
