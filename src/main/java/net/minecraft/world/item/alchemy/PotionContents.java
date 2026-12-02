package net.minecraft.world.item.alchemy;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ARGB;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.ConsumableListener;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;

public record PotionContents(Optional<Holder<Potion>> potion, Optional<Integer> customColor, List<MobEffectInstance> customEffects, Optional<String> customName)
   implements ConsumableListener {
   public static final PotionContents EMPTY = new PotionContents(Optional.empty(), Optional.empty(), List.of(), Optional.empty());
   private static final Component NO_EFFECT = Component.translatable("effect.none").withStyle(ChatFormatting.GRAY);
   public static final int BASE_POTION_COLOR = -13083194;
   private static final Codec<PotionContents> FULL_CODEC = RecordCodecBuilder.create(
      arg0_mae3ac2f1c57573ae -> arg0_mae3ac2f1c57573ae.group(
            Potion.CODEC.optionalFieldOf("potion").forGetter(PotionContents::potion),
            Codec.INT.optionalFieldOf("custom_color").forGetter(PotionContents::customColor),
            MobEffectInstance.CODEC.listOf().optionalFieldOf("custom_effects", List.of()).forGetter(PotionContents::customEffects),
            Codec.STRING.optionalFieldOf("custom_name").forGetter(PotionContents::customName)
         )
         .apply(arg0_mae3ac2f1c57573ae, PotionContents::new)
   );
   public static final Codec<PotionContents> CODEC = Codec.withAlternative(FULL_CODEC, Potion.CODEC, PotionContents::new);
   public static final StreamCodec<RegistryFriendlyByteBuf, PotionContents> STREAM_CODEC = StreamCodec.composite(
      Potion.STREAM_CODEC.apply(ByteBufCodecs::optional),
      PotionContents::potion,
      ByteBufCodecs.INT.apply(ByteBufCodecs::optional),
      PotionContents::customColor,
      MobEffectInstance.STREAM_CODEC.apply(ByteBufCodecs.list()),
      PotionContents::customEffects,
      ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs::optional),
      PotionContents::customName,
      PotionContents::new
   );

   public boolean hasEffects() {
      return !this.customEffects.isEmpty() ? true : this.potion.isPresent() && !this.potion.get().value().getEffects().isEmpty();
   }

   public static void addPotionTooltip(
      Iterable<MobEffectInstance> arg0_me680ddae56b0c677,
      Consumer<Component> arg1_me680ddae56b0c677,
      float arg2_me680ddae56b0c677,
      float arg3_me680ddae56b0c677
   ) {
      List<Pair<Holder<Attribute>, AttributeModifier>> local4_1_me680ddae56b0c677 = Lists.newArrayList();
      boolean local5_2_me680ddae56b0c677 = true;

      for (MobEffectInstance local7_4_me680ddae56b0c677 : arg0_me680ddae56b0c677) {
         local5_2_me680ddae56b0c677 = false;
         MutableComponent local8_5_me680ddae56b0c677 = Component.translatable(local7_4_me680ddae56b0c677.getDescriptionId());
         Holder<MobEffect> local9_6_me680ddae56b0c677 = local7_4_me680ddae56b0c677.getEffect();
         local9_6_me680ddae56b0c677.value()
            .createModifiers(
               local7_4_me680ddae56b0c677.getAmplifier(),
               (arg1_mc831be22604008ca, arg2_mc831be22604008ca) -> local4_1_me680ddae56b0c677.add(new Pair<>(arg1_mc831be22604008ca, arg2_mc831be22604008ca))
            );
         if (local7_4_me680ddae56b0c677.getAmplifier() > 0) {
            local8_5_me680ddae56b0c677 = Component.translatable(
               "potion.withAmplifier", local8_5_me680ddae56b0c677, Component.translatable("potion.potency." + local7_4_me680ddae56b0c677.getAmplifier())
            );
         }

         if (!local7_4_me680ddae56b0c677.endsWithin(20)) {
            local8_5_me680ddae56b0c677 = Component.translatable(
               "potion.withDuration",
               local8_5_me680ddae56b0c677,
               MobEffectUtil.formatDuration(local7_4_me680ddae56b0c677, arg2_me680ddae56b0c677, arg3_me680ddae56b0c677)
            );
         }

         arg1_me680ddae56b0c677.accept(local8_5_me680ddae56b0c677.withStyle(local9_6_me680ddae56b0c677.value().getCategory().getTooltipFormatting()));
      }

      if (local5_2_me680ddae56b0c677) {
         arg1_me680ddae56b0c677.accept(NO_EFFECT);
      }

      if (!local4_1_me680ddae56b0c677.isEmpty()) {
         arg1_me680ddae56b0c677.accept(CommonComponents.EMPTY);
         arg1_me680ddae56b0c677.accept(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));

         for (Pair<Holder<Attribute>, AttributeModifier> local7_13_me680ddae56b0c677 : local4_1_me680ddae56b0c677) {
            AttributeModifier local8_14_me680ddae56b0c677 = local7_13_me680ddae56b0c677.getSecond();
            double local9_15_me680ddae56b0c677 = local8_14_me680ddae56b0c677.amount();
            double local11_16_me680ddae56b0c677;
            if (local8_14_me680ddae56b0c677.operation() != AttributeModifier.Operation.ADD_MULTIPLIED_BASE
               && local8_14_me680ddae56b0c677.operation() != AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
               local11_16_me680ddae56b0c677 = local8_14_me680ddae56b0c677.amount();
            } else {
               local11_16_me680ddae56b0c677 = local8_14_me680ddae56b0c677.amount() * 100.0;
            }

            if (local9_15_me680ddae56b0c677 > 0.0) {
               arg1_me680ddae56b0c677.accept(
                  Component.translatable(
                        "attribute.modifier.plus." + local8_14_me680ddae56b0c677.operation().id(),
                        ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(local11_16_me680ddae56b0c677),
                        Component.translatable(local7_13_me680ddae56b0c677.getFirst().value().getDescriptionId())
                     )
                     .withStyle(ChatFormatting.BLUE)
               );
            } else if (local9_15_me680ddae56b0c677 < 0.0) {
               local11_16_me680ddae56b0c677 *= -1.0;
               arg1_me680ddae56b0c677.accept(
                  Component.translatable(
                        "attribute.modifier.take." + local8_14_me680ddae56b0c677.operation().id(),
                        ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(local11_16_me680ddae56b0c677),
                        Component.translatable(local7_13_me680ddae56b0c677.getFirst().value().getDescriptionId())
                     )
                     .withStyle(ChatFormatting.RED)
               );
            }
         }
      }
   }

   public boolean is(Holder<Potion> arg0_mb09ae46cc3a089ae) {
      return this.potion.isPresent() && this.potion.get().is(arg0_mb09ae46cc3a089ae) && this.customEffects.isEmpty();
   }

   public void forEachEffect(Consumer<MobEffectInstance> arg0_maf4a2e5fb54a81aa) {
      if (this.potion.isPresent()) {
         for (MobEffectInstance local3_2_maf4a2e5fb54a81aa : this.potion.get().value().getEffects()) {
            arg0_maf4a2e5fb54a81aa.accept(new MobEffectInstance(local3_2_maf4a2e5fb54a81aa));
         }
      }

      for (MobEffectInstance local3_6_maf4a2e5fb54a81aa : this.customEffects) {
         arg0_maf4a2e5fb54a81aa.accept(new MobEffectInstance(local3_6_maf4a2e5fb54a81aa));
      }
   }

   public void addPotionTooltip(Consumer<Component> arg0_mee63ef8c0d87beb5, float arg1_mee63ef8c0d87beb5, float arg2_mee63ef8c0d87beb5) {
      addPotionTooltip(this.getAllEffects(), arg0_mee63ef8c0d87beb5, arg1_mee63ef8c0d87beb5, arg2_mee63ef8c0d87beb5);
   }

   public PotionContents(Holder<Potion> arg0_ma102729de3dcf2bf) {
      this(Optional.of(arg0_ma102729de3dcf2bf), Optional.empty(), List.of(), Optional.empty());
   }

   public Component getName(String arg0_m59bf036f547b188e) {
      String local2_1_m59bf036f547b188e = this.customName
         .or(() -> this.potion.map(arg0_m9b5247d2a82c6e5a -> arg0_m9b5247d2a82c6e5a.value().name()))
         .orElse("empty");
      return Component.translatable(arg0_m59bf036f547b188e + local2_1_m59bf036f547b188e);
   }

   public int getColorOr(int arg0_me4321fe311bd83be) {
      return this.customColor.isPresent() ? this.customColor.get() : getColorOptional(this.getAllEffects()).orElse(arg0_me4321fe311bd83be);
   }

   public Iterable<MobEffectInstance> getAllEffects() {
      if (this.potion.isEmpty()) {
         return this.customEffects;
      } else {
         return this.customEffects.isEmpty()
            ? this.potion.get().value().getEffects()
            : Iterables.concat(this.potion.get().value().getEffects(), this.customEffects);
      }
   }

   public PotionContents withPotion(Holder<Potion> arg0_m34b5e3c7e87fda44) {
      return new PotionContents(Optional.of(arg0_m34b5e3c7e87fda44), this.customColor, this.customEffects, this.customName);
   }

   public int getColor() {
      return this.getColorOr(-13083194);
   }

   public static OptionalInt getColorOptional(Iterable<MobEffectInstance> arg0_me56beab7f3cdfa61) {
      int local1_1_me56beab7f3cdfa61 = 0;
      int local2_2_me56beab7f3cdfa61 = 0;
      int local3_3_me56beab7f3cdfa61 = 0;
      int local4_4_me56beab7f3cdfa61 = 0;

      for (MobEffectInstance local6_6_me56beab7f3cdfa61 : arg0_me56beab7f3cdfa61) {
         if (local6_6_me56beab7f3cdfa61.isVisible()) {
            int local7_7_me56beab7f3cdfa61 = local6_6_me56beab7f3cdfa61.getEffect().value().getColor();
            int local8_8_me56beab7f3cdfa61 = local6_6_me56beab7f3cdfa61.getAmplifier() + 1;
            local1_1_me56beab7f3cdfa61 += local8_8_me56beab7f3cdfa61 * ARGB.red(local7_7_me56beab7f3cdfa61);
            local2_2_me56beab7f3cdfa61 += local8_8_me56beab7f3cdfa61 * ARGB.green(local7_7_me56beab7f3cdfa61);
            local3_3_me56beab7f3cdfa61 += local8_8_me56beab7f3cdfa61 * ARGB.blue(local7_7_me56beab7f3cdfa61);
            local4_4_me56beab7f3cdfa61 += local8_8_me56beab7f3cdfa61;
         }
      }

      return local4_4_me56beab7f3cdfa61 == 0
         ? OptionalInt.empty()
         : OptionalInt.of(
            ARGB.color(
               local1_1_me56beab7f3cdfa61 / local4_4_me56beab7f3cdfa61,
               local2_2_me56beab7f3cdfa61 / local4_4_me56beab7f3cdfa61,
               local3_3_me56beab7f3cdfa61 / local4_4_me56beab7f3cdfa61
            )
         );
   }

   public List<MobEffectInstance> customEffects() {
      return Lists.transform(this.customEffects, MobEffectInstance::new);
   }

   public PotionContents withEffectAdded(MobEffectInstance arg0_m435b9014e5372dfd) {
      return new PotionContents(this.potion, this.customColor, Util.copyAndAdd(this.customEffects, arg0_m435b9014e5372dfd), this.customName);
   }

   public static ItemStack createItemStack(Item arg0_ma8d69af74d95ae65, Holder<Potion> arg1_ma8d69af74d95ae65) {
      ItemStack local2_1_ma8d69af74d95ae65 = new ItemStack(arg0_ma8d69af74d95ae65);
      local2_1_ma8d69af74d95ae65.set(DataComponents.POTION_CONTENTS, new PotionContents(arg1_ma8d69af74d95ae65));
      return local2_1_ma8d69af74d95ae65;
   }

   public void applyToLivingEntity(LivingEntity arg0_mc06c3566b257b3da) {
      if (arg0_mc06c3566b257b3da.level() instanceof ServerLevel local2_1_mc06c3566b257b3da) {
         Player local3_5_mc06c3566b257b3da = arg0_mc06c3566b257b3da instanceof Player local4_2_mc06c3566b257b3da ? local4_2_mc06c3566b257b3da : null;
         this.forEachEffect(
            arg3_me99e3938fa81db08 -> {
               if (arg3_me99e3938fa81db08.getEffect().value().isInstantenous()) {
                  arg3_me99e3938fa81db08.getEffect()
                     .value()
                     .applyInstantenousEffect(
                        local2_1_mc06c3566b257b3da,
                        local3_5_mc06c3566b257b3da,
                        local3_5_mc06c3566b257b3da,
                        arg0_mc06c3566b257b3da,
                        arg3_me99e3938fa81db08.getAmplifier(),
                        1.0
                     );
               } else {
                  arg0_mc06c3566b257b3da.addEffect(arg3_me99e3938fa81db08);
               }
            }
         );
      }
   }

   @Override
   public void onConsume(Level arg0_mc380b87726fd9030, LivingEntity arg1_mc380b87726fd9030, ItemStack arg2_mc380b87726fd9030, Consumable arg3_mc380b87726fd9030) {
      this.applyToLivingEntity(arg1_mc380b87726fd9030);
   }
}
