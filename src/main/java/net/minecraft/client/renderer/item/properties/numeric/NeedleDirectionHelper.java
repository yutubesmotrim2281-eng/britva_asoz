package net.minecraft.client.renderer.item.properties.numeric;

import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class NeedleDirectionHelper {
   private final boolean wobble;

   public float get(
      ItemStack arg0_m98b53c5cdb2d897a, @Nullable ClientLevel arg1_m98b53c5cdb2d897a, @Nullable LivingEntity arg2_m98b53c5cdb2d897a, int arg3_m98b53c5cdb2d897a
   ) {
      Entity local5_3_m98b53c5cdb2d897a = arg2_m98b53c5cdb2d897a != null ? arg2_m98b53c5cdb2d897a : arg0_m98b53c5cdb2d897a.getEntityRepresentation();
      if (local5_3_m98b53c5cdb2d897a == null) {
         return 0.0F;
      }

      if (arg1_m98b53c5cdb2d897a == null && local5_3_m98b53c5cdb2d897a.level() instanceof ClientLevel local6_5_m98b53c5cdb2d897a) {
         arg1_m98b53c5cdb2d897a = local6_5_m98b53c5cdb2d897a;
      }

      return arg1_m98b53c5cdb2d897a == null
         ? 0.0F
         : this.calculate(arg0_m98b53c5cdb2d897a, arg1_m98b53c5cdb2d897a, arg3_m98b53c5cdb2d897a, local5_3_m98b53c5cdb2d897a);
   }

   public static NeedleDirectionHelper.Wobbler nonWobbler() {
      return new NeedleDirectionHelper.Wobbler() {
         private float targetValue;

         @Override
         public boolean shouldUpdate(long arg0_m41472be9801155cb) {
            return true;
         }

         @Override
         public void update(long arg0_m2b1ecdbda1a17751, float arg1_m2b1ecdbda1a17751) {
            this.targetValue = arg1_m2b1ecdbda1a17751;
         }

         @Override
         public float rotation() {
            return this.targetValue;
         }
      };
   }

   protected abstract float calculate(ItemStack var1, ClientLevel var2, int var3, Entity var4);

   protected NeedleDirectionHelper.Wobbler newWobbler(float arg0_m1cc3b8718cc09f96) {
      return this.wobble ? standardWobbler(arg0_m1cc3b8718cc09f96) : nonWobbler();
   }

   protected NeedleDirectionHelper(boolean arg0_m83b4b7c5fad1abb5) {
      this.wobble = arg0_m83b4b7c5fad1abb5;
   }

   protected boolean wobble() {
      return this.wobble;
   }

   public static NeedleDirectionHelper.Wobbler standardWobbler(final float arg0_mc3a5d1c9c1ce0329) {
      return new NeedleDirectionHelper.Wobbler() {
         private float rotation;
         private float deltaRotation;
         private long lastUpdateTick;

         @Override
         public void update(long arg0_mb035ca87d33543c5, float arg1_mb035ca87d33543c5) {
            this.lastUpdateTick = arg0_mb035ca87d33543c5;
            float local4_1_mb035ca87d33543c5 = Mth.positiveModulo(arg1_mb035ca87d33543c5 - this.rotation + 0.5F, 1.0F) - 0.5F;
            this.deltaRotation += local4_1_mb035ca87d33543c5 * 0.1F;
            this.deltaRotation = this.deltaRotation * arg0_mc3a5d1c9c1ce0329;
            this.rotation = Mth.positiveModulo(this.rotation + this.deltaRotation, 1.0F);
         }

         @Override
         public boolean shouldUpdate(long arg0_md1a1b9caf284d3b7) {
            return this.lastUpdateTick != arg0_md1a1b9caf284d3b7;
         }

         @Override
         public float rotation() {
            return this.rotation;
         }
      };
   }

   @OnlyIn(Dist.CLIENT)
   public interface Wobbler {
      float rotation();

      boolean shouldUpdate(long var1);

      void update(long var1, float var3);
   }
}
