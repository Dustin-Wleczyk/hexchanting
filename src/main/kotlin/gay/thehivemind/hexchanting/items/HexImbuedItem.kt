package gay.thehivemind.hexchanting.items
import at.petrak.hexcasting.api.item.HexHolderItem
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.PatternIota
import at.petrak.hexcasting.api.pigment.FrozenPigment
import at.petrak.hexcasting.common.lib.HexDataComponents
import at.petrak.hexcasting.common.lib.hex.HexActions
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerLevel
import net.minecraft.network.chat.Component
interface HexImbuedItem:HexHolderItem {
 override fun hasHex(stack:ItemStack)=stack.has(HexDataComponents.HEX_HOLDER_PATTERNS.get())
 override fun getHex(stack:ItemStack,level:ServerLevel):MutableList<Iota>?=stack.get(HexDataComponents.HEX_HOLDER_PATTERNS.get())?.toMutableList()
 override fun writeHex(stack:ItemStack,program:MutableList<Iota>,pigment:FrozenPigment,media:Long){stack.set(HexDataComponents.HEX_HOLDER_PATTERNS.get(),program.toList());stack.set(HexDataComponents.PIGMENT.get(),pigment)}
 override fun clearHex(stack:ItemStack){stack.remove(HexDataComponents.HEX_HOLDER_PATTERNS.get());stack.remove(HexDataComponents.PIGMENT.get())}
 override fun getPigment(stack:ItemStack):FrozenPigment?=stack.get(HexDataComponents.PIGMENT.get())
 fun appendHexFlagToTooltip(stack:ItemStack,context:net.minecraft.world.item.Item.TooltipContext,builder:java.util.function.Consumer<Component>){
  if(!hasHex(stack)||stack.get(HexDataComponents.HEX_HOLDER_PATTERNS.get())?.isEmpty()==true)return
  val time=(context.level()?.gameTime?:50L)/5%814621
  val color=getPigment(stack)?.colorProvider?.getColor(time.toFloat(),net.minecraft.world.phys.Vec3(.3,.4,.5))?:16777215
  builder.accept(PatternIota(HexActions.EVAL.value().prototype()).display().copy().withColor(color))
 }
}
