package de.derdavidoo.hugosmptweaks;

import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.*;

public class ConfigScreen {

    private static Color intToColor(int argb){
        return new Color(argb, true);
    }

    private static int colorToInt(Color color){
        return color.getRGB();
    }

    public static Screen create(Screen parent) {
        return YetAnotherConfigLib.createBuilder()
                .title(Component.literal("HugoSMP Tweaks"))
                .save(() -> ConfigManager.save(HugoSMPTweaksClient.CONFIG_FILE))
                .category(ConfigCategory.createBuilder()
                        .name(Component.literal("Preise von Items"))
                        .group(OptionGroup.createBuilder()
                                .name(Component.literal("Stückpreis von Items im Auktionshaus"))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.literal("Preis pro Item im Auktionshaus"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.literal("Durch diese Option wird neben dem Preis des ganzen Stacks auch der Preis pro einzelnes Item im Auktionshaus angezeigt."))
                                                .text(Component.literal("Es wird ein einfacherer Preisvergleich ermöglicht."))

                                                .build()
                                        )
                                        .binding(
                                                true,
                                                () -> ConfigManager.CONFIG.ahPerItemEnabled,
                                                v -> ConfigManager.CONFIG.ahPerItemEnabled = v
                                        )
                                        .controller(BooleanControllerBuilder::create)
                                        .build())
                                .option(Option.<Color>createBuilder()
                                        .name(Component.literal("Farbe des Betrags"))
                                        .binding(
                                                intToColor(0xFFFFAA00),
                                                () -> intToColor(ConfigManager.CONFIG.ahPerItemColor),
                                                v -> intToColor(ConfigManager.CONFIG.ahPerItemColor = colorToInt(v)))
                                        .controller(ColorControllerBuilder::create)
                                        .build())
                                .build()
                        )
                        .group(OptionGroup.createBuilder()
                                .name(Component.literal("Stückpreis im Stack von Items im Inventar"))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.literal("Wert pro Item im Tooltip"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.literal("Durch das Aktivieren dieser Option wird neben dem Selling-Wert des aktuellen Stacks auch der Preis eines einzelnen Items angezeigt"))
                                                .build()
                                        )
                                        .binding(
                                                true,
                                                () -> ConfigManager.CONFIG.valuePerItemEnabled,
                                                v -> ConfigManager.CONFIG.valuePerItemEnabled = v
                                        )
                                        .controller(BooleanControllerBuilder::create)
                                        .build())

                                .option(Option.<Color>createBuilder()
                                        .name(Component.literal("Farbe des Betrags"))
                                        .binding(
                                                intToColor(0xFF55FFFF),
                                                () -> intToColor(ConfigManager.CONFIG.valuePerItemColor),
                                                v -> intToColor(ConfigManager.CONFIG.valuePerItemColor = colorToInt(v)))
                                        .controller(ColorControllerBuilder::create)
                                        .build())
                                .build()
                        )
                        .build()
                )
                .category(ConfigCategory.createBuilder()
                        .name(Component.literal("Chat Filter"))
                        .group(OptionGroup.createBuilder()
                                .name(Component.literal("Chat Filter Einstellungen"))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.literal("Public Chat"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.literal("Durch diese Option wird der öffentliche Chat auf HugoSMP versteckt / angezeigt."))
                                                .build()
                                        )
                                        .binding(
                                                true,
                                                () -> ConfigManager.CONFIG.publicChatEnabled,
                                                v -> ConfigManager.CONFIG.publicChatEnabled = v
                                        )
                                        .controller(BooleanControllerBuilder::create)
                                        .build())
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.literal("System messages"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.literal("Durch diese Option werden Systemnachrichten bezüglich homes, money, commands etc. versteckt / angezeigt. Betroffene Nachrichten tragen den Tag [HugoSMP]."))
                                                .build()
                                        )
                                        .binding(
                                                true,
                                                () -> ConfigManager.CONFIG.systemChatEnabled,
                                                v -> ConfigManager.CONFIG.systemChatEnabled = v
                                        )
                                        .controller(BooleanControllerBuilder::create)
                                        .build())
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.literal("MSG messages"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.literal("Durch diese Option werden Direktnachrichten versteckt / angezeigt. Betroffene Nachrichten tragen den Tag [Nachricht]."))
                                                .build()
                                        )
                                        .binding(
                                                true,
                                                () -> ConfigManager.CONFIG.msgChatEnabled,
                                                v -> ConfigManager.CONFIG.msgChatEnabled = v
                                        )
                                        .controller(BooleanControllerBuilder::create)
                                        .build())
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.literal("Clan messages"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.literal("Durch diese Option werden Nachrichten im Zusammenhang mit einem Clan versteckt / angezeigt. Betroffene Nachrichten tragen den Tag [Clan]."))
                                                .build()
                                        )
                                        .binding(
                                                true,
                                                () -> ConfigManager.CONFIG.clanChatEnabled,
                                                v -> ConfigManager.CONFIG.clanChatEnabled = v
                                        )
                                        .controller(BooleanControllerBuilder::create)
                                        .build())
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.literal("Friend messages"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.literal("Durch diese Option werden Nachrichten bezüglich des Friend-Systems versteckt / angezeigt. Betroffene Nachrichten tragen den Tag [Freunde]."))
                                                .build()
                                        )
                                        .binding(
                                                true,
                                                () -> ConfigManager.CONFIG.friendChatEnabled,
                                                v -> ConfigManager.CONFIG.friendChatEnabled = v
                                        )
                                        .controller(BooleanControllerBuilder::create)
                                        .build())
                                .build()

                        )
                        .build()
                )
                .build()
                .generateScreen(parent);
    }
}
