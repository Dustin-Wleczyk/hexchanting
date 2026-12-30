package gay.thehivemind.hexchanting.mixin;

import gay.thehivemind.hexchanting.entities.HexchantingEntities;
import java.util.Optional;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityType.class)
abstract class LegacyArrowEntityTypeMixin {
    // The original subclass used vanilla's arrow type, including its saved entity ID.
    @Inject(method = "by", at = @At("RETURN"), cancellable = true)
    private static void hexchanting$restoreOriginalSpellArrow(ValueInput input,
            CallbackInfoReturnable<Optional<EntityType<?>>> result) {
        if (result.getReturnValue().isPresent() && input.getStringOr("id", "").equals("minecraft:arrow")
                && input.getLong("hexchanting:media").isPresent()) {
            result.setReturnValue(Optional.of(HexchantingEntities.ARROW.get()));
        }
    }
}
