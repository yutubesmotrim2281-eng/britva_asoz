package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public class SetStewEffectFunction extends LootItemConditionalFunction {
   private static final Codec<List<SetStewEffectFunction.EffectEntry>> EFFECTS_LIST = SetStewEffectFunction.EffectEntry.CODEC
      .listOf()
      .validate(arg0_m8e9a3c1b06b1dec1 -> {
         Set<Holder<MobEffect>> local1_1_m8e9a3c1b06b1dec1 = new ObjectOpenHashSet<>();

         for (SetStewEffectFunction.EffectEntry local3_3_m8e9a3c1b06b1dec1 : arg0_m8e9a3c1b06b1dec1) {
            if (!local1_1_m8e9a3c1b06b1dec1.add(local3_3_m8e9a3c1b06b1dec1.effect())) {
               return DataResult.error(() -> "Encountered duplicate mob effect: '" + local3_3_m8e9a3c1b06b1dec1.effect() + "'");
            }
         }

         return DataResult.success(arg0_m8e9a3c1b06b1dec1);
      });
   public static final MapCodec<SetStewEffectFunction> CODEC = RecordCodecBuilder.mapCodec(
      arg0_m197c9ab516868671 -> commonFields(arg0_m197c9ab516868671)
         .and(EFFECTS_LIST.optionalFieldOf("effects", List.of()).forGetter(arg0_m17140e5151bc65fc -> arg0_m17140e5151bc65fc.effects))
         .apply(arg0_m197c9ab516868671, SetStewEffectFunction::new)
   );
   private final List<SetStewEffectFunction.EffectEntry> effects;

   @Override
   public LootItemFunctionType<SetStewEffectFunction> getType() {
      return LootItemFunctions.SET_STEW_EFFECT;
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return this.effects
         .stream()
         .flatMap(arg0_m42188e3115e1669a -> arg0_m42188e3115e1669a.duration().getReferencedContextParams().stream())
         .collect(ImmutableSet.toImmutableSet());
   }

   SetStewEffectFunction(List<LootItemCondition> arg0_m9b12e1903d065086, List<SetStewEffectFunction.EffectEntry> arg1_m9b12e1903d065086) {
      super(arg0_m9b12e1903d065086);
      this.effects = arg1_m9b12e1903d065086;
   }

   @Override
   public ItemStack run(ItemStack arg0_m6c6b0eecff6749c5, LootContext arg1_m6c6b0eecff6749c5) {
      if (arg0_m6c6b0eecff6749c5.is(Items.SUSPICIOUS_STEW) && !this.effects.isEmpty()) {
         SetStewEffectFunction.EffectEntry local3_1_m6c6b0eecff6749c5 = Util.getRandom(this.effects, arg1_m6c6b0eecff6749c5.getRandom());
         Holder<MobEffect> local4_2_m6c6b0eecff6749c5 = local3_1_m6c6b0eecff6749c5.effect();
         int local5_3_m6c6b0eecff6749c5 = local3_1_m6c6b0eecff6749c5.duration().getInt(arg1_m6c6b0eecff6749c5);
         if (!local4_2_m6c6b0eecff6749c5.value().isInstantenous()) {
            local5_3_m6c6b0eecff6749c5 *= 20;
         }

         SuspiciousStewEffects.Entry local6_5_m6c6b0eecff6749c5 = new SuspiciousStewEffects.Entry(local4_2_m6c6b0eecff6749c5, local5_3_m6c6b0eecff6749c5);
         arg0_m6c6b0eecff6749c5.update(
            DataComponents.SUSPICIOUS_STEW_EFFECTS, SuspiciousStewEffects.EMPTY, local6_5_m6c6b0eecff6749c5, SuspiciousStewEffects::withEffectAdded
         );
         return arg0_m6c6b0eecff6749c5;
      } else {
         return arg0_m6c6b0eecff6749c5;
      }
   }

   public static SetStewEffectFunction.Builder stewEffect() {
      return new SetStewEffectFunction.Builder();
   }

   public static class Builder extends LootItemConditionalFunction.Builder<SetStewEffectFunction.Builder> {
      private final ImmutableList.Builder<SetStewEffectFunction.EffectEntry> effects = ImmutableList.builder();

      public SetStewEffectFunction.Builder withEffect(Holder<MobEffect> var1, NumberProvider var2) {
         this.effects.add(new SetStewEffectFunction.EffectEntry(var1, var2));
         return this;
      }

      @Override
      public LootItemFunction build() {
         return new SetStewEffectFunction(this.getConditions(), this.effects.build());
      }

      protected SetStewEffectFunction.Builder getThis() {
         return this;
      }
   }

   record EffectEntry(Holder<MobEffect> effect, NumberProvider duration) {
      public static final Codec<SetStewEffectFunction.EffectEntry> CODEC = RecordCodecBuilder.create(
         var0 -> var0.group(
               MobEffect.CODEC.fieldOf("type").forGetter(SetStewEffectFunction.EffectEntry::effect),
               NumberProviders.CODEC.fieldOf("duration").forGetter(SetStewEffectFunction.EffectEntry::duration)
            )
            .apply(var0, SetStewEffectFunction.EffectEntry::new)
      );
   }
}
