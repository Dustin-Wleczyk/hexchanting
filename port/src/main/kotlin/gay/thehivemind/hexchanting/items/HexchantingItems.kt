package gay.thehivemind.hexchanting.items
import gay.thehivemind.hexchanting.items.tools.*
import gay.thehivemind.hexchanting.items.armour.*
import net.minecraft.world.item.*
import net.minecraft.world.item.equipment.ArmorType
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredRegister
object HexchantingItems {
 val ITEMS=DeferredRegister.createItems("hexchanting")
 @JvmField val HEX_ARROW=ITEMS.registerItem("amethyst_arrow",java.util.function.Function { HexArrowItem(it) })
 val tools=listOf(
 ITEMS.registerItem("amethyst_axe",java.util.function.Function { HexAxe(HexToolMaterials.AMETHYST,5f,-3f,it) }),
 ITEMS.registerItem("amethyst_hoe",java.util.function.Function { HexHoe(HexToolMaterials.AMETHYST,-3,0f,it) }),
 ITEMS.registerItem("amethyst_pickaxe",java.util.function.Function { HexPickaxe(HexToolMaterials.AMETHYST,1,-2.8f,it) }),
 ITEMS.registerItem("amethyst_shovel",java.util.function.Function { HexShovel(HexToolMaterials.AMETHYST,1.5f,-3f,it) }),
 ITEMS.registerItem("amethyst_sword",java.util.function.Function { HexSword(HexToolMaterials.AMETHYST,3,-2.4f,it) }))
 val armor=listOf(ArmorType.HELMET,ArmorType.CHESTPLATE,ArmorType.LEGGINGS,ArmorType.BOOTS).map { type -> ITEMS.registerItem("amethyst_"+type.serializedName,java.util.function.Function { HexArmorItem(AmethystArmourMaterial.MATERIAL,type,it) }) }
 fun init(bus:IEventBus){ITEMS.register(bus);bus.addListener { e:net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent -> if(e.tabKey==CreativeModeTabs.COMBAT){e.accept(HEX_ARROW.get());armor.forEach { e.accept(it.get()) };e.accept(tools.last().get())}else if(e.tabKey==CreativeModeTabs.TOOLS_AND_UTILITIES)tools.dropLast(1).forEach { e.accept(it.get()) } }}
}
