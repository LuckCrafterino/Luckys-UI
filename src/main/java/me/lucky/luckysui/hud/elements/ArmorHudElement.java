package me.lucky.luckysui.hud.elements;

import me.lucky.luckysui.hud.LuckysHudElement;
import me.lucky.luckysui.util.ColorUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class ArmorHudElement extends LuckysHudElement {
	private static final EquipmentSlot[] SLOTS = {
			EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
	};
	private static final ItemStack[] PREVIEW = {
			new ItemStack(Items.NETHERITE_HELMET), new ItemStack(Items.NETHERITE_CHESTPLATE),
			new ItemStack(Items.NETHERITE_LEGGINGS), new ItemStack(Items.NETHERITE_BOOTS)
	};

	public ArmorHudElement() {
		super("armor", "Armor HUD", true, 0.24f, 0.885f);
	}

	private ItemStack stack(MinecraftClient mc, int i) {
		if (mc.player == null) {
			return PREVIEW[i];
		}
		return mc.player.getEquippedStack(SLOTS[i]);
	}

	@Override
	public int width(MinecraftClient mc) {
		return 4 * 18 - 2;
	}

	@Override
	public int height(MinecraftClient mc) {
		return 27;
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		bg(ctx, mc);
		for (int i = 0; i < 4; i++) {
			int x = i * 18;
			ItemStack stack = stack(mc, i);
			if (stack.isEmpty()) {
				ctx.fill(x, 0, x + 16, 16, 0x30FFFFFF);
				text(ctx, mc, "-", x + 6, 4, DIM);
				continue;
			}
			ctx.drawItem(stack, x, 0);
			ctx.drawStackOverlay(mc.textRenderer, stack, x, 0);
			if (stack.isDamageable()) {
				float ratio = 1.0f - (float) stack.getDamage() / stack.getMaxDamage();
				int pct = Math.round(ratio * 100);
				String s = Integer.toString(pct);
				int color = ColorUtil.lerp(0xFFFF5555, 0xFF7CFC8F, ratio);
				text(ctx, mc, s, x + 8 - textW(mc, s) / 2, 18, color);
			}
		}
	}
}
