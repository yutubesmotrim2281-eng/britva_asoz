package net.minecraft.world.food;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;

public class FoodData {
   private int foodLevel = 20;
   private float saturationLevel = 5.0F;
   private float exhaustionLevel;
   private int tickTimer;

   public void setFoodLevel(int arg0_m5eb93b2497220bbb) {
      this.foodLevel = arg0_m5eb93b2497220bbb;
   }

   public boolean needsFood() {
      return this.foodLevel < 20;
   }

   public void setSaturation(float arg0_m64296b826c25e4ec) {
      this.saturationLevel = arg0_m64296b826c25e4ec;
   }

   public float getSaturationLevel() {
      return this.saturationLevel;
   }

   public void addAdditionalSaveData(CompoundTag arg0_m02d69fcfce84a615) {
      arg0_m02d69fcfce84a615.putInt("foodLevel", this.foodLevel);
      arg0_m02d69fcfce84a615.putInt("foodTickTimer", this.tickTimer);
      arg0_m02d69fcfce84a615.putFloat("foodSaturationLevel", this.saturationLevel);
      arg0_m02d69fcfce84a615.putFloat("foodExhaustionLevel", this.exhaustionLevel);
   }

   public void eat(int arg0_md17cc495db0401fa, float arg1_md17cc495db0401fa) {
      this.add(arg0_md17cc495db0401fa, FoodConstants.saturationByModifier(arg0_md17cc495db0401fa, arg1_md17cc495db0401fa));
   }

   public void addExhaustion(float arg0_m96d1b5566e6ef0b6) {
      this.exhaustionLevel = Math.min(this.exhaustionLevel + arg0_m96d1b5566e6ef0b6, 40.0F);
   }

   public void readAdditionalSaveData(CompoundTag arg0_me275b9ff82233e8f) {
      if (arg0_me275b9ff82233e8f.contains("foodLevel", 99)) {
         this.foodLevel = arg0_me275b9ff82233e8f.getInt("foodLevel");
         this.tickTimer = arg0_me275b9ff82233e8f.getInt("foodTickTimer");
         this.saturationLevel = arg0_me275b9ff82233e8f.getFloat("foodSaturationLevel");
         this.exhaustionLevel = arg0_me275b9ff82233e8f.getFloat("foodExhaustionLevel");
      }
   }

   public void eat(FoodProperties arg0_mf3e62f0fa1e7f6fc) {
      this.add(arg0_mf3e62f0fa1e7f6fc.nutrition(), arg0_mf3e62f0fa1e7f6fc.saturation());
   }

   public int getFoodLevel() {
      return this.foodLevel;
   }

   private void add(int arg0_mc39fa3c8716c48af, float arg1_mc39fa3c8716c48af) {
      this.foodLevel = Mth.clamp(arg0_mc39fa3c8716c48af + this.foodLevel, 0, 20);
      this.saturationLevel = Mth.clamp(arg1_mc39fa3c8716c48af + this.saturationLevel, 0.0F, this.foodLevel);
   }

   public void tick(ServerPlayer arg0_me51645e6779d74c2) {
      ServerLevel local2_1_me51645e6779d74c2 = arg0_me51645e6779d74c2.serverLevel();
      Difficulty local3_2_me51645e6779d74c2 = local2_1_me51645e6779d74c2.getDifficulty();
      if (this.exhaustionLevel > 4.0F) {
         this.exhaustionLevel -= 4.0F;
         if (this.saturationLevel > 0.0F) {
            this.saturationLevel = Math.max(this.saturationLevel - 1.0F, 0.0F);
         } else if (local3_2_me51645e6779d74c2 != Difficulty.PEACEFUL) {
            this.foodLevel = Math.max(this.foodLevel - 1, 0);
         }
      }

      boolean local4_5_me51645e6779d74c2 = local2_1_me51645e6779d74c2.getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION);
      if (local4_5_me51645e6779d74c2 && this.saturationLevel > 0.0F && arg0_me51645e6779d74c2.isHurt() && this.foodLevel >= 20) {
         this.tickTimer++;
         if (this.tickTimer >= 10) {
            float local5_6_me51645e6779d74c2 = Math.min(this.saturationLevel, 6.0F);
            arg0_me51645e6779d74c2.heal(local5_6_me51645e6779d74c2 / 6.0F);
            this.addExhaustion(local5_6_me51645e6779d74c2);
            this.tickTimer = 0;
         }
      } else if (local4_5_me51645e6779d74c2 && this.foodLevel >= 18 && arg0_me51645e6779d74c2.isHurt()) {
         this.tickTimer++;
         if (this.tickTimer >= 80) {
            arg0_me51645e6779d74c2.heal(1.0F);
            this.addExhaustion(6.0F);
            this.tickTimer = 0;
         }
      } else if (this.foodLevel <= 0) {
         this.tickTimer++;
         if (this.tickTimer >= 80) {
            if (arg0_me51645e6779d74c2.getHealth() > 10.0F
               || local3_2_me51645e6779d74c2 == Difficulty.HARD
               || arg0_me51645e6779d74c2.getHealth() > 1.0F && local3_2_me51645e6779d74c2 == Difficulty.NORMAL) {
               arg0_me51645e6779d74c2.hurtServer(local2_1_me51645e6779d74c2, arg0_me51645e6779d74c2.damageSources().starve(), 1.0F);
            }

            this.tickTimer = 0;
         }
      } else {
         this.tickTimer = 0;
      }
   }
}
