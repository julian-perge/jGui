package de.johni0702.minecraft.gui.versions.forge;

import de.johni0702.minecraft.gui.function.CharInput;
import de.johni0702.minecraft.gui.function.Click;
import de.johni0702.minecraft.gui.function.KeyInput;
import de.johni0702.minecraft.gui.versions.callbacks.KeyboardCallback;
import de.johni0702.minecraft.gui.versions.callbacks.MouseCallback;
import de.johni0702.minecraft.gui.versions.callbacks.RenderHudCallback;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Calls the HUD, keyboard and mouse callbacks from NeoForge events.
 * The Fabric mixins for these callbacks target vanilla lambdas, which NeoForge replaces or renames.
 */
public class EventsAdapter {
    public void register() {
        NeoForge.EVENT_BUS.register(this);
    }

    // The Fabric mixin also calls the callback directly before the debug overlay. That code does not run while the
    // HUD is hidden with F1, but NeoForge posts this event for a hidden layer too.
    @SubscribeEvent
    public void renderHud(RenderGuiLayerEvent.Pre event) {
        if (VanillaGuiLayers.DEBUG_OVERLAY.equals(event.getName()) && !Minecraft.getInstance().options.hideGui) {
            float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(true);
            RenderHudCallback.EVENT.invoker().renderHud(event.getGuiGraphics(), partialTicks);
        }
    }

    @SubscribeEvent
    public void keyPressed(ScreenEvent.KeyPressed.Pre event) {
        KeyInput input = new KeyInput(event.getKeyCode(), event.getScanCode(), event.getModifiers());
        if (KeyboardCallback.EVENT.invoker().keyPressed(input)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void keyReleased(ScreenEvent.KeyReleased.Pre event) {
        KeyInput input = new KeyInput(event.getKeyCode(), event.getScanCode(), event.getModifiers());
        if (KeyboardCallback.EVENT.invoker().keyReleased(input)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void charTyped(ScreenEvent.CharacterTyped.Pre event) {
        if (KeyboardCallback.EVENT.invoker().charTyped(new CharInput(event.getCodePoint(), event.getModifiers()))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void mouseDown(ScreenEvent.MouseButtonPressed.Pre event) {
        if (MouseCallback.EVENT.invoker().mouseDown(new Click(event.getMouseX(), event.getMouseY(), event.getButton()))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void mouseUp(ScreenEvent.MouseButtonReleased.Pre event) {
        if (MouseCallback.EVENT.invoker().mouseUp(new Click(event.getMouseX(), event.getMouseY(), event.getButton()))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void mouseDrag(ScreenEvent.MouseDragged.Pre event) {
        Click click = new Click(event.getMouseX(), event.getMouseY(), event.getMouseButton());
        if (MouseCallback.EVENT.invoker().mouseDrag(click, event.getDragX(), event.getDragY())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void mouseScroll(ScreenEvent.MouseScrolled.Pre event) {
        if (MouseCallback.EVENT.invoker().mouseScroll(event.getMouseX(), event.getMouseY(), event.getScrollDeltaX(), event.getScrollDeltaY())) {
            event.setCanceled(true);
        }
    }
}
