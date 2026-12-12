package dev.bizarre.cape.mixin.octo;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.bizarre.cape.compat.client.BeltRig;
import dev.tentaworks.client.TentacleRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Moves the tentacle roots of a Rig worn on the belt toward the back (see {@link BeltRig}). */
@Mixin(value = TentacleRenderer.class, remap = false)
public abstract class OctoArmsRootMixin {
    @Inject(method = "toTankSpace", at = @At("TAIL"))
    private static void bizarreCape$closerToBack(PoseStack pose, CallbackInfo ci) {
        BeltRig.shiftRoots(pose);
    }
}
