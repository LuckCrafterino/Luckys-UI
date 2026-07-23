package me.lucky.luckysui.hud;

import java.util.ArrayList;
import java.util.List;

import me.lucky.luckysui.LuckysUI;
import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.config.LuckysConfig;
import me.lucky.luckysui.hud.elements.ArmorHudElement;
import me.lucky.luckysui.hud.elements.ClockElement;
import me.lucky.luckysui.hud.elements.CoordsElement;
import me.lucky.luckysui.hud.elements.CpsElement;
import me.lucky.luckysui.hud.elements.DirectionElement;
import me.lucky.luckysui.hud.elements.FpsElement;
import me.lucky.luckysui.hud.elements.ItemCounterElement;
import me.lucky.luckysui.hud.elements.KeystrokesElement;
import me.lucky.luckysui.hud.elements.PingElement;
import me.lucky.luckysui.hud.elements.PopCounterElement;
import me.lucky.luckysui.hud.elements.PotionsElement;
import me.lucky.luckysui.hud.elements.SpeedElement;
import me.lucky.luckysui.hud.elements.TotemCountElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;

public final class HudManager {
	public static final List<LuckysHudElement> ELEMENTS = new ArrayList<>();

	/** Set by HudEditScreen so the normal HUD pass doesn't double-render. */
	public static boolean editing = false;

	private HudManager() {
	}

	public static void init() {
		ELEMENTS.add(new FpsElement());
		ELEMENTS.add(new PingElement());
		ELEMENTS.add(new CpsElement());
		ELEMENTS.add(new ClockElement());
		ELEMENTS.add(new CoordsElement());
		ELEMENTS.add(new DirectionElement());
		ELEMENTS.add(new SpeedElement());
		ELEMENTS.add(new KeystrokesElement());
		ELEMENTS.add(new ArmorHudElement());
		ELEMENTS.add(new TotemCountElement());
		ELEMENTS.add(new PopCounterElement());
		ELEMENTS.add(new PotionsElement());
		ELEMENTS.add(new ItemCounterElement());

		HudElementRegistry.addLast(Identifier.of(LuckysUI.MOD_ID, "hud"), (ctx, tickCounter) -> renderHudLayer(ctx));
	}

	private static void renderHudLayer(DrawContext ctx) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (editing || mc.player == null || mc.options.hudHidden || !ConfigManager.get().masterEnabled) {
			return;
		}
		renderAll(ctx, mc);
	}

	/** Renders every enabled element. Also used by the HUD edit screen. */
	public static void renderAll(DrawContext ctx, MinecraftClient mc) {
		int sw = ctx.getScaledWindowWidth();
		int sh = ctx.getScaledWindowHeight();
		for (LuckysHudElement e : ELEMENTS) {
			if (!e.enabled()) {
				continue;
			}
			LuckysConfig.ElementState st = e.state();
			Matrix3x2fStack m = ctx.getMatrices();
			m.pushMatrix();
			try {
				m.translate(anchorLeft(e, st, sw, mc), Math.round(st.y * sh));
				m.scale(st.scale, st.scale);
				e.render(ctx, mc);
			} catch (Throwable t) {
				// Crash armor: a broken element turns itself off instead of crashing the game.
				st.enabled = false;
				LuckysUI.LOGGER.error("HUD element '{}' errored and was auto-disabled — re-enable it in the menu. Please report this!", e.id, t);
			} finally {
				m.popMatrix();
			}
		}
	}

	/** Scaled pixel width of an element's box. */
	public static int boxWidth(LuckysHudElement e, LuckysConfig.ElementState st, MinecraftClient mc) {
		return Math.round(e.width(mc) * st.scale);
	}

	/** Scaled pixel height of an element's box. */
	public static int boxHeight(LuckysHudElement e, LuckysConfig.ElementState st, MinecraftClient mc) {
		return Math.round(e.height(mc) * st.scale);
	}

	/** Left pixel of an element's box, given its anchor. Single source of truth for
	 *  layout, so rendering, hit-testing and dragging all agree. */
	public static int anchorLeft(LuckysHudElement e, LuckysConfig.ElementState st, int sw, MinecraftClient mc) {
		int x = Math.round(st.x * sw);
		int w = boxWidth(e, st, mc);
		return switch (st.align) {
			case LEFT -> x;
			case CENTER -> x - w / 2;
			case RIGHT -> x - w;
		};
	}

	/** Inverse of {@link #anchorLeft}: given a desired left pixel, produce the stored x (0..1). */
	public static float leftToX(LuckysHudElement e, LuckysConfig.ElementState st, int leftPx, int sw, MinecraftClient mc) {
		int w = boxWidth(e, st, mc);
		int anchorX = switch (st.align) {
			case LEFT -> leftPx;
			case CENTER -> leftPx + w / 2;
			case RIGHT -> leftPx + w;
		};
		return sw <= 0 ? 0f : anchorX / (float) sw;
	}

	public static LuckysHudElement byId(String id) {
		for (LuckysHudElement e : ELEMENTS) {
			if (e.id.equals(id)) {
				return e;
			}
		}
		return null;
	}
}
