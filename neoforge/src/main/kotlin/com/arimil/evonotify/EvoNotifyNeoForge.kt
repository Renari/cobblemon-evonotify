package com.arimil.evonotify

import com.arimil.evonotify.client.EvolutionNotificationHandler
import net.minecraft.client.Minecraft
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.common.NeoForge

@Mod(Constants.MOD_ID)
class EvoNotifyNeoForge {
    init {
        Constants.LOG.info("EvoNotify loaded on NeoForge!")
        NeoForge.EVENT_BUS.addListener(::onClientTick)
    }

    private fun onClientTick(event: ClientTickEvent.Post) {
        EvolutionNotificationHandler.onClientTick(Minecraft.getInstance())
    }
}
