package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

public class SwizzleArgument implements ArgumentType<EnumSet<Direction.Axis>> {
   private static final Collection<String> EXAMPLES = Arrays.asList("xyz", "x");
   private static final SimpleCommandExceptionType ERROR_INVALID = new SimpleCommandExceptionType(Component.translatable("arguments.swizzle.invalid"));

   public EnumSet<Direction.Axis> parse(StringReader arg0_m1945135c74f10307) throws CommandSyntaxException {
      EnumSet<Direction.Axis> local2_1_m1945135c74f10307 = EnumSet.noneOf(Direction.Axis.class);

      while (arg0_m1945135c74f10307.canRead() && arg0_m1945135c74f10307.peek() != ' ') {
         char local3_2_m1945135c74f10307 = arg0_m1945135c74f10307.read();

         Direction.Axis local4_8_m1945135c74f10307 = switch (local3_2_m1945135c74f10307) {
            case 'x' -> Direction.Axis.X;
            case 'y' -> Direction.Axis.Y;
            case 'z' -> Direction.Axis.Z;
            default -> throw ERROR_INVALID.createWithContext(arg0_m1945135c74f10307);
         };
         if (local2_1_m1945135c74f10307.contains(local4_8_m1945135c74f10307)) {
            throw ERROR_INVALID.createWithContext(arg0_m1945135c74f10307);
         }

         local2_1_m1945135c74f10307.add(local4_8_m1945135c74f10307);
      }

      return local2_1_m1945135c74f10307;
   }

   public static SwizzleArgument swizzle() {
      return new SwizzleArgument();
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public static EnumSet<Direction.Axis> getSwizzle(CommandContext<CommandSourceStack> arg0_m2099796dae6ad5d2, String arg1_m2099796dae6ad5d2) {
      return arg0_m2099796dae6ad5d2.getArgument(arg1_m2099796dae6ad5d2, EnumSet.class);
   }
}
