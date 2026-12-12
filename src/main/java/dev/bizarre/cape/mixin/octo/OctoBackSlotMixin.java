package dev.bizarre.cape.mixin.octo;

import dev.bizarre.cape.compat.BacktankSlot;
import dev.tentaworks.compat.curios.CuriosBackSlot;
import dev.tentaworks.rig.TentacleRigItem;
import dev.tentaworks.rig.WornRig;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.TriState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * Lets Octo Arms treat a Tentacle Rig in the backtank slot as one worn in its back slot: found
 * there (so it carries, grips and draws its tentacles as usual), allowed in, and still only one
 * Rig at a time across the chest, back and backtank slots.
 */
@Mixin(value = CuriosBackSlot.class, remap = false)
public abstract class OctoBackSlotMixin {
    @Shadow
    private static ItemStack first(IDynamicStackHandler stacks, Predicate<ItemStack> filter, int skip) {
        throw new AssertionError();
    }

    @Shadow
    private static void refuse(CurioCanEquipEvent event, SlotContext ctx, String key) {
        throw new AssertionError();
    }

    @Inject(method = "find", at = @At("RETURN"), cancellable = true)
    private void bizarreCape$findOnBelt(LivingEntity entity, Predicate<ItemStack> filter, CallbackInfoReturnable<ItemStack> cir) {
        if (cir.getReturnValue().isEmpty()) {
            ItemStack belt = bizarreCape$rig(entity, BacktankSlot.ID, filter, -1);
            if (!belt.isEmpty()) {
                cir.setReturnValue(belt);
            }
        }
    }

    @Inject(method = "onCanEquip", at = @At("HEAD"), cancellable = true)
    private static void bizarreCape$equipOnBelt(CurioCanEquipEvent event, CallbackInfo ci) {
        SlotContext ctx = event.getSlotContext();
        LivingEntity entity = ctx.entity();
        if (!(event.getStack().getItem() instanceof TentacleRigItem) || entity == null) {
            return;
        }
        boolean belt = BacktankSlot.ID.equals(ctx.identifier());
        if (!belt && !CuriosBackSlot.SLOT.equals(ctx.identifier())) {
            return; // Octo Arms refuses every other slot itself.
        }
        if (belt && ctx.cosmetic()) {
            event.setEquipResult(TriState.FALSE);
            ci.cancel();
            return;
        }
        if (!WornRig.backSlotAllowed()) {
            if (belt) {
                refuse(event, ctx, "tentaworks.rig.back.refused_off");
                ci.cancel();
            }
            return;
        }

        Predicate<ItemStack> rig = s -> s.getItem() instanceof TentacleRigItem;
        // A Rig in the other of the two slots; Octo Arms checks the back slot and the chest itself.
        boolean other = !bizarreCape$rig(entity, belt ? CuriosBackSlot.SLOT : BacktankSlot.ID, rig, -1).isEmpty();
        if (belt) {
            other = other || !bizarreCape$rig(entity, BacktankSlot.ID, rig, ctx.index()).isEmpty() || WornRig.chestRig(entity);
        }
        if (other) {
            refuse(event, ctx, "tentaworks.rig.one_at_a_time");
            ci.cancel();
        } else if (belt) {
            ci.cancel(); // Allowed: the slot's item tag decides, as for any curio.
        }
    }

    private static ItemStack bizarreCape$rig(LivingEntity entity, String slot, Predicate<ItemStack> filter, int skip) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(inv -> inv.getStacksHandler(slot))
                .map(h -> first(h.getStacks(), filter, skip))
                .orElse(ItemStack.EMPTY);
    }
}
