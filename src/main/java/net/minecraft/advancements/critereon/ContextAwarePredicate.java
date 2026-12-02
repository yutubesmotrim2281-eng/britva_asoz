package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class ContextAwarePredicate {
   public static final Codec<ContextAwarePredicate> CODEC = LootItemCondition.DIRECT_CODEC
      .listOf()
      .xmap(ContextAwarePredicate::new, arg0_m40b4ec642d40728b -> arg0_m40b4ec642d40728b.conditions);
   private final List<LootItemCondition> conditions;
   private final Predicate<LootContext> compositePredicates;

   ContextAwarePredicate(List<LootItemCondition> arg0_mf0ac467feb1a779e) {
      this.conditions = arg0_mf0ac467feb1a779e;
      this.compositePredicates = Util.allOf(arg0_mf0ac467feb1a779e);
   }

   public boolean matches(LootContext arg0_m05e91fc35a0d696c) {
      return this.compositePredicates.test(arg0_m05e91fc35a0d696c);
   }

   public void validate(ValidationContext arg0_me641bcfd44c329ed) {
      for (int local2_1_me641bcfd44c329ed = 0; local2_1_me641bcfd44c329ed < this.conditions.size(); local2_1_me641bcfd44c329ed++) {
         LootItemCondition local3_2_me641bcfd44c329ed = this.conditions.get(local2_1_me641bcfd44c329ed);
         local3_2_me641bcfd44c329ed.validate(arg0_me641bcfd44c329ed.forChild("[" + local2_1_me641bcfd44c329ed + "]"));
      }
   }

   public static ContextAwarePredicate create(LootItemCondition... arg0_md8cf7fa175b6babb) {
      return new ContextAwarePredicate(List.of(arg0_md8cf7fa175b6babb));
   }
}
