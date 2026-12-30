package gay.thehivemind.hexchanting

import gay.thehivemind.hexchanting.Hexchanting.Companion.MOD_ID
import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.resources.Identifier

object HexchantingTags {
    val BYPASS_ARMOUR = TagKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "bypasses_armour_trigger"))
}