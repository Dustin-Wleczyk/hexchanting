package gay.thehivemind.hexchanting.entities

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.pigment.FrozenPigment
import com.mojang.serialization.Codec
import gay.thehivemind.hexchanting.items.LegacyEquipmentImport
import java.util.NoSuchElementException
import gay.thehivemind.hexchanting.casting.ArrowCastEnv
import gay.thehivemind.hexchanting.items.HexArrowItem
import gay.thehivemind.hexchanting.items.HexchantingItems.HEX_ARROW
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.arrow.Arrow
import net.minecraft.world.item.ItemStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.Tag
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3
import net.minecraft.world.level.Level

class HexArrowEntity(type:net.minecraft.world.entity.EntityType<out HexArrowEntity>,world:Level):Arrow(type,world) {
    constructor(world:Level,owner:LivingEntity,stack:ItemStack,weapon:ItemStack?):this(HexchantingEntities.ARROW.get(),world){
        setOwner(owner);setPos(owner.x,owner.eyeY-.1,owner.z);setPickupItemStack(stack.copy())
        patterns=stack.get(at.petrak.hexcasting.common.lib.HexDataComponents.HEX_HOLDER_PATTERNS.get())?:listOf()
        pigment=(stack.item as? HexArrowItem)?.getPigment(stack)
        if(weapon!=null&&!weapon.isEmpty){this.firedFromWeapon=weapon.copy();if(world is ServerLevel)setPierceLevel(net.minecraft.world.item.enchantment.EnchantmentHelper.getPiercingCount(world,weapon,stack).toByte())}
    }
    private var patterns: List<Iota> = emptyList()
    private var unreadableProgram: Tag? = null
    private var unreadablePigment: Tag? = null
    var pigment:FrozenPigment?=FrozenPigment.DEFAULT.get()
    private var media:Long=MAX_MEDIA
    fun getMedia()=media
    fun setMedia(value:Long){media=value.coerceIn(0,MAX_MEDIA)}
    override fun doPostHurtEffects(target:LivingEntity){super.doPostHurtEffects(target);cast(target,null)}
    override fun onHitBlock(hit:BlockHitResult){super.onHitBlock(hit);cast(null,hit.blockPos)}
    override fun addAdditionalSaveData(output: ValueOutput) {
        super.addAdditionalSaveData(output)
        val originalProgram = unreadableProgram
        if (originalProgram != null) output.store(PROGRAM_TAG, RAW_TAG, originalProgram)
        else output.store(PROGRAM_TAG, PROGRAM_CODEC, patterns)
        val originalPigment = unreadablePigment
        if (originalPigment != null) output.store(PIGMENT_TAG, RAW_TAG, originalPigment)
        else pigment?.let { output.store(PIGMENT_TAG, FrozenPigment.CODEC, it) }
        output.putLong(MEDIA_TAG, media)
    }

    override fun readAdditionalSaveData(input: ValueInput) {
        super.readAdditionalSaveData(input)
        setMedia(input.getLongOr(MEDIA_TAG, MAX_MEDIA))
        val world = level() as? ServerLevel ?: return
        val rawProgram = input.read(PROGRAM_TAG, RAW_TAG).orElse(null)
        if (rawProgram is ListTag && rawProgram.any { it is CompoundTag && it.contains("hexcasting:type") }) {
            patterns = try {
                LegacyEquipmentImport.readProgram(rawProgram)
            } catch (_: IllegalArgumentException) {
                emptyList()
            } catch (_: NoSuchElementException) {
                emptyList()
            }
            unreadableProgram = rawProgram.takeIf { patterns.isEmpty() }
        } else {
            patterns = input.read(PROGRAM_TAG, PROGRAM_CODEC).orElse(emptyList())
            unreadableProgram = rawProgram?.takeIf { it !is ListTag }
        }
        val rawPigment = input.read(PIGMENT_TAG, RAW_TAG).orElse(null)
        val stack = (rawPigment as? CompoundTag)?.getCompound("stack")?.orElse(null)
        if (stack?.contains("Count") == true) {
            pigment = try {
                LegacyEquipmentImport.readPigment(rawPigment as CompoundTag, world)
            } catch (_: IllegalArgumentException) {
                null
            } catch (_: NoSuchElementException) {
                null
            }
            unreadablePigment = rawPigment.takeIf { pigment == null }
        } else {
            pigment = input.read(PIGMENT_TAG, FrozenPigment.CODEC).orElse(null)
            unreadablePigment = rawPigment?.takeIf { it !is CompoundTag }
        }
    }

    private fun cast(target: LivingEntity?, position: BlockPos?) {
        if (level().isClientSide || unreadableProgram != null) {
            return
        }
        val serverWorld = level() as? ServerLevel ?: return
        val env = ArrowCastEnv(serverWorld, this)

        // Create empty casting image
        var castingImage = CastingImage()
        // prepare stack
        val castingStack = castingImage.stack.toMutableList()
//        castingStack.add(ListIota(patterns))
        castingStack.add(EntityIota(this))
        if (target != null) {
            castingStack.add(EntityIota(target))
        }
        if (position != null) {
            castingStack.add(Vec3Iota(net.minecraft.world.phys.Vec3.atCenterOf(position)))
        }
        castingImage = castingImage.copy(stack = at.petrak.hexcasting.api.utils.TreeList.from(castingStack))

        val vm = CastingVM(castingImage, env)
        val clientView = vm.queueExecuteAndWrapIotas(patterns, serverWorld)

        // We'll probably want to do something more subtle in future but this will work for now
        if (clientView.resolutionType.success) {
            ParticleSpray(position(), Vec3(0.0, 1.5, 0.0), 0.4, Math.PI / 3, 30).sprayParticles(serverWorld, env.pigment)
        }
    }

    override fun getPickupItem(): ItemStack {
        return ItemStack.EMPTY
    }

    // TODO: Is this working?
    override fun getColor(): Int {
        return 9267916
    }

    companion object {
        private const val PROGRAM_TAG = "hexchanting:program"
        private const val PIGMENT_TAG = "hexchanting:pigment"
        private const val MEDIA_TAG = "hexchanting:media"
        private const val MAX_MEDIA = MediaConstants.SHARD_UNIT
        private val PROGRAM_CODEC = IotaType.TYPED_CODEC.listOf()
        private val RAW_TAG: Codec<Tag> = Codec.PASSTHROUGH.xmap(
            { it.convert(NbtOps.INSTANCE).value },
            { com.mojang.serialization.Dynamic(NbtOps.INSTANCE, it) },
        )
    }
}