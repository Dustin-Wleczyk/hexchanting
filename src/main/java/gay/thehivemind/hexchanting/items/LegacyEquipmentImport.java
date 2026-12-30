package gay.thehivemind.hexchanting.items;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.casting.eval.vm.LegacyContinuationNbt;
import at.petrak.hexcasting.api.casting.iota.BooleanIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.casting.iota.ListIota;
import at.petrak.hexcasting.api.casting.iota.NullIota;
import at.petrak.hexcasting.api.casting.iota.Vec3Iota;
import at.petrak.hexcasting.api.pigment.FrozenPigment;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.commands.Commands;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public final class LegacyEquipmentImport {
    private static final int ORIGINAL_DATA_VERSION = 3465;
    private static final String PROGRAM = "patterns";
    private static final String PIGMENT = "pigment";

    private LegacyEquipmentImport() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("hexchanting").then(Commands.literal("import_equipment")
                .executes(context -> {
                    var source = context.getSource();
                    var stack = source.getPlayerOrException().getMainHandItem();
                    var data = stack.get(DataComponents.CUSTOM_DATA);
                    if (!(stack.getItem() instanceof HexImbuedItem equipment) || data == null
                            || equipment.hasHex(stack) || stack.has(HexDataComponents.PIGMENT.get())) {
                        source.sendFailure(Component.translatable("commands.hexchanting.import_equipment.expected"));
                        return 0;
                    }

                    var old = data.copyTag();
                    List<Iota> program;
                    FrozenPigment pigment;
                    try {
                        program = readProgram(old.get(PROGRAM));
                        pigment = old.contains(PIGMENT) ? readPigment(old.getCompound(PIGMENT).orElseThrow(), source.getLevel())
                                : FrozenPigment.DEFAULT.get();
                    } catch (IllegalArgumentException | NoSuchElementException invalid) {
                        source.sendFailure(Component.translatable("commands.hexchanting.import_equipment.unsupported"));
                        return 0;
                    }

                    equipment.writeHex(stack, program, pigment, 0);
                    old.remove(PROGRAM);
                    old.remove(PIGMENT);
                    if (old.isEmpty()) stack.remove(DataComponents.CUSTOM_DATA);
                    else CustomData.set(DataComponents.CUSTOM_DATA, stack, old);
                    source.sendSuccess(() -> Component.translatable("commands.hexchanting.import_equipment.done"), false);
                    return 1;
                })));
    }

    public static List<Iota> readProgram(Tag tag) {
        var program = new ProgramReader().readList(tag, 0);
        if (IotaType.isTooLargeToSerialize(program)) throw new IllegalArgumentException("Oversized program");
        return program;
    }

    public static FrozenPigment readPigment(CompoundTag legacy, ServerLevel level) {
        if (legacy.isEmpty()) return FrozenPigment.DEFAULT.get();
        var owner = legacy.read("owner", UUIDUtil.CODEC).orElseThrow();
        var rawItem = legacy.getCompound("stack").orElseThrow();
        var fixed = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, rawItem),
                ORIGINAL_DATA_VERSION, SharedConstants.getCurrentVersion().dataVersion().version());
        var ops = RegistryOps.create(NbtOps.INSTANCE, level.registryAccess());
        var pigment = ItemStack.CODEC.parse(ops, fixed.getValue()).result().orElseThrow();
        if (HexAPI.instance().findPigment(pigment, owner) == null) throw new IllegalArgumentException("Unsupported pigment");
        return new FrozenPigment(pigment, owner);
    }

    private static final class ProgramReader {
        private int size;

        List<Iota> readList(Tag input, int depth) {
            if (depth >= IotaType.MAX_SERIALIZATION_DEPTH) throw new IllegalArgumentException("Oversized nested program");
            var output = new ArrayList<Iota>();
            for (var raw : LegacyContinuationNbt.requireList(input, "original equipment program")) {
                if (++size >= IotaType.MAX_SERIALIZATION_TOTAL || !(raw instanceof CompoundTag datum)) {
                    throw new IllegalArgumentException("Invalid original equipment instruction");
                }
                var type = datum.getString("hexcasting:type").orElseThrow();
                var value = datum.get("hexcasting:data");
                if (value == null) throw new IllegalArgumentException("Missing original instruction payload");
                output.add(switch (type) {
                    case "hexcasting:pattern", "hexcasting:double" -> readScalar(datum);
                    case "hexcasting:vec3" -> readVector(value);
                    case "hexcasting:list" -> new ListIota(readList(value, depth + 1));
                    case "hexcasting:boolean" -> {
                        if (!(value instanceof ByteTag bool)) throw new IllegalArgumentException("Invalid original boolean");
                        yield new BooleanIota(bool.asBoolean().orElseThrow());
                    }
                    case "hexcasting:null" -> new NullIota();
                    default -> throw new IllegalArgumentException("Unsupported original instruction type");
                });
            }
            return output;
        }

        private static Iota readScalar(CompoundTag datum) {
            var singleton = new ListTag();
            singleton.add(datum);
            return IotaType.TYPED_CODEC.parse(NbtOps.INSTANCE, LegacyContinuationNbt.iotas(singleton).get(0))
                    .result().orElseThrow();
        }

        private static Vec3Iota readVector(Tag value) {
            Vec3 point;
            if (value instanceof LongArrayTag packed && packed.size() == 3) {
                var coordinates = packed.getAsLongArray();
                point = new Vec3(Double.longBitsToDouble(coordinates[0]), Double.longBitsToDouble(coordinates[1]),
                        Double.longBitsToDouble(coordinates[2]));
            } else if (value instanceof CompoundTag fields) {
                point = new Vec3(fields.getDouble("x").orElseThrow(), fields.getDouble("y").orElseThrow(),
                        fields.getDouble("z").orElseThrow());
            } else {
                throw new IllegalArgumentException("Invalid original vector");
            }
            if (!Double.isFinite(point.x) || !Double.isFinite(point.y) || !Double.isFinite(point.z)) {
                throw new IllegalArgumentException("Non-finite original vector");
            }
            return new Vec3Iota(point);
        }
    }
}
