package de.hugosmp.tweaks;

import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

record TpaRequest(String player, Type type) {
    enum Type {
        TPA, TPAHERE;

        String argument() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private static final String PREFIX = "[HugoSMP] ";
    private static final Pattern ACCEPT = Pattern.compile("/tpaccept ([A-Za-z0-9_]{1,16}) (tpa|tpahere)");

    static Optional<TpaRequest> parse(Component message, boolean overlay) {
        if (overlay) return Optional.empty();
        String text = message.getString();
        if (!text.startsWith(PREFIX)) return Optional.empty();
        int newline = text.indexOf('\n');
        if (newline < 0) return Optional.empty();

        // The clickable parent has empty text. Its children inherit the same event.
        Set<ClickEvent> actions = new HashSet<>();
        message.visitWithoutResult((style, part) -> {
            if (!part.isBlank() && style.getClickEvent() != null) actions.add(style.getClickEvent());
            return Optional.empty();
        }, Style.EMPTY);
        if (actions.size() != 2) return Optional.empty();

        for (ClickEvent action : actions) {
            if (!(action instanceof ClickEvent.RunCommand run)) continue;
            var match = ACCEPT.matcher(run.command());
            if (!match.matches()) continue;
            var request = new TpaRequest(match.group(1), Type.valueOf(match.group(2).toUpperCase(Locale.ROOT)));
            if (!actions.contains(new ClickEvent.RunCommand("/" + request.denyCommand()))) continue;

            // Match the name anywhere in the header, independent of translated word order.
            String header = text.substring(PREFIX.length(), newline);
            if (Pattern.compile("(?<![A-Za-z0-9_])" + request.player + "(?![A-Za-z0-9_])")
                    .matcher(header).find()) return Optional.of(request);
        }
        return Optional.empty();
    }

    // ClientPacketListener.sendCommand expects the command without a leading slash.
    String acceptCommand() {
        return "tpaccept " + player + " " + type.argument();
    }

    private String denyCommand() {
        return "tpdeny " + player + " " + type.argument();
    }

    boolean answeredBy(String command) {
        return command.equals(acceptCommand()) || command.equals(denyCommand());
    }
}
