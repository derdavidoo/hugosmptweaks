package de.hugosmp.tweaks;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.level.Level;

public final class SpawnVisibility {
    private SpawnVisibility() {}

    public static boolean shouldHide(RemotePlayer player) {
        var config = TweaksConfig.HANDLER.instance();
        return config.hideSpawnPlayers && HugoServer.active(Minecraft.getInstance()) && matches(player, config);
    }

    static boolean matches(RemotePlayer player, TweaksConfig config) {
        if (!player.level().dimension().equals(Level.OVERWORLD)
                || !inside(player.getX(), player.getZ())) return false;

        var team = player.getTeam();
        return hideProfile(player.getGameProfile().name(), player.getStringUUID(),
                team == null ? null : team.getName(), config.visibleSpawnPlayers);
    }

    static boolean inside(double x, double z) {
        return Math.abs(x - 4) <= 100 && Math.abs(z + 46) <= 100;
    }

    static boolean hideProfile(String name, String uuid, String team, List<String> exceptions) {
        // NPCs can be present before their scoreboard team is assigned. Tab visibility
        // and ping vary for real players, including dot-prefixed Bedrock profiles.
        if (name == null || name.isBlank() || name.indexOf('§') >= 0
                || uuid == null || uuid.endsWith("-0000-000000000000")
                || "npc".equalsIgnoreCase(team)) return false;

        for (String entry : exceptions) {
            if (entry == null) continue;
            String value = entry.strip();
            if (name.equalsIgnoreCase(value) || uuid.equalsIgnoreCase(value)) return false;
        }
        return true;
    }
}
