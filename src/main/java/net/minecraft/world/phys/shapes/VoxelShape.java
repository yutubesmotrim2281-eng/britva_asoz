package net.minecraft.world.phys.shapes;

import com.google.common.collect.Lists;
import com.google.common.math.DoubleMath;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.AxisCycle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public abstract class VoxelShape {
   protected final DiscreteVoxelShape shape;
   @Nullable
   private VoxelShape[] faces;

   public double min(Direction.Axis arg0_mf8a364ba3c952446) {
      int local2_1_mf8a364ba3c952446 = this.shape.firstFull(arg0_mf8a364ba3c952446);
      return local2_1_mf8a364ba3c952446 >= this.shape.getSize(arg0_mf8a364ba3c952446)
         ? Double.POSITIVE_INFINITY
         : this.get(arg0_mf8a364ba3c952446, local2_1_mf8a364ba3c952446);
   }

   public void forAllBoxes(Shapes.DoubleLineConsumer arg0_m7779c05eb458917d) {
      DoubleList local2_1_m7779c05eb458917d = this.getCoords(Direction.Axis.X);
      DoubleList local3_2_m7779c05eb458917d = this.getCoords(Direction.Axis.Y);
      DoubleList local4_3_m7779c05eb458917d = this.getCoords(Direction.Axis.Z);
      this.shape
         .forAllBoxes(
            (arg4_m0e5279b4b66a0f64, arg5_m0e5279b4b66a0f64, arg6_m0e5279b4b66a0f64, arg7_m0e5279b4b66a0f64, arg8_m0e5279b4b66a0f64, arg9_m0e5279b4b66a0f64) -> arg0_m7779c05eb458917d.consume(
               local2_1_m7779c05eb458917d.getDouble(arg4_m0e5279b4b66a0f64),
               local3_2_m7779c05eb458917d.getDouble(arg5_m0e5279b4b66a0f64),
               local4_3_m7779c05eb458917d.getDouble(arg6_m0e5279b4b66a0f64),
               local2_1_m7779c05eb458917d.getDouble(arg7_m0e5279b4b66a0f64),
               local3_2_m7779c05eb458917d.getDouble(arg8_m0e5279b4b66a0f64),
               local4_3_m7779c05eb458917d.getDouble(arg9_m0e5279b4b66a0f64)
            ),
            true
         );
   }

   @Override
   public String toString() {
      return this.isEmpty() ? "EMPTY" : "VoxelShape[" + this.bounds() + "]";
   }

   public VoxelShape optimize() {
      VoxelShape[] local1_1_m55027ed9e371865b = new VoxelShape[]{Shapes.empty()};
      this.forAllBoxes(
         (arg1_m841ebc1471d1b717, arg2_m841ebc1471d1b717, arg3_m841ebc1471d1b717, arg4_m841ebc1471d1b717, arg5_m841ebc1471d1b717, arg6_m841ebc1471d1b717) -> local1_1_m55027ed9e371865b[0] = Shapes.joinUnoptimized(
            local1_1_m55027ed9e371865b[0],
            Shapes.box(
               arg1_m841ebc1471d1b717, arg2_m841ebc1471d1b717, arg3_m841ebc1471d1b717, arg4_m841ebc1471d1b717, arg5_m841ebc1471d1b717, arg6_m841ebc1471d1b717
            ),
            BooleanOp.OR
         )
      );
      return local1_1_m55027ed9e371865b[0];
   }

   public double collide(Direction.Axis arg0_m2259b4ce24b065da, AABB arg1_m2259b4ce24b065da, double arg2_m2259b4ce24b065da) {
      return this.collideX(AxisCycle.between(arg0_m2259b4ce24b065da, Direction.Axis.X), arg1_m2259b4ce24b065da, arg2_m2259b4ce24b065da);
   }

   private VoxelShape calculateFace(Direction arg0_mdcf9a5e59ee1b5e0) {
      Direction.Axis local2_1_mdcf9a5e59ee1b5e0 = arg0_mdcf9a5e59ee1b5e0.getAxis();
      if (this.isCubeLikeAlong(local2_1_mdcf9a5e59ee1b5e0)) {
         return this;
      } else {
         Direction.AxisDirection local3_3_mdcf9a5e59ee1b5e0 = arg0_mdcf9a5e59ee1b5e0.getAxisDirection();
         int local4_6_mdcf9a5e59ee1b5e0 = this.findIndex(
            local2_1_mdcf9a5e59ee1b5e0, local3_3_mdcf9a5e59ee1b5e0 == Direction.AxisDirection.POSITIVE ? 0.9999999 : 1.0E-7
         );
         SliceShape local5_7_mdcf9a5e59ee1b5e0 = new SliceShape(this, local2_1_mdcf9a5e59ee1b5e0, local4_6_mdcf9a5e59ee1b5e0);
         if (local5_7_mdcf9a5e59ee1b5e0.isEmpty()) {
            return Shapes.empty();
         } else {
            return local5_7_mdcf9a5e59ee1b5e0.isCubeLike() ? Shapes.block() : local5_7_mdcf9a5e59ee1b5e0;
         }
      }
   }

   public abstract DoubleList getCoords(Direction.Axis var1);

   public Optional<Vec3> closestPointTo(Vec3 arg0_mb6475f489f164495) {
      if (this.isEmpty()) {
         return Optional.empty();
      }

      Vec3[] local2_2_mb6475f489f164495 = new Vec3[1];
      this.forAllBoxes(
         (arg2_m8cd93d8d11c38144, arg3_m8cd93d8d11c38144, arg4_m8cd93d8d11c38144, arg5_m8cd93d8d11c38144, arg6_m8cd93d8d11c38144, arg7_m8cd93d8d11c38144) -> {
            double local14_1_m8cd93d8d11c38144 = Mth.clamp(arg0_mb6475f489f164495.x(), arg2_m8cd93d8d11c38144, arg5_m8cd93d8d11c38144);
            double local16_2_m8cd93d8d11c38144 = Mth.clamp(arg0_mb6475f489f164495.y(), arg3_m8cd93d8d11c38144, arg6_m8cd93d8d11c38144);
            double local18_3_m8cd93d8d11c38144 = Mth.clamp(arg0_mb6475f489f164495.z(), arg4_m8cd93d8d11c38144, arg7_m8cd93d8d11c38144);
            if (local2_2_mb6475f489f164495[0] == null
               || arg0_mb6475f489f164495.distanceToSqr(local14_1_m8cd93d8d11c38144, local16_2_m8cd93d8d11c38144, local18_3_m8cd93d8d11c38144)
                  < arg0_mb6475f489f164495.distanceToSqr(local2_2_mb6475f489f164495[0])) {
               local2_2_mb6475f489f164495[0] = new Vec3(local14_1_m8cd93d8d11c38144, local16_2_m8cd93d8d11c38144, local18_3_m8cd93d8d11c38144);
            }
         }
      );
      return Optional.of(local2_2_mb6475f489f164495[0]);
   }

   private boolean isCubeLikeAlong(Direction.Axis arg0_m7750aa94ff5c3ea3) {
      DoubleList local2_1_m7750aa94ff5c3ea3 = this.getCoords(arg0_m7750aa94ff5c3ea3);
      return local2_1_m7750aa94ff5c3ea3.size() == 2
         && DoubleMath.fuzzyEquals(local2_1_m7750aa94ff5c3ea3.getDouble(0), 0.0, 1.0E-7)
         && DoubleMath.fuzzyEquals(local2_1_m7750aa94ff5c3ea3.getDouble(1), 1.0, 1.0E-7);
   }

   public VoxelShape getFaceShape(Direction arg0_maa2e73bdd0f3d9d0) {
      if (!this.isEmpty() && this != Shapes.block()) {
         if (this.faces != null) {
            VoxelShape local2_1_maa2e73bdd0f3d9d0 = this.faces[arg0_maa2e73bdd0f3d9d0.ordinal()];
            if (local2_1_maa2e73bdd0f3d9d0 != null) {
               return local2_1_maa2e73bdd0f3d9d0;
            }
         } else {
            this.faces = new VoxelShape[6];
         }

         VoxelShape local2_5_maa2e73bdd0f3d9d0 = this.calculateFace(arg0_maa2e73bdd0f3d9d0);
         this.faces[arg0_maa2e73bdd0f3d9d0.ordinal()] = local2_5_maa2e73bdd0f3d9d0;
         return local2_5_maa2e73bdd0f3d9d0;
      } else {
         return this;
      }
   }

   protected int findIndex(Direction.Axis arg0_m93643c3799619b61, double arg1_m93643c3799619b61) {
      return Mth.binarySearch(
            0,
            this.shape.getSize(arg0_m93643c3799619b61) + 1,
            arg2_m52d86af53ca1ca03 -> arg1_m93643c3799619b61 < this.get(arg0_m93643c3799619b61, arg2_m52d86af53ca1ca03)
         )
         - 1;
   }

   public List<AABB> toAabbs() {
      List<AABB> local1_1_m287716c07c3f65de = Lists.newArrayList();
      this.forAllBoxes(
         (arg1_meaf8feee6c78f03d, arg2_meaf8feee6c78f03d, arg3_meaf8feee6c78f03d, arg4_meaf8feee6c78f03d, arg5_meaf8feee6c78f03d, arg6_meaf8feee6c78f03d) -> local1_1_m287716c07c3f65de.add(
            new AABB(
               arg1_meaf8feee6c78f03d, arg2_meaf8feee6c78f03d, arg3_meaf8feee6c78f03d, arg4_meaf8feee6c78f03d, arg5_meaf8feee6c78f03d, arg6_meaf8feee6c78f03d
            )
         )
      );
      return local1_1_m287716c07c3f65de;
   }

   public boolean isEmpty() {
      return this.shape.isEmpty();
   }

   protected VoxelShape(DiscreteVoxelShape arg0_mb19c8e4f9719e56d) {
      this.shape = arg0_mb19c8e4f9719e56d;
   }

   public double max(Direction.Axis arg0_m2f5aebdc6228e5b2) {
      int local2_1_m2f5aebdc6228e5b2 = this.shape.lastFull(arg0_m2f5aebdc6228e5b2);
      return local2_1_m2f5aebdc6228e5b2 <= 0 ? Double.NEGATIVE_INFINITY : this.get(arg0_m2f5aebdc6228e5b2, local2_1_m2f5aebdc6228e5b2);
   }

   public VoxelShape move(Vec3 arg0_md1bc3d274b6a97aa) {
      return this.move(arg0_md1bc3d274b6a97aa.x, arg0_md1bc3d274b6a97aa.y, arg0_md1bc3d274b6a97aa.z);
   }

   public double max(Direction.Axis arg0_mbd615900d06b7cb8, double arg1_mbd615900d06b7cb8, double arg2_mbd615900d06b7cb8) {
      Direction.Axis local6_1_mbd615900d06b7cb8 = AxisCycle.FORWARD.cycle(arg0_mbd615900d06b7cb8);
      Direction.Axis local7_2_mbd615900d06b7cb8 = AxisCycle.BACKWARD.cycle(arg0_mbd615900d06b7cb8);
      int local8_3_mbd615900d06b7cb8 = this.findIndex(local6_1_mbd615900d06b7cb8, arg1_mbd615900d06b7cb8);
      int local9_4_mbd615900d06b7cb8 = this.findIndex(local7_2_mbd615900d06b7cb8, arg2_mbd615900d06b7cb8);
      int local10_5_mbd615900d06b7cb8 = this.shape.lastFull(arg0_mbd615900d06b7cb8, local8_3_mbd615900d06b7cb8, local9_4_mbd615900d06b7cb8);
      return local10_5_mbd615900d06b7cb8 <= 0 ? Double.NEGATIVE_INFINITY : this.get(arg0_mbd615900d06b7cb8, local10_5_mbd615900d06b7cb8);
   }

   protected double get(Direction.Axis arg0_m8b336c107c2e0937, int arg1_m8b336c107c2e0937) {
      return this.getCoords(arg0_m8b336c107c2e0937).getDouble(arg1_m8b336c107c2e0937);
   }

   protected double collideX(AxisCycle arg0_m05ee048f2e4b7163, AABB arg1_m05ee048f2e4b7163, double arg2_m05ee048f2e4b7163) {
      if (this.isEmpty()) {
         return arg2_m05ee048f2e4b7163;
      }

      if (Math.abs(arg2_m05ee048f2e4b7163) < 1.0E-7) {
         return 0.0;
      }

      AxisCycle local5_3_m05ee048f2e4b7163 = arg0_m05ee048f2e4b7163.inverse();
      Direction.Axis local6_4_m05ee048f2e4b7163 = local5_3_m05ee048f2e4b7163.cycle(Direction.Axis.X);
      Direction.Axis local7_5_m05ee048f2e4b7163 = local5_3_m05ee048f2e4b7163.cycle(Direction.Axis.Y);
      Direction.Axis local8_6_m05ee048f2e4b7163 = local5_3_m05ee048f2e4b7163.cycle(Direction.Axis.Z);
      double local9_7_m05ee048f2e4b7163 = arg1_m05ee048f2e4b7163.max(local6_4_m05ee048f2e4b7163);
      double local11_8_m05ee048f2e4b7163 = arg1_m05ee048f2e4b7163.min(local6_4_m05ee048f2e4b7163);
      int local13_9_m05ee048f2e4b7163 = this.findIndex(local6_4_m05ee048f2e4b7163, local11_8_m05ee048f2e4b7163 + 1.0E-7);
      int local14_10_m05ee048f2e4b7163 = this.findIndex(local6_4_m05ee048f2e4b7163, local9_7_m05ee048f2e4b7163 - 1.0E-7);
      int local15_11_m05ee048f2e4b7163 = Math.max(
         0, this.findIndex(local7_5_m05ee048f2e4b7163, arg1_m05ee048f2e4b7163.min(local7_5_m05ee048f2e4b7163) + 1.0E-7)
      );
      int local16_12_m05ee048f2e4b7163 = Math.min(
         this.shape.getSize(local7_5_m05ee048f2e4b7163),
         this.findIndex(local7_5_m05ee048f2e4b7163, arg1_m05ee048f2e4b7163.max(local7_5_m05ee048f2e4b7163) - 1.0E-7) + 1
      );
      int local17_13_m05ee048f2e4b7163 = Math.max(
         0, this.findIndex(local8_6_m05ee048f2e4b7163, arg1_m05ee048f2e4b7163.min(local8_6_m05ee048f2e4b7163) + 1.0E-7)
      );
      int local18_14_m05ee048f2e4b7163 = Math.min(
         this.shape.getSize(local8_6_m05ee048f2e4b7163),
         this.findIndex(local8_6_m05ee048f2e4b7163, arg1_m05ee048f2e4b7163.max(local8_6_m05ee048f2e4b7163) - 1.0E-7) + 1
      );
      int local19_15_m05ee048f2e4b7163 = this.shape.getSize(local6_4_m05ee048f2e4b7163);
      if (arg2_m05ee048f2e4b7163 > 0.0) {
         for (int local20_16_m05ee048f2e4b7163 = local14_10_m05ee048f2e4b7163 + 1;
            local20_16_m05ee048f2e4b7163 < local19_15_m05ee048f2e4b7163;
            local20_16_m05ee048f2e4b7163++
         ) {
            for (int local21_17_m05ee048f2e4b7163 = local15_11_m05ee048f2e4b7163;
               local21_17_m05ee048f2e4b7163 < local16_12_m05ee048f2e4b7163;
               local21_17_m05ee048f2e4b7163++
            ) {
               for (int local22_18_m05ee048f2e4b7163 = local17_13_m05ee048f2e4b7163;
                  local22_18_m05ee048f2e4b7163 < local18_14_m05ee048f2e4b7163;
                  local22_18_m05ee048f2e4b7163++
               ) {
                  if (this.shape
                     .isFullWide(local5_3_m05ee048f2e4b7163, local20_16_m05ee048f2e4b7163, local21_17_m05ee048f2e4b7163, local22_18_m05ee048f2e4b7163)) {
                     double local23_19_m05ee048f2e4b7163 = this.get(local6_4_m05ee048f2e4b7163, local20_16_m05ee048f2e4b7163) - local9_7_m05ee048f2e4b7163;
                     if (local23_19_m05ee048f2e4b7163 >= -1.0E-7) {
                        arg2_m05ee048f2e4b7163 = Math.min(arg2_m05ee048f2e4b7163, local23_19_m05ee048f2e4b7163);
                     }

                     return arg2_m05ee048f2e4b7163;
                  }
               }
            }
         }
      } else if (arg2_m05ee048f2e4b7163 < 0.0) {
         for (int local20_26_m05ee048f2e4b7163 = local13_9_m05ee048f2e4b7163 - 1; local20_26_m05ee048f2e4b7163 >= 0; local20_26_m05ee048f2e4b7163--) {
            for (int local21_27_m05ee048f2e4b7163 = local15_11_m05ee048f2e4b7163;
               local21_27_m05ee048f2e4b7163 < local16_12_m05ee048f2e4b7163;
               local21_27_m05ee048f2e4b7163++
            ) {
               for (int local22_28_m05ee048f2e4b7163 = local17_13_m05ee048f2e4b7163;
                  local22_28_m05ee048f2e4b7163 < local18_14_m05ee048f2e4b7163;
                  local22_28_m05ee048f2e4b7163++
               ) {
                  if (this.shape
                     .isFullWide(local5_3_m05ee048f2e4b7163, local20_26_m05ee048f2e4b7163, local21_27_m05ee048f2e4b7163, local22_28_m05ee048f2e4b7163)) {
                     double local23_29_m05ee048f2e4b7163 = this.get(local6_4_m05ee048f2e4b7163, local20_26_m05ee048f2e4b7163 + 1) - local11_8_m05ee048f2e4b7163;
                     if (local23_29_m05ee048f2e4b7163 <= 1.0E-7) {
                        arg2_m05ee048f2e4b7163 = Math.max(arg2_m05ee048f2e4b7163, local23_29_m05ee048f2e4b7163);
                     }

                     return arg2_m05ee048f2e4b7163;
                  }
               }
            }
         }
      }

      return arg2_m05ee048f2e4b7163;
   }

   public double min(Direction.Axis arg0_m1810fe2dc911f509, double arg1_m1810fe2dc911f509, double arg2_m1810fe2dc911f509) {
      Direction.Axis local6_1_m1810fe2dc911f509 = AxisCycle.FORWARD.cycle(arg0_m1810fe2dc911f509);
      Direction.Axis local7_2_m1810fe2dc911f509 = AxisCycle.BACKWARD.cycle(arg0_m1810fe2dc911f509);
      int local8_3_m1810fe2dc911f509 = this.findIndex(local6_1_m1810fe2dc911f509, arg1_m1810fe2dc911f509);
      int local9_4_m1810fe2dc911f509 = this.findIndex(local7_2_m1810fe2dc911f509, arg2_m1810fe2dc911f509);
      int local10_5_m1810fe2dc911f509 = this.shape.firstFull(arg0_m1810fe2dc911f509, local8_3_m1810fe2dc911f509, local9_4_m1810fe2dc911f509);
      return local10_5_m1810fe2dc911f509 >= this.shape.getSize(arg0_m1810fe2dc911f509)
         ? Double.POSITIVE_INFINITY
         : this.get(arg0_m1810fe2dc911f509, local10_5_m1810fe2dc911f509);
   }

   @Nullable
   public BlockHitResult clip(Vec3 arg0_mc0f093e59b9bcff5, Vec3 arg1_mc0f093e59b9bcff5, BlockPos arg2_mc0f093e59b9bcff5) {
      if (this.isEmpty()) {
         return null;
      }

      Vec3 local4_2_mc0f093e59b9bcff5 = arg1_mc0f093e59b9bcff5.subtract(arg0_mc0f093e59b9bcff5);
      if (local4_2_mc0f093e59b9bcff5.lengthSqr() < 1.0E-7) {
         return null;
      }

      Vec3 local5_4_mc0f093e59b9bcff5 = arg0_mc0f093e59b9bcff5.add(local4_2_mc0f093e59b9bcff5.scale(0.001));
      return this.shape
            .isFullWide(
               this.findIndex(Direction.Axis.X, local5_4_mc0f093e59b9bcff5.x - arg2_mc0f093e59b9bcff5.getX()),
               this.findIndex(Direction.Axis.Y, local5_4_mc0f093e59b9bcff5.y - arg2_mc0f093e59b9bcff5.getY()),
               this.findIndex(Direction.Axis.Z, local5_4_mc0f093e59b9bcff5.z - arg2_mc0f093e59b9bcff5.getZ())
            )
         ? new BlockHitResult(
            local5_4_mc0f093e59b9bcff5,
            Direction.getApproximateNearest(local4_2_mc0f093e59b9bcff5.x, local4_2_mc0f093e59b9bcff5.y, local4_2_mc0f093e59b9bcff5.z).getOpposite(),
            arg2_mc0f093e59b9bcff5,
            true
         )
         : AABB.clip(this.toAabbs(), arg0_mc0f093e59b9bcff5, arg1_mc0f093e59b9bcff5, arg2_mc0f093e59b9bcff5);
   }

   public VoxelShape singleEncompassing() {
      return this.isEmpty()
         ? Shapes.empty()
         : Shapes.box(
            this.min(Direction.Axis.X),
            this.min(Direction.Axis.Y),
            this.min(Direction.Axis.Z),
            this.max(Direction.Axis.X),
            this.max(Direction.Axis.Y),
            this.max(Direction.Axis.Z)
         );
   }

   public void forAllEdges(Shapes.DoubleLineConsumer arg0_m825cb09a787aba53) {
      this.shape
         .forAllEdges(
            (arg1_m2b2a1ab4fa1241bf, arg2_m2b2a1ab4fa1241bf, arg3_m2b2a1ab4fa1241bf, arg4_m2b2a1ab4fa1241bf, arg5_m2b2a1ab4fa1241bf, arg6_m2b2a1ab4fa1241bf) -> arg0_m825cb09a787aba53.consume(
               this.get(Direction.Axis.X, arg1_m2b2a1ab4fa1241bf),
               this.get(Direction.Axis.Y, arg2_m2b2a1ab4fa1241bf),
               this.get(Direction.Axis.Z, arg3_m2b2a1ab4fa1241bf),
               this.get(Direction.Axis.X, arg4_m2b2a1ab4fa1241bf),
               this.get(Direction.Axis.Y, arg5_m2b2a1ab4fa1241bf),
               this.get(Direction.Axis.Z, arg6_m2b2a1ab4fa1241bf)
            ),
            true
         );
   }

   public AABB bounds() {
      if (this.isEmpty()) {
         throw (UnsupportedOperationException)Util.pauseInIde(new UnsupportedOperationException("No bounds for empty shape."));
      } else {
         return new AABB(
            this.min(Direction.Axis.X),
            this.min(Direction.Axis.Y),
            this.min(Direction.Axis.Z),
            this.max(Direction.Axis.X),
            this.max(Direction.Axis.Y),
            this.max(Direction.Axis.Z)
         );
      }
   }

   protected boolean isCubeLike() {
      for (Direction.Axis local4_2_m002f6b3ee1eff4de : Direction.Axis.VALUES) {
         if (!this.isCubeLikeAlong(local4_2_m002f6b3ee1eff4de)) {
            return false;
         }
      }

      return true;
   }

   public VoxelShape move(double arg0_mb72a0a14741523b3, double arg1_mb72a0a14741523b3, double arg2_mb72a0a14741523b3) {
      return this.isEmpty()
         ? Shapes.empty()
         : new ArrayVoxelShape(
            this.shape,
            new OffsetDoubleList(this.getCoords(Direction.Axis.X), arg0_mb72a0a14741523b3),
            new OffsetDoubleList(this.getCoords(Direction.Axis.Y), arg1_mb72a0a14741523b3),
            new OffsetDoubleList(this.getCoords(Direction.Axis.Z), arg2_mb72a0a14741523b3)
         );
   }
}
