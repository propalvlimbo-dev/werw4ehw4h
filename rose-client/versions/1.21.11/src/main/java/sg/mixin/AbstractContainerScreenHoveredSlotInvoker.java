package sg.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** 1.21.11 keeps hovered-slot lookup private (unlike the 26.2 API). */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenHoveredSlotInvoker {
   @Invoker("getHoveredSlot")
   Slot rose$getHoveredSlot(double x, double y);
}
