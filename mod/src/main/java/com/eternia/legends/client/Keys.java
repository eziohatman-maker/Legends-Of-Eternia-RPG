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

    static final KeyMapping SPELL_ONE = new KeyMapping("key.eternia.spell_one", GLFW.GLFW_KEY_Z, "key.categories.eternia");
    static final KeyMapping SPELL_TWO = new KeyMapping("key.eternia.spell_two", GLFW.GLFW_KEY_X, "key.categories.eternia");
    static final KeyMapping SPELL_THREE = new KeyMapping("key.eternia.spell_three", GLFW.GLFW_KEY_C, "key.categories.eternia");
    static final KeyMapping NEXT_ELEMENT = new KeyMapping("key.eternia.next_element", GLFW.GLFW_KEY_G, "key.categories.eternia");

    static String name(KeyMapping key) { return key.getTranslatedKeyMessage().getString(); }

    private static void send(String command) {
        var player = Minecraft.getInstance().player;
        if (player != null) player.connection.sendCommand(command);
    }

    private static void castSpell(int slot) {
        if (Minecraft.getInstance().getConnection() != null) Network.sendSpell(slot);
    }

    @Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registration {
        @SubscribeEvent
        public static void register(RegisterKeyMappingsEvent event) {
            event.register(ABILITY);
            event.register(MENU);
            event.register(SPELL_ONE);
            event.register(SPELL_TWO);
            event.register(SPELL_THREE);
            event.register(NEXT_ELEMENT);
        }
    }

    @Mod.EventBusSubscriber(modid = Eternia.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class Input {
        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            while (ABILITY.consumeClick()) Network.sendAbility();
            while (SPELL_ONE.consumeClick()) castSpell(0);
            while (SPELL_TWO.consumeClick()) castSpell(1);
            while (SPELL_THREE.consumeClick()) castSpell(2);
            while (NEXT_ELEMENT.consumeClick()) send("eternia ciclo elemento");
            while (MENU.consumeClick()) Minecraft.getInstance().setScreen(new EterniaScreen());
        }
    }

    private Keys() {}
}
