package net.minecraft.world.entity.projectile;

import com.google.common.base.MoreObjects;
import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public abstract class Projectile extends Entity implements TraceableEntity {
   @Nullable
   private UUID ownerUUID;
   @Nullable
   private Entity cachedOwner;
   private boolean leftOwner;
   private boolean hasBeenShot;
   @Nullable
   private Entity lastDeflectedBy;

   protected boolean canHitEntity(Entity arg0_m6bf3cbd5c6dbc811) {
      if (!arg0_m6bf3cbd5c6dbc811.canBeHitByProjectile()) {
         return false;
      }

      Entity local2_2_m6bf3cbd5c6dbc811 = this.getOwner();
      return local2_2_m6bf3cbd5c6dbc811 == null || this.leftOwner || !local2_2_m6bf3cbd5c6dbc811.isPassengerOfSameVehicle(arg0_m6bf3cbd5c6dbc811);
   }

   protected void setOwnerThroughUUID(UUID arg0_m6a7ca03800708b4e) {
      if (this.ownerUUID != arg0_m6a7ca03800708b4e) {
         this.ownerUUID = arg0_m6a7ca03800708b4e;
         this.cachedOwner = this.findOwner(arg0_m6a7ca03800708b4e);
      }
   }

   @Override
   public void tick() {
      if (!this.hasBeenShot) {
         this.gameEvent(GameEvent.PROJECTILE_SHOOT, this.getOwner());
         this.hasBeenShot = true;
      }

      if (!this.leftOwner) {
         this.leftOwner = this.checkLeftOwner();
      }

      super.tick();
   }

   @Nullable
   protected Entity findOwner(UUID arg0_m59fd12d3ccea7690) {
      return this.level() instanceof ServerLevel local2_1_m59fd12d3ccea7690 ? local2_1_m59fd12d3ccea7690.getEntity(arg0_m59fd12d3ccea7690) : null;
   }

   public void shootFromRotation(
      Entity arg0_mf4a7c76be4b8ea6f,
      float arg1_mf4a7c76be4b8ea6f,
      float arg2_mf4a7c76be4b8ea6f,
      float arg3_mf4a7c76be4b8ea6f,
      float arg4_mf4a7c76be4b8ea6f,
      float arg5_mf4a7c76be4b8ea6f
   ) {
      float local7_1_mf4a7c76be4b8ea6f = -Mth.sin(arg2_mf4a7c76be4b8ea6f * (float) (Math.PI / 180.0))
         * Mth.cos(arg1_mf4a7c76be4b8ea6f * (float) (Math.PI / 180.0));
      float local8_2_mf4a7c76be4b8ea6f = -Mth.sin((arg1_mf4a7c76be4b8ea6f + arg3_mf4a7c76be4b8ea6f) * (float) (Math.PI / 180.0));
      float local9_3_mf4a7c76be4b8ea6f = Mth.cos(arg2_mf4a7c76be4b8ea6f * (float) (Math.PI / 180.0))
         * Mth.cos(arg1_mf4a7c76be4b8ea6f * (float) (Math.PI / 180.0));
      this.shoot(local7_1_mf4a7c76be4b8ea6f, local8_2_mf4a7c76be4b8ea6f, local9_3_mf4a7c76be4b8ea6f, arg4_mf4a7c76be4b8ea6f, arg5_mf4a7c76be4b8ea6f);
      Vec3 local10_4_mf4a7c76be4b8ea6f = arg0_mf4a7c76be4b8ea6f.getKnownMovement();
      this.setDeltaMovement(
         this.getDeltaMovement()
            .add(local10_4_mf4a7c76be4b8ea6f.x, arg0_mf4a7c76be4b8ea6f.onGround() ? 0.0 : local10_4_mf4a7c76be4b8ea6f.y, local10_4_mf4a7c76be4b8ea6f.z)
      );
   }

   protected void onDeflection(@Nullable Entity arg0_m2afc393b51fa8e8e, boolean arg1_m2afc393b51fa8e8e) {
   }

   protected static float lerpRotation(float arg0_m94079449bfad5472, float arg1_m94079449bfad5472) {
      while (arg1_m94079449bfad5472 - arg0_m94079449bfad5472 < -180.0F) {
         arg0_m94079449bfad5472 -= 360.0F;
      }

      while (arg1_m94079449bfad5472 - arg0_m94079449bfad5472 >= 180.0F) {
         arg0_m94079449bfad5472 += 360.0F;
      }

      return Mth.lerp(0.2F, arg0_m94079449bfad5472, arg1_m94079449bfad5472);
   }

   @Override
   public void recreateFromPacket(ClientboundAddEntityPacket arg0_mc8bb5efbabc8fab2) {
      super.recreateFromPacket(arg0_mc8bb5efbabc8fab2);
      Vec3 local2_1_mc8bb5efbabc8fab2 = new Vec3(arg0_mc8bb5efbabc8fab2.getXa(), arg0_mc8bb5efbabc8fab2.getYa(), arg0_mc8bb5efbabc8fab2.getZa());
      this.setDeltaMovement(local2_1_mc8bb5efbabc8fab2);
      Entity local3_2_mc8bb5efbabc8fab2 = this.level().getEntity(arg0_mc8bb5efbabc8fab2.getData());
      if (local3_2_mc8bb5efbabc8fab2 != null) {
         this.setOwner(local3_2_mc8bb5efbabc8fab2);
      }
   }

   protected void onHitEntity(EntityHitResult arg0_m7dff760a3b462441) {
   }

   protected boolean shouldBounceOnWorldBorder() {
      return false;
   }

   @Override
   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity arg0_mc297820903518438) {
      Entity local2_1_mc297820903518438 = this.getOwner();
      return new ClientboundAddEntityPacket(this, arg0_mc297820903518438, local2_1_mc297820903518438 == null ? 0 : local2_1_mc297820903518438.getId());
   }

   public boolean mayBreak(ServerLevel arg0_me5045fd33432626d) {
      return this.getType().is(EntityTypeTags.IMPACT_PROJECTILES) && arg0_me5045fd33432626d.getGameRules().getBoolean(GameRules.RULE_PROJECTILESCANBREAKBLOCKS);
   }

   protected boolean ownedBy(Entity arg0_m94c68ed2363e1c2b) {
      return arg0_m94c68ed2363e1c2b.getUUID().equals(this.ownerUUID);
   }

   public boolean deflect(
      ProjectileDeflection arg0_mae0fb25bcb552471,
      @Nullable Entity arg1_mae0fb25bcb552471,
      @Nullable Entity arg2_mae0fb25bcb552471,
      boolean arg3_mae0fb25bcb552471
   ) {
      arg0_mae0fb25bcb552471.deflect(this, arg1_mae0fb25bcb552471, this.random);
      if (!this.level().isClientSide) {
         this.setOwner(arg2_mae0fb25bcb552471);
         this.onDeflection(arg1_mae0fb25bcb552471, arg3_mae0fb25bcb552471);
      }

      return true;
   }

   public static <T extends Projectile> T spawnProjectileUsingShoot(
      Projectile.ProjectileFactory<T> arg0_mccdd4b802efed652,
      ServerLevel arg1_mccdd4b802efed652,
      ItemStack arg2_mccdd4b802efed652,
      LivingEntity arg3_mccdd4b802efed652,
      double arg4_mccdd4b802efed652,
      double arg5_mccdd4b802efed652,
      double arg6_mccdd4b802efed652,
      float arg7_mccdd4b802efed652,
      float arg8_mccdd4b802efed652
   ) {
      return spawnProjectile(
         arg0_mccdd4b802efed652.create(arg1_mccdd4b802efed652, arg3_mccdd4b802efed652, arg2_mccdd4b802efed652),
         arg1_mccdd4b802efed652,
         arg2_mccdd4b802efed652,
         arg5_m1a578ca1720f529b -> arg5_m1a578ca1720f529b.shoot(
            arg4_mccdd4b802efed652, arg5_mccdd4b802efed652, arg6_mccdd4b802efed652, arg7_mccdd4b802efed652, arg8_mccdd4b802efed652
         )
      );
   }

   protected void onHitBlock(BlockHitResult arg0_m564095000e699499) {
      BlockState local2_1_m564095000e699499 = this.level().getBlockState(arg0_m564095000e699499.getBlockPos());
      local2_1_m564095000e699499.onProjectileHit(this.level(), local2_1_m564095000e699499, arg0_m564095000e699499, this);
   }

   @Override
   public int getDimensionChangingDelay() {
      return 2;
   }

   Projectile(EntityType<? extends Projectile> arg0_m66f7b04d2c9827f9, Level arg1_m66f7b04d2c9827f9) {
      super(arg0_m66f7b04d2c9827f9, arg1_m66f7b04d2c9827f9);
   }

   public DoubleDoubleImmutablePair calculateHorizontalHurtKnockbackDirection(LivingEntity arg0_m635d04baa07da003, DamageSource arg1_m635d04baa07da003) {
      double local3_1_m635d04baa07da003 = this.getDeltaMovement().x;
      double local5_2_m635d04baa07da003 = this.getDeltaMovement().z;
      return DoubleDoubleImmutablePair.of(local3_1_m635d04baa07da003, local5_2_m635d04baa07da003);
   }

   @Nullable
   @Override
   public Entity getOwner() {
      if (this.cachedOwner != null && !this.cachedOwner.isRemoved()) {
         return this.cachedOwner;
      } else if (this.ownerUUID != null) {
         this.cachedOwner = this.findOwner(this.ownerUUID);
         return this.cachedOwner;
      } else {
         return null;
      }
   }

   @Override
   public float getPickRadius() {
      return this.isPickable() ? 1.0F : 0.0F;
   }

   private boolean checkLeftOwner() {
      Entity local1_1_m2af2823199d6fd82 = this.getOwner();
      if (local1_1_m2af2823199d6fd82 != null) {
         AABB local2_2_m2af2823199d6fd82 = this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0);
         return local1_1_m2af2823199d6fd82.getRootVehicle()
            .getSelfAndPassengers()
            .filter(EntitySelector.CAN_BE_PICKED)
            .noneMatch(arg1_m63aff065aeeba0eb -> local2_2_m2af2823199d6fd82.intersects(arg1_m63aff065aeeba0eb.getBoundingBox()));
      } else {
         return true;
      }
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_mdecc70f7b7ba3908) {
      if (this.ownerUUID != null) {
         arg0_mdecc70f7b7ba3908.putUUID("Owner", this.ownerUUID);
      }

      if (this.leftOwner) {
         arg0_mdecc70f7b7ba3908.putBoolean("LeftOwner", true);
      }

      arg0_mdecc70f7b7ba3908.putBoolean("HasBeenShot", this.hasBeenShot);
   }

   public static <T extends Projectile> T spawnProjectile(
      T arg0_m7c6f9d8107859372, ServerLevel arg1_m7c6f9d8107859372, ItemStack arg2_m7c6f9d8107859372, Consumer<T> arg3_m7c6f9d8107859372
   ) {
      arg3_m7c6f9d8107859372.accept(arg0_m7c6f9d8107859372);
      arg1_m7c6f9d8107859372.addFreshEntity(arg0_m7c6f9d8107859372);
      arg0_m7c6f9d8107859372.applyOnProjectileSpawned(arg1_m7c6f9d8107859372, arg2_m7c6f9d8107859372);
      return arg0_m7c6f9d8107859372;
   }

   public Vec3 getMovementToShoot(
      double arg0_m7cabc5fe0f82a1c7, double arg1_m7cabc5fe0f82a1c7, double arg2_m7cabc5fe0f82a1c7, float arg3_m7cabc5fe0f82a1c7, float arg4_m7cabc5fe0f82a1c7
   ) {
      return new Vec3(arg0_m7cabc5fe0f82a1c7, arg1_m7cabc5fe0f82a1c7, arg2_m7cabc5fe0f82a1c7)
         .normalize()
         .add(
            this.random.triangle(0.0, 0.0172275 * arg4_m7cabc5fe0f82a1c7),
            this.random.triangle(0.0, 0.0172275 * arg4_m7cabc5fe0f82a1c7),
            this.random.triangle(0.0, 0.0172275 * arg4_m7cabc5fe0f82a1c7)
         )
         .scale(arg3_m7cabc5fe0f82a1c7);
   }

   protected void onHit(HitResult arg0_m804c7eeabb74859c) {
      HitResult.Type local2_1_m804c7eeabb74859c = arg0_m804c7eeabb74859c.getType();
      if (local2_1_m804c7eeabb74859c == HitResult.Type.ENTITY) {
         EntityHitResult local3_2_m804c7eeabb74859c = (EntityHitResult)arg0_m804c7eeabb74859c;
         Entity local4_3_m804c7eeabb74859c = local3_2_m804c7eeabb74859c.getEntity();
         if (local4_3_m804c7eeabb74859c.getType().is(EntityTypeTags.REDIRECTABLE_PROJECTILE)
            && local4_3_m804c7eeabb74859c instanceof Projectile local5_4_m804c7eeabb74859c) {
            local5_4_m804c7eeabb74859c.deflect(ProjectileDeflection.AIM_DEFLECT, this.getOwner(), this.getOwner(), true);
         }

         this.onHitEntity(local3_2_m804c7eeabb74859c);
         this.level().gameEvent(GameEvent.PROJECTILE_LAND, arg0_m804c7eeabb74859c.getLocation(), GameEvent.Context.of(this, null));
      } else if (local2_1_m804c7eeabb74859c == HitResult.Type.BLOCK) {
         BlockHitResult local3_8_m804c7eeabb74859c = (BlockHitResult)arg0_m804c7eeabb74859c;
         this.onHitBlock(local3_8_m804c7eeabb74859c);
         BlockPos local4_9_m804c7eeabb74859c = local3_8_m804c7eeabb74859c.getBlockPos();
         this.level()
            .gameEvent(
               GameEvent.PROJECTILE_LAND, local4_9_m804c7eeabb74859c, GameEvent.Context.of(this, this.level().getBlockState(local4_9_m804c7eeabb74859c))
            );
      }
   }

   protected void updateRotation() {
      Vec3 local1_1_m1596877c8b5d0d60 = this.getDeltaMovement();
      double local2_2_m1596877c8b5d0d60 = local1_1_m1596877c8b5d0d60.horizontalDistance();
      this.setXRot(lerpRotation(this.xRotO, (float)(Mth.atan2(local1_1_m1596877c8b5d0d60.y, local2_2_m1596877c8b5d0d60) * 180.0 / (float) Math.PI)));
      this.setYRot(lerpRotation(this.yRotO, (float)(Mth.atan2(local1_1_m1596877c8b5d0d60.x, local1_1_m1596877c8b5d0d60.z) * 180.0 / (float) Math.PI)));
   }

   @Override
   public boolean isPickable() {
      return this.getType().is(EntityTypeTags.REDIRECTABLE_PROJECTILE);
   }

   public void shoot(
      double arg0_m2911d29351783f7d, double arg1_m2911d29351783f7d, double arg2_m2911d29351783f7d, float arg3_m2911d29351783f7d, float arg4_m2911d29351783f7d
   ) {
      Vec3 local9_1_m2911d29351783f7d = this.getMovementToShoot(
         arg0_m2911d29351783f7d, arg1_m2911d29351783f7d, arg2_m2911d29351783f7d, arg3_m2911d29351783f7d, arg4_m2911d29351783f7d
      );
      this.setDeltaMovement(local9_1_m2911d29351783f7d);
      this.hasImpulse = true;
      double local10_2_m2911d29351783f7d = local9_1_m2911d29351783f7d.horizontalDistance();
      this.setYRot((float)(Mth.atan2(local9_1_m2911d29351783f7d.x, local9_1_m2911d29351783f7d.z) * 180.0 / (float) Math.PI));
      this.setXRot((float)(Mth.atan2(local9_1_m2911d29351783f7d.y, local10_2_m2911d29351783f7d) * 180.0 / (float) Math.PI));
      this.yRotO = this.getYRot();
      this.xRotO = this.getXRot();
   }

   @Override
   public boolean mayInteract(ServerLevel arg0_me577e223b232907f, BlockPos arg1_me577e223b232907f) {
      Entity local3_1_me577e223b232907f = this.getOwner();
      return local3_1_me577e223b232907f instanceof Player
         ? local3_1_me577e223b232907f.mayInteract(arg0_me577e223b232907f, arg1_me577e223b232907f)
         : local3_1_me577e223b232907f == null || arg0_me577e223b232907f.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
   }

   public Entity getEffectSource() {
      return MoreObjects.firstNonNull(this.getOwner(), this);
   }

   public static <T extends Projectile> T spawnProjectileFromRotation(
      Projectile.ProjectileFactory<T> arg0_m6112b84e6aec6e7e,
      ServerLevel arg1_m6112b84e6aec6e7e,
      ItemStack arg2_m6112b84e6aec6e7e,
      LivingEntity arg3_m6112b84e6aec6e7e,
      float arg4_m6112b84e6aec6e7e,
      float arg5_m6112b84e6aec6e7e,
      float arg6_m6112b84e6aec6e7e
   ) {
      return spawnProjectile(
         arg0_m6112b84e6aec6e7e.create(arg1_m6112b84e6aec6e7e, arg3_m6112b84e6aec6e7e, arg2_m6112b84e6aec6e7e),
         arg1_m6112b84e6aec6e7e,
         arg2_m6112b84e6aec6e7e,
         arg4_m5e8d95c4fd6bb6b0 -> arg4_m5e8d95c4fd6bb6b0.shootFromRotation(
            arg3_m6112b84e6aec6e7e,
            arg3_m6112b84e6aec6e7e.getXRot(),
            arg3_m6112b84e6aec6e7e.getYRot(),
            arg4_m6112b84e6aec6e7e,
            arg5_m6112b84e6aec6e7e,
            arg6_m6112b84e6aec6e7e
         )
      );
   }

   @Override
   public boolean hurtServer(ServerLevel arg0_medb1c47bfb6b7153, DamageSource arg1_medb1c47bfb6b7153, float arg2_medb1c47bfb6b7153) {
      if (!this.isInvulnerableToBase(arg1_medb1c47bfb6b7153)) {
         this.markHurt();
      }

      return false;
   }

   public static <T extends Projectile> T spawnProjectile(T arg0_m3bf70e35092e9b87, ServerLevel arg1_m3bf70e35092e9b87, ItemStack arg2_m3bf70e35092e9b87) {
      return spawnProjectile(arg0_m3bf70e35092e9b87, arg1_m3bf70e35092e9b87, arg2_m3bf70e35092e9b87, arg0_m3f3d7a6b93d1b7a4 -> {});
   }

   @Override
   public void restoreFrom(Entity arg0_m48472f44af0ea341) {
      super.restoreFrom(arg0_m48472f44af0ea341);
      if (arg0_m48472f44af0ea341 instanceof Projectile local2_1_m48472f44af0ea341) {
         this.ownerUUID = local2_1_m48472f44af0ea341.ownerUUID;
         this.cachedOwner = local2_1_m48472f44af0ea341.cachedOwner;
      }
   }

   public static <T extends Projectile> T spawnProjectileUsingShoot(
      T arg0_m2d3e9651077fd75e,
      ServerLevel arg1_m2d3e9651077fd75e,
      ItemStack arg2_m2d3e9651077fd75e,
      double arg3_m2d3e9651077fd75e,
      double arg4_m2d3e9651077fd75e,
      double arg5_m2d3e9651077fd75e,
      float arg6_m2d3e9651077fd75e,
      float arg7_m2d3e9651077fd75e
   ) {
      return spawnProjectile(
         arg0_m2d3e9651077fd75e,
         arg1_m2d3e9651077fd75e,
         arg2_m2d3e9651077fd75e,
         arg6_m8ad6573d7ff50564 -> arg0_m2d3e9651077fd75e.shoot(
            arg3_m2d3e9651077fd75e, arg4_m2d3e9651077fd75e, arg5_m2d3e9651077fd75e, arg6_m2d3e9651077fd75e, arg7_m2d3e9651077fd75e
         )
      );
   }

   public void applyOnProjectileSpawned(ServerLevel arg0_m95b05730dc48c47d, ItemStack arg1_m95b05730dc48c47d) {
      EnchantmentHelper.onProjectileSpawned(arg0_m95b05730dc48c47d, arg1_m95b05730dc48c47d, this, arg0_ma5640c6466662506 -> {});
      if (this instanceof AbstractArrow local3_1_m95b05730dc48c47d) {
         ItemStack local4_2_m95b05730dc48c47d = local3_1_m95b05730dc48c47d.getWeaponItem();
         if (local4_2_m95b05730dc48c47d != null
            && !local4_2_m95b05730dc48c47d.isEmpty()
            && !arg1_m95b05730dc48c47d.getItem().equals(local4_2_m95b05730dc48c47d.getItem())) {
            EnchantmentHelper.onProjectileSpawned(arg0_m95b05730dc48c47d, local4_2_m95b05730dc48c47d, this, local3_1_m95b05730dc48c47d::onItemBreak);
         }
      }
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_ma369e196fa95cd42) {
      if (arg0_ma369e196fa95cd42.hasUUID("Owner")) {
         this.setOwnerThroughUUID(arg0_ma369e196fa95cd42.getUUID("Owner"));
      }

      this.leftOwner = arg0_ma369e196fa95cd42.getBoolean("LeftOwner");
      this.hasBeenShot = arg0_ma369e196fa95cd42.getBoolean("HasBeenShot");
   }

   protected ProjectileDeflection hitTargetOrDeflectSelf(HitResult arg0_m6e0782c95b812a06) {
      if (arg0_m6e0782c95b812a06.getType() == HitResult.Type.ENTITY) {
         EntityHitResult local3_1_m6e0782c95b812a06 = (EntityHitResult)arg0_m6e0782c95b812a06;
         Entity local4_2_m6e0782c95b812a06 = local3_1_m6e0782c95b812a06.getEntity();
         ProjectileDeflection local5_3_m6e0782c95b812a06 = local4_2_m6e0782c95b812a06.deflection(this);
         if (local5_3_m6e0782c95b812a06 != ProjectileDeflection.NONE) {
            if (local4_2_m6e0782c95b812a06 != this.lastDeflectedBy
               && this.deflect(local5_3_m6e0782c95b812a06, local4_2_m6e0782c95b812a06, this.getOwner(), false)) {
               this.lastDeflectedBy = local4_2_m6e0782c95b812a06;
            }

            return local5_3_m6e0782c95b812a06;
         }
      } else if (this.shouldBounceOnWorldBorder()
         && arg0_m6e0782c95b812a06 instanceof BlockHitResult local2_7_m6e0782c95b812a06
         && local2_7_m6e0782c95b812a06.isWorldBorderHit()) {
         ProjectileDeflection local3_8_m6e0782c95b812a06 = ProjectileDeflection.REVERSE;
         if (this.deflect(local3_8_m6e0782c95b812a06, null, this.getOwner(), false)) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.2));
            return local3_8_m6e0782c95b812a06;
         }
      }

      this.onHit(arg0_m6e0782c95b812a06);
      return ProjectileDeflection.NONE;
   }

   protected void onItemBreak(Item arg0_m6619c9bc4736c8d0) {
   }

   public void setOwner(@Nullable Entity arg0_m8b0747a439c5142d) {
      if (arg0_m8b0747a439c5142d != null) {
         this.ownerUUID = arg0_m8b0747a439c5142d.getUUID();
         this.cachedOwner = arg0_m8b0747a439c5142d;
      }
   }

   @FunctionalInterface
   public interface ProjectileFactory<T extends Projectile> {
      T create(ServerLevel var1, LivingEntity var2, ItemStack var3);
   }
}
