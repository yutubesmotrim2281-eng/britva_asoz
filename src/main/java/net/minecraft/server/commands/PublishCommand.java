package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameModeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.HttpUtil;
import net.minecraft.world.level.GameType;

public class PublishCommand {
   private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.publish.failed"));
   private static final DynamicCommandExceptionType ERROR_ALREADY_PUBLISHED = new DynamicCommandExceptionType(
      arg0_me65536d6f68381e0 -> Component.translatableEscape("commands.publish.alreadyPublished", arg0_me65536d6f68381e0)
   );

   public static MutableComponent getSuccessMessage(int arg0_m2d5c8f5722649b1e) {
      Component local1_1_m2d5c8f5722649b1e = ComponentUtils.copyOnClickText(String.valueOf(arg0_m2d5c8f5722649b1e));
      return Component.translatable("commands.publish.started", local1_1_m2d5c8f5722649b1e);
   }

   private static int publish(
      CommandSourceStack arg0_m245a65dc963c6397, int arg1_m245a65dc963c6397, boolean arg2_m245a65dc963c6397, @Nullable GameType arg3_m245a65dc963c6397
   ) throws CommandSyntaxException {
      if (arg0_m245a65dc963c6397.getServer().isPublished()) {
         throw ERROR_ALREADY_PUBLISHED.create(arg0_m245a65dc963c6397.getServer().getPort());
      }

      if (!arg0_m245a65dc963c6397.getServer().publishServer(arg3_m245a65dc963c6397, arg2_m245a65dc963c6397, arg1_m245a65dc963c6397)) {
         throw ERROR_FAILED.create();
      }

      arg0_m245a65dc963c6397.sendSuccess(() -> getSuccessMessage(arg1_m245a65dc963c6397), true);
      return arg1_m245a65dc963c6397;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m73cf7d984de7fed0) {
      arg0_m73cf7d984de7fed0.register(
         Commands.literal("publish")
            .requires(arg0_m87f72f25a6b34b80 -> arg0_m87f72f25a6b34b80.hasPermission(4))
            .executes(arg0_mef93841570de2985 -> publish(arg0_mef93841570de2985.getSource(), HttpUtil.getAvailablePort(), false, null))
            .then(
               Commands.argument("allowCommands", BoolArgumentType.bool())
                  .executes(
                     arg0_m2a75c9b16e7a897b -> publish(
                        arg0_m2a75c9b16e7a897b.getSource(),
                        HttpUtil.getAvailablePort(),
                        BoolArgumentType.getBool(arg0_m2a75c9b16e7a897b, "allowCommands"),
                        null
                     )
                  )
                  .then(
                     Commands.argument("gamemode", GameModeArgument.gameMode())
                        .executes(
                           arg0_m07141c989fd1f301 -> publish(
                              arg0_m07141c989fd1f301.getSource(),
                              HttpUtil.getAvailablePort(),
                              BoolArgumentType.getBool(arg0_m07141c989fd1f301, "allowCommands"),
                              GameModeArgument.getGameMode(arg0_m07141c989fd1f301, "gamemode")
                           )
                        )
                        .then(
                           Commands.argument("port", IntegerArgumentType.integer(0, 65535))
                              .executes(
                                 arg0_m0449e738d6cddfc5 -> publish(
                                    arg0_m0449e738d6cddfc5.getSource(),
                                    IntegerArgumentType.getInteger(arg0_m0449e738d6cddfc5, "port"),
                                    BoolArgumentType.getBool(arg0_m0449e738d6cddfc5, "allowCommands"),
                                    GameModeArgument.getGameMode(arg0_m0449e738d6cddfc5, "gamemode")
                                 )
                              )
                        )
                  )
            )
      );
   }
}
