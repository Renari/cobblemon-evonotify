package com.arimil.evonotify

import com.arimil.evonotify.client.EvolutionNotificationHandler
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents

class EvoNotifyFabric : ClientModInitializer {
    override fun onInitializeClient() {
        Constants.LOG.info("EvoNotify loaded on Fabric!")
        ClientTickEvents.END_CLIENT_TICK.register { client ->
            EvolutionNotificationHandler.onClientTick(client)
        }
    }
}
