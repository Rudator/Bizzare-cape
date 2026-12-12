package dev.bizarre.cape.mixin;

import com.kyanite.deeperdarker.network.SoulElytraBoostPacket;
import dev.bizarre.cape.SoulBoost;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {SoulElytraBoostPacket.class},
   remap = false
)
public abstract class SoulPacketMixin {
   @Inject(
      method = {"handle"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void bizarreCape$boost(IPayloadContext context, CallbackInfo ci) {
      context.enqueueWork(() -> SoulBoost.boost(context.player()));
      ci.cancel();
   }
}
