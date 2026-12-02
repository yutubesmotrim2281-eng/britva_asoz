package net.minecraft.advancements.critereon;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderGetter;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

public class CriterionValidator {
   private final ProblemReporter reporter;
   private final HolderGetter.Provider lootData;

   public void validate(List<ContextAwarePredicate> arg0_m668f9c29edef20c6, ContextKeySet arg1_m668f9c29edef20c6, String arg2_m668f9c29edef20c6) {
      for (int local4_1_m668f9c29edef20c6 = 0; local4_1_m668f9c29edef20c6 < arg0_m668f9c29edef20c6.size(); local4_1_m668f9c29edef20c6++) {
         ContextAwarePredicate local5_2_m668f9c29edef20c6 = arg0_m668f9c29edef20c6.get(local4_1_m668f9c29edef20c6);
         local5_2_m668f9c29edef20c6.validate(
            new ValidationContext(
               this.reporter.forChild(arg2_m668f9c29edef20c6 + "[" + local4_1_m668f9c29edef20c6 + "]"), arg1_m668f9c29edef20c6, this.lootData
            )
         );
      }
   }

   public void validateEntities(List<ContextAwarePredicate> arg0_mccfb77af674dfd08, String arg1_mccfb77af674dfd08) {
      this.validate(arg0_mccfb77af674dfd08, LootContextParamSets.ADVANCEMENT_ENTITY, arg1_mccfb77af674dfd08);
   }

   public void validateEntity(Optional<ContextAwarePredicate> arg0_m2375b8fb353b90de, String arg1_m2375b8fb353b90de) {
      arg0_m2375b8fb353b90de.ifPresent(arg1_m8eab333b14d2aa3f -> this.validateEntity(arg1_m8eab333b14d2aa3f, arg1_m2375b8fb353b90de));
   }

   public CriterionValidator(ProblemReporter arg0_mbb416c7a9f792213, HolderGetter.Provider arg1_mbb416c7a9f792213) {
      this.reporter = arg0_mbb416c7a9f792213;
      this.lootData = arg1_mbb416c7a9f792213;
   }

   public void validateEntity(ContextAwarePredicate arg0_meff32daaea4163d8, String arg1_meff32daaea4163d8) {
      this.validate(arg0_meff32daaea4163d8, LootContextParamSets.ADVANCEMENT_ENTITY, arg1_meff32daaea4163d8);
   }

   public void validate(ContextAwarePredicate arg0_mce190022751e6909, ContextKeySet arg1_mce190022751e6909, String arg2_mce190022751e6909) {
      arg0_mce190022751e6909.validate(new ValidationContext(this.reporter.forChild(arg2_mce190022751e6909), arg1_mce190022751e6909, this.lootData));
   }
}
