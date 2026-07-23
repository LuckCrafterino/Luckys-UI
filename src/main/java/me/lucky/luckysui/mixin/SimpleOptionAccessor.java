package me.lucky.luckysui.mixin;

import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets us set gamma past the vanilla 0..1 clamp for the fullbright toggle. */
@Mixin(SimpleOption.class)
public interface SimpleOptionAccessor {
	@Accessor("value")
	void luckysui$setRawValue(Object value);

	@Accessor("value")
	Object luckysui$getRawValue();
}
