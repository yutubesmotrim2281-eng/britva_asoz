package net.minecraft.world.entity.vehicle;

import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class MinecartFurnace extends AbstractMinecart {
   private static final EntityDataAccessor<Boolean> DATA_ID_FUEL = SynchedEntityData.defineId(MinecartFurnace.class, EntityDataSerializers.BOOLEAN);
   private static final int FUEL_TICKS_PER_ITEM = 3600;
   private static final int MAX_FUEL_TICKS = 32000;
   private int fuel;
   public Vec3 push = Vec3.ZERO;

   @Override
   public InteractionResult interact(Player arg0_m1dda4c799aca0111, InteractionHand arg1_m1dda4c799aca0111) {
      ItemStack local3_1_m1dda4c799aca0111 = arg0_m1dda4c799aca0111.getItemInHand(arg1_m1dda4c799aca0111);
      if (local3_1_m1dda4c799aca0111.is(ItemTags.FURNACE_MINECART_FUEL) && this.fuel + 3600 <= 32000) {
         local3_1_m1dda4c799aca0111.consume(1, arg0_m1dda4c799aca0111);
         this.fuel += 3600;
      }

      if (this.fuel > 0) {
         this.push = this.position().subtract(arg0_m1dda4c799aca0111.position()).horizontal();
      }

      return InteractionResult.SUCCESS;
   }

   @Override
   protected double getMaxSpeed(ServerLevel arg0_m80df53cb92c86a83) {
      return this.isInWater() ? super.getMaxSpeed(arg0_m80df53cb92c86a83) * 0.75 : super.getMaxSpeed(arg0_m80df53cb92c86a83) * 0.5;
   }

   @Override
   protected Item getDropItem() {
      return Items.FURNACE_MINECART;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m32bfdfb689479ea7) {
      super.defineSynchedData(arg0_m32bfdfb689479ea7);
      arg0_m32bfdfb689479ea7.define(DATA_ID_FUEL, false);
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.level().isClientSide()) {
         if (this.fuel > 0) {
            this.fuel--;
         }

         if (this.fuel <= 0) {
            this.push = Vec3.ZERO;
         }

         this.setHasFuel(this.fuel > 0);
      }

      if (this.hasFuel() && this.random.nextInt(4) == 0) {
         this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.8, this.getZ(), 0.0, 0.0, 0.0);
      }
   }

   protected boolean hasFuel() {
      return this.entityData.get(DATA_ID_FUEL);
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_m9ca99fd1727ebdd8) {
      super.readAdditionalSaveData(arg0_m9ca99fd1727ebdd8);
      double local2_1_m9ca99fd1727ebdd8 = arg0_m9ca99fd1727ebdd8.getDouble("PushX");
      double local4_2_m9ca99fd1727ebdd8 = arg0_m9ca99fd1727ebdd8.getDouble("PushZ");
      this.push = new Vec3(local2_1_m9ca99fd1727ebdd8, 0.0, local4_2_m9ca99fd1727ebdd8);
      this.fuel = arg0_m9ca99fd1727ebdd8.getShort("Fuel");
   }

   public MinecartFurnace(EntityType<? extends MinecartFurnace> arg0_ma1291e145ce062f4, Level arg1_ma1291e145ce062f4) {
      super(arg0_ma1291e145ce062f4, arg1_ma1291e145ce062f4);
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m74854960f8233492) {
      super.addAdditionalSaveData(arg0_m74854960f8233492);
      arg0_m74854960f8233492.putDouble("PushX", this.push.x);
      arg0_m74854960f8233492.putDouble("PushZ", this.push.z);
      arg0_m74854960f8233492.putShort("Fuel", (short)this.fuel);
   }

   private Vec3 calculateNewPushAlong(Vec3 arg0_mad25a06b9a23f00b) {
      double local2_1_mad25a06b9a23f00b = 1.0E-4;
      double local4_2_mad25a06b9a23f00b = 0.001;
      return this.push.horizontalDistanceSqr() > 1.0E-4 && arg0_mad25a06b9a23f00b.horizontalDistanceSqr() > 0.001
         ? this.push.projectedOn(arg0_mad25a06b9a23f00b).normalize().scale(this.push.length())
         : this.push;
   }

   @Override
   public BlockState getDefaultDisplayBlockState() {
      return Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, Direction.NORTH).setValue(FurnaceBlock.LIT, this.hasFuel());
   }

   @Override
   protected Vec3 applyNaturalSlowdown(Vec3 arg0_mbd2c0b8efc29ce67) {
      Vec3 local2_1_mbd2c0b8efc29ce67;
      if (this.push.lengthSqr() > 1.0E-7) {
         this.push = this.calculateNewPushAlong(arg0_mbd2c0b8efc29ce67);
         local2_1_mbd2c0b8efc29ce67 = arg0_mbd2c0b8efc29ce67.multiply(0.8, 0.0, 0.8).add(this.push);
         if (this.isInWater()) {
            local2_1_mbd2c0b8efc29ce67 = local2_1_mbd2c0b8efc29ce67.scale(0.1);
         }
      } else {
         local2_1_mbd2c0b8efc29ce67 = arg0_mbd2c0b8efc29ce67.multiply(0.98, 0.0, 0.98);
      }

      return super.applyNaturalSlowdown(local2_1_mbd2c0b8efc29ce67);
   }

   @Override
   public ItemStack getPickResult() {
      return new ItemStack(Items.FURNACE_MINECART);
   }

   protected void setHasFuel(boolean arg0_m4448db8f03a211dc) {
      this.entityData.set(DATA_ID_FUEL, arg0_m4448db8f03a211dc);
   }

   @Override
   public boolean isFurnace() {
      return true;
   }
}
