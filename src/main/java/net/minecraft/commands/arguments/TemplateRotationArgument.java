package net.minecraft.commands.arguments;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.level.block.Rotation;

public class TemplateRotationArgument extends StringRepresentableArgument<Rotation> {
   public static Rotation getRotation(CommandContext<CommandSourceStack> var0, String var1) {
      return var0.getArgument(var1, Rotation.class);
   }

   public static TemplateRotationArgument templateRotation() {
      return new TemplateRotationArgument();
   }

   private TemplateRotationArgument() {
      super(Rotation.CODEC, Rotation::values);
   }
}
