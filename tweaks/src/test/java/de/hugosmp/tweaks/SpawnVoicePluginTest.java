package de.hugosmp.tweaks;

import de.maxhenkel.voicechat.api.VoicechatClientApi;
import de.maxhenkel.voicechat.api.events.ClientReceiveSoundEvent;
import de.maxhenkel.voicechat.api.events.Event;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SpawnVoicePluginTest {
    private final SpawnVoicePlugin plugin = new SpawnVoicePlugin();
    private final UUID speaker = UUID.randomUUID();
    private Consumer<ClientReceiveSoundEvent.EntitySound> receive;

    @BeforeEach
    void registerOnlyEntityAudio() {
        plugin.registerEvents(new EventRegistration() {
            @Override
            public <T extends Event> void registerEvent(Class<T> type, Consumer<T> handler, int priority) {
                assertEquals(ClientReceiveSoundEvent.EntitySound.class, type);
                assertNull(receive);
                receive = event -> handler.accept(type.cast(event));
            }
        });
        assertNotNull(receive);
    }

    @Test
    void silencesOnlyTheSpeakerAndPreservesFrameDuration() {
        var ids = new HashSet<>(Set.of(speaker));
        plugin.updateMuted(ids);
        ids.clear();
        var frame = new Frame(speaker, UUID.randomUUID());
        short[] original = frame.samples;
        receive.accept(frame);
        assertArrayEquals(new short[960], frame.samples);
        assertEquals(42, original[0]);
        var exception = new Frame(UUID.randomUUID(), speaker);
        receive.accept(exception);
        assertEquals(42, exception.samples[0]);
    }

    @Test
    void resumesAfterLeavingAndDoesNotModifyEndOfStream() {
        plugin.updateMuted(Set.of(speaker));
        var frame = new Frame(speaker, speaker);
        short[] end = new short[0];
        frame.samples = end;
        receive.accept(frame);
        assertSame(end, frame.samples);
        frame.samples = null;
        receive.accept(frame);
        assertNull(frame.samples);
        plugin.updateMuted(Set.of());
        var outside = new Frame(speaker, speaker);
        receive.accept(outside);
        assertEquals(42, outside.samples[0]);
    }

    private static final class Frame implements ClientReceiveSoundEvent.EntitySound {
        final UUID entity;
        final UUID channel;
        short[] samples = new short[960];

        Frame(UUID entity, UUID channel) {
            this.entity = entity;
            this.channel = channel;
            samples[0] = 42;
        }

        public UUID getEntityId() { return entity; }
        public UUID getId() { return channel; }
        public short[] getRawAudio() { return samples; }
        public void setRawAudio(short[] audio) { samples = audio; }
        public boolean isWhispering() { return false; }
        public float getDistance() { return 16; }
        public boolean isCancellable() { return false; }
        public boolean isCancelled() { return false; }
        public boolean cancel() { throw new AssertionError(); }
        public VoicechatClientApi getVoicechat() { throw new AssertionError(); }
    }
}
