package lizard_core.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import lizard_core.Features;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.DataMapHooks;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

public class FreshCopperModifier extends LootModifier {
    public static final MapCodec<FreshCopperModifier> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i).apply(i, FreshCopperModifier::new));

    private static final int MAX_STAGES = 16;

    public FreshCopperModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!Features.on("fresh_copper_drops")) return loot;
        BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        if (state == null) return loot;
        Block block = state.getBlock();
        Block fresh = fresh(block);
        if (fresh == block) return loot;
        Item from = block.asItem();
        Item to = fresh.asItem();
        if (from == Items.AIR || to == Items.AIR) return loot;
        loot.replaceAll(stack -> stack.is(from) ? stack.transmuteCopy(to) : stack);
        return loot;
    }

    private static Block fresh(Block block) {
        Block unwaxed = DataMapHooks.getBlockUnwaxed(block);
        Block base = unwaxed == null ? block : unwaxed;
        for (int i = 0; i < MAX_STAGES; i++) {
            Block previous = DataMapHooks.getPreviousOxidizedStage(base);
            if (previous == null) break;
            base = previous;
        }
        if (unwaxed == null) return base;
        Block waxed = DataMapHooks.getBlockWaxed(base);
        return waxed == null ? block : waxed;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
