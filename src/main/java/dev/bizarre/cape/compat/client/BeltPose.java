package dev.bizarre.cape.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

/**
 * Moves a backtank from the back to where {@link BeltConfig} says (by default the right hip, at
 * the belt). Create (and Octo Arms) draw the tank in the body part's space, after
 * {@code body.translateAndRotate}, at (-0.5, 0.625, 1) with y and z flipped: its strap side then
 * lies on the back, its 12 pixel tall shell reaching from the waist up. This keeps the middle of
 * that strap side's bottom edge as the point that is placed, turned and scaled. Apply it right
 * after {@code body.translateAndRotate} and before the tank's own transform.
 */
public final class BeltPose {
    /** The kept point of the back-mounted tank, in body units: bottom of the shell, middle of the strap side. */
    private static final float ANCHOR_Y = 0.625F;
    private static final float ANCHOR_Z = 0.1875F;

    private BeltPose() {
    }

    public static void apply(PoseStack pose) {
        float scale = BeltConfig.SCALE.get().floatValue();
        pose.translate(BeltConfig.X.get().floatValue() / 16.0F, BeltConfig.Y.get().floatValue() / 16.0F, BeltConfig.Z.get().floatValue() / 16.0F);
        // Rotating about +Y by -90 degrees turns the tank's backward side (+z) to the player's right (-x).
        pose.mulPose(Axis.YP.rotationDegrees(BeltConfig.YAW.get().floatValue()));
        pose.scale(scale, scale, scale);
        pose.translate(0.0F, -ANCHOR_Y, -ANCHOR_Z);
    }
}
