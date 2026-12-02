package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

public class SaveOnCommand {
   private static final SimpleCommandExceptionType ERROR_ALREADY_ON = new SimpleCommandExceptionType(Component.translatable("commands.save.alreadyOn"));

   public static void register(CommandDispatcher<CommandSourceStack> arg0_md52515f3a3320fe7) {
      arg0_md52515f3a3320fe7.register(
         Commands.literal("save-on").requires(arg0_mc38395f4bb07e890 -> arg0_mc38395f4bb07e890.hasPermission(4)).executes(arg0_maed626bff249d799 -> {
            CommandSourceStack local1_1_maed626bff249d799 = arg0_maed626bff249d799.getSource();
            boolean local2_2_maed626bff249d799 = false;

            for (ServerLevel local4_4_maed626bff249d799 : local1_1_maed626bff249d799.getServer().getAllLevels()) {
               if (local4_4_maed626bff249d799 != null && local4_4_maed626bff249d799.noSave) {
                  local4_4_maed626bff249d799.noSave = false;
                  local2_2_maed626bff249d799 = true;
               }
            }

            if (!local2_2_maed626bff249d799) {
               throw ERROR_ALREADY_ON.create();
            }

            local1_1_maed626bff249d799.sendSuccess(() -> Component.translatable("commands.save.enabled"), true);
            return 1;
         })
      );
   }
}
