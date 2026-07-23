package me.lucky.luckysui.screen;

import me.lucky.luckysui.LuckysUI;
import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.config.LuckysConfig;
import me.lucky.luckysui.hud.HudManager;
import me.lucky.luckysui.hud.LuckysHudElement;
import me.lucky.luckysui.util.ColorUtil;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class HudEditScreen extends Screen {
	private final Screen parent;
	private LuckysHudElement dragging = null;
	private double dragOffsetX;
	private double dragOffsetY;
	private int lastMouseX;
	private int lastMouseY;

	public HudEditScreen(Screen parent) {
		super(Text.literal("Edit HUD Layout"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		HudManager.editing = true;
		addDrawableChild(ButtonWidget.builder(Text.literal("Reset All"), b -> {
			for (LuckysHudElement e : HudManager.ELEMENTS) {
				e.resetPosition();
			}
		}).dimensions(width / 2 - 154, height - 28, 100, 20).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("Settings"), b -> client.setScreen(new LuckysConfigScreen(parent)))
				.dimensions(width / 2 - 50, height - 28, 100, 20).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
				.dimensions(width / 2 + 54, height - 28, 100, 20).build());
	}

	@Override
	public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float deltaTicks) {
		// No blur / no heavy darkening — you need to see the game while placing HUD elements.
		if (client.world == null) {
			renderPanoramaBackground(ctx, deltaTicks);
		}
		ctx.fill(0, 0, width, height, 0x70000000);
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float deltaTicks) {
		lastMouseX = mouseX;
		lastMouseY = mouseY;

		HudManager.renderAll(ctx, client);

		LuckysHudElement hovered = elementAt(mouseX, mouseY);
		for (LuckysHudElement e : HudManager.ELEMENTS) {
			if (!e.enabled()) {
				continue;
			}
			try {
				LuckysConfig.ElementState st = e.state();
				int left = HudManager.anchorLeft(e, st, width, client);
				int top = Math.round(st.y * height);
				int w = HudManager.boxWidth(e, st, client);
				int h = HudManager.boxHeight(e, st, client);
				boolean active = e == hovered || e == dragging;
				ctx.drawStrokedRectangle(left - 3, top - 3, w + 6, h + 6, active ? ColorUtil.accent() : 0x55FFFFFF);
				if (active) {
					String tip = e.displayName + " · " + Math.round(st.scale * 100) + "% · " + alignShort(st.align);
					ctx.drawText(textRenderer, tip, left, top - 14, 0xFFFFFFFF, true);
				}
			} catch (Throwable t) {
				LuckysUI.warnOnce("hud edit overlay '" + e.id + "'", t);
			}
		}

		if (dragging != null) {
			LuckysConfig.ElementState st = dragging.state();
			int left = HudManager.anchorLeft(dragging, st, width, client);
			int top = Math.round(st.y * height);
			int cx = left + HudManager.boxWidth(dragging, st, client) / 2;
			int cy = top + HudManager.boxHeight(dragging, st, client) / 2;
			if (Math.abs(cx - width / 2) <= 1) {
				ctx.fill(width / 2, 0, width / 2 + 1, height, 0x99FF66CC);
			}
			if (Math.abs(cy - height / 2) <= 1) {
				ctx.fill(0, height / 2, width, height / 2 + 1, 0x99FF66CC);
			}
		}

		ctx.drawCenteredTextWithShadow(textRenderer,
				"Drag to move · Scroll to scale · R to reset hovered · Done to save",
				width / 2, 8, 0xFFE6E2EE);

		super.render(ctx, mouseX, mouseY, deltaTicks);
	}

	private static String alignShort(LuckysConfig.Align align) {
		return switch (align) {
			case LEFT -> "L";
			case CENTER -> "C";
			case RIGHT -> "R";
		};
	}

	private LuckysHudElement elementAt(double mx, double my) {
		for (int i = HudManager.ELEMENTS.size() - 1; i >= 0; i--) {
			LuckysHudElement e = HudManager.ELEMENTS.get(i);
			if (!e.enabled()) {
				continue;
			}
			try {
				LuckysConfig.ElementState st = e.state();
				int left = HudManager.anchorLeft(e, st, width, client);
				int top = Math.round(st.y * height);
				int w = HudManager.boxWidth(e, st, client);
				int h = HudManager.boxHeight(e, st, client);
				if (mx >= left - 3 && mx <= left + w + 3 && my >= top - 3 && my <= top + h + 3) {
					return e;
				}
			} catch (Throwable t) {
				LuckysUI.warnOnce("hud hit test '" + e.id + "'", t);
			}
		}
		return null;
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (super.mouseClicked(click, doubled)) {
			return true;
		}
		if (click.button() == 0) {
			LuckysHudElement e = elementAt(click.x(), click.y());
			if (e != null) {
				LuckysConfig.ElementState st = e.state();
				dragging = e;
				dragOffsetX = click.x() - HudManager.anchorLeft(e, st, width, client);
				dragOffsetY = click.y() - Math.round(st.y * height);
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseDragged(Click click, double offsetX, double offsetY) {
		if (dragging != null) {
			LuckysConfig.ElementState st = dragging.state();
			int w = HudManager.boxWidth(dragging, st, client);
			int h = HudManager.boxHeight(dragging, st, client);
			double nleft = click.x() - dragOffsetX;
			double ntop = click.y() - dragOffsetY;

			// center snap
			if (Math.abs(nleft + w / 2.0 - width / 2.0) < 5) {
				nleft = width / 2.0 - w / 2.0;
			}
			if (Math.abs(ntop + h / 2.0 - height / 2.0) < 5) {
				ntop = height / 2.0 - h / 2.0;
			}
			// edge snap
			if (Math.abs(nleft - 4) < 5) {
				nleft = 4;
			}
			if (Math.abs(ntop - 4) < 5) {
				ntop = 4;
			}
			if (Math.abs(nleft + w - (width - 4)) < 5) {
				nleft = width - 4 - w;
			}
			if (Math.abs(ntop + h - (height - 4)) < 5) {
				ntop = height - 4 - h;
			}

			nleft = MathHelper.clamp(nleft, 0, Math.max(0, width - w));
			ntop = MathHelper.clamp(ntop, 0, Math.max(0, height - h));
			st.x = HudManager.leftToX(dragging, st, (int) Math.round(nleft), width, client);
			st.y = (float) (ntop / height);
			return true;
		}
		return super.mouseDragged(click, offsetX, offsetY);
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = null;
		return super.mouseReleased(click);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		LuckysHudElement e = elementAt(mouseX, mouseY);
		if (e != null) {
			LuckysConfig.ElementState st = e.state();
			st.scale = (float) MathHelper.clamp(st.scale + verticalAmount * 0.1, 0.5, 3.0);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		if (input.getKeycode() == GLFW.GLFW_KEY_R) {
			LuckysHudElement e = elementAt(lastMouseX, lastMouseY);
			if (e != null) {
				e.resetPosition();
				return true;
			}
		}
		return super.keyPressed(input);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public void removed() {
		HudManager.editing = false;
		ConfigManager.save();
	}

	@Override
	public void close() {
		client.setScreen(parent);
	}
}
