package com.hyn4.trip;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.util.Config;
import com.hyn4.trip.commands.TripCommand;
import com.hyn4.trip.components.TripComponent;
import com.hyn4.trip.config.TripConfig;
import com.hyn4.trip.systems.PlayerJoinSystem;
import com.hyn4.trip.systems.TripSystem;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;

public class TripMod extends JavaPlugin {

    private final Config<TripConfig> tripConfig;

    public TripMod(@Nonnull JavaPluginInit init) {
        super(init);
        // withConfig must be called before setup() (while PluginState == NONE).
        this.tripConfig = withConfig("config", TripConfig.CODEC);
    }

    @Override
    protected void setup() {
        var registry = getEntityStoreRegistry();

        var tripComponentType = registry.registerComponent(TripComponent.class, TripComponent::new);
        TripComponent.setComponentType(tripComponentType);

        registry.registerSystem(new PlayerJoinSystem());
        registry.registerSystem(new TripSystem(() -> tripConfig.get().sanitize()));

        getCommandRegistry().registerCommand(new TripCommand(() -> tripConfig.get().sanitize()));
    }

    @Override
    protected void start() {
        Path configPath = getDataDirectory().resolve("config.json");
        if (Files.notExists(configPath)) {
            try {
                Files.createDirectories(getDataDirectory());
                tripConfig.save().exceptionally(ex -> {
                    getLogger().at(Level.WARNING).withCause(ex).log("Failed to save default Trip config.json");
                    return null;
                });
            } catch (IOException ex) {
                getLogger().at(Level.WARNING).withCause(ex).log("Failed to create Trip data directory");
            }
        }
    }
}
