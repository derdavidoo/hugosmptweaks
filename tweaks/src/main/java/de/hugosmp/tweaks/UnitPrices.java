package de.hugosmp.tweaks;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

final class UnitPrices {
    private static final Pattern LINE = Pattern.compile("^(Preis|Wert|Price|Value):\\s*\\$\\s*([\\d.,]+)$");
    private static final Pattern AMOUNT = Pattern.compile("(?:\\d+|\\d{1,3}([.,])\\d{3}(?:\\1\\d{3})*)(?:[.,]\\d{1,2})?");

    static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            var config = TweaksConfig.HANDLER.instance();
            if (!config.pricePerItemEnabled || stack.getCount() < 2) return;
            var server = Minecraft.getInstance().getCurrentServer();
            if (server == null) return;
            String host = ServerAddress.parseString(server.ip).getHost().toLowerCase(Locale.ROOT);
            if (!host.equals("hugosmp.net") && !host.endsWith(".hugosmp.net")) return;
            for (int i = 1; i < lines.size(); i++) {
                var match = LINE.matcher(lines.get(i).getString().strip());
                if (!match.matches()) continue;
                boolean sale = match.group(1).equals("Preis") || match.group(1).equals("Price");
                if (!(sale ? config.ahPerItemEnabled : config.valuePerItemEnabled)) continue;
                String amount = perItem(match.group(2), stack.getCount());
                if (amount == null) continue;
                lines.add(++i, Component.translatable("hugosmp_tweaks.price.unit").withColor(sale ? 0xFFFFFF : 0xAAAAAA)
                        .append(Component.literal("$" + amount).withColor(sale ? config.ahPerItemColor : config.valuePerItemColor)));
            }
        });
    }

    static String perItem(String raw, int count) {
        var match = AMOUNT.matcher(raw);
        if (count < 2 || !match.matches()) return null;
        int separator = Math.max(raw.lastIndexOf('.'), raw.lastIndexOf(','));
        int decimals = separator < 0 ? 0 : raw.length() - separator - 1;
        if (decimals == 3) decimals = 0;
        if (decimals > 0 && match.group(1) != null && raw.charAt(separator) == match.group(1).charAt(0)) return null;
        var total = new BigDecimal(raw.replace(",", "").replace(".", "")).movePointLeft(decimals);
        return total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
}
