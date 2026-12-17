package lizard_core.quill;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;

public record QuillTarget(String kind, String id) {
    public static final String STRUCTURE = "structure", BIOME = "biome";

    public static final Codec<QuillTarget> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("kind").forGetter(QuillTarget::kind),
            Codec.STRING.fieldOf("id").forGetter(QuillTarget::id)
    ).apply(i, QuillTarget::new));

    public static QuillTarget structureTag(String name) {
        return new QuillTarget(STRUCTURE, "#lizard_core:quill/" + name);
    }

    public static QuillTarget biomeTag(String name) {
        return new QuillTarget(BIOME, "#lizard_core:quill/" + name);
    }

    public boolean biome() {
        return BIOME.equals(kind);
    }

    public boolean tag() {
        return id.startsWith("#");
    }

    public ResourceLocation loc() {
        return ResourceLocation.parse(tag() ? id.substring(1) : id);
    }

    public Optional<HolderSet<Structure>> structures(RegistryAccess access) {
        return resolve(access.registryOrThrow(Registries.STRUCTURE), Registries.STRUCTURE);
    }

    public Optional<HolderSet<Biome>> biomes(RegistryAccess access) {
        return resolve(access.registryOrThrow(Registries.BIOME), Registries.BIOME);
    }

    private <T> Optional<HolderSet<T>> resolve(Registry<T> reg, ResourceKey<? extends Registry<T>> key) {
        if (tag()) return reg.getTag(TagKey.create(key, loc())).map(s -> (HolderSet<T>) s);
        Optional<Holder.Reference<T>> h = reg.getHolder(ResourceKey.create(key, loc()));
        return h.map(HolderSet::direct);
    }

    String key() {
        ResourceLocation l = loc();
        if (tag() && l.getNamespace().equals("lizard_core") && l.getPath().startsWith("quill/"))
            return "lizard_core.quill." + (biome() ? "biome." : "") + l.getPath().substring(6).replace('/', '.');
        if (biome() && !tag()) return Util.makeDescriptionId("biome", l);
        return null;
    }

    public Component name() {
        String k = key();
        return k == null ? Component.literal(id) : Component.translatable(k);
    }

    public Component mapName() {
        String k = key();
        if (k == null || biome()) return Component.translatable("lizard_core.quill.map", name());
        return Component.translatable(k + ".map");
    }
}
