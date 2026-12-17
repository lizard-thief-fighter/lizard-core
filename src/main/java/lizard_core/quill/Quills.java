package lizard_core.quill;

import lizard_core.LizardCore;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import java.util.stream.Stream;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Quills {
    static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, LizardCore.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<QuillTarget>> TARGET = COMPONENTS.registerComponentType("quill_target",
            b -> b.persistent(QuillTarget.CODEC).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.fromCodec(QuillTarget.CODEC)));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<QuillSearch>> SEARCH = COMPONENTS.registerComponentType("quill_search",
            b -> b.persistent(QuillSearch.CODEC).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.fromCodec(QuillSearch.CODEC)));

    public static final DeferredItem<TravelersQuill> QUILL = LizardCore.ITEMS.registerItem("travelers_quill", TravelersQuill::new, new Item.Properties().stacksTo(1));

    public static final QuillTarget OUTPOST = QuillTarget.structureTag("outpost");
    public static final QuillTarget MONUMENT = QuillTarget.structureTag("monument");
    public static final List<QuillTarget> STRUCTURES = List.of(
            QuillTarget.structureTag("village"), QuillTarget.structureTag("shipwreck"), QuillTarget.structureTag("mineshaft"), QuillTarget.structureTag("ocean_ruin"),
            QuillTarget.structureTag("ruined_portal"), QuillTarget.structureTag("jungle_temple"), QuillTarget.structureTag("desert_temple"), OUTPOST);
    public static final List<QuillTarget> BIOMES = Stream.of("plains", "forest", "taiga", "swamp", "jungle", "savanna", "desert", "badlands",
            "mountain", "snowy", "beach", "ocean", "mushroom").map(QuillTarget::biomeTag).toList();
    public static final List<QuillTarget> RANDOM = Stream.concat(STRUCTURES.stream(), BIOMES.stream()).toList();

    public static void register(IEventBus modBus) {
        COMPONENTS.register(modBus);
        modBus.addListener(Quills::addToCreativeTabs);
        NeoForge.EVENT_BUS.addListener(Quills::trades);
        NeoForge.EVENT_BUS.addListener(Quills::wanderer);
    }

    private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() != CreativeModeTabs.TOOLS_AND_UTILITIES) return;
        e.accept(TravelersQuill.of(MONUMENT));
        for (QuillTarget t : RANDOM) e.accept(TravelersQuill.of(t));
    }

    private static void trades(VillagerTradesEvent e) {
        if (e.getType() != VillagerProfession.CARTOGRAPHER) return;
        e.getTrades().values().forEach(l -> l.removeIf(t -> t instanceof VillagerTrades.TreasureMapForEmeralds));
        e.getTrades().get(2).add((trader, rand) -> offer(TravelersQuill.of(OUTPOST), 10, 5));
        var three = e.getTrades().get(3);
        three.add((trader, rand) -> offer(TravelersQuill.of(MONUMENT), 13, 10));
        three.add((trader, rand) -> offer(TravelersQuill.of(random(rand)), 6 + rand.nextInt(6), 10));
    }

    private static void wanderer(WandererTradesEvent e) {
        e.getGenericTrades().add((trader, rand) -> new MerchantOffer(new ItemCost(Items.EMERALD, 8 + rand.nextInt(5)), TravelersQuill.of(random(rand)), 1, 1, 0.05f));
    }

    static QuillTarget random(RandomSource rand) {
        return RANDOM.get(rand.nextInt(RANDOM.size()));
    }

    private static MerchantOffer offer(net.minecraft.world.item.ItemStack quill, int emeralds, int xp) {
        return new MerchantOffer(new ItemCost(Items.EMERALD, emeralds), Optional.of(new ItemCost(Items.COMPASS)), quill, 12, xp, 0.2f);
    }
}
