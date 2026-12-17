package lizard_core.quill;

import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class TravelersQuill extends Item {
    public TravelersQuill(Properties props) {
        super(props);
    }

    public static ItemStack of(QuillTarget target) {
        ItemStack s = new ItemStack(Quills.QUILL.get());
        s.set(Quills.TARGET.get(), target);
        return s;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        QuillTarget target = stack.get(Quills.TARGET.get());
        if (target == null) return InteractionResultHolder.pass(stack);
        if (stack.has(Quills.SEARCH.get())) return InteractionResultHolder.pass(stack);
        if (level instanceof ServerLevel sl) {
            if (!QuillSearch.possible(sl, target)) {
                player.displayClientMessage(Component.translatable("lizard_core.quill.wrong_dimension"), true);
                return InteractionResultHolder.fail(stack);
            }
            stack.set(Quills.SEARCH.get(), QuillSearch.start(sl, player.blockPosition()));
            player.displayClientMessage(Component.translatable("lizard_core.quill.searching", target.name()), true);
        }
        level.playSound(player, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1f, 1f);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!(level instanceof ServerLevel sl) || !(entity instanceof Player player)) return;
        QuillSearch search = stack.get(Quills.SEARCH.get());
        QuillTarget target = stack.get(Quills.TARGET.get());
        if (search == null || target == null) return;
        if (!search.dim().equals(sl.dimension().location().toString())) {
            stack.remove(Quills.SEARCH.get());
            return;
        }
        switch (search.step(sl, target)) {
            case QuillSearch.Running r -> stack.set(Quills.SEARCH.get(), r.next());
            case QuillSearch.Missing m -> {
                stack.remove(Quills.SEARCH.get());
                player.displayClientMessage(Component.translatable("lizard_core.quill.missing", target.name()), true);
            }
            case QuillSearch.Found f -> {
                f.structure().ifPresent(h -> QuillSearch.reference(sl, f.pos(), h));
                replace(player, stack, map(sl, f.pos(), target, f.structure()));
                sl.playSound(null, player.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1f, 1f);
            }
        }
    }

    static ItemStack map(ServerLevel level, BlockPos pos, QuillTarget target, Optional<Holder<Structure>> structure) {
        ItemStack map = MapItem.create(level, pos.getX(), pos.getZ(), (byte) 2, true, true);
        MapItem.renderBiomePreviewMap(level, map);
        MapItemSavedData.addTargetDecoration(map, pos, "+", decoration(target, structure));
        map.set(DataComponents.ITEM_NAME, target.mapName());
        return map;
    }

    static Holder<MapDecorationType> decoration(QuillTarget target, Optional<Holder<Structure>> structure) {
        if (target.biome()) return MapDecorationTypes.RED_X;
        String t = target.loc().getPath(), s = structure.flatMap(Holder::unwrapKey).map(k -> k.location().getPath()).orElse("");
        if (t.endsWith("monument")) return MapDecorationTypes.OCEAN_MONUMENT;
        if (t.endsWith("jungle_temple")) return MapDecorationTypes.JUNGLE_TEMPLE;
        if (t.endsWith("village")) {
            if (s.contains("desert")) return MapDecorationTypes.DESERT_VILLAGE;
            if (s.contains("savanna")) return MapDecorationTypes.SAVANNA_VILLAGE;
            if (s.contains("snowy")) return MapDecorationTypes.SNOWY_VILLAGE;
            if (s.contains("taiga")) return MapDecorationTypes.TAIGA_VILLAGE;
            return MapDecorationTypes.PLAINS_VILLAGE;
        }
        return MapDecorationTypes.RED_X;
    }

    static void replace(Player player, ItemStack quill, ItemStack map) {
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i) == quill) {
                inv.setItem(i, map);
                return;
            }
        }
        quill.shrink(1);
        if (!inv.add(map)) player.drop(map, false);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.has(Quills.SEARCH.get());
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        QuillSearch s = stack.get(Quills.SEARCH.get());
        QuillTarget t = stack.get(Quills.TARGET.get());
        return s == null || t == null ? 0 : Math.max(1, Math.round(13 * Mth.sqrt(s.progress(t))));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x6fb7d6;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        QuillTarget target = stack.get(Quills.TARGET.get());
        if (target == null) {
            tooltip.add(Component.translatable("lizard_core.quill.blank").withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.add(target.name().copy().withStyle(ChatFormatting.GRAY));
        if (stack.has(Quills.SEARCH.get())) tooltip.add(Component.translatable("lizard_core.quill.in_progress").withStyle(ChatFormatting.DARK_GRAY));
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }
}
