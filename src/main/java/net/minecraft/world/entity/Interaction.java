package net.minecraft.world.entity;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class Interaction extends Entity implements Attackable, Targeting {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final EntityDataAccessor<Float> DATA_WIDTH_ID = SynchedEntityData.defineId(Interaction.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_HEIGHT_ID = SynchedEntityData.defineId(Interaction.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> DATA_RESPONSE_ID = SynchedEntityData.defineId(Interaction.class, EntityDataSerializers.BOOLEAN);
   private static final String TAG_WIDTH = "width";
   private static final String TAG_HEIGHT = "height";
   private static final String TAG_ATTACK = "attack";
   private static final String TAG_INTERACTION = "interaction";
   private static final String TAG_RESPONSE = "response";
   @Nullable
   private Interaction.PlayerAction attack;
   @Nullable
   private Interaction.PlayerAction interaction;

   @Override
   protected AABB makeBoundingBox(Vec3 arg0_mf3ec76b5209b6c2c) {
      return this.getDimensions().makeBoundingBox(arg0_mf3ec76b5209b6c2c);
   }

   @Override
   public boolean canBeHitByProjectile() {
      return false;
   }

   @Override
   public InteractionResult interact(Player arg0_m3a072727295b8625, InteractionHand arg1_m3a072727295b8625) {
      if (this.level().isClientSide) {
         return this.getResponse() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
      }

      this.interaction = new Interaction.PlayerAction(arg0_m3a072727295b8625.getUUID(), this.level().getGameTime());
      return InteractionResult.CONSUME;
   }

   @Override
   public void tick() {
   }

   @Override
   public boolean isIgnoringBlockTriggers() {
      return true;
   }

   private float getHeight() {
      return this.entityData.get(DATA_HEIGHT_ID);
   }

   @Override
   public final boolean hurtServer(ServerLevel arg0_m4824f8928444c02c, DamageSource arg1_m4824f8928444c02c, float arg2_m4824f8928444c02c) {
      return false;
   }

   @Override
   public PushReaction getPistonPushReaction() {
      return PushReaction.IGNORE;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_m6b92f605b0e40dca) {
      arg0_m6b92f605b0e40dca.define(DATA_WIDTH_ID, 1.0F);
      arg0_m6b92f605b0e40dca.define(DATA_HEIGHT_ID, 1.0F);
      arg0_m6b92f605b0e40dca.define(DATA_RESPONSE_ID, false);
   }

   @Nullable
   @Override
   public LivingEntity getLastAttacker() {
      return this.attack != null ? this.level().getPlayerByUUID(this.attack.player()) : null;
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_mf46a3d19befa685c) {
      arg0_mf46a3d19befa685c.putFloat("width", this.getWidth());
      arg0_mf46a3d19befa685c.putFloat("height", this.getHeight());
      if (this.attack != null) {
         Interaction.PlayerAction.CODEC
            .encodeStart(NbtOps.INSTANCE, this.attack)
            .ifSuccess(arg1_m8ec97673d84276f0 -> arg0_mf46a3d19befa685c.put("attack", arg1_m8ec97673d84276f0));
      }

      if (this.interaction != null) {
         Interaction.PlayerAction.CODEC
            .encodeStart(NbtOps.INSTANCE, this.interaction)
            .ifSuccess(arg1_md43750d6000f83d8 -> arg0_mf46a3d19befa685c.put("interaction", arg1_md43750d6000f83d8));
      }

      arg0_mf46a3d19befa685c.putBoolean("response", this.getResponse());
   }

   private float getWidth() {
      return this.entityData.get(DATA_WIDTH_ID);
   }

   private EntityDimensions getDimensions() {
      return EntityDimensions.scalable(this.getWidth(), this.getHeight());
   }

   private void setWidth(float arg0_m0fe761e86d13bdba) {
      this.entityData.set(DATA_WIDTH_ID, arg0_m0fe761e86d13bdba);
   }

   @Override
   public boolean isPickable() {
      return true;
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_mc630bdee99ae5485) {
      if (arg0_mc630bdee99ae5485.contains("width", 99)) {
         this.setWidth(arg0_mc630bdee99ae5485.getFloat("width"));
      }

      if (arg0_mc630bdee99ae5485.contains("height", 99)) {
         this.setHeight(arg0_mc630bdee99ae5485.getFloat("height"));
      }

      if (arg0_mc630bdee99ae5485.contains("attack")) {
         Interaction.PlayerAction.CODEC
            .decode(NbtOps.INSTANCE, arg0_mc630bdee99ae5485.get("attack"))
            .resultOrPartial(Util.prefix("Interaction entity", LOGGER::error))
            .ifPresent(arg0_m1de06b099ab056cb -> this.attack = arg0_m1de06b099ab056cb.getFirst());
      } else {
         this.attack = null;
      }

      if (arg0_mc630bdee99ae5485.contains("interaction")) {
         Interaction.PlayerAction.CODEC
            .decode(NbtOps.INSTANCE, arg0_mc630bdee99ae5485.get("interaction"))
            .resultOrPartial(Util.prefix("Interaction entity", LOGGER::error))
            .ifPresent(arg0_mb0c68f3ff40f233f -> this.interaction = arg0_mb0c68f3ff40f233f.getFirst());
      } else {
         this.interaction = null;
      }

      this.setResponse(arg0_mc630bdee99ae5485.getBoolean("response"));
      this.setBoundingBox(this.makeBoundingBox());
   }

   private void setHeight(float arg0_m5f218fdaa6f45734) {
      this.entityData.set(DATA_HEIGHT_ID, arg0_m5f218fdaa6f45734);
   }

   private boolean getResponse() {
      return this.entityData.get(DATA_RESPONSE_ID);
   }

   @Override
   public boolean skipAttackInteraction(Entity arg0_md87c3cbd94a688f0) {
      if (arg0_md87c3cbd94a688f0 instanceof Player local2_1_md87c3cbd94a688f0) {
         this.attack = new Interaction.PlayerAction(local2_1_md87c3cbd94a688f0.getUUID(), this.level().getGameTime());
         if (local2_1_md87c3cbd94a688f0 instanceof ServerPlayer local3_2_md87c3cbd94a688f0) {
            CriteriaTriggers.PLAYER_HURT_ENTITY
               .trigger(local3_2_md87c3cbd94a688f0, this, local2_1_md87c3cbd94a688f0.damageSources().generic(), 1.0F, 1.0F, false);
         }

         return !this.getResponse();
      } else {
         return false;
      }
   }

   public Interaction(EntityType<?> arg0_m93795334bc0d74fd, Level arg1_m93795334bc0d74fd) {
      super(arg0_m93795334bc0d74fd, arg1_m93795334bc0d74fd);
      this.noPhysics = true;
   }

   @Override
   public EntityDimensions getDimensions(Pose arg0_m844f6e0ae6f7d3e9) {
      return this.getDimensions();
   }

   private void setResponse(boolean arg0_m43ee1b085a185a2b) {
      this.entityData.set(DATA_RESPONSE_ID, arg0_m43ee1b085a185a2b);
   }

   @Nullable
   @Override
   public LivingEntity getTarget() {
      return this.interaction != null ? this.level().getPlayerByUUID(this.interaction.player()) : null;
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_md21364081208aace) {
      super.onSyncedDataUpdated(arg0_md21364081208aace);
      if (DATA_HEIGHT_ID.equals(arg0_md21364081208aace) || DATA_WIDTH_ID.equals(arg0_md21364081208aace)) {
         this.refreshDimensions();
      }
   }

   record PlayerAction(UUID player, long timestamp) {
      public static final Codec<Interaction.PlayerAction> CODEC = RecordCodecBuilder.create(
         arg0_mda92d2e09bc57109 -> arg0_mda92d2e09bc57109.group(
               UUIDUtil.CODEC.fieldOf("player").forGetter(Interaction.PlayerAction::player),
               Codec.LONG.fieldOf("timestamp").forGetter(Interaction.PlayerAction::timestamp)
            )
            .apply(arg0_mda92d2e09bc57109, Interaction.PlayerAction::new)
      );
   }
}
