package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.phys.Vec3;

public class LlamaFollowCaravanGoal extends Goal {
   public final Llama llama;
   private double speedModifier;
   private static final int CARAVAN_LIMIT = 8;
   private int distCheckCounter;

   @Override
   public boolean canContinueToUse() {
      if (this.llama.inCaravan() && this.llama.getCaravanHead().isAlive() && this.firstIsLeashed(this.llama, 0)) {
         double local1_1_md5180bdcafedbf1d = this.llama.distanceToSqr(this.llama.getCaravanHead());
         if (local1_1_md5180bdcafedbf1d > 676.0) {
            if (this.speedModifier <= 3.0) {
               this.speedModifier *= 1.2;
               this.distCheckCounter = reducedTickDelay(40);
               return true;
            }

            if (this.distCheckCounter == 0) {
               return false;
            }
         }

         if (this.distCheckCounter > 0) {
            this.distCheckCounter--;
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean canUse() {
      if (!this.llama.isLeashed() && !this.llama.inCaravan()) {
         List<Entity> local1_1_m726a500747b78e0d = this.llama
            .level()
            .getEntities(this.llama, this.llama.getBoundingBox().inflate(9.0, 4.0, 9.0), arg0_m12a75e0968fb960d -> {
               EntityType<?> local1_1_m12a75e0968fb960d = arg0_m12a75e0968fb960d.getType();
               return local1_1_m12a75e0968fb960d == EntityType.LLAMA || local1_1_m12a75e0968fb960d == EntityType.TRADER_LLAMA;
            });
         Llama local2_2_m726a500747b78e0d = null;
         double local3_3_m726a500747b78e0d = Double.MAX_VALUE;

         for (Entity local6_5_m726a500747b78e0d : local1_1_m726a500747b78e0d) {
            Llama local7_6_m726a500747b78e0d = (Llama)local6_5_m726a500747b78e0d;
            if (local7_6_m726a500747b78e0d.inCaravan() && !local7_6_m726a500747b78e0d.hasCaravanTail()) {
               double local8_7_m726a500747b78e0d = this.llama.distanceToSqr(local7_6_m726a500747b78e0d);
               if (!(local8_7_m726a500747b78e0d > local3_3_m726a500747b78e0d)) {
                  local3_3_m726a500747b78e0d = local8_7_m726a500747b78e0d;
                  local2_2_m726a500747b78e0d = local7_6_m726a500747b78e0d;
               }
            }
         }

         if (local2_2_m726a500747b78e0d == null) {
            for (Entity local6_11_m726a500747b78e0d : local1_1_m726a500747b78e0d) {
               Llama local7_12_m726a500747b78e0d = (Llama)local6_11_m726a500747b78e0d;
               if (local7_12_m726a500747b78e0d.isLeashed() && !local7_12_m726a500747b78e0d.hasCaravanTail()) {
                  double local8_13_m726a500747b78e0d = this.llama.distanceToSqr(local7_12_m726a500747b78e0d);
                  if (!(local8_13_m726a500747b78e0d > local3_3_m726a500747b78e0d)) {
                     local3_3_m726a500747b78e0d = local8_13_m726a500747b78e0d;
                     local2_2_m726a500747b78e0d = local7_12_m726a500747b78e0d;
                  }
               }
            }
         }

         if (local2_2_m726a500747b78e0d == null) {
            return false;
         }

         if (local3_3_m726a500747b78e0d < 4.0) {
            return false;
         }

         if (!local2_2_m726a500747b78e0d.isLeashed() && !this.firstIsLeashed(local2_2_m726a500747b78e0d, 1)) {
            return false;
         }

         this.llama.joinCaravan(local2_2_m726a500747b78e0d);
         return true;
      } else {
         return false;
      }
   }

   public LlamaFollowCaravanGoal(Llama arg0_m27d2a2da319a5a61, double arg1_m27d2a2da319a5a61) {
      this.llama = arg0_m27d2a2da319a5a61;
      this.speedModifier = arg1_m27d2a2da319a5a61;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE));
   }

   @Override
   public void stop() {
      this.llama.leaveCaravan();
      this.speedModifier = 2.1;
   }

   @Override
   public void tick() {
      if (this.llama.inCaravan() && !(this.llama.getLeashHolder() instanceof LeashFenceKnotEntity)) {
         Llama local1_1_m1d8143292ad4d0d3 = this.llama.getCaravanHead();
         double local2_2_m1d8143292ad4d0d3 = this.llama.distanceTo(local1_1_m1d8143292ad4d0d3);
         float local4_3_m1d8143292ad4d0d3 = 2.0F;
         Vec3 local5_4_m1d8143292ad4d0d3 = new Vec3(
               local1_1_m1d8143292ad4d0d3.getX() - this.llama.getX(),
               local1_1_m1d8143292ad4d0d3.getY() - this.llama.getY(),
               local1_1_m1d8143292ad4d0d3.getZ() - this.llama.getZ()
            )
            .normalize()
            .scale(Math.max(local2_2_m1d8143292ad4d0d3 - 2.0, 0.0));
         this.llama
            .getNavigation()
            .moveTo(
               this.llama.getX() + local5_4_m1d8143292ad4d0d3.x,
               this.llama.getY() + local5_4_m1d8143292ad4d0d3.y,
               this.llama.getZ() + local5_4_m1d8143292ad4d0d3.z,
               this.speedModifier
            );
      }
   }

   private boolean firstIsLeashed(Llama arg0_m68d32c0d237d791e, int arg1_m68d32c0d237d791e) {
      if (arg1_m68d32c0d237d791e > 8) {
         return false;
      } else if (arg0_m68d32c0d237d791e.inCaravan()) {
         return arg0_m68d32c0d237d791e.getCaravanHead().isLeashed()
            ? true
            : this.firstIsLeashed(arg0_m68d32c0d237d791e.getCaravanHead(), ++arg1_m68d32c0d237d791e);
      } else {
         return false;
      }
   }
}
