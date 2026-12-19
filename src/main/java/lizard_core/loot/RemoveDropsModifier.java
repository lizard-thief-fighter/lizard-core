package lizard_core.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lizard_core.Features;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

import java.util.Optional;

public class RemoveDropsModifier extends LootModifier {
    public static final MapCodec<RemoveDropsModifier> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i).and(i.group(
            RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).fieldOf("entities").forGetter(m -> m.entities),
            RegistryCodecs.homogeneousList(Registries.ITEM).optionalFieldOf("items").forGetter(m -> m.items),
            Codec.BOOL.optionalFieldOf("all", false).forGetter(m -> m.all))).apply(i, RemoveDropsModifier::new));

    private final HolderSet<EntityType<?>> entities;
    private final Optional<HolderSet<Item>> items;
    private final boolean all;

    public RemoveDropsModifier(LootItemCondition[] conditions, HolderSet<EntityType<?>> entities, Optional<HolderSet<Item>> items, boolean all) {
        super(conditions);
        this.entities = entities;
        this.items = items;
        this.all = all;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!Features.on("loot_tables")) return loot;
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (!(entity instanceof LivingEntity living) || !entities.contains(entity.getType().builtInRegistryHolder())) return loot;
        if (!living.getLootTable().location().equals(context.getQueriedLootTableId())) return loot;
        if (all) {
            loot.clear();
            return loot;
        }
        items.ifPresent(set -> loot.removeIf(stack -> stack.is(set)));
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
