package com.portingdeadmods.power_armor.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.portingdeadmods.power_armor.PowerArmor;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.util.Lazy;

@EventBusSubscriber(modid = PowerArmor.MODID, value = Dist.CLIENT)
public final class PAKeybinds {
    public static final KeyMapping.Category POWER_ARMOR_CATEGORY = new KeyMapping.Category(PowerArmor.id("power_armor"));

    public static final Lazy<KeyMapping> CYCLE_ATTACK_TYPE_UP = keyBind("Cycle Attack Type Up", InputConstants.KEY_K);
    public static final Lazy<KeyMapping> CYCLE_ATTACK_TYPE_DOWN = keyBind("Cycle Attack Type Down", InputConstants.KEY_M);
    public static final Lazy<KeyMapping> LASER_ATTACK = mouseBind("Laser Attack", InputConstants.MOUSE_BUTTON_LEFT);

    public static Lazy<KeyMapping> keyBind(String name, int key) {
        return Lazy.of(() -> new KeyMapping(name, InputConstants.Type.KEYBOARD, key, POWER_ARMOR_CATEGORY));
    }

    public static Lazy<KeyMapping> mouseBind(String name, int button) {
        return Lazy.of(() -> new KeyMapping(name, InputConstants.Type.MOUSE, button, POWER_ARMOR_CATEGORY));
    }

    @SubscribeEvent
    public static void registerBindings(RegisterKeyMappingsEvent event) {
        event.register(CYCLE_ATTACK_TYPE_UP.get());
        event.register(CYCLE_ATTACK_TYPE_DOWN.get());
        event.register(LASER_ATTACK.get());
    }

}
