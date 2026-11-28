package org.hexcasting.addons.acceptance;
import at.petrak.hexcasting.api.HexRegistries;
import at.petrak.hexcasting.api.casting.*;
import at.petrak.hexcasting.api.casting.arithmetic.Arithmetic;
import at.petrak.hexcasting.api.casting.eval.*;
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.*;
import at.petrak.hexcasting.api.casting.iota.*;
import at.petrak.hexcasting.api.casting.math.*;
import at.petrak.hexcasting.api.utils.TreeList;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.common.msgs.MsgNewSpellPatternS2C;
import gay.thehivemind.hexchanting.items.*;
import gay.thehivemind.hexchanting.items.armour.*;
import gay.thehivemind.hexchanting.entities.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.Blocks;
import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.pigment.FrozenPigment;
import at.petrak.hexcasting.common.lib.HexItems;
import net.minecraft.world.phys.Vec3;



import io.netty.buffer.Unpooled;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import java.nio.file.*;
import java.util.*;

@Mod("hexchanting_acceptance")
public final class HexchantingAcceptance {
 public HexchantingAcceptance(){NeoForge.EVENT_BUS.addListener((ServerStartedEvent e)->{e.getServer().overworld().setChunkForced(0,0,true);e.getServer().overworld().getChunk(0,0);});NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e)->{if(e.getServer().getTickCount()==10)started(new ServerStartedEvent(e.getServer()));});}
 static void check(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 @SuppressWarnings("unchecked") static Registry<ActionRegistryEntry> actions(){return (Registry<ActionRegistryEntry>)BuiltInRegistries.REGISTRY.getValue(HexRegistries.ACTION.identifier());}
 static HexPattern pattern(String id){var e=actions().getValue(Identifier.fromNamespaceAndPath("hexchanting",id));check(e!=null,"registered "+id);return e.prototype();}
 static CastingImage image(List<Iota> stack){return new CastingImage(TreeList.from(stack),0,TreeList.empty(),false,false,0,Map.of());}
 static CastingVM run(ServerPlayer p,CastingImage image,List<Iota> program,boolean success){var vm=new CastingVM(image,new StaffCastEnv(p,InteractionHand.MAIN_HAND));var result=vm.queueExecuteAndWrapIotas(program,p.level());check(result.getResolutionType().getSuccess()==success,"VM resolution "+result.getResolutionType()+" program="+program);return vm;}
 static CastingVM cast(ServerPlayer p,List<Iota> stack,HexPattern pattern,boolean success){return run(p,image(stack),List.of(new PatternIota(pattern)),success);}
 static Iota top(CastingVM vm){return vm.getImage().getStack().getLast();}
 static ListIota list(double... values){return new ListIota(Arrays.stream(values).mapToObj(v->(Iota)new DoubleIota(v)).toList());}
 static void numbers(Iota actual,double... expected){check(actual instanceof ListIota,"list result");var a=((ListIota)actual).getList();check(a.size()==expected.length,"list size "+a);for(int i=0;i<expected.length;i++)check(a.get(i).equals(new DoubleIota(expected[i])),"ordered list element "+i);}

 static ItemStack item(String id){return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("hexchanting",id)));}
 static PatternIota action(net.minecraft.core.Holder<ActionRegistryEntry> h){return new PatternIota(h.value().prototype());}
 static Vec3Iota pos(int x,int y,int z){return new Vec3Iota(new Vec3(x,y,z));}
 static void fund(ServerPlayer p){p.getInventory().clearContent();p.getInventory().setItem(9,new ItemStack(HexItems.CHARGED_AMETHYST.get(),64));}
 static void program(ItemStack s,List<Iota> program){((HexImbuedItem)s.getItem()).writeHex(s,new ArrayList<>(program),FrozenPigment.DEFAULT.get(),0);}
 static void marker(ServerLevel l,BlockPos pos){l.setBlockAndUpdate(pos,Blocks.STONE.defaultBlockState());}
 static void broken(ServerLevel l,BlockPos pos,String message){check(l.getBlockState(pos).isAir(),message);}
 void first(ServerPlayer p,ServerLevel l,Path dir)throws Exception {
  var pick=item("amethyst_pickaxe");var holder=(HexHolderEquipment)pick.getItem();check(pick.getMaxDamage()==1200,"original tool durability");check(!holder.canProvideMedia(pick)&&holder.canRecharge(pick)&&holder.canDrawMediaFromInventory(pick),"equipment media contract");
  fund(p);p.setItemInHand(InteractionHand.OFF_HAND,pick);var instructions=List.<Iota>of(action(HexActions.BREAK_BLOCK));
  cast(p,List.of(new ListIota(instructions)),pattern("imbue_equipment"),true);check(holder.hasHex(pick)&&holder.getHex(pick,l).size()==1,"actual imbue writes program components");check(p.getInventory().countItem(HexItems.CHARGED_AMETHYST.get())==55,"imbue costs nine charged amethyst");
  var ops=RegistryOps.create(NbtOps.INSTANCE,l.registryAccess());var saved=ItemStack.CODEC.encodeStart(ops,pick).getOrThrow();var restored=ItemStack.CODEC.parse(ops,saved).getOrThrow();check(((HexImbuedItem)restored.getItem()).hasHex(restored),"program survives item component codec");
  NbtIo.writeCompressed((CompoundTag)saved,dir.resolve("imbued-tool.dat"));
  p.setItemInHand(InteractionHand.MAIN_HAND,pick);p.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);var b=new BlockPos(4,80,4);marker(l,b);int before=p.getInventory().countItem(HexItems.CHARGED_AMETHYST.get());pick.getItem().mineBlock(pick,l,l.getBlockState(b),b,p);broken(l,b,"actual mining hook executes base break spell");check(p.getInventory().countItem(HexItems.CHARGED_AMETHYST.get())<before,"inventory pays before tool durability");
  p.getInventory().clearContent();p.setItemInHand(InteractionHand.MAIN_HAND,pick);int damage=pick.getDamageValue();marker(l,b);pick.getItem().mineBlock(pick,l,l.getBlockState(b),b,p);broken(l,b,"tool durability funds spell without inventory");check(pick.getDamageValue()>damage+1,"spell consumes extra durability");
  var noRepair=pick.get(net.minecraft.core.component.DataComponents.REPAIRABLE);check(noRepair!=null&&!noRepair.isValidRepairItem(new ItemStack(HexItems.CHARGED_AMETHYST.get())),"upstream cannot-repair behavior");
  var sword=item("amethyst_sword");var marker=new BlockPos(3,80,6);program(sword,List.of(action(HexActions.ESCAPE),pos(3,80,6),action(HexActions.BREAK_BLOCK)));fund(p);p.setItemInHand(InteractionHand.MAIN_HAND,sword);var pig=EntityTypes.PIG.create(l,EntitySpawnReason.COMMAND);pig.setPos(5,80,6);l.addFreshEntity(pig);marker(l,marker);sword.getItem().hurtEnemy(sword,pig,p);broken(l,marker,"actual sword attack hook");
  var helmet=item("amethyst_helmet");program(helmet,List.of(action(HexActions.ESCAPE),pos(3,80,6),action(HexActions.BREAK_BLOCK)));p.setItemSlot(EquipmentSlot.HEAD,helmet);marker(l,marker);pig.setTarget(p);broken(l,marker,"actual mob aggro helmet mixin");
  var chest=item("amethyst_chestplate");program(chest,List.of(action(HexActions.ESCAPE),pos(3,80,6),action(HexActions.BREAK_BLOCK)));p.setItemSlot(EquipmentSlot.CHEST,chest);marker(l,marker);check(p.hurtServer(l,l.damageSources().generic(),2),"fixture player accepts real damage");broken(l,marker,"actual damage chestplate mixin");
  var boots=item("amethyst_boots");program(boots,List.of(action(HexActions.ESCAPE),pos(3,80,6),action(HexActions.BREAK_BLOCK)));p.setItemSlot(EquipmentSlot.FEET,boots);marker(l,marker);p.fallDistance=3;var fall=ServerPlayer.class.getDeclaredMethod("checkFallDamage",double.class,boolean.class,net.minecraft.world.level.block.state.BlockState.class,BlockPos.class);fall.setAccessible(true);fall.invoke(p,-.2,false,Blocks.AIR.defaultBlockState(),new BlockPos(5,80,5));broken(l,marker,"actual fall boots mixin");
  var other=new ServerPlayer(l.getServer(),l,new com.mojang.authlib.GameProfile(UUID.fromString("d8a2072b-1e55-452f-ab63-349b9ac02e33"),"OtherFixture"),ClientInformation.createDefault());other.connection=p.connection;l.addNewPlayer(other);p.setItemInHand(InteractionHand.OFF_HAND,pick);cast(p,List.of(new ListIota(List.of(new EntityIota(other)))),pattern("imbue_equipment"),false);
  var arrowStack=item("amethyst_arrow");p.getInventory().clearContent();p.getInventory().setItem(9,new ItemStack(Items.AMETHYST_SHARD,10));p.setItemInHand(InteractionHand.OFF_HAND,arrowStack);cast(p,List.of(new ListIota(List.of(action(HexActions.HALT)))),pattern("imbue_equipment"),true);check(p.getInventory().countItem(Items.AMETHYST_SHARD)==5,"arrow imbue costs five shards");
  program(arrowStack,List.of(action(HexActions.ESCAPE),pos(7,84,5),action(HexActions.BREAK_BLOCK)));var arrow=(HexArrowEntity)((HexArrowItem)arrowStack.getItem()).createArrow(l,arrowStack,p,null);arrow.setNoGravity(true);arrow.setPos(4.5,84.5,5.5);arrow.setDeltaMovement(Vec3.ZERO);arrow.setMedia(12345);l.addFreshEntity(arrow);marker(l,new BlockPos(7,84,5));Files.writeString(dir.resolve("arrow-uuid.txt"),arrow.getUUID().toString());
  var pants=item("amethyst_leggings");program(pants,List.of(action(HexActions.ESCAPE),pos(3,80,6),action(HexActions.BREAK_BLOCK)));p.setItemSlot(EquipmentSlot.LEGS,pants);marker(l,marker);p.die(l.damageSources().generic());broken(l,marker,"actual death leggings mixin after inventory drops");
  check(l.getServer().getRecipeManager().byKey(ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE,Identifier.fromNamespaceAndPath("hexchanting","amethyst_pickaxe"))).isPresent(),"native crafting recipe loaded");
 }
 void restart(ServerPlayer p,ServerLevel l,Path dir)throws Exception {
  var ops=RegistryOps.create(NbtOps.INSTANCE,l.registryAccess());var tool=ItemStack.CODEC.parse(ops,NbtIo.readCompressed(dir.resolve("imbued-tool.dat"),NbtAccounter.unlimitedHeap())).getOrThrow();check(((HexImbuedItem)tool.getItem()).hasHex(tool),"stored imbued tool survives JVM restart");
  var arrow=(HexArrowEntity)l.getEntity(UUID.fromString(Files.readString(dir.resolve("arrow-uuid.txt"))));check(arrow!=null&&arrow.getMedia()==12345,"registered spell arrow and media survive JVM restart");check(arrow.getOwner()==p,"arrow persisted owner resolves fixture player");
  arrow.setDeltaMovement(new Vec3(1,0,0));for(int t=0;t<4;t++)arrow.tick();broken(l,new BlockPos(7,84,5),"reloaded arrow actual collision casts stored base break spell");check(arrow.getMedia()<12345,"arrow media pays actual spell");
 }
 void started(ServerStartedEvent event){var dir=FMLPaths.GAMEDIR.get();try{var l=event.getServer().overworld();var p=new ServerPlayer(event.getServer(),l,new com.mojang.authlib.GameProfile(UUID.fromString("c07531b9-aa5d-4daa-a8c3-6e82a082a91b"),"EquipmentFixture"),ClientInformation.createDefault());p.connection=FakePlayerFactory.getMinecraft(l).connection;p.connection.markClientLoaded();p.setPos(5,81,5);l.addNewPlayer(p);
  if(Files.exists(dir.resolve("arrow-uuid.txt")))restart(p,l,dir);else first(p,l,dir);
  Files.writeString(dir.resolve("acceptance-result.txt"),"PASS "+Files.readString(dir.resolve("expected-token.txt")));org.slf4j.LoggerFactory.getLogger("HexchantingAcceptance").info("HEXCHANTING ACCEPTANCE PASS");
 }catch(Throwable t){org.slf4j.LoggerFactory.getLogger("HexchantingAcceptance").error("HEXCHANTING ACCEPTANCE FAIL",t);try{Files.writeString(dir.resolve("acceptance-result.txt"),"FAIL "+t);}catch(Exception ignored){}}finally{event.getServer().halt(false);}}
}
