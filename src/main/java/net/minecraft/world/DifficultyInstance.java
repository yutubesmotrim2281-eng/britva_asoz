package net.minecraft.world;

import javax.annotation.concurrent.Immutable;
import net.minecraft.util.Mth;

@Immutable
public class DifficultyInstance {
   private static final float DIFFICULTY_TIME_GLOBAL_OFFSET = -72000.0F;
   private static final float MAX_DIFFICULTY_TIME_GLOBAL = 1440000.0F;
   private static final float MAX_DIFFICULTY_TIME_LOCAL = 3600000.0F;
   private final Difficulty base;
   private final float effectiveDifficulty;

   private float calculateDifficulty(Difficulty arg0_m6eb4dccd1b068257, long arg1_m6eb4dccd1b068257, long arg2_m6eb4dccd1b068257, float arg3_m6eb4dccd1b068257) {
      if (arg0_m6eb4dccd1b068257 == Difficulty.PEACEFUL) {
         return 0.0F;
      }

      boolean local7_4_m6eb4dccd1b068257 = arg0_m6eb4dccd1b068257 == Difficulty.HARD;
      float local8_5_m6eb4dccd1b068257 = 0.75F;
      float local9_6_m6eb4dccd1b068257 = Mth.clamp(((float)arg1_m6eb4dccd1b068257 + -72000.0F) / 1440000.0F, 0.0F, 1.0F) * 0.25F;
      local8_5_m6eb4dccd1b068257 += local9_6_m6eb4dccd1b068257;
      float local10_7_m6eb4dccd1b068257 = 0.0F;
      local10_7_m6eb4dccd1b068257 += Mth.clamp((float)arg2_m6eb4dccd1b068257 / 3600000.0F, 0.0F, 1.0F) * (local7_4_m6eb4dccd1b068257 ? 1.0F : 0.75F);
      local10_7_m6eb4dccd1b068257 += Mth.clamp(arg3_m6eb4dccd1b068257 * 0.25F, 0.0F, local9_6_m6eb4dccd1b068257);
      if (arg0_m6eb4dccd1b068257 == Difficulty.EASY) {
         local10_7_m6eb4dccd1b068257 *= 0.5F;
      }

      local8_5_m6eb4dccd1b068257 += local10_7_m6eb4dccd1b068257;
      return arg0_m6eb4dccd1b068257.getId() * local8_5_m6eb4dccd1b068257;
   }

   public float getEffectiveDifficulty() {
      return this.effectiveDifficulty;
   }

   public boolean isHard() {
      return this.effectiveDifficulty >= Difficulty.HARD.ordinal();
   }

   public DifficultyInstance(Difficulty arg0_m893a08fe1d1c4c2a, long arg1_m893a08fe1d1c4c2a, long arg2_m893a08fe1d1c4c2a, float arg3_m893a08fe1d1c4c2a) {
      this.base = arg0_m893a08fe1d1c4c2a;
      this.effectiveDifficulty = this.calculateDifficulty(arg0_m893a08fe1d1c4c2a, arg1_m893a08fe1d1c4c2a, arg2_m893a08fe1d1c4c2a, arg3_m893a08fe1d1c4c2a);
   }

   public Difficulty getDifficulty() {
      return this.base;
   }

   public float getSpecialMultiplier() {
      if (this.effectiveDifficulty < 2.0F) {
         return 0.0F;
      } else {
         return this.effectiveDifficulty > 4.0F ? 1.0F : (this.effectiveDifficulty - 2.0F) / 2.0F;
      }
   }

   public boolean isHarderThan(float arg0_ma30da9890fcf8823) {
      return this.effectiveDifficulty > arg0_ma30da9890fcf8823;
   }
}
