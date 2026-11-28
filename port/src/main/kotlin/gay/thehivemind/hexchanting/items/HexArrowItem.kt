package gay.thehivemind.hexchanting.items
import net.minecraft.world.item.*
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import gay.thehivemind.hexchanting.entities.HexArrowEntity
class HexArrowItem(settings:Item.Properties):ArrowItem(settings),HexImbuedItem {
 override fun createArrow(world:Level,stack:ItemStack,shooter:LivingEntity,weapon:ItemStack?):net.minecraft.world.entity.projectile.arrow.AbstractArrow=HexArrowEntity(world,shooter,stack,weapon)
 override fun getMedia(stack:ItemStack)=0L
 override fun getMaxMedia(stack:ItemStack)=0L
 override fun setMedia(stack:ItemStack,media:Long){}
 override fun canProvideMedia(stack:ItemStack?)=false
 override fun canRecharge(stack:ItemStack?)=false
 override fun canDrawMediaFromInventory(stack:ItemStack?)=false
 override fun appendHoverText(stack:ItemStack,context:Item.TooltipContext,display:net.minecraft.world.item.component.TooltipDisplay,builder:java.util.function.Consumer<net.minecraft.network.chat.Component>,flag:TooltipFlag){super.appendHoverText(stack,context,display,builder,flag);appendHexFlagToTooltip(stack,context,builder)}
}
