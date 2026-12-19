package lizard_core.prospect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lizard_core.FeatureConfig;
import lizard_core.Features;
import lizard_core.LizardCore;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import org.joml.Vector3f;

public final class Prospecting {
    public static final ResourceKey<Registry<Object>> ORE_VEINS = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath("nomansland", "worldgen/ore_vein"));
    public static final TagKey<ConfiguredFeature<?, ?>> PROSPECTABLE = TagKey.create(Registries.CONFIGURED_FEATURE, LizardCore.id("prospectable"));
    public static final TagKey<ConfiguredFeature<?, ?>> FORKABLE = TagKey.create(Registries.CONFIGURED_FEATURE, LizardCore.id("tuning_forkable"));
    public static final TagKey<Object> PROSPECTABLE_VEINS = TagKey.create(ORE_VEINS, LizardCore.id("prospectable"));
    public static final TagKey<Object> FORKABLE_VEINS = TagKey.create(ORE_VEINS, LizardCore.id("tuning_forkable"));
    public static final TagKey<Block> PROSPECTABLE_BLOCKS = TagKey.create(Registries.BLOCK, LizardCore.id("prospectable_blocks"));
    public static final String VEIN_PREFIX = "vein/";

    public record Tuner(List<String> targets) {
        public static final Codec<Tuner> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.listOf().fieldOf("targets").forGetter(Tuner::targets)).apply(i, Tuner::new));
    }

    public static final DataMapType<Item, Tuner> TUNER = DataMapType.builder(LizardCore.id("tuner"), Registries.ITEM, Tuner.CODEC).build();

    private static final net.neoforged.neoforge.registries.DeferredRegister<net.minecraft.sounds.SoundEvent> SOUNDS = net.neoforged.neoforge.registries.DeferredRegister.create(Registries.SOUND_EVENT, LizardCore.MOD_ID);
    public static final java.util.function.Supplier<net.minecraft.sounds.SoundEvent> FORK_FAR = SOUNDS.register("tuning_fork.far", () -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(LizardCore.id("tuning_fork.far")));
    public static final java.util.function.Supplier<net.minecraft.sounds.SoundEvent> FORK_MID = SOUNDS.register("tuning_fork.mid", () -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(LizardCore.id("tuning_fork.mid")));
    public static final java.util.function.Supplier<net.minecraft.sounds.SoundEvent> FORK_NEAR = SOUNDS.register("tuning_fork.near", () -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(LizardCore.id("tuning_fork.near")));
    public static final java.util.function.Supplier<net.minecraft.sounds.SoundEvent> FORK_CLOSE = SOUNDS.register("tuning_fork.close", () -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(LizardCore.id("tuning_fork.close")));

    public static final DeferredItem<Item> PROSPECTING_KIT = LizardCore.ITEMS.registerSimpleItem("prospecting_kit", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> TUNING_FORK = LizardCore.ITEMS.registerSimpleItem("tuning_fork", new Item.Properties().stacksTo(1));

    private static volatile Map<ConfiguredFeature<?, ?>, String> indexed = new IdentityHashMap<>();
    private static volatile Set<Object> indexedVeins = java.util.Collections.newSetFromMap(new IdentityHashMap<>());

    private Prospecting() {}

    public static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
        modBus.addListener((RegisterDataMapTypesEvent e) -> e.register(TUNER));
        if (Features.on("tuning_fork")) {
            NeoForge.EVENT_BUS.addListener(Prospecting::onServerStart);
            NeoForge.EVENT_BUS.addListener(Prospecting::onTags);
            NeoForge.EVENT_BUS.addListener((LevelEvent.Load e) -> {
                if (e.getLevel() instanceof ServerLevel level) FeatureIndex.load(level);
            });
            NeoForge.EVENT_BUS.addListener((LevelEvent.Unload e) -> {
                if (e.getLevel() instanceof ServerLevel level) FeatureIndex.unload(level.dimension());
            });
            NeoForge.EVENT_BUS.addListener(Prospecting::onFork);
        }
        if (Features.on("prospecting_kit")) NeoForge.EVENT_BUS.addListener(Prospecting::onKit);
    }

    private static void onServerStart(ServerAboutToStartEvent e) {
        rebuild(e.getServer().registryAccess());
    }

    private static void onTags(TagsUpdatedEvent e) {
        if (e.getUpdateCause() == TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) rebuild(e.getRegistryAccess());
    }

    private static void rebuild(RegistryAccess access) {
        Map<ConfiguredFeature<?, ?>, String> map = new IdentityHashMap<>();
        Registry<ConfiguredFeature<?, ?>> features = access.registryOrThrow(Registries.CONFIGURED_FEATURE);
        features.getTag(FORKABLE).ifPresent(set -> set.forEach(h -> h.unwrapKey().ifPresent(k -> map.put(h.value(), k.location().toString()))));
        indexed = map;
        Set<Object> veins = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        access.registry(ORE_VEINS).flatMap(r -> r.getTag(FORKABLE_VEINS)).ifPresent(set -> set.forEach(h -> veins.add(h.value())));
        indexedVeins = veins;
    }

    public static void recordFeature(ServerLevel level, ConfiguredFeature<?, ?> feature, BlockPos pos) {
        String id = indexed.get(feature);
        if (id == null) return;
        FeatureIndex index = FeatureIndex.get(level.dimension());
        if (index != null) index.add(id, pos.getX(), pos.getY(), pos.getZ());
    }

    public static void recordVein(ServerLevel level, Object type, int x, int y, int z) {
        if (!indexedVeins.contains(type)) return;
        FeatureIndex index = FeatureIndex.get(level.dimension());
        if (index == null) return;
        level.registryAccess().registry(ORE_VEINS).map(r -> r.getKey(type)).ifPresent(id -> index.add(VEIN_PREFIX + id, x, y, z));
    }

    private static Component name(String id) {
        boolean vein = id.startsWith(VEIN_PREFIX);
        ResourceLocation loc = ResourceLocation.parse(vein ? id.substring(VEIN_PREFIX.length()) : id);
        String fallback = loc.getPath().replace('_', ' ');
        return Component.translatableWithFallback("lizard_core.prospect." + loc.getNamespace() + "." + loc.getPath(), fallback);
    }

    private static Method veinBiomes, veinSurface;

    @SuppressWarnings("unchecked")
    private static boolean veinIn(Object type, Holder<Biome> biome, Holder<Biome> surface) {
        try {
            if (veinBiomes == null) {
                veinBiomes = type.getClass().getMethod("biomes");
                veinSurface = type.getClass().getMethod("sampleBiomeAtSurface");
            }
            Optional<HolderSet<Biome>> set = (Optional<HolderSet<Biome>>) veinBiomes.invoke(type);
            boolean atSurface = (boolean) veinSurface.invoke(type);
            return set.map(s -> s.contains(atSurface ? surface : biome)).orElse(true);
        } catch (ReflectiveOperationException ex) {
            return false;
        }
    }

    private static void onKit(PlayerInteractEvent.RightClickBlock e) {
        ItemStack stack = e.getItemStack();
        if (!stack.is(PROSPECTING_KIT.get()) || !e.getLevel().getBlockState(e.getPos()).is(PROSPECTABLE_BLOCKS)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        Player player = e.getEntity();
        if (!(e.getLevel() instanceof ServerLevel level) || player.getCooldowns().isOnCooldown(stack.getItem())) return;
        player.getCooldowns().addCooldown(stack.getItem(), FeatureConfig.KIT_COOLDOWN.get());
        BlockPos pos = e.getPos();
        Holder<Biome> biome = level.getBiome(pos);
        Holder<Biome> surface = level.getBiome(level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, pos));
        Set<String> found = new LinkedHashSet<>();
        for (HolderSet<PlacedFeature> step : biome.value().getGenerationSettings().features()) {
            for (Holder<PlacedFeature> placed : step) {
                Holder<ConfiguredFeature<?, ?>> feature = placed.value().feature();
                if (feature.is(PROSPECTABLE)) feature.unwrapKey().ifPresent(k -> found.add(k.location().toString()));
            }
        }
        level.registryAccess().registry(ORE_VEINS).ifPresent(r -> r.getTag(PROSPECTABLE_VEINS).ifPresent(set -> set.forEach(h -> {
            if (veinIn(h.value(), biome, surface)) h.unwrapKey().ifPresent(k -> found.add(VEIN_PREFIX + k.location()));
        })));
        level.playSound(null, pos, SoundEvents.AXE_SCRAPE, SoundSource.PLAYERS, 1.0F, 1.0F);
        if (found.isEmpty()) {
            player.displayClientMessage(Component.translatable("lizard_core.prospect.none").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        Map<String, String> unique = new java.util.LinkedHashMap<>();
        for (String id : found) unique.putIfAbsent(id.replaceAll("_(small|medium|large|buried|upper|lower|extra)$", ""), id);
        MutableComponent line = Component.translatable("lizard_core.prospect.found").withStyle(ChatFormatting.GOLD);
        boolean first = true;
        for (String id : unique.values()) {
            line.append(Component.literal(first ? " " : ", ").withStyle(ChatFormatting.GRAY)).append(name(id).copy().withStyle(ChatFormatting.WHITE));
            first = false;
        }
        player.displayClientMessage(line, true);
    }

    private static boolean matches(String id, List<String> targets, RegistryAccess access) {
        boolean vein = id.startsWith(VEIN_PREFIX);
        ResourceLocation loc = ResourceLocation.parse(vein ? id.substring(VEIN_PREFIX.length()) : id);
        for (String t : targets) {
            if (t.startsWith("#")) {
                ResourceLocation tag = ResourceLocation.parse(t.substring(1));
                if (vein) {
                    if (access.registry(ORE_VEINS).flatMap(r -> r.getHolder(ResourceKey.create(ORE_VEINS, loc))).map(h -> h.is(TagKey.create(ORE_VEINS, tag))).orElse(false)) return true;
                } else if (access.registryOrThrow(Registries.CONFIGURED_FEATURE).getHolder(ResourceKey.create(Registries.CONFIGURED_FEATURE, loc))
                        .map(h -> h.is(TagKey.create(Registries.CONFIGURED_FEATURE, tag))).orElse(false)) return true;
            } else if (ResourceLocation.parse(t).equals(loc)) {
                return true;
            }
        }
        return false;
    }

    private static void onFork(PlayerInteractEvent.RightClickItem e) {
        ItemStack stack = e.getItemStack();
        if (!stack.is(TUNING_FORK.get())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        Player player = e.getEntity();
        if (!(e.getLevel() instanceof ServerLevel level) || player.getCooldowns().isOnCooldown(stack.getItem())) return;
        player.getCooldowns().addCooldown(stack.getItem(), FeatureConfig.FORK_COOLDOWN.get());
        FeatureIndex index = FeatureIndex.get(level.dimension());
        int radius = FeatureConfig.FORK_RADIUS.get();
        ItemStack off = player.getItemInHand(e.getHand() == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        Tuner tuner = off.isEmpty() ? null : off.getItemHolder().getData(TUNER);
        BlockPos pos = player.blockPosition();
        List<FeatureIndex.Entry> candidates = index == null ? List.of() : new ArrayList<>(index.near(pos, radius));
        if (tuner != null) candidates.removeIf(c -> !matches(c.id(), tuner.targets(), level.registryAccess()));
        Optional<FeatureIndex.Entry> nearest = candidates.stream().min(Comparator.comparingDouble(c -> c.distSqr(pos)));
        Vec3 at = player.getEyePosition().add(player.getLookAngle().scale(0.6));
        if (nearest.isEmpty()) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.PLAYERS, 0.6F, 0.5F);
            return;
        }
        double distance = Math.sqrt(nearest.get().distSqr(pos));
        double chunks = distance / 16.0;
        net.minecraft.sounds.SoundEvent ring = chunks >= 32 ? FORK_FAR.get() : chunks >= 16 ? FORK_MID.get() : chunks >= 4 ? FORK_NEAR.get() : FORK_CLOSE.get();
        level.playSound(null, player.getX(), player.getY(), player.getZ(), ring, SoundSource.PLAYERS, 1.0F, 1.0F);
        double closeness = 1.0 - Math.min(1.0, distance / radius);
        float b = (float) (0.15 + 0.85 * closeness);
        level.sendParticles(new DustParticleOptions(new Vector3f(b, b * 0.9F, b * 0.4F), 1.0F), at.x, at.y, at.z, 4 + (int) (closeness * 16), 0.15, 0.15, 0.15, 0.0);
    }
}
