package net.minecraft.client.renderer.entity.state;

import javax.annotation.Nullable;
import net.minecraft.world.entity.boss.enderdragon.DragonFlightHistory;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EnderDragonRenderState extends EntityRenderState {
   public float flapTime;
   public float deathTime;
   public boolean hasRedOverlay;
   @Nullable
   public Vec3 beamOffset;
   public boolean isLandingOrTakingOff;
   public boolean isSitting;
   public double distanceToEgg;
   public float partialTicks;
   public final DragonFlightHistory flightHistory = new DragonFlightHistory();

   public float getHeadPartYOffset(
      int arg0_m69001af63a3fe751, DragonFlightHistory.Sample arg1_m69001af63a3fe751, DragonFlightHistory.Sample arg2_m69001af63a3fe751
   ) {
      double local4_1_m69001af63a3fe751;
      if (this.isLandingOrTakingOff) {
         local4_1_m69001af63a3fe751 = arg0_m69001af63a3fe751 / Math.max(this.distanceToEgg / 4.0, 1.0);
      } else if (this.isSitting) {
         local4_1_m69001af63a3fe751 = arg0_m69001af63a3fe751;
      } else if (arg0_m69001af63a3fe751 == 6) {
         local4_1_m69001af63a3fe751 = 0.0;
      } else {
         local4_1_m69001af63a3fe751 = arg2_m69001af63a3fe751.y() - arg1_m69001af63a3fe751.y();
      }

      return (float)local4_1_m69001af63a3fe751;
   }

   public DragonFlightHistory.Sample getHistoricalPos(int arg0_m5a52b94b423b98d7) {
      return this.flightHistory.get(arg0_m5a52b94b423b98d7, this.partialTicks);
   }
}
