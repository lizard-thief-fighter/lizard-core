package lizard_core.mixin.client.tweaks;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import lizard_core.client.CogwheelSprites;
import lizard_core.tweaks.MetalCogwheels;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.kipti.bnb.content.decoration.cogwheel_material.CogwheelMaterialRenderer")
public class CogwheelMetalModelMixin {
    private static final String GENERATE = "generateModel(Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/client/resources/model/BakedModel;";
    private static final String RENDERER = "Lcom/kipti/bnb/content/decoration/cogwheel_material/CogwheelMaterialRenderer;";
    private static final String SPRITE_ON_SIDE = RENDERER + "getSpriteOnSide(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/Direction;)Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;";

    @ModifyExpressionValue(method = GENERATE, require = 0, at = @At(value = "INVOKE", target = RENDERER + "plankStateToWoodName(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/lang/String;"))
    private static String lizard_core$metalName(String wood, @Local(argsOnly = true) BlockState material) {
        return wood == null && MetalCogwheels.isMetal(material) ? "metal" : wood;
    }

    @WrapOperation(method = GENERATE, require = 0, at = @At(value = "INVOKE", target = RENDERER + "getStrippedLogBlockState(Ljava/lang/String;Ljava/lang/String;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private static BlockState lizard_core$metalTeeth(String namespace, String wood, Operation<BlockState> original, @Local(argsOnly = true) BlockState material) {
        return MetalCogwheels.isMetal(material) ? material : original.call(namespace, wood);
    }

    @ModifyExpressionValue(method = GENERATE, require = 0, at = @At(value = "INVOKE", ordinal = 0, target = SPRITE_ON_SIDE))
    private static TextureAtlasSprite lizard_core$teethTexture(TextureAtlasSprite original, @Local(argsOnly = true) BlockState material) {
        TextureAtlasSprite custom = CogwheelSprites.teeth(material);
        return custom == null ? original : custom;
    }

    @ModifyExpressionValue(method = GENERATE, require = 0, at = {
            @At(value = "INVOKE", ordinal = 1, target = SPRITE_ON_SIDE),
            @At(value = "INVOKE", ordinal = 2, target = SPRITE_ON_SIDE)})
    private static TextureAtlasSprite lizard_core$hubTexture(TextureAtlasSprite original, @Local(argsOnly = true) BlockState material) {
        TextureAtlasSprite custom = CogwheelSprites.hub(material);
        return custom == null ? original : custom;
    }
}
