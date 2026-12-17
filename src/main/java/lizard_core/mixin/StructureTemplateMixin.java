package lizard_core.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import lizard_core.modifier.VillageRules;
import lizard_core.modifier.WorldModifiers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(StructureTemplate.class)
public abstract class StructureTemplateMixin {
    @WrapOperation(method = "addEntitiesToWorld", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;createEntityIgnoreException(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/nbt/CompoundTag;)Ljava/util/Optional;"))
    private Optional<Entity> lizard_core$villages(ServerLevelAccessor level, CompoundTag tag, Operation<Optional<Entity>> original) {
        Optional<Entity> made = original.call(level, tag);
        if (made.isEmpty()) return made;
        Entity e = made.get();
        if (!VillageRules.allowEntity(e.getType())) return Optional.empty();

        if (e.getType() == EntityType.ZOMBIE_VILLAGER && WorldModifiers.activeVillages() == WorldModifiers.Villages.LONELY) {
            Spider s = EntityType.SPIDER.create(level.getLevel());
            if (s != null) s.setPersistenceRequired();
            return Optional.ofNullable(s);
        }
        return made;
    }
}
