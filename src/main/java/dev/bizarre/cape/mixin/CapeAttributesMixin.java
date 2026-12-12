package dev.bizarre.cape.mixin;

import dev.bizarre.cape.CapeEquipment;
import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.attributes.AccessoryAttributeBuilder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {AccessoriesAPI.class},
   remap = false
)
public abstract class CapeAttributesMixin {
   @Inject(
      method = {"getAttributeModifiers(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/String;IZ)Lio/wispforest/accessories/api/attributes/AccessoryAttributeBuilder;"},
      at = {@At("RETURN")}
   )
   private static void bizarreCape$attributes(
      ItemStack stack, LivingEntity entity, String slot, int index, boolean tooltip, CallbackInfoReturnable<AccessoryAttributeBuilder> cir
   ) {
      if (slot.equals("cape") && CapeEquipment.isElytra(stack)) {
         stack.forEachModifier(EquipmentSlot.CHEST, ((AccessoryAttributeBuilder)cir.getReturnValue())::addExclusive);
      }
   }
}
