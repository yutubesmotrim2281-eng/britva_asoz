package baritone.command;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.Settings;
import baritone.api.command.IBaritoneChatControl;
import baritone.api.command.argument.ICommandArgument;
import baritone.api.command.exception.CommandNotEnoughArgumentsException;
import baritone.api.command.exception.CommandNotFoundException;
import baritone.api.command.helpers.TabCompleteHelper;
import baritone.api.command.manager.ICommandManager;
import baritone.api.event.events.ChatEvent;
import baritone.api.event.events.TabCompleteEvent;
import baritone.api.utils.Helper;
import baritone.api.utils.SettingsUtil;
import baritone.behavior.Behavior;
import baritone.command.argument.ArgConsumer;
import baritone.command.argument.CommandArguments;
import baritone.command.manager.CommandManager;
import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Tuple;

public class ExampleBaritoneControl extends Behavior implements Helper {
   private static final Settings settings = BaritoneAPI.getSettings();
   private final ICommandManager manager;

   public boolean runCommand(String arg0_mca9d4cf91fe49cf7) {
      if (arg0_mca9d4cf91fe49cf7.trim().equalsIgnoreCase("damn")) {
         this.logDirect("daniel");
         return false;
      }

      if (arg0_mca9d4cf91fe49cf7.trim().equalsIgnoreCase("orderpizza")) {
         try {
            Util.getPlatform().openUri("https://www.dominos.com/en/pages/order/");
         } catch (Exception var9) {
         }

         return false;
      } else {
         if (arg0_mca9d4cf91fe49cf7.isEmpty()) {
            return this.runCommand("help");
         }

         Tuple<String, List<ICommandArgument>> local2_8_mca9d4cf91fe49cf7 = CommandManager.expand(arg0_mca9d4cf91fe49cf7);
         String local3_9_mca9d4cf91fe49cf7 = local2_8_mca9d4cf91fe49cf7.getA();
         String local4_10_mca9d4cf91fe49cf7 = arg0_mca9d4cf91fe49cf7.substring(local2_8_mca9d4cf91fe49cf7.getA().length());
         ArgConsumer local5_11_mca9d4cf91fe49cf7 = new ArgConsumer(this.manager, local2_8_mca9d4cf91fe49cf7.getB());
         if (!local5_11_mca9d4cf91fe49cf7.hasAny()) {
            Settings.Setting local6_12_mca9d4cf91fe49cf7 = settings.byLowerName.get(local3_9_mca9d4cf91fe49cf7.toLowerCase(Locale.US));
            if (local6_12_mca9d4cf91fe49cf7 != null) {
               this.logRanCommand(local3_9_mca9d4cf91fe49cf7, local4_10_mca9d4cf91fe49cf7);
               if (local6_12_mca9d4cf91fe49cf7.getValueClass() == Boolean.class) {
                  this.manager.execute(String.format("set toggle %s", local6_12_mca9d4cf91fe49cf7.getName()));
               } else {
                  this.manager.execute(String.format("set %s", local6_12_mca9d4cf91fe49cf7.getName()));
               }

               return true;
            }
         } else if (local5_11_mca9d4cf91fe49cf7.hasExactlyOne()) {
            for (baritone.api.Settings.Setting<?> local7_18_mca9d4cf91fe49cf7 : settings.allSettings) {
               if (!local7_18_mca9d4cf91fe49cf7.isJavaOnly() && local7_18_mca9d4cf91fe49cf7.getName().equalsIgnoreCase(local2_8_mca9d4cf91fe49cf7.getA())) {
                  this.logRanCommand(local3_9_mca9d4cf91fe49cf7, local4_10_mca9d4cf91fe49cf7);

                  try {
                     this.manager.execute(String.format("set %s %s", local7_18_mca9d4cf91fe49cf7.getName(), local5_11_mca9d4cf91fe49cf7.getString()));
                  } catch (CommandNotEnoughArgumentsException var10) {
                  }

                  return true;
               }
            }
         }

         if (this.manager.getCommand(local2_8_mca9d4cf91fe49cf7.getA()) != null) {
            this.logRanCommand(local3_9_mca9d4cf91fe49cf7, local4_10_mca9d4cf91fe49cf7);
         }

         return this.manager.execute(local2_8_mca9d4cf91fe49cf7);
      }
   }

   @Override
   public void onPreTabComplete(TabCompleteEvent arg0_m7ea5f19aba6759a0) {
      if (settings.prefixControl.value) {
         String local2_2_m7ea5f19aba6759a0 = arg0_m7ea5f19aba6759a0.prefix;
         String local3_3_m7ea5f19aba6759a0 = settings.prefix.value;
         if (local2_2_m7ea5f19aba6759a0.startsWith(local3_3_m7ea5f19aba6759a0)) {
            String local4_5_m7ea5f19aba6759a0 = local2_2_m7ea5f19aba6759a0.substring(local3_3_m7ea5f19aba6759a0.length());
            List<ICommandArgument> local5_6_m7ea5f19aba6759a0 = CommandArguments.from(local4_5_m7ea5f19aba6759a0, true);
            Stream<String> local6_7_m7ea5f19aba6759a0 = this.tabComplete(local4_5_m7ea5f19aba6759a0);
            if (local5_6_m7ea5f19aba6759a0.size() == 1) {
               local6_7_m7ea5f19aba6759a0 = local6_7_m7ea5f19aba6759a0.map(arg1_ma002987f695d4503 -> local3_3_m7ea5f19aba6759a0 + arg1_ma002987f695d4503);
            }

            arg0_m7ea5f19aba6759a0.completions = local6_7_m7ea5f19aba6759a0.toArray(String[]::new);
         }
      }
   }

   public Stream<String> tabComplete(String arg0_mb2751b4c4a8f541b) {
      try {
         List<ICommandArgument> local2_1_mb2751b4c4a8f541b = CommandArguments.from(arg0_mb2751b4c4a8f541b, true);
         ArgConsumer local3_2_mb2751b4c4a8f541b = new ArgConsumer(this.manager, local2_1_mb2751b4c4a8f541b);
         if (local3_2_mb2751b4c4a8f541b.hasAtMost(2)) {
            if (local3_2_mb2751b4c4a8f541b.hasExactly(1)) {
               return new TabCompleteHelper().addCommands(this.manager).addSettings().filterPrefix(local3_2_mb2751b4c4a8f541b.getString()).stream();
            }

            Settings.Setting local4_5_mb2751b4c4a8f541b = settings.byLowerName.get(local3_2_mb2751b4c4a8f541b.getString().toLowerCase(Locale.US));
            if (local4_5_mb2751b4c4a8f541b != null && !local4_5_mb2751b4c4a8f541b.isJavaOnly()) {
               if (local4_5_mb2751b4c4a8f541b.getValueClass() == Boolean.class) {
                  TabCompleteHelper local5_6_mb2751b4c4a8f541b = new TabCompleteHelper();
                  if ((Boolean)local4_5_mb2751b4c4a8f541b.value) {
                     local5_6_mb2751b4c4a8f541b.append("true", "false");
                  } else {
                     local5_6_mb2751b4c4a8f541b.append("false", "true");
                  }

                  return local5_6_mb2751b4c4a8f541b.filterPrefix(local3_2_mb2751b4c4a8f541b.getString()).stream();
               }

               return Stream.of(SettingsUtil.settingValueToString(local4_5_mb2751b4c4a8f541b));
            }
         }

         return this.manager.tabComplete(arg0_mb2751b4c4a8f541b);
      } catch (CommandNotEnoughArgumentsException local2_15_mb2751b4c4a8f541b) {
         return Stream.empty();
      }
   }

   @Override
   public void onSendChatMessage(ChatEvent arg0_m069c7a17f38a63d2) {
      String local2_1_m069c7a17f38a63d2 = arg0_m069c7a17f38a63d2.getMessage();
      String local3_2_m069c7a17f38a63d2 = settings.prefix.value;
      boolean local4_3_m069c7a17f38a63d2 = local2_1_m069c7a17f38a63d2.startsWith(IBaritoneChatControl.FORCE_COMMAND_PREFIX);
      if ((!settings.prefixControl.value || !local2_1_m069c7a17f38a63d2.startsWith(local3_2_m069c7a17f38a63d2)) && !local4_3_m069c7a17f38a63d2) {
         if ((settings.chatControl.value || settings.chatControlAnyway.value) && this.runCommand(local2_1_m069c7a17f38a63d2)) {
            arg0_m069c7a17f38a63d2.cancel();
         }
      } else {
         arg0_m069c7a17f38a63d2.cancel();
         String local5_8_m069c7a17f38a63d2 = local2_1_m069c7a17f38a63d2.substring(
            local4_3_m069c7a17f38a63d2 ? IBaritoneChatControl.FORCE_COMMAND_PREFIX.length() : local3_2_m069c7a17f38a63d2.length()
         );
         if (!this.runCommand(local5_8_m069c7a17f38a63d2) && !local5_8_m069c7a17f38a63d2.trim().isEmpty()) {
            new CommandNotFoundException(CommandManager.expand(local5_8_m069c7a17f38a63d2).getA()).handle(null, null);
         }
      }
   }

   public ExampleBaritoneControl(Baritone arg0_m7b511634d0e5f9ea) {
      super(arg0_m7b511634d0e5f9ea);
      this.manager = arg0_m7b511634d0e5f9ea.getCommandManager();
   }

   private void logRanCommand(String arg0_m4515a4708bead0ba, String arg1_m4515a4708bead0ba) {
      if (settings.echoCommands.value) {
         String local3_1_m4515a4708bead0ba = arg0_m4515a4708bead0ba + arg1_m4515a4708bead0ba;
         String local4_4_m4515a4708bead0ba = settings.censorRanCommands.value ? arg0_m4515a4708bead0ba + " ..." : local3_1_m4515a4708bead0ba;
         MutableComponent local5_5_m4515a4708bead0ba = Component.literal(String.format("> %s", local4_4_m4515a4708bead0ba));
         local5_5_m4515a4708bead0ba.setStyle(
            local5_5_m4515a4708bead0ba.getStyle()
               .withColor(ChatFormatting.WHITE)
               .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Click to rerun command")))
               .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, IBaritoneChatControl.FORCE_COMMAND_PREFIX + local3_1_m4515a4708bead0ba))
         );
         this.logDirect(local5_5_m4515a4708bead0ba);
      }
   }

   @Override
   public BotSession logOwner() {
      BotSession local1_1_m26ea702fd6dbc637 = BotSessionManager.getInstance().findSessionForBaritone(this.baritone);
      return local1_1_m26ea702fd6dbc637 != null ? local1_1_m26ea702fd6dbc637 : Helper.super.logOwner();
   }
}
