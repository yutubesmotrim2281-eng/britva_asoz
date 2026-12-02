package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.IBaritoneChatControl;
import baritone.api.command.ICommand;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandNotFoundException;
import baritone.api.command.helpers.Paginator;
import baritone.api.command.helpers.TabCompleteHelper;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

public class HelpCommand extends Command {
   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "Using this command, you can view detailed help information on how to use certain commands of Baritone.",
         "",
         "Usage:",
         "> help - Lists all commands and their short descriptions.",
         "> help <command> - Displays help information on a specific command."
      );
   }

   @Override
   public String getShortDesc() {
      return "View all commands or help on specific ones";
   }

   public HelpCommand(IBaritone arg0_m4735a9033cb167a1) {
      super(arg0_m4735a9033cb167a1, "help", "?");
   }

   @Override
   public Stream<String> tabComplete(String arg0_m1819752028fc99cb, IArgConsumer arg1_m1819752028fc99cb) throws CommandException {
      return arg1_m1819752028fc99cb.hasExactlyOne()
         ? new TabCompleteHelper().addCommands(this.baritone.getCommandManager()).filterPrefix(arg1_m1819752028fc99cb.getString()).stream()
         : Stream.empty();
   }

   @Override
   public void execute(String arg0_m449d72900dd80054, IArgConsumer arg1_m449d72900dd80054) throws CommandException {
      arg1_m449d72900dd80054.requireMax(1);
      if (arg1_m449d72900dd80054.hasAny() && !arg1_m449d72900dd80054.is(Integer.class)) {
         String local3_3_m449d72900dd80054 = arg1_m449d72900dd80054.getString().toLowerCase();
         ICommand local4_4_m449d72900dd80054 = this.baritone.getCommandManager().getCommand(local3_3_m449d72900dd80054);
         if (local4_4_m449d72900dd80054 == null) {
            throw new CommandNotFoundException(local3_3_m449d72900dd80054);
         }

         this.logDirect(String.format("%s - %s", String.join(" / ", local4_4_m449d72900dd80054.getNames()), local4_4_m449d72900dd80054.getShortDesc()));
         this.logDirect("");
         local4_4_m449d72900dd80054.getLongDesc().forEach(this::logDirect);
         this.logDirect("");
         MutableComponent local5_6_m449d72900dd80054 = Component.literal("Click to return to the help menu");
         local5_6_m449d72900dd80054.setStyle(
            local5_6_m449d72900dd80054.getStyle()
               .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, IBaritoneChatControl.FORCE_COMMAND_PREFIX + arg0_m449d72900dd80054))
         );
         this.logDirect(local5_6_m449d72900dd80054);
      } else {
         Paginator.paginate(
            arg1_m449d72900dd80054,
            new Paginator<>(
               this.baritone
                  .getCommandManager()
                  .getRegistry()
                  .descendingStream()
                  .filter(arg0_m6cb160edeba4d814 -> !arg0_m6cb160edeba4d814.hiddenFromHelp())
                  .collect(Collectors.toList())
            ),
            () -> this.logDirect("All Baritone commands (clickable):"),
            arg1_m1aeb9f6393afea14 -> {
               String local2_1_m1aeb9f6393afea14 = String.join("/", arg1_m1aeb9f6393afea14.getNames());
               String local3_2_m1aeb9f6393afea14 = arg1_m1aeb9f6393afea14.getNames().get(0);
               MutableComponent local4_3_m1aeb9f6393afea14 = Component.literal(" - " + arg1_m1aeb9f6393afea14.getShortDesc());
               local4_3_m1aeb9f6393afea14.setStyle(local4_3_m1aeb9f6393afea14.getStyle().withColor(ChatFormatting.DARK_GRAY));
               MutableComponent local5_4_m1aeb9f6393afea14 = Component.literal(local2_1_m1aeb9f6393afea14);
               local5_4_m1aeb9f6393afea14.setStyle(local5_4_m1aeb9f6393afea14.getStyle().withColor(ChatFormatting.WHITE));
               MutableComponent local6_5_m1aeb9f6393afea14 = Component.literal("");
               local6_5_m1aeb9f6393afea14.setStyle(local6_5_m1aeb9f6393afea14.getStyle().withColor(ChatFormatting.GRAY));
               local6_5_m1aeb9f6393afea14.append(local5_4_m1aeb9f6393afea14);
               local6_5_m1aeb9f6393afea14.append("\n" + arg1_m1aeb9f6393afea14.getShortDesc());
               local6_5_m1aeb9f6393afea14.append("\n\nClick to view full help");
               String local7_6_m1aeb9f6393afea14 = IBaritoneChatControl.FORCE_COMMAND_PREFIX
                  + String.format("%s %s", arg0_m449d72900dd80054, arg1_m1aeb9f6393afea14.getNames().get(0));
               MutableComponent local8_7_m1aeb9f6393afea14 = Component.literal(local3_2_m1aeb9f6393afea14);
               local8_7_m1aeb9f6393afea14.setStyle(local8_7_m1aeb9f6393afea14.getStyle().withColor(ChatFormatting.GRAY));
               local8_7_m1aeb9f6393afea14.append(local4_3_m1aeb9f6393afea14);
               local8_7_m1aeb9f6393afea14.setStyle(
                  local8_7_m1aeb9f6393afea14.getStyle()
                     .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, local6_5_m1aeb9f6393afea14))
                     .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, local7_6_m1aeb9f6393afea14))
               );
               return local8_7_m1aeb9f6393afea14;
            },
            IBaritoneChatControl.FORCE_COMMAND_PREFIX + arg0_m449d72900dd80054
         );
      }
   }
}
