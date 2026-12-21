package com.theking.client;

import com.theking.client.config.ConfigManager;
import com.theking.client.gui.ClickGuiScreen;
import com.theking.client.module.Mod;
import com.theking.client.module.ModuleManager;
import com.theking.client.module.impl.PerformanceModule;
import com.theking.client.module.impl.ZoomModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class TheKingClient implements ClientModInitializer {
    private static final String CATEGORY = "key.categories.theking_client";
    private static KeyBinding guiKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.load();

        guiKey = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.theking_client.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));
        ZoomModule.KEY = KeyBindingHelper.registerKeyBinding(
            new KeyBinding("key.theking_client.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (guiKey.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new ClickGuiScreen());
            }
            for (Mod m : ModuleManager.all()) {
                if (m.isEnabled()) m.onTick(mc);
            }
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.options.hudHidden) return;
            for (Mod m : ModuleManager.all()) {
                if (m.isEnabled()) m.onHud(ctx, mc);
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            PerformanceModule.restore(); // para no guardar el limite de FPS temporal en options.txt
            ConfigManager.save();
        });
    }
}
