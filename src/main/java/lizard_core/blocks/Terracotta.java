package lizard_core.blocks;

import java.util.List;
import lizard_core.LizardCore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Terracotta {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(LizardCore.MOD_ID);

    private record Color(String prefix, Block base) {}

    private static final List<Color> COLORS = List.of(
            new Color("", Blocks.TERRACOTTA),
            new Color("white_", Blocks.WHITE_TERRACOTTA),
            new Color("light_gray_", Blocks.LIGHT_GRAY_TERRACOTTA),
            new Color("gray_", Blocks.GRAY_TERRACOTTA),
            new Color("black_", Blocks.BLACK_TERRACOTTA),
            new Color("brown_", Blocks.BROWN_TERRACOTTA),
            new Color("red_", Blocks.RED_TERRACOTTA),
            new Color("orange_", Blocks.ORANGE_TERRACOTTA),
            new Color("yellow_", Blocks.YELLOW_TERRACOTTA),
            new Color("lime_", Blocks.LIME_TERRACOTTA),
            new Color("green_", Blocks.GREEN_TERRACOTTA),
            new Color("cyan_", Blocks.CYAN_TERRACOTTA),
            new Color("light_blue_", Blocks.LIGHT_BLUE_TERRACOTTA),
            new Color("blue_", Blocks.BLUE_TERRACOTTA),
            new Color("purple_", Blocks.PURPLE_TERRACOTTA),
            new Color("magenta_", Blocks.MAGENTA_TERRACOTTA),
            new Color("pink_", Blocks.PINK_TERRACOTTA));

    static {
        for (Color color : COLORS) stairs(color.prefix() + "terracotta_stairs", color.base());
        for (Color color : COLORS) {
            DeferredBlock<Block> bricks = BLOCKS.registerSimpleBlock(color.prefix() + "terracotta_bricks", BlockBehaviour.Properties.ofFullCopy(color.base()));
            LizardCore.ITEMS.registerSimpleBlockItem(bricks);
        }
        for (Color color : COLORS) stairs(color.prefix() + "terracotta_brick_stairs", color.base());
    }

    private Terracotta() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }

    private static void stairs(String name, Block base) {
        LizardCore.ITEMS.registerSimpleBlockItem(BLOCKS.registerBlock(name, p -> new StairBlock(base.defaultBlockState(), p), BlockBehaviour.Properties.ofFullCopy(base)));
    }
}
