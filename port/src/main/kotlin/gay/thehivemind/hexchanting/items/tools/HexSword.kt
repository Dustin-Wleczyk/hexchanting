package gay.thehivemind.hexchanting.items.tools
import net.minecraft.world.item.*
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.core.BlockPos
class HexSword(material:ToolMaterial,attackDamage:Int,attackSpeed:Float,settings:Item.Properties):Item(settings.sword(material,attackDamage.toFloat(),attackSpeed).repairable(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,net.minecraft.resources.Identifier.fromNamespaceAndPath("hexchanting","unrepairable")))),HexTool {
 override fun hurtEnemy(stack:ItemStack,target:LivingEntity,attacker:LivingEntity){castPostHit(stack,target,attacker);super.hurtEnemy(stack,target,attacker)}
 override fun appendHoverText(stack:ItemStack,context:Item.TooltipContext,display:net.minecraft.world.item.component.TooltipDisplay,builder:java.util.function.Consumer<net.minecraft.network.chat.Component>,flag:TooltipFlag){super.appendHoverText(stack,context,display,builder,flag);appendHexFlagToTooltip(stack,context,builder)}
}
