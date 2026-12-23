package de.hugosmp.tweaks;

import de.hugosmp.tweaks.shop.ShopItem;
import de.hugosmp.tweaks.shop.WheelEntry;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.ListOption;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumDropdownControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerFieldControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import java.util.ArrayList;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

public final class TweaksMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> YetAnotherConfigLib.create(TweaksConfig.HANDLER, (defaults, config, builder) ->
                builder.title(Component.literal("HugoSMP Tweaks"))
                        .category(ConfigCategory.createBuilder()
                                .name(Component.literal("TPA"))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("hugosmp_tweaks.tpa.notifications"))
                                        .binding(defaults.tpaNotifications, () -> config.tpaNotifications,
                                                value -> config.tpaNotifications = value)
                                        .controller(BooleanControllerBuilder::create)
                                        .build())
                                .build())
                        .category(priceCategory(defaults, config))
                        .category(spawnCategory(defaults, config))
                        .category(shopCategory(config))).generateScreen(parent);
    }

    private static ConfigCategory priceCategory(TweaksConfig defaults, TweaksConfig config) {
        return ConfigCategory.createBuilder().name(Component.translatable("hugosmp_tweaks.price.title"))
                .option(Option.<Boolean>createBuilder()
                        .name(Component.translatable("hugosmp_tweaks.price.enabled"))
                        .binding(defaults.pricePerItemEnabled, () -> config.pricePerItemEnabled,
                                value -> config.pricePerItemEnabled = value)
                        .controller(BooleanControllerBuilder::create).build())
                .option(Option.<Boolean>createBuilder()
                        .name(Component.translatable("hugosmp_tweaks.price.sale"))
                        .binding(defaults.ahPerItemEnabled, () -> config.ahPerItemEnabled,
                                value -> config.ahPerItemEnabled = value)
                        .controller(BooleanControllerBuilder::create).build())
                .option(Option.<Boolean>createBuilder()
                        .name(Component.translatable("hugosmp_tweaks.price.value"))
                        .binding(defaults.valuePerItemEnabled, () -> config.valuePerItemEnabled,
                                value -> config.valuePerItemEnabled = value)
                        .controller(BooleanControllerBuilder::create).build())
                .option(Option.<java.awt.Color>createBuilder()
                        .name(Component.translatable("hugosmp_tweaks.price.sale_color"))
                        .binding(new java.awt.Color(defaults.ahPerItemColor), () -> new java.awt.Color(config.ahPerItemColor),
                                value -> config.ahPerItemColor = value.getRGB())
                        .controller(dev.isxander.yacl3.api.controller.ColorControllerBuilder::create).build())
                .option(Option.<java.awt.Color>createBuilder()
                        .name(Component.translatable("hugosmp_tweaks.price.value_color"))
                        .binding(new java.awt.Color(defaults.valuePerItemColor), () -> new java.awt.Color(config.valuePerItemColor),
                                value -> config.valuePerItemColor = value.getRGB())
                        .controller(dev.isxander.yacl3.api.controller.ColorControllerBuilder::create).build())
                .build();
    }

    private static ConfigCategory shopCategory(TweaksConfig config) {
        var category = ConfigCategory.createBuilder().name(Component.translatable("hugosmp_tweaks.shop.title"));
        for (int i = 0; i < WheelEntry.SIZE; i++) {
            int index = i;
            category.group(OptionGroup.createBuilder()
                    .name(Component.translatable("hugosmp_tweaks.shop.slot", i + 1,
                            Component.translatable("hugosmp_tweaks.shop.direction." + i)))
                    .collapsed(false)
                    .option(Option.<ShopItem>createBuilder()
                            .name(Component.translatable("hugosmp_tweaks.shop.item"))
                            .description(OptionDescription.of(Component.translatable("hugosmp_tweaks.shop.help")))
                            .binding(ShopItem.EMPTY, () -> config.shopWheel[index].item(),
                                    value -> config.shopWheel[index] = new WheelEntry(value, config.shopWheel[index].quantity()))
                            .controller(option -> EnumDropdownControllerBuilder.create(option).formatValue(ShopItem::label))
                            .build())
                    .option(Option.<Integer>createBuilder()
                            .name(Component.translatable("hugosmp_tweaks.shop.quantity"))
                            .binding(1, () -> config.shopWheel[index].quantity(),
                                    value -> config.shopWheel[index] = new WheelEntry(config.shopWheel[index].item(), value))
                            .controller(option -> IntegerFieldControllerBuilder.create(option).range(1, WheelEntry.MAX_QUANTITY))
                            .build())
                    .build());
        }
        return category.build();
    }

    private static ConfigCategory spawnCategory(TweaksConfig defaults, TweaksConfig config) {
        return ConfigCategory.createBuilder()
                .name(Component.literal("Spawn"))
                .option(Option.<Boolean>createBuilder()
                        .name(Component.translatable("hugosmp_tweaks.spawn.hide"))
                        .description(OptionDescription.of(Component.translatable("hugosmp_tweaks.spawn.area")))
                        .binding(defaults.hideSpawnPlayers, () -> config.hideSpawnPlayers,
                                value -> config.hideSpawnPlayers = value)
                        .controller(BooleanControllerBuilder::create)
                        .build())
                .option(Option.<Boolean>createBuilder()
                        .name(Component.translatable("hugosmp_tweaks.spawn.voice"))
                        .description(OptionDescription.of(Component.translatable("hugosmp_tweaks.spawn.voice.help")))
                        .binding(defaults.muteSpawnVoice, () -> config.muteSpawnVoice,
                                value -> config.muteSpawnVoice = value)
                        .available(FabricLoader.getInstance().isModLoaded("voicechat"))
                        .controller(BooleanControllerBuilder::create)
                        .build())
                .group(ListOption.<String>createBuilder()
                        .name(Component.translatable("hugosmp_tweaks.spawn.exceptions"))
                        .description(OptionDescription.of(Component.translatable("hugosmp_tweaks.spawn.help")))
                        .binding(defaults.visibleSpawnPlayers, () -> config.visibleSpawnPlayers,
                                entries -> config.visibleSpawnPlayers = new ArrayList<>(entries))
                        .initial("")
                        .controller(StringControllerBuilder::create)
                        .minimumNumberOfEntries(0)
                        .collapsed(false)
                        .build())
                .build();
    }
}
