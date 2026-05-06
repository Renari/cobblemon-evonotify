package com.arimil.evonotify.client

import com.arimil.evonotify.Constants
import com.arimil.evonotify.client.gui.EvolutionNotificationScreen
import com.cobblemon.mod.common.api.pokemon.evolution.EvolutionDisplay
import com.cobblemon.mod.common.pokemon.Pokemon
import net.minecraft.client.Minecraft
import java.util.concurrent.ConcurrentLinkedQueue

object EvolutionNotificationHandler {

    private data class PendingNotification(val pokemon: Pokemon, val evolution: EvolutionDisplay)

    private val notificationQueue = ConcurrentLinkedQueue<PendingNotification>()

    // Tracks a delayed evolution action: after sending out, wait some ticks then accept
    private var pendingEvolve: PendingEvolveAction? = null

    data class PendingEvolveAction(
        val pokemon: Pokemon,
        val evolution: EvolutionDisplay,
        var ticksRemaining: Int
    )

    fun queueNotification(pokemon: Pokemon, evolution: EvolutionDisplay) {
        Constants.LOG.info("Evolution available for {} -> {}", pokemon.getDisplayName().string, evolution.species.name)
        notificationQueue.add(PendingNotification(pokemon, evolution))
    }

    fun onClientTick(client: Minecraft) {
        // Handle pending evolve action (send-out delay)
        pendingEvolve?.let { action ->
            action.ticksRemaining--
            if (action.ticksRemaining <= 0) {
                action.pokemon.evolutionProxy.client().start(action.evolution)
                Constants.LOG.info("Evolution triggered for {}", action.pokemon.getDisplayName().string)
                pendingEvolve = null
            }
        }

        // Show next notification if no screen is open
        if (client.screen == null && pendingEvolve == null) {
            val notification = notificationQueue.poll() ?: return
            client.setScreen(EvolutionNotificationScreen(notification.pokemon, notification.evolution))
        }
    }

    fun schedulePendingEvolve(pokemon: Pokemon, evolution: EvolutionDisplay, delayTicks: Int) {
        pendingEvolve = PendingEvolveAction(pokemon, evolution, delayTicks)
    }
}
