package lizard_core;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class FeatureConfig {
    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Feature toggles. Changes apply after a restart.").push(Features.SECTION);
        Features.DESCRIPTIONS.forEach((k, d) -> b.comment(d).define(k, true));
        b.pop();
        SPEC = b.build();
    }

    private FeatureConfig() {}
}
