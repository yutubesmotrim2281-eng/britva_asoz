package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;

public record OminousBottleAmplifier(int value) implements TooltipProvider, ConsumableListener {
   public static final int EFFECT_DURATION = 120000;
   public static final int MIN_AMPLIFIER = 0;
   public static final int MAX_AMPLIFIER = 4;
   public static final Codec<OminousBottleAmplifier> CODEC = ExtraCodecs.intRange(0, 4).xmap(OminousBottleAmplifier::new, OminousBottleAmplifier::value);
   public static final StreamCodec<RegistryFriendlyByteBuf, OminousBottleAmplifier> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, OminousBottleAmplifier::value, OminousBottleAmplifier::new
   );

   @Override
   public void addToTooltip(Item.TooltipContext arg0_m7e53bfa7f750c72e, Consumer<Component> arg1_m7e53bfa7f750c72e, TooltipFlag arg2_m7e53bfa7f750c72e) {
      List<MobEffectInstance> local4_1_m7e53bfa7f750c72e = List.of(new MobEffectInstance(MobEffects.BAD_OMEN, 120000, this.value, false, false, true));
      PotionContents.addPotionTooltip(local4_1_m7e53bfa7f750c72e, arg1_m7e53bfa7f750c72e, 1.0F, arg0_m7e53bfa7f750c72e.tickRate());
   }

   @Override
   public void onConsume(Level arg0_m1368561253859288, LivingEntity arg1_m1368561253859288, ItemStack arg2_m1368561253859288, Consumable arg3_m1368561253859288) {
      arg1_m1368561253859288.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, 120000, this.value, false, false, true));
   }
}
