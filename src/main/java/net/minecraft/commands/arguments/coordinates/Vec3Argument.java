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
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

public class Vec3Argument implements ArgumentType<Coordinates> {
   private static final Collection<String> EXAMPLES = Arrays.asList("0 0 0", "~ ~ ~", "^ ^ ^", "^1 ^ ^-5", "0.1 -0.5 .9", "~0.5 ~1 ~-5");
   public static final SimpleCommandExceptionType ERROR_NOT_COMPLETE = new SimpleCommandExceptionType(Component.translatable("argument.pos3d.incomplete"));
   public static final SimpleCommandExceptionType ERROR_MIXED_TYPE = new SimpleCommandExceptionType(Component.translatable("argument.pos.mixed"));
   private final boolean centerCorrect;

   public static Coordinates getCoordinates(CommandContext<CommandSourceStack> arg0_m8ab5080523b83d63, String arg1_m8ab5080523b83d63) {
      return arg0_m8ab5080523b83d63.getArgument(arg1_m8ab5080523b83d63, Coordinates.class);
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public static Vec3 getVec3(CommandContext<CommandSourceStack> arg0_md09c0fbf41c6109e, String arg1_md09c0fbf41c6109e) {
      return arg0_md09c0fbf41c6109e.getArgument(arg1_md09c0fbf41c6109e, Coordinates.class).getPosition(arg0_md09c0fbf41c6109e.getSource());
   }

   public static Vec3Argument vec3(boolean arg0_m87409f2c2d9e51db) {
      return new Vec3Argument(arg0_m87409f2c2d9e51db);
   }

   public Vec3Argument(boolean arg0_m1b028242472b58b6) {
      this.centerCorrect = arg0_m1b028242472b58b6;
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> arg0_m5b29df84dff42419, SuggestionsBuilder arg1_m5b29df84dff42419) {
      if (!(arg0_m5b29df84dff42419.getSource() instanceof SharedSuggestionProvider)) {
         return Suggestions.empty();
      }

      String local3_2_m5b29df84dff42419 = arg1_m5b29df84dff42419.getRemaining();
      Collection<SharedSuggestionProvider.TextCoordinates> local4_3_m5b29df84dff42419;
      if (!local3_2_m5b29df84dff42419.isEmpty() && local3_2_m5b29df84dff42419.charAt(0) == '^') {
         local4_3_m5b29df84dff42419 = Collections.singleton(SharedSuggestionProvider.TextCoordinates.DEFAULT_LOCAL);
      } else {
         local4_3_m5b29df84dff42419 = ((SharedSuggestionProvider)arg0_m5b29df84dff42419.getSource()).getAbsoluteCoordinates();
      }

      return SharedSuggestionProvider.suggestCoordinates(
         local3_2_m5b29df84dff42419, local4_3_m5b29df84dff42419, arg1_m5b29df84dff42419, Commands.createValidator(this::parse)
      );
   }

   public Coordinates parse(StringReader arg0_mf5d8610a9c6229c8) throws CommandSyntaxException {
      return arg0_mf5d8610a9c6229c8.canRead() && arg0_mf5d8610a9c6229c8.peek() == '^'
         ? LocalCoordinates.parse(arg0_mf5d8610a9c6229c8)
         : WorldCoordinates.parseDouble(arg0_mf5d8610a9c6229c8, this.centerCorrect);
   }

   public static Vec3Argument vec3() {
      return new Vec3Argument(true);
   }
}
