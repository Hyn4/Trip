package com.hyn4.trip.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hyn4.trip.components.TripComponent;
import com.hyn4.trip.config.TripConfig;

import javax.annotation.Nonnull;
import java.util.Locale;
import java.util.function.Supplier;

public class TripStatusCommand extends AbstractPlayerCommand {

    private final Supplier<TripConfig> configSupplier;

    public TripStatusCommand(@Nonnull Supplier<TripConfig> configSupplier) {
        super("status", "Exibe o status atual do mod Trip e da sua sessão.");
        this.configSupplier = configSupplier;
    }

    @Override
    protected void execute(@Nonnull CommandContext commandContext,
                           @Nonnull Store<EntityStore> store,
                           @Nonnull Ref<EntityStore> ref,
                           @Nonnull PlayerRef playerRef,
                           @Nonnull World world) {
        TripComponent trip = store.getComponent(ref, TripComponent.getComponentType());
        if (trip == null) {
            playerRef.sendMessage(Message.raw("[Trip] Componente de tropeço não encontrado."));
            return;
        }
        TripConfig cfg = configSupplier.get();
        String msg = String.format(
                Locale.ROOT,
                """
                [Trip Status]
                  Global: %s | Pessoal: %s | Criativo desativado: %s
                  Caído: %s (%.2fs) | Cooldown: %.1fs
                  Última superfície: %s | Total de tropeços: %d
                  Config: %.2f%%/s | Duração: %.2fs | Dano ralado: %.1f | Parede: %.1f
                  Multiplicadores: Gelo x%.1f | Lama x%.1f | Neve x%.1f | Degrau x%.1f
                """,
                cfg.isEnabled() ? "ON" : "OFF",
                trip.isPersonalEnabled() ? "ON" : "OFF",
                cfg.isDisableInCreative() ? "SIM" : "NÃO",
                trip.isTripped() ? "SIM" : "NÃO",
                trip.getRemainingTripTime(),
                trip.getCooldownRemaining(),
                trip.getLastSurfaceId(),
                trip.getTotalTrips(),
                cfg.getBaseChancePerSecond() * 100.0,
                cfg.getTripDurationSeconds(),
                cfg.getScrapeDamage(),
                cfg.getWallImpactDamage(),
                cfg.getIceMultiplier(),
                cfg.getMudMultiplier(),
                cfg.getSnowMultiplier(),
                cfg.getStepDownMultiplier()
        );
        playerRef.sendMessage(Message.raw(msg));
    }
}
