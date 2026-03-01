package de.derdavidoo.hugosmptweaks.config;

import de.derdavidoo.hugosmptweaks.HugoSMPTweaksClient;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.Color;

public class ConfigScreen {

    private static Color intToColor(int argb) {
        return new Color(argb, true);
    }

    private static int colorToInt(Color color) {
        return color.getRGB();
    }

    public static Screen create(Screen parent) {
        return YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("title.hugosmptweaks.config"))
                .save(() -> ConfigManager.save(HugoSMPTweaksClient.CONFIG_FILE))
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("category.hugosmptweaks.pricing"))
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("group.hugosmptweaks.pricing.ah"))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("option.hugosmptweaks.pricing.ah_per_item.name"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.translatable("option.hugosmptweaks.pricing.ah_per_item.desc1"))
                                                .text(Component.translatable("option.hugosmptweaks.pricing.ah_per_item.desc2"))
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
                                        .name(Component.translatable("option.hugosmptweaks.pricing.ah_color.name"))
                                        .binding(
                                                intToColor(0xFFFFAA00),
                                                () -> intToColor(ConfigManager.CONFIG.ahPerItemColor),
                                                v -> intToColor(ConfigManager.CONFIG.ahPerItemColor = colorToInt(v)))
                                        .controller(ColorControllerBuilder::create)
                                        .build())
                                .build()
                        )
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("group.hugosmptweaks.pricing.inv"))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("option.hugosmptweaks.pricing.value_per_item.name"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.translatable("option.hugosmptweaks.pricing.value_per_item.desc1"))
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
                                        .name(Component.translatable("option.hugosmptweaks.pricing.value_color.name"))
                                        .binding(
                                                intToColor(0xFF55FFFF),
                                                () -> intToColor(ConfigManager.CONFIG.valuePerItemColor),
                                                v -> intToColor(ConfigManager.CONFIG.valuePerItemColor = colorToInt(v)))
                                        .controller(ColorControllerBuilder::create)
                                        .build())
                                .build()
                        )
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.translatable("option.hugosmptweaks.pricing.enable.name"))
                                .description(OptionDescription.createBuilder()
                                        .text(Component.translatable("option.hugosmptweaks.pricing.enable.desc1"))
                                        .build())
                                .binding(
                                        true,
                                        () -> ConfigManager.CONFIG.pricePerItemEnabled,
                                        v -> ConfigManager.CONFIG.pricePerItemEnabled = v
                                )
                                .controller(BooleanControllerBuilder::create)
                                .build())
                        .build()
                )
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("category.hugosmptweaks.chatfilter"))
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("group.hugosmptweaks.chatfilter.settings"))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("option.hugosmptweaks.chat.public.name"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.translatable("option.hugosmptweaks.chat.public.desc1"))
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
                                        .name(Component.translatable("option.hugosmptweaks.chat.system.name"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.translatable("option.hugosmptweaks.chat.system.desc1"))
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
                                        .name(Component.translatable("option.hugosmptweaks.chat.msg.name"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.translatable("option.hugosmptweaks.chat.msg.desc1"))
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
                                        .name(Component.translatable("option.hugosmptweaks.chat.clan.name"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.translatable("option.hugosmptweaks.chat.clan.desc1"))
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
                                        .name(Component.translatable("option.hugosmptweaks.chat.friend.name"))
                                        .description(OptionDescription.createBuilder()
                                                .text(Component.translatable("option.hugosmptweaks.chat.friend.desc1"))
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
