package gay.thehivemind.hexchanting.casting.spells

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getList
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadOffhandItem
import at.petrak.hexcasting.api.casting.mishaps.MishapOthersName
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.HexAPI
import gay.thehivemind.hexchanting.items.HexArrowItem
import gay.thehivemind.hexchanting.items.HexImbuedItem
import net.minecraft.world.item.ItemStack
import net.minecraft.server.level.ServerPlayer
import net.minecraft.network.chat.Component

// TODO: How to handle in circles
class OpImbueEquipment : SpellAction {
    override val argc = 1

    override fun execute(
        args: List<Iota>,
        env: CastingEnvironment
    ): SpellAction.Result {
        val patterns = args.getList(0, argc).toList()

        val (handStack) = env.getHeldItemToOperateOn {
            val hexHolder = HexAPI.instance().findHexHolder(it)
            it.item is HexImbuedItem && hexHolder != null
        }
            ?: throw MishapBadOffhandItem(
                ItemStack.EMPTY.copy(),
                Component.literal("amethyst equipment")
            ) // TODO: don't use a raw string

        val trueName = MishapOthersName.getTrueNameMishapFromArgs(env.world,patterns, env.castingEntity as? ServerPlayer)
        if (trueName != null)
            throw trueName

        val mediaCost = if (handStack.item is HexArrowItem) {
            // Arbitrary
            5 * MediaConstants.SHARD_UNIT
        } else {
            // A tool has 1200 durability == 120 dust == 12 charged
            // It costs 3 charged amethyst to craft
            // A cost of 9 thus makes it media neutral.
            9 * MediaConstants.CRYSTAL_UNIT
        }


        return SpellAction.Result(
            Spell(patterns, handStack),
            mediaCost,
            env.castingEntity?.let { listOf(ParticleSpray.burst(it.position(), 0.5)) } ?: listOf()
        )
    }

    private inner class Spell(val patterns: List<Iota>, val stack: ItemStack) : RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            val hexHolder = HexAPI.instance().findHexHolder(stack) ?: return
            hexHolder.writeHex(patterns, env.pigment, 0)
        }
    }
}