package net.minecraft.commands.arguments;

import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class ObjectiveCriteriaArgument implements ArgumentType<ObjectiveCriteria> {
   private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo.bar.baz", "minecraft:foo");
   public static final DynamicCommandExceptionType ERROR_INVALID_VALUE = new DynamicCommandExceptionType(
      arg0_m826c8873967c1cb9 -> Component.translatableEscape("argument.criteria.invalid", arg0_m826c8873967c1cb9)
   );

   private ObjectiveCriteriaArgument() {
   }

   public ObjectiveCriteria parse(StringReader arg0_me9657b87789a676c) throws CommandSyntaxException {
      int local2_1_me9657b87789a676c = arg0_me9657b87789a676c.getCursor();

      while (arg0_me9657b87789a676c.canRead() && arg0_me9657b87789a676c.peek() != ' ') {
         arg0_me9657b87789a676c.skip();
      }

      String local3_3_me9657b87789a676c = arg0_me9657b87789a676c.getString().substring(local2_1_me9657b87789a676c, arg0_me9657b87789a676c.getCursor());
      return ObjectiveCriteria.byName(local3_3_me9657b87789a676c).orElseThrow(() -> {
         arg0_me9657b87789a676c.setCursor(local2_1_me9657b87789a676c);
         return ERROR_INVALID_VALUE.createWithContext(arg0_me9657b87789a676c, local3_3_me9657b87789a676c);
      });
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> arg0_m42d8e0d493bdec06, SuggestionsBuilder arg1_m42d8e0d493bdec06) {
      List<String> local3_1_m42d8e0d493bdec06 = Lists.newArrayList(ObjectiveCriteria.getCustomCriteriaNames());

      for (StatType<?> local5_3_m42d8e0d493bdec06 : BuiltInRegistries.STAT_TYPE) {
         for (Object local7_5_m42d8e0d493bdec06 : local5_3_m42d8e0d493bdec06.getRegistry()) {
            String local8_6_m42d8e0d493bdec06 = this.getName(local5_3_m42d8e0d493bdec06, local7_5_m42d8e0d493bdec06);
            local3_1_m42d8e0d493bdec06.add(local8_6_m42d8e0d493bdec06);
         }
      }

      return SharedSuggestionProvider.suggest(local3_1_m42d8e0d493bdec06, arg1_m42d8e0d493bdec06);
   }

   public static ObjectiveCriteria getCriteria(CommandContext<CommandSourceStack> arg0_m180c75c237ed2689, String arg1_m180c75c237ed2689) {
      return arg0_m180c75c237ed2689.getArgument(arg1_m180c75c237ed2689, ObjectiveCriteria.class);
   }

   public static ObjectiveCriteriaArgument criteria() {
      return new ObjectiveCriteriaArgument();
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public <T> String getName(StatType<T> arg0_mf8321c2738524a1d, Object arg1_mf8321c2738524a1d) {
      return Stat.buildName(arg0_mf8321c2738524a1d, (T)arg1_mf8321c2738524a1d);
   }
}
