package com.hyn4.trip.commands;

import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;
import com.hyn4.trip.config.TripConfig;

import javax.annotation.Nonnull;
import java.util.function.Supplier;

public class TripCommand extends AbstractCommandCollection {

    public TripCommand(@Nonnull Supplier<TripConfig> configSupplier) {
        super("trip", "Comandos do mod Trip");
        addSubCommand(new TripNowCommand());
        addSubCommand(new TripToggleCommand());
        addSubCommand(new TripStatusCommand(configSupplier));
    }
}
