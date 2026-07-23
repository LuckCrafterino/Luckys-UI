package me.lucky.luckysui;

import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.config.LuckysConfig;
import me.lucky.luckysui.hud.HudManager;
import me.lucky.luckysui.mixin.SimpleOptionAccessor;
import me.lucky.luckysui.util.HotbarSync;
import me.lucky.luckysui.screen.HudEditScreen;
import me.lucky.luckysui.screen.LuckysConfigScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class LuckysUIClient implements ClientModInitializer {
	public static final long SESSION_START = System.currentTimeMillis();

	private static KeyBinding openMenuKey;
	private static KeyBinding editHudKey;

	private static boolean fullbrightActive = false;
	private static boolean gammaNormalized = false;
	private static double savedGamma = 1.0;

	@Override
	public void onInitializeClient() {
		ConfigManager.load();
		HudManager.init();

		KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(LuckysUI.MOD_ID, "main"));
		openMenuKey = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.luckysui.open_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
		editHudKey = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.luckysui.edit_hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			try {
				while (openMenuKey.wasPressed()) {
					client.setScreen(new LuckysConfigScreen(null));
				}
				while (editHudKey.wasPressed()) {
					client.setScreen(new HudEditScreen(null));
				}
				HotbarSync.resetTick();
				tickFullbright(client);
			} catch (Throwable t) {
				LuckysUI.warnOnce("client tick", t);
			}
		});

		// Instant crystal break: hide an attacked end crystal client-side right away
		// instead of waiting for the server's destroy packet. Pure rendering QoL —
		// the server still decides whether the crystal actually died.
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			try {
				LuckysConfig cfg = ConfigManager.get();
				if (world.isClient() && cfg.masterEnabled && cfg.instantCrystalBreak && entity instanceof EndCrystalEntity) {
					entity.discard();
				}
			} catch (Throwable t) {
				LuckysUI.warnOnce("instant crystal break", t);
			}
			return ActionResult.PASS;
		});

		// Re-arm the Hotbar Sync chat warning each time you join a server.
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> HotbarSync.resetJoin());

		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
			restoreGammaIfNeeded(client);
			ConfigManager.save();
		});

		LuckysUI.LOGGER.info("Lucky's UI initialized — good luck out there o7");
	}

	private static void tickFullbright(MinecraftClient client) {
		LuckysConfig cfg = ConfigManager.get();
		if (!gammaNormalized) {
			gammaNormalized = true;
			// If we crashed while fullbright was on, gamma may still be stuck sky-high
			// in options.txt. setValue clamps back into the vanilla range.
			if (!cfg.fullbright && client.options.getGamma().getValue() > 1.0) {
				client.options.getGamma().setValue(1.0);
			}
		}
		boolean want = cfg.masterEnabled && cfg.fullbright;
		if (want && !fullbrightActive) {
			savedGamma = client.options.getGamma().getValue();
			gammaAccessor(client).luckysui$setRawValue(15.0);
			fullbrightActive = true;
		} else if (!want && fullbrightActive) {
			restoreGammaIfNeeded(client);
		}
	}

	private static void restoreGammaIfNeeded(MinecraftClient client) {
		if (fullbrightActive) {
			gammaAccessor(client).luckysui$setRawValue(Math.min(savedGamma, 1.0));
			fullbrightActive = false;
		}
	}

	@SuppressWarnings("ConstantConditions")
	private static SimpleOptionAccessor gammaAccessor(MinecraftClient client) {
		return (SimpleOptionAccessor) (Object) client.options.getGamma();
	}
}
