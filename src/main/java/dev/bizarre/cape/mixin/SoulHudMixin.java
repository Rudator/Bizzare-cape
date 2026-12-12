package dev.bizarre.cape.mixin;

import com.kyanite.deeperdarker.content.items.SoulElytraItem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {SoulElytraItem.class},
   remap = false
)
public abstract class SoulHudMixin {
   @Inject(
      method = {"inventoryTick"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bizarreCape$hud(ItemStack stack, Level level, Entity entity, int slot, boolean selected, CallbackInfo ci) {
      if (level.isClientSide) {
         ci.cancel();
      }
   }
}
