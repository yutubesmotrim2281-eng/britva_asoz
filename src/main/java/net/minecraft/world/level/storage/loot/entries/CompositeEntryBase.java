package net.minecraft.world.level.storage.loot.entries;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public abstract class CompositeEntryBase extends LootPoolEntryContainer {
   protected final List<LootPoolEntryContainer> children;
   private final ComposableEntryContainer composedChildren;

   @Override
   public final boolean expand(LootContext arg0_m523725b33f37ec96, Consumer<LootPoolEntry> arg1_m523725b33f37ec96) {
      return !this.canRun(arg0_m523725b33f37ec96) ? false : this.composedChildren.expand(arg0_m523725b33f37ec96, arg1_m523725b33f37ec96);
   }

   protected abstract ComposableEntryContainer compose(List<? extends ComposableEntryContainer> var1);

   @Override
   public void validate(ValidationContext arg0_m1e63ac0577d1e168) {
      super.validate(arg0_m1e63ac0577d1e168);
      if (this.children.isEmpty()) {
         arg0_m1e63ac0577d1e168.reportProblem("Empty children list");
      }

      for (int local2_2_m1e63ac0577d1e168 = 0; local2_2_m1e63ac0577d1e168 < this.children.size(); local2_2_m1e63ac0577d1e168++) {
         this.children.get(local2_2_m1e63ac0577d1e168).validate(arg0_m1e63ac0577d1e168.forChild(".entry[" + local2_2_m1e63ac0577d1e168 + "]"));
      }
   }

   public static <T extends CompositeEntryBase> MapCodec<T> createCodec(CompositeEntryBase.CompositeEntryConstructor<T> arg0_m6be618aa94be0678) {
      return RecordCodecBuilder.mapCodec(
         arg1_md2b07c5601a9c368 -> arg1_md2b07c5601a9c368.group(
               LootPoolEntries.CODEC.listOf().optionalFieldOf("children", List.of()).forGetter(arg0_m9c3ea60db441acee -> arg0_m9c3ea60db441acee.children)
            )
            .and(commonFields(arg1_md2b07c5601a9c368).t1())
            .apply(arg1_md2b07c5601a9c368, arg0_m6be618aa94be0678::create)
      );
   }

   protected CompositeEntryBase(List<LootPoolEntryContainer> arg0_mc921c4514d75a48b, List<LootItemCondition> arg1_mc921c4514d75a48b) {
      super(arg1_mc921c4514d75a48b);
      this.children = arg0_mc921c4514d75a48b;
      this.composedChildren = this.compose(arg0_mc921c4514d75a48b);
   }

   @FunctionalInterface
   public interface CompositeEntryConstructor<T extends CompositeEntryBase> {
      T create(List<LootPoolEntryContainer> var1, List<LootItemCondition> var2);
   }
}
