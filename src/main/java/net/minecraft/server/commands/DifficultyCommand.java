package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;

public class DifficultyCommand {
   private static final DynamicCommandExceptionType ERROR_ALREADY_DIFFICULT = new DynamicCommandExceptionType(
      var0 -> Component.translatableEscape("commands.difficulty.failure", var0)
   );

   public static int setDifficulty(CommandSourceStack var0, Difficulty var1) throws CommandSyntaxException {
      MinecraftServer var2 = var0.getServer();
      if (var2.getWorldData().getDifficulty() == var1) {
         throw ERROR_ALREADY_DIFFICULT.create(var1.getKey());
      }

      var2.setDifficulty(var1, true);
      var0.sendSuccess(() -> Component.translatable("commands.difficulty.success", var1.getDisplayName()), true);
      return 0;
   }

   public static void register(CommandDispatcher<CommandSourceStack> var0) {
      com.mojang.brigadier.builder.LiteralArgumentBuilder<net.minecraft.commands.CommandSourceStack> var1 = Commands.literal("difficulty");

      for (Difficulty var5 : Difficulty.values()) {
         var1.then(Commands.literal(var5.getKey()).executes(var1x -> setDifficulty(var1x.getSource(), var5)));
      }

      var0.register(var1.requires(var0x -> var0x.hasPermission(2)).executes(var0x -> {
         Difficulty var1x = var0x.getSource().getLevel().getDifficulty();
         var0x.getSource().sendSuccess(() -> Component.translatable("commands.difficulty.query", var1x.getDisplayName()), false);
         return var1x.getId();
      }));
   }
}
