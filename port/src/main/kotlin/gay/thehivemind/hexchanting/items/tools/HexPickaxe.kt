package gay.thehivemind.hexchanting.items.tools
import net.minecraft.world.item.*
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.core.BlockPos
class HexPickaxe(material:ToolMaterial,attackDamage:Int,attackSpeed:Float,settings:Item.Properties):Item(settings.pickaxe(material,attackDamage.toFloat(),attackSpeed).repairable(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,net.minecraft.resources.Identifier.fromNamespaceAndPath("hexchanting","unrepairable")))),HexTool {
 override fun mineBlock(stack:ItemStack,world:Level,state:BlockState,pos:BlockPos,miner:LivingEntity):Boolean {castPostMine(stack,world,state,pos,miner);return super.mineBlock(stack,world,state,pos,miner)}
 override fun appendHoverText(stack:ItemStack,context:Item.TooltipContext,display:net.minecraft.world.item.component.TooltipDisplay,builder:java.util.function.Consumer<net.minecraft.network.chat.Component>,flag:TooltipFlag){super.appendHoverText(stack,context,display,builder,flag);appendHexFlagToTooltip(stack,context,builder)}
}
