package gay.thehivemind.hexchanting.items.armour
import net.minecraft.world.item.*
import net.minecraft.world.item.equipment.*
class HexArmorItem(material:ArmorMaterial,val type:ArmorType,settings:Item.Properties):Item(settings.humanoidArmor(material,type).repairable(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,net.minecraft.resources.Identifier.fromNamespaceAndPath("hexchanting","unrepairable")))),HexArmour {
 override fun appendHoverText(stack:ItemStack,context:Item.TooltipContext,display:net.minecraft.world.item.component.TooltipDisplay,builder:java.util.function.Consumer<net.minecraft.network.chat.Component>,flag:TooltipFlag){super.appendHoverText(stack,context,display,builder,flag);appendHexFlagToTooltip(stack,context,builder)}
}
