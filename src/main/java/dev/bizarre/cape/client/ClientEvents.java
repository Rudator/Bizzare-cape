package dev.bizarre.cape.client;

import com.kyanite.deeperdarker.content.DDItems;
import dev.bizarre.cape.CapeEquipment;
import dev.bizarre.cape.CooldownClock;
import dev.bizarre.cape.SoulBoost;
import dev.bizarre.cape.compat.BacktankSlot;
import dev.bizarre.cape.compat.client.BeltBacktankRenderer;
import io.wispforest.accessories.api.client.AccessoriesRendererRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

public final class ClientEvents {
   private ClientEvents() {
   }

   @EventBusSubscriber(
      modid = "bizarre_cape",
      value = {Dist.CLIENT}
   )
   public static final class Gameplay {
      @SubscribeEvent
      public static void tick(Post event) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null && CapeEquipment.active(player).is(DDItems.SOUL_ELYTRA)) {
            int remaining = ((CooldownClock)player.getCooldowns()).bizarreCape$remaining((Item)DDItems.SOUL_ELYTRA.get());
            if (remaining > 0) {
               player.displayClientMessage(Component.translatable("message.bizarre_cape.boost_cooldown", (remaining + 19) / 20), true);
            }
         }
      }

      @SubscribeEvent
      public static void tooltip(ItemTooltipEvent event) {
         ItemStack stack = event.getItemStack();
         Player player = event.getEntity();
         if (stack.is(DDItems.SOUL_ELYTRA)) {
            if (player != null) {
               int ticks = SoulBoost.cooldown(player, stack);
               if (ticks >= 0) {
                  event.getToolTip()
                     .add(Component.translatable("tooltip.bizarre_cape.boost_cooldown", ticks / 20).withStyle(ChatFormatting.GRAY));
               }
            }
         }
      }
   }

   @EventBusSubscriber(
      modid = "bizarre_cape",
      value = {Dist.CLIENT},
      bus = Bus.MOD
   )
   public static final class Setup {
      @SubscribeEvent
      public static void setup(FMLClientSetupEvent event) {
         event.enqueueWork(() -> {
            BuiltInRegistries.ITEM.forEach(item -> {
               if (CapeEquipment.isElytra(item.getDefaultInstance())) {
                  AccessoriesRendererRegistry.registerNoRenderer(item);
               }
            });
            // Only touched when Create and Curios are installed, so their classes are never loaded otherwise.
            if (BacktankSlot.present()) {
               BeltBacktankRenderer.register();
            }
         });
      }
   }
}
