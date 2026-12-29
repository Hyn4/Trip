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

import javax.annotation.Nonnull;
import java.util.Locale;

public class TripNowCommand extends AbstractPlayerCommand {

    public TripNowCommand() {
        super("now", "Força o jogador a tropeçar imediatamente.");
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
        if (trip.isTripped()) {
            playerRef.sendMessage(Message.raw(String.format(
                    Locale.ROOT,
                    "[Trip] Você já está caído (%.1fs restantes).",
                    trip.getRemainingTripTime()
            )));
            return;
        }
        trip.requestForcedTrip();
        playerRef.sendMessage(Message.raw("[Trip] Tropeço agendado para o próximo tick!"));
    }
}
