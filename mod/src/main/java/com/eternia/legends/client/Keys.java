package com.eternia.legends.client;

import com.eternia.legends.Eternia;
import com.eternia.legends.network.Network;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

public final class Keys {
    static final KeyMapping ABILITY = new KeyMapping("key.eternia.ability", GLFW.GLFW_KEY_R, "key.categories.eternia");

    static final KeyMapping MENU = new KeyMapping("key.eternia.menu", GLFW.GLFW_KEY_K, "key.categories.eternia");

    static final KeyMapping CAST = new KeyMapping("key.eternia.cast", GLFW.GLFW_KEY_V, "key.categories.eternia");

    static final KeyMapping NEXT_SPELL = new KeyMapping("key.eternia.next_spell", GLFW.GLFW_KEY_Z, "key.categories.eternia");
    static final KeyMapping NEXT_ELEMENT = new KeyMapping("key.eternia.next_element", GLFW.GLFW_KEY_G, "key.categories.eternia");

    static String name(KeyMapping key) { return key.getTranslatedKeyMessage().getString(); }

    private static void send(String command) {
        var player = Minecraft.getInstance().player;
        if (player != null) player.connection.sendCommand(command);
    }

    @Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registration {
        @SubscribeEvent
        public static void register(RegisterKeyMappingsEvent event) {
            event.register(ABILITY);
            event.register(MENU);
            event.register(CAST);
            event.register(NEXT_SPELL);
            event.register(NEXT_ELEMENT);
        }
    }

    @Mod.EventBusSubscriber(modid = Eternia.MODID, value = Dist.CLIENT)
    public static final class Input {
        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            while (ABILITY.consumeClick()) Network.sendAbility();
            while (NEXT_SPELL.consumeClick()) send("eternia ciclo hechizo");
            while (NEXT_ELEMENT.consumeClick()) send("eternia ciclo elemento");
            while (CAST.consumeClick()) {
                var player = Minecraft.getInstance().player;
                if (player != null) player.connection.sendCommand("eternia lanzar");
            }
            while (MENU.consumeClick()) Minecraft.getInstance().setScreen(new EterniaScreen());
        }
    }

    private Keys() {}
}
