package net.minecraft.world.entity;

import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

public interface NeutralMob {
   String TAG_ANGER_TIME = "AngerTime";
   String TAG_ANGRY_AT = "AngryAt";

   default boolean isAngry() {
      return this.getRemainingPersistentAngerTime() > 0;
   }

   @Nullable
   LivingEntity getLastHurtByMob();

   @Nullable
   UUID getPersistentAngerTarget();

   void setLastHurtByMob(@Nullable LivingEntity var1);

   void setRemainingPersistentAngerTime(int var1);

   default void playerDied(ServerLevel arg0_m6ea60f5925a65ba1, Player arg1_m6ea60f5925a65ba1) {
      if (arg0_m6ea60f5925a65ba1.getGameRules().getBoolean(GameRules.RULE_FORGIVE_DEAD_PLAYERS)
         && arg1_m6ea60f5925a65ba1.getUUID().equals(this.getPersistentAngerTarget())) {
         this.stopBeingAngry();
      }
   }

   default boolean isAngryAt(LivingEntity arg0_m77f90899d86bb88e, ServerLevel arg1_m77f90899d86bb88e) {
      if (!this.canAttack(arg0_m77f90899d86bb88e)) {
         return false;
      } else {
         return arg0_m77f90899d86bb88e.getType() == EntityType.PLAYER && this.isAngryAtAllPlayers(arg1_m77f90899d86bb88e)
            ? true
            : arg0_m77f90899d86bb88e.getUUID().equals(this.getPersistentAngerTarget());
      }
   }

   default void updatePersistentAnger(ServerLevel arg0_m0ef171302ff179fd, boolean arg1_m0ef171302ff179fd) {
      LivingEntity local3_1_m0ef171302ff179fd = this.getTarget();
      UUID local4_2_m0ef171302ff179fd = this.getPersistentAngerTarget();
      if ((local3_1_m0ef171302ff179fd == null || local3_1_m0ef171302ff179fd.isDeadOrDying())
         && local4_2_m0ef171302ff179fd != null
         && arg0_m0ef171302ff179fd.getEntity(local4_2_m0ef171302ff179fd) instanceof Mob) {
         this.stopBeingAngry();
      } else {
         if (local3_1_m0ef171302ff179fd != null && !Objects.equals(local4_2_m0ef171302ff179fd, local3_1_m0ef171302ff179fd.getUUID())) {
            this.setPersistentAngerTarget(local3_1_m0ef171302ff179fd.getUUID());
            this.startPersistentAngerTimer();
         }

         if (this.getRemainingPersistentAngerTime() > 0
            && (local3_1_m0ef171302ff179fd == null || local3_1_m0ef171302ff179fd.getType() != EntityType.PLAYER || !arg1_m0ef171302ff179fd)) {
            this.setRemainingPersistentAngerTime(this.getRemainingPersistentAngerTime() - 1);
            if (this.getRemainingPersistentAngerTime() == 0) {
               this.stopBeingAngry();
            }
         }
      }
   }

   default void readPersistentAngerSaveData(Level arg0_mf31efc4bb85e54cb, CompoundTag arg1_mf31efc4bb85e54cb) {
      this.setRemainingPersistentAngerTime(arg1_mf31efc4bb85e54cb.getInt("AngerTime"));
      if (arg0_mf31efc4bb85e54cb instanceof ServerLevel) {
         if (!arg1_mf31efc4bb85e54cb.hasUUID("AngryAt")) {
            this.setPersistentAngerTarget(null);
         } else {
            UUID local3_2_mf31efc4bb85e54cb = arg1_mf31efc4bb85e54cb.getUUID("AngryAt");
            this.setPersistentAngerTarget(local3_2_mf31efc4bb85e54cb);
            Entity local4_3_mf31efc4bb85e54cb = ((ServerLevel)arg0_mf31efc4bb85e54cb).getEntity(local3_2_mf31efc4bb85e54cb);
            if (local4_3_mf31efc4bb85e54cb != null) {
               if (local4_3_mf31efc4bb85e54cb instanceof Mob local5_4_mf31efc4bb85e54cb) {
                  this.setTarget(local5_4_mf31efc4bb85e54cb);
                  this.setLastHurtByMob(local5_4_mf31efc4bb85e54cb);
               }

               if (local4_3_mf31efc4bb85e54cb instanceof Player local5_6_mf31efc4bb85e54cb) {
                  this.setTarget(local5_6_mf31efc4bb85e54cb);
                  this.setLastHurtByPlayer(local5_6_mf31efc4bb85e54cb);
               }
            }
         }
      }
   }

   void setLastHurtByPlayer(@Nullable Player var1);

   void setTarget(@Nullable LivingEntity var1);

   default void addPersistentAngerSaveData(CompoundTag arg0_m7e17199bad693620) {
      arg0_m7e17199bad693620.putInt("AngerTime", this.getRemainingPersistentAngerTime());
      if (this.getPersistentAngerTarget() != null) {
         arg0_m7e17199bad693620.putUUID("AngryAt", this.getPersistentAngerTarget());
      }
   }

   default void forgetCurrentTargetAndRefreshUniversalAnger() {
      this.stopBeingAngry();
      this.startPersistentAngerTimer();
   }

   default boolean isAngryAtAllPlayers(ServerLevel arg0_mb650ac27890648a6) {
      return arg0_mb650ac27890648a6.getGameRules().getBoolean(GameRules.RULE_UNIVERSAL_ANGER) && this.isAngry() && this.getPersistentAngerTarget() == null;
   }

   default void stopBeingAngry() {
      this.setLastHurtByMob(null);
      this.setPersistentAngerTarget(null);
      this.setTarget(null);
      this.setRemainingPersistentAngerTime(0);
   }

   boolean canAttack(LivingEntity var1);

   void setPersistentAngerTarget(@Nullable UUID var1);

   @Nullable
   LivingEntity getTarget();

   void startPersistentAngerTimer();

   int getRemainingPersistentAngerTime();
}
