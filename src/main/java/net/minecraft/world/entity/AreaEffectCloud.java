package net.minecraft.world.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import org.slf4j.Logger;

public class AreaEffectCloud extends Entity implements TraceableEntity {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int TIME_BETWEEN_APPLICATIONS = 5;
   private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(AreaEffectCloud.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> DATA_WAITING = SynchedEntityData.defineId(AreaEffectCloud.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<ParticleOptions> DATA_PARTICLE = SynchedEntityData.defineId(AreaEffectCloud.class, EntityDataSerializers.PARTICLE);
   private static final float MAX_RADIUS = 32.0F;
   private static final float MINIMAL_RADIUS = 0.5F;
   private static final float DEFAULT_RADIUS = 3.0F;
   public static final float DEFAULT_WIDTH = 6.0F;
   public static final float HEIGHT = 0.5F;
   private PotionContents potionContents = PotionContents.EMPTY;
   private final Map<Entity, Integer> victims = Maps.newHashMap();
   private int duration = 600;
   private int waitTime = 20;
   private int reapplicationDelay = 20;
   private int durationOnUse;
   private float radiusOnUse;
   private float radiusPerTick;
   @Nullable
   private LivingEntity owner;
   @Nullable
   private UUID ownerUUID;

   @Override
   public void tick() {
      super.tick();
      if (this.level() instanceof ServerLevel local1_1_m85a79c1a966e2b2b) {
         this.serverTick(local1_1_m85a79c1a966e2b2b);
      } else {
         this.clientTick();
      }
   }

   public void setWaitTime(int arg0_m23029eec8ea1c606) {
      this.waitTime = arg0_m23029eec8ea1c606;
   }

   public void setDurationOnUse(int arg0_m1d1c1b99bf4cc980) {
      this.durationOnUse = arg0_m1d1c1b99bf4cc980;
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_m113599ff465e9ce9) {
      this.tickCount = arg0_m113599ff465e9ce9.getInt("Age");
      this.duration = arg0_m113599ff465e9ce9.getInt("Duration");
      this.waitTime = arg0_m113599ff465e9ce9.getInt("WaitTime");
      this.reapplicationDelay = arg0_m113599ff465e9ce9.getInt("ReapplicationDelay");
      this.durationOnUse = arg0_m113599ff465e9ce9.getInt("DurationOnUse");
      this.radiusOnUse = arg0_m113599ff465e9ce9.getFloat("RadiusOnUse");
      this.radiusPerTick = arg0_m113599ff465e9ce9.getFloat("RadiusPerTick");
      this.setRadius(arg0_m113599ff465e9ce9.getFloat("Radius"));
      if (arg0_m113599ff465e9ce9.hasUUID("Owner")) {
         this.ownerUUID = arg0_m113599ff465e9ce9.getUUID("Owner");
      }

      RegistryOps<Tag> local2_2_m113599ff465e9ce9 = this.registryAccess().createSerializationContext(NbtOps.INSTANCE);
      if (arg0_m113599ff465e9ce9.contains("Particle", 10)) {
         ParticleTypes.CODEC
            .parse(local2_2_m113599ff465e9ce9, arg0_m113599ff465e9ce9.get("Particle"))
            .resultOrPartial(arg0_m5d6fba39019c2038 -> LOGGER.warn("Failed to parse area effect cloud particle options: '{}'", arg0_m5d6fba39019c2038))
            .ifPresent(this::setParticle);
      }

      if (arg0_m113599ff465e9ce9.contains("potion_contents")) {
         PotionContents.CODEC
            .parse(local2_2_m113599ff465e9ce9, arg0_m113599ff465e9ce9.get("potion_contents"))
            .resultOrPartial(arg0_m094f982a601c7880 -> LOGGER.warn("Failed to parse area effect cloud potions: '{}'", arg0_m094f982a601c7880))
            .ifPresent(this::setPotionContents);
      }
   }

   public float getRadiusPerTick() {
      return this.radiusPerTick;
   }

   public float getRadiusOnUse() {
      return this.radiusOnUse;
   }

   public float getRadius() {
      return this.getEntityData().get(DATA_RADIUS);
   }

   private void serverTick(ServerLevel arg0_me49db925d595bfb1) {
      if (this.tickCount >= this.waitTime + this.duration) {
         this.discard();
      } else {
         boolean local2_2_me49db925d595bfb1 = this.isWaiting();
         boolean local3_5_me49db925d595bfb1 = this.tickCount < this.waitTime;
         if (local2_2_me49db925d595bfb1 != local3_5_me49db925d595bfb1) {
            this.setWaiting(local3_5_me49db925d595bfb1);
         }

         if (!local3_5_me49db925d595bfb1) {
            float local4_7_me49db925d595bfb1 = this.getRadius();
            if (this.radiusPerTick != 0.0F) {
               local4_7_me49db925d595bfb1 += this.radiusPerTick;
               if (local4_7_me49db925d595bfb1 < 0.5F) {
                  this.discard();
                  return;
               }

               this.setRadius(local4_7_me49db925d595bfb1);
            }

            if (this.tickCount % 5 == 0) {
               this.victims.entrySet().removeIf(arg0_m5300ff780cc6dc93 -> this.tickCount >= arg0_m5300ff780cc6dc93.getValue());
               if (!this.potionContents.hasEffects()) {
                  this.victims.clear();
               } else {
                  List<MobEffectInstance> local5_11_me49db925d595bfb1 = Lists.newArrayList();
                  if (this.potionContents.potion().isPresent()) {
                     for (MobEffectInstance local7_13_me49db925d595bfb1 : this.potionContents.potion().get().value().getEffects()) {
                        local5_11_me49db925d595bfb1.add(
                           new MobEffectInstance(
                              local7_13_me49db925d595bfb1.getEffect(),
                              local7_13_me49db925d595bfb1.mapDuration(arg0_m32755dea40538aba -> arg0_m32755dea40538aba / 4),
                              local7_13_me49db925d595bfb1.getAmplifier(),
                              local7_13_me49db925d595bfb1.isAmbient(),
                              local7_13_me49db925d595bfb1.isVisible()
                           )
                        );
                     }
                  }

                  local5_11_me49db925d595bfb1.addAll(this.potionContents.customEffects());
                  List<LivingEntity> local6_16_me49db925d595bfb1 = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox());
                  if (!local6_16_me49db925d595bfb1.isEmpty()) {
                     for (LivingEntity local8_18_me49db925d595bfb1 : local6_16_me49db925d595bfb1) {
                        if (!this.victims.containsKey(local8_18_me49db925d595bfb1)
                           && local8_18_me49db925d595bfb1.isAffectedByPotions()
                           && !local5_11_me49db925d595bfb1.stream().noneMatch(local8_18_me49db925d595bfb1::canBeAffected)) {
                           double local9_19_me49db925d595bfb1 = local8_18_me49db925d595bfb1.getX() - this.getX();
                           double local11_20_me49db925d595bfb1 = local8_18_me49db925d595bfb1.getZ() - this.getZ();
                           double local13_21_me49db925d595bfb1 = local9_19_me49db925d595bfb1 * local9_19_me49db925d595bfb1
                              + local11_20_me49db925d595bfb1 * local11_20_me49db925d595bfb1;
                           if (local13_21_me49db925d595bfb1 <= local4_7_me49db925d595bfb1 * local4_7_me49db925d595bfb1) {
                              this.victims.put(local8_18_me49db925d595bfb1, this.tickCount + this.reapplicationDelay);

                              for (MobEffectInstance local16_23_me49db925d595bfb1 : local5_11_me49db925d595bfb1) {
                                 if (local16_23_me49db925d595bfb1.getEffect().value().isInstantenous()) {
                                    local16_23_me49db925d595bfb1.getEffect()
                                       .value()
                                       .applyInstantenousEffect(
                                          arg0_me49db925d595bfb1,
                                          this,
                                          this.getOwner(),
                                          local8_18_me49db925d595bfb1,
                                          local16_23_me49db925d595bfb1.getAmplifier(),
                                          0.5
                                       );
                                 } else {
                                    local8_18_me49db925d595bfb1.addEffect(new MobEffectInstance(local16_23_me49db925d595bfb1), this);
                                 }
                              }

                              if (this.radiusOnUse != 0.0F) {
                                 local4_7_me49db925d595bfb1 += this.radiusOnUse;
                                 if (local4_7_me49db925d595bfb1 < 0.5F) {
                                    this.discard();
                                    return;
                                 }

                                 this.setRadius(local4_7_me49db925d595bfb1);
                              }

                              if (this.durationOnUse != 0) {
                                 this.duration = this.duration + this.durationOnUse;
                                 if (this.duration <= 0) {
                                    this.discard();
                                    return;
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public void addEffect(MobEffectInstance arg0_mb7b45da28e30dff3) {
      this.setPotionContents(this.potionContents.withEffectAdded(arg0_mb7b45da28e30dff3));
   }

   public int getDurationOnUse() {
      return this.durationOnUse;
   }

   public void setRadiusPerTick(float arg0_me1c706fba6f5e82d) {
      this.radiusPerTick = arg0_me1c706fba6f5e82d;
   }

   public int getDuration() {
      return this.duration;
   }

   @Override
   public PushReaction getPistonPushReaction() {
      return PushReaction.IGNORE;
   }

   public void setOwner(@Nullable LivingEntity arg0_m01b96caae7ebb83f) {
      this.owner = arg0_m01b96caae7ebb83f;
      this.ownerUUID = arg0_m01b96caae7ebb83f == null ? null : arg0_m01b96caae7ebb83f.getUUID();
   }

   public void setPotionContents(PotionContents arg0_md00d1e84615bb753) {
      this.potionContents = arg0_md00d1e84615bb753;
      this.updateColor();
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_ma268bf4773f81376) {
      arg0_ma268bf4773f81376.define(DATA_RADIUS, 3.0F);
      arg0_ma268bf4773f81376.define(DATA_WAITING, false);
      arg0_ma268bf4773f81376.define(DATA_PARTICLE, ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, -1));
   }

   @Override
   public final boolean hurtServer(ServerLevel arg0_m217a95bcac8027ab, DamageSource arg1_m217a95bcac8027ab, float arg2_m217a95bcac8027ab) {
      return false;
   }

   @Nullable
   public LivingEntity getOwner() {
      if (this.owner != null && !this.owner.isRemoved()) {
         return this.owner;
      }

      if (this.ownerUUID != null && this.level() instanceof ServerLevel local1_2_m83de4cd88f5e8862) {
         this.owner = local1_2_m83de4cd88f5e8862.getEntity(this.ownerUUID) instanceof LivingEntity local2_3_m83de4cd88f5e8862
            ? local2_3_m83de4cd88f5e8862
            : null;
      }

      return this.owner;
   }

   public ParticleOptions getParticle() {
      return this.getEntityData().get(DATA_PARTICLE);
   }

   public void setDuration(int arg0_mfe5b8ca39952d039) {
      this.duration = arg0_mfe5b8ca39952d039;
   }

   public AreaEffectCloud(Level arg0_m9dce4d6cf7531909, double arg1_m9dce4d6cf7531909, double arg2_m9dce4d6cf7531909, double arg3_m9dce4d6cf7531909) {
      this(EntityType.AREA_EFFECT_CLOUD, arg0_m9dce4d6cf7531909);
      this.setPos(arg1_m9dce4d6cf7531909, arg2_m9dce4d6cf7531909, arg3_m9dce4d6cf7531909);
   }

   private void clientTick() {
      boolean local1_1_m88174b3d03a64b84 = this.isWaiting();
      float local2_2_m88174b3d03a64b84 = this.getRadius();
      if (!local1_1_m88174b3d03a64b84 || !this.random.nextBoolean()) {
         ParticleOptions local3_4_m88174b3d03a64b84 = this.getParticle();
         int local4_5_m88174b3d03a64b84;
         float local5_6_m88174b3d03a64b84;
         if (local1_1_m88174b3d03a64b84) {
            local4_5_m88174b3d03a64b84 = 2;
            local5_6_m88174b3d03a64b84 = 0.2F;
         } else {
            local4_5_m88174b3d03a64b84 = Mth.ceil((float) Math.PI * local2_2_m88174b3d03a64b84 * local2_2_m88174b3d03a64b84);
            local5_6_m88174b3d03a64b84 = local2_2_m88174b3d03a64b84;
         }

         for (int local6_10_m88174b3d03a64b84 = 0; local6_10_m88174b3d03a64b84 < local4_5_m88174b3d03a64b84; local6_10_m88174b3d03a64b84++) {
            float local7_11_m88174b3d03a64b84 = this.random.nextFloat() * (float) (Math.PI * 2);
            float local8_12_m88174b3d03a64b84 = Mth.sqrt(this.random.nextFloat()) * local5_6_m88174b3d03a64b84;
            double local9_13_m88174b3d03a64b84 = this.getX() + Mth.cos(local7_11_m88174b3d03a64b84) * local8_12_m88174b3d03a64b84;
            double local11_14_m88174b3d03a64b84 = this.getY();
            double local13_15_m88174b3d03a64b84 = this.getZ() + Mth.sin(local7_11_m88174b3d03a64b84) * local8_12_m88174b3d03a64b84;
            if (local3_4_m88174b3d03a64b84.getType() == ParticleTypes.ENTITY_EFFECT) {
               if (local1_1_m88174b3d03a64b84 && this.random.nextBoolean()) {
                  this.level()
                     .addAlwaysVisibleParticle(
                        ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, -1),
                        local9_13_m88174b3d03a64b84,
                        local11_14_m88174b3d03a64b84,
                        local13_15_m88174b3d03a64b84,
                        0.0,
                        0.0,
                        0.0
                     );
               } else {
                  this.level()
                     .addAlwaysVisibleParticle(
                        local3_4_m88174b3d03a64b84, local9_13_m88174b3d03a64b84, local11_14_m88174b3d03a64b84, local13_15_m88174b3d03a64b84, 0.0, 0.0, 0.0
                     );
               }
            } else if (local1_1_m88174b3d03a64b84) {
               this.level()
                  .addAlwaysVisibleParticle(
                     local3_4_m88174b3d03a64b84, local9_13_m88174b3d03a64b84, local11_14_m88174b3d03a64b84, local13_15_m88174b3d03a64b84, 0.0, 0.0, 0.0
                  );
            } else {
               this.level()
                  .addAlwaysVisibleParticle(
                     local3_4_m88174b3d03a64b84,
                     local9_13_m88174b3d03a64b84,
                     local11_14_m88174b3d03a64b84,
                     local13_15_m88174b3d03a64b84,
                     (0.5 - this.random.nextDouble()) * 0.15,
                     0.01F,
                     (0.5 - this.random.nextDouble()) * 0.15
                  );
            }
         }
      }
   }

   private void updateColor() {
      ParticleOptions local1_1_m001bff9da1879657 = this.entityData.get(DATA_PARTICLE);
      if (local1_1_m001bff9da1879657 instanceof ColorParticleOption local2_2_m001bff9da1879657) {
         int local3_5_m001bff9da1879657 = this.potionContents.equals(PotionContents.EMPTY) ? 0 : this.potionContents.getColor();
         this.entityData.set(DATA_PARTICLE, ColorParticleOption.create(local2_2_m001bff9da1879657.getType(), ARGB.opaque(local3_5_m001bff9da1879657)));
      }
   }

   public int getWaitTime() {
      return this.waitTime;
   }

   @Override
   public EntityDimensions getDimensions(Pose arg0_mb0c37eb040c09dab) {
      return EntityDimensions.scalable(this.getRadius() * 2.0F, 0.5F);
   }

   public void setRadiusOnUse(float arg0_m47caecf8ffcfc6bf) {
      this.radiusOnUse = arg0_m47caecf8ffcfc6bf;
   }

   public boolean isWaiting() {
      return this.getEntityData().get(DATA_WAITING);
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_m49bce67162dc84db) {
      arg0_m49bce67162dc84db.putInt("Age", this.tickCount);
      arg0_m49bce67162dc84db.putInt("Duration", this.duration);
      arg0_m49bce67162dc84db.putInt("WaitTime", this.waitTime);
      arg0_m49bce67162dc84db.putInt("ReapplicationDelay", this.reapplicationDelay);
      arg0_m49bce67162dc84db.putInt("DurationOnUse", this.durationOnUse);
      arg0_m49bce67162dc84db.putFloat("RadiusOnUse", this.radiusOnUse);
      arg0_m49bce67162dc84db.putFloat("RadiusPerTick", this.radiusPerTick);
      arg0_m49bce67162dc84db.putFloat("Radius", this.getRadius());
      RegistryOps<Tag> local2_1_m49bce67162dc84db = this.registryAccess().createSerializationContext(NbtOps.INSTANCE);
      arg0_m49bce67162dc84db.put("Particle", ParticleTypes.CODEC.encodeStart(local2_1_m49bce67162dc84db, this.getParticle()).getOrThrow());
      if (this.ownerUUID != null) {
         arg0_m49bce67162dc84db.putUUID("Owner", this.ownerUUID);
      }

      if (!this.potionContents.equals(PotionContents.EMPTY)) {
         Tag local3_3_m49bce67162dc84db = PotionContents.CODEC.encodeStart(local2_1_m49bce67162dc84db, this.potionContents).getOrThrow();
         arg0_m49bce67162dc84db.put("potion_contents", local3_3_m49bce67162dc84db);
      }
   }

   public void setRadius(float arg0_m218002cfd127496f) {
      if (!this.level().isClientSide) {
         this.getEntityData().set(DATA_RADIUS, Mth.clamp(arg0_m218002cfd127496f, 0.0F, 32.0F));
      }
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m1a2da79c332bf22a) {
      if (DATA_RADIUS.equals(arg0_m1a2da79c332bf22a)) {
         this.refreshDimensions();
      }

      super.onSyncedDataUpdated(arg0_m1a2da79c332bf22a);
   }

   protected void setWaiting(boolean arg0_m6bd2e797dd264ce0) {
      this.getEntityData().set(DATA_WAITING, arg0_m6bd2e797dd264ce0);
   }

   public AreaEffectCloud(EntityType<? extends AreaEffectCloud> arg0_m7867712131eb8f70, Level arg1_m7867712131eb8f70) {
      super(arg0_m7867712131eb8f70, arg1_m7867712131eb8f70);
      this.noPhysics = true;
   }

   @Override
   public void refreshDimensions() {
      double local1_1_me1a13647e9f7516e = this.getX();
      double local3_2_me1a13647e9f7516e = this.getY();
      double local5_3_me1a13647e9f7516e = this.getZ();
      super.refreshDimensions();
      this.setPos(local1_1_me1a13647e9f7516e, local3_2_me1a13647e9f7516e, local5_3_me1a13647e9f7516e);
   }

   public void setParticle(ParticleOptions arg0_m72a2579d6750d31a) {
      this.getEntityData().set(DATA_PARTICLE, arg0_m72a2579d6750d31a);
   }
}
