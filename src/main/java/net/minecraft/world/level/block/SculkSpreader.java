package net.minecraft.world.level.block;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public class SculkSpreader {
   public static final int MAX_GROWTH_RATE_RADIUS = 24;
   public static final int MAX_CHARGE = 1000;
   public static final float MAX_DECAY_FACTOR = 0.5F;
   private static final int MAX_CURSORS = 32;
   public static final int SHRIEKER_PLACEMENT_RATE = 11;
   public static final int MAX_CURSOR_DISTANCE = 1024;
   final boolean isWorldGeneration;
   private final TagKey<Block> replaceableBlocks;
   private final int growthSpawnCost;
   private final int noGrowthRadius;
   private final int chargeDecayRate;
   private final int additionalDecayRate;
   private List<SculkSpreader.ChargeCursor> cursors = new ArrayList<>();
   private static final Logger LOGGER = LogUtils.getLogger();

   public boolean isWorldGeneration() {
      return this.isWorldGeneration;
   }

   public int chargeDecayRate() {
      return this.chargeDecayRate;
   }

   public int noGrowthRadius() {
      return this.noGrowthRadius;
   }

   public void load(CompoundTag arg0_m4df5c634997a577f) {
      if (arg0_m4df5c634997a577f.contains("cursors", 9)) {
         this.cursors.clear();
         List<SculkSpreader.ChargeCursor> local2_1_m4df5c634997a577f = SculkSpreader.ChargeCursor.CODEC
            .listOf()
            .parse(new Dynamic<>(NbtOps.INSTANCE, arg0_m4df5c634997a577f.getList("cursors", 10)))
            .resultOrPartial(LOGGER::error)
            .orElseGet(ArrayList::new);
         int local3_2_m4df5c634997a577f = Math.min(local2_1_m4df5c634997a577f.size(), 32);

         for (int local4_3_m4df5c634997a577f = 0; local4_3_m4df5c634997a577f < local3_2_m4df5c634997a577f; local4_3_m4df5c634997a577f++) {
            this.addCursor(local2_1_m4df5c634997a577f.get(local4_3_m4df5c634997a577f));
         }
      }
   }

   public int additionalDecayRate() {
      return this.additionalDecayRate;
   }

   public void updateCursors(
      LevelAccessor arg0_m75b5436453a306e3, BlockPos arg1_m75b5436453a306e3, RandomSource arg2_m75b5436453a306e3, boolean arg3_m75b5436453a306e3
   ) {
      if (!this.cursors.isEmpty()) {
         List<SculkSpreader.ChargeCursor> local5_1_m75b5436453a306e3 = new ArrayList<>();
         Map<BlockPos, SculkSpreader.ChargeCursor> local6_2_m75b5436453a306e3 = new HashMap<>();
         Object2IntMap<BlockPos> local7_3_m75b5436453a306e3 = new Object2IntOpenHashMap<>();

         for (SculkSpreader.ChargeCursor local9_5_m75b5436453a306e3 : this.cursors) {
            if (!local9_5_m75b5436453a306e3.isPosUnreasonable(arg1_m75b5436453a306e3)) {
               local9_5_m75b5436453a306e3.update(arg0_m75b5436453a306e3, arg1_m75b5436453a306e3, arg2_m75b5436453a306e3, this, arg3_m75b5436453a306e3);
               if (local9_5_m75b5436453a306e3.charge <= 0) {
                  arg0_m75b5436453a306e3.levelEvent(3006, local9_5_m75b5436453a306e3.getPos(), 0);
               } else {
                  BlockPos local10_7_m75b5436453a306e3 = local9_5_m75b5436453a306e3.getPos();
                  local7_3_m75b5436453a306e3.computeInt(
                     local10_7_m75b5436453a306e3,
                     (arg1_m4a792eff0ca593c9, arg2_m4a792eff0ca593c9) -> (arg2_m4a792eff0ca593c9 == null ? 0 : arg2_m4a792eff0ca593c9)
                        + local9_5_m75b5436453a306e3.charge
                  );
                  SculkSpreader.ChargeCursor local11_8_m75b5436453a306e3 = local6_2_m75b5436453a306e3.get(local10_7_m75b5436453a306e3);
                  if (local11_8_m75b5436453a306e3 == null) {
                     local6_2_m75b5436453a306e3.put(local10_7_m75b5436453a306e3, local9_5_m75b5436453a306e3);
                     local5_1_m75b5436453a306e3.add(local9_5_m75b5436453a306e3);
                  } else if (!this.isWorldGeneration() && local9_5_m75b5436453a306e3.charge + local11_8_m75b5436453a306e3.charge <= 1000) {
                     local11_8_m75b5436453a306e3.mergeWith(local9_5_m75b5436453a306e3);
                  } else {
                     local5_1_m75b5436453a306e3.add(local9_5_m75b5436453a306e3);
                     if (local9_5_m75b5436453a306e3.charge < local11_8_m75b5436453a306e3.charge) {
                        local6_2_m75b5436453a306e3.put(local10_7_m75b5436453a306e3, local9_5_m75b5436453a306e3);
                     }
                  }
               }
            }
         }

         for (Entry<BlockPos> local9_14_m75b5436453a306e3 : local7_3_m75b5436453a306e3.object2IntEntrySet()) {
            BlockPos local10_15_m75b5436453a306e3 = local9_14_m75b5436453a306e3.getKey();
            int local11_16_m75b5436453a306e3 = local9_14_m75b5436453a306e3.getIntValue();
            SculkSpreader.ChargeCursor local12_17_m75b5436453a306e3 = local6_2_m75b5436453a306e3.get(local10_15_m75b5436453a306e3);
            Collection<Direction> local13_20_m75b5436453a306e3 = local12_17_m75b5436453a306e3 == null ? null : local12_17_m75b5436453a306e3.getFacingData();
            if (local11_16_m75b5436453a306e3 > 0 && local13_20_m75b5436453a306e3 != null) {
               int local14_21_m75b5436453a306e3 = (int)(Math.log1p(local11_16_m75b5436453a306e3) / 2.3F) + 1;
               int local15_22_m75b5436453a306e3 = (local14_21_m75b5436453a306e3 << 6) + MultifaceBlock.pack(local13_20_m75b5436453a306e3);
               arg0_m75b5436453a306e3.levelEvent(3006, local10_15_m75b5436453a306e3, local15_22_m75b5436453a306e3);
            }
         }

         this.cursors = local5_1_m75b5436453a306e3;
      }
   }

   public int growthSpawnCost() {
      return this.growthSpawnCost;
   }

   public static SculkSpreader createLevelSpreader() {
      return new SculkSpreader(false, BlockTags.SCULK_REPLACEABLE, 10, 4, 10, 5);
   }

   public SculkSpreader(
      boolean arg0_m649c1afe0a5e4e00,
      TagKey<Block> arg1_m649c1afe0a5e4e00,
      int arg2_m649c1afe0a5e4e00,
      int arg3_m649c1afe0a5e4e00,
      int arg4_m649c1afe0a5e4e00,
      int arg5_m649c1afe0a5e4e00
   ) {
      this.isWorldGeneration = arg0_m649c1afe0a5e4e00;
      this.replaceableBlocks = arg1_m649c1afe0a5e4e00;
      this.growthSpawnCost = arg2_m649c1afe0a5e4e00;
      this.noGrowthRadius = arg3_m649c1afe0a5e4e00;
      this.chargeDecayRate = arg4_m649c1afe0a5e4e00;
      this.additionalDecayRate = arg5_m649c1afe0a5e4e00;
   }

   public TagKey<Block> replaceableBlocks() {
      return this.replaceableBlocks;
   }

   public void clear() {
      this.cursors.clear();
   }

   public static SculkSpreader createWorldGenSpreader() {
      return new SculkSpreader(true, BlockTags.SCULK_REPLACEABLE_WORLD_GEN, 50, 1, 5, 10);
   }

   public void addCursors(BlockPos arg0_mf9331ef3d1ae9c53, int arg1_mf9331ef3d1ae9c53) {
      while (arg1_mf9331ef3d1ae9c53 > 0) {
         int local3_1_mf9331ef3d1ae9c53 = Math.min(arg1_mf9331ef3d1ae9c53, 1000);
         this.addCursor(new SculkSpreader.ChargeCursor(arg0_mf9331ef3d1ae9c53, local3_1_mf9331ef3d1ae9c53));
         arg1_mf9331ef3d1ae9c53 -= local3_1_mf9331ef3d1ae9c53;
      }
   }

   @VisibleForTesting
   public List<SculkSpreader.ChargeCursor> getCursors() {
      return this.cursors;
   }

   private void addCursor(SculkSpreader.ChargeCursor arg0_m50166b38f3a1d709) {
      if (this.cursors.size() < 32) {
         this.cursors.add(arg0_m50166b38f3a1d709);
      }
   }

   public void save(CompoundTag arg0_me755a1ab2d3553d7) {
      SculkSpreader.ChargeCursor.CODEC
         .listOf()
         .encodeStart(NbtOps.INSTANCE, this.cursors)
         .resultOrPartial(LOGGER::error)
         .ifPresent(arg1_m0389057467a7cef6 -> arg0_me755a1ab2d3553d7.put("cursors", arg1_m0389057467a7cef6));
   }

   public static class ChargeCursor {
      private static final ObjectArrayList<Vec3i> NON_CORNER_NEIGHBOURS = Util.make(
         new ObjectArrayList<>(18),
         arg0_m4d4566617d6cb35b -> BlockPos.betweenClosedStream(new BlockPos(-1, -1, -1), new BlockPos(1, 1, 1))
            .filter(
               arg0_mcb399afc1a877af3 -> (arg0_mcb399afc1a877af3.getX() == 0 || arg0_mcb399afc1a877af3.getY() == 0 || arg0_mcb399afc1a877af3.getZ() == 0)
                  && !arg0_mcb399afc1a877af3.equals(BlockPos.ZERO)
            )
            .map(BlockPos::immutable)
            .forEach(arg0_m4d4566617d6cb35b::add)
      );
      public static final int MAX_CURSOR_DECAY_DELAY = 1;
      private BlockPos pos;
      int charge;
      private int updateDelay;
      private int decayDelay;
      @Nullable
      private Set<Direction> facings;
      private static final Codec<Set<Direction>> DIRECTION_SET = Direction.CODEC
         .listOf()
         .xmap(arg0_mfbae9b6838fc899f -> Sets.newEnumSet(arg0_mfbae9b6838fc899f, Direction.class), Lists::newArrayList);
      public static final Codec<SculkSpreader.ChargeCursor> CODEC = RecordCodecBuilder.create(
         arg0_mccc9517e937c4b2a -> arg0_mccc9517e937c4b2a.group(
               BlockPos.CODEC.fieldOf("pos").forGetter(SculkSpreader.ChargeCursor::getPos),
               Codec.intRange(0, 1000).fieldOf("charge").orElse(0).forGetter(SculkSpreader.ChargeCursor::getCharge),
               Codec.intRange(0, 1).fieldOf("decay_delay").orElse(1).forGetter(SculkSpreader.ChargeCursor::getDecayDelay),
               Codec.intRange(0, Integer.MAX_VALUE).fieldOf("update_delay").orElse(0).forGetter(arg0_mfe7e12df8ce8b64b -> arg0_mfe7e12df8ce8b64b.updateDelay),
               DIRECTION_SET.lenientOptionalFieldOf("facings").forGetter(arg0_mb09d8b704eb7e3bb -> Optional.ofNullable(arg0_mb09d8b704eb7e3bb.getFacingData()))
            )
            .apply(arg0_mccc9517e937c4b2a, SculkSpreader.ChargeCursor::new)
      );

      private static List<Vec3i> getRandomizedNonCornerNeighbourOffsets(RandomSource arg0_m38a8606bcd367bb9) {
         return Util.shuffledCopy(NON_CORNER_NEIGHBOURS, arg0_m38a8606bcd367bb9);
      }

      public ChargeCursor(BlockPos arg0_m2c40f76f83eb6f01, int arg1_m2c40f76f83eb6f01) {
         this(arg0_m2c40f76f83eb6f01, arg1_m2c40f76f83eb6f01, 1, 0, Optional.empty());
      }

      private boolean shouldUpdate(LevelAccessor arg0_m2c51674949430115, BlockPos arg1_m2c51674949430115, boolean arg2_m2c51674949430115) {
         if (this.charge <= 0) {
            return false;
         } else if (arg2_m2c51674949430115) {
            return true;
         } else {
            return arg0_m2c51674949430115 instanceof ServerLevel local4_3_m2c51674949430115
               ? local4_3_m2c51674949430115.shouldTickBlocksAt(arg1_m2c51674949430115)
               : false;
         }
      }

      private ChargeCursor(
         BlockPos arg0_m4780503c106c6e89,
         int arg1_m4780503c106c6e89,
         int arg2_m4780503c106c6e89,
         int arg3_m4780503c106c6e89,
         Optional<Set<Direction>> arg4_m4780503c106c6e89
      ) {
         this.pos = arg0_m4780503c106c6e89;
         this.charge = arg1_m4780503c106c6e89;
         this.decayDelay = arg2_m4780503c106c6e89;
         this.updateDelay = arg3_m4780503c106c6e89;
         this.facings = arg4_m4780503c106c6e89.orElse(null);
      }

      public BlockPos getPos() {
         return this.pos;
      }

      @Nullable
      private static BlockPos getValidMovementPos(LevelAccessor arg0_mf96f4045367858c9, BlockPos arg1_mf96f4045367858c9, RandomSource arg2_mf96f4045367858c9) {
         BlockPos.MutableBlockPos local3_1_mf96f4045367858c9 = arg1_mf96f4045367858c9.mutable();
         BlockPos.MutableBlockPos local4_2_mf96f4045367858c9 = arg1_mf96f4045367858c9.mutable();

         for (Vec3i local6_4_mf96f4045367858c9 : getRandomizedNonCornerNeighbourOffsets(arg2_mf96f4045367858c9)) {
            local4_2_mf96f4045367858c9.setWithOffset(arg1_mf96f4045367858c9, local6_4_mf96f4045367858c9);
            BlockState local7_5_mf96f4045367858c9 = arg0_mf96f4045367858c9.getBlockState(local4_2_mf96f4045367858c9);
            if (local7_5_mf96f4045367858c9.getBlock() instanceof SculkBehaviour
               && isMovementUnobstructed(arg0_mf96f4045367858c9, arg1_mf96f4045367858c9, local4_2_mf96f4045367858c9)) {
               local3_1_mf96f4045367858c9.set(local4_2_mf96f4045367858c9);
               if (SculkVeinBlock.hasSubstrateAccess(arg0_mf96f4045367858c9, local7_5_mf96f4045367858c9, local4_2_mf96f4045367858c9)) {
                  break;
               }
            }
         }

         return local3_1_mf96f4045367858c9.equals(arg1_mf96f4045367858c9) ? null : local3_1_mf96f4045367858c9;
      }

      private static boolean isMovementUnobstructed(LevelAccessor arg0_m26fd340b90495a4b, BlockPos arg1_m26fd340b90495a4b, BlockPos arg2_m26fd340b90495a4b) {
         if (arg1_m26fd340b90495a4b.distManhattan(arg2_m26fd340b90495a4b) == 1) {
            return true;
         } else {
            BlockPos local3_2_m26fd340b90495a4b = arg2_m26fd340b90495a4b.subtract(arg1_m26fd340b90495a4b);
            Direction local4_5_m26fd340b90495a4b = Direction.fromAxisAndDirection(
               Direction.Axis.X, local3_2_m26fd340b90495a4b.getX() < 0 ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE
            );
            Direction local5_8_m26fd340b90495a4b = Direction.fromAxisAndDirection(
               Direction.Axis.Y, local3_2_m26fd340b90495a4b.getY() < 0 ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE
            );
            Direction local6_11_m26fd340b90495a4b = Direction.fromAxisAndDirection(
               Direction.Axis.Z, local3_2_m26fd340b90495a4b.getZ() < 0 ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE
            );
            if (local3_2_m26fd340b90495a4b.getX() == 0) {
               return isUnobstructed(arg0_m26fd340b90495a4b, arg1_m26fd340b90495a4b, local5_8_m26fd340b90495a4b)
                  || isUnobstructed(arg0_m26fd340b90495a4b, arg1_m26fd340b90495a4b, local6_11_m26fd340b90495a4b);
            } else {
               return local3_2_m26fd340b90495a4b.getY() == 0
                  ? isUnobstructed(arg0_m26fd340b90495a4b, arg1_m26fd340b90495a4b, local4_5_m26fd340b90495a4b)
                     || isUnobstructed(arg0_m26fd340b90495a4b, arg1_m26fd340b90495a4b, local6_11_m26fd340b90495a4b)
                  : isUnobstructed(arg0_m26fd340b90495a4b, arg1_m26fd340b90495a4b, local4_5_m26fd340b90495a4b)
                     || isUnobstructed(arg0_m26fd340b90495a4b, arg1_m26fd340b90495a4b, local5_8_m26fd340b90495a4b);
            }
         }
      }

      @Nullable
      public Set<Direction> getFacingData() {
         return this.facings;
      }

      void mergeWith(SculkSpreader.ChargeCursor arg0_m253a62005610e949) {
         this.charge = this.charge + arg0_m253a62005610e949.charge;
         arg0_m253a62005610e949.charge = 0;
         this.updateDelay = Math.min(this.updateDelay, arg0_m253a62005610e949.updateDelay);
      }

      public int getCharge() {
         return this.charge;
      }

      public int getDecayDelay() {
         return this.decayDelay;
      }

      private static boolean isUnobstructed(LevelAccessor arg0_m42e7065d342c03ef, BlockPos arg1_m42e7065d342c03ef, Direction arg2_m42e7065d342c03ef) {
         BlockPos local3_1_m42e7065d342c03ef = arg1_m42e7065d342c03ef.relative(arg2_m42e7065d342c03ef);
         return !arg0_m42e7065d342c03ef.getBlockState(local3_1_m42e7065d342c03ef)
            .isFaceSturdy(arg0_m42e7065d342c03ef, local3_1_m42e7065d342c03ef, arg2_m42e7065d342c03ef.getOpposite());
      }

      public void update(
         LevelAccessor arg0_m3e735f0aafb4cdf1,
         BlockPos arg1_m3e735f0aafb4cdf1,
         RandomSource arg2_m3e735f0aafb4cdf1,
         SculkSpreader arg3_m3e735f0aafb4cdf1,
         boolean arg4_m3e735f0aafb4cdf1
      ) {
         if (this.shouldUpdate(arg0_m3e735f0aafb4cdf1, arg1_m3e735f0aafb4cdf1, arg3_m3e735f0aafb4cdf1.isWorldGeneration)) {
            if (this.updateDelay > 0) {
               this.updateDelay--;
            } else {
               BlockState local6_2_m3e735f0aafb4cdf1 = arg0_m3e735f0aafb4cdf1.getBlockState(this.pos);
               SculkBehaviour local7_3_m3e735f0aafb4cdf1 = getBlockBehaviour(local6_2_m3e735f0aafb4cdf1);
               if (arg4_m3e735f0aafb4cdf1
                  && local7_3_m3e735f0aafb4cdf1.attemptSpreadVein(
                     arg0_m3e735f0aafb4cdf1, this.pos, local6_2_m3e735f0aafb4cdf1, this.facings, arg3_m3e735f0aafb4cdf1.isWorldGeneration()
                  )) {
                  if (local7_3_m3e735f0aafb4cdf1.canChangeBlockStateOnSpread()) {
                     local6_2_m3e735f0aafb4cdf1 = arg0_m3e735f0aafb4cdf1.getBlockState(this.pos);
                     local7_3_m3e735f0aafb4cdf1 = getBlockBehaviour(local6_2_m3e735f0aafb4cdf1);
                  }

                  arg0_m3e735f0aafb4cdf1.playSound(null, this.pos, SoundEvents.SCULK_BLOCK_SPREAD, SoundSource.BLOCKS, 1.0F, 1.0F);
               }

               this.charge = local7_3_m3e735f0aafb4cdf1.attemptUseCharge(
                  this, arg0_m3e735f0aafb4cdf1, arg1_m3e735f0aafb4cdf1, arg2_m3e735f0aafb4cdf1, arg3_m3e735f0aafb4cdf1, arg4_m3e735f0aafb4cdf1
               );
               if (this.charge <= 0) {
                  local7_3_m3e735f0aafb4cdf1.onDischarged(arg0_m3e735f0aafb4cdf1, local6_2_m3e735f0aafb4cdf1, this.pos, arg2_m3e735f0aafb4cdf1);
               } else {
                  BlockPos local8_7_m3e735f0aafb4cdf1 = getValidMovementPos(arg0_m3e735f0aafb4cdf1, this.pos, arg2_m3e735f0aafb4cdf1);
                  if (local8_7_m3e735f0aafb4cdf1 != null) {
                     local7_3_m3e735f0aafb4cdf1.onDischarged(arg0_m3e735f0aafb4cdf1, local6_2_m3e735f0aafb4cdf1, this.pos, arg2_m3e735f0aafb4cdf1);
                     this.pos = local8_7_m3e735f0aafb4cdf1.immutable();
                     if (arg3_m3e735f0aafb4cdf1.isWorldGeneration()
                        && !this.pos.closerThan(new Vec3i(arg1_m3e735f0aafb4cdf1.getX(), this.pos.getY(), arg1_m3e735f0aafb4cdf1.getZ()), 15.0)) {
                        this.charge = 0;
                        return;
                     }

                     local6_2_m3e735f0aafb4cdf1 = arg0_m3e735f0aafb4cdf1.getBlockState(local8_7_m3e735f0aafb4cdf1);
                  }

                  if (local6_2_m3e735f0aafb4cdf1.getBlock() instanceof SculkBehaviour) {
                     this.facings = MultifaceBlock.availableFaces(local6_2_m3e735f0aafb4cdf1);
                  }

                  this.decayDelay = local7_3_m3e735f0aafb4cdf1.updateDecayDelay(this.decayDelay);
                  this.updateDelay = local7_3_m3e735f0aafb4cdf1.getSculkSpreadDelay();
               }
            }
         }
      }

      boolean isPosUnreasonable(BlockPos arg0_m6ec3253d93b9c707) {
         return this.pos.distChessboard(arg0_m6ec3253d93b9c707) > 1024;
      }

      private static SculkBehaviour getBlockBehaviour(BlockState arg0_mfe4e7db2dfcb53f8) {
         return arg0_mfe4e7db2dfcb53f8.getBlock() instanceof SculkBehaviour local1_1_mfe4e7db2dfcb53f8 ? local1_1_mfe4e7db2dfcb53f8 : SculkBehaviour.DEFAULT;
      }
   }
}
