package lizard_core.tweaks;

import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import lizard_core.Features;
import lizard_core.LizardCore;
import lizard_core.mixin.toolbelt.SlotPositionAccessor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class Toolbelt {
    public static final DeferredItem<Item> TOOLBELT = LizardCore.ITEMS.registerSimpleItem("toolbelt", new Item.Properties().stacksTo(1));
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, LizardCore.MOD_ID);
    public static final Supplier<AttachmentType<Boolean>> WORN = ATTACHMENTS.register("toolbelt", () -> AttachmentType.builder(() -> false)
            .serialize(Codec.BOOL).copyOnDeath().sync(ByteBufCodecs.BOOL).build());

    public static final int FIRST_EXTRA = 46;
    public static final int[] EXTRA_CELLS = {2, 5, 6, 7, 8};

    private Toolbelt() {}

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        if (!Features.on("toolbelt")) return;
        NeoForge.EVENT_BUS.addListener(Toolbelt::onUse);
    }

    public static boolean worn(Player player) {
        return player != null && Features.on("toolbelt") && player.getData(WORN);
    }

    private static void onUse(PlayerInteractEvent.RightClickItem e) {
        ItemStack stack = e.getItemStack();
        if (!stack.is(TOOLBELT.get())) return;
        Player player = e.getEntity();
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide));
        if (player.level().isClientSide) return;
        if (player.getData(WORN)) return;
        player.setData(WORN, true);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
        layout(player.inventoryMenu, true);
    }

    private static void move(Slot slot, int x, int y) {
        ((SlotPositionAccessor) slot).lizard_core$setX(x);
        ((SlotPositionAccessor) slot).lizard_core$setY(y);
    }

    public static void layout(InventoryMenu menu, boolean worn) {
        if (menu.slots.size() < FIRST_EXTRA + EXTRA_CELLS.length) return;
        move(menu.getSlot(0), worn ? 124 : 154, worn ? 63 : 28);
        for (int i = 1; i < 5; i++) place(menu.getSlot(i), worn);
        for (int i = 0; i < EXTRA_CELLS.length; i++) place(menu.getSlot(FIRST_EXTRA + i), worn);
    }

    private static void place(Slot slot, boolean worn) {
        int cell = slot.getContainerSlot(), col = cell % 3, row = cell / 3;
        if (worn) move(slot, 106 + col * 18, 7 + row * 18);
        else move(slot, 98 + Math.min(col, 1) * 18, 18 + Math.min(row, 1) * 18);
    }

    public static final class GridSlot extends Slot {
        private final Player owner;

        public GridSlot(net.minecraft.world.Container container, int index, Player owner) {
            super(container, index, -2000, -2000);
            this.owner = owner;
        }

        @Override
        public boolean isActive() {
            return worn(owner);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return isActive();
        }

        @Override
        public boolean mayPickup(Player player) {
            return true;
        }
    }
}
