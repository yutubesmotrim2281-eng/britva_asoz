package net.minecraft.world.level.portal;

import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.mutable.MutableInt;

public class PortalShape {
   private static final int MIN_WIDTH = 2;
   public static final int MAX_WIDTH = 21;
   private static final int MIN_HEIGHT = 3;
   public static final int MAX_HEIGHT = 21;
   private static final BlockBehaviour.StatePredicate FRAME = (arg0_mb30c4c95f335ddf3, arg1_mb30c4c95f335ddf3, arg2_mb30c4c95f335ddf3) -> arg0_mb30c4c95f335ddf3.is(
      Blocks.OBSIDIAN
   );
   private static final float SAFE_TRAVEL_MAX_ENTITY_XY = 4.0F;
   private static final double SAFE_TRAVEL_MAX_VERTICAL_DELTA = 1.0;
   private final Direction.Axis axis;
   private final Direction rightDir;
   private final int numPortalBlocks;
   private final BlockPos bottomLeft;
   private final int height;
   private final int width;

   public static PortalShape findAnyShape(BlockGetter arg0_m8e6357ea07a1acd6, BlockPos arg1_m8e6357ea07a1acd6, Direction.Axis arg2_m8e6357ea07a1acd6) {
      Direction local3_3_m8e6357ea07a1acd6 = arg2_m8e6357ea07a1acd6 == Direction.Axis.X ? Direction.WEST : Direction.SOUTH;
      BlockPos local4_4_m8e6357ea07a1acd6 = calculateBottomLeft(arg0_m8e6357ea07a1acd6, local3_3_m8e6357ea07a1acd6, arg1_m8e6357ea07a1acd6);
      if (local4_4_m8e6357ea07a1acd6 == null) {
         return new PortalShape(arg2_m8e6357ea07a1acd6, 0, local3_3_m8e6357ea07a1acd6, arg1_m8e6357ea07a1acd6, 0, 0);
      }

      int local5_6_m8e6357ea07a1acd6 = calculateWidth(arg0_m8e6357ea07a1acd6, local4_4_m8e6357ea07a1acd6, local3_3_m8e6357ea07a1acd6);
      if (local5_6_m8e6357ea07a1acd6 == 0) {
         return new PortalShape(arg2_m8e6357ea07a1acd6, 0, local3_3_m8e6357ea07a1acd6, local4_4_m8e6357ea07a1acd6, 0, 0);
      }

      MutableInt local6_8_m8e6357ea07a1acd6 = new MutableInt();
      int local7_9_m8e6357ea07a1acd6 = calculateHeight(
         arg0_m8e6357ea07a1acd6, local4_4_m8e6357ea07a1acd6, local3_3_m8e6357ea07a1acd6, local5_6_m8e6357ea07a1acd6, local6_8_m8e6357ea07a1acd6
      );
      return new PortalShape(
         arg2_m8e6357ea07a1acd6,
         local6_8_m8e6357ea07a1acd6.getValue(),
         local3_3_m8e6357ea07a1acd6,
         local4_4_m8e6357ea07a1acd6,
         local5_6_m8e6357ea07a1acd6,
         local7_9_m8e6357ea07a1acd6
      );
   }

   private static int calculateHeight(
      BlockGetter arg0_m37657e3b297ee50e,
      BlockPos arg1_m37657e3b297ee50e,
      Direction arg2_m37657e3b297ee50e,
      int arg3_m37657e3b297ee50e,
      MutableInt arg4_m37657e3b297ee50e
   ) {
      BlockPos.MutableBlockPos local5_1_m37657e3b297ee50e = new BlockPos.MutableBlockPos();
      int local6_2_m37657e3b297ee50e = getDistanceUntilTop(
         arg0_m37657e3b297ee50e, arg1_m37657e3b297ee50e, arg2_m37657e3b297ee50e, local5_1_m37657e3b297ee50e, arg3_m37657e3b297ee50e, arg4_m37657e3b297ee50e
      );
      return local6_2_m37657e3b297ee50e >= 3
            && local6_2_m37657e3b297ee50e <= 21
            && hasTopFrame(
               arg0_m37657e3b297ee50e,
               arg1_m37657e3b297ee50e,
               arg2_m37657e3b297ee50e,
               local5_1_m37657e3b297ee50e,
               arg3_m37657e3b297ee50e,
               local6_2_m37657e3b297ee50e
            )
         ? local6_2_m37657e3b297ee50e
         : 0;
   }

   public void createPortalBlocks(LevelAccessor arg0_m0ae6ae0ed7bb18d9) {
      BlockState local2_1_m0ae6ae0ed7bb18d9 = Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, this.axis);
      BlockPos.betweenClosed(this.bottomLeft, this.bottomLeft.relative(Direction.UP, this.height - 1).relative(this.rightDir, this.width - 1))
         .forEach(arg2_mc023a557b15abbd8 -> arg0_m0ae6ae0ed7bb18d9.setBlock(arg2_mc023a557b15abbd8, local2_1_m0ae6ae0ed7bb18d9, 18));
   }

   @Nullable
   private static BlockPos calculateBottomLeft(BlockGetter arg0_m2a99855fd0091a80, Direction arg1_m2a99855fd0091a80, BlockPos arg2_m2a99855fd0091a80) {
      int local3_1_m2a99855fd0091a80 = Math.max(arg0_m2a99855fd0091a80.getMinY(), arg2_m2a99855fd0091a80.getY() - 21);

      while (arg2_m2a99855fd0091a80.getY() > local3_1_m2a99855fd0091a80 && isEmpty(arg0_m2a99855fd0091a80.getBlockState(arg2_m2a99855fd0091a80.below()))) {
         arg2_m2a99855fd0091a80 = arg2_m2a99855fd0091a80.below();
      }

      Direction local4_3_m2a99855fd0091a80 = arg1_m2a99855fd0091a80.getOpposite();
      int local5_4_m2a99855fd0091a80 = getDistanceUntilEdgeAboveFrame(arg0_m2a99855fd0091a80, arg2_m2a99855fd0091a80, local4_3_m2a99855fd0091a80) - 1;
      return local5_4_m2a99855fd0091a80 < 0 ? null : arg2_m2a99855fd0091a80.relative(local4_3_m2a99855fd0091a80, local5_4_m2a99855fd0091a80);
   }

   public static Optional<PortalShape> findEmptyPortalShape(
      LevelAccessor arg0_ma6af6ac2d0345076, BlockPos arg1_ma6af6ac2d0345076, Direction.Axis arg2_ma6af6ac2d0345076
   ) {
      return findPortalShape(
         arg0_ma6af6ac2d0345076,
         arg1_ma6af6ac2d0345076,
         arg0_m5501566a3144ef40 -> arg0_m5501566a3144ef40.isValid() && arg0_m5501566a3144ef40.numPortalBlocks == 0,
         arg2_ma6af6ac2d0345076
      );
   }

   public static Vec3 findCollisionFreePosition(
      Vec3 arg0_m20db5ba951c8f9d7, ServerLevel arg1_m20db5ba951c8f9d7, Entity arg2_m20db5ba951c8f9d7, EntityDimensions arg3_m20db5ba951c8f9d7
   ) {
      if (!(arg3_m20db5ba951c8f9d7.width() > 4.0F) && !(arg3_m20db5ba951c8f9d7.height() > 4.0F)) {
         double local4_1_m20db5ba951c8f9d7 = arg3_m20db5ba951c8f9d7.height() / 2.0;
         Vec3 local6_2_m20db5ba951c8f9d7 = arg0_m20db5ba951c8f9d7.add(0.0, local4_1_m20db5ba951c8f9d7, 0.0);
         VoxelShape local7_3_m20db5ba951c8f9d7 = Shapes.create(
            AABB.ofSize(local6_2_m20db5ba951c8f9d7, arg3_m20db5ba951c8f9d7.width(), 0.0, arg3_m20db5ba951c8f9d7.width())
               .expandTowards(0.0, 1.0, 0.0)
               .inflate(1.0E-6)
         );
         Optional<Vec3> local8_4_m20db5ba951c8f9d7 = arg1_m20db5ba951c8f9d7.findFreePosition(
            arg2_m20db5ba951c8f9d7,
            local7_3_m20db5ba951c8f9d7,
            local6_2_m20db5ba951c8f9d7,
            arg3_m20db5ba951c8f9d7.width(),
            arg3_m20db5ba951c8f9d7.height(),
            arg3_m20db5ba951c8f9d7.width()
         );
         Optional<Vec3> local9_5_m20db5ba951c8f9d7 = local8_4_m20db5ba951c8f9d7.map(
            arg1_mdd99fd914e989717 -> arg1_mdd99fd914e989717.subtract(0.0, local4_1_m20db5ba951c8f9d7, 0.0)
         );
         return local9_5_m20db5ba951c8f9d7.orElse(arg0_m20db5ba951c8f9d7);
      } else {
         return arg0_m20db5ba951c8f9d7;
      }
   }

   private static int getDistanceUntilEdgeAboveFrame(BlockGetter arg0_m4bde6fb091a5675c, BlockPos arg1_m4bde6fb091a5675c, Direction arg2_m4bde6fb091a5675c) {
      BlockPos.MutableBlockPos local3_1_m4bde6fb091a5675c = new BlockPos.MutableBlockPos();

      for (int local4_2_m4bde6fb091a5675c = 0; local4_2_m4bde6fb091a5675c <= 21; local4_2_m4bde6fb091a5675c++) {
         local3_1_m4bde6fb091a5675c.set(arg1_m4bde6fb091a5675c).move(arg2_m4bde6fb091a5675c, local4_2_m4bde6fb091a5675c);
         BlockState local5_3_m4bde6fb091a5675c = arg0_m4bde6fb091a5675c.getBlockState(local3_1_m4bde6fb091a5675c);
         if (!isEmpty(local5_3_m4bde6fb091a5675c)) {
            if (FRAME.test(local5_3_m4bde6fb091a5675c, arg0_m4bde6fb091a5675c, local3_1_m4bde6fb091a5675c)) {
               return local4_2_m4bde6fb091a5675c;
            }
            break;
         }

         BlockState local6_5_m4bde6fb091a5675c = arg0_m4bde6fb091a5675c.getBlockState(local3_1_m4bde6fb091a5675c.move(Direction.DOWN));
         if (!FRAME.test(local6_5_m4bde6fb091a5675c, arg0_m4bde6fb091a5675c, local3_1_m4bde6fb091a5675c)) {
            break;
         }
      }

      return 0;
   }

   public static Vec3 getRelativePosition(
      BlockUtil.FoundRectangle arg0_mcd614ca10e0b582b,
      Direction.Axis arg1_mcd614ca10e0b582b,
      Vec3 arg2_mcd614ca10e0b582b,
      EntityDimensions arg3_mcd614ca10e0b582b
   ) {
      double local4_1_mcd614ca10e0b582b = (double)arg0_mcd614ca10e0b582b.axis1Size - arg3_mcd614ca10e0b582b.width();
      double local6_2_mcd614ca10e0b582b = (double)arg0_mcd614ca10e0b582b.axis2Size - arg3_mcd614ca10e0b582b.height();
      BlockPos local8_3_mcd614ca10e0b582b = arg0_mcd614ca10e0b582b.minCorner;
      double local9_5_mcd614ca10e0b582b;
      if (local4_1_mcd614ca10e0b582b > 0.0) {
         double local11_4_mcd614ca10e0b582b = local8_3_mcd614ca10e0b582b.get(arg1_mcd614ca10e0b582b) + arg3_mcd614ca10e0b582b.width() / 2.0;
         local9_5_mcd614ca10e0b582b = Mth.clamp(
            Mth.inverseLerp(arg2_mcd614ca10e0b582b.get(arg1_mcd614ca10e0b582b) - local11_4_mcd614ca10e0b582b, 0.0, local4_1_mcd614ca10e0b582b), 0.0, 1.0
         );
      } else {
         local9_5_mcd614ca10e0b582b = 0.5;
      }

      double local11_9_mcd614ca10e0b582b;
      if (local6_2_mcd614ca10e0b582b > 0.0) {
         Direction.Axis local13_8_mcd614ca10e0b582b = Direction.Axis.Y;
         local11_9_mcd614ca10e0b582b = Mth.clamp(
            Mth.inverseLerp(
               arg2_mcd614ca10e0b582b.get(local13_8_mcd614ca10e0b582b) - local8_3_mcd614ca10e0b582b.get(local13_8_mcd614ca10e0b582b),
               0.0,
               local6_2_mcd614ca10e0b582b
            ),
            0.0,
            1.0
         );
      } else {
         local11_9_mcd614ca10e0b582b = 0.0;
      }

      Direction.Axis local13_14_mcd614ca10e0b582b = arg1_mcd614ca10e0b582b == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
      double local14_15_mcd614ca10e0b582b = arg2_mcd614ca10e0b582b.get(local13_14_mcd614ca10e0b582b)
         - (local8_3_mcd614ca10e0b582b.get(local13_14_mcd614ca10e0b582b) + 0.5);
      return new Vec3(local9_5_mcd614ca10e0b582b, local11_9_mcd614ca10e0b582b, local14_15_mcd614ca10e0b582b);
   }

   private static boolean hasTopFrame(
      BlockGetter arg0_m744abddcca1d9e9f,
      BlockPos arg1_m744abddcca1d9e9f,
      Direction arg2_m744abddcca1d9e9f,
      BlockPos.MutableBlockPos arg3_m744abddcca1d9e9f,
      int arg4_m744abddcca1d9e9f,
      int arg5_m744abddcca1d9e9f
   ) {
      for (int local6_1_m744abddcca1d9e9f = 0; local6_1_m744abddcca1d9e9f < arg4_m744abddcca1d9e9f; local6_1_m744abddcca1d9e9f++) {
         BlockPos.MutableBlockPos local7_2_m744abddcca1d9e9f = arg3_m744abddcca1d9e9f.set(arg1_m744abddcca1d9e9f)
            .move(Direction.UP, arg5_m744abddcca1d9e9f)
            .move(arg2_m744abddcca1d9e9f, local6_1_m744abddcca1d9e9f);
         if (!FRAME.test(arg0_m744abddcca1d9e9f.getBlockState(local7_2_m744abddcca1d9e9f), arg0_m744abddcca1d9e9f, local7_2_m744abddcca1d9e9f)) {
            return false;
         }
      }

      return true;
   }

   private static boolean isEmpty(BlockState arg0_m1a6ded16211a7d7c) {
      return arg0_m1a6ded16211a7d7c.isAir() || arg0_m1a6ded16211a7d7c.is(BlockTags.FIRE) || arg0_m1a6ded16211a7d7c.is(Blocks.NETHER_PORTAL);
   }

   public static Optional<PortalShape> findPortalShape(
      LevelAccessor arg0_m6709f33ac618c761,
      BlockPos arg1_m6709f33ac618c761,
      Predicate<PortalShape> arg2_m6709f33ac618c761,
      Direction.Axis arg3_m6709f33ac618c761
   ) {
      Optional<PortalShape> local4_1_m6709f33ac618c761 = Optional.of(findAnyShape(arg0_m6709f33ac618c761, arg1_m6709f33ac618c761, arg3_m6709f33ac618c761))
         .filter(arg2_m6709f33ac618c761);
      if (local4_1_m6709f33ac618c761.isPresent()) {
         return local4_1_m6709f33ac618c761;
      }

      Direction.Axis local5_5_m6709f33ac618c761 = arg3_m6709f33ac618c761 == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
      return Optional.of(findAnyShape(arg0_m6709f33ac618c761, arg1_m6709f33ac618c761, local5_5_m6709f33ac618c761)).filter(arg2_m6709f33ac618c761);
   }

   private static int getDistanceUntilTop(
      BlockGetter arg0_ma8a61948c990b5aa,
      BlockPos arg1_ma8a61948c990b5aa,
      Direction arg2_ma8a61948c990b5aa,
      BlockPos.MutableBlockPos arg3_ma8a61948c990b5aa,
      int arg4_ma8a61948c990b5aa,
      MutableInt arg5_ma8a61948c990b5aa
   ) {
      for (int local6_1_ma8a61948c990b5aa = 0; local6_1_ma8a61948c990b5aa < 21; local6_1_ma8a61948c990b5aa++) {
         arg3_ma8a61948c990b5aa.set(arg1_ma8a61948c990b5aa).move(Direction.UP, local6_1_ma8a61948c990b5aa).move(arg2_ma8a61948c990b5aa, -1);
         if (!FRAME.test(arg0_ma8a61948c990b5aa.getBlockState(arg3_ma8a61948c990b5aa), arg0_ma8a61948c990b5aa, arg3_ma8a61948c990b5aa)) {
            return local6_1_ma8a61948c990b5aa;
         }

         arg3_ma8a61948c990b5aa.set(arg1_ma8a61948c990b5aa).move(Direction.UP, local6_1_ma8a61948c990b5aa).move(arg2_ma8a61948c990b5aa, arg4_ma8a61948c990b5aa);
         if (!FRAME.test(arg0_ma8a61948c990b5aa.getBlockState(arg3_ma8a61948c990b5aa), arg0_ma8a61948c990b5aa, arg3_ma8a61948c990b5aa)) {
            return local6_1_ma8a61948c990b5aa;
         }

         for (int local7_4_ma8a61948c990b5aa = 0; local7_4_ma8a61948c990b5aa < arg4_ma8a61948c990b5aa; local7_4_ma8a61948c990b5aa++) {
            arg3_ma8a61948c990b5aa.set(arg1_ma8a61948c990b5aa)
               .move(Direction.UP, local6_1_ma8a61948c990b5aa)
               .move(arg2_ma8a61948c990b5aa, local7_4_ma8a61948c990b5aa);
            BlockState local8_5_ma8a61948c990b5aa = arg0_ma8a61948c990b5aa.getBlockState(arg3_ma8a61948c990b5aa);
            if (!isEmpty(local8_5_ma8a61948c990b5aa)) {
               return local6_1_ma8a61948c990b5aa;
            }

            if (local8_5_ma8a61948c990b5aa.is(Blocks.NETHER_PORTAL)) {
               arg5_ma8a61948c990b5aa.increment();
            }
         }
      }

      return 21;
   }

   public boolean isValid() {
      return this.width >= 2 && this.width <= 21 && this.height >= 3 && this.height <= 21;
   }

   private PortalShape(
      Direction.Axis arg0_m8cadce872b96fcec,
      int arg1_m8cadce872b96fcec,
      Direction arg2_m8cadce872b96fcec,
      BlockPos arg3_m8cadce872b96fcec,
      int arg4_m8cadce872b96fcec,
      int arg5_m8cadce872b96fcec
   ) {
      this.axis = arg0_m8cadce872b96fcec;
      this.numPortalBlocks = arg1_m8cadce872b96fcec;
      this.rightDir = arg2_m8cadce872b96fcec;
      this.bottomLeft = arg3_m8cadce872b96fcec;
      this.width = arg4_m8cadce872b96fcec;
      this.height = arg5_m8cadce872b96fcec;
   }

   private static int calculateWidth(BlockGetter arg0_me38711188ccbf4d9, BlockPos arg1_me38711188ccbf4d9, Direction arg2_me38711188ccbf4d9) {
      int local3_1_me38711188ccbf4d9 = getDistanceUntilEdgeAboveFrame(arg0_me38711188ccbf4d9, arg1_me38711188ccbf4d9, arg2_me38711188ccbf4d9);
      return local3_1_me38711188ccbf4d9 >= 2 && local3_1_me38711188ccbf4d9 <= 21 ? local3_1_me38711188ccbf4d9 : 0;
   }

   public boolean isComplete() {
      return this.isValid() && this.numPortalBlocks == this.width * this.height;
   }
}
