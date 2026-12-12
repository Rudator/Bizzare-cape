package dev.bizarre.cape.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.bizarre.cape.CapeEquipment;
import java.util.function.Function;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.betterx.bclib.items.elytra.BCLElytraUtils.SlotProvider;
import org.betterx.betterend.client.render.ArmoredElytraLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   value = {ArmoredElytraLayer.class},
   remap = false
)
public abstract class BetterEndRenderMixin {
   @WrapOperation(
      method = {"render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", "wingTextureOverride"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/betterx/bclib/items/elytra/BCLElytraUtils$SlotProvider;getElytra(Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Function;)Lnet/minecraft/world/item/ItemStack;",
         remap = false
      )}
   )
   private ItemStack bizarreCape$betterEnd(
      SlotProvider provider, LivingEntity entity, Function<EquipmentSlot, ItemStack> vanilla, Operation<ItemStack> original
   ) {
      return CapeEquipment.rendered(entity, original.call(provider, entity, vanilla));
   }
}
