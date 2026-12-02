package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.Mob;

public class OpenDoorGoal extends DoorInteractGoal {
   private final boolean closeDoor;
   private int forgetTime;

   @Override
   public void stop() {
      this.setOpen(false);
   }

   @Override
   public boolean canContinueToUse() {
      return this.closeDoor && this.forgetTime > 0 && super.canContinueToUse();
   }

   @Override
   public void start() {
      this.forgetTime = 20;
      this.setOpen(true);
   }

   public OpenDoorGoal(Mob arg0_m719df4695232d074, boolean arg1_m719df4695232d074) {
      super(arg0_m719df4695232d074);
      this.mob = arg0_m719df4695232d074;
      this.closeDoor = arg1_m719df4695232d074;
   }

   @Override
   public void tick() {
      this.forgetTime--;
      super.tick();
   }
}
