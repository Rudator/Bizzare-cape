package dev.bizarre.cape.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.equipment.armor.BacktankBlock;
import com.simibubi.create.content.equipment.armor.BacktankItem;
import com.simibubi.create.content.equipment.armor.BacktankRenderer;
import dev.bizarre.cape.compat.BacktankSlot;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Draws a Create backtank worn in the backtank slot on the wearer's belt. */
public final class BeltBacktankRenderer implements ICurioRenderer {
    private BeltBacktankRenderer() {
    }

    /**
     * For every plain backtank (Create's two and any addon's that uses Create's item class).
     * Subclasses such as Octo Arms' Tentacle Rig keep their own renderer.
     */
    public static void register() {
        BuiltInRegistries.ITEM.forEach(item -> {
            if (item.getClass() == BacktankItem.class) {
                CuriosRendererRegistry.register(item, BeltBacktankRenderer::new);
            }
        });
    }

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(
            ItemStack stack, SlotContext ctx, PoseStack pose, RenderLayerParent<T, M> parent, MultiBufferSource buffers,
            int light, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!BacktankSlot.ID.equals(ctx.identifier())
                || !(stack.getItem() instanceof BacktankItem item)
                || !(parent.getModel() instanceof HumanoidModel<?> model)
                || ctx.entity().getPose() == Pose.SLEEPING) {
            return;
        }

        // The same pieces Create's BacktankArmorLayer draws on the back.
        VertexConsumer vc = ItemRenderer.getFoilBuffer(buffers, Sheets.cutoutBlockSheet(), false, stack.hasFoil());
        BlockState state = item.getBlock().defaultBlockState().setValue(BacktankBlock.HORIZONTAL_FACING, Direction.SOUTH);
        SuperByteBuffer tank = CachedBuffers.block(state);
        SuperByteBuffer cogs = CachedBuffers.partial(BacktankRenderer.getCogsModel(state), state);
        SuperByteBuffer shaft = CachedBuffers.partial(BacktankRenderer.getShaftModel(state), state);

        pose.pushPose();
        model.body.translateAndRotate(pose);
        BeltPose.apply(pose);
        pose.translate(-0.5F, 0.625F, 1.0F);
        pose.scale(1.0F, -1.0F, -1.0F);
        tank.disableDiffuse().light(light).renderInto(pose, vc);
        shaft.disableDiffuse().translate(0.0F, -0.1875F, 0.0F).light(light).renderInto(pose, vc);
        cogs.center().rotateYDegrees(180.0F).uncenter()
                .translate(0.0F, 0.40625F, 0.6875F)
                .rotate(AngleHelper.rad(2.0F * AnimationTickHolder.getRenderTime(ctx.entity().level()) % 360.0F), Direction.EAST)
                .translate(0.0F, -0.40625F, -0.6875F);
        cogs.disableDiffuse().light(light).renderInto(pose, vc);
        pose.popPose();
    }
}
