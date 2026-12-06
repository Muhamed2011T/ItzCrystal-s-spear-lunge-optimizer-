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

    private static final boolean RETURN_TO_ORIGINAL = true;
    private static final int RETURN_DELAY_TICKS = 2;
    private static final boolean ONLY_WHILE_ATTACK_HELD = false;

    private static KeyMapping swapKey;
    private int originalSlot = -1;
    private int ticksUntilReturn = -1;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("spearswap", "main"));
        swapKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.spearswap.swap", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, category));

        ClientTickEvents.START_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft mc) {
        if (mc.player == null || mc.gameMode == null || mc.screen != null) {
            originalSlot = -1;
            ticksUntilReturn = -1;
            return;
        }
        Inventory inv = mc.player.getInventory();

        if (ticksUntilReturn >= 0) {
            if (ticksUntilReturn-- == 0 && originalSlot >= 0) {
                inv.setSelectedSlot(originalSlot);
                originalSlot = -1;
            }
        }

        while (swapKey.consumeClick()) {
            if (ONLY_WHILE_ATTACK_HELD && !mc.options.keyAttack.isDown()) continue;

            int spearSlot = findSpearSlot(inv);
            if (spearSlot < 0) continue;

            int current = inv.getSelectedSlot();
            if (current == spearSlot) continue;

            if (originalSlot < 0) originalSlot = current;
            inv.setSelectedSlot(spearSlot);
            ticksUntilReturn = RETURN_TO_ORIGINAL ? RETURN_DELAY_TICKS : -1;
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
