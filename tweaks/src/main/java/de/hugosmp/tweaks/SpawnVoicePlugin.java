package de.hugosmp.tweaks;

import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.ClientReceiveSoundEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;

// Loaded only by Simple Voice Chat via the optional "voicechat" entrypoint.
public final class SpawnVoicePlugin implements VoicechatPlugin {
    // Audio callbacks must not read live Minecraft entities or the mutable YACL list.
    private volatile Set<UUID> muted = Set.of();

    @Override
    public String getPluginId() {
        return "hugosmp_tweaks";
    }

    @Override
    public void initialize(VoicechatApi api) {
        ClientTickEvents.END_CLIENT_TICK.register(this::refresh);
        ClientPlayConnectionEvents.DISCONNECT.register((connection, client) -> muted = Set.of());
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(ClientReceiveSoundEvent.EntitySound.class, this::filter);
    }

    private void refresh(Minecraft client) {
        var config = TweaksConfig.HANDLER.instance();
        if (!config.muteSpawnVoice || client.level == null || client.player == null || client.getConnection() == null) {
            muted = Set.of();
            return;
        }
        var next = new HashSet<UUID>();
        for (var player : client.level.players()) {
            if (player instanceof RemotePlayer remote && !remote.isRemoved() && SpawnVisibility.matches(remote, config)) {
                next.add(remote.getUUID());
            }
        }
        updateMuted(next);
    }

    void updateMuted(Set<UUID> next) {
        if (!muted.equals(next)) muted = Set.copyOf(next);
    }

    private void filter(ClientReceiveSoundEvent.EntitySound event) {
        if (!muted.contains(event.getEntityId())) return;
        short[] samples = event.getRawAudio();
        // Preserve frame length and leave end-of-stream markers alone.
        if (samples != null && samples.length > 0) event.setRawAudio(new short[samples.length]);
    }
}
