package gay.thehivemind.hexchanting.items.tools

import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import gay.thehivemind.hexchanting.items.HexHolderEquipment
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level

interface HexTool : HexHolderEquipment {
    fun castPostMine(
        stack: ItemStack?,
        world: Level?,
        state: BlockState?,
        pos: BlockPos?,
        miner: LivingEntity?
    ) {
        // I hate Java's nulls
        if (stack != null && world != null && !world.isClientSide && miner != null && pos != null) {
            val serverWorld = world as? ServerLevel
            val player = miner as? ServerPlayer
            if (serverWorld != null && player != null) {
                scaffoldCasting(stack, world, player, listOf(Vec3Iota(net.minecraft.world.phys.Vec3.atCenterOf(pos))))
            }
        }
    }

    fun castPostHit(stack: ItemStack?, target: LivingEntity?, attacker: LivingEntity?) {
        if (stack != null && target != null && attacker != null && !attacker.level().isClientSide) {
            val player = attacker as? ServerPlayer
            val world = player?.level()
            if (player != null && world != null) {
                scaffoldCasting(stack, world, player, listOf(EntityIota(target)))
            }
        }
    }
}