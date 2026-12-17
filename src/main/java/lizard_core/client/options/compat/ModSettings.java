package lizard_core.client.options.compat;

import lizard_core.client.options.entry.Entry;
import lizard_core.client.options.entry.SettingEntry;
import lizard_core.client.options.setting.CycleSetting;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ModSettings {
    private ModSettings() {}

    private static final String PARTICULAR = "com.leclowndu93150.particular.ParticularConfig";

    public static List<Entry> particles() {
        List<Entry> list = new ArrayList<>();
        list.add(particular("particles.splashes", "waterSplash", "lavaSplash"));
        list.add(particular("particles.waterfalls", "cascades", "cascadeMist", "waterfallSpray"));
        list.add(particular("particles.ripples", "rainRipples", "waterDripRipples"));
        list.add(particular("particles.bubbles", "chestBubbles", "barrelBubbles", "soulSandBubbles", "poppingBubbles"));
        list.add(particular("particles.falling_leaves", "fallingLeaves"));
        list.add(particular("particles.leaf_snow", "leafSnow"));
        list.add(particular("particles.pollen", "pollen"));
        list.add(particular("particles.spores", "spores"));
        list.add(particular("particles.cave_dust", "caveDust"));
        list.add(particular("particles.embers", "embers"));
        list.add(particular("particles.lava_drips", "emissiveLavaDrips"));
        list.add(particular("particles.cold_breath", "coldBreath"));
        list.add(particular("particles.footstep_dust", "footstepDust"));
        list.add(particular("particles.crumbs", "cakeEatingParticles"));
        list.add(particular("particles.rainbows", "rainbows"));
        return list.stream().filter(Objects::nonNull).toList();
    }

    @Nullable
    public static Entry screenShake() {
        return particular("screen_shake", "screenShake");
    }

    @Nullable
    public static Entry invertedBellBlur() {
        try {
            Object value = Class.forName("com.farcr.nomansland.NMLConfig").getField("INVERTED_BELL_BLUR").get(null);
            if (!(value instanceof ModConfigSpec.BooleanValue b)) return null;
            return toggle("inverted_bell_blur", new ModConfigSpec.BooleanValue[]{b}, b::save);
        } catch (ReflectiveOperationException | LinkageError e) {
            return null;
        }
    }

    @Nullable
    private static Entry particular(String key, String... fields) {
        try {
            Class<?> config = Class.forName(PARTICULAR);
            Object common = config.getField("COMMON").get(null);
            Object spec = config.getField("COMMON_SPEC").get(null);
            ModConfigSpec.BooleanValue[] values = new ModConfigSpec.BooleanValue[fields.length];
            for (int i = 0; i < fields.length; i++) values[i] = (ModConfigSpec.BooleanValue) common.getClass().getField(fields[i]).get(common);
            return toggle(key, values, ((ModConfigSpec) spec)::save);
        } catch (ReflectiveOperationException | LinkageError | ClassCastException e) {
            return null;
        }
    }

    private static Entry toggle(String key, ModConfigSpec.BooleanValue[] values, Runnable save) {
        ModConfigSpec.BooleanValue first = values[0];
        return new SettingEntry(CycleSetting.toggle(Component.translatable("lizard_core.options." + key), first::get, enabled -> {
            for (ModConfigSpec.BooleanValue value : values) value.set(enabled);
            save.run();
        }).defaultValue(first.getDefault()).tooltip(Component.translatable("lizard_core.options." + key + ".tooltip")));
    }
}
