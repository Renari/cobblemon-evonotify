package com.arimil.evonotify.client.gui

import com.arimil.evonotify.Constants
import com.arimil.evonotify.client.EvolutionNotificationHandler
import com.cobblemon.mod.common.api.pokemon.evolution.EvolutionDisplay
import com.cobblemon.mod.common.client.CobblemonClient
import com.cobblemon.mod.common.client.gui.drawProfilePokemon
import com.cobblemon.mod.common.client.render.models.blockbench.FloatingState
import com.cobblemon.mod.common.net.messages.server.SendOutPokemonPacket
import com.cobblemon.mod.common.pokemon.Pokemon
import com.cobblemon.mod.common.pokemon.activestate.ActivePokemonState
import com.cobblemon.mod.common.CobblemonNetwork
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import org.joml.Quaternionf

class EvolutionNotificationScreen(
    private val pokemon: Pokemon,
    private val evolution: EvolutionDisplay
) : Screen(Component.literal("Evolution")) {

    companion object {
        private const val DIALOG_WIDTH = 200
        private const val DIALOG_HEIGHT = 180
        private const val BUTTON_WIDTH = 80
        private const val BUTTON_HEIGHT = 20
        private const val SEND_OUT_DELAY_TICKS = 30
    }

    private val floatingState = FloatingState()
    private lateinit var evolveButton: Button
    private lateinit var cancelButton: Button

    override fun isPauseScreen(): Boolean = false

    override fun init() {
        super.init()

        val dialogX = (width - DIALOG_WIDTH) / 2
        val dialogY = (height - DIALOG_HEIGHT) / 2

        // Evolve button
        evolveButton = Button.builder(Component.literal("Evolve")) { onEvolveClicked() }
            .bounds(dialogX + 15, dialogY + DIALOG_HEIGHT - 30, BUTTON_WIDTH, BUTTON_HEIGHT)
            .build()
        addRenderableWidget(evolveButton)

        // Cancel button
        cancelButton = Button.builder(Component.literal("Cancel")) { onClose() }
            .bounds(dialogX + DIALOG_WIDTH - BUTTON_WIDTH - 15, dialogY + DIALOG_HEIGHT - 30, BUTTON_WIDTH, BUTTON_HEIGHT)
            .build()
        addRenderableWidget(cancelButton)
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.render(guiGraphics, mouseX, mouseY, partialTick)

        // Dark semi-transparent background
        guiGraphics.fill(0, 0, width, height, 0xAA000000.toInt())

        val dialogX = (width - DIALOG_WIDTH) / 2
        val dialogY = (height - DIALOG_HEIGHT) / 2

        // Dialog background
        guiGraphics.fill(dialogX, dialogY, dialogX + DIALOG_WIDTH, dialogY + DIALOG_HEIGHT, 0xFF1a1a2e.toInt())
        // Dialog border
        guiGraphics.fill(dialogX, dialogY, dialogX + DIALOG_WIDTH, dialogY + 1, 0xFF4a4a6a.toInt())
        guiGraphics.fill(dialogX, dialogY + DIALOG_HEIGHT - 1, dialogX + DIALOG_WIDTH, dialogY + DIALOG_HEIGHT, 0xFF4a4a6a.toInt())
        guiGraphics.fill(dialogX, dialogY, dialogX + 1, dialogY + DIALOG_HEIGHT, 0xFF4a4a6a.toInt())
        guiGraphics.fill(dialogX + DIALOG_WIDTH - 1, dialogY, dialogX + DIALOG_WIDTH, dialogY + DIALOG_HEIGHT, 0xFF4a4a6a.toInt())

        // Title text
        val titleText = Component.literal("What? ${pokemon.getDisplayName().string} is evolving!")
        val titleWidth = font.width(titleText)
        guiGraphics.drawString(font, titleText, (width - titleWidth) / 2, dialogY + 10, 0xFFFFFF)

        // Render the silhouette of the target Pokemon
        val poseStack = guiGraphics.pose()
        poseStack.pushPose()
        poseStack.translate(
            (width / 2).toDouble(),
            (dialogY + 25).toDouble(),
            0.0
        )
        poseStack.scale(2.5F, 2.5F, 1F)

        drawProfilePokemon(
            species = evolution.species.resourceIdentifier,
            matrixStack = poseStack,
            rotation = Quaternionf().rotationXYZ(
                Math.toRadians(13.0).toFloat(),
                Math.toRadians(35.0).toFloat(),
                0F
            ),
            state = floatingState,
            scale = 24F,
            partialTicks = partialTick,
            r = 0F, g = 0F, b = 0F, a = 1F
        )

        poseStack.popPose()

        // Re-render buttons so they remain above the dialog contents.
        evolveButton.render(guiGraphics, mouseX, mouseY, partialTick)
        cancelButton.render(guiGraphics, mouseX, mouseY, partialTick)
    }

    private fun onEvolveClicked() {
        onClose()

        val isAlreadyOut = pokemon.state is ActivePokemonState

        if (isAlreadyOut) {
            // Pokemon is already in the world, just start evolution
            pokemon.evolutionProxy.client().start(evolution)
            Constants.LOG.info("Evolution started for {} (already sent out)", pokemon.getDisplayName().string)
        } else {
            // Send out the Pokemon first, then evolve after a delay
            val party = CobblemonClient.storage.party
            val slot = party.getPosition(pokemon.uuid)

            if (slot >= 0) {
                CobblemonNetwork.sendToServer(SendOutPokemonPacket(slot))
                Constants.LOG.info("Sending out {} (slot {}) before evolution", pokemon.getDisplayName().string, slot)
                EvolutionNotificationHandler.schedulePendingEvolve(pokemon, evolution, SEND_OUT_DELAY_TICKS)
            } else {
                // Fallback: couldn't find in party, just evolve directly
                Constants.LOG.warn("Could not find {} in party, evolving directly", pokemon.getDisplayName().string)
                pokemon.evolutionProxy.client().start(evolution)
            }
        }
    }
}
