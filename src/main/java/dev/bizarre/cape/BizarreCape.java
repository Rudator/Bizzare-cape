package dev.bizarre.cape;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import dev.bizarre.cape.compat.client.BeltConfig;
import org.betterx.bclib.items.elytra.BCLElytraUtils;
import org.betterx.bclib.items.elytra.BCLElytraUtils.SlotProvider;

@Mod("bizarre_cape")
public final class BizarreCape {
   public static final String ID = "bizarre_cape";
   private static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, "bizarre_cape");
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> UNLIMITED_BOOST = COMPONENTS.register(
      "unlimited_soul_boost", () -> DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build()
   );

   public BizarreCape(IEventBus bus, ModContainer container) {
      container.registerConfig(ModConfig.Type.CLIENT, BeltConfig.SPEC);
      COMPONENTS.register(bus);
      bus.addListener(this::setup);
   }

   private void setup(FMLCommonSetupEvent event) {
      event.enqueueWork(() -> {
         SlotProvider previous = BCLElytraUtils.slotProvider;
         BCLElytraUtils.slotProvider = (entity, vanilla) -> {
            ItemStack cape = CapeEquipment.cape(entity, false);
            return !cape.isEmpty() ? cape : (previous != null ? previous.getElytra(entity, vanilla) : (ItemStack)vanilla.apply(EquipmentSlot.CHEST));
         };
      });
   }
}
