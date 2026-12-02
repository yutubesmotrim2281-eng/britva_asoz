package net.minecraft.world.item.consume_effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public record RemoveStatusEffectsConsumeEffect(HolderSet<MobEffect> effects) implements ConsumeEffect {
   public static final MapCodec<RemoveStatusEffectsConsumeEffect> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m7cff5bd6e9cc3751 -> arg0_m7cff5bd6e9cc3751.group(
            RegistryCodecs.homogeneousList(Registries.MOB_EFFECT).fieldOf("effects").forGetter(RemoveStatusEffectsConsumeEffect::effects)
         )
         .apply(arg0_m7cff5bd6e9cc3751, RemoveStatusEffectsConsumeEffect::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, RemoveStatusEffectsConsumeEffect> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.holderSet(Registries.MOB_EFFECT), RemoveStatusEffectsConsumeEffect::effects, RemoveStatusEffectsConsumeEffect::new
   );

   public RemoveStatusEffectsConsumeEffect(Holder<MobEffect> arg0_m8a0e3311092de9ef) {
      this(HolderSet.direct(arg0_m8a0e3311092de9ef));
   }

   @Override
   public ConsumeEffect.Type<RemoveStatusEffectsConsumeEffect> getType() {
      return ConsumeEffect.Type.REMOVE_EFFECTS;
   }

   @Override
   public boolean apply(Level arg0_m719e88c8ddf9ccd1, ItemStack arg1_m719e88c8ddf9ccd1, LivingEntity arg2_m719e88c8ddf9ccd1) {
      boolean local4_1_m719e88c8ddf9ccd1 = false;

      for (Holder<MobEffect> local6_3_m719e88c8ddf9ccd1 : this.effects) {
         if (arg2_m719e88c8ddf9ccd1.removeEffect(local6_3_m719e88c8ddf9ccd1)) {
            local4_1_m719e88c8ddf9ccd1 = true;
         }
      }

      return local4_1_m719e88c8ddf9ccd1;
   }
}
