package net.minecraft.commands.arguments;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.Heightmap;

public class HeightmapTypeArgument extends StringRepresentableArgument<Heightmap.Types> {
   private static final Codec<Heightmap.Types> LOWER_CASE_CODEC = StringRepresentable.fromEnumWithMapping(
      HeightmapTypeArgument::keptTypes, arg0_m0a8278aca2c6a114 -> arg0_m0a8278aca2c6a114.toLowerCase(Locale.ROOT)
   );

   @Override
   protected String convertId(String arg0_m6d7aefde61df49d6) {
      return arg0_m6d7aefde61df49d6.toLowerCase(Locale.ROOT);
   }

   public static HeightmapTypeArgument heightmap() {
      return new HeightmapTypeArgument();
   }

   private static Heightmap.Types[] keptTypes() {
      return Arrays.stream(Heightmap.Types.values()).filter(Heightmap.Types::keepAfterWorldgen).toArray(Heightmap.Types[]::new);
   }

   private HeightmapTypeArgument() {
      super(LOWER_CASE_CODEC, HeightmapTypeArgument::keptTypes);
   }

   public static Heightmap.Types getHeightmap(CommandContext<CommandSourceStack> arg0_m149e0df6d2650cd7, String arg1_m149e0df6d2650cd7) {
      return arg0_m149e0df6d2650cd7.getArgument(arg1_m149e0df6d2650cd7, Heightmap.Types.class);
   }
}
