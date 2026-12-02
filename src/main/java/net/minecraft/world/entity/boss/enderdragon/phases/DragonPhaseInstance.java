package net.minecraft.world.entity.boss.enderdragon.phases;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public interface DragonPhaseInstance {
   void end();

   float getFlySpeed();

   float onHurt(DamageSource var1, float var2);

   void doClientTick();

   boolean isSitting();

   void onCrystalDestroyed(EndCrystal var1, BlockPos var2, DamageSource var3, @Nullable Player var4);

   EnderDragonPhase<? extends DragonPhaseInstance> getPhase();

   void doServerTick(ServerLevel var1);

   float getTurnSpeed();

   @Nullable
   Vec3 getFlyTargetLocation();

   void begin();
}
