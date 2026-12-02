package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public class SaveAllCommand {
   private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.save.failed"));

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m88345d769323d494) {
      arg0_m88345d769323d494.register(
         Commands.literal("save-all")
            .requires(arg0_mc316e91b0d23e4b1 -> arg0_mc316e91b0d23e4b1.hasPermission(4))
            .executes(arg0_m9ecb89d782ccc299 -> saveAll(arg0_m9ecb89d782ccc299.getSource(), false))
            .then(Commands.literal("flush").executes(arg0_mb83a065b25308404 -> saveAll(arg0_mb83a065b25308404.getSource(), true)))
      );
   }

   private static int saveAll(CommandSourceStack arg0_m8d73d77e7cbbd72f, boolean arg1_m8d73d77e7cbbd72f) throws CommandSyntaxException {
      arg0_m8d73d77e7cbbd72f.sendSuccess(() -> Component.translatable("commands.save.saving"), false);
      MinecraftServer local2_1_m8d73d77e7cbbd72f = arg0_m8d73d77e7cbbd72f.getServer();
      boolean local3_2_m8d73d77e7cbbd72f = local2_1_m8d73d77e7cbbd72f.saveEverything(true, arg1_m8d73d77e7cbbd72f, true);
      if (!local3_2_m8d73d77e7cbbd72f) {
         throw ERROR_FAILED.create();
      }

      arg0_m8d73d77e7cbbd72f.sendSuccess(() -> Component.translatable("commands.save.success"), true);
      return 1;
   }
}
