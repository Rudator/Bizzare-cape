package dev.bizarre.cape.compat.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Where a backtank in the backtank slot is drawn: config/bizarre_cape-client.toml. Read every frame,
 * so a change saved while the game runs shows at once.
 */
public final class BeltConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue X;
    public static final ModConfigSpec.DoubleValue Y;
    public static final ModConfigSpec.DoubleValue Z;
    public static final ModConfigSpec.DoubleValue YAW;
    public static final ModConfigSpec.DoubleValue SCALE;
    public static final ModConfigSpec.DoubleValue ARMS_BACK;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Backtank slot: where the tank is drawn. Positions are in pixels of the body:",
                "the neck is at Y 0 and the waist at Y 12; the body runs from X -4 to 4 and Z -2 to 2.",
                "The point placed there is the middle of the tank's strap side, at its bottom.").push("backtank");
        X = b.comment("Sideways: negative is the player's right.").defineInRange("x", -4.0, -16.0, 16.0);
        Y = b.comment("Height of the tank's bottom: bigger is lower.").defineInRange("y", 13.5, -16.0, 24.0);
        Z = b.comment("Front to back: positive is behind the player.").defineInRange("z", 0.5, -16.0, 16.0);
        YAW = b.comment("Turn about the vertical axis, in degrees. 0: strapped to the back, as Create draws it.",
                "-90: on the right hip, 90: on the left hip.").defineInRange("yaw", -90.0, -180.0, 180.0);
        SCALE = b.comment("Size, relative to the backtank Create draws on the back.").defineInRange("scale", 0.4, 0.05, 2.0);
        ARMS_BACK = b.comment("Create: Octo Arms, a Tentacle Rig in the backtank slot: how many pixels closer to the back",
                "its tentacles start than when the Rig is worn on the back (there they start about 5.5 pixels behind it).")
                .defineInRange("armsBack", 4.0, -8.0, 8.0);
        b.pop();
        SPEC = b.build();
    }

    private BeltConfig() {
    }
}
