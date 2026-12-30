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
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEntityMixin {
 @Unique private boolean triggeredCastForCurrentFall;
 @Inject(method="checkFallDamage",at=@At("TAIL")) private void triggerBoots(double delta,boolean ground,BlockState state,BlockPos pos,CallbackInfo ci){var p=(ServerPlayer)(Object)this;if(!ground&&!triggeredCastForCurrentFall&&delta<0&&p.fallDistance>1.5&&!p.isFallFlying()){var stack=p.getItemBySlot(EquipmentSlot.FEET);if(stack.getItem() instanceof HexArmorItem armor&&armor.getType()==ArmorType.BOOTS){armor.castOnFall(stack,p.fallDistance,p);triggeredCastForCurrentFall=true;}}else if(ground||(delta>0&&p.fallDistance==0))triggeredCastForCurrentFall=false;}
 @WrapMethod(method="die") private void triggerLeggings(DamageSource source,Operation<Void> original){var p=(ServerPlayer)(Object)this;var stack=p.getItemBySlot(EquipmentSlot.LEGS);var item=stack.getItem();original.call(source);if(item instanceof HexArmorItem armor&&armor.getType()==ArmorType.LEGGINGS)armor.castOnDeath(stack,source,p);}
}
