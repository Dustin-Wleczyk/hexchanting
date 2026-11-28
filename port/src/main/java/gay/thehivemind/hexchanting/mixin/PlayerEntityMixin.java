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
import gay.thehivemind.hexchanting.Hexchanting;
import gay.thehivemind.hexchanting.HexchantingTags;
import net.minecraft.world.entity.player.Player;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
@Mixin(Player.class)
public abstract class PlayerEntityMixin {
 @Inject(method="actuallyHurt",at=@At("HEAD")) private void triggerBefore(ServerLevel level,DamageSource source,float amount,CallbackInfo ci){if(!Hexchanting.getCONFIG().getApplyDamageBeforeChestplateTrigger())trigger(level,source,amount);}
 @WrapOperation(method="actuallyHurt",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/player/Player;setHealth(F)V")) private void triggerAfter(Player player,float health,Operation<Void> original,ServerLevel level,DamageSource source){float damage=player.getHealth()-health;original.call(player,health);if(Hexchanting.getCONFIG().getApplyDamageBeforeChestplateTrigger())trigger(level,source,damage);}
 @Unique private void trigger(ServerLevel level,DamageSource source,float amount){var p=(Player)(Object)this;if(p.isInvulnerableTo(level,source)||source.is(HexchantingTags.INSTANCE.getBYPASS_ARMOUR()))return;var stack=p.getItemBySlot(EquipmentSlot.CHEST);if(stack.getItem() instanceof HexArmorItem armor&&armor.getType()==ArmorType.CHESTPLATE)armor.castOnHit(stack,source,amount,p);}
}
