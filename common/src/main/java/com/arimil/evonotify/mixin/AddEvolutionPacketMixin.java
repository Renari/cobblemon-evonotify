package com.arimil.evonotify.mixin;

import com.arimil.evonotify.client.EvolutionNotificationHandler;
import com.cobblemon.mod.common.api.pokemon.evolution.EvolutionDisplay;
import com.cobblemon.mod.common.net.messages.client.pokemon.update.evolution.AddEvolutionPacket;
import com.cobblemon.mod.common.pokemon.Pokemon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AddEvolutionPacket.class)
public abstract class AddEvolutionPacketMixin {

    @Inject(method = "set", at = @At("TAIL"), remap = false)
    private void evonotify$onEvolutionAdded(Pokemon pokemon, EvolutionDisplay value, CallbackInfo ci) {
        EvolutionNotificationHandler.INSTANCE.queueNotification(pokemon, value);
    }
}
