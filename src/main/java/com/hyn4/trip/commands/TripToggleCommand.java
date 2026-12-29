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

public class TripToggleCommand extends AbstractPlayerCommand {

    public TripToggleCommand() {
        super("toggle", "Liga ou desliga tropeços aleatórios para você.");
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
        boolean enabled = !trip.isPersonalEnabled();
        trip.setPersonalEnabled(enabled);
        playerRef.sendMessage(Message.raw(enabled
                ? "[Trip] Tropeços aleatórios ATIVADOS para você."
                : "[Trip] Tropeços aleatórios DESATIVADOS para você."));
    }
}
