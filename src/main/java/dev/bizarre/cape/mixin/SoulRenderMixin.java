package dev.bizarre.cape.mixin;

import com.kyanite.deeperdarker.client.render.SoulElytraRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.bizarre.cape.CapeEquipment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   value = {SoulElytraRenderer.class},
   remap = false
)
public abstract class SoulRenderMixin {
   @WrapOperation(
      method = {"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/LivingEntity;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;",
         remap = false
      )}
   )
   private ItemStack bizarreCape$soulRender(LivingEntity entity, EquipmentSlot slot, Operation<ItemStack> original) {
      return CapeEquipment.rendered(entity, original.call(entity, slot));
   }
}
