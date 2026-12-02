package net.minecraft.world.entity.monster;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

public class CaveSpider extends Spider {
   public static AttributeSupplier.Builder createCaveSpider() {
      return Spider.createAttributes().add(Attributes.MAX_HEALTH, 12.0);
   }

   public CaveSpider(EntityType<? extends CaveSpider> arg0_m95161735004e8e3a, Level arg1_m95161735004e8e3a) {
      super(arg0_m95161735004e8e3a, arg1_m95161735004e8e3a);
   }

   @Override
   public Vec3 getVehicleAttachmentPoint(Entity arg0_mdc69e2df0a7f8343) {
      return arg0_mdc69e2df0a7f8343.getBbWidth() <= this.getBbWidth()
         ? new Vec3(0.0, 0.21875 * this.getScale(), 0.0)
         : super.getVehicleAttachmentPoint(arg0_mdc69e2df0a7f8343);
   }

   @Nullable
   @Override
   public SpawnGroupData finalizeSpawn(
      ServerLevelAccessor arg0_m50804d339b24a1db,
      DifficultyInstance arg1_m50804d339b24a1db,
      EntitySpawnReason arg2_m50804d339b24a1db,
      @Nullable SpawnGroupData arg3_m50804d339b24a1db
   ) {
      return arg3_m50804d339b24a1db;
   }

   @Override
   public boolean doHurtTarget(ServerLevel arg0_mb84272e518cc03fe, Entity arg1_mb84272e518cc03fe) {
      if (super.doHurtTarget(arg0_mb84272e518cc03fe, arg1_mb84272e518cc03fe)) {
         if (arg1_mb84272e518cc03fe instanceof LivingEntity) {
            int local3_1_mb84272e518cc03fe = 0;
            if (this.level().getDifficulty() == Difficulty.NORMAL) {
               local3_1_mb84272e518cc03fe = 7;
            } else if (this.level().getDifficulty() == Difficulty.HARD) {
               local3_1_mb84272e518cc03fe = 15;
            }

            if (local3_1_mb84272e518cc03fe > 0) {
               ((LivingEntity)arg1_mb84272e518cc03fe).addEffect(new MobEffectInstance(MobEffects.POISON, local3_1_mb84272e518cc03fe * 20, 0), this);
            }
         }

         return true;
      } else {
         return false;
      }
   }
}
