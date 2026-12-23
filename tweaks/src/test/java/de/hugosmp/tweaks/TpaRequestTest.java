package de.hugosmp.tweaks;

import net.minecraft.SharedConstants;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class TpaRequestTest {
    private static final String ACCEPT = "/tpaccept Test_42 tpa";
    private static final String DENY = "/tpdeny Test_42 tpa";
    private static final String ACCEPT_HERE = "/tpaccept Test_42 tpahere";
    private static final String DENY_HERE = "/tpdeny Test_42 tpahere";

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static MutableComponent button(String label, ClickEvent action) {
        return Component.empty().withStyle(style -> style.withClickEvent(action))
                .append(Component.literal(label)).append(Component.literal(" - ").append("..."));
    }

    private static MutableComponent message(String header, String accept, String deny) {
        return Component.empty().append("[Hugo").append("SMP] ").append(header).append("\n")
                .append(button("+", new ClickEvent.RunCommand(accept))).append("\n")
                .append(button("-", new ClickEvent.RunCommand(deny)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Test_42 hat dir eine Teleportations-Anfrage gesendet!",
            "Test_42 sent you a teleport request!",
            "Test_42 ti ha inviato una richiesta di teletrasporto!",
            "… Test_42!",
            "【Test_42】…",
            "…من Test_42؟",
            "玩家Test_42发来了请求"
    })
    void readsInheritedActionsWithoutMatchingTranslations(String header) {
        var request = TpaRequest.parse(message(header, ACCEPT, DENY), false).orElseThrow();
        assertEquals("Test_42", request.player());
        assertEquals(TpaRequest.Type.TPA, request.type());
        assertEquals("tpaccept Test_42 tpa", request.acceptCommand());
        assertTrue(request.answeredBy("tpaccept Test_42 tpa"));
        assertTrue(request.answeredBy("tpdeny Test_42 tpa"));
        assertFalse(request.answeredBy("tpaccept Other tpa"));
        assertFalse(request.answeredBy("tpaccept Test_42 tpahere"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Test_42 vuole teletrasportarti da sé!", "… Test_42 ✦"})
    void keepsHereDirectionForAcceptanceAndManualReplies(String header) {
        var here = TpaRequest.parse(message(header, ACCEPT_HERE, DENY_HERE), false).orElseThrow();
        assertEquals(TpaRequest.Type.TPAHERE, here.type());
        assertEquals("tpaccept Test_42 tpahere", here.acceptCommand());
        assertTrue(here.answeredBy("tpaccept Test_42 tpahere"));
        assertTrue(here.answeredBy("tpdeny Test_42 tpahere"));
        assertFalse(here.answeredBy("tpaccept Test_42 tpa"));
        assertFalse(here.answeredBy("tpdeny Test_42 tpa"));
        assertFalse(here.answeredBy("tpaccept Other tpahere"));
    }

    @Test
    void rejectsMixedDirectionsAndUnknownTypes() {
        assertTrue(TpaRequest.parse(message("Test_42", ACCEPT_HERE, DENY), false).isEmpty());
        assertTrue(TpaRequest.parse(message("Test_42", ACCEPT, DENY_HERE), false).isEmpty());
        assertTrue(TpaRequest.parse(message("Test_42", ACCEPT_HERE, "/tpdeny Other tpahere"), false).isEmpty());
        assertTrue(TpaRequest.parse(message("Test_42", "/tpaccept Test_42 other", "/tpdeny Test_42 other"),
                false).isEmpty());
    }

    @Test
    void ignoresButtonOrderAndLabels() {
        var message = Component.literal("[HugoSMP] ✦ Test_42 ✦\n")
                .append(button("✗", new ClickEvent.RunCommand(DENY))).append("\n")
                .append(button("✓", new ClickEvent.RunCommand(ACCEPT)));
        assertEquals("Test_42", TpaRequest.parse(message, false).orElseThrow().player());
    }

    @Test
    void ignoresPlainTextAndUnrelatedMessages() {
        var request = message("Test_42", ACCEPT, DENY);
        assertTrue(TpaRequest.parse(request, true).isEmpty());
        assertTrue(TpaRequest.parse(Component.literal("[HugoSMP] Test_42\n" + ACCEPT + "\n" + DENY), false).isEmpty());
        assertTrue(TpaRequest.parse(Component.literal("Player: ").append(request), false).isEmpty());
        assertTrue(TpaRequest.parse(message("Test_421", ACCEPT, DENY), false).isEmpty());
        assertTrue(TpaRequest.parse(message("Other", ACCEPT, DENY), false).isEmpty());
    }

    @Test
    void rejectsMismatchedAmbiguousOrMissingActions() {
        assertTrue(TpaRequest.parse(message("Test_42", ACCEPT, "/tpdeny Other tpa"), false).isEmpty());
        assertTrue(TpaRequest.parse(message("Test_42", ACCEPT, ACCEPT), false).isEmpty());
        var extra = button("?", new ClickEvent.RunCommand("/tpaccept Other tpa"));
        assertTrue(TpaRequest.parse(message("Test_42", ACCEPT, DENY).append(extra), false).isEmpty());
        var suggest = Component.literal("[HugoSMP] Test_42\n")
                .append(button("+", new ClickEvent.SuggestCommand(ACCEPT)))
                .append(button("-", new ClickEvent.RunCommand(DENY)));
        assertTrue(TpaRequest.parse(suggest, false).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/tpaccept Test_42", "/tpaccept Test_42 tpa extra",
            "/tpaccept Test_42 tpa\n", "/tpaccept Other tpa", "/other Test_42 tpa"})
    void requiresExactAcceptCommand(String invalid) {
        assertTrue(TpaRequest.parse(message("Test_42", invalid, DENY), false).isEmpty());
    }
}
