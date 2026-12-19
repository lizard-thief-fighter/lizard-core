package lizard_core.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lizard_core.Features;
import net.neoforged.neoforge.common.conditions.ICondition;

public record FeatureCondition(String feature) implements ICondition {
    public static final MapCodec<FeatureCondition> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.fieldOf("feature").forGetter(FeatureCondition::feature)).apply(i, FeatureCondition::new));

    @Override
    public boolean test(IContext context) {
        return Features.on(feature);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
