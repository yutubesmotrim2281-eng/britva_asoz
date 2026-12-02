package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CompassAngleState extends NeedleDirectionHelper {
   public static final MapCodec<CompassAngleState> MAP_CODEC = RecordCodecBuilder.mapCodec(
      arg0_m42efeefbc76433c9 -> arg0_m42efeefbc76433c9.group(
            Codec.BOOL.optionalFieldOf("wobble", true).forGetter(NeedleDirectionHelper::wobble),
            CompassAngleState.CompassTarget.CODEC.fieldOf("target").forGetter(CompassAngleState::target)
         )
         .apply(arg0_m42efeefbc76433c9, CompassAngleState::new)
   );
   private final NeedleDirectionHelper.Wobbler wobbler;
   private final NeedleDirectionHelper.Wobbler noTargetWobbler;
   private final CompassAngleState.CompassTarget compassTarget;
   private final RandomSource random = RandomSource.create();

   private static boolean isValidCompassTargetPos(Entity arg0_m595e3631edd24c95, @Nullable GlobalPos arg1_m595e3631edd24c95) {
      return arg1_m595e3631edd24c95 != null
         && arg1_m595e3631edd24c95.dimension() == arg0_m595e3631edd24c95.level().dimension()
         && !(arg1_m595e3631edd24c95.pos().distToCenterSqr(arg0_m595e3631edd24c95.position()) < 1.0E-5F);
   }

   public CompassAngleState(boolean arg0_m447c2cfbb10952cb, CompassAngleState.CompassTarget arg1_m447c2cfbb10952cb) {
      super(arg0_m447c2cfbb10952cb);
      this.wobbler = this.newWobbler(0.8F);
      this.noTargetWobbler = this.newWobbler(0.8F);
      this.compassTarget = arg1_m447c2cfbb10952cb;
   }

   private float getRotationTowardsCompassTarget(Entity arg0_m29074988e0e2d772, long arg1_m29074988e0e2d772, BlockPos arg2_m29074988e0e2d772) {
      float local5_1_m29074988e0e2d772 = (float)getAngleFromEntityToPos(arg0_m29074988e0e2d772, arg2_m29074988e0e2d772);
      float local6_2_m29074988e0e2d772 = getWrappedVisualRotationY(arg0_m29074988e0e2d772);
      if (arg0_m29074988e0e2d772 instanceof Player local7_3_m29074988e0e2d772
         && local7_3_m29074988e0e2d772.isLocalPlayer()
         && local7_3_m29074988e0e2d772.level().tickRateManager().runsNormally()) {
         if (this.wobbler.shouldUpdate(arg1_m29074988e0e2d772)) {
            this.wobbler.update(arg1_m29074988e0e2d772, 0.5F - (local6_2_m29074988e0e2d772 - 0.25F));
         }

         float local8_5_m29074988e0e2d772 = local5_1_m29074988e0e2d772 + this.wobbler.rotation();
         return Mth.positiveModulo(local8_5_m29074988e0e2d772, 1.0F);
      } else {
         float local7_7_m29074988e0e2d772 = 0.5F - (local6_2_m29074988e0e2d772 - 0.25F - local5_1_m29074988e0e2d772);
         return Mth.positiveModulo(local7_7_m29074988e0e2d772, 1.0F);
      }
   }

   private static int hash(int arg0_mc5db7622256d08c2) {
      return arg0_mc5db7622256d08c2 * 1327217883;
   }

   private static double getAngleFromEntityToPos(Entity arg0_md50d08659e7a4c9f, BlockPos arg1_md50d08659e7a4c9f) {
      Vec3 local2_1_md50d08659e7a4c9f = Vec3.atCenterOf(arg1_md50d08659e7a4c9f);
      return Math.atan2(local2_1_md50d08659e7a4c9f.z() - arg0_md50d08659e7a4c9f.getZ(), local2_1_md50d08659e7a4c9f.x() - arg0_md50d08659e7a4c9f.getX())
         / (float) (Math.PI * 2);
   }

   protected CompassAngleState.CompassTarget target() {
      return this.compassTarget;
   }

   @Override
   protected float calculate(ItemStack arg0_m8d334b0eb3ffb377, ClientLevel arg1_m8d334b0eb3ffb377, int arg2_m8d334b0eb3ffb377, Entity arg3_m8d334b0eb3ffb377) {
      GlobalPos local5_1_m8d334b0eb3ffb377 = this.compassTarget.get(arg1_m8d334b0eb3ffb377, arg0_m8d334b0eb3ffb377, arg3_m8d334b0eb3ffb377);
      long local6_2_m8d334b0eb3ffb377 = arg1_m8d334b0eb3ffb377.getGameTime();
      return !isValidCompassTargetPos(arg3_m8d334b0eb3ffb377, local5_1_m8d334b0eb3ffb377)
         ? this.getRandomlySpinningRotation(arg2_m8d334b0eb3ffb377, local6_2_m8d334b0eb3ffb377)
         : this.getRotationTowardsCompassTarget(arg3_m8d334b0eb3ffb377, local6_2_m8d334b0eb3ffb377, local5_1_m8d334b0eb3ffb377.pos());
   }

   private float getRandomlySpinningRotation(int arg0_m28fdcbd1593828cb, long arg1_m28fdcbd1593828cb) {
      if (this.noTargetWobbler.shouldUpdate(arg1_m28fdcbd1593828cb)) {
         this.noTargetWobbler.update(arg1_m28fdcbd1593828cb, this.random.nextFloat());
      }

      float local4_2_m28fdcbd1593828cb = this.noTargetWobbler.rotation() + hash(arg0_m28fdcbd1593828cb) / 2.1474836E9F;
      return Mth.positiveModulo(local4_2_m28fdcbd1593828cb, 1.0F);
   }

   private static float getWrappedVisualRotationY(Entity arg0_mbd9a1d23c9e05934) {
      return Mth.positiveModulo(arg0_mbd9a1d23c9e05934.getVisualRotationYInDegrees() / 360.0F, 1.0F);
   }

   @OnlyIn(Dist.CLIENT)
   public enum CompassTarget implements StringRepresentable {
      NONE("none") {
         @Nullable
         @Override
         public GlobalPos get(ClientLevel var1, ItemStack var2, Entity var3) {
            return null;
         }
      },
      LODESTONE("lodestone") {
         @Nullable
         @Override
         public GlobalPos get(ClientLevel var1, ItemStack var2, Entity var3) {
            LodestoneTracker var4 = var2.get(DataComponents.LODESTONE_TRACKER);
            return var4 != null ? var4.target().orElse(null) : null;
         }
      },
      SPAWN("spawn") {
         @Override
         public GlobalPos get(ClientLevel var1, ItemStack var2, Entity var3) {
            return GlobalPos.of(var1.dimension(), var1.getSharedSpawnPos());
         }
      },
      RECOVERY("recovery") {
         @Nullable
         @Override
         public GlobalPos get(ClientLevel var1, ItemStack var2, Entity var3) {
            return var3 instanceof Player var4 ? var4.getLastDeathLocation().orElse(null) : null;
         }
      };

      public static final Codec<CompassAngleState.CompassTarget> CODEC = StringRepresentable.fromEnum(CompassAngleState.CompassTarget::values);
      private final String name;

      CompassTarget(String var3) {
         this.name = var3;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      @Nullable
      abstract GlobalPos get(ClientLevel var1, ItemStack var2, Entity var3);
   }
}
