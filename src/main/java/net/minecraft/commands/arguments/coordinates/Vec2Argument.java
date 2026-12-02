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
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class Vec2Argument implements ArgumentType<Coordinates> {
   private static final Collection<String> EXAMPLES = Arrays.asList("0 0", "~ ~", "0.1 -0.5", "~1 ~-2");
   public static final SimpleCommandExceptionType ERROR_NOT_COMPLETE = new SimpleCommandExceptionType(Component.translatable("argument.pos2d.incomplete"));
   private final boolean centerCorrect;

   public static Vec2Argument vec2(boolean arg0_m872a555d39b45211) {
      return new Vec2Argument(arg0_m872a555d39b45211);
   }

   public Coordinates parse(StringReader arg0_m3a546fdb4658a0af) throws CommandSyntaxException {
      int local2_1_m3a546fdb4658a0af = arg0_m3a546fdb4658a0af.getCursor();
      if (!arg0_m3a546fdb4658a0af.canRead()) {
         throw ERROR_NOT_COMPLETE.createWithContext(arg0_m3a546fdb4658a0af);
      } else {
         WorldCoordinate local3_3_m3a546fdb4658a0af = WorldCoordinate.parseDouble(arg0_m3a546fdb4658a0af, this.centerCorrect);
         if (arg0_m3a546fdb4658a0af.canRead() && arg0_m3a546fdb4658a0af.peek() == ' ') {
            arg0_m3a546fdb4658a0af.skip();
            WorldCoordinate local4_4_m3a546fdb4658a0af = WorldCoordinate.parseDouble(arg0_m3a546fdb4658a0af, this.centerCorrect);
            return new WorldCoordinates(local3_3_m3a546fdb4658a0af, new WorldCoordinate(true, 0.0), local4_4_m3a546fdb4658a0af);
         } else {
            arg0_m3a546fdb4658a0af.setCursor(local2_1_m3a546fdb4658a0af);
            throw ERROR_NOT_COMPLETE.createWithContext(arg0_m3a546fdb4658a0af);
         }
      }
   }

   public Vec2Argument(boolean arg0_m01be8c85c0ad78c6) {
      this.centerCorrect = arg0_m01be8c85c0ad78c6;
   }

   public static Vec2 getVec2(CommandContext<CommandSourceStack> arg0_m91417645829aeb3a, String arg1_m91417645829aeb3a) {
      Vec3 local2_1_m91417645829aeb3a = arg0_m91417645829aeb3a.getArgument(arg1_m91417645829aeb3a, Coordinates.class)
         .getPosition(arg0_m91417645829aeb3a.getSource());
      return new Vec2((float)local2_1_m91417645829aeb3a.x, (float)local2_1_m91417645829aeb3a.z);
   }

   public static Vec2Argument vec2() {
      return new Vec2Argument(true);
   }

   @Override
   public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> arg0_mc82bedb2d2a7311e, SuggestionsBuilder arg1_mc82bedb2d2a7311e) {
      if (!(arg0_mc82bedb2d2a7311e.getSource() instanceof SharedSuggestionProvider)) {
         return Suggestions.empty();
      }

      String local3_2_mc82bedb2d2a7311e = arg1_mc82bedb2d2a7311e.getRemaining();
      Collection<SharedSuggestionProvider.TextCoordinates> local4_3_mc82bedb2d2a7311e;
      if (!local3_2_mc82bedb2d2a7311e.isEmpty() && local3_2_mc82bedb2d2a7311e.charAt(0) == '^') {
         local4_3_mc82bedb2d2a7311e = Collections.singleton(SharedSuggestionProvider.TextCoordinates.DEFAULT_LOCAL);
      } else {
         local4_3_mc82bedb2d2a7311e = ((SharedSuggestionProvider)arg0_mc82bedb2d2a7311e.getSource()).getAbsoluteCoordinates();
      }

      return SharedSuggestionProvider.suggest2DCoordinates(
         local3_2_mc82bedb2d2a7311e, local4_3_mc82bedb2d2a7311e, arg1_mc82bedb2d2a7311e, Commands.createValidator(this::parse)
      );
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }
}
