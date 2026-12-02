package net.minecraft.world.phys;

import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.joml.Vector3f;

public class AABB {
   private static final double EPSILON = 1.0E-7;
   public final double minX;
   public final double minY;
   public final double minZ;
   public final double maxX;
   public final double maxY;
   public final double maxZ;

   public AABB inflate(double arg0_m34c507f07596e448) {
      return this.inflate(arg0_m34c507f07596e448, arg0_m34c507f07596e448, arg0_m34c507f07596e448);
   }

   public AABB contract(double arg0_me8d7edc6951a93f9, double arg1_me8d7edc6951a93f9, double arg2_me8d7edc6951a93f9) {
      double local7_1_me8d7edc6951a93f9 = this.minX;
      double local9_2_me8d7edc6951a93f9 = this.minY;
      double local11_3_me8d7edc6951a93f9 = this.minZ;
      double local13_4_me8d7edc6951a93f9 = this.maxX;
      double local15_5_me8d7edc6951a93f9 = this.maxY;
      double local17_6_me8d7edc6951a93f9 = this.maxZ;
      if (arg0_me8d7edc6951a93f9 < 0.0) {
         local7_1_me8d7edc6951a93f9 -= arg0_me8d7edc6951a93f9;
      } else if (arg0_me8d7edc6951a93f9 > 0.0) {
         local13_4_me8d7edc6951a93f9 -= arg0_me8d7edc6951a93f9;
      }

      if (arg1_me8d7edc6951a93f9 < 0.0) {
         local9_2_me8d7edc6951a93f9 -= arg1_me8d7edc6951a93f9;
      } else if (arg1_me8d7edc6951a93f9 > 0.0) {
         local15_5_me8d7edc6951a93f9 -= arg1_me8d7edc6951a93f9;
      }

      if (arg2_me8d7edc6951a93f9 < 0.0) {
         local11_3_me8d7edc6951a93f9 -= arg2_me8d7edc6951a93f9;
      } else if (arg2_me8d7edc6951a93f9 > 0.0) {
         local17_6_me8d7edc6951a93f9 -= arg2_me8d7edc6951a93f9;
      }

      return new AABB(
         local7_1_me8d7edc6951a93f9,
         local9_2_me8d7edc6951a93f9,
         local11_3_me8d7edc6951a93f9,
         local13_4_me8d7edc6951a93f9,
         local15_5_me8d7edc6951a93f9,
         local17_6_me8d7edc6951a93f9
      );
   }

   public boolean intersects(AABB arg0_m73db99e3fbfbc73a) {
      return this.intersects(
         arg0_m73db99e3fbfbc73a.minX,
         arg0_m73db99e3fbfbc73a.minY,
         arg0_m73db99e3fbfbc73a.minZ,
         arg0_m73db99e3fbfbc73a.maxX,
         arg0_m73db99e3fbfbc73a.maxY,
         arg0_m73db99e3fbfbc73a.maxZ
      );
   }

   public boolean intersects(
      double arg0_m80ff6d796172e40f,
      double arg1_m80ff6d796172e40f,
      double arg2_m80ff6d796172e40f,
      double arg3_m80ff6d796172e40f,
      double arg4_m80ff6d796172e40f,
      double arg5_m80ff6d796172e40f
   ) {
      return this.minX < arg3_m80ff6d796172e40f
         && this.maxX > arg0_m80ff6d796172e40f
         && this.minY < arg4_m80ff6d796172e40f
         && this.maxY > arg1_m80ff6d796172e40f
         && this.minZ < arg5_m80ff6d796172e40f
         && this.maxZ > arg2_m80ff6d796172e40f;
   }

   public double min(Direction.Axis arg0_m9e58672827be0f8b) {
      return arg0_m9e58672827be0f8b.choose(this.minX, this.minY, this.minZ);
   }

   public AABB setMaxY(double arg0_m5ccc910bf7220994) {
      return new AABB(this.minX, this.minY, this.minZ, this.maxX, arg0_m5ccc910bf7220994, this.maxZ);
   }

   public AABB(BlockPos arg0_mbf8e2a18f30c83f0) {
      this(
         arg0_mbf8e2a18f30c83f0.getX(),
         arg0_mbf8e2a18f30c83f0.getY(),
         arg0_mbf8e2a18f30c83f0.getZ(),
         arg0_mbf8e2a18f30c83f0.getX() + 1,
         arg0_mbf8e2a18f30c83f0.getY() + 1,
         arg0_mbf8e2a18f30c83f0.getZ() + 1
      );
   }

   public AABB minmax(AABB arg0_m6249f1033c5ec311) {
      double local2_1_m6249f1033c5ec311 = Math.min(this.minX, arg0_m6249f1033c5ec311.minX);
      double local4_2_m6249f1033c5ec311 = Math.min(this.minY, arg0_m6249f1033c5ec311.minY);
      double local6_3_m6249f1033c5ec311 = Math.min(this.minZ, arg0_m6249f1033c5ec311.minZ);
      double local8_4_m6249f1033c5ec311 = Math.max(this.maxX, arg0_m6249f1033c5ec311.maxX);
      double local10_5_m6249f1033c5ec311 = Math.max(this.maxY, arg0_m6249f1033c5ec311.maxY);
      double local12_6_m6249f1033c5ec311 = Math.max(this.maxZ, arg0_m6249f1033c5ec311.maxZ);
      return new AABB(
         local2_1_m6249f1033c5ec311,
         local4_2_m6249f1033c5ec311,
         local6_3_m6249f1033c5ec311,
         local8_4_m6249f1033c5ec311,
         local10_5_m6249f1033c5ec311,
         local12_6_m6249f1033c5ec311
      );
   }

   public double getSize() {
      double local1_1_m839f13bf85cdedae = this.getXsize();
      double local3_2_m839f13bf85cdedae = this.getYsize();
      double local5_3_m839f13bf85cdedae = this.getZsize();
      return (local1_1_m839f13bf85cdedae + local3_2_m839f13bf85cdedae + local5_3_m839f13bf85cdedae) / 3.0;
   }

   public AABB setMinZ(double arg0_m2919f7a0a8385faf) {
      return new AABB(this.minX, this.minY, arg0_m2919f7a0a8385faf, this.maxX, this.maxY, this.maxZ);
   }

   public Vec3 getMaxPosition() {
      return new Vec3(this.maxX, this.maxY, this.maxZ);
   }

   public double distanceToSqr(Vec3 arg0_m1fdc6eaffb70efb8) {
      double local2_1_m1fdc6eaffb70efb8 = Math.max(Math.max(this.minX - arg0_m1fdc6eaffb70efb8.x, arg0_m1fdc6eaffb70efb8.x - this.maxX), 0.0);
      double local4_2_m1fdc6eaffb70efb8 = Math.max(Math.max(this.minY - arg0_m1fdc6eaffb70efb8.y, arg0_m1fdc6eaffb70efb8.y - this.maxY), 0.0);
      double local6_3_m1fdc6eaffb70efb8 = Math.max(Math.max(this.minZ - arg0_m1fdc6eaffb70efb8.z, arg0_m1fdc6eaffb70efb8.z - this.maxZ), 0.0);
      return Mth.lengthSquared(local2_1_m1fdc6eaffb70efb8, local4_2_m1fdc6eaffb70efb8, local6_3_m1fdc6eaffb70efb8);
   }

   public AABB inflate(double arg0_mb26e96d33553e14b, double arg1_mb26e96d33553e14b, double arg2_mb26e96d33553e14b) {
      double local7_1_mb26e96d33553e14b = this.minX - arg0_mb26e96d33553e14b;
      double local9_2_mb26e96d33553e14b = this.minY - arg1_mb26e96d33553e14b;
      double local11_3_mb26e96d33553e14b = this.minZ - arg2_mb26e96d33553e14b;
      double local13_4_mb26e96d33553e14b = this.maxX + arg0_mb26e96d33553e14b;
      double local15_5_mb26e96d33553e14b = this.maxY + arg1_mb26e96d33553e14b;
      double local17_6_mb26e96d33553e14b = this.maxZ + arg2_mb26e96d33553e14b;
      return new AABB(
         local7_1_mb26e96d33553e14b,
         local9_2_mb26e96d33553e14b,
         local11_3_mb26e96d33553e14b,
         local13_4_mb26e96d33553e14b,
         local15_5_mb26e96d33553e14b,
         local17_6_mb26e96d33553e14b
      );
   }

   public AABB expandTowards(Vec3 arg0_mcffb397ee12d5f56) {
      return this.expandTowards(arg0_mcffb397ee12d5f56.x, arg0_mcffb397ee12d5f56.y, arg0_mcffb397ee12d5f56.z);
   }

   public Vec3 getCenter() {
      return new Vec3(Mth.lerp(0.5, this.minX, this.maxX), Mth.lerp(0.5, this.minY, this.maxY), Mth.lerp(0.5, this.minZ, this.maxZ));
   }

   public Optional<Vec3> clip(Vec3 arg0_m072ac73bd9ff0245, Vec3 arg1_m072ac73bd9ff0245) {
      return clip(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ, arg0_m072ac73bd9ff0245, arg1_m072ac73bd9ff0245);
   }

   public AABB setMaxX(double arg0_m20d7d1513752d35e) {
      return new AABB(this.minX, this.minY, this.minZ, arg0_m20d7d1513752d35e, this.maxY, this.maxZ);
   }

   public boolean contains(double arg0_m1cb2f33d8254c515, double arg1_m1cb2f33d8254c515, double arg2_m1cb2f33d8254c515) {
      return arg0_m1cb2f33d8254c515 >= this.minX
         && arg0_m1cb2f33d8254c515 < this.maxX
         && arg1_m1cb2f33d8254c515 >= this.minY
         && arg1_m1cb2f33d8254c515 < this.maxY
         && arg2_m1cb2f33d8254c515 >= this.minZ
         && arg2_m1cb2f33d8254c515 < this.maxZ;
   }

   public AABB move(BlockPos arg0_m0238b9bd4225b383) {
      return new AABB(
         this.minX + arg0_m0238b9bd4225b383.getX(),
         this.minY + arg0_m0238b9bd4225b383.getY(),
         this.minZ + arg0_m0238b9bd4225b383.getZ(),
         this.maxX + arg0_m0238b9bd4225b383.getX(),
         this.maxY + arg0_m0238b9bd4225b383.getY(),
         this.maxZ + arg0_m0238b9bd4225b383.getZ()
      );
   }

   public static AABB of(BoundingBox arg0_m8c003d0fbb86ce54) {
      return new AABB(
         arg0_m8c003d0fbb86ce54.minX(),
         arg0_m8c003d0fbb86ce54.minY(),
         arg0_m8c003d0fbb86ce54.minZ(),
         arg0_m8c003d0fbb86ce54.maxX() + 1,
         arg0_m8c003d0fbb86ce54.maxY() + 1,
         arg0_m8c003d0fbb86ce54.maxZ() + 1
      );
   }

   public Vec3 getMinPosition() {
      return new Vec3(this.minX, this.minY, this.minZ);
   }

   @Override
   public String toString() {
      return "AABB[" + this.minX + ", " + this.minY + ", " + this.minZ + "] -> [" + this.maxX + ", " + this.maxY + ", " + this.maxZ + "]";
   }

   public AABB deflate(double arg0_mba4335572b5275c7, double arg1_mba4335572b5275c7, double arg2_mba4335572b5275c7) {
      return this.inflate(-arg0_mba4335572b5275c7, -arg1_mba4335572b5275c7, -arg2_mba4335572b5275c7);
   }

   public double getZsize() {
      return this.maxZ - this.minZ;
   }

   @Nullable
   public static BlockHitResult clip(
      Iterable<AABB> arg0_m215ff6889837b32d, Vec3 arg1_m215ff6889837b32d, Vec3 arg2_m215ff6889837b32d, BlockPos arg3_m215ff6889837b32d
   ) {
      double[] local4_1_m215ff6889837b32d = new double[]{1.0};
      Direction local5_2_m215ff6889837b32d = null;
      double local6_3_m215ff6889837b32d = arg2_m215ff6889837b32d.x - arg1_m215ff6889837b32d.x;
      double local8_4_m215ff6889837b32d = arg2_m215ff6889837b32d.y - arg1_m215ff6889837b32d.y;
      double local10_5_m215ff6889837b32d = arg2_m215ff6889837b32d.z - arg1_m215ff6889837b32d.z;

      for (AABB local13_7_m215ff6889837b32d : arg0_m215ff6889837b32d) {
         local5_2_m215ff6889837b32d = getDirection(
            local13_7_m215ff6889837b32d.move(arg3_m215ff6889837b32d),
            arg1_m215ff6889837b32d,
            local4_1_m215ff6889837b32d,
            local5_2_m215ff6889837b32d,
            local6_3_m215ff6889837b32d,
            local8_4_m215ff6889837b32d,
            local10_5_m215ff6889837b32d
         );
      }

      if (local5_2_m215ff6889837b32d == null) {
         return null;
      }

      double local12_11_m215ff6889837b32d = local4_1_m215ff6889837b32d[0];
      return new BlockHitResult(
         arg1_m215ff6889837b32d.add(
            local12_11_m215ff6889837b32d * local6_3_m215ff6889837b32d,
            local12_11_m215ff6889837b32d * local8_4_m215ff6889837b32d,
            local12_11_m215ff6889837b32d * local10_5_m215ff6889837b32d
         ),
         local5_2_m215ff6889837b32d,
         arg3_m215ff6889837b32d,
         false
      );
   }

   public boolean collidedAlongVector(Vec3 arg0_mc3d301790fd8233d, List<AABB> arg1_mc3d301790fd8233d) {
      Vec3 local3_1_mc3d301790fd8233d = this.getCenter();
      Vec3 local4_2_mc3d301790fd8233d = local3_1_mc3d301790fd8233d.add(arg0_mc3d301790fd8233d);

      for (AABB local6_4_mc3d301790fd8233d : arg1_mc3d301790fd8233d) {
         AABB local7_5_mc3d301790fd8233d = local6_4_mc3d301790fd8233d.inflate(this.getXsize() * 0.5, this.getYsize() * 0.5, this.getZsize() * 0.5);
         if (local7_5_mc3d301790fd8233d.contains(local4_2_mc3d301790fd8233d) || local7_5_mc3d301790fd8233d.contains(local3_1_mc3d301790fd8233d)) {
            return true;
         }

         if (local7_5_mc3d301790fd8233d.clip(local3_1_mc3d301790fd8233d, local4_2_mc3d301790fd8233d).isPresent()) {
            return true;
         }
      }

      return false;
   }

   public AABB setMinX(double arg0_m6afff8d38c4bbc3b) {
      return new AABB(arg0_m6afff8d38c4bbc3b, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
   }

   public AABB move(Vector3f arg0_m7ab752a619e7c166) {
      return this.move(arg0_m7ab752a619e7c166.x, arg0_m7ab752a619e7c166.y, arg0_m7ab752a619e7c166.z);
   }

   public AABB move(Vec3 arg0_m84de85bda74e399b) {
      return this.move(arg0_m84de85bda74e399b.x, arg0_m84de85bda74e399b.y, arg0_m84de85bda74e399b.z);
   }

   public static Optional<Vec3> clip(
      double arg0_m387495b32c324d3e,
      double arg1_m387495b32c324d3e,
      double arg2_m387495b32c324d3e,
      double arg3_m387495b32c324d3e,
      double arg4_m387495b32c324d3e,
      double arg5_m387495b32c324d3e,
      Vec3 arg6_m387495b32c324d3e,
      Vec3 arg7_m387495b32c324d3e
   ) {
      double[] local14_1_m387495b32c324d3e = new double[]{1.0};
      double local15_2_m387495b32c324d3e = arg7_m387495b32c324d3e.x - arg6_m387495b32c324d3e.x;
      double local17_3_m387495b32c324d3e = arg7_m387495b32c324d3e.y - arg6_m387495b32c324d3e.y;
      double local19_4_m387495b32c324d3e = arg7_m387495b32c324d3e.z - arg6_m387495b32c324d3e.z;
      Direction local21_5_m387495b32c324d3e = getDirection(
         arg0_m387495b32c324d3e,
         arg1_m387495b32c324d3e,
         arg2_m387495b32c324d3e,
         arg3_m387495b32c324d3e,
         arg4_m387495b32c324d3e,
         arg5_m387495b32c324d3e,
         arg6_m387495b32c324d3e,
         local14_1_m387495b32c324d3e,
         null,
         local15_2_m387495b32c324d3e,
         local17_3_m387495b32c324d3e,
         local19_4_m387495b32c324d3e
      );
      if (local21_5_m387495b32c324d3e == null) {
         return Optional.empty();
      }

      double local22_7_m387495b32c324d3e = local14_1_m387495b32c324d3e[0];
      return Optional.of(
         arg6_m387495b32c324d3e.add(
            local22_7_m387495b32c324d3e * local15_2_m387495b32c324d3e,
            local22_7_m387495b32c324d3e * local17_3_m387495b32c324d3e,
            local22_7_m387495b32c324d3e * local19_4_m387495b32c324d3e
         )
      );
   }

   public static AABB encapsulatingFullBlocks(BlockPos arg0_m7ea1e10493a6ee71, BlockPos arg1_m7ea1e10493a6ee71) {
      return new AABB(
         Math.min(arg0_m7ea1e10493a6ee71.getX(), arg1_m7ea1e10493a6ee71.getX()),
         Math.min(arg0_m7ea1e10493a6ee71.getY(), arg1_m7ea1e10493a6ee71.getY()),
         Math.min(arg0_m7ea1e10493a6ee71.getZ(), arg1_m7ea1e10493a6ee71.getZ()),
         Math.max(arg0_m7ea1e10493a6ee71.getX(), arg1_m7ea1e10493a6ee71.getX()) + 1,
         Math.max(arg0_m7ea1e10493a6ee71.getY(), arg1_m7ea1e10493a6ee71.getY()) + 1,
         Math.max(arg0_m7ea1e10493a6ee71.getZ(), arg1_m7ea1e10493a6ee71.getZ()) + 1
      );
   }

   public AABB intersect(AABB arg0_m4ef44d15625eff19) {
      double local2_1_m4ef44d15625eff19 = Math.max(this.minX, arg0_m4ef44d15625eff19.minX);
      double local4_2_m4ef44d15625eff19 = Math.max(this.minY, arg0_m4ef44d15625eff19.minY);
      double local6_3_m4ef44d15625eff19 = Math.max(this.minZ, arg0_m4ef44d15625eff19.minZ);
      double local8_4_m4ef44d15625eff19 = Math.min(this.maxX, arg0_m4ef44d15625eff19.maxX);
      double local10_5_m4ef44d15625eff19 = Math.min(this.maxY, arg0_m4ef44d15625eff19.maxY);
      double local12_6_m4ef44d15625eff19 = Math.min(this.maxZ, arg0_m4ef44d15625eff19.maxZ);
      return new AABB(
         local2_1_m4ef44d15625eff19,
         local4_2_m4ef44d15625eff19,
         local6_3_m4ef44d15625eff19,
         local8_4_m4ef44d15625eff19,
         local10_5_m4ef44d15625eff19,
         local12_6_m4ef44d15625eff19
      );
   }

   @Nullable
   private static Direction clipPoint(
      double[] arg0_md5683c20a7b02a28,
      @Nullable Direction arg1_md5683c20a7b02a28,
      double arg2_md5683c20a7b02a28,
      double arg3_md5683c20a7b02a28,
      double arg4_md5683c20a7b02a28,
      double arg5_md5683c20a7b02a28,
      double arg6_md5683c20a7b02a28,
      double arg7_md5683c20a7b02a28,
      double arg8_md5683c20a7b02a28,
      double arg9_md5683c20a7b02a28,
      Direction arg10_md5683c20a7b02a28,
      double arg11_md5683c20a7b02a28,
      double arg12_md5683c20a7b02a28,
      double arg13_md5683c20a7b02a28
   ) {
      double local25_1_md5683c20a7b02a28 = (arg5_md5683c20a7b02a28 - arg11_md5683c20a7b02a28) / arg2_md5683c20a7b02a28;
      double local27_2_md5683c20a7b02a28 = arg12_md5683c20a7b02a28 + local25_1_md5683c20a7b02a28 * arg3_md5683c20a7b02a28;
      double local29_3_md5683c20a7b02a28 = arg13_md5683c20a7b02a28 + local25_1_md5683c20a7b02a28 * arg4_md5683c20a7b02a28;
      if (0.0 < local25_1_md5683c20a7b02a28
         && local25_1_md5683c20a7b02a28 < arg0_md5683c20a7b02a28[0]
         && arg6_md5683c20a7b02a28 - 1.0E-7 < local27_2_md5683c20a7b02a28
         && local27_2_md5683c20a7b02a28 < arg7_md5683c20a7b02a28 + 1.0E-7
         && arg8_md5683c20a7b02a28 - 1.0E-7 < local29_3_md5683c20a7b02a28
         && local29_3_md5683c20a7b02a28 < arg9_md5683c20a7b02a28 + 1.0E-7) {
         arg0_md5683c20a7b02a28[0] = local25_1_md5683c20a7b02a28;
         return arg10_md5683c20a7b02a28;
      } else {
         return arg1_md5683c20a7b02a28;
      }
   }

   public double max(Direction.Axis arg0_m15c1cc7305d995d8) {
      return arg0_m15c1cc7305d995d8.choose(this.maxX, this.maxY, this.maxZ);
   }

   public AABB deflate(double arg0_m1a9ca0b677fc9217) {
      return this.inflate(-arg0_m1a9ca0b677fc9217);
   }

   @Nullable
   private static Direction getDirection(
      AABB arg0_m790353e14892bf14,
      Vec3 arg1_m790353e14892bf14,
      double[] arg2_m790353e14892bf14,
      @Nullable Direction arg3_m790353e14892bf14,
      double arg4_m790353e14892bf14,
      double arg5_m790353e14892bf14,
      double arg6_m790353e14892bf14
   ) {
      return getDirection(
         arg0_m790353e14892bf14.minX,
         arg0_m790353e14892bf14.minY,
         arg0_m790353e14892bf14.minZ,
         arg0_m790353e14892bf14.maxX,
         arg0_m790353e14892bf14.maxY,
         arg0_m790353e14892bf14.maxZ,
         arg1_m790353e14892bf14,
         arg2_m790353e14892bf14,
         arg3_m790353e14892bf14,
         arg4_m790353e14892bf14,
         arg5_m790353e14892bf14,
         arg6_m790353e14892bf14
      );
   }

   @Override
   public int hashCode() {
      long local1_1_m649a06affc31bf5d = Double.doubleToLongBits(this.minX);
      int local3_2_m649a06affc31bf5d = (int)(local1_1_m649a06affc31bf5d ^ local1_1_m649a06affc31bf5d >>> 32);
      local1_1_m649a06affc31bf5d = Double.doubleToLongBits(this.minY);
      local3_2_m649a06affc31bf5d = 31 * local3_2_m649a06affc31bf5d + (int)(local1_1_m649a06affc31bf5d ^ local1_1_m649a06affc31bf5d >>> 32);
      local1_1_m649a06affc31bf5d = Double.doubleToLongBits(this.minZ);
      local3_2_m649a06affc31bf5d = 31 * local3_2_m649a06affc31bf5d + (int)(local1_1_m649a06affc31bf5d ^ local1_1_m649a06affc31bf5d >>> 32);
      local1_1_m649a06affc31bf5d = Double.doubleToLongBits(this.maxX);
      local3_2_m649a06affc31bf5d = 31 * local3_2_m649a06affc31bf5d + (int)(local1_1_m649a06affc31bf5d ^ local1_1_m649a06affc31bf5d >>> 32);
      local1_1_m649a06affc31bf5d = Double.doubleToLongBits(this.maxY);
      local3_2_m649a06affc31bf5d = 31 * local3_2_m649a06affc31bf5d + (int)(local1_1_m649a06affc31bf5d ^ local1_1_m649a06affc31bf5d >>> 32);
      local1_1_m649a06affc31bf5d = Double.doubleToLongBits(this.maxZ);
      return 31 * local3_2_m649a06affc31bf5d + (int)(local1_1_m649a06affc31bf5d ^ local1_1_m649a06affc31bf5d >>> 32);
   }

   @Nullable
   private static Direction getDirection(
      double arg0_mcaea6c2f786077ea,
      double arg1_mcaea6c2f786077ea,
      double arg2_mcaea6c2f786077ea,
      double arg3_mcaea6c2f786077ea,
      double arg4_mcaea6c2f786077ea,
      double arg5_mcaea6c2f786077ea,
      Vec3 arg6_mcaea6c2f786077ea,
      double[] arg7_mcaea6c2f786077ea,
      @Nullable Direction arg8_mcaea6c2f786077ea,
      double arg9_mcaea6c2f786077ea,
      double arg10_mcaea6c2f786077ea,
      double arg11_mcaea6c2f786077ea
   ) {
      if (arg9_mcaea6c2f786077ea > 1.0E-7) {
         arg8_mcaea6c2f786077ea = clipPoint(
            arg7_mcaea6c2f786077ea,
            arg8_mcaea6c2f786077ea,
            arg9_mcaea6c2f786077ea,
            arg10_mcaea6c2f786077ea,
            arg11_mcaea6c2f786077ea,
            arg0_mcaea6c2f786077ea,
            arg1_mcaea6c2f786077ea,
            arg4_mcaea6c2f786077ea,
            arg2_mcaea6c2f786077ea,
            arg5_mcaea6c2f786077ea,
            Direction.WEST,
            arg6_mcaea6c2f786077ea.x,
            arg6_mcaea6c2f786077ea.y,
            arg6_mcaea6c2f786077ea.z
         );
      } else if (arg9_mcaea6c2f786077ea < -1.0E-7) {
         arg8_mcaea6c2f786077ea = clipPoint(
            arg7_mcaea6c2f786077ea,
            arg8_mcaea6c2f786077ea,
            arg9_mcaea6c2f786077ea,
            arg10_mcaea6c2f786077ea,
            arg11_mcaea6c2f786077ea,
            arg3_mcaea6c2f786077ea,
            arg1_mcaea6c2f786077ea,
            arg4_mcaea6c2f786077ea,
            arg2_mcaea6c2f786077ea,
            arg5_mcaea6c2f786077ea,
            Direction.EAST,
            arg6_mcaea6c2f786077ea.x,
            arg6_mcaea6c2f786077ea.y,
            arg6_mcaea6c2f786077ea.z
         );
      }

      if (arg10_mcaea6c2f786077ea > 1.0E-7) {
         arg8_mcaea6c2f786077ea = clipPoint(
            arg7_mcaea6c2f786077ea,
            arg8_mcaea6c2f786077ea,
            arg10_mcaea6c2f786077ea,
            arg11_mcaea6c2f786077ea,
            arg9_mcaea6c2f786077ea,
            arg1_mcaea6c2f786077ea,
            arg2_mcaea6c2f786077ea,
            arg5_mcaea6c2f786077ea,
            arg0_mcaea6c2f786077ea,
            arg3_mcaea6c2f786077ea,
            Direction.DOWN,
            arg6_mcaea6c2f786077ea.y,
            arg6_mcaea6c2f786077ea.z,
            arg6_mcaea6c2f786077ea.x
         );
      } else if (arg10_mcaea6c2f786077ea < -1.0E-7) {
         arg8_mcaea6c2f786077ea = clipPoint(
            arg7_mcaea6c2f786077ea,
            arg8_mcaea6c2f786077ea,
            arg10_mcaea6c2f786077ea,
            arg11_mcaea6c2f786077ea,
            arg9_mcaea6c2f786077ea,
            arg4_mcaea6c2f786077ea,
            arg2_mcaea6c2f786077ea,
            arg5_mcaea6c2f786077ea,
            arg0_mcaea6c2f786077ea,
            arg3_mcaea6c2f786077ea,
            Direction.UP,
            arg6_mcaea6c2f786077ea.y,
            arg6_mcaea6c2f786077ea.z,
            arg6_mcaea6c2f786077ea.x
         );
      }

      if (arg11_mcaea6c2f786077ea > 1.0E-7) {
         arg8_mcaea6c2f786077ea = clipPoint(
            arg7_mcaea6c2f786077ea,
            arg8_mcaea6c2f786077ea,
            arg11_mcaea6c2f786077ea,
            arg9_mcaea6c2f786077ea,
            arg10_mcaea6c2f786077ea,
            arg2_mcaea6c2f786077ea,
            arg0_mcaea6c2f786077ea,
            arg3_mcaea6c2f786077ea,
            arg1_mcaea6c2f786077ea,
            arg4_mcaea6c2f786077ea,
            Direction.NORTH,
            arg6_mcaea6c2f786077ea.z,
            arg6_mcaea6c2f786077ea.x,
            arg6_mcaea6c2f786077ea.y
         );
      } else if (arg11_mcaea6c2f786077ea < -1.0E-7) {
         arg8_mcaea6c2f786077ea = clipPoint(
            arg7_mcaea6c2f786077ea,
            arg8_mcaea6c2f786077ea,
            arg11_mcaea6c2f786077ea,
            arg9_mcaea6c2f786077ea,
            arg10_mcaea6c2f786077ea,
            arg5_mcaea6c2f786077ea,
            arg0_mcaea6c2f786077ea,
            arg3_mcaea6c2f786077ea,
            arg1_mcaea6c2f786077ea,
            arg4_mcaea6c2f786077ea,
            Direction.SOUTH,
            arg6_mcaea6c2f786077ea.z,
            arg6_mcaea6c2f786077ea.x,
            arg6_mcaea6c2f786077ea.y
         );
      }

      return arg8_mcaea6c2f786077ea;
   }

   public boolean contains(Vec3 arg0_m3deb9c8c8cb2a37f) {
      return this.contains(arg0_m3deb9c8c8cb2a37f.x, arg0_m3deb9c8c8cb2a37f.y, arg0_m3deb9c8c8cb2a37f.z);
   }

   public AABB(Vec3 arg0_md16fa1c4de0aa988, Vec3 arg1_md16fa1c4de0aa988) {
      this(
         arg0_md16fa1c4de0aa988.x,
         arg0_md16fa1c4de0aa988.y,
         arg0_md16fa1c4de0aa988.z,
         arg1_md16fa1c4de0aa988.x,
         arg1_md16fa1c4de0aa988.y,
         arg1_md16fa1c4de0aa988.z
      );
   }

   public double getXsize() {
      return this.maxX - this.minX;
   }

   public boolean hasNaN() {
      return Double.isNaN(this.minX)
         || Double.isNaN(this.minY)
         || Double.isNaN(this.minZ)
         || Double.isNaN(this.maxX)
         || Double.isNaN(this.maxY)
         || Double.isNaN(this.maxZ);
   }

   public Vec3 getBottomCenter() {
      return new Vec3(Mth.lerp(0.5, this.minX, this.maxX), this.minY, Mth.lerp(0.5, this.minZ, this.maxZ));
   }

   @Override
   public boolean equals(Object arg0_md8b5bc4427dab1e2) {
      if (this == arg0_md8b5bc4427dab1e2) {
         return true;
      }

      if (arg0_md8b5bc4427dab1e2 instanceof AABB local2_2_md8b5bc4427dab1e2) {
         if (Double.compare(local2_2_md8b5bc4427dab1e2.minX, this.minX) != 0) {
            return false;
         } else if (Double.compare(local2_2_md8b5bc4427dab1e2.minY, this.minY) != 0) {
            return false;
         } else if (Double.compare(local2_2_md8b5bc4427dab1e2.minZ, this.minZ) != 0) {
            return false;
         } else if (Double.compare(local2_2_md8b5bc4427dab1e2.maxX, this.maxX) != 0) {
            return false;
         } else {
            return Double.compare(local2_2_md8b5bc4427dab1e2.maxY, this.maxY) != 0 ? false : Double.compare(local2_2_md8b5bc4427dab1e2.maxZ, this.maxZ) == 0;
         }
      } else {
         return false;
      }
   }

   public AABB move(double arg0_m7a73b9bdec0cc6e0, double arg1_m7a73b9bdec0cc6e0, double arg2_m7a73b9bdec0cc6e0) {
      return new AABB(
         this.minX + arg0_m7a73b9bdec0cc6e0,
         this.minY + arg1_m7a73b9bdec0cc6e0,
         this.minZ + arg2_m7a73b9bdec0cc6e0,
         this.maxX + arg0_m7a73b9bdec0cc6e0,
         this.maxY + arg1_m7a73b9bdec0cc6e0,
         this.maxZ + arg2_m7a73b9bdec0cc6e0
      );
   }

   public AABB(
      double arg0_m4edf3409ea8cee06,
      double arg1_m4edf3409ea8cee06,
      double arg2_m4edf3409ea8cee06,
      double arg3_m4edf3409ea8cee06,
      double arg4_m4edf3409ea8cee06,
      double arg5_m4edf3409ea8cee06
   ) {
      this.minX = Math.min(arg0_m4edf3409ea8cee06, arg3_m4edf3409ea8cee06);
      this.minY = Math.min(arg1_m4edf3409ea8cee06, arg4_m4edf3409ea8cee06);
      this.minZ = Math.min(arg2_m4edf3409ea8cee06, arg5_m4edf3409ea8cee06);
      this.maxX = Math.max(arg0_m4edf3409ea8cee06, arg3_m4edf3409ea8cee06);
      this.maxY = Math.max(arg1_m4edf3409ea8cee06, arg4_m4edf3409ea8cee06);
      this.maxZ = Math.max(arg2_m4edf3409ea8cee06, arg5_m4edf3409ea8cee06);
   }

   public static AABB unitCubeFromLowerCorner(Vec3 arg0_mcbbc92a290e48842) {
      return new AABB(
         arg0_mcbbc92a290e48842.x,
         arg0_mcbbc92a290e48842.y,
         arg0_mcbbc92a290e48842.z,
         arg0_mcbbc92a290e48842.x + 1.0,
         arg0_mcbbc92a290e48842.y + 1.0,
         arg0_mcbbc92a290e48842.z + 1.0
      );
   }

   public static AABB ofSize(Vec3 arg0_m22b5a16bdca98f73, double arg1_m22b5a16bdca98f73, double arg2_m22b5a16bdca98f73, double arg3_m22b5a16bdca98f73) {
      return new AABB(
         arg0_m22b5a16bdca98f73.x - arg1_m22b5a16bdca98f73 / 2.0,
         arg0_m22b5a16bdca98f73.y - arg2_m22b5a16bdca98f73 / 2.0,
         arg0_m22b5a16bdca98f73.z - arg3_m22b5a16bdca98f73 / 2.0,
         arg0_m22b5a16bdca98f73.x + arg1_m22b5a16bdca98f73 / 2.0,
         arg0_m22b5a16bdca98f73.y + arg2_m22b5a16bdca98f73 / 2.0,
         arg0_m22b5a16bdca98f73.z + arg3_m22b5a16bdca98f73 / 2.0
      );
   }

   public boolean intersects(Vec3 arg0_m8ed97e4179474477, Vec3 arg1_m8ed97e4179474477) {
      return this.intersects(
         Math.min(arg0_m8ed97e4179474477.x, arg1_m8ed97e4179474477.x),
         Math.min(arg0_m8ed97e4179474477.y, arg1_m8ed97e4179474477.y),
         Math.min(arg0_m8ed97e4179474477.z, arg1_m8ed97e4179474477.z),
         Math.max(arg0_m8ed97e4179474477.x, arg1_m8ed97e4179474477.x),
         Math.max(arg0_m8ed97e4179474477.y, arg1_m8ed97e4179474477.y),
         Math.max(arg0_m8ed97e4179474477.z, arg1_m8ed97e4179474477.z)
      );
   }

   public AABB expandTowards(double arg0_m766c71232b997638, double arg1_m766c71232b997638, double arg2_m766c71232b997638) {
      double local7_1_m766c71232b997638 = this.minX;
      double local9_2_m766c71232b997638 = this.minY;
      double local11_3_m766c71232b997638 = this.minZ;
      double local13_4_m766c71232b997638 = this.maxX;
      double local15_5_m766c71232b997638 = this.maxY;
      double local17_6_m766c71232b997638 = this.maxZ;
      if (arg0_m766c71232b997638 < 0.0) {
         local7_1_m766c71232b997638 += arg0_m766c71232b997638;
      } else if (arg0_m766c71232b997638 > 0.0) {
         local13_4_m766c71232b997638 += arg0_m766c71232b997638;
      }

      if (arg1_m766c71232b997638 < 0.0) {
         local9_2_m766c71232b997638 += arg1_m766c71232b997638;
      } else if (arg1_m766c71232b997638 > 0.0) {
         local15_5_m766c71232b997638 += arg1_m766c71232b997638;
      }

      if (arg2_m766c71232b997638 < 0.0) {
         local11_3_m766c71232b997638 += arg2_m766c71232b997638;
      } else if (arg2_m766c71232b997638 > 0.0) {
         local17_6_m766c71232b997638 += arg2_m766c71232b997638;
      }

      return new AABB(
         local7_1_m766c71232b997638,
         local9_2_m766c71232b997638,
         local11_3_m766c71232b997638,
         local13_4_m766c71232b997638,
         local15_5_m766c71232b997638,
         local17_6_m766c71232b997638
      );
   }

   public double getYsize() {
      return this.maxY - this.minY;
   }

   public AABB setMinY(double arg0_me9879207d14a9d98) {
      return new AABB(this.minX, arg0_me9879207d14a9d98, this.minZ, this.maxX, this.maxY, this.maxZ);
   }

   public AABB setMaxZ(double arg0_mf24b0ff87e37e2e7) {
      return new AABB(this.minX, this.minY, this.minZ, this.maxX, this.maxY, arg0_mf24b0ff87e37e2e7);
   }
}
