package me.lucky.luckysui.util;

import me.lucky.luckysui.LuckysUI;
import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.config.LuckysConfig;
import me.lucky.luckysui.mixin.ClientPlayerInteractionManagerAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.text.Text;

/**
 * Hotbar Sync — sends the selected-slot packet the instant you switch slots instead of
 * waiting for vanilla's once-per-tick {@code syncSelectedSlot()}. This shaves up to ~50ms
 * off how soon the server knows what you're holding (helps ghost totems + attribute swaps).
 *
 * <p><b>This is a competitive advantage that breaks the vanilla protocol timing.</b> It is
 * allowed on some communities (e.g. MCTiers) and BANNED on many servers. It ships OFF by
 * default and warns you in chat the first time it fires on a server.
 */
public final class HotbarSync {
	private static boolean sentThisTick = false;
	private static boolean warnedThisJoin = false;

	private HotbarSync() {
	}

	/** Called once per client tick to re-arm the per-tick rate limit. */
	public static void resetTick() {
		sentThisTick = false;
	}

	/** Called on server join so the chat warning shows once per server. */
	public static void resetJoin() {
		warnedThisJoin = false;
	}

	/** Called right after the local player's selected slot changes. */
	public static void onSlotChanged() {
		try {
			LuckysConfig cfg = ConfigManager.get();
			if (!cfg.masterEnabled || !cfg.hotbarSync) {
				return;
			}
			MinecraftClient mc = MinecraftClient.getInstance();
			if (mc.player == null || mc.getNetworkHandler() == null || mc.interactionManager == null) {
				return;
			}
			if (!cfg.hotbarSyncMultiPerTick && sentThisTick) {
				return;
			}
			int slot = mc.player.getInventory().getSelectedSlot();
			ClientPlayerInteractionManagerAccessor acc = (ClientPlayerInteractionManagerAccessor) mc.interactionManager;
			if (slot == acc.luckysui$getLastSelectedSlot()) {
				return;
			}
			mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(slot));
			acc.luckysui$setLastSelectedSlot(slot);
			sentThisTick = true;
			warnOnce(mc);
		} catch (Throwable t) {
			LuckysUI.warnOnce("hotbar sync", t);
		}
	}

	private static void warnOnce(MinecraftClient mc) {
		if (!warnedThisJoin && mc.getCurrentServerEntry() != null && mc.inGameHud != null) {
			warnedThisJoin = true;
			mc.inGameHud.getChatHud().addMessage(Text.literal(
					"§6[Lucky's UI] §eHotbar Sync is ON — it's disallowed on many servers. "
							+ "Make sure this server permits it, or turn it off (Right Shift → Render)."));
		}
	}
}
