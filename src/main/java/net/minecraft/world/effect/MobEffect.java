package net.minecraft.world.effect;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;

public class MobEffect implements FeatureElement {
   public static final Codec<Holder<MobEffect>> CODEC = BuiltInRegistries.MOB_EFFECT.holderByNameCodec();
   public static final StreamCodec<RegistryFriendlyByteBuf, Holder<MobEffect>> STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.MOB_EFFECT);
   private static final int AMBIENT_ALPHA = Mth.floor(38.25F);
   private final Map<Holder<Attribute>, MobEffect.AttributeTemplate> attributeModifiers = new Object2ObjectOpenHashMap<>();
   private final MobEffectCategory category;
   private final int color;
   private final Function<MobEffectInstance, ParticleOptions> particleFactory;
   @Nullable
   private String descriptionId;
   private int blendDurationTicks;
   private Optional<SoundEvent> soundOnAdded = Optional.empty();
   private FeatureFlagSet requiredFeatures = FeatureFlags.VANILLA_SET;

   protected String getOrCreateDescriptionId() {
      if (this.descriptionId == null) {
         this.descriptionId = Util.makeDescriptionId("effect", BuiltInRegistries.MOB_EFFECT.getKey(this));
      }

      return this.descriptionId;
   }

   public MobEffect setBlendDuration(int arg0_md151a7b306e86cb9) {
      this.blendDurationTicks = arg0_md151a7b306e86cb9;
      return this;
   }

   public void removeAttributeModifiers(AttributeMap arg0_m2a2cfb53e9d925a8) {
      for (Entry<Holder<Attribute>, MobEffect.AttributeTemplate> local3_2_m2a2cfb53e9d925a8 : this.attributeModifiers.entrySet()) {
         AttributeInstance local4_3_m2a2cfb53e9d925a8 = arg0_m2a2cfb53e9d925a8.getInstance(local3_2_m2a2cfb53e9d925a8.getKey());
         if (local4_3_m2a2cfb53e9d925a8 != null) {
            local4_3_m2a2cfb53e9d925a8.removeModifier(local3_2_m2a2cfb53e9d925a8.getValue().id());
         }
      }
   }

   public boolean isInstantenous() {
      return false;
   }

   public MobEffect addAttributeModifier(
      Holder<Attribute> arg0_m9a2f9dda65b1a7e5,
      ResourceLocation arg1_m9a2f9dda65b1a7e5,
      double arg2_m9a2f9dda65b1a7e5,
      AttributeModifier.Operation arg3_m9a2f9dda65b1a7e5
   ) {
      this.attributeModifiers
         .put(arg0_m9a2f9dda65b1a7e5, new MobEffect.AttributeTemplate(arg1_m9a2f9dda65b1a7e5, arg2_m9a2f9dda65b1a7e5, arg3_m9a2f9dda65b1a7e5));
      return this;
   }

   public boolean isBeneficial() {
      return this.category == MobEffectCategory.BENEFICIAL;
   }

   public void addAttributeModifiers(AttributeMap arg0_m234d6b38e9768bb3, int arg1_m234d6b38e9768bb3) {
      for (Entry<Holder<Attribute>, MobEffect.AttributeTemplate> local4_2_m234d6b38e9768bb3 : this.attributeModifiers.entrySet()) {
         AttributeInstance local5_3_m234d6b38e9768bb3 = arg0_m234d6b38e9768bb3.getInstance(local4_2_m234d6b38e9768bb3.getKey());
         if (local5_3_m234d6b38e9768bb3 != null) {
            local5_3_m234d6b38e9768bb3.removeModifier(local4_2_m234d6b38e9768bb3.getValue().id());
            local5_3_m234d6b38e9768bb3.addPermanentModifier(local4_2_m234d6b38e9768bb3.getValue().create(arg1_m234d6b38e9768bb3));
         }
      }
   }

   public MobEffect withSoundOnAdded(SoundEvent arg0_mc5d069bc518b2745) {
      this.soundOnAdded = Optional.of(arg0_mc5d069bc518b2745);
      return this;
   }

   public int getColor() {
      return this.color;
   }

   public void createModifiers(int arg0_m111e10fdb9048f46, BiConsumer<Holder<Attribute>, AttributeModifier> arg1_m111e10fdb9048f46) {
      this.attributeModifiers
         .forEach(
            (arg2_mdf9665bfcbba4e11, arg3_mdf9665bfcbba4e11) -> arg1_m111e10fdb9048f46.accept(
               (Holder<Attribute>)arg2_mdf9665bfcbba4e11, arg3_mdf9665bfcbba4e11.create(arg0_m111e10fdb9048f46)
            )
         );
   }

   public String getDescriptionId() {
      return this.getOrCreateDescriptionId();
   }

   protected MobEffect(MobEffectCategory arg0_m5cfd8227e44097f5, int arg1_m5cfd8227e44097f5, ParticleOptions arg2_m5cfd8227e44097f5) {
      this.category = arg0_m5cfd8227e44097f5;
      this.color = arg1_m5cfd8227e44097f5;
      this.particleFactory = arg1_m2e0197f48f2732bd -> arg2_m5cfd8227e44097f5;
   }

   public void onMobRemoved(
      ServerLevel arg0_m8e0ba6779093b78a, LivingEntity arg1_m8e0ba6779093b78a, int arg2_m8e0ba6779093b78a, Entity.RemovalReason arg3_m8e0ba6779093b78a
   ) {
   }

   public MobEffectCategory getCategory() {
      return this.category;
   }

   public ParticleOptions createParticleOptions(MobEffectInstance arg0_m5468e0003d5dabcf) {
      return this.particleFactory.apply(arg0_m5468e0003d5dabcf);
   }

   public boolean shouldApplyEffectTickThisTick(int arg0_maaf161b09eb2e648, int arg1_maaf161b09eb2e648) {
      return false;
   }

   public MobEffect requiredFeatures(FeatureFlag... arg0_m5617af48a347e2b7) {
      this.requiredFeatures = FeatureFlags.REGISTRY.subset(arg0_m5617af48a347e2b7);
      return this;
   }

   @Override
   public FeatureFlagSet requiredFeatures() {
      return this.requiredFeatures;
   }

   public boolean applyEffectTick(ServerLevel arg0_m94c527ac77ec5924, LivingEntity arg1_m94c527ac77ec5924, int arg2_m94c527ac77ec5924) {
      return true;
   }

   protected MobEffect(MobEffectCategory arg0_m5e8001e550d0a3e3, int arg1_m5e8001e550d0a3e3) {
      this.category = arg0_m5e8001e550d0a3e3;
      this.color = arg1_m5e8001e550d0a3e3;
      this.particleFactory = arg1_m7c1308f24615538d -> {
         int local2_3_m7c1308f24615538d = arg1_m7c1308f24615538d.isAmbient() ? AMBIENT_ALPHA : 255;
         return ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, ARGB.color(local2_3_m7c1308f24615538d, arg1_m5e8001e550d0a3e3));
      };
   }

   public Component getDisplayName() {
      return Component.translatable(this.getDescriptionId());
   }

   public void onEffectStarted(LivingEntity arg0_m13d35e6c5d316d3e, int arg1_m13d35e6c5d316d3e) {
   }

   public void applyInstantenousEffect(
      ServerLevel arg0_ma7c0ee71739c225f,
      @Nullable Entity arg1_ma7c0ee71739c225f,
      @Nullable Entity arg2_ma7c0ee71739c225f,
      LivingEntity arg3_ma7c0ee71739c225f,
      int arg4_ma7c0ee71739c225f,
      double arg5_ma7c0ee71739c225f
   ) {
      this.applyEffectTick(arg0_ma7c0ee71739c225f, arg3_ma7c0ee71739c225f, arg4_ma7c0ee71739c225f);
   }

   public void onMobHurt(
      ServerLevel arg0_m4d37a37d8f4dad30,
      LivingEntity arg1_m4d37a37d8f4dad30,
      int arg2_m4d37a37d8f4dad30,
      DamageSource arg3_m4d37a37d8f4dad30,
      float arg4_m4d37a37d8f4dad30
   ) {
   }

   public int getBlendDurationTicks() {
      return this.blendDurationTicks;
   }

   public void onEffectAdded(LivingEntity arg0_m1af7fed2ae16bd71, int arg1_m1af7fed2ae16bd71) {
      this.soundOnAdded
         .ifPresent(
            arg1_m3709705ddd621fd8 -> arg0_m1af7fed2ae16bd71.level()
               .playSound(
                  null,
                  arg0_m1af7fed2ae16bd71.getX(),
                  arg0_m1af7fed2ae16bd71.getY(),
                  arg0_m1af7fed2ae16bd71.getZ(),
                  arg1_m3709705ddd621fd8,
                  arg0_m1af7fed2ae16bd71.getSoundSource(),
                  1.0F,
                  1.0F
               )
         );
   }

   record AttributeTemplate(ResourceLocation id, double amount, AttributeModifier.Operation operation) {
      public AttributeModifier create(int arg0_m4b5d64964e378ee0) {
         return new AttributeModifier(this.id, this.amount * (arg0_m4b5d64964e378ee0 + 1), this.operation);
      }
   }
}
