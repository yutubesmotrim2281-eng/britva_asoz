package net.minecraft.world.effect;

import com.google.common.collect.ComparisonChain;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;

public class MobEffectInstance implements Comparable<MobEffectInstance> {
   private static final Logger LOGGER = LogUtils.getLogger();
   public static final int INFINITE_DURATION = -1;
   public static final int MIN_AMPLIFIER = 0;
   public static final int MAX_AMPLIFIER = 255;
   public static final Codec<MobEffectInstance> CODEC = RecordCodecBuilder.create(
      arg0_m8b80720a6b40aa5a -> arg0_m8b80720a6b40aa5a.group(
            MobEffect.CODEC.fieldOf("id").forGetter(MobEffectInstance::getEffect), MobEffectInstance.Details.MAP_CODEC.forGetter(MobEffectInstance::asDetails)
         )
         .apply(arg0_m8b80720a6b40aa5a, MobEffectInstance::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, MobEffectInstance> STREAM_CODEC = StreamCodec.composite(
      MobEffect.STREAM_CODEC, MobEffectInstance::getEffect, MobEffectInstance.Details.STREAM_CODEC, MobEffectInstance::asDetails, MobEffectInstance::new
   );
   private final Holder<MobEffect> effect;
   private int duration;
   private int amplifier;
   private boolean ambient;
   private boolean visible;
   private boolean showIcon;
   @Nullable
   private MobEffectInstance hiddenEffect;
   private final MobEffectInstance.BlendState blendState = new MobEffectInstance.BlendState();

   public void onMobHurt(
      ServerLevel arg0_ma59433f72a11c639, LivingEntity arg1_ma59433f72a11c639, DamageSource arg2_ma59433f72a11c639, float arg3_ma59433f72a11c639
   ) {
      this.effect.value().onMobHurt(arg0_ma59433f72a11c639, arg1_ma59433f72a11c639, this.amplifier, arg2_ma59433f72a11c639, arg3_ma59433f72a11c639);
   }

   public int mapDuration(Int2IntFunction arg0_m66b8056f69cc7968) {
      return !this.isInfiniteDuration() && this.duration != 0 ? arg0_m66b8056f69cc7968.applyAsInt(this.duration) : this.duration;
   }

   public void onEffectStarted(LivingEntity arg0_mc58eea68c85b6401) {
      this.effect.value().onEffectStarted(arg0_mc58eea68c85b6401, this.amplifier);
   }

   private boolean hasRemainingDuration() {
      return this.isInfiniteDuration() || this.duration > 0;
   }

   private boolean isShorterDurationThan(MobEffectInstance arg0_mee1b2d2e012e725c) {
      return !this.isInfiniteDuration() && (this.duration < arg0_mee1b2d2e012e725c.duration || arg0_mee1b2d2e012e725c.isInfiniteDuration());
   }

   @Override
   public int hashCode() {
      int local1_1_m111f625358196ff4 = this.effect.hashCode();
      local1_1_m111f625358196ff4 = 31 * local1_1_m111f625358196ff4 + this.duration;
      local1_1_m111f625358196ff4 = 31 * local1_1_m111f625358196ff4 + this.amplifier;
      local1_1_m111f625358196ff4 = 31 * local1_1_m111f625358196ff4 + (this.ambient ? 1 : 0);
      local1_1_m111f625358196ff4 = 31 * local1_1_m111f625358196ff4 + (this.visible ? 1 : 0);
      return 31 * local1_1_m111f625358196ff4 + (this.showIcon ? 1 : 0);
   }

   public void skipBlending() {
      this.blendState.setImmediate(this);
   }

   @Override
   public boolean equals(Object arg0_m3a40ad203e2c207c) {
      if (this == arg0_m3a40ad203e2c207c) {
         return true;
      } else {
         return arg0_m3a40ad203e2c207c instanceof MobEffectInstance local2_2_m3a40ad203e2c207c
            ? this.duration == local2_2_m3a40ad203e2c207c.duration
               && this.amplifier == local2_2_m3a40ad203e2c207c.amplifier
               && this.ambient == local2_2_m3a40ad203e2c207c.ambient
               && this.visible == local2_2_m3a40ad203e2c207c.visible
               && this.showIcon == local2_2_m3a40ad203e2c207c.showIcon
               && this.effect.equals(local2_2_m3a40ad203e2c207c.effect)
            : false;
      }
   }

   public MobEffectInstance(
      Holder<MobEffect> arg0_m74cefb0ca02d8bd6,
      int arg1_m74cefb0ca02d8bd6,
      int arg2_m74cefb0ca02d8bd6,
      boolean arg3_m74cefb0ca02d8bd6,
      boolean arg4_m74cefb0ca02d8bd6,
      boolean arg5_m74cefb0ca02d8bd6,
      @Nullable MobEffectInstance arg6_m74cefb0ca02d8bd6
   ) {
      this.effect = arg0_m74cefb0ca02d8bd6;
      this.duration = arg1_m74cefb0ca02d8bd6;
      this.amplifier = Mth.clamp(arg2_m74cefb0ca02d8bd6, 0, 255);
      this.ambient = arg3_m74cefb0ca02d8bd6;
      this.visible = arg4_m74cefb0ca02d8bd6;
      this.showIcon = arg5_m74cefb0ca02d8bd6;
      this.hiddenEffect = arg6_m74cefb0ca02d8bd6;
   }

   public ParticleOptions getParticleOptions() {
      return this.effect.value().createParticleOptions(this);
   }

   public boolean isAmbient() {
      return this.ambient;
   }

   public boolean isInfiniteDuration() {
      return this.duration == -1;
   }

   public int getAmplifier() {
      return this.amplifier;
   }

   public MobEffectInstance(Holder<MobEffect> arg0_md3b0bdc6d38b2a8d) {
      this(arg0_md3b0bdc6d38b2a8d, 0, 0);
   }

   public MobEffectInstance(Holder<MobEffect> arg0_m4b65102566cd6ddf, int arg1_m4b65102566cd6ddf) {
      this(arg0_m4b65102566cd6ddf, arg1_m4b65102566cd6ddf, 0);
   }

   public void onMobRemoved(ServerLevel arg0_m68b60536e57d7bce, LivingEntity arg1_m68b60536e57d7bce, Entity.RemovalReason arg2_m68b60536e57d7bce) {
      this.effect.value().onMobRemoved(arg0_m68b60536e57d7bce, arg1_m68b60536e57d7bce, this.amplifier, arg2_m68b60536e57d7bce);
   }

   private MobEffectInstance.Details asDetails() {
      return new MobEffectInstance.Details(
         this.getAmplifier(),
         this.getDuration(),
         this.isAmbient(),
         this.isVisible(),
         this.showIcon(),
         Optional.ofNullable(this.hiddenEffect).map(MobEffectInstance::asDetails)
      );
   }

   private String describeDuration() {
      return this.isInfiniteDuration() ? "infinite" : Integer.toString(this.duration);
   }

   @Nullable
   public static MobEffectInstance load(CompoundTag arg0_ma988394e5514e650) {
      return CODEC.parse(NbtOps.INSTANCE, arg0_ma988394e5514e650).resultOrPartial(LOGGER::error).orElse(null);
   }

   public MobEffectInstance(Holder<MobEffect> arg0_maab93bcd2e6316df, int arg1_maab93bcd2e6316df, int arg2_maab93bcd2e6316df) {
      this(arg0_maab93bcd2e6316df, arg1_maab93bcd2e6316df, arg2_maab93bcd2e6316df, false, true);
   }

   public boolean endsWithin(int arg0_ma5571ccb459a70f8) {
      return !this.isInfiniteDuration() && this.duration <= arg0_ma5571ccb459a70f8;
   }

   public Holder<MobEffect> getEffect() {
      return this.effect;
   }

   public MobEffectInstance(
      Holder<MobEffect> arg0_m8cc816f6aba556dd,
      int arg1_m8cc816f6aba556dd,
      int arg2_m8cc816f6aba556dd,
      boolean arg3_m8cc816f6aba556dd,
      boolean arg4_m8cc816f6aba556dd,
      boolean arg5_m8cc816f6aba556dd
   ) {
      this(arg0_m8cc816f6aba556dd, arg1_m8cc816f6aba556dd, arg2_m8cc816f6aba556dd, arg3_m8cc816f6aba556dd, arg4_m8cc816f6aba556dd, arg5_m8cc816f6aba556dd, null);
   }

   public boolean update(MobEffectInstance arg0_mf01739365cb35202) {
      if (!this.effect.equals(arg0_mf01739365cb35202.effect)) {
         LOGGER.warn("This method should only be called for matching effects!");
      }

      boolean local2_2_mf01739365cb35202 = false;
      if (arg0_mf01739365cb35202.amplifier > this.amplifier) {
         if (arg0_mf01739365cb35202.isShorterDurationThan(this)) {
            MobEffectInstance local3_3_mf01739365cb35202 = this.hiddenEffect;
            this.hiddenEffect = new MobEffectInstance(this);
            this.hiddenEffect.hiddenEffect = local3_3_mf01739365cb35202;
         }

         this.amplifier = arg0_mf01739365cb35202.amplifier;
         this.duration = arg0_mf01739365cb35202.duration;
         local2_2_mf01739365cb35202 = true;
      } else if (this.isShorterDurationThan(arg0_mf01739365cb35202)) {
         if (arg0_mf01739365cb35202.amplifier == this.amplifier) {
            this.duration = arg0_mf01739365cb35202.duration;
            local2_2_mf01739365cb35202 = true;
         } else if (this.hiddenEffect == null) {
            this.hiddenEffect = new MobEffectInstance(arg0_mf01739365cb35202);
         } else {
            this.hiddenEffect.update(arg0_mf01739365cb35202);
         }
      }

      if (!arg0_mf01739365cb35202.ambient && this.ambient || local2_2_mf01739365cb35202) {
         this.ambient = arg0_mf01739365cb35202.ambient;
         local2_2_mf01739365cb35202 = true;
      }

      if (arg0_mf01739365cb35202.visible != this.visible) {
         this.visible = arg0_mf01739365cb35202.visible;
         local2_2_mf01739365cb35202 = true;
      }

      if (arg0_mf01739365cb35202.showIcon != this.showIcon) {
         this.showIcon = arg0_mf01739365cb35202.showIcon;
         local2_2_mf01739365cb35202 = true;
      }

      return local2_2_mf01739365cb35202;
   }

   public boolean showIcon() {
      return this.showIcon;
   }

   public int compareTo(MobEffectInstance arg0_mc178c219979809eb) {
      int local2_1_mc178c219979809eb = 32147;
      return this.getDuration() > 32147 && arg0_mc178c219979809eb.getDuration() > 32147 || this.isAmbient() && arg0_mc178c219979809eb.isAmbient()
         ? ComparisonChain.start()
            .compare(this.isAmbient(), arg0_mc178c219979809eb.isAmbient())
            .compare(this.getEffect().value().getColor(), arg0_mc178c219979809eb.getEffect().value().getColor())
            .result()
         : ComparisonChain.start()
            .compareFalseFirst(this.isAmbient(), arg0_mc178c219979809eb.isAmbient())
            .compareFalseFirst(this.isInfiniteDuration(), arg0_mc178c219979809eb.isInfiniteDuration())
            .compare(this.getDuration(), arg0_mc178c219979809eb.getDuration())
            .compare(this.getEffect().value().getColor(), arg0_mc178c219979809eb.getEffect().value().getColor())
            .result();
   }

   @Override
   public String toString() {
      String local1_1_mda80187f743e669b;
      if (this.amplifier > 0) {
         local1_1_mda80187f743e669b = this.getDescriptionId() + " x " + (this.amplifier + 1) + ", Duration: " + this.describeDuration();
      } else {
         local1_1_mda80187f743e669b = this.getDescriptionId() + ", Duration: " + this.describeDuration();
      }

      if (!this.visible) {
         local1_1_mda80187f743e669b = local1_1_mda80187f743e669b + ", Particles: false";
      }

      if (!this.showIcon) {
         local1_1_mda80187f743e669b = local1_1_mda80187f743e669b + ", Show Icon: false";
      }

      return local1_1_mda80187f743e669b;
   }

   public MobEffectInstance(MobEffectInstance arg0_m5d31a629f62965e2) {
      this.effect = arg0_m5d31a629f62965e2.effect;
      this.setDetailsFrom(arg0_m5d31a629f62965e2);
   }

   public float getBlendFactor(LivingEntity arg0_ma959747ce90511a8, float arg1_ma959747ce90511a8) {
      return this.blendState.getFactor(arg0_ma959747ce90511a8, arg1_ma959747ce90511a8);
   }

   public void onEffectAdded(LivingEntity arg0_me15cad1f8fb121c6) {
      this.effect.value().onEffectAdded(arg0_me15cad1f8fb121c6, this.amplifier);
   }

   public boolean tick(LivingEntity arg0_mb0608c282bd4af94, Runnable arg1_mb0608c282bd4af94) {
      if (this.hasRemainingDuration()) {
         int local3_3_mb0608c282bd4af94 = this.isInfiniteDuration() ? arg0_mb0608c282bd4af94.tickCount : this.duration;
         if (arg0_mb0608c282bd4af94.level() instanceof ServerLevel local4_4_mb0608c282bd4af94
            && this.effect.value().shouldApplyEffectTickThisTick(local3_3_mb0608c282bd4af94, this.amplifier)
            && !this.effect.value().applyEffectTick(local4_4_mb0608c282bd4af94, arg0_mb0608c282bd4af94, this.amplifier)) {
            arg0_mb0608c282bd4af94.removeEffect(this.effect);
         }

         this.tickDownDuration();
         if (this.duration == 0 && this.hiddenEffect != null) {
            this.setDetailsFrom(this.hiddenEffect);
            this.hiddenEffect = this.hiddenEffect.hiddenEffect;
            arg1_mb0608c282bd4af94.run();
         }
      }

      this.blendState.tick(this);
      return this.hasRemainingDuration();
   }

   public String getDescriptionId() {
      return this.effect.value().getDescriptionId();
   }

   public boolean isVisible() {
      return this.visible;
   }

   private MobEffectInstance(Holder<MobEffect> arg0_m9aa935f733cc2422, MobEffectInstance.Details arg1_m9aa935f733cc2422) {
      this(
         arg0_m9aa935f733cc2422,
         arg1_m9aa935f733cc2422.duration(),
         arg1_m9aa935f733cc2422.amplifier(),
         arg1_m9aa935f733cc2422.ambient(),
         arg1_m9aa935f733cc2422.showParticles(),
         arg1_m9aa935f733cc2422.showIcon(),
         arg1_m9aa935f733cc2422.hiddenEffect()
            .map(arg1_m25e77c923d8728d6 -> new MobEffectInstance(arg0_m9aa935f733cc2422, arg1_m25e77c923d8728d6))
            .orElse(null)
      );
   }

   public MobEffectInstance(
      Holder<MobEffect> arg0_m5e21e3429130face,
      int arg1_m5e21e3429130face,
      int arg2_m5e21e3429130face,
      boolean arg3_m5e21e3429130face,
      boolean arg4_m5e21e3429130face
   ) {
      this(arg0_m5e21e3429130face, arg1_m5e21e3429130face, arg2_m5e21e3429130face, arg3_m5e21e3429130face, arg4_m5e21e3429130face, arg4_m5e21e3429130face);
   }

   public int getDuration() {
      return this.duration;
   }

   void setDetailsFrom(MobEffectInstance arg0_md7e8a1eeb65ff988) {
      this.duration = arg0_md7e8a1eeb65ff988.duration;
      this.amplifier = arg0_md7e8a1eeb65ff988.amplifier;
      this.ambient = arg0_md7e8a1eeb65ff988.ambient;
      this.visible = arg0_md7e8a1eeb65ff988.visible;
      this.showIcon = arg0_md7e8a1eeb65ff988.showIcon;
   }

   private int tickDownDuration() {
      if (this.hiddenEffect != null) {
         this.hiddenEffect.tickDownDuration();
      }

      return this.duration = this.mapDuration(arg0_mfd8a1a5f4dcb90d5 -> arg0_mfd8a1a5f4dcb90d5 - 1);
   }

   public boolean is(Holder<MobEffect> arg0_md9cb3aaee1a1bfdb) {
      return this.effect.equals(arg0_md9cb3aaee1a1bfdb);
   }

   public void copyBlendState(MobEffectInstance arg0_m62d1bdd9d4d63b3f) {
      this.blendState.copyFrom(arg0_m62d1bdd9d4d63b3f.blendState);
   }

   public Tag save() {
      return CODEC.encodeStart(NbtOps.INSTANCE, this).getOrThrow();
   }

   static class BlendState {
      private float factor;
      private float factorPreviousFrame;

      public float getFactor(LivingEntity arg0_mfe18acd01c6a902a, float arg1_mfe18acd01c6a902a) {
         if (arg0_mfe18acd01c6a902a.isRemoved()) {
            this.factorPreviousFrame = this.factor;
         }

         return Mth.lerp(arg1_mfe18acd01c6a902a, this.factorPreviousFrame, this.factor);
      }

      private static float computeTarget(MobEffectInstance arg0_m12e8ed8f07e3cefd) {
         boolean local1_3_m12e8ed8f07e3cefd = !arg0_m12e8ed8f07e3cefd.endsWithin(getBlendDuration(arg0_m12e8ed8f07e3cefd));
         return local1_3_m12e8ed8f07e3cefd ? 1.0F : 0.0F;
      }

      public void copyFrom(MobEffectInstance.BlendState arg0_m4200804c60376a75) {
         this.factor = arg0_m4200804c60376a75.factor;
         this.factorPreviousFrame = arg0_m4200804c60376a75.factorPreviousFrame;
      }

      public void setImmediate(MobEffectInstance arg0_m2445c9cd41fc7341) {
         this.factor = computeTarget(arg0_m2445c9cd41fc7341);
         this.factorPreviousFrame = this.factor;
      }

      private static int getBlendDuration(MobEffectInstance arg0_m9868f5254e0dd10b) {
         return arg0_m9868f5254e0dd10b.getEffect().value().getBlendDurationTicks();
      }

      public void tick(MobEffectInstance arg0_mb53bc40cd021a80d) {
         this.factorPreviousFrame = this.factor;
         int local2_1_mb53bc40cd021a80d = getBlendDuration(arg0_mb53bc40cd021a80d);
         if (local2_1_mb53bc40cd021a80d == 0) {
            this.factor = 1.0F;
         } else {
            float local3_3_mb53bc40cd021a80d = computeTarget(arg0_mb53bc40cd021a80d);
            if (this.factor != local3_3_mb53bc40cd021a80d) {
               float local4_4_mb53bc40cd021a80d = 1.0F / local2_1_mb53bc40cd021a80d;
               this.factor = this.factor + Mth.clamp(local3_3_mb53bc40cd021a80d - this.factor, -local4_4_mb53bc40cd021a80d, local4_4_mb53bc40cd021a80d);
            }
         }
      }
   }

   record Details(int amplifier, int duration, boolean ambient, boolean showParticles, boolean showIcon, Optional<MobEffectInstance.Details> hiddenEffect) {
      public static final MapCodec<MobEffectInstance.Details> MAP_CODEC = MapCodec.recursive(
         "MobEffectInstance.Details",
         arg0_m9a528298f8c21110 -> RecordCodecBuilder.mapCodec(
            arg1_mfe3a083068b772dc -> arg1_mfe3a083068b772dc.group(
                  ExtraCodecs.UNSIGNED_BYTE.optionalFieldOf("amplifier", 0).forGetter(MobEffectInstance.Details::amplifier),
                  Codec.INT.optionalFieldOf("duration", 0).forGetter(MobEffectInstance.Details::duration),
                  Codec.BOOL.optionalFieldOf("ambient", false).forGetter(MobEffectInstance.Details::ambient),
                  Codec.BOOL.optionalFieldOf("show_particles", true).forGetter(MobEffectInstance.Details::showParticles),
                  Codec.BOOL.optionalFieldOf("show_icon").forGetter(arg0_m3a317db660185c63 -> Optional.of(arg0_m3a317db660185c63.showIcon())),
                  arg0_m9a528298f8c21110.optionalFieldOf("hidden_effect").forGetter(MobEffectInstance.Details::hiddenEffect)
               )
               .apply(arg1_mfe3a083068b772dc, MobEffectInstance.Details::create)
         )
      );
      public static final StreamCodec<ByteBuf, MobEffectInstance.Details> STREAM_CODEC = StreamCodec.recursive(
         arg0_m1d80aac9559b447e -> StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            MobEffectInstance.Details::amplifier,
            ByteBufCodecs.VAR_INT,
            MobEffectInstance.Details::duration,
            ByteBufCodecs.BOOL,
            MobEffectInstance.Details::ambient,
            ByteBufCodecs.BOOL,
            MobEffectInstance.Details::showParticles,
            ByteBufCodecs.BOOL,
            MobEffectInstance.Details::showIcon,
            arg0_m1d80aac9559b447e.apply(ByteBufCodecs::optional),
            MobEffectInstance.Details::hiddenEffect,
            MobEffectInstance.Details::new
         )
      );

      private static MobEffectInstance.Details create(
         int arg0_m400d2a0fae9bfd80,
         int arg1_m400d2a0fae9bfd80,
         boolean arg2_m400d2a0fae9bfd80,
         boolean arg3_m400d2a0fae9bfd80,
         Optional<Boolean> arg4_m400d2a0fae9bfd80,
         Optional<MobEffectInstance.Details> arg5_m400d2a0fae9bfd80
      ) {
         return new MobEffectInstance.Details(
            arg0_m400d2a0fae9bfd80,
            arg1_m400d2a0fae9bfd80,
            arg2_m400d2a0fae9bfd80,
            arg3_m400d2a0fae9bfd80,
            arg4_m400d2a0fae9bfd80.orElse(arg3_m400d2a0fae9bfd80),
            arg5_m400d2a0fae9bfd80
         );
      }
   }
}
