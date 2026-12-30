package gay.thehivemind.hexchanting.entities
import net.minecraft.world.entity.*
import net.minecraft.core.registries.Registries
import net.minecraft.resources.*
import net.neoforged.neoforge.registries.DeferredRegister
object HexchantingEntities {
 val TYPES=DeferredRegister.create(Registries.ENTITY_TYPE,"hexchanting")
 @JvmField val ARROW=TYPES.register("hex_arrow",java.util.function.Supplier { EntityType.Builder.of(EntityType.EntityFactory<HexArrowEntity> { type,world -> HexArrowEntity(type,world) },MobCategory.MISC).sized(.5f,.5f).clientTrackingRange(4).updateInterval(20).build(ResourceKey.create(Registries.ENTITY_TYPE,Identifier.fromNamespaceAndPath("hexchanting","hex_arrow"))) })
}
