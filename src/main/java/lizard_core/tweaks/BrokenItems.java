package lizard_core.tweaks;

import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;

public final class BrokenItems {
    private BrokenItems() {}

    public static boolean isBroken(ItemStack stack) {
        int max = stack.getMaxDamage() - (stack.getItem() instanceof ElytraItem ? 1 : 0);
        return stack.isDamageableItem() && stack.getDamageValue() > 0 && stack.getDamageValue() >= max;
    }
}
