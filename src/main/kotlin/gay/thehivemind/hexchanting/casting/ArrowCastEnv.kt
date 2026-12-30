package gay.thehivemind.hexchanting.casting

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.MishapEnvironment
import at.petrak.hexcasting.api.casting.eval.env.PlayerBasedMishapEnv
import at.petrak.hexcasting.api.pigment.FrozenPigment
import at.petrak.hexcasting.api.HexAPI
import gay.thehivemind.hexchanting.entities.HexArrowEntity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.ServerLevel
import net.minecraft.network.chat.Component
import net.minecraft.world.InteractionHand
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.GameType
import java.util.function.Predicate
import kotlin.math.max

class ArrowCastEnv(world: ServerLevel?, private val arrow: HexArrowEntity) : CastingEnvironment(world) {
    private val AMBIT_RADIUS = 4.0
    private val shooter = arrow.owner
    private val pigment = arrow.pigment

    /**
     * Gets the caster. Can be null if [.getCaster] is also null
     *
     * @return the entity casting
     */
    override fun getCastingEntity(): LivingEntity? {
        return shooter as? LivingEntity
    }

    @Deprecated(
        "Deprecated in Hex Casting",
        ReplaceWith("getCastingEntity()")
    )
    fun getCaster(): ServerPlayer? {
        return shooter as? ServerPlayer
    }

    override fun getMishapEnvironment(): MishapEnvironment {
        if (shooter is ServerPlayer) {
            return PlayerBasedMishapEnv(shooter)
        }
        return DummyMishapEnvironment(world)
    }

    override fun mishapSprayPos(): Vec3 {
        return shooter?.position() ?: arrow.position()
    }

    /**
     * Attempt to extract the given amount of media. Returns the amount of media left in the cost.
     *
     *
     * If there was enough media found, it will return less or equal to zero; if there wasn't, it will be
     * positive.
     */
    override fun extractMediaEnvironment(cost: Long, simulate: Boolean): Long {
        val remainingCost = cost - arrow.getMedia()
        if (!simulate) {
            arrow.setMedia(max(arrow.getMedia() - cost, 0))
        }
        return remainingCost
    }

    /**
     * Get if the vec is close enough, to the arrow ...
     * Doesn't take into account being out of the *world*.
     */
    override fun isVecInRangeEnvironment(vec: Vec3): Boolean {
        return vec.distanceToSqr(arrow.position()) <= AMBIT_RADIUS * AMBIT_RADIUS + 0.00000000001
    }

    /**
     * Return whether the shooter can edit blocks at the given permission (i.e. not adventure mode, etc.)
     */
    override fun hasEditPermissionsAtEnvironment(pos: BlockPos): Boolean {
        if (shooter is ServerPlayer) {
            return shooter.gameMode.gameModeForPlayer != GameType.ADVENTURE && world.mayInteract(shooter, pos)
        }
        return false // just to be safe
    }

    override fun getCastingHand(): InteractionHand {
        return InteractionHand.MAIN_HAND
    }

    /**
     * Get all the item stacks this env can use.
     */
    override fun getUsableStacks(mode: StackDiscoveryMode?): MutableList<ItemStack> {
        if (shooter is ServerPlayer) {
            return getUsableStacksForPlayer(mode, null, shooter)
        }
        return mutableListOf()
    }

    /**
     * Get the primary/secondary item stacks this env can use (i.e. main hand and offhand for the player).
     */
    override fun getPrimaryStacks(): MutableList<HeldItemInfo> {
        if (shooter is ServerPlayer) {
            return getPrimaryStacksForPlayer(castingHand, shooter)
        }
        return mutableListOf()
    }

    /**
     * Attempt to replace the first stack found which matches the predicate with the stack to replace with.
     *
     * @return whether it was successful.
     */
    override fun replaceItem(stackOk: Predicate<ItemStack>?, replaceWith: ItemStack?, hand: InteractionHand?): Boolean {
        if (shooter is ServerPlayer) {
            return replaceItemForPlayer(stackOk, replaceWith, hand, shooter)
        }
        return false
    }

    override fun getPigment(): FrozenPigment {
        if (pigment != null) {
            return pigment
        } else if (shooter is ServerPlayer) {
            return HexAPI.instance().getPigment(shooter)
        }
        return FrozenPigment.DEFAULT.get()
    }

    override fun setPigment(pigment: FrozenPigment?): FrozenPigment? {
        return null
    }

    override fun produceParticles(particles: ParticleSpray, pigment: FrozenPigment) {
        particles.sprayParticles(this.world, pigment)
    }

    override fun printMessage(message: Component?) {
        if (shooter is ServerPlayer) {
            message?.let { shooter.sendSystemMessage(it) }
        }
    }
}