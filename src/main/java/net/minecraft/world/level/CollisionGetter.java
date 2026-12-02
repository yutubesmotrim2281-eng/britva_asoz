package net.minecraft.world.level;

import com.google.common.collect.Iterables;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface CollisionGetter extends BlockGetter {
   default boolean isUnobstructed(@Nullable Entity arg0_mc4ecf188a2367d47, VoxelShape arg1_mc4ecf188a2367d47) {
      return true;
   }

   default boolean collidesWithSuffocatingBlock(@Nullable Entity arg0_m1753a7aeebd09f68, AABB arg1_m1753a7aeebd09f68) {
      BlockCollisions<VoxelShape> local3_1_m1753a7aeebd09f68 = new BlockCollisions<>(
         this, arg0_m1753a7aeebd09f68, arg1_m1753a7aeebd09f68, true, (arg0_m8b49701ae0c4cf34, arg1_m8b49701ae0c4cf34) -> arg1_m8b49701ae0c4cf34
      );

      while (local3_1_m1753a7aeebd09f68.hasNext()) {
         if (!local3_1_m1753a7aeebd09f68.next().isEmpty()) {
            return true;
         }
      }

      return false;
   }

   default Optional<Vec3> findFreePosition(
      @Nullable Entity arg0_md10db4c464c728fd,
      VoxelShape arg1_md10db4c464c728fd,
      Vec3 arg2_md10db4c464c728fd,
      double arg3_md10db4c464c728fd,
      double arg4_md10db4c464c728fd,
      double arg5_md10db4c464c728fd
   ) {
      if (arg1_md10db4c464c728fd.isEmpty()) {
         return Optional.empty();
      }

      AABB local10_2_md10db4c464c728fd = arg1_md10db4c464c728fd.bounds().inflate(arg3_md10db4c464c728fd, arg4_md10db4c464c728fd, arg5_md10db4c464c728fd);
      VoxelShape local11_3_md10db4c464c728fd = StreamSupport.stream(
            this.getBlockCollisions(arg0_md10db4c464c728fd, local10_2_md10db4c464c728fd).spliterator(), false
         )
         .filter(arg0_m51da730bf1f5b0ad -> this.getWorldBorder() == null || this.getWorldBorder().isWithinBounds(arg0_m51da730bf1f5b0ad.bounds()))
         .flatMap(arg0_m711734bda00fb029 -> arg0_m711734bda00fb029.toAabbs().stream())
         .map(
            arg3_mf326cba9265776b8 -> arg3_mf326cba9265776b8.inflate(arg3_md10db4c464c728fd / 2.0, arg4_md10db4c464c728fd / 2.0, arg5_md10db4c464c728fd / 2.0)
         )
         .map(Shapes::create)
         .reduce(Shapes.empty(), Shapes::or);
      VoxelShape local12_4_md10db4c464c728fd = Shapes.join(arg1_md10db4c464c728fd, local11_3_md10db4c464c728fd, BooleanOp.ONLY_FIRST);
      return local12_4_md10db4c464c728fd.closestPointTo(arg2_md10db4c464c728fd);
   }

   default boolean isUnobstructed(Entity arg0_md96e9d936e1f4bad) {
      return this.isUnobstructed(arg0_md96e9d936e1f4bad, Shapes.create(arg0_md96e9d936e1f4bad.getBoundingBox()));
   }

   default boolean noCollision(Entity arg0_m35771778624e81eb) {
      return this.noCollision(arg0_m35771778624e81eb, arg0_m35771778624e81eb.getBoundingBox());
   }

   default Iterable<VoxelShape> getBlockCollisions(@Nullable Entity arg0_mf90c77bee5d3adc1, AABB arg1_mf90c77bee5d3adc1) {
      return () -> new BlockCollisions<>(
         this, arg0_mf90c77bee5d3adc1, arg1_mf90c77bee5d3adc1, false, (arg0_m4244dbb6c7e1fc2b, arg1_m4244dbb6c7e1fc2b) -> arg1_m4244dbb6c7e1fc2b
      );
   }

   default boolean noCollision(AABB arg0_m91194059e0f869c3) {
      return this.noCollision(null, arg0_m91194059e0f869c3);
   }

   @Nullable
   private VoxelShape borderCollision(Entity arg0_m321055a89f23e9c9, AABB arg1_m321055a89f23e9c9) {
      WorldBorder local3_1_m321055a89f23e9c9 = this.getWorldBorder();
      return local3_1_m321055a89f23e9c9.isInsideCloseToBorder(arg0_m321055a89f23e9c9, arg1_m321055a89f23e9c9)
         ? local3_1_m321055a89f23e9c9.getCollisionShape()
         : null;
   }

   WorldBorder getWorldBorder();

   default boolean isUnobstructed(BlockState arg0_mc5deb0967410d293, BlockPos arg1_mc5deb0967410d293, CollisionContext arg2_mc5deb0967410d293) {
      VoxelShape local4_1_mc5deb0967410d293 = arg0_mc5deb0967410d293.getCollisionShape(this, arg1_mc5deb0967410d293, arg2_mc5deb0967410d293);
      return local4_1_mc5deb0967410d293.isEmpty()
         || this.isUnobstructed(
            null, local4_1_mc5deb0967410d293.move(arg1_mc5deb0967410d293.getX(), arg1_mc5deb0967410d293.getY(), arg1_mc5deb0967410d293.getZ())
         );
   }

   default boolean noBlockCollision(@Nullable Entity arg0_m2857a2d0f9365d6e, AABB arg1_m2857a2d0f9365d6e) {
      for (VoxelShape local4_2_m2857a2d0f9365d6e : this.getBlockCollisions(arg0_m2857a2d0f9365d6e, arg1_m2857a2d0f9365d6e)) {
         if (!local4_2_m2857a2d0f9365d6e.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   default Optional<BlockPos> findSupportingBlock(Entity arg0_m2980e53390d750ab, AABB arg1_m2980e53390d750ab) {
      BlockPos local3_1_m2980e53390d750ab = null;
      double local4_2_m2980e53390d750ab = Double.MAX_VALUE;
      BlockCollisions<BlockPos> local6_3_m2980e53390d750ab = new BlockCollisions<>(
         this, arg0_m2980e53390d750ab, arg1_m2980e53390d750ab, false, (arg0_m5f0db9e631e64b28, arg1_m5f0db9e631e64b28) -> arg0_m5f0db9e631e64b28
      );

      while (local6_3_m2980e53390d750ab.hasNext()) {
         BlockPos local7_4_m2980e53390d750ab = local6_3_m2980e53390d750ab.next();
         double local8_5_m2980e53390d750ab = local7_4_m2980e53390d750ab.distToCenterSqr(arg0_m2980e53390d750ab.position());
         if (local8_5_m2980e53390d750ab < local4_2_m2980e53390d750ab
            || local8_5_m2980e53390d750ab == local4_2_m2980e53390d750ab
               && (local3_1_m2980e53390d750ab == null || local3_1_m2980e53390d750ab.compareTo(local7_4_m2980e53390d750ab) < 0)) {
            local3_1_m2980e53390d750ab = local7_4_m2980e53390d750ab.immutable();
            local4_2_m2980e53390d750ab = local8_5_m2980e53390d750ab;
         }
      }

      return Optional.ofNullable(local3_1_m2980e53390d750ab);
   }

   List<VoxelShape> getEntityCollisions(@Nullable Entity var1, AABB var2);

   default BlockHitResult clipIncludingBorder(ClipContext arg0_ma8e691fb36c43f7b) {
      BlockHitResult local2_1_ma8e691fb36c43f7b = this.clip(arg0_ma8e691fb36c43f7b);
      WorldBorder local3_2_ma8e691fb36c43f7b = this.getWorldBorder();
      if (local3_2_ma8e691fb36c43f7b.isWithinBounds(arg0_ma8e691fb36c43f7b.getFrom())
         && !local3_2_ma8e691fb36c43f7b.isWithinBounds(local2_1_ma8e691fb36c43f7b.getLocation())) {
         Vec3 local4_3_ma8e691fb36c43f7b = local2_1_ma8e691fb36c43f7b.getLocation().subtract(arg0_ma8e691fb36c43f7b.getFrom());
         Direction local5_4_ma8e691fb36c43f7b = Direction.getApproximateNearest(
            local4_3_ma8e691fb36c43f7b.x, local4_3_ma8e691fb36c43f7b.y, local4_3_ma8e691fb36c43f7b.z
         );
         Vec3 local6_5_ma8e691fb36c43f7b = local3_2_ma8e691fb36c43f7b.clampVec3ToBound(local2_1_ma8e691fb36c43f7b.getLocation());
         return new BlockHitResult(local6_5_ma8e691fb36c43f7b, local5_4_ma8e691fb36c43f7b, BlockPos.containing(local6_5_ma8e691fb36c43f7b), false, true);
      } else {
         return local2_1_ma8e691fb36c43f7b;
      }
   }

   default Iterable<VoxelShape> getCollisions(@Nullable Entity arg0_m69905b25985adb78, AABB arg1_m69905b25985adb78) {
      List<VoxelShape> local3_1_m69905b25985adb78 = this.getEntityCollisions(arg0_m69905b25985adb78, arg1_m69905b25985adb78);
      Iterable<VoxelShape> local4_2_m69905b25985adb78 = this.getBlockCollisions(arg0_m69905b25985adb78, arg1_m69905b25985adb78);
      return local3_1_m69905b25985adb78.isEmpty() ? local4_2_m69905b25985adb78 : Iterables.concat(local3_1_m69905b25985adb78, local4_2_m69905b25985adb78);
   }

   default boolean noCollision(@Nullable Entity arg0_mb10c2fb46417bdf2, AABB arg1_mb10c2fb46417bdf2, boolean arg2_mb10c2fb46417bdf2) {
      for (VoxelShape local5_4_mb10c2fb46417bdf2 : arg2_mb10c2fb46417bdf2
         ? this.getBlockAndLiquidCollisions(arg0_mb10c2fb46417bdf2, arg1_mb10c2fb46417bdf2)
         : this.getBlockCollisions(arg0_mb10c2fb46417bdf2, arg1_mb10c2fb46417bdf2)) {
         if (!local5_4_mb10c2fb46417bdf2.isEmpty()) {
            return false;
         }
      }

      if (!this.getEntityCollisions(arg0_mb10c2fb46417bdf2, arg1_mb10c2fb46417bdf2).isEmpty()) {
         return false;
      }

      if (arg0_mb10c2fb46417bdf2 == null) {
         return true;
      }

      VoxelShape local4_9_mb10c2fb46417bdf2 = this.borderCollision(arg0_mb10c2fb46417bdf2, arg1_mb10c2fb46417bdf2);
      return local4_9_mb10c2fb46417bdf2 == null || !Shapes.joinIsNotEmpty(local4_9_mb10c2fb46417bdf2, Shapes.create(arg1_mb10c2fb46417bdf2), BooleanOp.AND);
   }

   default boolean noCollision(@Nullable Entity arg0_m2df0b8cb7f7eb1f1, AABB arg1_m2df0b8cb7f7eb1f1) {
      return this.noCollision(arg0_m2df0b8cb7f7eb1f1, arg1_m2df0b8cb7f7eb1f1, false);
   }

   @Nullable
   BlockGetter getChunkForCollisions(int var1, int var2);

   default Iterable<VoxelShape> getBlockAndLiquidCollisions(@Nullable Entity arg0_me247f4a62b7a7560, AABB arg1_me247f4a62b7a7560) {
      return () -> new BlockCollisions<>(
         this,
         CollisionContext.of(arg0_me247f4a62b7a7560, true),
         arg1_me247f4a62b7a7560,
         false,
         (arg0_m8fd98d30f6a65695, arg1_m8fd98d30f6a65695) -> arg1_m8fd98d30f6a65695
      );
   }
}
