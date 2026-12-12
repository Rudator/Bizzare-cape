package dev.bizarre.cape.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.bizarre.cape.CapeEquipment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({LivingEntity.class})
public abstract class LivingFlightMixin {
   @WrapOperation(
      method = {"updateFallFlying"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/LivingEntity;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"
      )}
   )
   private ItemStack bizarreCape$flight(LivingEntity entity, EquipmentSlot slot, Operation<ItemStack> original) {
      ItemStack chest = original.call(entity, slot);
      return slot == EquipmentSlot.CHEST ? CapeEquipment.flight(entity, chest) : chest;
   }
}
