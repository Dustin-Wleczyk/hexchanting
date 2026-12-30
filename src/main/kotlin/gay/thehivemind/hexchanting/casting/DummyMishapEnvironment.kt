package gay.thehivemind.hexchanting.casting

import at.petrak.hexcasting.api.casting.eval.MishapEnvironment
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.phys.Vec3

// TODO: Some mishaps could be applied to living entities
class DummyMishapEnvironment(world: ServerLevel?) : MishapEnvironment(world, null) {
    override fun yeetHeldItemsTowards(targetPos: Vec3?) {
    }

    override fun dropHeldItems() {
    }

    override fun drown() {
    }

    override fun damage(healthProportion: Float) {
    }

    override fun removeXp(amount: Int) {
    }

    override fun nauseate(ticks:Int) {}

    override fun blind(ticks: Int) {
    }
}