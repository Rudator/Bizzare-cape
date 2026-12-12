package dev.bizarre.cape.mixin;

import dev.bizarre.cape.CapeEquipment;
import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.slot.SlotType;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {AccessoriesAPI.class},
   remap = false
)
public abstract class CapePredicateMixin {
   @Inject(
      method = {"getPredicateResults(Ljava/util/Set;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lio/wispforest/accessories/api/slot/SlotType;ILnet/minecraft/world/item/ItemStack;)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void bizarreCape$validate(
      Set<ResourceLocation> validators, Level level, LivingEntity entity, SlotType slot, int index, ItemStack stack, CallbackInfoReturnable<Boolean> cir
   ) {
      if (slot.name().equals("cape") && CapeEquipment.isElytra(stack)) {
         cir.setReturnValue(true);
      }
   }
}
