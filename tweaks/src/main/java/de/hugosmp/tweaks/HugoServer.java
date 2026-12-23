package de.hugosmp.tweaks;

import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;

public final class HugoServer {
    private static final Pattern ADDRESS = Pattern.compile(
            "(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?[.])*hugosmp[.](?:net|de)[.]?(?::([0-9]{1,5}))?", Pattern.CASE_INSENSITIVE);
    // Client thread only. Rendering may check the same address for many entities per frame.
    private static String lastAddress;
    private static boolean lastMatch;

    private HugoServer() {}

    public static boolean active(Minecraft client) {
        var server = client.getCurrentServer();
        if (server == null || client.getConnection() == null || client.hasSingleplayerServer() || server.ip == null) return false;
        if (!server.ip.equals(lastAddress)) {
            lastMatch = matchesAddress(server.ip);
            lastAddress = server.ip;
        }
        return lastMatch;
    }

    static boolean matchesAddress(String address) {
        if (address == null || address.isBlank()) return false;
        var match = ADDRESS.matcher(address);
        return match.matches() && (match.group(1) == null || Integer.parseInt(match.group(1)) <= 65535);
    }
}
