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
import gay.thehivemind.hexchanting.items.armour.HexShield;
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
 @Inject(method="applyItemBlocking",at=@At("RETURN")) private void triggerShield(ServerLevel level,DamageSource source,float amount,CallbackInfoReturnable<Float> cir){if(cir.getReturnValue()<=0)return;var self=(LivingEntity)(Object)this;var stack=self.getUseItem();if(stack.getItem() instanceof HexShield shield)shield.castOnHit(stack,source,amount,self);}
}
