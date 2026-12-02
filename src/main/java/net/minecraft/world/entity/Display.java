package net.minecraft.world.entity;

import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.math.Transformation;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.Brightness;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.slf4j.Logger;

public abstract class Display extends Entity {
   static final Logger LOGGER = LogUtils.getLogger();
   public static final int NO_BRIGHTNESS_OVERRIDE = -1;
   private static final EntityDataAccessor<Integer> DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID = SynchedEntityData.defineId(
      Display.class, EntityDataSerializers.INT
   );
   private static final EntityDataAccessor<Integer> DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID = SynchedEntityData.defineId(
      Display.class, EntityDataSerializers.INT
   );
   private static final EntityDataAccessor<Integer> DATA_POS_ROT_INTERPOLATION_DURATION_ID = SynchedEntityData.defineId(
      Display.class, EntityDataSerializers.INT
   );
   private static final EntityDataAccessor<Vector3f> DATA_TRANSLATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.VECTOR3);
   private static final EntityDataAccessor<Vector3f> DATA_SCALE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.VECTOR3);
   private static final EntityDataAccessor<Quaternionf> DATA_LEFT_ROTATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.QUATERNION);
   private static final EntityDataAccessor<Quaternionf> DATA_RIGHT_ROTATION_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.QUATERNION);
   private static final EntityDataAccessor<Byte> DATA_BILLBOARD_RENDER_CONSTRAINTS_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<Integer> DATA_BRIGHTNESS_OVERRIDE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> DATA_VIEW_RANGE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_SHADOW_RADIUS_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_SHADOW_STRENGTH_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_WIDTH_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_HEIGHT_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DATA_GLOW_COLOR_OVERRIDE_ID = SynchedEntityData.defineId(Display.class, EntityDataSerializers.INT);
   private static final IntSet RENDER_STATE_IDS = IntSet.of(
      DATA_TRANSLATION_ID.id(),
      DATA_SCALE_ID.id(),
      DATA_LEFT_ROTATION_ID.id(),
      DATA_RIGHT_ROTATION_ID.id(),
      DATA_BILLBOARD_RENDER_CONSTRAINTS_ID.id(),
      DATA_BRIGHTNESS_OVERRIDE_ID.id(),
      DATA_SHADOW_RADIUS_ID.id(),
      DATA_SHADOW_STRENGTH_ID.id()
   );
   private static final float INITIAL_SHADOW_RADIUS = 0.0F;
   private static final float INITIAL_SHADOW_STRENGTH = 1.0F;
   private static final int NO_GLOW_COLOR_OVERRIDE = -1;
   public static final String TAG_POS_ROT_INTERPOLATION_DURATION = "teleport_duration";
   public static final String TAG_TRANSFORMATION_INTERPOLATION_DURATION = "interpolation_duration";
   public static final String TAG_TRANSFORMATION_START_INTERPOLATION = "start_interpolation";
   public static final String TAG_TRANSFORMATION = "transformation";
   public static final String TAG_BILLBOARD = "billboard";
   public static final String TAG_BRIGHTNESS = "brightness";
   public static final String TAG_VIEW_RANGE = "view_range";
   public static final String TAG_SHADOW_RADIUS = "shadow_radius";
   public static final String TAG_SHADOW_STRENGTH = "shadow_strength";
   public static final String TAG_WIDTH = "width";
   public static final String TAG_HEIGHT = "height";
   public static final String TAG_GLOW_COLOR_OVERRIDE = "glow_color_override";
   private long interpolationStartClientTick = -2147483648L;
   private int interpolationDuration;
   private float lastProgress;
   private AABB cullingBoundingBox;
   private boolean noCulling = true;
   protected boolean updateRenderState;
   private boolean updateStartTick;
   private boolean updateInterpolationDuration;
   @Nullable
   private Display.RenderState renderState;
   @Nullable
   private Display.PosRotInterpolationTarget posRotInterpolationTarget;

   private void updateCulling() {
      float local1_1_m02e88f05e92e6c5d = this.getWidth();
      float local2_2_m02e88f05e92e6c5d = this.getHeight();
      this.noCulling = local1_1_m02e88f05e92e6c5d == 0.0F || local2_2_m02e88f05e92e6c5d == 0.0F;
      float local3_6_m02e88f05e92e6c5d = local1_1_m02e88f05e92e6c5d / 2.0F;
      double local4_7_m02e88f05e92e6c5d = this.getX();
      double local6_8_m02e88f05e92e6c5d = this.getY();
      double local8_9_m02e88f05e92e6c5d = this.getZ();
      this.cullingBoundingBox = new AABB(
         local4_7_m02e88f05e92e6c5d - local3_6_m02e88f05e92e6c5d,
         local6_8_m02e88f05e92e6c5d,
         local8_9_m02e88f05e92e6c5d - local3_6_m02e88f05e92e6c5d,
         local4_7_m02e88f05e92e6c5d + local3_6_m02e88f05e92e6c5d,
         local6_8_m02e88f05e92e6c5d + local2_2_m02e88f05e92e6c5d,
         local8_9_m02e88f05e92e6c5d + local3_6_m02e88f05e92e6c5d
      );
   }

   @Override
   public float lerpTargetXRot() {
      return this.posRotInterpolationTarget != null ? (float)this.posRotInterpolationTarget.targetXRot : this.getXRot();
   }

   public void setBrightnessOverride(@Nullable Brightness arg0_md4bf27a8d1f5c5fd) {
      this.entityData.set(DATA_BRIGHTNESS_OVERRIDE_ID, arg0_md4bf27a8d1f5c5fd != null ? arg0_md4bf27a8d1f5c5fd.pack() : -1);
   }

   private float getViewRange() {
      return this.entityData.get(DATA_VIEW_RANGE_ID);
   }

   private void setShadowRadius(float arg0_m0a8475fe1434eea9) {
      this.entityData.set(DATA_SHADOW_RADIUS_ID, arg0_m0a8475fe1434eea9);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_mfa4b924427eb5ff5) {
      super.onSyncedDataUpdated(arg0_mfa4b924427eb5ff5);
      if (DATA_HEIGHT_ID.equals(arg0_mfa4b924427eb5ff5) || DATA_WIDTH_ID.equals(arg0_mfa4b924427eb5ff5)) {
         this.updateCulling();
      }

      if (DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID.equals(arg0_mfa4b924427eb5ff5)) {
         this.updateStartTick = true;
      }

      if (DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID.equals(arg0_mfa4b924427eb5ff5)) {
         this.updateInterpolationDuration = true;
      }

      if (RENDER_STATE_IDS.contains(arg0_mfa4b924427eb5ff5.id())) {
         this.updateRenderState = true;
      }
   }

   @Override
   public int getTeamColor() {
      int local1_1_m06a1982edb7d4c49 = this.getGlowColorOverride();
      return local1_1_m06a1982edb7d4c49 != -1 ? local1_1_m06a1982edb7d4c49 : super.getTeamColor();
   }

   private Display.RenderState createFreshRenderState() {
      return new Display.RenderState(
         Display.GenericInterpolator.constant(createTransformation(this.entityData)),
         this.getBillboardConstraints(),
         this.getPackedBrightnessOverride(),
         Display.FloatInterpolator.constant(this.getShadowRadius()),
         Display.FloatInterpolator.constant(this.getShadowStrength()),
         this.getGlowColorOverride()
      );
   }

   private static Transformation createTransformation(SynchedEntityData arg0_m348b5e80ba28324d) {
      Vector3f local1_1_m348b5e80ba28324d = arg0_m348b5e80ba28324d.get(DATA_TRANSLATION_ID);
      Quaternionf local2_2_m348b5e80ba28324d = arg0_m348b5e80ba28324d.get(DATA_LEFT_ROTATION_ID);
      Vector3f local3_3_m348b5e80ba28324d = arg0_m348b5e80ba28324d.get(DATA_SCALE_ID);
      Quaternionf local4_4_m348b5e80ba28324d = arg0_m348b5e80ba28324d.get(DATA_RIGHT_ROTATION_ID);
      return new Transformation(local1_1_m348b5e80ba28324d, local2_2_m348b5e80ba28324d, local3_3_m348b5e80ba28324d, local4_4_m348b5e80ba28324d);
   }

   private int getPosRotInterpolationDuration() {
      return this.entityData.get(DATA_POS_ROT_INTERPOLATION_DURATION_ID);
   }

   @Override
   public PushReaction getPistonPushReaction() {
      return PushReaction.IGNORE;
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double arg0_m9927b6755454a278) {
      return arg0_m9927b6755454a278 < Mth.square(this.getViewRange() * 64.0 * getViewScale());
   }

   private float getHeight() {
      return this.entityData.get(DATA_HEIGHT_ID);
   }

   @Override
   public void setPos(double arg0_m4050cf2533a8211d, double arg1_m4050cf2533a8211d, double arg2_m4050cf2533a8211d) {
      super.setPos(arg0_m4050cf2533a8211d, arg1_m4050cf2533a8211d, arg2_m4050cf2533a8211d);
      this.updateCulling();
   }

   private void setShadowStrength(float arg0_m447305659c568583) {
      this.entityData.set(DATA_SHADOW_STRENGTH_ID, arg0_m447305659c568583);
   }

   @Nullable
   private Brightness getBrightnessOverride() {
      int local1_1_m092d6ad2ee53e366 = this.entityData.get(DATA_BRIGHTNESS_OVERRIDE_ID);
      return local1_1_m092d6ad2ee53e366 != -1 ? Brightness.unpack(local1_1_m092d6ad2ee53e366) : null;
   }

   @Override
   public double lerpTargetZ() {
      return this.posRotInterpolationTarget != null ? this.posRotInterpolationTarget.targetZ : this.getZ();
   }

   @Override
   public float lerpTargetYRot() {
      return this.posRotInterpolationTarget != null ? (float)this.posRotInterpolationTarget.targetYRot : this.getYRot();
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag arg0_m2145e3579ac926e9) {
      if (arg0_m2145e3579ac926e9.contains("transformation")) {
         Transformation.EXTENDED_CODEC
            .decode(NbtOps.INSTANCE, arg0_m2145e3579ac926e9.get("transformation"))
            .resultOrPartial(Util.prefix("Display entity", LOGGER::error))
            .ifPresent(arg0_me7fe0389f1a3b296 -> this.setTransformation(arg0_me7fe0389f1a3b296.getFirst()));
      }

      if (arg0_m2145e3579ac926e9.contains("interpolation_duration", 99)) {
         int local2_2_m2145e3579ac926e9 = arg0_m2145e3579ac926e9.getInt("interpolation_duration");
         this.setTransformationInterpolationDuration(local2_2_m2145e3579ac926e9);
      }

      if (arg0_m2145e3579ac926e9.contains("start_interpolation", 99)) {
         int local2_4_m2145e3579ac926e9 = arg0_m2145e3579ac926e9.getInt("start_interpolation");
         this.setTransformationInterpolationDelay(local2_4_m2145e3579ac926e9);
      }

      if (arg0_m2145e3579ac926e9.contains("teleport_duration", 99)) {
         int local2_6_m2145e3579ac926e9 = arg0_m2145e3579ac926e9.getInt("teleport_duration");
         this.setPosRotInterpolationDuration(Mth.clamp(local2_6_m2145e3579ac926e9, 0, 59));
      }

      if (arg0_m2145e3579ac926e9.contains("billboard", 8)) {
         Display.BillboardConstraints.CODEC
            .decode(NbtOps.INSTANCE, arg0_m2145e3579ac926e9.get("billboard"))
            .resultOrPartial(Util.prefix("Display entity", LOGGER::error))
            .ifPresent(arg0_m52f664713db60ea8 -> this.setBillboardConstraints(arg0_m52f664713db60ea8.getFirst()));
      }

      if (arg0_m2145e3579ac926e9.contains("view_range", 99)) {
         this.setViewRange(arg0_m2145e3579ac926e9.getFloat("view_range"));
      }

      if (arg0_m2145e3579ac926e9.contains("shadow_radius", 99)) {
         this.setShadowRadius(arg0_m2145e3579ac926e9.getFloat("shadow_radius"));
      }

      if (arg0_m2145e3579ac926e9.contains("shadow_strength", 99)) {
         this.setShadowStrength(arg0_m2145e3579ac926e9.getFloat("shadow_strength"));
      }

      if (arg0_m2145e3579ac926e9.contains("width", 99)) {
         this.setWidth(arg0_m2145e3579ac926e9.getFloat("width"));
      }

      if (arg0_m2145e3579ac926e9.contains("height", 99)) {
         this.setHeight(arg0_m2145e3579ac926e9.getFloat("height"));
      }

      if (arg0_m2145e3579ac926e9.contains("glow_color_override", 99)) {
         this.setGlowColorOverride(arg0_m2145e3579ac926e9.getInt("glow_color_override"));
      }

      if (arg0_m2145e3579ac926e9.contains("brightness", 10)) {
         Brightness.CODEC
            .decode(NbtOps.INSTANCE, arg0_m2145e3579ac926e9.get("brightness"))
            .resultOrPartial(Util.prefix("Display entity", LOGGER::error))
            .ifPresent(arg0_mc12c8f359d5a7bf3 -> this.setBrightnessOverride(arg0_mc12c8f359d5a7bf3.getFirst()));
      } else {
         this.setBrightnessOverride(null);
      }
   }

   @Override
   public void cancelLerp() {
      this.posRotInterpolationTarget = null;
   }

   @Override
   public boolean isIgnoringBlockTriggers() {
      return true;
   }

   protected abstract void updateRenderSubState(boolean var1, float var2);

   private int getTransformationInterpolationDelay() {
      return this.entityData.get(DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID);
   }

   private int getGlowColorOverride() {
      return this.entityData.get(DATA_GLOW_COLOR_OVERRIDE_ID);
   }

   private void setBillboardConstraints(Display.BillboardConstraints arg0_m876e7343613963c4) {
      this.entityData.set(DATA_BILLBOARD_RENDER_CONSTRAINTS_ID, arg0_m876e7343613963c4.getId());
   }

   public AABB getBoundingBoxForCulling() {
      return this.cullingBoundingBox;
   }

   private float getShadowRadius() {
      return this.entityData.get(DATA_SHADOW_RADIUS_ID);
   }

   private Display.RenderState createInterpolatedRenderState(Display.RenderState arg0_m1d1ac45596659d02, float arg1_m1d1ac45596659d02) {
      Transformation local3_1_m1d1ac45596659d02 = arg0_m1d1ac45596659d02.transformation.get(arg1_m1d1ac45596659d02);
      float local4_2_m1d1ac45596659d02 = arg0_m1d1ac45596659d02.shadowRadius.get(arg1_m1d1ac45596659d02);
      float local5_3_m1d1ac45596659d02 = arg0_m1d1ac45596659d02.shadowStrength.get(arg1_m1d1ac45596659d02);
      return new Display.RenderState(
         new Display.TransformationInterpolator(local3_1_m1d1ac45596659d02, createTransformation(this.entityData)),
         this.getBillboardConstraints(),
         this.getPackedBrightnessOverride(),
         new Display.LinearFloatInterpolator(local4_2_m1d1ac45596659d02, this.getShadowRadius()),
         new Display.LinearFloatInterpolator(local5_3_m1d1ac45596659d02, this.getShadowStrength()),
         this.getGlowColorOverride()
      );
   }

   private void setWidth(float arg0_m0a682fc26df2d251) {
      this.entityData.set(DATA_WIDTH_ID, arg0_m0a682fc26df2d251);
   }

   public void setViewRange(float arg0_mb16ce498b6b9ac50) {
      this.entityData.set(DATA_VIEW_RANGE_ID, arg0_mb16ce498b6b9ac50);
   }

   private void setHeight(float arg0_m59e33a129872a320) {
      this.entityData.set(DATA_HEIGHT_ID, arg0_m59e33a129872a320);
   }

   private void setTransformationInterpolationDelay(int arg0_mfb41dd319abf7641) {
      this.entityData.set(DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID, arg0_mfb41dd319abf7641, true);
   }

   private Display.BillboardConstraints getBillboardConstraints() {
      return Display.BillboardConstraints.BY_ID.apply(this.entityData.get(DATA_BILLBOARD_RENDER_CONSTRAINTS_ID));
   }

   private float getWidth() {
      return this.entityData.get(DATA_WIDTH_ID);
   }

   public void setTransformation(Transformation arg0_ma30f2b46633da3bd) {
      this.entityData.set(DATA_TRANSLATION_ID, arg0_ma30f2b46633da3bd.getTranslation());
      this.entityData.set(DATA_LEFT_ROTATION_ID, arg0_ma30f2b46633da3bd.getLeftRotation());
      this.entityData.set(DATA_SCALE_ID, arg0_ma30f2b46633da3bd.getScale());
      this.entityData.set(DATA_RIGHT_ROTATION_ID, arg0_ma30f2b46633da3bd.getRightRotation());
   }

   public Display(EntityType<?> arg0_mfe550aa5971af00e, Level arg1_mfe550aa5971af00e) {
      super(arg0_mfe550aa5971af00e, arg1_mfe550aa5971af00e);
      this.noPhysics = true;
      this.cullingBoundingBox = this.getBoundingBox();
   }

   private void setTransformationInterpolationDuration(int arg0_ma9d17e3dd2ab552d) {
      this.entityData.set(DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID, arg0_ma9d17e3dd2ab552d);
   }

   private float getShadowStrength() {
      return this.entityData.get(DATA_SHADOW_STRENGTH_ID);
   }

   private int getTransformationInterpolationDuration() {
      return this.entityData.get(DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID);
   }

   private int getPackedBrightnessOverride() {
      return this.entityData.get(DATA_BRIGHTNESS_OVERRIDE_ID);
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag arg0_ma8cfcc98efabcef3) {
      Transformation.EXTENDED_CODEC
         .encodeStart(NbtOps.INSTANCE, createTransformation(this.entityData))
         .ifSuccess(arg1_m6a8309f8a6ae163e -> arg0_ma8cfcc98efabcef3.put("transformation", arg1_m6a8309f8a6ae163e));
      Display.BillboardConstraints.CODEC
         .encodeStart(NbtOps.INSTANCE, this.getBillboardConstraints())
         .ifSuccess(arg1_me47645a3abe8d92c -> arg0_ma8cfcc98efabcef3.put("billboard", arg1_me47645a3abe8d92c));
      arg0_ma8cfcc98efabcef3.putInt("interpolation_duration", this.getTransformationInterpolationDuration());
      arg0_ma8cfcc98efabcef3.putInt("teleport_duration", this.getPosRotInterpolationDuration());
      arg0_ma8cfcc98efabcef3.putFloat("view_range", this.getViewRange());
      arg0_ma8cfcc98efabcef3.putFloat("shadow_radius", this.getShadowRadius());
      arg0_ma8cfcc98efabcef3.putFloat("shadow_strength", this.getShadowStrength());
      arg0_ma8cfcc98efabcef3.putFloat("width", this.getWidth());
      arg0_ma8cfcc98efabcef3.putFloat("height", this.getHeight());
      arg0_ma8cfcc98efabcef3.putInt("glow_color_override", this.getGlowColorOverride());
      Brightness local2_1_ma8cfcc98efabcef3 = this.getBrightnessOverride();
      if (local2_1_ma8cfcc98efabcef3 != null) {
         Brightness.CODEC
            .encodeStart(NbtOps.INSTANCE, local2_1_ma8cfcc98efabcef3)
            .ifSuccess(arg1_me3db295e9c1d97f6 -> arg0_ma8cfcc98efabcef3.put("brightness", arg1_me3db295e9c1d97f6));
      }
   }

   @Override
   public double lerpTargetY() {
      return this.posRotInterpolationTarget != null ? this.posRotInterpolationTarget.targetY : this.getY();
   }

   @Override
   public void tick() {
      Entity local1_1_m11261b4c42565936 = this.getVehicle();
      if (local1_1_m11261b4c42565936 != null && local1_1_m11261b4c42565936.isRemoved()) {
         this.stopRiding();
      }

      if (this.level().isClientSide) {
         if (this.updateStartTick) {
            this.updateStartTick = false;
            int local2_3_m11261b4c42565936 = this.getTransformationInterpolationDelay();
            this.interpolationStartClientTick = this.tickCount + local2_3_m11261b4c42565936;
         }

         if (this.updateInterpolationDuration) {
            this.updateInterpolationDuration = false;
            this.interpolationDuration = this.getTransformationInterpolationDuration();
         }

         if (this.updateRenderState) {
            this.updateRenderState = false;
            boolean local2_8_m11261b4c42565936 = this.interpolationDuration != 0;
            if (local2_8_m11261b4c42565936 && this.renderState != null) {
               this.renderState = this.createInterpolatedRenderState(this.renderState, this.lastProgress);
            } else {
               this.renderState = this.createFreshRenderState();
            }

            this.updateRenderSubState(local2_8_m11261b4c42565936, this.lastProgress);
         }

         if (this.posRotInterpolationTarget != null) {
            if (this.posRotInterpolationTarget.steps == 0) {
               this.posRotInterpolationTarget.applyTargetPosAndRot(this);
               this.setOldPosAndRot();
               this.posRotInterpolationTarget = null;
            } else {
               this.posRotInterpolationTarget.applyLerpStep(this);
               this.posRotInterpolationTarget.steps--;
               if (this.posRotInterpolationTarget.steps == 0) {
                  this.posRotInterpolationTarget = null;
               }
            }
         }
      }
   }

   @Override
   public void lerpTo(
      double arg0_mdeef2918b96a8049,
      double arg1_mdeef2918b96a8049,
      double arg2_mdeef2918b96a8049,
      float arg3_mdeef2918b96a8049,
      float arg4_mdeef2918b96a8049,
      int arg5_mdeef2918b96a8049
   ) {
      int local10_1_mdeef2918b96a8049 = this.getPosRotInterpolationDuration();
      this.posRotInterpolationTarget = new Display.PosRotInterpolationTarget(
         local10_1_mdeef2918b96a8049, arg0_mdeef2918b96a8049, arg1_mdeef2918b96a8049, arg2_mdeef2918b96a8049, arg3_mdeef2918b96a8049, arg4_mdeef2918b96a8049
      );
   }

   @Override
   public double lerpTargetX() {
      return this.posRotInterpolationTarget != null ? this.posRotInterpolationTarget.targetX : this.getX();
   }

   private void setGlowColorOverride(int arg0_m283e085d0a64d627) {
      this.entityData.set(DATA_GLOW_COLOR_OVERRIDE_ID, arg0_m283e085d0a64d627);
   }

   private void setPosRotInterpolationDuration(int arg0_m067d490264e5d9db) {
      this.entityData.set(DATA_POS_ROT_INTERPOLATION_DURATION_ID, arg0_m067d490264e5d9db);
   }

   @Nullable
   public Display.RenderState renderState() {
      return this.renderState;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder arg0_me7ab94f4691bd685) {
      arg0_me7ab94f4691bd685.define(DATA_POS_ROT_INTERPOLATION_DURATION_ID, 0);
      arg0_me7ab94f4691bd685.define(DATA_TRANSFORMATION_INTERPOLATION_START_DELTA_TICKS_ID, 0);
      arg0_me7ab94f4691bd685.define(DATA_TRANSFORMATION_INTERPOLATION_DURATION_ID, 0);
      arg0_me7ab94f4691bd685.define(DATA_TRANSLATION_ID, new Vector3f());
      arg0_me7ab94f4691bd685.define(DATA_SCALE_ID, new Vector3f(1.0F, 1.0F, 1.0F));
      arg0_me7ab94f4691bd685.define(DATA_RIGHT_ROTATION_ID, new Quaternionf());
      arg0_me7ab94f4691bd685.define(DATA_LEFT_ROTATION_ID, new Quaternionf());
      arg0_me7ab94f4691bd685.define(DATA_BILLBOARD_RENDER_CONSTRAINTS_ID, Display.BillboardConstraints.FIXED.getId());
      arg0_me7ab94f4691bd685.define(DATA_BRIGHTNESS_OVERRIDE_ID, -1);
      arg0_me7ab94f4691bd685.define(DATA_VIEW_RANGE_ID, 1.0F);
      arg0_me7ab94f4691bd685.define(DATA_SHADOW_RADIUS_ID, 0.0F);
      arg0_me7ab94f4691bd685.define(DATA_SHADOW_STRENGTH_ID, 1.0F);
      arg0_me7ab94f4691bd685.define(DATA_WIDTH_ID, 0.0F);
      arg0_me7ab94f4691bd685.define(DATA_HEIGHT_ID, 0.0F);
      arg0_me7ab94f4691bd685.define(DATA_GLOW_COLOR_OVERRIDE_ID, -1);
   }

   @Override
   public final boolean hurtServer(ServerLevel arg0_mfe15b1877ada255f, DamageSource arg1_mfe15b1877ada255f, float arg2_mfe15b1877ada255f) {
      return false;
   }

   public boolean affectedByCulling() {
      return !this.noCulling;
   }

   public float calculateInterpolationProgress(float arg0_m61f3343278a46e2b) {
      int local2_1_m61f3343278a46e2b = this.interpolationDuration;
      if (local2_1_m61f3343278a46e2b <= 0) {
         return 1.0F;
      }

      float local3_3_m61f3343278a46e2b = (float)(this.tickCount - this.interpolationStartClientTick);
      float local4_4_m61f3343278a46e2b = local3_3_m61f3343278a46e2b + arg0_m61f3343278a46e2b;
      float local5_5_m61f3343278a46e2b = Mth.clamp(Mth.inverseLerp(local4_4_m61f3343278a46e2b, 0.0F, local2_1_m61f3343278a46e2b), 0.0F, 1.0F);
      this.lastProgress = local5_5_m61f3343278a46e2b;
      return local5_5_m61f3343278a46e2b;
   }

   public enum BillboardConstraints implements StringRepresentable {
      FIXED((byte)0, "fixed"),
      VERTICAL((byte)1, "vertical"),
      HORIZONTAL((byte)2, "horizontal"),
      CENTER((byte)3, "center");

      public static final Codec<Display.BillboardConstraints> CODEC = StringRepresentable.fromEnum(Display.BillboardConstraints::values);
      public static final IntFunction<Display.BillboardConstraints> BY_ID = ByIdMap.continuous(
         Display.BillboardConstraints::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO
      );
      private final byte id;
      private final String name;

      BillboardConstraints(byte arg2_mcd75503e7e945af5, String arg3_mcd75503e7e945af5) {
         this.name = arg3_mcd75503e7e945af5;
         this.id = arg2_mcd75503e7e945af5;
      }

      @Override
      public String getSerializedName() {
         return this.name;
      }

      byte getId() {
         return this.id;
      }
   }

   public static class BlockDisplay extends Display {
      public static final String TAG_BLOCK_STATE = "block_state";
      private static final EntityDataAccessor<BlockState> DATA_BLOCK_STATE_ID = SynchedEntityData.defineId(
         Display.BlockDisplay.class, EntityDataSerializers.BLOCK_STATE
      );
      @Nullable
      private Display.BlockDisplay.BlockRenderState blockRenderState;

      @Override
      protected void addAdditionalSaveData(CompoundTag arg0_m46602c50b06623db) {
         super.addAdditionalSaveData(arg0_m46602c50b06623db);
         arg0_m46602c50b06623db.put("block_state", NbtUtils.writeBlockState(this.getBlockState()));
      }

      @Override
      protected void updateRenderSubState(boolean arg0_me32901183a710570, float arg1_me32901183a710570) {
         this.blockRenderState = new Display.BlockDisplay.BlockRenderState(this.getBlockState());
      }

      @Nullable
      public Display.BlockDisplay.BlockRenderState blockRenderState() {
         return this.blockRenderState;
      }

      public BlockDisplay(EntityType<?> arg0_m5e9ae88806b12329, Level arg1_m5e9ae88806b12329) {
         super(arg0_m5e9ae88806b12329, arg1_m5e9ae88806b12329);
      }

      private BlockState getBlockState() {
         return this.entityData.get(DATA_BLOCK_STATE_ID);
      }

      @Override
      protected void readAdditionalSaveData(CompoundTag arg0_mea8cc95945f0fb8a) {
         super.readAdditionalSaveData(arg0_mea8cc95945f0fb8a);
         this.setBlockState(NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), arg0_mea8cc95945f0fb8a.getCompound("block_state")));
      }

      @Override
      public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m3c383b774c4286ee) {
         super.onSyncedDataUpdated(arg0_m3c383b774c4286ee);
         if (arg0_m3c383b774c4286ee.equals(DATA_BLOCK_STATE_ID)) {
            this.updateRenderState = true;
         }
      }

      public void setBlockState(BlockState arg0_m77974d96fc64ca35) {
         this.entityData.set(DATA_BLOCK_STATE_ID, arg0_m77974d96fc64ca35);
      }

      @Override
      protected void defineSynchedData(SynchedEntityData.Builder arg0_m5aaefe0236df50e9) {
         super.defineSynchedData(arg0_m5aaefe0236df50e9);
         arg0_m5aaefe0236df50e9.define(DATA_BLOCK_STATE_ID, Blocks.AIR.defaultBlockState());
      }

      public record BlockRenderState(BlockState blockState) {
      }
   }

   record ColorInterpolator(int previous, int current) implements Display.IntInterpolator {
      @Override
      public int get(float arg0_mb887e97b5067cf95) {
         return ARGB.lerp(arg0_mb887e97b5067cf95, this.previous, this.current);
      }
   }

   @FunctionalInterface
   public interface FloatInterpolator {
      static Display.FloatInterpolator constant(float arg0_mff1c43659f99cb80) {
         return arg1_m7d4390f30f09cd77 -> arg0_mff1c43659f99cb80;
      }

      float get(float var1);
   }

   @FunctionalInterface
   public interface GenericInterpolator<T> {
      T get(float var1);

      static <T> Display.GenericInterpolator<T> constant(T arg0_me918e02756485441) {
         return arg1_m61fef0a55a5e560b -> arg0_me918e02756485441;
      }
   }

   @FunctionalInterface
   public interface IntInterpolator {
      int get(float var1);

      static Display.IntInterpolator constant(int arg0_m76b4254a7e6a18a4) {
         return arg1_m1d7dd2f4b9a4f7dc -> arg0_m76b4254a7e6a18a4;
      }
   }

   public static class ItemDisplay extends Display {
      private static final String TAG_ITEM = "item";
      private static final String TAG_ITEM_DISPLAY = "item_display";
      private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK_ID = SynchedEntityData.defineId(
         Display.ItemDisplay.class, EntityDataSerializers.ITEM_STACK
      );
      private static final EntityDataAccessor<Byte> DATA_ITEM_DISPLAY_ID = SynchedEntityData.defineId(Display.ItemDisplay.class, EntityDataSerializers.BYTE);
      private final SlotAccess slot = SlotAccess.of(this::getItemStack, this::setItemStack);
      @Nullable
      private Display.ItemDisplay.ItemRenderState itemRenderState;

      @Override
      protected void addAdditionalSaveData(CompoundTag arg0_m29581af93cef7c73) {
         super.addAdditionalSaveData(arg0_m29581af93cef7c73);
         if (!this.getItemStack().isEmpty()) {
            arg0_m29581af93cef7c73.put("item", this.getItemStack().save(this.registryAccess()));
         }

         ItemDisplayContext.CODEC
            .encodeStart(NbtOps.INSTANCE, this.getItemTransform())
            .ifSuccess(arg1_m7279b645d7e83b76 -> arg0_m29581af93cef7c73.put("item_display", arg1_m7279b645d7e83b76));
      }

      private void setItemStack(ItemStack arg0_mbda11139a616e9d3) {
         this.entityData.set(DATA_ITEM_STACK_ID, arg0_mbda11139a616e9d3);
      }

      private void setItemTransform(ItemDisplayContext arg0_ma972437141fa97f8) {
         this.entityData.set(DATA_ITEM_DISPLAY_ID, arg0_ma972437141fa97f8.getId());
      }

      @Override
      protected void defineSynchedData(SynchedEntityData.Builder arg0_m445dd93e661f8087) {
         super.defineSynchedData(arg0_m445dd93e661f8087);
         arg0_m445dd93e661f8087.define(DATA_ITEM_STACK_ID, ItemStack.EMPTY);
         arg0_m445dd93e661f8087.define(DATA_ITEM_DISPLAY_ID, ItemDisplayContext.NONE.getId());
      }

      private ItemStack getItemStack() {
         return this.entityData.get(DATA_ITEM_STACK_ID);
      }

      @Nullable
      public Display.ItemDisplay.ItemRenderState itemRenderState() {
         return this.itemRenderState;
      }

      @Override
      protected void updateRenderSubState(boolean arg0_m1aac11962ffce38c, float arg1_m1aac11962ffce38c) {
         ItemStack local3_1_m1aac11962ffce38c = this.getItemStack();
         local3_1_m1aac11962ffce38c.setEntityRepresentation(this);
         this.itemRenderState = new Display.ItemDisplay.ItemRenderState(local3_1_m1aac11962ffce38c, this.getItemTransform());
      }

      public ItemDisplay(EntityType<?> arg0_m2c04eefdd24658f9, Level arg1_m2c04eefdd24658f9) {
         super(arg0_m2c04eefdd24658f9, arg1_m2c04eefdd24658f9);
      }

      @Override
      public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_m162197c8e779b006) {
         super.onSyncedDataUpdated(arg0_m162197c8e779b006);
         if (DATA_ITEM_STACK_ID.equals(arg0_m162197c8e779b006) || DATA_ITEM_DISPLAY_ID.equals(arg0_m162197c8e779b006)) {
            this.updateRenderState = true;
         }
      }

      @Override
      public SlotAccess getSlot(int arg0_m53198ae9a654734d) {
         return arg0_m53198ae9a654734d == 0 ? this.slot : SlotAccess.NULL;
      }

      @Override
      protected void readAdditionalSaveData(CompoundTag arg0_mf62c8affcfbc7bb8) {
         super.readAdditionalSaveData(arg0_mf62c8affcfbc7bb8);
         if (arg0_mf62c8affcfbc7bb8.contains("item")) {
            this.setItemStack(ItemStack.parse(this.registryAccess(), arg0_mf62c8affcfbc7bb8.getCompound("item")).orElse(ItemStack.EMPTY));
         } else {
            this.setItemStack(ItemStack.EMPTY);
         }

         if (arg0_mf62c8affcfbc7bb8.contains("item_display", 8)) {
            ItemDisplayContext.CODEC
               .decode(NbtOps.INSTANCE, arg0_mf62c8affcfbc7bb8.get("item_display"))
               .resultOrPartial(Util.prefix("Display entity", Display.LOGGER::error))
               .ifPresent(arg0_mc6f837d83c2d382c -> this.setItemTransform(arg0_mc6f837d83c2d382c.getFirst()));
         }
      }

      private ItemDisplayContext getItemTransform() {
         return ItemDisplayContext.BY_ID.apply(this.entityData.get(DATA_ITEM_DISPLAY_ID));
      }

      public record ItemRenderState(ItemStack itemStack, ItemDisplayContext itemTransform) {
      }
   }

   record LinearFloatInterpolator(float previous, float current) implements Display.FloatInterpolator {
      @Override
      public float get(float arg0_mef6b0ca493f9980b) {
         return Mth.lerp(arg0_mef6b0ca493f9980b, this.previous, this.current);
      }
   }

   record LinearIntInterpolator(int previous, int current) implements Display.IntInterpolator {
      @Override
      public int get(float arg0_m02a8ba04dc3484f4) {
         return Mth.lerpInt(arg0_m02a8ba04dc3484f4, this.previous, this.current);
      }
   }

   static class PosRotInterpolationTarget {
      int steps;
      final double targetX;
      final double targetY;
      final double targetZ;
      final double targetYRot;
      final double targetXRot;

      void applyTargetPosAndRot(Entity arg0_m638606adff25f1e0) {
         arg0_m638606adff25f1e0.setPos(this.targetX, this.targetY, this.targetZ);
         arg0_m638606adff25f1e0.setRot((float)this.targetYRot, (float)this.targetXRot);
      }

      PosRotInterpolationTarget(
         int arg0_m44a22508e3e451ba,
         double arg1_m44a22508e3e451ba,
         double arg2_m44a22508e3e451ba,
         double arg3_m44a22508e3e451ba,
         double arg4_m44a22508e3e451ba,
         double arg5_m44a22508e3e451ba
      ) {
         this.steps = arg0_m44a22508e3e451ba;
         this.targetX = arg1_m44a22508e3e451ba;
         this.targetY = arg2_m44a22508e3e451ba;
         this.targetZ = arg3_m44a22508e3e451ba;
         this.targetYRot = arg4_m44a22508e3e451ba;
         this.targetXRot = arg5_m44a22508e3e451ba;
      }

      void applyLerpStep(Entity arg0_m5b7ff373399b8faf) {
         arg0_m5b7ff373399b8faf.lerpPositionAndRotationStep(this.steps, this.targetX, this.targetY, this.targetZ, this.targetYRot, this.targetXRot);
      }
   }

   public record RenderState(
      Display.GenericInterpolator<Transformation> transformation,
      Display.BillboardConstraints billboardConstraints,
      int brightnessOverride,
      Display.FloatInterpolator shadowRadius,
      Display.FloatInterpolator shadowStrength,
      int glowColorOverride
   ) {
   }

   public static class TextDisplay extends Display {
      public static final String TAG_TEXT = "text";
      private static final String TAG_LINE_WIDTH = "line_width";
      private static final String TAG_TEXT_OPACITY = "text_opacity";
      private static final String TAG_BACKGROUND_COLOR = "background";
      private static final String TAG_SHADOW = "shadow";
      private static final String TAG_SEE_THROUGH = "see_through";
      private static final String TAG_USE_DEFAULT_BACKGROUND = "default_background";
      private static final String TAG_ALIGNMENT = "alignment";
      public static final byte FLAG_SHADOW = 1;
      public static final byte FLAG_SEE_THROUGH = 2;
      public static final byte FLAG_USE_DEFAULT_BACKGROUND = 4;
      public static final byte FLAG_ALIGN_LEFT = 8;
      public static final byte FLAG_ALIGN_RIGHT = 16;
      private static final byte INITIAL_TEXT_OPACITY = -1;
      public static final int INITIAL_BACKGROUND = 1073741824;
      private static final EntityDataAccessor<Component> DATA_TEXT_ID = SynchedEntityData.defineId(Display.TextDisplay.class, EntityDataSerializers.COMPONENT);
      private static final EntityDataAccessor<Integer> DATA_LINE_WIDTH_ID = SynchedEntityData.defineId(Display.TextDisplay.class, EntityDataSerializers.INT);
      private static final EntityDataAccessor<Integer> DATA_BACKGROUND_COLOR_ID = SynchedEntityData.defineId(
         Display.TextDisplay.class, EntityDataSerializers.INT
      );
      private static final EntityDataAccessor<Byte> DATA_TEXT_OPACITY_ID = SynchedEntityData.defineId(Display.TextDisplay.class, EntityDataSerializers.BYTE);
      private static final EntityDataAccessor<Byte> DATA_STYLE_FLAGS_ID = SynchedEntityData.defineId(Display.TextDisplay.class, EntityDataSerializers.BYTE);
      private static final IntSet TEXT_RENDER_STATE_IDS = IntSet.of(
         DATA_TEXT_ID.id(), DATA_LINE_WIDTH_ID.id(), DATA_BACKGROUND_COLOR_ID.id(), DATA_TEXT_OPACITY_ID.id(), DATA_STYLE_FLAGS_ID.id()
      );
      @Nullable
      private Display.TextDisplay.CachedInfo clientDisplayCache;
      @Nullable
      private Display.TextDisplay.TextRenderState textRenderState;

      private void setTextOpacity(byte arg0_m0de190039d4bf8c3) {
         this.entityData.set(DATA_TEXT_OPACITY_ID, arg0_m0de190039d4bf8c3);
      }

      private void setFlags(byte arg0_m44ac6ac30c896b71) {
         this.entityData.set(DATA_STYLE_FLAGS_ID, arg0_m44ac6ac30c896b71);
      }

      private int getLineWidth() {
         return this.entityData.get(DATA_LINE_WIDTH_ID);
      }

      @Override
      protected void defineSynchedData(SynchedEntityData.Builder arg0_ma96f8ae82eff3563) {
         super.defineSynchedData(arg0_ma96f8ae82eff3563);
         arg0_ma96f8ae82eff3563.define(DATA_TEXT_ID, Component.empty());
         arg0_ma96f8ae82eff3563.define(DATA_LINE_WIDTH_ID, 200);
         arg0_ma96f8ae82eff3563.define(DATA_BACKGROUND_COLOR_ID, 1073741824);
         arg0_ma96f8ae82eff3563.define(DATA_TEXT_OPACITY_ID, (byte)-1);
         arg0_ma96f8ae82eff3563.define(DATA_STYLE_FLAGS_ID, (byte)0);
      }

      private byte getFlags() {
         return this.entityData.get(DATA_STYLE_FLAGS_ID);
      }

      private static void storeFlag(byte arg0_m2e35e8a48b6f948d, CompoundTag arg1_m2e35e8a48b6f948d, String arg2_m2e35e8a48b6f948d, byte arg3_m2e35e8a48b6f948d) {
         arg1_m2e35e8a48b6f948d.putBoolean(arg2_m2e35e8a48b6f948d, (arg0_m2e35e8a48b6f948d & arg3_m2e35e8a48b6f948d) != 0);
      }

      private int getBackgroundColor() {
         return this.entityData.get(DATA_BACKGROUND_COLOR_ID);
      }

      private Display.TextDisplay.TextRenderState createFreshTextRenderState() {
         return new Display.TextDisplay.TextRenderState(
            this.getText(),
            this.getLineWidth(),
            Display.IntInterpolator.constant(this.getTextOpacity()),
            Display.IntInterpolator.constant(this.getBackgroundColor()),
            this.getFlags()
         );
      }

      public static Display.TextDisplay.Align getAlign(byte arg0_mad27f69fae6685f1) {
         if ((arg0_mad27f69fae6685f1 & 8) != 0) {
            return Display.TextDisplay.Align.LEFT;
         } else {
            return (arg0_mad27f69fae6685f1 & 16) != 0 ? Display.TextDisplay.Align.RIGHT : Display.TextDisplay.Align.CENTER;
         }
      }

      @Override
      protected void addAdditionalSaveData(CompoundTag arg0_m173c598ac4b015a9) {
         super.addAdditionalSaveData(arg0_m173c598ac4b015a9);
         arg0_m173c598ac4b015a9.putString("text", Component.Serializer.toJson(this.getText(), this.registryAccess()));
         arg0_m173c598ac4b015a9.putInt("line_width", this.getLineWidth());
         arg0_m173c598ac4b015a9.putInt("background", this.getBackgroundColor());
         arg0_m173c598ac4b015a9.putByte("text_opacity", this.getTextOpacity());
         byte local2_1_m173c598ac4b015a9 = this.getFlags();
         storeFlag(local2_1_m173c598ac4b015a9, arg0_m173c598ac4b015a9, "shadow", (byte)1);
         storeFlag(local2_1_m173c598ac4b015a9, arg0_m173c598ac4b015a9, "see_through", (byte)2);
         storeFlag(local2_1_m173c598ac4b015a9, arg0_m173c598ac4b015a9, "default_background", (byte)4);
         Display.TextDisplay.Align.CODEC
            .encodeStart(NbtOps.INSTANCE, getAlign(local2_1_m173c598ac4b015a9))
            .ifSuccess(arg1_m60b3d869420a7974 -> arg0_m173c598ac4b015a9.put("alignment", arg1_m60b3d869420a7974));
      }

      @Override
      protected void updateRenderSubState(boolean arg0_m9b96ace0622ec9b7, float arg1_m9b96ace0622ec9b7) {
         if (arg0_m9b96ace0622ec9b7 && this.textRenderState != null) {
            this.textRenderState = this.createInterpolatedTextRenderState(this.textRenderState, arg1_m9b96ace0622ec9b7);
         } else {
            this.textRenderState = this.createFreshTextRenderState();
         }

         this.clientDisplayCache = null;
      }

      private Component getText() {
         return this.entityData.get(DATA_TEXT_ID);
      }

      private void setText(Component arg0_mcd458409b87b5b20) {
         this.entityData.set(DATA_TEXT_ID, arg0_mcd458409b87b5b20);
      }

      private byte getTextOpacity() {
         return this.entityData.get(DATA_TEXT_OPACITY_ID);
      }

      private void setBackgroundColor(int arg0_mb164962e2cf61c74) {
         this.entityData.set(DATA_BACKGROUND_COLOR_ID, arg0_mb164962e2cf61c74);
      }

      @Nullable
      public Display.TextDisplay.TextRenderState textRenderState() {
         return this.textRenderState;
      }

      private static byte loadFlag(byte arg0_m7c7df927bed1dd8a, CompoundTag arg1_m7c7df927bed1dd8a, String arg2_m7c7df927bed1dd8a, byte arg3_m7c7df927bed1dd8a) {
         return arg1_m7c7df927bed1dd8a.getBoolean(arg2_m7c7df927bed1dd8a) ? (byte)(arg0_m7c7df927bed1dd8a | arg3_m7c7df927bed1dd8a) : arg0_m7c7df927bed1dd8a;
      }

      public Display.TextDisplay.CachedInfo cacheDisplay(Display.TextDisplay.LineSplitter arg0_m09566311e6c59453) {
         if (this.clientDisplayCache == null) {
            if (this.textRenderState != null) {
               this.clientDisplayCache = arg0_m09566311e6c59453.split(this.textRenderState.text(), this.textRenderState.lineWidth());
            } else {
               this.clientDisplayCache = new Display.TextDisplay.CachedInfo(List.of(), 0);
            }
         }

         return this.clientDisplayCache;
      }

      @Override
      public void onSyncedDataUpdated(EntityDataAccessor<?> arg0_md2838cf85fb589a3) {
         super.onSyncedDataUpdated(arg0_md2838cf85fb589a3);
         if (TEXT_RENDER_STATE_IDS.contains(arg0_md2838cf85fb589a3.id())) {
            this.updateRenderState = true;
         }
      }

      @Override
      protected void readAdditionalSaveData(CompoundTag arg0_mcaf72c8adf8cbe63) {
         super.readAdditionalSaveData(arg0_mcaf72c8adf8cbe63);
         if (arg0_mcaf72c8adf8cbe63.contains("line_width", 99)) {
            this.setLineWidth(arg0_mcaf72c8adf8cbe63.getInt("line_width"));
         }

         if (arg0_mcaf72c8adf8cbe63.contains("text_opacity", 99)) {
            this.setTextOpacity(arg0_mcaf72c8adf8cbe63.getByte("text_opacity"));
         }

         if (arg0_mcaf72c8adf8cbe63.contains("background", 99)) {
            this.setBackgroundColor(arg0_mcaf72c8adf8cbe63.getInt("background"));
         }

         byte local2_4_mcaf72c8adf8cbe63 = loadFlag((byte)0, arg0_mcaf72c8adf8cbe63, "shadow", (byte)1);
         local2_4_mcaf72c8adf8cbe63 = loadFlag(local2_4_mcaf72c8adf8cbe63, arg0_mcaf72c8adf8cbe63, "see_through", (byte)2);
         local2_4_mcaf72c8adf8cbe63 = loadFlag(local2_4_mcaf72c8adf8cbe63, arg0_mcaf72c8adf8cbe63, "default_background", (byte)4);
         Optional<Display.TextDisplay.Align> local3_5_mcaf72c8adf8cbe63 = Display.TextDisplay.Align.CODEC
            .decode(NbtOps.INSTANCE, arg0_mcaf72c8adf8cbe63.get("alignment"))
            .resultOrPartial(Util.prefix("Display entity", Display.LOGGER::error))
            .map(Pair::getFirst);
         if (local3_5_mcaf72c8adf8cbe63.isPresent()) {
            local2_4_mcaf72c8adf8cbe63 = switch ((Display.TextDisplay.Align)local3_5_mcaf72c8adf8cbe63.get()) {
               case CENTER -> local2_4_mcaf72c8adf8cbe63;
               case LEFT -> (byte)(local2_4_mcaf72c8adf8cbe63 | 8);
               case RIGHT -> (byte)(local2_4_mcaf72c8adf8cbe63 | 16);
            };
         }

         this.setFlags(local2_4_mcaf72c8adf8cbe63);
         if (arg0_mcaf72c8adf8cbe63.contains("text", 8)) {
            String local4_12_mcaf72c8adf8cbe63 = arg0_mcaf72c8adf8cbe63.getString("text");

            try {
               Component local5_13_mcaf72c8adf8cbe63 = Component.Serializer.fromJson(local4_12_mcaf72c8adf8cbe63, this.registryAccess());
               if (local5_13_mcaf72c8adf8cbe63 != null && this.level() instanceof ServerLevel local6_14_mcaf72c8adf8cbe63) {
                  CommandSourceStack local7_15_mcaf72c8adf8cbe63 = this.createCommandSourceStackForNameResolution(local6_14_mcaf72c8adf8cbe63)
                     .withPermission(2);
                  Component local8_16_mcaf72c8adf8cbe63 = ComponentUtils.updateForEntity(local7_15_mcaf72c8adf8cbe63, local5_13_mcaf72c8adf8cbe63, this, 0);
                  this.setText(local8_16_mcaf72c8adf8cbe63);
               } else {
                  this.setText(Component.empty());
               }
            } catch (Exception local5_21_mcaf72c8adf8cbe63) {
               Display.LOGGER.warn("Failed to parse display entity text {}", local4_12_mcaf72c8adf8cbe63, local5_21_mcaf72c8adf8cbe63);
            }
         }
      }

      private Display.TextDisplay.TextRenderState createInterpolatedTextRenderState(
         Display.TextDisplay.TextRenderState arg0_m331e6a43a9827d19, float arg1_m331e6a43a9827d19
      ) {
         int local3_1_m331e6a43a9827d19 = arg0_m331e6a43a9827d19.backgroundColor.get(arg1_m331e6a43a9827d19);
         int local4_2_m331e6a43a9827d19 = arg0_m331e6a43a9827d19.textOpacity.get(arg1_m331e6a43a9827d19);
         return new Display.TextDisplay.TextRenderState(
            this.getText(),
            this.getLineWidth(),
            new Display.LinearIntInterpolator(local4_2_m331e6a43a9827d19, this.getTextOpacity()),
            new Display.ColorInterpolator(local3_1_m331e6a43a9827d19, this.getBackgroundColor()),
            this.getFlags()
         );
      }

      public TextDisplay(EntityType<?> arg0_mc77a2dbda9a78c14, Level arg1_mc77a2dbda9a78c14) {
         super(arg0_mc77a2dbda9a78c14, arg1_mc77a2dbda9a78c14);
      }

      private void setLineWidth(int arg0_m81f42d60e2442efd) {
         this.entityData.set(DATA_LINE_WIDTH_ID, arg0_m81f42d60e2442efd);
      }

      public enum Align implements StringRepresentable {
         CENTER("center"),
         LEFT("left"),
         RIGHT("right");

         public static final Codec<Display.TextDisplay.Align> CODEC = StringRepresentable.fromEnum(Display.TextDisplay.Align::values);
         private final String name;

         Align(String var3) {
            this.name = var3;
         }

         @Override
         public String getSerializedName() {
            return this.name;
         }
      }

      public record CachedInfo(List<Display.TextDisplay.CachedLine> lines, int width) {
      }

      public record CachedLine(FormattedCharSequence contents, int width) {
      }

      @FunctionalInterface
      public interface LineSplitter {
         Display.TextDisplay.CachedInfo split(Component var1, int var2);
      }

      public record TextRenderState(Component text, int lineWidth, Display.IntInterpolator textOpacity, Display.IntInterpolator backgroundColor, byte flags) {
      }
   }

   record TransformationInterpolator(Transformation previous, Transformation current) implements Display.GenericInterpolator<Transformation> {
      public Transformation get(float arg0_m366b403a390484da) {
         return arg0_m366b403a390484da >= 1.0 ? this.current : this.previous.slerp(this.current, arg0_m366b403a390484da);
      }
   }
}
