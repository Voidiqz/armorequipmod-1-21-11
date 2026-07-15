package com.example.armorequip.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public class ArmorEquipClient implements ClientModInitializer {

    private static KeyBinding equipKeyBinding;

    @Override
    public void onInitializeClient() {
        // In 1.21.1, the category is still a String
        equipKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.armorequip.equip",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.armorequip.general"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (equipKeyBinding.wasPressed()) {
                if (client.player != null && client.getNetworkHandler() != null) {
                    // We check the item in the main hand first for priority swapping
                    ItemStack handStack = client.player.getMainHandStack();
                    if (!handStack.isEmpty() && handStack.getItem() instanceof ArmorItem) {
                        sendEquipPacket(client);
                        continue;
                    }

                    // Otherwise, look through the inventory
                    for (int i = 0; i < client.player.getInventory().size(); i++) {
                        ItemStack stack = client.player.getInventory().getStack(i);
                        if (!stack.isEmpty() && stack.getItem() instanceof ArmorItem) {
                            sendEquipPacket(client);
                            break; 
                        }
                    }
                }
            }
        });
    }

    private void sendEquipPacket(net.minecraft.client.MinecraftClient client) {
        float yaw = client.player.getYaw();
        float pitch = client.player.getPitch();
        
        client.getNetworkHandler().sendPacket(new PlayerInteractItemC2SPacket(
            Hand.MAIN_HAND, 
            0, 
            yaw, 
            pitch
        ));
    }
}
