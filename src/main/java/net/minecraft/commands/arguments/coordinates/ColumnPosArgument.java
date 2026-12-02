package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ColumnPos;

public class ColumnPosArgument implements ArgumentType<Coordinates> {
   private static final Collection<String> EXAMPLES = Arrays.asList("0 0", "~ ~", "~1 ~-2", "^ ^", "^-1 ^0");
   public static final SimpleCommandExceptionType ERROR_NOT_COMPLETE = new SimpleCommandExceptionType(Component.translatable("argument.pos2d.incomplete"));

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> arg0_m4e63cd770183e598, SuggestionsBuilder arg1_m4e63cd770183e598) {
      if (!(arg0_m4e63cd770183e598.getSource() instanceof SharedSuggestionProvider)) {
         return Suggestions.empty();
      }

      String local3_2_m4e63cd770183e598 = arg1_m4e63cd770183e598.getRemaining();
      Collection<SharedSuggestionProvider.TextCoordinates> local4_3_m4e63cd770183e598;
      if (!local3_2_m4e63cd770183e598.isEmpty() && local3_2_m4e63cd770183e598.charAt(0) == '^') {
         local4_3_m4e63cd770183e598 = Collections.singleton(SharedSuggestionProvider.TextCoordinates.DEFAULT_LOCAL);
      } else {
         local4_3_m4e63cd770183e598 = ((SharedSuggestionProvider)arg0_m4e63cd770183e598.getSource()).getRelevantCoordinates();
      }

      return SharedSuggestionProvider.suggest2DCoordinates(
         local3_2_m4e63cd770183e598, local4_3_m4e63cd770183e598, arg1_m4e63cd770183e598, Commands.createValidator(this::parse)
      );
   }

   public Coordinates parse(StringReader arg0_m7c1ece8b05b458e8) throws CommandSyntaxException {
      int local2_1_m7c1ece8b05b458e8 = arg0_m7c1ece8b05b458e8.getCursor();
      if (!arg0_m7c1ece8b05b458e8.canRead()) {
         throw ERROR_NOT_COMPLETE.createWithContext(arg0_m7c1ece8b05b458e8);
      } else {
         WorldCoordinate local3_3_m7c1ece8b05b458e8 = WorldCoordinate.parseInt(arg0_m7c1ece8b05b458e8);
         if (arg0_m7c1ece8b05b458e8.canRead() && arg0_m7c1ece8b05b458e8.peek() == ' ') {
            arg0_m7c1ece8b05b458e8.skip();
            WorldCoordinate local4_4_m7c1ece8b05b458e8 = WorldCoordinate.parseInt(arg0_m7c1ece8b05b458e8);
            return new WorldCoordinates(local3_3_m7c1ece8b05b458e8, new WorldCoordinate(true, 0.0), local4_4_m7c1ece8b05b458e8);
         } else {
            arg0_m7c1ece8b05b458e8.setCursor(local2_1_m7c1ece8b05b458e8);
            throw ERROR_NOT_COMPLETE.createWithContext(arg0_m7c1ece8b05b458e8);
         }
      }
   }

   public static ColumnPosArgument columnPos() {
      return new ColumnPosArgument();
   }

   public static ColumnPos getColumnPos(CommandContext<CommandSourceStack> arg0_m874fc00f4c1806b8, String arg1_m874fc00f4c1806b8) {
      BlockPos local2_1_m874fc00f4c1806b8 = arg0_m874fc00f4c1806b8.getArgument(arg1_m874fc00f4c1806b8, Coordinates.class)
         .getBlockPos(arg0_m874fc00f4c1806b8.getSource());
      return new ColumnPos(local2_1_m874fc00f4c1806b8.getX(), local2_1_m874fc00f4c1806b8.getZ());
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }
}
