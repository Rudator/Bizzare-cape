package dev.bizarre.cape.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.bizarre.cape.CapeEquipment;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Player.class})
public abstract class PlayerFlightMixin {
   @WrapOperation(
      method = {"tryToStartFallFlying"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/player/Player;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"
      )}
   )
   private ItemStack bizarreCape$start(Player player, EquipmentSlot slot, Operation<ItemStack> original) {
      return CapeEquipment.flight(player, original.call(player, slot));
   }
}
