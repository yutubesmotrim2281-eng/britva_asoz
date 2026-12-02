package baritone.utils;

import baritone.api.utils.Voxels;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class WorldVoxels implements Voxels {
   private static final Direction.Axis[] AXES = new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Y, Direction.Axis.Z};
   private static final VoxelShape FULL = Shapes.block();
   private final Level level;
   private final CollisionContext context;
   private final Long2ObjectOpenHashMap<VoxelShape> shapes = new Long2ObjectOpenHashMap<>();
   private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

   @Override
   public boolean boxFree(
      double arg0_m0217ae7c9f83c011,
      double arg1_m0217ae7c9f83c011,
      double arg2_m0217ae7c9f83c011,
      double arg3_m0217ae7c9f83c011,
      double arg4_m0217ae7c9f83c011,
      double arg5_m0217ae7c9f83c011
   ) {
      int local13_1_m0217ae7c9f83c011 = Mth.floor(arg0_m0217ae7c9f83c011 - 1.0E-7) - 1;
      int local14_2_m0217ae7c9f83c011 = Mth.floor(arg3_m0217ae7c9f83c011 + 1.0E-7) + 1;
      int local15_3_m0217ae7c9f83c011 = Mth.floor(arg1_m0217ae7c9f83c011 - 1.0E-7) - 1;
      int local16_4_m0217ae7c9f83c011 = Mth.floor(arg4_m0217ae7c9f83c011 + 1.0E-7) + 1;
      int local17_5_m0217ae7c9f83c011 = Mth.floor(arg2_m0217ae7c9f83c011 - 1.0E-7) - 1;
      int local18_6_m0217ae7c9f83c011 = Mth.floor(arg5_m0217ae7c9f83c011 + 1.0E-7) + 1;
      VoxelShape local19_7_m0217ae7c9f83c011 = null;

      for (int local20_8_m0217ae7c9f83c011 = local13_1_m0217ae7c9f83c011;
         local20_8_m0217ae7c9f83c011 <= local14_2_m0217ae7c9f83c011;
         local20_8_m0217ae7c9f83c011++
      ) {
         for (int local21_9_m0217ae7c9f83c011 = local17_5_m0217ae7c9f83c011;
            local21_9_m0217ae7c9f83c011 <= local18_6_m0217ae7c9f83c011;
            local21_9_m0217ae7c9f83c011++
         ) {
            for (int local22_10_m0217ae7c9f83c011 = local15_3_m0217ae7c9f83c011;
               local22_10_m0217ae7c9f83c011 <= local16_4_m0217ae7c9f83c011;
               local22_10_m0217ae7c9f83c011++
            ) {
               VoxelShape local23_11_m0217ae7c9f83c011 = this.shape(local20_8_m0217ae7c9f83c011, local22_10_m0217ae7c9f83c011, local21_9_m0217ae7c9f83c011);
               if (local23_11_m0217ae7c9f83c011 == FULL) {
                  if (arg0_m0217ae7c9f83c011 < local20_8_m0217ae7c9f83c011 + 1
                     && arg3_m0217ae7c9f83c011 > local20_8_m0217ae7c9f83c011
                     && arg1_m0217ae7c9f83c011 < local22_10_m0217ae7c9f83c011 + 1
                     && arg4_m0217ae7c9f83c011 > local22_10_m0217ae7c9f83c011
                     && arg2_m0217ae7c9f83c011 < local21_9_m0217ae7c9f83c011 + 1
                     && arg5_m0217ae7c9f83c011 > local21_9_m0217ae7c9f83c011) {
                     return false;
                  }
               } else if (!local23_11_m0217ae7c9f83c011.isEmpty()) {
                  if (local19_7_m0217ae7c9f83c011 == null) {
                     local19_7_m0217ae7c9f83c011 = Shapes.create(
                        arg0_m0217ae7c9f83c011,
                        arg1_m0217ae7c9f83c011,
                        arg2_m0217ae7c9f83c011,
                        arg3_m0217ae7c9f83c011,
                        arg4_m0217ae7c9f83c011,
                        arg5_m0217ae7c9f83c011
                     );
                  }

                  if (Shapes.joinIsNotEmpty(local23_11_m0217ae7c9f83c011, local19_7_m0217ae7c9f83c011, BooleanOp.AND)) {
                     return false;
                  }
               }
            }
         }
      }

      return true;
   }

   @Override
   public double collide(
      int arg0_me425752719c3ac77,
      double arg1_me425752719c3ac77,
      double arg2_me425752719c3ac77,
      double arg3_me425752719c3ac77,
      double arg4_me425752719c3ac77,
      double arg5_me425752719c3ac77,
      double arg6_me425752719c3ac77,
      double arg7_me425752719c3ac77
   ) {
      if (arg7_me425752719c3ac77 == 0.0) {
         return 0.0;
      }

      double local16_4_me425752719c3ac77 = arg0_me425752719c3ac77 == 0 ? arg7_me425752719c3ac77 : 0.0;
      double local18_7_me425752719c3ac77 = arg0_me425752719c3ac77 == 1 ? arg7_me425752719c3ac77 : 0.0;
      double local20_10_me425752719c3ac77 = arg0_me425752719c3ac77 == 2 ? arg7_me425752719c3ac77 : 0.0;
      int local22_11_me425752719c3ac77 = Mth.floor(Math.min(arg1_me425752719c3ac77, arg1_me425752719c3ac77 + local16_4_me425752719c3ac77) - 1.0E-7) - 1;
      int local23_12_me425752719c3ac77 = Mth.floor(Math.max(arg4_me425752719c3ac77, arg4_me425752719c3ac77 + local16_4_me425752719c3ac77) + 1.0E-7) + 1;
      int local24_13_me425752719c3ac77 = Mth.floor(Math.min(arg2_me425752719c3ac77, arg2_me425752719c3ac77 + local18_7_me425752719c3ac77) - 1.0E-7) - 1;
      int local25_14_me425752719c3ac77 = Mth.floor(Math.max(arg5_me425752719c3ac77, arg5_me425752719c3ac77 + local18_7_me425752719c3ac77) + 1.0E-7) + 1;
      int local26_15_me425752719c3ac77 = Mth.floor(Math.min(arg3_me425752719c3ac77, arg3_me425752719c3ac77 + local20_10_me425752719c3ac77) - 1.0E-7) - 1;
      int local27_16_me425752719c3ac77 = Mth.floor(Math.max(arg6_me425752719c3ac77, arg6_me425752719c3ac77 + local20_10_me425752719c3ac77) + 1.0E-7) + 1;
      AABB local28_17_me425752719c3ac77 = null;

      for (int local29_18_me425752719c3ac77 = local22_11_me425752719c3ac77;
         local29_18_me425752719c3ac77 <= local23_12_me425752719c3ac77;
         local29_18_me425752719c3ac77++
      ) {
         for (int local30_19_me425752719c3ac77 = local26_15_me425752719c3ac77;
            local30_19_me425752719c3ac77 <= local27_16_me425752719c3ac77;
            local30_19_me425752719c3ac77++
         ) {
            for (int local31_20_me425752719c3ac77 = local24_13_me425752719c3ac77;
               local31_20_me425752719c3ac77 <= local25_14_me425752719c3ac77;
               local31_20_me425752719c3ac77++
            ) {
               VoxelShape local32_21_me425752719c3ac77 = this.shape(local29_18_me425752719c3ac77, local31_20_me425752719c3ac77, local30_19_me425752719c3ac77);
               if (!local32_21_me425752719c3ac77.isEmpty()) {
                  if (Math.abs(arg7_me425752719c3ac77) < 1.0E-7) {
                     return 0.0;
                  }

                  if (local32_21_me425752719c3ac77 == FULL) {
                     arg7_me425752719c3ac77 = collideCube(
                        arg0_me425752719c3ac77,
                        local29_18_me425752719c3ac77,
                        local31_20_me425752719c3ac77,
                        local30_19_me425752719c3ac77,
                        arg1_me425752719c3ac77,
                        arg2_me425752719c3ac77,
                        arg3_me425752719c3ac77,
                        arg4_me425752719c3ac77,
                        arg5_me425752719c3ac77,
                        arg6_me425752719c3ac77,
                        arg7_me425752719c3ac77
                     );
                  } else {
                     if (local28_17_me425752719c3ac77 == null) {
                        local28_17_me425752719c3ac77 = new AABB(
                           arg1_me425752719c3ac77,
                           arg2_me425752719c3ac77,
                           arg3_me425752719c3ac77,
                           arg4_me425752719c3ac77,
                           arg5_me425752719c3ac77,
                           arg6_me425752719c3ac77
                        );
                     }

                     arg7_me425752719c3ac77 = local32_21_me425752719c3ac77.collide(
                        AXES[arg0_me425752719c3ac77], local28_17_me425752719c3ac77, arg7_me425752719c3ac77
                     );
                  }
               }
            }
         }
      }

      return arg7_me425752719c3ac77;
   }

   @Override
   public boolean solid(int arg0_m57cb21f7d98e08c0, int arg1_m57cb21f7d98e08c0, int arg2_m57cb21f7d98e08c0) {
      this.pos.set(arg0_m57cb21f7d98e08c0, arg1_m57cb21f7d98e08c0, arg2_m57cb21f7d98e08c0);
      return !this.level.getBlockState(this.pos).getCollisionShape(this.level, this.pos).isEmpty();
   }

   private static double collideCube(
      int arg0_meb098564469164c6,
      int arg1_meb098564469164c6,
      int arg2_meb098564469164c6,
      int arg3_meb098564469164c6,
      double arg4_meb098564469164c6,
      double arg5_meb098564469164c6,
      double arg6_meb098564469164c6,
      double arg7_meb098564469164c6,
      double arg8_meb098564469164c6,
      double arg9_meb098564469164c6,
      double arg10_meb098564469164c6
   ) {
      double local18_1_meb098564469164c6;
      double local20_2_meb098564469164c6;
      double local22_3_meb098564469164c6;
      double local24_4_meb098564469164c6;
      double local26_5_meb098564469164c6;
      double local28_7_meb098564469164c6;
      double local30_8_meb098564469164c6;
      int local32_6_meb098564469164c6;
      int local33_9_meb098564469164c6;
      if (arg0_meb098564469164c6 == 0) {
         local18_1_meb098564469164c6 = arg4_meb098564469164c6;
         local20_2_meb098564469164c6 = arg7_meb098564469164c6;
         local22_3_meb098564469164c6 = arg1_meb098564469164c6;
         local24_4_meb098564469164c6 = arg5_meb098564469164c6;
         local26_5_meb098564469164c6 = arg8_meb098564469164c6;
         local32_6_meb098564469164c6 = arg2_meb098564469164c6;
         local28_7_meb098564469164c6 = arg6_meb098564469164c6;
         local30_8_meb098564469164c6 = arg9_meb098564469164c6;
         local33_9_meb098564469164c6 = arg3_meb098564469164c6;
      } else if (arg0_meb098564469164c6 == 1) {
         local18_1_meb098564469164c6 = arg5_meb098564469164c6;
         local20_2_meb098564469164c6 = arg8_meb098564469164c6;
         local22_3_meb098564469164c6 = arg2_meb098564469164c6;
         local24_4_meb098564469164c6 = arg4_meb098564469164c6;
         local26_5_meb098564469164c6 = arg7_meb098564469164c6;
         local32_6_meb098564469164c6 = arg1_meb098564469164c6;
         local28_7_meb098564469164c6 = arg6_meb098564469164c6;
         local30_8_meb098564469164c6 = arg9_meb098564469164c6;
         local33_9_meb098564469164c6 = arg3_meb098564469164c6;
      } else {
         local18_1_meb098564469164c6 = arg6_meb098564469164c6;
         local20_2_meb098564469164c6 = arg9_meb098564469164c6;
         local22_3_meb098564469164c6 = arg3_meb098564469164c6;
         local24_4_meb098564469164c6 = arg4_meb098564469164c6;
         local26_5_meb098564469164c6 = arg7_meb098564469164c6;
         local32_6_meb098564469164c6 = arg1_meb098564469164c6;
         local28_7_meb098564469164c6 = arg5_meb098564469164c6;
         local30_8_meb098564469164c6 = arg8_meb098564469164c6;
         local33_9_meb098564469164c6 = arg2_meb098564469164c6;
      }

      if (local24_4_meb098564469164c6 + 1.0E-7 < local32_6_meb098564469164c6 + 1
         && local26_5_meb098564469164c6 - 1.0E-7 >= local32_6_meb098564469164c6
         && local28_7_meb098564469164c6 + 1.0E-7 < local33_9_meb098564469164c6 + 1
         && local30_8_meb098564469164c6 - 1.0E-7 >= local33_9_meb098564469164c6) {
         if (arg10_meb098564469164c6 > 0.0) {
            if (local20_2_meb098564469164c6 - 1.0E-7 < local22_3_meb098564469164c6) {
               double local34_32_meb098564469164c6 = local22_3_meb098564469164c6 - local20_2_meb098564469164c6;
               if (local34_32_meb098564469164c6 >= -1.0E-7) {
                  arg10_meb098564469164c6 = Math.min(arg10_meb098564469164c6, local34_32_meb098564469164c6);
               }
            }
         } else if (local18_1_meb098564469164c6 + 1.0E-7 >= local22_3_meb098564469164c6 + 1.0) {
            double local34_35_meb098564469164c6 = local22_3_meb098564469164c6 + 1.0 - local18_1_meb098564469164c6;
            if (local34_35_meb098564469164c6 <= 1.0E-7) {
               arg10_meb098564469164c6 = Math.max(arg10_meb098564469164c6, local34_35_meb098564469164c6);
            }
         }

         return arg10_meb098564469164c6;
      } else {
         return arg10_meb098564469164c6;
      }
   }

   @Override
   public boolean fluid(int arg0_m5a689adbbff97738, int arg1_m5a689adbbff97738, int arg2_m5a689adbbff97738) {
      this.pos.set(arg0_m5a689adbbff97738, arg1_m5a689adbbff97738, arg2_m5a689adbbff97738);
      return !this.level.getFluidState(this.pos).isEmpty();
   }

   private VoxelShape shape(int arg0_m0301670b2f92e6b0, int arg1_m0301670b2f92e6b0, int arg2_m0301670b2f92e6b0) {
      long local4_1_m0301670b2f92e6b0 = BlockPos.asLong(arg0_m0301670b2f92e6b0, arg1_m0301670b2f92e6b0, arg2_m0301670b2f92e6b0);
      VoxelShape local6_2_m0301670b2f92e6b0 = this.shapes.get(local4_1_m0301670b2f92e6b0);
      if (local6_2_m0301670b2f92e6b0 == null) {
         this.pos.set(arg0_m0301670b2f92e6b0, arg1_m0301670b2f92e6b0, arg2_m0301670b2f92e6b0);
         BlockState local7_3_m0301670b2f92e6b0 = this.level.getBlockState(this.pos);
         VoxelShape local8_6_m0301670b2f92e6b0 = local7_3_m0301670b2f92e6b0.isAir()
            ? Shapes.empty()
            : this.context.getCollisionShape(local7_3_m0301670b2f92e6b0, this.level, this.pos);
         local6_2_m0301670b2f92e6b0 = local8_6_m0301670b2f92e6b0 == Shapes.block()
            ? FULL
            : (
               local8_6_m0301670b2f92e6b0.isEmpty()
                  ? Shapes.empty()
                  : local8_6_m0301670b2f92e6b0.move(arg0_m0301670b2f92e6b0, arg1_m0301670b2f92e6b0, arg2_m0301670b2f92e6b0)
            );
         this.shapes.put(local4_1_m0301670b2f92e6b0, local6_2_m0301670b2f92e6b0);
      }

      return local6_2_m0301670b2f92e6b0;
   }

   public WorldVoxels(Level arg0_m425d2155a9bfe112, Entity arg1_m425d2155a9bfe112) {
      this.level = arg0_m425d2155a9bfe112;
      this.context = arg1_m425d2155a9bfe112 == null ? CollisionContext.empty() : CollisionContext.of(arg1_m425d2155a9bfe112);
   }

   @Override
   public double friction(int arg0_mf7e9c301908a34b1, int arg1_mf7e9c301908a34b1, int arg2_mf7e9c301908a34b1) {
      this.pos.set(arg0_mf7e9c301908a34b1, arg1_mf7e9c301908a34b1, arg2_mf7e9c301908a34b1);
      return this.level.getBlockState(this.pos).getBlock().getFriction();
   }
}
