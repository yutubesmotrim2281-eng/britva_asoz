package net.minecraft.world.level.block.entity;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.slf4j.Logger;
import net.minecraft.util.VisibleForDebug;

public class BeehiveBlockEntity extends BlockEntity {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String TAG_FLOWER_POS = "flower_pos";
   private static final String BEES = "bees";
   static final List<String> IGNORED_BEE_TAGS = Arrays.asList(
      "Air",
      "ArmorDropChances",
      "ArmorItems",
      "Brain",
      "CanPickUpLoot",
      "DeathTime",
      "FallDistance",
      "FallFlying",
      "Fire",
      "HandDropChances",
      "HandItems",
      "HurtByTimestamp",
      "HurtTime",
      "LeftHanded",
      "Motion",
      "NoGravity",
      "OnGround",
      "PortalCooldown",
      "Pos",
      "Rotation",
      "SleepingX",
      "SleepingY",
      "SleepingZ",
      "CannotEnterHiveTicks",
      "TicksSincePollination",
      "CropsGrownSincePollination",
      "hive_pos",
      "Passengers",
      "leash",
      "UUID"
   );
   public static final int MAX_OCCUPANTS = 3;
   private static final int MIN_TICKS_BEFORE_REENTERING_HIVE = 400;
   private static final int MIN_OCCUPATION_TICKS_NECTAR = 2400;
   public static final int MIN_OCCUPATION_TICKS_NECTARLESS = 600;
   private final List<BeehiveBlockEntity.BeeData> stored = Lists.newArrayList();
   @Nullable
   private BlockPos savedFlowerPos;

   private List<BeehiveBlockEntity.Occupant> getBees() {
      return this.stored.stream().map(BeehiveBlockEntity.BeeData::toOccupant).toList();
   }

   public boolean isFull() {
      return this.stored.size() == 3;
   }

   public boolean isFireNearby() {
      if (this.level == null) {
         return false;
      }

      for (BlockPos local2_3_m69a5b37cd2ac466d : BlockPos.betweenClosed(this.worldPosition.offset(-1, -1, -1), this.worldPosition.offset(1, 1, 1))) {
         if (this.level.getBlockState(local2_3_m69a5b37cd2ac466d).getBlock() instanceof FireBlock) {
            return true;
         }
      }

      return false;
   }

   private List<Entity> releaseAllOccupants(BlockState arg0_m2472a5216af328d4, BeehiveBlockEntity.BeeReleaseStatus arg1_m2472a5216af328d4) {
      List<Entity> local3_1_m2472a5216af328d4 = Lists.newArrayList();
      this.stored
         .removeIf(
            arg3_m92a9ff6793a28da7 -> releaseOccupant(
               this.level,
               this.worldPosition,
               arg0_m2472a5216af328d4,
               arg3_m92a9ff6793a28da7.toOccupant(),
               local3_1_m2472a5216af328d4,
               arg1_m2472a5216af328d4,
               this.savedFlowerPos
            )
         );
      if (!local3_1_m2472a5216af328d4.isEmpty()) {
         super.setChanged();
      }

      return local3_1_m2472a5216af328d4;
   }

   @Override
   protected void collectImplicitComponents(DataComponentMap.Builder arg0_m20515dadaf522828) {
      super.collectImplicitComponents(arg0_m20515dadaf522828);
      arg0_m20515dadaf522828.set(DataComponents.BEES, this.getBees());
   }

   @Override
   public void removeComponentsFromTag(CompoundTag arg0_m58dbc4af735585f1) {
      super.removeComponentsFromTag(arg0_m58dbc4af735585f1);
      arg0_m58dbc4af735585f1.remove("bees");
   }

   public BeehiveBlockEntity(BlockPos arg0_ma556166005dfcad7, BlockState arg1_ma556166005dfcad7) {
      super(BlockEntityType.BEEHIVE, arg0_ma556166005dfcad7, arg1_ma556166005dfcad7);
   }

   public boolean isEmpty() {
      return this.stored.isEmpty();
   }

   private static boolean releaseOccupant(
      Level arg0_mc13b7c09cad52696,
      BlockPos arg1_mc13b7c09cad52696,
      BlockState arg2_mc13b7c09cad52696,
      BeehiveBlockEntity.Occupant arg3_mc13b7c09cad52696,
      @Nullable List<Entity> arg4_mc13b7c09cad52696,
      BeehiveBlockEntity.BeeReleaseStatus arg5_mc13b7c09cad52696,
      @Nullable BlockPos arg6_mc13b7c09cad52696
   ) {
      if (Bee.isNightOrRaining(arg0_mc13b7c09cad52696) && arg5_mc13b7c09cad52696 != BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY) {
         return false;
      }

      Direction local7_2_mc13b7c09cad52696 = arg2_mc13b7c09cad52696.getValue(BeehiveBlock.FACING);
      BlockPos local8_3_mc13b7c09cad52696 = arg1_mc13b7c09cad52696.relative(local7_2_mc13b7c09cad52696);
      boolean local9_6_mc13b7c09cad52696 = !arg0_mc13b7c09cad52696.getBlockState(local8_3_mc13b7c09cad52696)
         .getCollisionShape(arg0_mc13b7c09cad52696, local8_3_mc13b7c09cad52696)
         .isEmpty();
      if (local9_6_mc13b7c09cad52696 && arg5_mc13b7c09cad52696 != BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY) {
         return false;
      }

      Entity local10_8_mc13b7c09cad52696 = arg3_mc13b7c09cad52696.createEntity(arg0_mc13b7c09cad52696, arg1_mc13b7c09cad52696);
      if (local10_8_mc13b7c09cad52696 != null) {
         if (local10_8_mc13b7c09cad52696 instanceof Bee local11_9_mc13b7c09cad52696) {
            if (arg6_mc13b7c09cad52696 != null && !local11_9_mc13b7c09cad52696.hasSavedFlowerPos() && arg0_mc13b7c09cad52696.random.nextFloat() < 0.9F) {
               local11_9_mc13b7c09cad52696.setSavedFlowerPos(arg6_mc13b7c09cad52696);
            }

            if (arg5_mc13b7c09cad52696 == BeehiveBlockEntity.BeeReleaseStatus.HONEY_DELIVERED) {
               local11_9_mc13b7c09cad52696.dropOffNectar();
               if (arg2_mc13b7c09cad52696.is(BlockTags.BEEHIVES, arg0_mde70039b9289d201 -> arg0_mde70039b9289d201.hasProperty(BeehiveBlock.HONEY_LEVEL))) {
                  int local12_11_mc13b7c09cad52696 = getHoneyLevel(arg2_mc13b7c09cad52696);
                  if (local12_11_mc13b7c09cad52696 < 5) {
                     int local13_14_mc13b7c09cad52696 = arg0_mc13b7c09cad52696.random.nextInt(100) == 0 ? 2 : 1;
                     if (local12_11_mc13b7c09cad52696 + local13_14_mc13b7c09cad52696 > 5) {
                        local13_14_mc13b7c09cad52696--;
                     }

                     arg0_mc13b7c09cad52696.setBlockAndUpdate(
                        arg1_mc13b7c09cad52696,
                        arg2_mc13b7c09cad52696.setValue(BeehiveBlock.HONEY_LEVEL, local12_11_mc13b7c09cad52696 + local13_14_mc13b7c09cad52696)
                     );
                  }
               }
            }

            if (arg4_mc13b7c09cad52696 != null) {
               arg4_mc13b7c09cad52696.add(local11_9_mc13b7c09cad52696);
            }

            float local12_18_mc13b7c09cad52696 = local10_8_mc13b7c09cad52696.getBbWidth();
            double local13_21_mc13b7c09cad52696 = local9_6_mc13b7c09cad52696 ? 0.0 : 0.55 + local12_18_mc13b7c09cad52696 / 2.0F;
            double local15_22_mc13b7c09cad52696 = arg1_mc13b7c09cad52696.getX() + 0.5 + local13_21_mc13b7c09cad52696 * local7_2_mc13b7c09cad52696.getStepX();
            double local17_23_mc13b7c09cad52696 = arg1_mc13b7c09cad52696.getY() + 0.5 - local10_8_mc13b7c09cad52696.getBbHeight() / 2.0F;
            double local19_24_mc13b7c09cad52696 = arg1_mc13b7c09cad52696.getZ() + 0.5 + local13_21_mc13b7c09cad52696 * local7_2_mc13b7c09cad52696.getStepZ();
            local10_8_mc13b7c09cad52696.moveTo(
               local15_22_mc13b7c09cad52696,
               local17_23_mc13b7c09cad52696,
               local19_24_mc13b7c09cad52696,
               local10_8_mc13b7c09cad52696.getYRot(),
               local10_8_mc13b7c09cad52696.getXRot()
            );
         }

         arg0_mc13b7c09cad52696.playSound((Player)null, arg1_mc13b7c09cad52696, SoundEvents.BEEHIVE_EXIT, SoundSource.BLOCKS, 1.0F, 1.0F);
         arg0_mc13b7c09cad52696.gameEvent(
            GameEvent.BLOCK_CHANGE,
            arg1_mc13b7c09cad52696,
            GameEvent.Context.of(local10_8_mc13b7c09cad52696, arg0_mc13b7c09cad52696.getBlockState(arg1_mc13b7c09cad52696))
         );
         return arg0_mc13b7c09cad52696.addFreshEntity(local10_8_mc13b7c09cad52696);
      } else {
         return false;
      }
   }

   @Override
   protected void loadAdditional(CompoundTag arg0_m931fd7f3cb14594f, HolderLookup.Provider arg1_m931fd7f3cb14594f) {
      super.loadAdditional(arg0_m931fd7f3cb14594f, arg1_m931fd7f3cb14594f);
      this.stored.clear();
      if (arg0_m931fd7f3cb14594f.contains("bees")) {
         BeehiveBlockEntity.Occupant.LIST_CODEC
            .parse(NbtOps.INSTANCE, arg0_m931fd7f3cb14594f.get("bees"))
            .resultOrPartial(arg0_m4b40b37a119894e4 -> LOGGER.error("Failed to parse bees: '{}'", arg0_m4b40b37a119894e4))
            .ifPresent(arg0_m809c5e03416ddcff -> arg0_m809c5e03416ddcff.forEach(this::storeBee));
      }

      this.savedFlowerPos = NbtUtils.readBlockPos(arg0_m931fd7f3cb14594f, "flower_pos").orElse(null);
   }

   @Override
   protected void applyImplicitComponents(BlockEntity.DataComponentInput arg0_m9e2a1563b12ca924) {
      super.applyImplicitComponents(arg0_m9e2a1563b12ca924);
      this.stored.clear();
      List<BeehiveBlockEntity.Occupant> local2_1_m9e2a1563b12ca924 = arg0_m9e2a1563b12ca924.getOrDefault(DataComponents.BEES, List.of());
      local2_1_m9e2a1563b12ca924.forEach(this::storeBee);
   }

   public static int getHoneyLevel(BlockState arg0_m28d7e948d68a3ae4) {
      return arg0_m28d7e948d68a3ae4.getValue(BeehiveBlock.HONEY_LEVEL);
   }

   @Override
   protected void saveAdditional(CompoundTag arg0_m1635a73fd0c24630, HolderLookup.Provider arg1_m1635a73fd0c24630) {
      super.saveAdditional(arg0_m1635a73fd0c24630, arg1_m1635a73fd0c24630);
      arg0_m1635a73fd0c24630.put("bees", BeehiveBlockEntity.Occupant.LIST_CODEC.encodeStart(NbtOps.INSTANCE, this.getBees()).getOrThrow());
      if (this.hasSavedFlowerPos()) {
         arg0_m1635a73fd0c24630.put("flower_pos", NbtUtils.writeBlockPos(this.savedFlowerPos));
      }
   }

   public static void serverTick(
      Level arg0_mfe38788b6bbe8273, BlockPos arg1_mfe38788b6bbe8273, BlockState arg2_mfe38788b6bbe8273, BeehiveBlockEntity arg3_mfe38788b6bbe8273
   ) {
      tickOccupants(
         arg0_mfe38788b6bbe8273, arg1_mfe38788b6bbe8273, arg2_mfe38788b6bbe8273, arg3_mfe38788b6bbe8273.stored, arg3_mfe38788b6bbe8273.savedFlowerPos
      );
      if (!arg3_mfe38788b6bbe8273.stored.isEmpty() && arg0_mfe38788b6bbe8273.getRandom().nextDouble() < 0.005) {
         double local4_1_mfe38788b6bbe8273 = arg1_mfe38788b6bbe8273.getX() + 0.5;
         double local6_2_mfe38788b6bbe8273 = arg1_mfe38788b6bbe8273.getY();
         double local8_3_mfe38788b6bbe8273 = arg1_mfe38788b6bbe8273.getZ() + 0.5;
         arg0_mfe38788b6bbe8273.playSound(
            null, local4_1_mfe38788b6bbe8273, local6_2_mfe38788b6bbe8273, local8_3_mfe38788b6bbe8273, SoundEvents.BEEHIVE_WORK, SoundSource.BLOCKS, 1.0F, 1.0F
         );
      }

      DebugPackets.sendHiveInfo(arg0_mfe38788b6bbe8273, arg1_mfe38788b6bbe8273, arg2_mfe38788b6bbe8273, arg3_mfe38788b6bbe8273);
   }

   public void emptyAllLivingFromHive(
      @Nullable Player arg0_m47f4d0c4c04efaf8, BlockState arg1_m47f4d0c4c04efaf8, BeehiveBlockEntity.BeeReleaseStatus arg2_m47f4d0c4c04efaf8
   ) {
      List<Entity> local4_1_m47f4d0c4c04efaf8 = this.releaseAllOccupants(arg1_m47f4d0c4c04efaf8, arg2_m47f4d0c4c04efaf8);
      if (arg0_m47f4d0c4c04efaf8 != null) {
         for (Entity local6_3_m47f4d0c4c04efaf8 : local4_1_m47f4d0c4c04efaf8) {
            if (local6_3_m47f4d0c4c04efaf8 instanceof Bee local7_4_m47f4d0c4c04efaf8
               && arg0_m47f4d0c4c04efaf8.position().distanceToSqr(local6_3_m47f4d0c4c04efaf8.position()) <= 16.0) {
               if (!this.isSedated()) {
                  local7_4_m47f4d0c4c04efaf8.setTarget(arg0_m47f4d0c4c04efaf8);
               } else {
                  local7_4_m47f4d0c4c04efaf8.setStayOutOfHiveCountdown(400);
               }
            }
         }
      }
   }

   public void addOccupant(Bee arg0_m862ddb97ee4cec26) {
      if (this.stored.size() < 3) {
         arg0_m862ddb97ee4cec26.stopRiding();
         arg0_m862ddb97ee4cec26.ejectPassengers();
         arg0_m862ddb97ee4cec26.dropLeash();
         this.storeBee(BeehiveBlockEntity.Occupant.of(arg0_m862ddb97ee4cec26));
         if (this.level != null) {
            if (arg0_m862ddb97ee4cec26.hasSavedFlowerPos() && (!this.hasSavedFlowerPos() || this.level.random.nextBoolean())) {
               this.savedFlowerPos = arg0_m862ddb97ee4cec26.getSavedFlowerPos();
            }

            BlockPos local2_3_m862ddb97ee4cec26 = this.getBlockPos();
            this.level
               .playSound(
                  null,
                  local2_3_m862ddb97ee4cec26.getX(),
                  local2_3_m862ddb97ee4cec26.getY(),
                  local2_3_m862ddb97ee4cec26.getZ(),
                  SoundEvents.BEEHIVE_ENTER,
                  SoundSource.BLOCKS,
                  1.0F,
                  1.0F
               );
            this.level.gameEvent(GameEvent.BLOCK_CHANGE, local2_3_m862ddb97ee4cec26, GameEvent.Context.of(arg0_m862ddb97ee4cec26, this.getBlockState()));
         }

         arg0_m862ddb97ee4cec26.discard();
         super.setChanged();
      }
   }

   private static void tickOccupants(
      Level arg0_md7783fcae0cee5e2,
      BlockPos arg1_md7783fcae0cee5e2,
      BlockState arg2_md7783fcae0cee5e2,
      List<BeehiveBlockEntity.BeeData> arg3_md7783fcae0cee5e2,
      @Nullable BlockPos arg4_md7783fcae0cee5e2
   ) {
      boolean local5_1_md7783fcae0cee5e2 = false;
      Iterator<BeehiveBlockEntity.BeeData> local6_2_md7783fcae0cee5e2 = arg3_md7783fcae0cee5e2.iterator();

      while (local6_2_md7783fcae0cee5e2.hasNext()) {
         BeehiveBlockEntity.BeeData local7_3_md7783fcae0cee5e2 = local6_2_md7783fcae0cee5e2.next();
         if (local7_3_md7783fcae0cee5e2.tick()) {
            BeehiveBlockEntity.BeeReleaseStatus local8_6_md7783fcae0cee5e2 = local7_3_md7783fcae0cee5e2.hasNectar()
               ? BeehiveBlockEntity.BeeReleaseStatus.HONEY_DELIVERED
               : BeehiveBlockEntity.BeeReleaseStatus.BEE_RELEASED;
            if (releaseOccupant(
               arg0_md7783fcae0cee5e2,
               arg1_md7783fcae0cee5e2,
               arg2_md7783fcae0cee5e2,
               local7_3_md7783fcae0cee5e2.toOccupant(),
               null,
               local8_6_md7783fcae0cee5e2,
               arg4_md7783fcae0cee5e2
            )) {
               local5_1_md7783fcae0cee5e2 = true;
               local6_2_md7783fcae0cee5e2.remove();
            }
         }
      }

      if (local5_1_md7783fcae0cee5e2) {
         setChanged(arg0_md7783fcae0cee5e2, arg1_md7783fcae0cee5e2, arg2_md7783fcae0cee5e2);
      }
   }

   public void storeBee(BeehiveBlockEntity.Occupant arg0_m6941390519522e27) {
      this.stored.add(new BeehiveBlockEntity.BeeData(arg0_m6941390519522e27));
   }

   @net.minecraft.util.VisibleForDebug
   public int getOccupantCount() {
      return this.stored.size();
   }

   @Override
   public void setChanged() {
      if (this.isFireNearby()) {
         this.emptyAllLivingFromHive(null, this.level.getBlockState(this.getBlockPos()), BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
      }

      super.setChanged();
   }

   @net.minecraft.util.VisibleForDebug
   public boolean isSedated() {
      return CampfireBlock.isSmokeyPos(this.level, this.getBlockPos());
   }

   private boolean hasSavedFlowerPos() {
      return this.savedFlowerPos != null;
   }

   static class BeeData {
      private final BeehiveBlockEntity.Occupant occupant;
      private int ticksInHive;

      public BeehiveBlockEntity.Occupant toOccupant() {
         return new BeehiveBlockEntity.Occupant(this.occupant.entityData, this.ticksInHive, this.occupant.minTicksInHive);
      }

      BeeData(BeehiveBlockEntity.Occupant var1) {
         this.occupant = var1;
         this.ticksInHive = var1.ticksInHive();
      }

      public boolean hasNectar() {
         return this.occupant.entityData.getUnsafe().getBoolean("HasNectar");
      }

      public boolean tick() {
         return this.ticksInHive++ > this.occupant.minTicksInHive;
      }
   }

   public enum BeeReleaseStatus {
      HONEY_DELIVERED,
      BEE_RELEASED,
      EMERGENCY;
   }

   public record Occupant(CustomData entityData, int ticksInHive, int minTicksInHive) {
      public static final Codec<BeehiveBlockEntity.Occupant> CODEC = RecordCodecBuilder.create(
         arg0_m08796db4e118abe1 -> arg0_m08796db4e118abe1.group(
               CustomData.CODEC.optionalFieldOf("entity_data", CustomData.EMPTY).forGetter(BeehiveBlockEntity.Occupant::entityData),
               Codec.INT.fieldOf("ticks_in_hive").forGetter(BeehiveBlockEntity.Occupant::ticksInHive),
               Codec.INT.fieldOf("min_ticks_in_hive").forGetter(BeehiveBlockEntity.Occupant::minTicksInHive)
            )
            .apply(arg0_m08796db4e118abe1, BeehiveBlockEntity.Occupant::new)
      );
      public static final Codec<List<BeehiveBlockEntity.Occupant>> LIST_CODEC = CODEC.listOf();
      public static final StreamCodec<ByteBuf, BeehiveBlockEntity.Occupant> STREAM_CODEC = StreamCodec.composite(
         CustomData.STREAM_CODEC,
         BeehiveBlockEntity.Occupant::entityData,
         ByteBufCodecs.VAR_INT,
         BeehiveBlockEntity.Occupant::ticksInHive,
         ByteBufCodecs.VAR_INT,
         BeehiveBlockEntity.Occupant::minTicksInHive,
         BeehiveBlockEntity.Occupant::new
      );

      private static void setBeeReleaseData(int arg0_m988bb814f9c83126, Bee arg1_m988bb814f9c83126) {
         int local2_1_m988bb814f9c83126 = arg1_m988bb814f9c83126.getAge();
         if (local2_1_m988bb814f9c83126 < 0) {
            arg1_m988bb814f9c83126.setAge(Math.min(0, local2_1_m988bb814f9c83126 + arg0_m988bb814f9c83126));
         } else if (local2_1_m988bb814f9c83126 > 0) {
            arg1_m988bb814f9c83126.setAge(Math.max(0, local2_1_m988bb814f9c83126 - arg0_m988bb814f9c83126));
         }

         arg1_m988bb814f9c83126.setInLoveTime(Math.max(0, arg1_m988bb814f9c83126.getInLoveTime() - arg0_m988bb814f9c83126));
      }

      public static BeehiveBlockEntity.Occupant of(Entity arg0_mbec4a3331e6bdafe) {
         CompoundTag local1_1_mbec4a3331e6bdafe = new CompoundTag();
         arg0_mbec4a3331e6bdafe.save(local1_1_mbec4a3331e6bdafe);
         BeehiveBlockEntity.IGNORED_BEE_TAGS.forEach(local1_1_mbec4a3331e6bdafe::remove);
         boolean local2_2_mbec4a3331e6bdafe = local1_1_mbec4a3331e6bdafe.getBoolean("HasNectar");
         return new BeehiveBlockEntity.Occupant(CustomData.of(local1_1_mbec4a3331e6bdafe), 0, local2_2_mbec4a3331e6bdafe ? 2400 : 600);
      }

      @Nullable
      public Entity createEntity(Level arg0_m6214546e5ffae2a4, BlockPos arg1_m6214546e5ffae2a4) {
         CompoundTag local3_1_m6214546e5ffae2a4 = this.entityData.copyTag();
         BeehiveBlockEntity.IGNORED_BEE_TAGS.forEach(local3_1_m6214546e5ffae2a4::remove);
         Entity local4_2_m6214546e5ffae2a4 = EntityType.loadEntityRecursive(
            local3_1_m6214546e5ffae2a4, arg0_m6214546e5ffae2a4, EntitySpawnReason.LOAD, arg0_md5a1aac8cd169aad -> arg0_md5a1aac8cd169aad
         );
         if (local4_2_m6214546e5ffae2a4 != null && local4_2_m6214546e5ffae2a4.getType().is(EntityTypeTags.BEEHIVE_INHABITORS)) {
            local4_2_m6214546e5ffae2a4.setNoGravity(true);
            if (local4_2_m6214546e5ffae2a4 instanceof Bee local5_3_m6214546e5ffae2a4) {
               local5_3_m6214546e5ffae2a4.setHivePos(arg1_m6214546e5ffae2a4);
               setBeeReleaseData(this.ticksInHive, local5_3_m6214546e5ffae2a4);
            }

            return local4_2_m6214546e5ffae2a4;
         } else {
            return null;
         }
      }

      public static BeehiveBlockEntity.Occupant create(int arg0_med878ede4dc78085) {
         CompoundTag local1_1_med878ede4dc78085 = new CompoundTag();
         local1_1_med878ede4dc78085.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.BEE).toString());
         return new BeehiveBlockEntity.Occupant(CustomData.of(local1_1_med878ede4dc78085), arg0_med878ede4dc78085, 600);
      }
   }
}
