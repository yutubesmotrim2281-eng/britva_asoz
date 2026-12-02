package net.minecraft.world.entity.vehicle;

import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class Minecart extends AbstractMinecart {
   private float rotationOffset;
   private float playerRotationOffset;

   @Override
   protected Item getDropItem() {
      return Items.MINECART;
   }

   @Override
   public void tick() {
      double local1_1_m2deadb0d1256865e = this.getYRot();
      Vec3 local3_2_m2deadb0d1256865e = this.position();
      super.tick();
      double local4_3_m2deadb0d1256865e = (this.getYRot() - local1_1_m2deadb0d1256865e) % 360.0;
      if (this.level().isClientSide && local3_2_m2deadb0d1256865e.distanceTo(this.position()) > 0.01) {
         this.rotationOffset += (float)local4_3_m2deadb0d1256865e;
         this.rotationOffset %= 360.0F;
      }
   }

   public Minecart(EntityType<?> arg0_mf7ec04c5c693aa42, Level arg1_mf7ec04c5c693aa42) {
      super(arg0_mf7ec04c5c693aa42, arg1_mf7ec04c5c693aa42);
   }

   @Override
   public boolean isRideable() {
      return true;
   }

   @Override
   public ItemStack getPickResult() {
      return new ItemStack(Items.MINECART);
   }

   @Override
   public void activateMinecart(int arg0_mf8ca15dfb3aa1337, int arg1_mf8ca15dfb3aa1337, int arg2_mf8ca15dfb3aa1337, boolean arg3_mf8ca15dfb3aa1337) {
      if (arg3_mf8ca15dfb3aa1337) {
         if (this.isVehicle()) {
            this.ejectPassengers();
         }

         if (this.getHurtTime() == 0) {
            this.setHurtDir(-this.getHurtDir());
            this.setHurtTime(10);
            this.setDamage(50.0F);
            this.markHurt();
         }
      }
   }

   @Override
   protected void positionRider(Entity arg0_mdabcd58da136e090, Entity.MoveFunction arg1_mdabcd58da136e090) {
      super.positionRider(arg0_mdabcd58da136e090, arg1_mdabcd58da136e090);
      if (this.level().isClientSide
         && arg0_mdabcd58da136e090 instanceof Player local3_1_mdabcd58da136e090
         && local3_1_mdabcd58da136e090.shouldRotateWithMinecart()
         && useExperimentalMovement(this.level())) {
         float local4_2_mdabcd58da136e090 = (float)Mth.rotLerp(0.5, this.playerRotationOffset, this.rotationOffset);
         local3_1_mdabcd58da136e090.setYRot(local3_1_mdabcd58da136e090.getYRot() - (local4_2_mdabcd58da136e090 - this.playerRotationOffset));
         this.playerRotationOffset = local4_2_mdabcd58da136e090;
      }
   }

   @Override
   public InteractionResult interact(Player arg0_m6ed8250a3da6d21f, InteractionHand arg1_m6ed8250a3da6d21f) {
      if (!arg0_m6ed8250a3da6d21f.isSecondaryUseActive() && !this.isVehicle() && (this.level().isClientSide || arg0_m6ed8250a3da6d21f.startRiding(this))) {
         this.playerRotationOffset = this.rotationOffset;
         return !this.level().isClientSide
            ? (InteractionResult)(arg0_m6ed8250a3da6d21f.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS)
            : InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }
}
