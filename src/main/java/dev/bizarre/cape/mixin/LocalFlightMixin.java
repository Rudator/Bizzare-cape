package dev.bizarre.cape.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.bizarre.cape.CapeEquipment;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({LocalPlayer.class})
public abstract class LocalFlightMixin {
   @WrapOperation(
      method = {"aiStep"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/player/LocalPlayer;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"
      )}
   )
   private ItemStack bizarreCape$client(LocalPlayer player, EquipmentSlot slot, Operation<ItemStack> original) {
      ItemStack chest = original.call(player, slot);
      return slot == EquipmentSlot.CHEST ? CapeEquipment.flight(player, chest) : chest;
   }
}
