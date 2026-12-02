package net.minecraft.advancements.critereon;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.HolderGetter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;

public class KilledByArrowTrigger extends SimpleCriterionTrigger<KilledByArrowTrigger.TriggerInstance> {
   @Override
   public Codec<KilledByArrowTrigger.TriggerInstance> codec() {
      return KilledByArrowTrigger.TriggerInstance.CODEC;
   }

   public void trigger(ServerPlayer var1, Collection<Entity> var2, @Nullable ItemStack var3) {
      ArrayList var4 = Lists.newArrayList();
      HashSet var5 = Sets.newHashSet();

      for (Entity var7 : var2) {
         var5.add(var7.getType());
         var4.add(EntityPredicate.createContext(var1, var7));
      }

      this.trigger(var1, var3x -> var3x.matches(var4, var5.size(), var3));
   }

   public record TriggerInstance(
      Optional<ContextAwarePredicate> player, List<ContextAwarePredicate> victims, MinMaxBounds.Ints uniqueEntityTypes, Optional<ItemPredicate> firedFromWeapon
   ) implements SimpleCriterionTrigger.SimpleInstance {
      public static final Codec<KilledByArrowTrigger.TriggerInstance> CODEC = RecordCodecBuilder.create(
         arg0_mff27fc3823bfe2e7 -> arg0_mff27fc3823bfe2e7.group(
               EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(KilledByArrowTrigger.TriggerInstance::player),
               EntityPredicate.ADVANCEMENT_CODEC.listOf().optionalFieldOf("victims", List.of()).forGetter(KilledByArrowTrigger.TriggerInstance::victims),
               MinMaxBounds.Ints.CODEC
                  .optionalFieldOf("unique_entity_types", MinMaxBounds.Ints.ANY)
                  .forGetter(KilledByArrowTrigger.TriggerInstance::uniqueEntityTypes),
               ItemPredicate.CODEC.optionalFieldOf("fired_from_weapon").forGetter(KilledByArrowTrigger.TriggerInstance::firedFromWeapon)
            )
            .apply(arg0_mff27fc3823bfe2e7, KilledByArrowTrigger.TriggerInstance::new)
      );

      public static Criterion<KilledByArrowTrigger.TriggerInstance> crossbowKilled(
         HolderGetter<Item> arg0_mbda21ee75939ea5a, EntityPredicate.Builder... arg1_mbda21ee75939ea5a
      ) {
         return CriteriaTriggers.KILLED_BY_ARROW
            .createCriterion(
               new KilledByArrowTrigger.TriggerInstance(
                  Optional.empty(),
                  EntityPredicate.wrap(arg1_mbda21ee75939ea5a),
                  MinMaxBounds.Ints.ANY,
                  Optional.of(ItemPredicate.Builder.item().of(arg0_mbda21ee75939ea5a, Items.CROSSBOW).build())
               )
            );
      }

      public boolean matches(Collection<LootContext> arg0_me9daf304e7314c93, int arg1_me9daf304e7314c93, @Nullable ItemStack arg2_me9daf304e7314c93) {
         if (!this.firedFromWeapon.isPresent() || arg2_me9daf304e7314c93 != null && this.firedFromWeapon.get().test(arg2_me9daf304e7314c93)) {
            if (!this.victims.isEmpty()) {
               List<LootContext> local4_2_me9daf304e7314c93 = Lists.newArrayList(arg0_me9daf304e7314c93);

               for (ContextAwarePredicate local6_4_me9daf304e7314c93 : this.victims) {
                  boolean local7_5_me9daf304e7314c93 = false;
                  Iterator<LootContext> local8_6_me9daf304e7314c93 = local4_2_me9daf304e7314c93.iterator();

                  while (local8_6_me9daf304e7314c93.hasNext()) {
                     LootContext local9_7_me9daf304e7314c93 = local8_6_me9daf304e7314c93.next();
                     if (local6_4_me9daf304e7314c93.matches(local9_7_me9daf304e7314c93)) {
                        local8_6_me9daf304e7314c93.remove();
                        local7_5_me9daf304e7314c93 = true;
                        break;
                     }
                  }

                  if (!local7_5_me9daf304e7314c93) {
                     return false;
                  }
               }
            }

            return this.uniqueEntityTypes.matches(arg1_me9daf304e7314c93);
         } else {
            return false;
         }
      }

      @Override
      public void validate(CriterionValidator arg0_m74a89d0442479810) {
         SimpleCriterionTrigger.SimpleInstance.super.validate(arg0_m74a89d0442479810);
         arg0_m74a89d0442479810.validateEntities(this.victims, ".victims");
      }

      public static Criterion<KilledByArrowTrigger.TriggerInstance> crossbowKilled(
         HolderGetter<Item> arg0_m454971d583691666, MinMaxBounds.Ints arg1_m454971d583691666
      ) {
         return CriteriaTriggers.KILLED_BY_ARROW
            .createCriterion(
               new KilledByArrowTrigger.TriggerInstance(
                  Optional.empty(),
                  List.of(),
                  arg1_m454971d583691666,
                  Optional.of(ItemPredicate.Builder.item().of(arg0_m454971d583691666, Items.CROSSBOW).build())
               )
            );
      }
   }
}
