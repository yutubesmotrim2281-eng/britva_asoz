package net.minecraft.client.resources.sounds;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GuardianAttackSoundInstance extends AbstractTickableSoundInstance {
   private static final float VOLUME_MIN = 0.0F;
   private static final float VOLUME_SCALE = 1.0F;
   private static final float PITCH_MIN = 0.7F;
   private static final float PITCH_SCALE = 0.5F;
   private final Guardian guardian;

   public GuardianAttackSoundInstance(Guardian arg0_m887a3513e465c1d4) {
      super(SoundEvents.GUARDIAN_ATTACK, SoundSource.HOSTILE, SoundInstance.createUnseededRandom());
      this.guardian = arg0_m887a3513e465c1d4;
      this.attenuation = SoundInstance.Attenuation.NONE;
      this.looping = true;
      this.delay = 0;
   }

   @Override
   public void tick() {
      if (!this.guardian.isRemoved() && this.guardian.getTarget() == null) {
         this.x = (float)this.guardian.getX();
         this.y = (float)this.guardian.getY();
         this.z = (float)this.guardian.getZ();
         float local1_1_m50dbedf0eb310b53 = this.guardian.getAttackAnimationScale(0.0F);
         this.volume = 0.0F + 1.0F * local1_1_m50dbedf0eb310b53 * local1_1_m50dbedf0eb310b53;
         this.pitch = 0.7F + 0.5F * local1_1_m50dbedf0eb310b53;
      } else {
         this.stop();
      }
   }

   @Override
   public boolean canPlaySound() {
      return !this.guardian.isSilent();
   }
}
