package net.minecraft.world.entity.boss.enderdragon.phases;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractDragonPhaseInstance implements DragonPhaseInstance {
   protected final EnderDragon dragon;

   @Override
   public void end() {
   }

   @Override
   public float onHurt(DamageSource arg0_mb3881a224750b54b, float arg1_mb3881a224750b54b) {
      return arg1_mb3881a224750b54b;
   }

   @Nullable
   @Override
   public Vec3 getFlyTargetLocation() {
      return null;
   }

   @Override
   public float getTurnSpeed() {
      float local1_1_m0aeca5262f2f0cb3 = (float)this.dragon.getDeltaMovement().horizontalDistance() + 1.0F;
      float local2_2_m0aeca5262f2f0cb3 = Math.min(local1_1_m0aeca5262f2f0cb3, 40.0F);
      return 0.7F / local2_2_m0aeca5262f2f0cb3 / local1_1_m0aeca5262f2f0cb3;
   }

   @Override
   public void doClientTick() {
   }

   @Override
   public float getFlySpeed() {
      return 0.6F;
   }

   @Override
   public void begin() {
   }

   @Override
   public void onCrystalDestroyed(
      EndCrystal arg0_ma42b05096bbaff68, BlockPos arg1_ma42b05096bbaff68, DamageSource arg2_ma42b05096bbaff68, @Nullable Player arg3_ma42b05096bbaff68
   ) {
   }

   @Override
   public void doServerTick(ServerLevel arg0_m186d2fc281ba21be) {
   }

   @Override
   public boolean isSitting() {
      return false;
   }

   public AbstractDragonPhaseInstance(EnderDragon arg0_m5c2ff6d48bbb8978) {
      this.dragon = arg0_m5c2ff6d48bbb8978;
   }
}
