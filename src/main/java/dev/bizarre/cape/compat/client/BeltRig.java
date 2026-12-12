package dev.bizarre.cape.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.bizarre.cape.compat.BacktankSlot;
import dev.tentaworks.rig.WornRig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * Octo Arms' Tentacle Rig in the backtank slot. Its tentacles come out of "tank space", the frame
 * of the tank on the back, whose roots sit about 5.5 pixels behind the back. With the tank on the
 * belt nothing fills that gap, so the roots are moved toward the back by {@link BeltConfig#ARMS_BACK}.
 * Only used by the Octo Arms mixins, which load only with Octo Arms and Curios installed.
 */
public final class BeltRig {
    /** Set while Octo Arms builds the tank space of a Rig worn on the belt. Rendering is single-threaded. */
    private static boolean building;

    private BeltRig() {
    }

    /** Whether the Rig the entity wears sits in the backtank slot. */
    public static boolean onBelt(LivingEntity entity) {
        WornRig worn = WornRig.of(entity);
        if (!worn.inBack()) {
            return false;
        }
        ItemStack rig = worn.stack();
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(inv -> inv.getStacksHandler(BacktankSlot.ID))
                .map(h -> {
                    for (int i = 0; i < h.getStacks().getSlots(); i++) {
                        if (h.getStacks().getStackInSlot(i) == rig) {
                            return true;
                        }
                    }
                    return false;
                })
                .orElse(false);
    }

    /** Runs {@code draw} with the tentacle roots moved toward the back if {@code onBelt}. */
    public static void with(boolean onBelt, Runnable draw) {
        boolean was = building;
        building = onBelt;
        try {
            draw.run();
        } finally {
            building = was;
        }
    }

    /** Called at the end of Octo Arms' tank space transform. Tank space z is the body's z, so -z is toward the back. */
    public static void shiftRoots(PoseStack pose) {
        if (building) {
            pose.translate(0.0F, 0.0F, -BeltConfig.ARMS_BACK.get().floatValue() / 16.0F);
        }
    }
}
