package net.minecraft.world.entity.boss.enderdragon.phases;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;

public class DragonSittingFlamingPhase extends AbstractDragonSittingPhase {
   private static final int FLAME_DURATION = 200;
   private static final int SITTING_FLAME_ATTACKS_COUNT = 4;
   private static final int WARMUP_TIME = 10;
   private int flameTicks;
   private int flameCount;
   @Nullable
   private AreaEffectCloud flame;

   @Override
   public void end() {
      if (this.flame != null) {
         this.flame.discard();
         this.flame = null;
      }
   }

   @Override
   public void begin() {
      this.flameTicks = 0;
      this.flameCount++;
   }

   public void resetFlameCount() {
      this.flameCount = 0;
   }

   @Override
   public void doClientTick() {
      this.flameTicks++;
      if (this.flameTicks % 2 == 0 && this.flameTicks < 10) {
         Vec3 local1_1_m5f5e881c28f083d1 = this.dragon.getHeadLookVector(1.0F).normalize();
         local1_1_m5f5e881c28f083d1.yRot((float) (-Math.PI / 4));
         double local2_2_m5f5e881c28f083d1 = this.dragon.head.getX();
         double local4_3_m5f5e881c28f083d1 = this.dragon.head.getY(0.5);
         double local6_4_m5f5e881c28f083d1 = this.dragon.head.getZ();

         for (int local8_5_m5f5e881c28f083d1 = 0; local8_5_m5f5e881c28f083d1 < 8; local8_5_m5f5e881c28f083d1++) {
            double local9_6_m5f5e881c28f083d1 = local2_2_m5f5e881c28f083d1 + this.dragon.getRandom().nextGaussian() / 2.0;
            double local11_7_m5f5e881c28f083d1 = local4_3_m5f5e881c28f083d1 + this.dragon.getRandom().nextGaussian() / 2.0;
            double local13_8_m5f5e881c28f083d1 = local6_4_m5f5e881c28f083d1 + this.dragon.getRandom().nextGaussian() / 2.0;

            for (int local15_9_m5f5e881c28f083d1 = 0; local15_9_m5f5e881c28f083d1 < 6; local15_9_m5f5e881c28f083d1++) {
               this.dragon
                  .level()
                  .addParticle(
                     ParticleTypes.DRAGON_BREATH,
                     local9_6_m5f5e881c28f083d1,
                     local11_7_m5f5e881c28f083d1,
                     local13_8_m5f5e881c28f083d1,
                     -local1_1_m5f5e881c28f083d1.x * 0.08F * local15_9_m5f5e881c28f083d1,
                     -local1_1_m5f5e881c28f083d1.y * 0.6F,
                     -local1_1_m5f5e881c28f083d1.z * 0.08F * local15_9_m5f5e881c28f083d1
                  );
            }

            local1_1_m5f5e881c28f083d1.yRot((float) (Math.PI / 16));
         }
      }
   }

   @Override
   public void doServerTick(ServerLevel arg0_m63149dbaabbebd71) {
      this.flameTicks++;
      if (this.flameTicks >= 200) {
         if (this.flameCount >= 4) {
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.TAKEOFF);
         } else {
            this.dragon.getPhaseManager().setPhase(EnderDragonPhase.SITTING_SCANNING);
         }
      } else if (this.flameTicks == 10) {
         Vec3 local2_3_m63149dbaabbebd71 = new Vec3(this.dragon.head.getX() - this.dragon.getX(), 0.0, this.dragon.head.getZ() - this.dragon.getZ())
            .normalize();
         float local3_4_m63149dbaabbebd71 = 5.0F;
         double local4_5_m63149dbaabbebd71 = this.dragon.head.getX() + local2_3_m63149dbaabbebd71.x * 5.0 / 2.0;
         double local6_6_m63149dbaabbebd71 = this.dragon.head.getZ() + local2_3_m63149dbaabbebd71.z * 5.0 / 2.0;
         double local8_7_m63149dbaabbebd71 = this.dragon.head.getY(0.5);
         double local10_8_m63149dbaabbebd71 = local8_7_m63149dbaabbebd71;
         BlockPos.MutableBlockPos local12_9_m63149dbaabbebd71 = new BlockPos.MutableBlockPos(
            local4_5_m63149dbaabbebd71, local8_7_m63149dbaabbebd71, local6_6_m63149dbaabbebd71
         );

         while (arg0_m63149dbaabbebd71.isEmptyBlock(local12_9_m63149dbaabbebd71)) {
            if (--local10_8_m63149dbaabbebd71 < 0.0) {
               local10_8_m63149dbaabbebd71 = local8_7_m63149dbaabbebd71;
               break;
            }

            local12_9_m63149dbaabbebd71.set(local4_5_m63149dbaabbebd71, local10_8_m63149dbaabbebd71, local6_6_m63149dbaabbebd71);
         }

         local10_8_m63149dbaabbebd71 = Mth.floor(local10_8_m63149dbaabbebd71) + 1;
         this.flame = new AreaEffectCloud(arg0_m63149dbaabbebd71, local4_5_m63149dbaabbebd71, local10_8_m63149dbaabbebd71, local6_6_m63149dbaabbebd71);
         this.flame.setOwner(this.dragon);
         this.flame.setRadius(5.0F);
         this.flame.setDuration(200);
         this.flame.setParticle(ParticleTypes.DRAGON_BREATH);
         this.flame.addEffect(new MobEffectInstance(MobEffects.HARM));
         arg0_m63149dbaabbebd71.addFreshEntity(this.flame);
      }
   }

   @Override
   public EnderDragonPhase<DragonSittingFlamingPhase> getPhase() {
      return EnderDragonPhase.SITTING_FLAMING;
   }

   public DragonSittingFlamingPhase(EnderDragon arg0_m7dee1e067ee81737) {
      super(arg0_m7dee1e067ee81737);
   }
}
