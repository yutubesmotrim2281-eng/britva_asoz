package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Arrays;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public class RotationArgument implements ArgumentType<Coordinates> {
   private static final Collection<String> EXAMPLES = Arrays.asList("0 0", "~ ~", "~-5 ~5");
   public static final SimpleCommandExceptionType ERROR_NOT_COMPLETE = new SimpleCommandExceptionType(Component.translatable("argument.rotation.incomplete"));

   public static RotationArgument rotation() {
      return new RotationArgument();
   }

   public static Coordinates getRotation(CommandContext<CommandSourceStack> arg0_m27340502a8a79fc0, String arg1_m27340502a8a79fc0) {
      return arg0_m27340502a8a79fc0.getArgument(arg1_m27340502a8a79fc0, Coordinates.class);
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public Coordinates parse(StringReader arg0_m4776140878023dff) throws CommandSyntaxException {
      int local2_1_m4776140878023dff = arg0_m4776140878023dff.getCursor();
      if (!arg0_m4776140878023dff.canRead()) {
         throw ERROR_NOT_COMPLETE.createWithContext(arg0_m4776140878023dff);
      } else {
         WorldCoordinate local3_3_m4776140878023dff = WorldCoordinate.parseDouble(arg0_m4776140878023dff, false);
         if (arg0_m4776140878023dff.canRead() && arg0_m4776140878023dff.peek() == ' ') {
            arg0_m4776140878023dff.skip();
            WorldCoordinate local4_4_m4776140878023dff = WorldCoordinate.parseDouble(arg0_m4776140878023dff, false);
            return new WorldCoordinates(local4_4_m4776140878023dff, local3_3_m4776140878023dff, new WorldCoordinate(true, 0.0));
         } else {
            arg0_m4776140878023dff.setCursor(local2_1_m4776140878023dff);
            throw ERROR_NOT_COMPLETE.createWithContext(arg0_m4776140878023dff);
         }
      }
   }
}
