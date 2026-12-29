package lizard_core.client;

import lizard_core.LizardCore;
import lizard_core.tweaks.MetalCogwheels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;

public final class CogwheelSprites {
    private CogwheelSprites() {}

    public static TextureAtlasSprite teeth(BlockState material) {
        return find(material, "");
    }

    public static TextureAtlasSprite hub(BlockState material) {
        return find(material, "_hub");
    }

    private static TextureAtlasSprite find(BlockState material, String suffix) {
        String metal = MetalCogwheels.nameOf(material);
        if (metal == null) return null;
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(LizardCore.id("block/cogwheel/" + metal + suffix));
        return sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation()) ? null : sprite;
    }
}
