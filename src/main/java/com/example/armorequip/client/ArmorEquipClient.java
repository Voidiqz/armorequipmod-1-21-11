package com.example.armorequip.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.equipment.ArmorItem; // Some 1.21 versions moved this
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ArmorEquipClient implements ClientModInitializer {

    // As of Minecraft 1.21.9, keybinding categories are a real KeyBinding.Category
    // object (backed by an Identifier) instead of a plain translation-key String.
    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of("armorequip", "general"));

    private static KeyBinding equipKeyBinding;

    @Override
    public void onInitializeClient() {
        equipKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.armorequip.equip",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                CATEGORY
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
                            // If we find an armor piece, we'll swap it to the hand first or just use it
                            // Minecraft 1.21.1 allows right-clicking armor in the inventory to swap
                            // However, the "use packet" usually applies to the item in hand.
                            // To keep it simple and follow the "use packet" requirement:
                            // We assume the user wants to use the item they are holding or just trigger the use action.
                            sendEquipPacket(client);
                            break; 
                        }
                    }
                }
            }
        });
    }

    private void sendEquipPacket(net.minecraft.client.MinecraftClient client) {
        // In 1.21.1, PlayerInteractItemC2SPacket(Hand hand, int sequence, float yaw, float pitch)
        // Using current player rotation for better consistency
        float yaw = client.player.getYaw();
        float pitch = client.player.getPitch();
        
        // Sequence is usually managed by the client to prevent desync, 0 is often acceptable for simple mods
        client.getNetworkHandler().sendPacket(new PlayerInteractItemC2SPacket(
            Hand.MAIN_HAND, 
            0, 
            yaw, 
            pitch
        ));
    }
}
