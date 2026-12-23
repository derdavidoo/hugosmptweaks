package de.hugosmp.tweaks;

import de.hugosmp.tweaks.shop.WheelEntry;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

public final class TweaksConfig {
    static final ConfigClassHandler<TweaksConfig> HANDLER = ConfigClassHandler.createBuilder(TweaksConfig.class)
            .id(Identifier.fromNamespaceAndPath("hugosmp_tweaks", "config"))
            .serializer(handler -> GsonConfigSerializerBuilder.create(handler)
                    .setPath(configPath())
                    .build())
            .build();

    private static java.nio.file.Path configPath() {
        var dir = FabricLoader.getInstance().getConfigDir();
        var published = dir.resolve("hugosmptweaks.json");
        var preview = dir.resolve("hugosmp-tweaks.json");
        return java.nio.file.Files.exists(published) || !java.nio.file.Files.exists(preview) ? published : preview;
    }

    @SerialEntry public boolean pricePerItemEnabled = true;
    @SerialEntry public boolean ahPerItemEnabled = true;
    @SerialEntry public boolean valuePerItemEnabled = true;
    @SerialEntry public int ahPerItemColor = 0xFFFFAA00;
    @SerialEntry public int valuePerItemColor = 0xFF55FFFF;

    @SerialEntry
    public boolean tpaNotifications = true;

    @SerialEntry
    public boolean hideSpawnPlayers = true;

    @SerialEntry
    public boolean muteSpawnVoice = true;

    @SerialEntry
    public List<String> visibleSpawnPlayers = new ArrayList<>();

    @SerialEntry
    public WheelEntry[] shopWheel = WheelEntry.defaults();
}
