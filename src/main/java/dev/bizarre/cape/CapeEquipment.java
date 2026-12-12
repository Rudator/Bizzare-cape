package dev.bizarre.cape;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.betterx.bclib.items.elytra.BCLElytraItem;

public final class CapeEquipment {
   private static final TagKey<Item> ELYTRAS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "elytra"));

   private CapeEquipment() {
   }

   public static boolean isElytra(ItemStack stack) {
      return !stack.isEmpty() && (stack.getItem() instanceof ElytraItem || stack.getItem() instanceof BCLElytraItem || stack.is(ELYTRAS));
   }

   public static ItemStack cape(LivingEntity entity, boolean visual) {
      AccessoriesCapability capability = AccessoriesCapability.get(entity);
      if (capability == null) {
         return ItemStack.EMPTY;
      } else {
         AccessoriesContainer container = (AccessoriesContainer)capability.getContainers().get("cape");
         if (container == null) {
            return ItemStack.EMPTY;
         } else {
            for (int i = 0; i < container.getAccessories().getContainerSize(); i++) {
               if (!visual || container.shouldRender(i)) {
                  ItemStack stack = visual ? container.getCosmeticAccessories().getItem(i) : ItemStack.EMPTY;
                  if (stack.isEmpty()) {
                     stack = container.getAccessories().getItem(i);
                  }

                  if (isElytra(stack)) {
                     return stack;
                  }
               }
            }

            return ItemStack.EMPTY;
         }
      }
   }

   public static ItemStack flight(LivingEntity entity, ItemStack chest) {
      ItemStack cape = cape(entity, false);
      return cape.isEmpty() ? chest : cape;
   }

   public static ItemStack active(LivingEntity entity) {
      return flight(entity, entity.getItemBySlot(EquipmentSlot.CHEST));
   }

   public static ItemStack rendered(LivingEntity entity, ItemStack chest) {
      ItemStack cape = cape(entity, true);
      if (!cape.isEmpty()) {
         return cape;
      } else {
         return cape(entity, false).isEmpty() ? chest : ItemStack.EMPTY;
      }
   }
}
