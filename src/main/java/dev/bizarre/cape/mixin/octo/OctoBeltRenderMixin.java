package dev.bizarre.cape.mixin.octo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.bizarre.cape.compat.BacktankSlot;
import dev.bizarre.cape.compat.client.BeltPose;
import dev.bizarre.cape.compat.client.BeltRig;
import dev.tentaworks.compat.curios.CuriosClient;
import dev.tentaworks.rig.TentacleRigItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import top.theillusivec4.curios.api.SlotContext;

/**
 * A Tentacle Rig in the backtank slot: its tank is drawn on the belt, and its tentacles come out
 * of the back, closer to it than over a back-mounted tank.
 */
@Mixin(value = CuriosClient.class, remap = false)
public abstract class OctoBeltRenderMixin {
    /** Set while the tank of a Rig in the backtank slot is being drawn. Rendering is single-threaded. */
    @Unique
    private static boolean bizarreCape$onBelt;

    @WrapOperation(
            method = "render",
            at = @At(value = "INVOKE", target = "Ldev/tentaworks/compat/curios/CuriosClient;drawTank(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/player/Player;Ldev/tentaworks/rig/TentacleRigItem;ZLnet/minecraft/client/model/HumanoidModel;)V"))
    private void bizarreCape$markBelt(
            PoseStack pose, MultiBufferSource buffers, int light, Player player, TentacleRigItem rig, boolean foil, HumanoidModel<?> model,
            Operation<Void> original, @Local(argsOnly = true) SlotContext ctx) {
        bizarreCape$onBelt = BacktankSlot.ID.equals(ctx.identifier());
        try {
            original.call(pose, buffers, light, player, rig, foil, model);
        } finally {
            bizarreCape$onBelt = false;
        }
    }

    /** The tentacles of a Rig in the backtank slot start closer to the back (see {@link BeltRig}). */
    @WrapOperation(
            method = "render",
            at = @At(value = "INVOKE", target = "Ldev/tentaworks/client/TentacleLayer;drawOnBody(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/player/Player;Ldev/tentaworks/rig/TentacleRigItem;FLnet/minecraft/client/model/geom/ModelPart;)V"))
    private void bizarreCape$armsOnBelt(
            PoseStack pose, MultiBufferSource buffers, int light, Player player, TentacleRigItem rig, float partialTick, ModelPart body,
            Operation<Void> original, @Local(argsOnly = true) SlotContext ctx) {
        BeltRig.with(BacktankSlot.ID.equals(ctx.identifier()), () -> original.call(pose, buffers, light, player, rig, partialTick, body));
    }

    @WrapOperation(
            method = "drawTank",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/geom/ModelPart;translateAndRotate(Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private static void bizarreCape$moveToBelt(ModelPart body, PoseStack pose, Operation<Void> original) {
        original.call(body, pose);
        if (bizarreCape$onBelt) {
            BeltPose.apply(pose);
        }
    }
}
