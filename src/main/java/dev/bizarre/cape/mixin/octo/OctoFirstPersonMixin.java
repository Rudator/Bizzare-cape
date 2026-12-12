package dev.bizarre.cape.mixin.octo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.bizarre.cape.compat.client.BeltRig;
import dev.tentaworks.client.TentacleLayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The tentacles seen in first person start from the same moved roots as in third person. */
@Mixin(value = TentacleLayer.class, remap = false)
public abstract class OctoFirstPersonMixin {
    @WrapOperation(
            method = "firstPersonTank",
            at = @At(value = "INVOKE", target = "Ldev/tentaworks/client/TentacleRenderer;bodyToTank(Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private static void bizarreCape$firstPersonRoots(PoseStack pose, Operation<Void> original, @Local(argsOnly = true) Player player) {
        BeltRig.with(BeltRig.onBelt(player), () -> original.call(pose));
    }
}
