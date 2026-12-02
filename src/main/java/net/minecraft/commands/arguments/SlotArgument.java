package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParserUtils;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.inventory.SlotRanges;

public class SlotArgument implements ArgumentType<Integer> {
   private static final Collection<String> EXAMPLES = Arrays.asList("container.5", "weapon");
   private static final DynamicCommandExceptionType ERROR_UNKNOWN_SLOT = new DynamicCommandExceptionType(
      arg0_mb6ba1fd50757dbb7 -> Component.translatableEscape("slot.unknown", arg0_mb6ba1fd50757dbb7)
   );
   private static final DynamicCommandExceptionType ERROR_ONLY_SINGLE_SLOT_ALLOWED = new DynamicCommandExceptionType(
      arg0_m1c716651a95848c8 -> Component.translatableEscape("slot.only_single_allowed", arg0_m1c716651a95848c8)
   );

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public Integer parse(StringReader arg0_m250b02d27e7ed8ed) throws CommandSyntaxException {
      String local2_1_m250b02d27e7ed8ed = ParserUtils.readWhile(arg0_m250b02d27e7ed8ed, arg0_mb76d5531868d73ce -> arg0_mb76d5531868d73ce != ' ');
      SlotRange local3_2_m250b02d27e7ed8ed = SlotRanges.nameToIds(local2_1_m250b02d27e7ed8ed);
      if (local3_2_m250b02d27e7ed8ed == null) {
         throw ERROR_UNKNOWN_SLOT.createWithContext(arg0_m250b02d27e7ed8ed, local2_1_m250b02d27e7ed8ed);
      } else if (local3_2_m250b02d27e7ed8ed.size() != 1) {
         throw ERROR_ONLY_SINGLE_SLOT_ALLOWED.createWithContext(arg0_m250b02d27e7ed8ed, local2_1_m250b02d27e7ed8ed);
      } else {
         return local3_2_m250b02d27e7ed8ed.slots().getInt(0);
      }
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> arg0_mca3cecb928bfc035, SuggestionsBuilder arg1_mca3cecb928bfc035) {
      return SharedSuggestionProvider.suggest(SlotRanges.singleSlotNames(), arg1_mca3cecb928bfc035);
   }

   public static int getSlot(CommandContext<CommandSourceStack> arg0_m6c402a94db3a0b32, String arg1_m6c402a94db3a0b32) {
      return arg0_m6c402a94db3a0b32.getArgument(arg1_m6c402a94db3a0b32, Integer.class);
   }

   public static SlotArgument slot() {
      return new SlotArgument();
   }
}
