package dev.bizarre.cape.mixin;

import dev.bizarre.cape.CooldownClock;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ItemCooldowns.class})
public abstract class CooldownMixin implements CooldownClock {
   @Shadow
   private int tickCount;
   @Unique
   private final Map<Item, Integer> bizarreCape$endTimes = new HashMap<>();

   @Inject(
      method = {"addCooldown"},
      at = {@At("TAIL")}
   )
   private void bizarreCape$start(Item item, int duration, CallbackInfo ci) {
      this.bizarreCape$endTimes.put(item, this.tickCount + duration);
   }

   @Inject(
      method = {"removeCooldown"},
      at = {@At("TAIL")}
   )
   private void bizarreCape$remove(Item item, CallbackInfo ci) {
      this.bizarreCape$endTimes.remove(item);
   }

   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void bizarreCape$expire(CallbackInfo ci) {
      this.bizarreCape$endTimes.values().removeIf(end -> end <= this.tickCount);
   }

   @Override
   public int bizarreCape$remaining(Item item) {
      return Math.max(0, this.bizarreCape$endTimes.getOrDefault(item, this.tickCount) - this.tickCount);
   }
}
