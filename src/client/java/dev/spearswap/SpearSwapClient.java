package dev.spearswap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class SpearSwapClient implements ClientModInitializer {

    private static KeyMapping swapKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("spearswap", "main"));
        swapKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.spearswap.swap", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, category));

        // Läuft am Anfang des Ticks, vor der Verarbeitung deiner Eingaben
        ClientTickEvents.START_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft mc) {
        if (mc.player == null || mc.gameMode == null || mc.screen != null) {
            return;
        }
        Inventory inv = mc.player.getInventory();

        // Ein Tastendruck = ein Slot-Wechsel. Kein Timer, kein Rückwechsel.
        while (swapKey.consumeClick()) {
            int spearSlot = findSpearSlot(inv);
            if (spearSlot >= 0 && inv.getSelectedSlot() != spearSlot) {
                inv.setSelectedSlot(spearSlot);
            }
        }
    }

    private static int findSpearSlot(Inventory inv) {
        for (int i = 0; i < 9; i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) continue;
            if (BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().endsWith("_spear")) return i;
        }
        return -1;
    }
}
