package net.minecraft.world.entity.vehicle;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

public abstract class VehicleEntity extends Entity {
   protected static final EntityDataAccessor<Integer> DATA_ID_HURT = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
   protected static final EntityDataAccessor<Integer> DATA_ID_HURTDIR = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
   protected static final EntityDataAccessor<Float> DATA_ID_DAMAGE = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);

   public VehicleEntity(EntityType<?> arg0_m99649c03bde66d0b, Level arg1_m99649c03bde66d0b) {
      super(arg0_m99649c03bde66d0b, arg1_m99649c03bde66d0b);
   }

   @Override
   public int getDimensionChangingDelay() {
      return 10;
   }

   public void setHurtDir(int arg0_m63dc34f874385deb) {
      this.entityData.set(DATA_ID_HURTDIR, arg0_m63dc34f874385deb);
   }

   @Override
   public boolean ignoreExplosion(Explosion arg0_m95937fcc93bf54ca) {
      return arg0_m95937fcc93bf54ca.getIndirectSourceEntity() instanceof Mob
         && !arg0_m95937fcc93bf54ca.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
   }

   public void setDamage(float arg0_m9fff3f8b40598a6c) {
      this.entityData.set(DATA_ID_DAMAGE, arg0_m9fff3f8b40598a6c);
   }

   @Override
   public boolean hurtClient(DamageSource arg0_mad81907479256c51) {
      return true;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m22c0a60b1fe2a92e) {
      arg0_m22c0a60b1fe2a92e.define(DATA_ID_HURT, 0);
      arg0_m22c0a60b1fe2a92e.define(DATA_ID_HURTDIR, 1);
      arg0_m22c0a60b1fe2a92e.define(DATA_ID_DAMAGE, 0.0F);
   }

   protected void destroy(ServerLevel arg0_m8f8b3ca91700fb47, DamageSource arg1_m8f8b3ca91700fb47) {
      this.destroy(arg0_m8f8b3ca91700fb47, this.getDropItem());
   }

   public void setHurtTime(int arg0_m7b1478de78508734) {
      this.entityData.set(DATA_ID_HURT, arg0_m7b1478de78508734);
   }

   public int getHurtTime() {
      return this.entityData.get(DATA_ID_HURT);
   }

   public int getHurtDir() {
      return this.entityData.get(DATA_ID_HURTDIR);
   }

   public float getDamage() {
      return this.entityData.get(DATA_ID_DAMAGE);
   }

   public void destroy(ServerLevel arg0_m0e35d4dfe2a4953c, Item arg1_m0e35d4dfe2a4953c) {
      this.kill(arg0_m0e35d4dfe2a4953c);
      if (arg0_m0e35d4dfe2a4953c.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
         ItemStack local3_1_m0e35d4dfe2a4953c = new ItemStack(arg1_m0e35d4dfe2a4953c);
         local3_1_m0e35d4dfe2a4953c.set(DataComponents.CUSTOM_NAME, this.getCustomName());
         this.spawnAtLocation(arg0_m0e35d4dfe2a4953c, local3_1_m0e35d4dfe2a4953c);
      }
   }

   protected abstract Item getDropItem();

   boolean shouldSourceDestroy(DamageSource arg0_m281ca86702c9243a) {
      return false;
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_m944069deaf7a114b, DamageSource arg1_m944069deaf7a114b, float arg2_m944069deaf7a114b) {
      if (this.isRemoved()) {
         return true;
      }

      if (this.isInvulnerableToBase(arg1_m944069deaf7a114b)) {
         return false;
      }

      this.setHurtDir(-this.getHurtDir());
      this.setHurtTime(10);
      this.markHurt();
      this.setDamage(this.getDamage() + arg2_m944069deaf7a114b * 10.0F);
      this.gameEvent(GameEvent.ENTITY_DAMAGE, arg1_m944069deaf7a114b.getEntity());
      boolean local4_4_m944069deaf7a114b;
      if (arg1_m944069deaf7a114b.getEntity() instanceof Player local5_3_m944069deaf7a114b && local5_3_m944069deaf7a114b.getAbilities().instabuild) {
         local4_4_m944069deaf7a114b = true;
      } else {
         local4_4_m944069deaf7a114b = false;
      }

      boolean local5_7_m944069deaf7a114b = local4_4_m944069deaf7a114b;
      if ((local5_7_m944069deaf7a114b || !(this.getDamage() > 40.0F)) && !this.shouldSourceDestroy(arg1_m944069deaf7a114b)) {
         if (local5_7_m944069deaf7a114b) {
            this.discard();
         }
      } else {
         this.destroy(arg0_m944069deaf7a114b, arg1_m944069deaf7a114b);
      }

      return true;
   }
}
