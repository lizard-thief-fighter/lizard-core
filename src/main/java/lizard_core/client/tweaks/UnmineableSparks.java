package lizard_core.client.tweaks;

import lizard_core.Features;
import lizard_core.LizardCore;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;

@EventBusSubscriber(modid = LizardCore.MOD_ID, value = Dist.CLIENT)
public final class UnmineableSparks {
    private UnmineableSparks() {}

    @SubscribeEvent
    public static void onAttack(InputEvent.InteractionKeyMappingTriggered event) {
        if (!Features.on("unmineable_sparks")) return;
        if (!event.isAttack()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.player.isCreative()) return;
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;

        Player player = mc.player;
        Level level = mc.level;
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!needsStrongerTool(state, player.getMainHandItem())) return;

        event.setSwingHand(false);
        event.setCanceled(true);
        if (player.getAttackStrengthScale(0F) < 1.0F) return;
        player.resetAttackStrengthTicker();
        player.swing(event.getHand());
        sparks(level, pos, hit.getDirection(), player);
        SoundType sounds = state.getSoundType();
        for (int i = 0; i < 3; i++) {
            level.playSound(player, pos, sounds.getBreakSound(), player.getSoundSource(),
                sounds.getVolume() * 0.8F, sounds.getPitch() * (0.9F + player.getRandom().nextFloat() * 0.2F));
        }
    }

    private static boolean needsStrongerTool(BlockState state, ItemStack held) {
        if (!state.requiresCorrectToolForDrops()) return false;
        if (held.isEmpty() || !(held.getItem() instanceof TieredItem)) return false;
        if (held.isCorrectToolForDrops(state)) return false;

        return held.getDestroySpeed(state) > 1.0F;
    }

    private static void sparks(Level level, BlockPos pos, Direction face, Player player) {
        Vec3 hit = Vec3.atCenterOf(pos).add(Vec3.atLowerCornerOf(face.getNormal()).scale(0.5));
        var r = player.getRandom();
        for (int i = 0; i < 12; i++) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                hit.x + r.nextGaussian() * 0.1, hit.y + r.nextGaussian() * 0.1, hit.z + r.nextGaussian() * 0.1,
                r.nextGaussian() * 0.12, 0.08 + r.nextDouble() * 0.2, r.nextGaussian() * 0.12);
        }
    }
}
