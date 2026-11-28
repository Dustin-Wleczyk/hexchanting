package gay.thehivemind.hexchanting.casting
import at.petrak.hexcasting.api.HexRegistries
import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.math.*
import gay.thehivemind.hexchanting.casting.spells.OpImbueEquipment
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredRegister
object HexchantingPatterns {
 fun init(bus:IEventBus){ val r=DeferredRegister.create(HexRegistries.ACTION,"hexchanting");r.register("imbue_equipment",java.util.function.Supplier { ActionRegistryEntry(HexPattern.fromAngleString("dqaqdqaqdqaeadawadadawadadawa",HexDir.WEST),OpImbueEquipment()) });r.register(bus) }
}
