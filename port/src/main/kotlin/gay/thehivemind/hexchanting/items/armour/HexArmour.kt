package gay.thehivemind.hexchanting.items.armour

import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.NullIota
import gay.thehivemind.hexchanting.items.HexHolderEquipment
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerPlayer

interface HexArmour : HexHolderEquipment {
    fun castOnHit(itemStack: ItemStack, damageSource: DamageSource, amount: Float, target: Entity) {
        if (target.level().isClientSide) return
        val player = target as? ServerPlayer ?: return
        scaffoldCasting(
            itemStack, player.level(), player, listOf(
            damageSource.entity?.let { EntityIota(it) } ?: NullIota(),
            damageSource.directEntity?.let { EntityIota(it) } ?: NullIota(),
            DoubleIota(amount.toDouble())
        ))
    }

    fun castOnFall(itemStack: ItemStack, distance: Double, target: Player) {
        if (target.level().isClientSide) return
        val player = target as? ServerPlayer ?: return
        scaffoldCasting(
            itemStack, player.level(), player, listOf(DoubleIota(distance))
        )
    }

    fun castOnDeath(itemStack: ItemStack, damageSource: DamageSource, target: Player) {
        if (target.level().isClientSide) return
        val player = target as? ServerPlayer ?: return
        scaffoldCasting(
            itemStack, player.level(), player, listOf(
                damageSource.entity?.let { EntityIota(it) } ?: NullIota(),
                damageSource.directEntity?.let { EntityIota(it) } ?: NullIota(),
            )
        )
    }

    fun castOnAggro(itemStack: ItemStack, mob: LivingEntity, player: ServerPlayer) {
        if (player.level().isClientSide) return
        scaffoldCasting(itemStack, player.level(), player, listOf(EntityIota(mob)))
    }
}