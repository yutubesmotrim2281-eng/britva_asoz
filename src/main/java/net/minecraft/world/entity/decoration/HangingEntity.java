package net.minecraft.world.entity.decoration;

import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.Validate;

public abstract class HangingEntity extends BlockAttachedEntity {
   protected static final Predicate<Entity> HANGING_ENTITY = arg0_mf277341b5f6557eb -> arg0_mf277341b5f6557eb instanceof HangingEntity;
   protected Direction direction = Direction.SOUTH;

   public abstract void playPlacementSound();

   protected abstract AABB calculateBoundingBox(BlockPos var1, Direction var2);

   protected void setDirection(Direction arg0_mc6b94bad60e2d66b) {
      Objects.requireNonNull(arg0_mc6b94bad60e2d66b);
      Validate.isTrue(arg0_mc6b94bad60e2d66b.getAxis().isHorizontal());
      this.direction = arg0_mc6b94bad60e2d66b;
      this.setYRot(this.direction.get2DDataValue() * 90);
      this.yRotO = this.getYRot();
      this.recalculateBoundingBox();
   }

   @Override
   public Direction getDirection() {
      return this.direction;
   }

   @Override
   public float mirror(Mirror arg0_mcbf0e5eb991428f2) {
      return this.rotate(arg0_mcbf0e5eb991428f2.getRotation(this.direction));
   }

   @Override
   public ItemEntity spawnAtLocation(ServerLevel arg0_m85d1f8a352257a2f, ItemStack arg1_m85d1f8a352257a2f, float arg2_m85d1f8a352257a2f) {
      ItemEntity local4_1_m85d1f8a352257a2f = new ItemEntity(
         this.level(),
         this.getX() + this.direction.getStepX() * 0.15F,
         this.getY() + arg2_m85d1f8a352257a2f,
         this.getZ() + this.direction.getStepZ() * 0.15F,
         arg1_m85d1f8a352257a2f
      );
      local4_1_m85d1f8a352257a2f.setDefaultPickUpDelay();
      this.level().addFreshEntity(local4_1_m85d1f8a352257a2f);
      return local4_1_m85d1f8a352257a2f;
   }

   @Override
   protected final void recalculateBoundingBox() {
      if (this.direction != null) {
         AABB local1_1_maf93d35d4e0ccad3 = this.calculateBoundingBox(this.pos, this.direction);
         Vec3 local2_2_maf93d35d4e0ccad3 = local1_1_maf93d35d4e0ccad3.getCenter();
         this.setPosRaw(local2_2_maf93d35d4e0ccad3.x, local2_2_maf93d35d4e0ccad3.y, local2_2_maf93d35d4e0ccad3.z);
         this.setBoundingBox(local1_1_maf93d35d4e0ccad3);
      }
   }

   protected HangingEntity(EntityType<? extends HangingEntity> arg0_m3372307ffcae0cb5, Level arg1_m3372307ffcae0cb5) {
      super(arg0_m3372307ffcae0cb5, arg1_m3372307ffcae0cb5);
   }

   protected HangingEntity(EntityType<? extends HangingEntity> arg0_ma3486040a944dd5f, Level arg1_ma3486040a944dd5f, BlockPos arg2_ma3486040a944dd5f) {
      this(arg0_ma3486040a944dd5f, arg1_ma3486040a944dd5f);
      this.pos = arg2_ma3486040a944dd5f;
   }

   @Override
   public boolean survives() {
      if (!this.level().noCollision(this)) {
         return false;
      }

      boolean local1_2_m52d9aa2a0794527b = BlockPos.betweenClosedStream(this.calculateSupportBox()).allMatch(arg0_m245f1fc060289fab -> {
         BlockState local2_1_m245f1fc060289fab = this.level().getBlockState(arg0_m245f1fc060289fab);
         return local2_1_m245f1fc060289fab.isSolid() || DiodeBlock.isDiode(local2_1_m245f1fc060289fab);
      });
      return !local1_2_m52d9aa2a0794527b ? false : this.level().getEntities(this, this.getBoundingBox(), HANGING_ENTITY).isEmpty();
   }

   @Override
   public float rotate(Rotation arg0_m3c121427253f91a0) {
      if (this.direction.getAxis() != Direction.Axis.Y) {
         switch (arg0_m3c121427253f91a0) {
            case CLOCKWISE_180:
               this.direction = this.direction.getOpposite();
               break;
            case COUNTERCLOCKWISE_90:
               this.direction = this.direction.getCounterClockWise();
               break;
            case CLOCKWISE_90:
               this.direction = this.direction.getClockWise();
         }
      }

      float local2_5_m3c121427253f91a0 = Mth.wrapDegrees(this.getYRot());

      return switch (arg0_m3c121427253f91a0) {
         case CLOCKWISE_180 -> local2_5_m3c121427253f91a0 + 180.0F;
         case COUNTERCLOCKWISE_90 -> local2_5_m3c121427253f91a0 + 90.0F;
         case CLOCKWISE_90 -> local2_5_m3c121427253f91a0 + 270.0F;
         default -> local2_5_m3c121427253f91a0;
      };
   }

   protected AABB calculateSupportBox() {
      return this.getBoundingBox().move(this.direction.step().mul(-0.5F)).deflate(1.0E-7);
   }
}
