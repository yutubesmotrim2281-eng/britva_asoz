package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

public class SaveOffCommand {
   private static final SimpleCommandExceptionType ERROR_ALREADY_OFF = new SimpleCommandExceptionType(Component.translatable("commands.save.alreadyOff"));

   public static void register(CommandDispatcher<CommandSourceStack> arg0_md16cd1f6fe710483) {
      arg0_md16cd1f6fe710483.register(
         Commands.literal("save-off").requires(arg0_mf89a4e3be3497b5b -> arg0_mf89a4e3be3497b5b.hasPermission(4)).executes(arg0_mc7402567a8022f8d -> {
            CommandSourceStack local1_1_mc7402567a8022f8d = arg0_mc7402567a8022f8d.getSource();
            boolean local2_2_mc7402567a8022f8d = false;

            for (ServerLevel local4_4_mc7402567a8022f8d : local1_1_mc7402567a8022f8d.getServer().getAllLevels()) {
               if (local4_4_mc7402567a8022f8d != null && !local4_4_mc7402567a8022f8d.noSave) {
                  local4_4_mc7402567a8022f8d.noSave = true;
                  local2_2_mc7402567a8022f8d = true;
               }
            }

            if (!local2_2_mc7402567a8022f8d) {
               throw ERROR_ALREADY_OFF.create();
            }

            local1_1_mc7402567a8022f8d.sendSuccess(() -> Component.translatable("commands.save.disabled"), true);
            return 1;
         })
      );
   }
}
