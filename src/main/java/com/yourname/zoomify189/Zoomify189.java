package com.yourname.zoomify189;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "zoomify189", name = "Zoomify 1.8.9",
        version = "1.0", clientSideOnly = true)
public class Zoomify189 {

    private static final KeyBinding ZOOM_KEY =
            new KeyBinding("Zoom", Keyboard.KEY_C, "Zoomify 1.8.9");

    private final Minecraft mc = Minecraft.getMinecraft();

    private float currentZoom = 1.0F;
    private float targetZoom = 1.0F;
    private float scrollDivider = 4.0F;
    private float originalSensitivity = -1.0F;
    private long lastZoomTime = System.nanoTime();

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ClientRegistry.registerKeyBinding(ZOOM_KEY);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;

        boolean zooming = mc.thePlayer != null
                && mc.currentScreen == null
                && ZOOM_KEY.isKeyDown();

        if (zooming) {
            if (originalSensitivity < 0.0F) {
                originalSensitivity = mc.gameSettings.mouseSensitivity;
            }

            targetZoom = scrollDivider;
            updateSensitivity();
        } else {
            targetZoom = 1.0F;
            scrollDivider = 4.0F;

            if (originalSensitivity >= 0.0F) {
                mc.gameSettings.mouseSensitivity = originalSensitivity;
                originalSensitivity = -1.0F;
            }
        }
    }

    private void updateSensitivity() {
        if (originalSensitivity >= 0.0F) {
            float scale = 1.0F
                    + (currentZoom - 1.0F) * 0.6F;

            mc.gameSettings.mouseSensitivity =
                    originalSensitivity / Math.max(1.0F, scale);
        }
    }

    @SubscribeEvent
    public void onMouseScroll(MouseEvent event) {
        if (mc.thePlayer != null
                && mc.currentScreen == null
                && ZOOM_KEY.isKeyDown()
                && event.dwheel != 0) {

            event.setCanceled(true);

            if (event.dwheel > 0) {
                scrollDivider = MathHelper.clamp_float(
                        scrollDivider * 1.25F, 1.5F, 25.0F);
            } else {
                scrollDivider = MathHelper.clamp_float(
                        scrollDivider / 1.25F, 1.5F, 25.0F);
            }

            targetZoom = scrollDivider;
        }
    }

    @SubscribeEvent
    public void onFOVModify(
            EntityViewRenderEvent.FOVModifier event) {

        long now = System.nanoTime();
        float seconds = Math.min((now - lastZoomTime) / 1.0E9F, 0.05F);
        lastZoomTime = now;

        // Higher = smoother and slower, lower = faster
        float smoothness = 0.12F;

        currentZoom += (targetZoom - currentZoom)
                * (1.0F - (float) Math.exp(-seconds / smoothness));

        if (Math.abs(targetZoom - currentZoom) < 0.005F) {
            currentZoom = targetZoom;
        }

        if (currentZoom > 1.005F) {
            event.setFOV(event.getFOV() / currentZoom);
        }

        updateSensitivity();
    }
}
