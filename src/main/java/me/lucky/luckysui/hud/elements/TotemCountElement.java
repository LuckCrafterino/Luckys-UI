package me.lucky.luckysui.hud.elements;

import me.lucky.luckysui.hud.LuckysHudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class TotemCountElement extends LuckysHudElement {
	private static final ItemStack TOTEM = new ItemStack(Items.TOTEM_OF_UNDYING);

	public TotemCountElement() {
		super("totems", "Totem Counter", true, 0.665f, 0.885f);
	}

	private int count(MinecraftClient mc) {
		if (mc.player == null) {
			return 7;
		}
		int count = 0;
		for (ItemStack stack : mc.player.getInventory().getMainStacks()) {
			if (stack.isOf(Items.TOTEM_OF_UNDYING)) {
				count += stack.getCount();
			}
		}
		if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
			count += mc.player.getOffHandStack().getCount();
		}
		return count;
	}

	@Override
	public int width(MinecraftClient mc) {
		return 16 + 3 + textW(mc, "x" + count(mc));
	}

	@Override
	public int height(MinecraftClient mc) {
		return 16;
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		bg(ctx, mc);
		ctx.drawItem(TOTEM, 0, 0);
		int count = count(mc);
		int color = count == 0 ? 0xFFFF6B6B : count <= 2 ? 0xFFFFD866 : accent();
		text(ctx, mc, "x" + count, 19, 4, color);
	}
}
