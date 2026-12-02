package net.minecraft.world.food;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.ConsumableListener;
import net.minecraft.world.level.Level;

public record FoodProperties(int nutrition, float saturation, boolean canAlwaysEat) implements ConsumableListener {
   public static final Codec<FoodProperties> DIRECT_CODEC = RecordCodecBuilder.create(
      arg0_mef41048aa598469c -> arg0_mef41048aa598469c.group(
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("nutrition").forGetter(FoodProperties::nutrition),
            Codec.FLOAT.fieldOf("saturation").forGetter(FoodProperties::saturation),
            Codec.BOOL.optionalFieldOf("can_always_eat", false).forGetter(FoodProperties::canAlwaysEat)
         )
         .apply(arg0_mef41048aa598469c, FoodProperties::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, FoodProperties> DIRECT_STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT,
      FoodProperties::nutrition,
      ByteBufCodecs.FLOAT,
      FoodProperties::saturation,
      ByteBufCodecs.BOOL,
      FoodProperties::canAlwaysEat,
      FoodProperties::new
   );

   @Override
   public void onConsume(Level arg0_m4b46207c44d56f13, LivingEntity arg1_m4b46207c44d56f13, ItemStack arg2_m4b46207c44d56f13, Consumable arg3_m4b46207c44d56f13) {
      RandomSource local5_1_m4b46207c44d56f13 = arg1_m4b46207c44d56f13.getRandom();
      arg0_m4b46207c44d56f13.playSound(
         null,
         arg1_m4b46207c44d56f13.getX(),
         arg1_m4b46207c44d56f13.getY(),
         arg1_m4b46207c44d56f13.getZ(),
         arg3_m4b46207c44d56f13.sound().value(),
         SoundSource.NEUTRAL,
         1.0F,
         local5_1_m4b46207c44d56f13.triangle(1.0F, 0.4F)
      );
      if (arg1_m4b46207c44d56f13 instanceof Player local6_2_m4b46207c44d56f13) {
         local6_2_m4b46207c44d56f13.getFoodData().eat(this);
         arg0_m4b46207c44d56f13.playSound(
            null,
            local6_2_m4b46207c44d56f13.getX(),
            local6_2_m4b46207c44d56f13.getY(),
            local6_2_m4b46207c44d56f13.getZ(),
            SoundEvents.PLAYER_BURP,
            SoundSource.PLAYERS,
            0.5F,
            Mth.randomBetween(local5_1_m4b46207c44d56f13, 0.9F, 1.0F)
         );
      }
   }

   public static class Builder {
      private int nutrition;
      private float saturationModifier;
      private boolean canAlwaysEat;

      public FoodProperties build() {
         float local1_1_m2acc5c1fbc230a69 = FoodConstants.saturationByModifier(this.nutrition, this.saturationModifier);
         return new FoodProperties(this.nutrition, local1_1_m2acc5c1fbc230a69, this.canAlwaysEat);
      }

      public FoodProperties.Builder nutrition(int arg0_mce59ab052812bf1c) {
         this.nutrition = arg0_mce59ab052812bf1c;
         return this;
      }

      public FoodProperties.Builder alwaysEdible() {
         this.canAlwaysEat = true;
         return this;
      }

      public FoodProperties.Builder saturationModifier(float arg0_m85cc696a9cb30ab7) {
         this.saturationModifier = arg0_m85cc696a9cb30ab7;
         return this;
      }
   }
}
