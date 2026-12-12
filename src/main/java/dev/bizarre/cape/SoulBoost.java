package dev.bizarre.cape;

import com.kyanite.deeperdarker.DeeperDarkerConfig;
import com.kyanite.deeperdarker.content.DDItems;
import java.util.Optional;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class SoulBoost {
   public static final ResourceKey<Enchantment> REPRISE = ResourceKey.create(
      Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath("bizarre_cape", "soul_reprise")
   );

   private SoulBoost() {
   }

   public static int cooldownTicks(int configuredTicks, int level, boolean unlimited) {
      if (configuredTicks < 0) {
         return -1;
      } else {
         return unlimited ? 0 : Math.max(0, configuredTicks - Math.clamp((long)level, 0, 3) * 100);
      }
   }

   public static int cooldown(Player player, ItemStack stack) {
      Optional<Reference<Enchantment>> enchantment = player.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(REPRISE);
      int level = enchantment.<Integer>map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack)).orElse(0);
      return cooldownTicks(
         DeeperDarkerConfig.CONFIG.soulElytraCooldown.get(),
         level,
         Boolean.TRUE.equals(stack.get(BizarreCape.UNLIMITED_BOOST.get()))
      );
   }

   public static void boost(Player player) {
      ItemStack stack = CapeEquipment.active(player);
      if (player.isFallFlying() && stack.is(DDItems.SOUL_ELYTRA) && stack.canElytraFly(player)) {
         int ticks = cooldown(player, stack);
         if (ticks >= 0) {
            Item item = (Item)DDItems.SOUL_ELYTRA.get();
            if (ticks <= 0 || !player.getCooldowns().isOnCooldown(item)) {
               if (ticks == 0) {
                  player.getCooldowns().removeCooldown(item);
               }

               player.level().addFreshEntity(new FireworkRocketEntity(player.level(), new ItemStack(Items.FIREWORK_ROCKET), player));
               if (ticks > 0) {
                  player.getCooldowns().addCooldown(item, ticks);
               }
            }
         }
      }
   }
}
