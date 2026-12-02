package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParserUtils;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.inventory.SlotRanges;

public class SlotsArgument implements ArgumentType<SlotRange> {
   private static final Collection<String> EXAMPLES = List.of("container.*", "container.5", "weapon");
   private static final DynamicCommandExceptionType ERROR_UNKNOWN_SLOT = new DynamicCommandExceptionType(
      arg0_me01a6c2f0066d9c9 -> Component.translatableEscape("slot.unknown", arg0_me01a6c2f0066d9c9)
   );

   public SlotRange parse(StringReader arg0_m266cac7f35d46feb) throws CommandSyntaxException {
      String local2_1_m266cac7f35d46feb = ParserUtils.readWhile(arg0_m266cac7f35d46feb, arg0_mea7e6511844b8f12 -> arg0_mea7e6511844b8f12 != ' ');
      SlotRange local3_2_m266cac7f35d46feb = SlotRanges.nameToIds(local2_1_m266cac7f35d46feb);
      if (local3_2_m266cac7f35d46feb == null) {
         throw ERROR_UNKNOWN_SLOT.createWithContext(arg0_m266cac7f35d46feb, local2_1_m266cac7f35d46feb);
      } else {
         return local3_2_m266cac7f35d46feb;
      }
   }

   public static SlotsArgument slots() {
      return new SlotsArgument();
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> arg0_m0cab118d5336212f, SuggestionsBuilder arg1_m0cab118d5336212f) {
      return SharedSuggestionProvider.suggest(SlotRanges.allNames(), arg1_m0cab118d5336212f);
   }

   public static SlotRange getSlots(CommandContext<CommandSourceStack> arg0_md8508617f0d7f97e, String arg1_md8508617f0d7f97e) {
      return arg0_md8508617f0d7f97e.getArgument(arg1_md8508617f0d7f97e, SlotRange.class);
   }
}
