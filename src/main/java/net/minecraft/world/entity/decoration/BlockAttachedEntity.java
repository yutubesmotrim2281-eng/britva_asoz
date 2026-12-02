package net.minecraft.world.entity.decoration;

import com.mojang.logging.LogUtils;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public abstract class BlockAttachedEntity extends Entity {
   private static final Logger LOGGER = LogUtils.getLogger();
   private int checkInterval;
   protected BlockPos pos;

   protected BlockAttachedEntity(
      EntityType<? extends BlockAttachedEntity> arg0_m7c989a6d42fe0a7f, Level arg1_m7c989a6d42fe0a7f, BlockPos arg2_m7c989a6d42fe0a7f
   ) {
      this(arg0_m7c989a6d42fe0a7f, arg1_m7c989a6d42fe0a7f);
      this.pos = arg2_m7c989a6d42fe0a7f;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag arg0_m6fb921f03796daa8) {
      BlockPos local2_1_m6fb921f03796daa8 = this.getPos();
      arg0_m6fb921f03796daa8.putInt("TileX", local2_1_m6fb921f03796daa8.getX());
      arg0_m6fb921f03796daa8.putInt("TileY", local2_1_m6fb921f03796daa8.getY());
      arg0_m6fb921f03796daa8.putInt("TileZ", local2_1_m6fb921f03796daa8.getZ());
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_me1c6fff9d01168de, DamageSource arg1_me1c6fff9d01168de, float arg2_me1c6fff9d01168de) {
      if (this.isInvulnerableToBase(arg1_me1c6fff9d01168de)) {
         return false;
      }

      if (!arg0_me1c6fff9d01168de.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) && arg1_me1c6fff9d01168de.getEntity() instanceof Mob) {
         return false;
      }

      if (!this.isRemoved()) {
         this.kill(arg0_me1c6fff9d01168de);
         this.markHurt();
         this.dropItem(arg0_me1c6fff9d01168de, arg1_me1c6fff9d01168de.getEntity());
      }

      return true;
   }

   @Override
   public void thunderHit(ServerLevel arg0_meb46087cc6d61ffb, LightningBolt arg1_meb46087cc6d61ffb) {
   }

   @Override
   protected boolean repositionEntityAfterLoad() {
      return false;
   }

   @Override
   public boolean skipAttackInteraction(Entity arg0_m52610b33b9f71980) {
      if (arg0_m52610b33b9f71980 instanceof Player local2_1_m52610b33b9f71980) {
         return !this.level().mayInteract(local2_1_m52610b33b9f71980, this.pos)
            ? true
            : this.hurtOrSimulate(this.damageSources().playerAttack(local2_1_m52610b33b9f71980), 0.0F);
      } else {
         return false;
      }
   }

   public abstract void dropItem(ServerLevel var1, @Nullable Entity var2);

   @Override
   public boolean isPickable() {
      return true;
   }

   protected BlockAttachedEntity(EntityType<? extends BlockAttachedEntity> arg0_m416158bedc88e8b4, Level arg1_m416158bedc88e8b4) {
      super(arg0_m416158bedc88e8b4, arg1_m416158bedc88e8b4);
   }

   @Override
   public void tick() {
      if (this.level() instanceof ServerLevel local1_1_mb241cafa761b9b69) {
         this.checkBelowWorld();
         if (this.checkInterval++ == 100) {
            this.checkInterval = 0;
            if (!this.isRemoved() && !this.survives()) {
               this.discard();
               this.dropItem(local1_1_mb241cafa761b9b69, null);
            }
         }
      }
   }

   @Override
   public void push(double arg0_m62dc6e8110e9a197, double arg1_m62dc6e8110e9a197, double arg2_m62dc6e8110e9a197) {
      if (this.level() instanceof ServerLevel local7_1_m62dc6e8110e9a197
         && !this.isRemoved()
         && arg0_m62dc6e8110e9a197 * arg0_m62dc6e8110e9a197 + arg1_m62dc6e8110e9a197 * arg1_m62dc6e8110e9a197 + arg2_m62dc6e8110e9a197 * arg2_m62dc6e8110e9a197
            > 0.0) {
         this.kill(local7_1_m62dc6e8110e9a197);
         this.dropItem(local7_1_m62dc6e8110e9a197, null);
      }
   }

   public abstract boolean survives();

   protected abstract void recalculateBoundingBox();

   @Override
   public boolean hurtClient(DamageSource arg0_mc46448a331e8a9b4) {
      return !this.isInvulnerableToBase(arg0_mc46448a331e8a9b4);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag arg0_maddd897002cd33e9) {
      BlockPos local2_1_maddd897002cd33e9 = new BlockPos(
         arg0_maddd897002cd33e9.getInt("TileX"), arg0_maddd897002cd33e9.getInt("TileY"), arg0_maddd897002cd33e9.getInt("TileZ")
      );
      if (!local2_1_maddd897002cd33e9.closerThan(this.blockPosition(), 16.0)) {
         LOGGER.error("Block-attached entity at invalid position: {}", local2_1_maddd897002cd33e9);
      } else {
         this.pos = local2_1_maddd897002cd33e9;
      }
   }

   @Override
   public void move(MoverType arg0_m86d91179df440ad4, Vec3 arg1_m86d91179df440ad4) {
      if (this.level() instanceof ServerLevel local3_1_m86d91179df440ad4 && !this.isRemoved() && arg1_m86d91179df440ad4.lengthSqr() > 0.0) {
         this.kill(local3_1_m86d91179df440ad4);
         this.dropItem(local3_1_m86d91179df440ad4, null);
      }
   }

   @Override
   public void refreshDimensions() {
   }

   public BlockPos getPos() {
      return this.pos;
   }

   @Override
   public boolean ignoreExplosion(Explosion arg0_mb77f03bcffb4cbb6) {
      return arg0_mb77f03bcffb4cbb6.shouldAffectBlocklikeEntities() ? super.ignoreExplosion(arg0_mb77f03bcffb4cbb6) : true;
   }

   @Override
   public void setPos(double arg0_mb64fde29a2647298, double arg1_mb64fde29a2647298, double arg2_mb64fde29a2647298) {
      this.pos = BlockPos.containing(arg0_mb64fde29a2647298, arg1_mb64fde29a2647298, arg2_mb64fde29a2647298);
      this.recalculateBoundingBox();
      this.hasImpulse = true;
   }
}
