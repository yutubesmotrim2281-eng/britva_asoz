package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.consume_effects.PlaySoundConsumeEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

public record Consumable(
   float consumeSeconds, ItemUseAnimation animation, Holder<SoundEvent> sound, boolean hasConsumeParticles, List<ConsumeEffect> onConsumeEffects
) {
   public static final float DEFAULT_CONSUME_SECONDS = 1.6F;
   private static final int CONSUME_EFFECTS_INTERVAL = 4;
   private static final float CONSUME_EFFECTS_START_FRACTION = 0.21875F;
   public static final Codec<Consumable> CODEC = RecordCodecBuilder.create(
      arg0_m5895b8fd4031104b -> arg0_m5895b8fd4031104b.group(
            ExtraCodecs.NON_NEGATIVE_FLOAT.optionalFieldOf("consume_seconds", 1.6F).forGetter(Consumable::consumeSeconds),
            ItemUseAnimation.CODEC.optionalFieldOf("animation", ItemUseAnimation.EAT).forGetter(Consumable::animation),
            SoundEvent.CODEC.optionalFieldOf("sound", SoundEvents.GENERIC_EAT).forGetter(Consumable::sound),
            Codec.BOOL.optionalFieldOf("has_consume_particles", true).forGetter(Consumable::hasConsumeParticles),
            ConsumeEffect.CODEC.listOf().optionalFieldOf("on_consume_effects", List.of()).forGetter(Consumable::onConsumeEffects)
         )
         .apply(arg0_m5895b8fd4031104b, Consumable::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, Consumable> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.FLOAT,
      Consumable::consumeSeconds,
      ItemUseAnimation.STREAM_CODEC,
      Consumable::animation,
      SoundEvent.STREAM_CODEC,
      Consumable::sound,
      ByteBufCodecs.BOOL,
      Consumable::hasConsumeParticles,
      ConsumeEffect.STREAM_CODEC.apply(ByteBufCodecs.list()),
      Consumable::onConsumeEffects,
      Consumable::new
   );

   public static Consumable.Builder builder() {
      return new Consumable.Builder();
   }

   public boolean shouldEmitParticlesAndSounds(int arg0_m7a4bf4fa7c9fa648) {
      int local2_1_m7a4bf4fa7c9fa648 = this.consumeTicks() - arg0_m7a4bf4fa7c9fa648;
      int local3_2_m7a4bf4fa7c9fa648 = (int)(this.consumeTicks() * 0.21875F);
      boolean local4_5_m7a4bf4fa7c9fa648 = local2_1_m7a4bf4fa7c9fa648 > local3_2_m7a4bf4fa7c9fa648;
      return local4_5_m7a4bf4fa7c9fa648 && arg0_m7a4bf4fa7c9fa648 % 4 == 0;
   }

   public ItemStack onConsume(Level arg0_m81452437ddcda62c, LivingEntity arg1_m81452437ddcda62c, ItemStack arg2_m81452437ddcda62c) {
      RandomSource local4_1_m81452437ddcda62c = arg1_m81452437ddcda62c.getRandom();
      this.emitParticlesAndSounds(local4_1_m81452437ddcda62c, arg1_m81452437ddcda62c, arg2_m81452437ddcda62c, 16);
      if (arg1_m81452437ddcda62c instanceof ServerPlayer local5_2_m81452437ddcda62c) {
         local5_2_m81452437ddcda62c.awardStat(Stats.ITEM_USED.get(arg2_m81452437ddcda62c.getItem()));
         CriteriaTriggers.CONSUME_ITEM.trigger(local5_2_m81452437ddcda62c, arg2_m81452437ddcda62c);
      }

      arg2_m81452437ddcda62c.getAllOfType(ConsumableListener.class)
         .forEach(arg3_m550c7b1ddb10a852 -> arg3_m550c7b1ddb10a852.onConsume(arg0_m81452437ddcda62c, arg1_m81452437ddcda62c, arg2_m81452437ddcda62c, this));
      if (!arg0_m81452437ddcda62c.isClientSide) {
         this.onConsumeEffects
            .forEach(arg3_m1270199db69c6355 -> arg3_m1270199db69c6355.apply(arg0_m81452437ddcda62c, arg2_m81452437ddcda62c, arg1_m81452437ddcda62c));
      }

      arg1_m81452437ddcda62c.gameEvent(this.animation == ItemUseAnimation.DRINK ? GameEvent.DRINK : GameEvent.EAT);
      arg2_m81452437ddcda62c.consume(1, arg1_m81452437ddcda62c);
      return arg2_m81452437ddcda62c;
   }

   public int consumeTicks() {
      return (int)(this.consumeSeconds * 20.0F);
   }

   public void emitParticlesAndSounds(
      RandomSource arg0_ma03d3e330a39925b, LivingEntity arg1_ma03d3e330a39925b, ItemStack arg2_ma03d3e330a39925b, int arg3_ma03d3e330a39925b
   ) {
      float local5_3_ma03d3e330a39925b = arg0_ma03d3e330a39925b.nextBoolean() ? 0.5F : 1.0F;
      float local6_4_ma03d3e330a39925b = arg0_ma03d3e330a39925b.triangle(1.0F, 0.2F);
      float local7_5_ma03d3e330a39925b = 0.5F;
      float local8_6_ma03d3e330a39925b = Mth.randomBetween(arg0_ma03d3e330a39925b, 0.9F, 1.0F);
      float local9_9_ma03d3e330a39925b = this.animation == ItemUseAnimation.DRINK ? 0.5F : local5_3_ma03d3e330a39925b;
      float local10_12_ma03d3e330a39925b = this.animation == ItemUseAnimation.DRINK ? local8_6_ma03d3e330a39925b : local6_4_ma03d3e330a39925b;
      if (this.hasConsumeParticles) {
         arg1_ma03d3e330a39925b.spawnItemParticles(arg2_ma03d3e330a39925b, arg3_ma03d3e330a39925b);
      }

      SoundEvent local11_17_ma03d3e330a39925b = arg1_ma03d3e330a39925b instanceof Consumable.OverrideConsumeSound local12_14_ma03d3e330a39925b
         ? local12_14_ma03d3e330a39925b.getConsumeSound(arg2_ma03d3e330a39925b)
         : this.sound.value();
      arg1_ma03d3e330a39925b.playSound(local11_17_ma03d3e330a39925b, local9_9_ma03d3e330a39925b, local10_12_ma03d3e330a39925b);
   }

   public boolean canConsume(LivingEntity arg0_mdedabf175e5ef2bd, ItemStack arg1_mdedabf175e5ef2bd) {
      FoodProperties local3_1_mdedabf175e5ef2bd = arg1_mdedabf175e5ef2bd.get(DataComponents.FOOD);
      return local3_1_mdedabf175e5ef2bd != null && arg0_mdedabf175e5ef2bd instanceof Player local4_2_mdedabf175e5ef2bd
         ? local4_2_mdedabf175e5ef2bd.canEat(local3_1_mdedabf175e5ef2bd.canAlwaysEat())
         : true;
   }

   public InteractionResult startConsuming(LivingEntity arg0_mfb654232f00ad064, ItemStack arg1_mfb654232f00ad064, InteractionHand arg2_mfb654232f00ad064) {
      if (!this.canConsume(arg0_mfb654232f00ad064, arg1_mfb654232f00ad064)) {
         return InteractionResult.FAIL;
      } else {
         boolean local4_4_mfb654232f00ad064 = this.consumeTicks() > 0;
         if (local4_4_mfb654232f00ad064) {
            arg0_mfb654232f00ad064.startUsingItem(arg2_mfb654232f00ad064);
            return InteractionResult.CONSUME;
         } else {
            ItemStack local5_6_mfb654232f00ad064 = this.onConsume(arg0_mfb654232f00ad064.level(), arg0_mfb654232f00ad064, arg1_mfb654232f00ad064);
            return InteractionResult.CONSUME.heldItemTransformedTo(local5_6_mfb654232f00ad064);
         }
      }
   }

   public static class Builder {
      private float consumeSeconds = 1.6F;
      private ItemUseAnimation animation = ItemUseAnimation.EAT;
      private Holder<SoundEvent> sound = SoundEvents.GENERIC_EAT;
      private boolean hasConsumeParticles = true;
      private final List<ConsumeEffect> onConsumeEffects = new ArrayList<>();

      public Consumable.Builder sound(Holder<SoundEvent> arg0_m764cc9ad1bb2056b) {
         this.sound = arg0_m764cc9ad1bb2056b;
         return this;
      }

      public Consumable.Builder consumeSeconds(float arg0_mba48b63b5a66b846) {
         this.consumeSeconds = arg0_mba48b63b5a66b846;
         return this;
      }

      public Consumable.Builder hasConsumeParticles(boolean arg0_m2752d89e641da68a) {
         this.hasConsumeParticles = arg0_m2752d89e641da68a;
         return this;
      }

      public Consumable build() {
         return new Consumable(this.consumeSeconds, this.animation, this.sound, this.hasConsumeParticles, this.onConsumeEffects);
      }

      Builder() {
      }

      public Consumable.Builder onConsume(ConsumeEffect arg0_m98c86d30c683a860) {
         this.onConsumeEffects.add(arg0_m98c86d30c683a860);
         return this;
      }

      public Consumable.Builder animation(ItemUseAnimation arg0_m1b5ec2ac6e21af74) {
         this.animation = arg0_m1b5ec2ac6e21af74;
         return this;
      }

      public Consumable.Builder soundAfterConsume(Holder<SoundEvent> arg0_m8e5dd046658b5805) {
         return this.onConsume(new PlaySoundConsumeEffect(arg0_m8e5dd046658b5805));
      }
   }

   public interface OverrideConsumeSound {
      SoundEvent getConsumeSound(ItemStack var1);
   }
}
