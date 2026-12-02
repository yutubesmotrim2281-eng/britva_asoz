package net.minecraft.world.phys.shapes;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class EntityCollisionContext implements CollisionContext {
   protected static final CollisionContext EMPTY = new EntityCollisionContext(false, -Double.MAX_VALUE, ItemStack.EMPTY, arg0_m9fdac2864a3b205f -> false, null) {
      @Override
      public boolean isAbove(VoxelShape arg0_mc1369648015d75e4, BlockPos arg1_mc1369648015d75e4, boolean arg2_mc1369648015d75e4) {
         return arg2_mc1369648015d75e4;
      }
   };
   private final boolean descending;
   private final double entityBottom;
   private final ItemStack heldItem;
   private final Predicate<FluidState> canStandOnFluid;
   @Nullable
   private final Entity entity;

   @Nullable
   public Entity getEntity() {
      return this.entity;
   }

   @Deprecated
   protected EntityCollisionContext(Entity arg0_mb92cc4324184b28c, boolean arg1_mb92cc4324184b28c) {
      this(
         arg0_mb92cc4324184b28c.isDescending(),
         arg0_mb92cc4324184b28c.getY(),
         arg0_mb92cc4324184b28c instanceof LivingEntity ? ((LivingEntity)arg0_mb92cc4324184b28c).getMainHandItem() : ItemStack.EMPTY,
         arg1_mb92cc4324184b28c
            ? arg0_m71b20c4a4c33cb80 -> true
            : (arg0_mb92cc4324184b28c instanceof LivingEntity ? ((LivingEntity)arg0_mb92cc4324184b28c)::canStandOnFluid : arg0_m48e15ef4c51cf1ef -> false),
         arg0_mb92cc4324184b28c
      );
   }

   @Override
   public VoxelShape getCollisionShape(BlockState arg0_m0a935cb99c768916, CollisionGetter arg1_m0a935cb99c768916, BlockPos arg2_m0a935cb99c768916) {
      return arg0_m0a935cb99c768916.getCollisionShape(arg1_m0a935cb99c768916, arg2_m0a935cb99c768916, this);
   }

   protected EntityCollisionContext(
      boolean arg0_m4e339d9d3b6c880e,
      double arg1_m4e339d9d3b6c880e,
      ItemStack arg2_m4e339d9d3b6c880e,
      Predicate<FluidState> arg3_m4e339d9d3b6c880e,
      @Nullable Entity arg4_m4e339d9d3b6c880e
   ) {
      this.descending = arg0_m4e339d9d3b6c880e;
      this.entityBottom = arg1_m4e339d9d3b6c880e;
      this.heldItem = arg2_m4e339d9d3b6c880e;
      this.canStandOnFluid = arg3_m4e339d9d3b6c880e;
      this.entity = arg4_m4e339d9d3b6c880e;
   }

   @Override
   public boolean canStandOnFluid(FluidState arg0_m4f10ee49dbeea5f2, FluidState arg1_m4f10ee49dbeea5f2) {
      return this.canStandOnFluid.test(arg1_m4f10ee49dbeea5f2) && !arg0_m4f10ee49dbeea5f2.getType().isSame(arg1_m4f10ee49dbeea5f2.getType());
   }

   @Override
   public boolean isHoldingItem(Item arg0_ma8028c821c15b401) {
      return this.heldItem.is(arg0_ma8028c821c15b401);
   }

   @Override
   public boolean isAbove(VoxelShape arg0_m4f3f31d63d653929, BlockPos arg1_m4f3f31d63d653929, boolean arg2_m4f3f31d63d653929) {
      return this.entityBottom > arg1_m4f3f31d63d653929.getY() + arg0_m4f3f31d63d653929.max(Direction.Axis.Y) - 1.0E-5F;
   }

   @Override
   public boolean isDescending() {
      return this.descending;
   }
}
