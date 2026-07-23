package me.lucky.luckysui.mixin;

import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets Hotbar Sync read/update the slot vanilla thinks it last sent, so front-running
 *  the packet doesn't cause a duplicate send on the next tick. */
@Mixin(ClientPlayerInteractionManager.class)
public interface ClientPlayerInteractionManagerAccessor {
	@Accessor("lastSelectedSlot")
	int luckysui$getLastSelectedSlot();

	@Accessor("lastSelectedSlot")
	void luckysui$setLastSelectedSlot(int slot);
}
