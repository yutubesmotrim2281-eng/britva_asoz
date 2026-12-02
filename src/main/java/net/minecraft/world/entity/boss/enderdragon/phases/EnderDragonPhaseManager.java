package net.minecraft.world.entity.boss.enderdragon.phases;

import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.slf4j.Logger;

public class EnderDragonPhaseManager {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final EnderDragon dragon;
   private final DragonPhaseInstance[] phases = new DragonPhaseInstance[EnderDragonPhase.getCount()];
   @Nullable
   private DragonPhaseInstance currentPhase;

   public EnderDragonPhaseManager(EnderDragon arg0_mb42bd4e1a7f9cf67) {
      this.dragon = arg0_mb42bd4e1a7f9cf67;
      this.setPhase(EnderDragonPhase.HOVERING);
   }

   public <T extends DragonPhaseInstance> T getPhase(EnderDragonPhase<T> arg0_ma9bbdfd5d4d29cbb) {
      int local2_1_ma9bbdfd5d4d29cbb = arg0_ma9bbdfd5d4d29cbb.getId();
      if (this.phases[local2_1_ma9bbdfd5d4d29cbb] == null) {
         this.phases[local2_1_ma9bbdfd5d4d29cbb] = arg0_ma9bbdfd5d4d29cbb.createInstance(this.dragon);
      }

      return (T)this.phases[local2_1_ma9bbdfd5d4d29cbb];
   }

   public void setPhase(EnderDragonPhase<?> arg0_m1ca2812d0829fb37) {
      if (this.currentPhase == null || arg0_m1ca2812d0829fb37 != this.currentPhase.getPhase()) {
         if (this.currentPhase != null) {
            this.currentPhase.end();
         }

         this.currentPhase = this.getPhase((EnderDragonPhase<DragonPhaseInstance>)arg0_m1ca2812d0829fb37);
         if (!this.dragon.level().isClientSide) {
            this.dragon.getEntityData().set(EnderDragon.DATA_PHASE, arg0_m1ca2812d0829fb37.getId());
         }

         LOGGER.debug("Dragon is now in phase {} on the {}", arg0_m1ca2812d0829fb37, this.dragon.level().isClientSide ? "client" : "server");
         this.currentPhase.begin();
      }
   }

   public DragonPhaseInstance getCurrentPhase() {
      return this.currentPhase;
   }
}
