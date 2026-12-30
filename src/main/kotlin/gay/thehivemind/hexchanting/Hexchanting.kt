package gay.thehivemind.hexchanting

import gay.thehivemind.hexchanting.casting.HexchantingPatterns
import gay.thehivemind.hexchanting.config.HexchantingProperties
import gay.thehivemind.hexchanting.entities.HexchantingEntities
import gay.thehivemind.hexchanting.items.HexchantingItems
import gay.thehivemind.hexchanting.items.LegacyEquipmentImport
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.fml.loading.FMLPaths
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.RegisterCommandsEvent
import org.slf4j.LoggerFactory

@Mod(Hexchanting.MOD_ID)
class Hexchanting(bus: IEventBus) {
    init {
        CONFIG = HexchantingProperties.fromPath(FMLPaths.CONFIGDIR.get().resolve("hexchanting.properties"), true)
        HexchantingItems.init(bus)
        HexchantingEntities.TYPES.register(bus)
        HexchantingPatterns.init(bus)
        NeoForge.EVENT_BUS.addListener { event: RegisterCommandsEvent -> LegacyEquipmentImport.register(event) }
    }

    companion object {
        const val MOD_ID = "hexchanting"
        @JvmField val LOGGER = LoggerFactory.getLogger(MOD_ID)
        @JvmStatic lateinit var CONFIG: HexchantingProperties
    }
}
