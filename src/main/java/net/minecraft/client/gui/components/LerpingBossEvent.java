package net.minecraft.client.gui.components;

import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LerpingBossEvent extends BossEvent {
   private static final long LERP_MILLISECONDS = 100L;
   protected float targetPercent;
   protected long setTime;

   public LerpingBossEvent(
      UUID arg0_m6e1d1d4984a5c4c2,
      Component arg1_m6e1d1d4984a5c4c2,
      float arg2_m6e1d1d4984a5c4c2,
      BossEvent.BossBarColor arg3_m6e1d1d4984a5c4c2,
      BossEvent.BossBarOverlay arg4_m6e1d1d4984a5c4c2,
      boolean arg5_m6e1d1d4984a5c4c2,
      boolean arg6_m6e1d1d4984a5c4c2,
      boolean arg7_m6e1d1d4984a5c4c2
   ) {
      super(arg0_m6e1d1d4984a5c4c2, arg1_m6e1d1d4984a5c4c2, arg3_m6e1d1d4984a5c4c2, arg4_m6e1d1d4984a5c4c2);
      this.targetPercent = arg2_m6e1d1d4984a5c4c2;
      this.progress = arg2_m6e1d1d4984a5c4c2;
      this.setTime = Util.getMillis();
      this.setDarkenScreen(arg5_m6e1d1d4984a5c4c2);
      this.setPlayBossMusic(arg6_m6e1d1d4984a5c4c2);
      this.setCreateWorldFog(arg7_m6e1d1d4984a5c4c2);
   }

   @Override
   public void setProgress(float arg0_md7c39154af97c080) {
      this.progress = this.getProgress();
      this.targetPercent = arg0_md7c39154af97c080;
      this.setTime = Util.getMillis();
   }

   @Override
   public float getProgress() {
      long local1_1_m60613f049e38e627 = Util.getMillis() - this.setTime;
      float local3_2_m60613f049e38e627 = Mth.clamp((float)local1_1_m60613f049e38e627 / 100.0F, 0.0F, 1.0F);
      return Mth.lerp(local3_2_m60613f049e38e627, this.progress, this.targetPercent);
   }
}
