package me.lucky.luckysui.hud.elements;

import java.util.ArrayList;
import java.util.List;

import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.hud.LuckysHudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class ItemCounterElement extends LuckysHudElement {
	private static final Item[] TRACKED = {
			Items.END_CRYSTAL, Items.OBSIDIAN, Items.ENDER_PEARL,
			Items.ENCHANTED_GOLDEN_APPLE, Items.GOLDEN_APPLE, Items.EXPERIENCE_BOTTLE
	};
	private static final int[] PREVIEW_COUNTS = {64, 128, 16, 8, 12, 40};

	private record Row(ItemStack icon, int count) {
	}

	public ItemCounterElement() {
		super("items", "Item Counters", true, 0.86f, 0.30f);
	}

	private List<Row> rows(MinecraftClient mc) {
		List<Row> rows = new ArrayList<>();
		boolean hideZero = ConfigManager.get().hideZeroItemCounts;
		for (int i = 0; i < TRACKED.length; i++) {
			int count;
			if (mc.player == null) {
				count = PREVIEW_COUNTS[i];
			} else {
				count = 0;
				for (ItemStack stack : mc.player.getInventory().getMainStacks()) {
					if (stack.isOf(TRACKED[i])) {
						count += stack.getCount();
					}
				}
				if (mc.player.getOffHandStack().isOf(TRACKED[i])) {
					count += mc.player.getOffHandStack().getCount();
				}
			}
			if (count > 0 || !hideZero) {
				rows.add(new Row(new ItemStack(TRACKED[i]), count));
			}
		}
		return rows;
	}

	@Override
	public int width(MinecraftClient mc) {
		int w = 40;
		for (Row row : rows(mc)) {
			w = Math.max(w, 16 + 4 + textW(mc, Integer.toString(row.count())));
		}
		return w;
	}

	@Override
	public int height(MinecraftClient mc) {
		return Math.max(16, rows(mc).size() * 18 - 2);
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		List<Row> rows = rows(mc);
		if (rows.isEmpty()) {
			return;
		}
		bg(ctx, mc);
		int y = 0;
		for (Row row : rows) {
			ctx.drawItem(row.icon(), 0, y);
			text(ctx, mc, Integer.toString(row.count()), 20, y + 4, WHITE);
			y += 18;
		}
	}
}
