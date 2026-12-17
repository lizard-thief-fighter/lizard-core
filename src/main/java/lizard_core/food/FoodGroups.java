package lizard_core.food;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lizard_core.LizardCore;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.Registries;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public final class FoodGroups {
    private FoodGroups() {}

    private static final Logger LOGGER = LogUtils.getLogger();
    static final String[] NAMES = {"invigorating", "hearty", "wholesome"};
    private static final ChatFormatting[] COLORS = {ChatFormatting.YELLOW, ChatFormatting.RED, ChatFormatting.GREEN};
    private static final List<TagKey<Item>> TAGS = List.of(
        TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("espresso", NAMES[0])),
        TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("espresso", NAMES[1])),
        TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("espresso", NAMES[2])));
    private static final String MHH_REGEN_LINE = "gui.melancholic_hunger.regeneration_tooltip.template";

    record Lock(int group, int food) {
        static final Codec<Lock> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("group").forGetter(Lock::group),
            Codec.INT.fieldOf("food").forGetter(Lock::food)).apply(i, Lock::new));
    }

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, LizardCore.MOD_ID);
    private static final Supplier<AttachmentType<List<Lock>>> LOCKS = ATTACHMENTS.register("food_group_locks", () ->
        AttachmentType.<List<Lock>>builder(() -> new ArrayList<>())
            .serialize(Lock.CODEC.listOf().xmap(ArrayList::new, l -> l))
            .build());

    record Sync(int mask) implements CustomPacketPayload {
        static final Type<Sync> TYPE = new Type<>(LizardCore.id("food_group_locks"));
        static final StreamCodec<ByteBuf, Sync> CODEC = ByteBufCodecs.VAR_INT.map(Sync::new, Sync::mask);
        @Override public Type<Sync> type() { return TYPE; }
    }

    private static int clientMask;

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        modBus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1").playToClient(Sync.TYPE, Sync.CODEC,
            (p, ctx) -> ctx.enqueueWork(() -> clientMask = p.mask())));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, FoodGroups::onTooltip);
        if (!Mhh.load()) return;
        NeoForge.EVENT_BUS.addListener(FoodGroups::onRightClick);
        NeoForge.EVENT_BUS.addListener(FoodGroups::onStart);
        NeoForge.EVENT_BUS.addListener(FoodGroups::onFinish);
        NeoForge.EVENT_BUS.addListener(FoodGroups::onTick);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> sync(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> sync(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> sync(e.getEntity()));
    }

    static int groupOf(ItemStack stack) {
        for (int i = 0; i < TAGS.size(); i++) if (stack.is(TAGS.get(i))) return i;
        return -1;
    }

    private static int mask(Player player) {
        if (player.level().isClientSide) return clientMask;
        int m = 0;
        for (Lock l : player.getData(LOCKS)) m |= 1 << l.group();
        return m;
    }

    private static boolean locked(Player player, ItemStack stack) {
        if (stack.getFoodProperties(player) == null) return false;
        int g = groupOf(stack);
        return g >= 0 && (mask(player) & 1 << g) != 0;
    }

    private static void onRightClick(PlayerInteractEvent.RightClickItem e) {
        if (!locked(e.getEntity(), e.getItemStack())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.PASS);
    }

    private static void onStart(LivingEntityUseItemEvent.Start e) {
        if (e.getEntity() instanceof Player player && locked(player, e.getItem())) e.setCanceled(true);
    }

    private static void onTooltip(ItemTooltipEvent e) {
        List<Component> lines = e.getToolTip();
        for (int i = 0; i < lines.size(); i++) {
            if (!(lines.get(i).getContents() instanceof TranslatableContents tc) || !tc.getKey().equals(MHH_REGEN_LINE)) continue;
            int g = groupOf(e.getItemStack());
            if (g < 0) lines.remove(i);
            else lines.set(i, Component.translatable("lizard_core.food_group." + NAMES[g] + ".tooltip").withStyle(COLORS[g]));
            return;
        }
    }

    private static void onFinish(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof ServerPlayer player)) return;
        ItemStack stack = e.getItem();
        FoodProperties food = stack.getFoodProperties(player);
        int g = groupOf(stack);
        if (food == null || g < 0) return;
        int id = food.hashCode();

        if (!Mhh.digesting(player).contains(id)) return;
        player.getData(LOCKS).add(new Lock(g, id));
        sync(player);
    }

    private static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer player) || player.tickCount % 10 != 0) return;
        if (!player.hasData(LOCKS)) return;
        List<Lock> locks = player.getData(LOCKS);
        if (locks.isEmpty()) return;
        Set<Integer> digesting = Mhh.digesting(player);
        if (locks.removeIf(l -> !digesting.contains(l.food()))) sync(player);
    }

    private static void sync(Player player) {
        if (player instanceof ServerPlayer sp) PacketDistributor.sendToPlayer(sp, new Sync(mask(sp)));
    }

    private static final class Mhh {
        static Method get, foodId;
        static Field foods;

        static boolean load() {
            try {
                Class<?> comp = Class.forName("antigers.melancholic_hunger.components.HealthRegenerationComponent");
                Class<?> consumed = Class.forName("antigers.melancholic_hunger.components.HealthRegenerationComponent$ConsumedFood");
                get = comp.getMethod("get", Player.class);
                foods = comp.getDeclaredField("consumedFoods");
                foods.setAccessible(true);
                foodId = consumed.getDeclaredMethod("getFoodComponentId");
                foodId.setAccessible(true);
                return true;
            } catch (ReflectiveOperationException | LinkageError ex) {
                LOGGER.info("lizard_core: melancholic hunger not found, food group locks off");
                return false;
            }
        }

        static Set<Integer> digesting(Player player) {
            Set<Integer> ids = new HashSet<>();
            try {
                Object comp = get.invoke(null, player);
                if (comp == null) return ids;
                for (Object f : (Collection<?>) foods.get(comp)) ids.add((Integer) foodId.invoke(f));
            } catch (ReflectiveOperationException ex) {
                LOGGER.error("lizard_core: cant read melancholic hunger regen", ex);
            }
            return ids;
        }
    }
}
