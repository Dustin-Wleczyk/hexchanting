package gay.thehivemind.hexchanting.mixin;
import gay.thehivemind.hexchanting.items.armour.HexArmorItem;
import net.minecraft.world.entity.*;
import net.minecraft.server.level.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(Mob.class)
public abstract class MobEntityMixin {
 @Inject(method="setTarget",at=@At("HEAD")) private void triggerHelmetOnAggro(LivingEntity target,CallbackInfo ci){var self=(Mob)(Object)this;if(target!=self.getTarget()&&target instanceof ServerPlayer p){var stack=p.getItemBySlot(EquipmentSlot.HEAD);if(stack.getItem() instanceof HexArmorItem armor&&armor.getType()==ArmorType.HELMET)armor.castOnAggro(stack,self,p);}}
}
