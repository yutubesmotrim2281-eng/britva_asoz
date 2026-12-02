package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Arrays;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.WorldCoordinate;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class AngleArgument implements ArgumentType<AngleArgument.SingleAngle> {
   private static final Collection<String> EXAMPLES = Arrays.asList("0", "~", "~-5");
   public static final SimpleCommandExceptionType ERROR_NOT_COMPLETE = new SimpleCommandExceptionType(Component.translatable("argument.angle.incomplete"));
   public static final SimpleCommandExceptionType ERROR_INVALID_ANGLE = new SimpleCommandExceptionType(Component.translatable("argument.angle.invalid"));

   public AngleArgument.SingleAngle parse(StringReader arg0_md2b2ca6f56443758) throws CommandSyntaxException {
      if (!arg0_md2b2ca6f56443758.canRead()) {
         throw ERROR_NOT_COMPLETE.createWithContext(arg0_md2b2ca6f56443758);
      } else {
         boolean local2_2_md2b2ca6f56443758 = WorldCoordinate.isRelative(arg0_md2b2ca6f56443758);
         float local3_5_md2b2ca6f56443758 = arg0_md2b2ca6f56443758.canRead() && arg0_md2b2ca6f56443758.peek() != ' '
            ? arg0_md2b2ca6f56443758.readFloat()
            : 0.0F;
         if (!Float.isNaN(local3_5_md2b2ca6f56443758) && !Float.isInfinite(local3_5_md2b2ca6f56443758)) {
            return new AngleArgument.SingleAngle(local3_5_md2b2ca6f56443758, local2_2_md2b2ca6f56443758);
         } else {
            throw ERROR_INVALID_ANGLE.createWithContext(arg0_md2b2ca6f56443758);
         }
      }
   }

   public static AngleArgument angle() {
      return new AngleArgument();
   }

   @Override
   public Collection<String> getExamples() {
      return EXAMPLES;
   }

   public static float getAngle(CommandContext<CommandSourceStack> arg0_m8e7481b135f4787c, String arg1_m8e7481b135f4787c) {
      return arg0_m8e7481b135f4787c.getArgument(arg1_m8e7481b135f4787c, AngleArgument.SingleAngle.class).getAngle(arg0_m8e7481b135f4787c.getSource());
   }

   public static final class SingleAngle {
      private final float angle;
      private final boolean isRelative;

      public float getAngle(CommandSourceStack arg0_m3e1ff8abcd513f20) {
         return Mth.wrapDegrees(this.isRelative ? this.angle + arg0_m3e1ff8abcd513f20.getRotation().y : this.angle);
      }

      SingleAngle(float arg0_m7dfdd8112ddcc15f, boolean arg1_m7dfdd8112ddcc15f) {
         this.angle = arg0_m7dfdd8112ddcc15f;
         this.isRelative = arg1_m7dfdd8112ddcc15f;
      }
   }
}
