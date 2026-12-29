package lizardcore.combat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import lizardcore.Features;
import lizardcore.LizardCore;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

public final class Hitboxes {
    public record Size(Optional<Float> width, Optional<Float> height) {
        public static final Codec<Size> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.FLOAT.optionalFieldOf("width").forGetter(Size::width),
                Codec.FLOAT.optionalFieldOf("height").forGetter(Size::height)).apply(i, Size::new));
    }

    public static final DataMapType<EntityType<?>, Size> HITBOX = DataMapType.builder(LizardCore.id("hitbox"), Registries.ENTITY_TYPE, Size.CODEC).synced(Size.CODEC, false).build();

    private Hitboxes() {}

    public static void register(IEventBus modBus) {
        modBus.addListener((RegisterDataMapTypesEvent e) -> e.register(HITBOX));
    }

    public static AABB hitBox(Entity entity, AABB vanilla) {
        if (!(entity instanceof LivingEntity) || !Features.on("full_hitboxes")) return vanilla;
        Size override = entity.getType().builtInRegistryHolder().getData(HITBOX);
        double width, height;
        if (override != null) {
            width = override.width().map(Float::doubleValue).orElse(vanilla.getXsize());
            height = override.height().map(Float::doubleValue).orElse(vanilla.getYsize());
        } else {
            width = Math.max(1.0, Math.ceil(entity.getBbWidth() - 1.0E-4));
            height = Math.max(1.0, Math.ceil(entity.getBbHeight() - 1.0E-4));
        }
        double half = width / 2.0;
        double x = (vanilla.minX + vanilla.maxX) / 2.0, z = (vanilla.minZ + vanilla.maxZ) / 2.0, y = vanilla.minY;
        return new AABB(x - half, y, z - half, x + half, y + height, z + half);
    }
}
