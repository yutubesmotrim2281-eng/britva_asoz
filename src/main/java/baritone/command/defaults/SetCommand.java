package baritone.command.defaults;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.Settings;
import baritone.api.command.Command;
import baritone.api.command.IBaritoneChatControl;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.RelativeFile;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidStateException;
import baritone.api.command.exception.CommandInvalidTypeException;
import baritone.api.command.helpers.Paginator;
import baritone.api.command.helpers.TabCompleteHelper;
import baritone.api.utils.SettingsUtil;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

public class SetCommand extends Command {
   @Override
   public String getShortDesc() {
      return "View or change settings";
   }

   @Override
   public Stream<String> tabComplete(String arg0_mded1baab542adcd8, IArgConsumer arg1_mded1baab542adcd8) throws CommandException {
      if (arg1_mded1baab542adcd8.hasAny()) {
         String local3_1_mded1baab542adcd8 = arg1_mded1baab542adcd8.getString();
         if (arg1_mded1baab542adcd8.hasExactlyOne() && !Arrays.asList("s", "save").contains(arg1_mded1baab542adcd8.peekString().toLowerCase(Locale.US))) {
            if (local3_1_mded1baab542adcd8.equalsIgnoreCase("reset")) {
               return new TabCompleteHelper().addModifiedSettings().prepend("all").filterPrefix(arg1_mded1baab542adcd8.getString()).stream();
            }

            if (local3_1_mded1baab542adcd8.equalsIgnoreCase("toggle")) {
               return new TabCompleteHelper().addToggleableSettings().filterPrefix(arg1_mded1baab542adcd8.getString()).stream();
            }

            if (Arrays.asList("ld", "load").contains(local3_1_mded1baab542adcd8.toLowerCase(Locale.US))) {
               return RelativeFile.tabComplete(arg1_mded1baab542adcd8, Minecraft.getInstance().gameDirectory.toPath().resolve("baritone").toFile());
            }

            Settings.Setting local4_5_mded1baab542adcd8 = Baritone.settings().byLowerName.get(local3_1_mded1baab542adcd8.toLowerCase(Locale.US));
            if (local4_5_mded1baab542adcd8 != null) {
               if (local4_5_mded1baab542adcd8.getType() == Boolean.class) {
                  TabCompleteHelper local5_6_mded1baab542adcd8 = new TabCompleteHelper();
                  if ((Boolean)local4_5_mded1baab542adcd8.value) {
                     local5_6_mded1baab542adcd8.append("true", "false");
                  } else {
                     local5_6_mded1baab542adcd8.append("false", "true");
                  }

                  return local5_6_mded1baab542adcd8.filterPrefix(arg1_mded1baab542adcd8.getString()).stream();
               }

               return Stream.of(SettingsUtil.settingValueToString(local4_5_mded1baab542adcd8));
            }
         } else if (!arg1_mded1baab542adcd8.hasAny()) {
            return new TabCompleteHelper()
               .addSettings()
               .sortAlphabetically()
               .prepend("list", "modified", "reset", "toggle", "save", "load")
               .filterPrefix(local3_1_mded1baab542adcd8)
               .stream();
         }
      }

      return Stream.empty();
   }

   @Override
   public void execute(String arg0_m2ac1c895313f0e1f, IArgConsumer arg1_m2ac1c895313f0e1f) throws CommandException {
      String local3_3_m2ac1c895313f0e1f = arg1_m2ac1c895313f0e1f.hasAny() ? arg1_m2ac1c895313f0e1f.getString().toLowerCase(Locale.US) : "list";
      if (Arrays.asList("s", "save").contains(local3_3_m2ac1c895313f0e1f)) {
         SettingsUtil.save(Baritone.settings());
         this.logDirect("Settings saved");
      } else if (Arrays.asList("load", "ld").contains(local3_3_m2ac1c895313f0e1f)) {
         String local4_5_m2ac1c895313f0e1f = "settings.txt";
         if (arg1_m2ac1c895313f0e1f.hasAny()) {
            local4_5_m2ac1c895313f0e1f = arg1_m2ac1c895313f0e1f.getString();
         }

         SettingsUtil.modifiedSettings(Baritone.settings()).forEach(Settings.Setting::reset);
         SettingsUtil.readAndApply(Baritone.settings(), local4_5_m2ac1c895313f0e1f);
         this.logDirect("Settings reloaded from " + local4_5_m2ac1c895313f0e1f);
      } else {
         boolean local4_8_m2ac1c895313f0e1f = Arrays.asList("m", "mod", "modified").contains(local3_3_m2ac1c895313f0e1f);
         boolean local5_9_m2ac1c895313f0e1f = Arrays.asList("all", "l", "list").contains(local3_3_m2ac1c895313f0e1f);
         boolean local6_13_m2ac1c895313f0e1f = local4_8_m2ac1c895313f0e1f || local5_9_m2ac1c895313f0e1f;
         if (local6_13_m2ac1c895313f0e1f) {
            String local7_16_m2ac1c895313f0e1f = arg1_m2ac1c895313f0e1f.hasAny() && arg1_m2ac1c895313f0e1f.peekAsOrNull(Integer.class) == null
               ? arg1_m2ac1c895313f0e1f.getString()
               : "";
            arg1_m2ac1c895313f0e1f.requireMax(1);
            List<? extends Settings.Setting> local8_19_m2ac1c895313f0e1f = (local4_8_m2ac1c895313f0e1f
                  ? SettingsUtil.modifiedSettings(Baritone.settings())
                  : Baritone.settings().allSettings)
               .stream()
               .filter(arg0_m10a97da84c793a95 -> !arg0_m10a97da84c793a95.isJavaOnly())
               .filter(
                  arg1_m905c56070a9dedfa -> arg1_m905c56070a9dedfa.getName()
                     .toLowerCase(Locale.US)
                     .contains(local7_16_m2ac1c895313f0e1f.toLowerCase(Locale.US))
               )
               .sorted(
                  (arg0_m091c12a1214ad7f8, arg1_m091c12a1214ad7f8) -> String.CASE_INSENSITIVE_ORDER
                     .compare(arg0_m091c12a1214ad7f8.getName(), arg1_m091c12a1214ad7f8.getName())
               )
               .collect(Collectors.toList());
            Paginator.paginate(
               arg1_m2ac1c895313f0e1f,
               new Paginator<>(local8_19_m2ac1c895313f0e1f),
               () -> this.logDirect(
                  !local7_16_m2ac1c895313f0e1f.isEmpty()
                     ? String.format("All %ssettings containing the string '%s':", local4_8_m2ac1c895313f0e1f ? "modified " : "", local7_16_m2ac1c895313f0e1f)
                     : String.format("All %ssettings:", local4_8_m2ac1c895313f0e1f ? "modified " : "")
               ),
               arg0_m76c7ed2608c4954d -> {
                  MutableComponent local1_1_m76c7ed2608c4954d = Component.literal(
                     String.format(" (%s)", SettingsUtil.settingTypeToString(arg0_m76c7ed2608c4954d))
                  );
                  local1_1_m76c7ed2608c4954d.setStyle(local1_1_m76c7ed2608c4954d.getStyle().withColor(ChatFormatting.DARK_GRAY));
                  MutableComponent local2_2_m76c7ed2608c4954d = Component.literal("");
                  local2_2_m76c7ed2608c4954d.setStyle(local2_2_m76c7ed2608c4954d.getStyle().withColor(ChatFormatting.GRAY));
                  local2_2_m76c7ed2608c4954d.append(arg0_m76c7ed2608c4954d.getName());
                  local2_2_m76c7ed2608c4954d.append(String.format("\nType: %s", SettingsUtil.settingTypeToString(arg0_m76c7ed2608c4954d)));
                  local2_2_m76c7ed2608c4954d.append(String.format("\n\nValue:\n%s", SettingsUtil.settingValueToString(arg0_m76c7ed2608c4954d)));
                  local2_2_m76c7ed2608c4954d.append(String.format("\n\nDefault Value:\n%s", SettingsUtil.settingDefaultToString(arg0_m76c7ed2608c4954d)));
                  String local3_3_m76c7ed2608c4954d = Baritone.settings().prefix.value + String.format("set %s ", arg0_m76c7ed2608c4954d.getName());
                  MutableComponent local4_4_m76c7ed2608c4954d = Component.literal(arg0_m76c7ed2608c4954d.getName());
                  local4_4_m76c7ed2608c4954d.setStyle(local4_4_m76c7ed2608c4954d.getStyle().withColor(ChatFormatting.GRAY));
                  local4_4_m76c7ed2608c4954d.append(local1_1_m76c7ed2608c4954d);
                  local4_4_m76c7ed2608c4954d.setStyle(
                     local4_4_m76c7ed2608c4954d.getStyle()
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, local2_2_m76c7ed2608c4954d))
                        .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, local3_3_m76c7ed2608c4954d))
                  );
                  return local4_4_m76c7ed2608c4954d;
               },
               IBaritoneChatControl.FORCE_COMMAND_PREFIX + "set " + local3_3_m2ac1c895313f0e1f + " " + local7_16_m2ac1c895313f0e1f
            );
         } else {
            arg1_m2ac1c895313f0e1f.requireMax(1);
            boolean local7_21_m2ac1c895313f0e1f = local3_3_m2ac1c895313f0e1f.equalsIgnoreCase("reset");
            boolean local8_22_m2ac1c895313f0e1f = local3_3_m2ac1c895313f0e1f.equalsIgnoreCase("toggle");
            boolean local9_26_m2ac1c895313f0e1f = local7_21_m2ac1c895313f0e1f || local8_22_m2ac1c895313f0e1f;
            if (local7_21_m2ac1c895313f0e1f) {
               if (!arg1_m2ac1c895313f0e1f.hasAny()) {
                  this.logDirect("Please specify 'all' as an argument to reset to confirm you'd really like to do this");
                  this.logDirect("ALL settings will be reset. Use the 'set modified' or 'modified' commands to see what will be reset.");
                  this.logDirect("Specify a setting name instead of 'all' to only reset one setting");
               } else if (arg1_m2ac1c895313f0e1f.peekString().equalsIgnoreCase("all")) {
                  SettingsUtil.modifiedSettings(Baritone.settings()).forEach(Settings.Setting::reset);
                  this.logDirect("All settings have been reset to their default values");
                  SettingsUtil.save(Baritone.settings());
                  return;
               }
            }

            if (local8_22_m2ac1c895313f0e1f) {
               arg1_m2ac1c895313f0e1f.requireMin(1);
            }

            String local10_32_m2ac1c895313f0e1f = local9_26_m2ac1c895313f0e1f ? arg1_m2ac1c895313f0e1f.getString() : local3_3_m2ac1c895313f0e1f;
            Settings.Setting<?> local11_33_m2ac1c895313f0e1f = Baritone.settings()
               .allSettings
               .stream()
               .filter(arg1_m825aa69f159bbcd2 -> arg1_m825aa69f159bbcd2.getName().equalsIgnoreCase(local10_32_m2ac1c895313f0e1f))
               .findFirst()
               .orElse(null);
            if (local11_33_m2ac1c895313f0e1f == null) {
               throw new CommandInvalidTypeException(arg1_m2ac1c895313f0e1f.consumed(), "a valid setting");
            }

            if (local11_33_m2ac1c895313f0e1f.isJavaOnly()) {
               throw new CommandInvalidStateException(String.format("Setting %s can only be used via the api.", local11_33_m2ac1c895313f0e1f.getName()));
            }

            if (!local9_26_m2ac1c895313f0e1f && !arg1_m2ac1c895313f0e1f.hasAny()) {
               this.logDirect(String.format("Value of setting %s:", local11_33_m2ac1c895313f0e1f.getName()));
               this.logDirect(SettingsUtil.settingValueToString(local11_33_m2ac1c895313f0e1f));
            } else {
               String local12_37_m2ac1c895313f0e1f = SettingsUtil.settingValueToString(local11_33_m2ac1c895313f0e1f);
               if (local7_21_m2ac1c895313f0e1f) {
                  local11_33_m2ac1c895313f0e1f.reset();
               } else if (local8_22_m2ac1c895313f0e1f) {
                  if (local11_33_m2ac1c895313f0e1f.getValueClass() != Boolean.class) {
                     throw new CommandInvalidTypeException(arg1_m2ac1c895313f0e1f.consumed(), "a toggleable setting", "some other setting");
                  }

                  Settings.Setting<Boolean> local13_40_m2ac1c895313f0e1f = (Settings.Setting<Boolean>)local11_33_m2ac1c895313f0e1f;
                  baritone.api.Settings.Setting<java.lang.Boolean> local14_46_m2ac1c895313f0e1f = local13_40_m2ac1c895313f0e1f;
                  local14_46_m2ac1c895313f0e1f.value = (Boolean)local14_46_m2ac1c895313f0e1f.value ^ true;
                  this.logDirect(
                     String.format(
                        "Toggled setting %s to %s", local11_33_m2ac1c895313f0e1f.getName(), Boolean.toString((Boolean)local11_33_m2ac1c895313f0e1f.value)
                     )
                  );
               } else {
                  String local13_43_m2ac1c895313f0e1f = arg1_m2ac1c895313f0e1f.getString();

                  try {
                     SettingsUtil.parseAndApply(Baritone.settings(), local3_3_m2ac1c895313f0e1f, local13_43_m2ac1c895313f0e1f);
                  } catch (Throwable local14_46_m2ac1c895313f0e1f) {
                     local14_46_m2ac1c895313f0e1f.printStackTrace();
                     throw new CommandInvalidTypeException(arg1_m2ac1c895313f0e1f.consumed(), "a valid value", local14_46_m2ac1c895313f0e1f);
                  }
               }

               if (!local8_22_m2ac1c895313f0e1f) {
                  this.logDirect(
                     String.format(
                        "Successfully %s %s to %s",
                        local7_21_m2ac1c895313f0e1f ? "reset" : "set",
                        local11_33_m2ac1c895313f0e1f.getName(),
                        SettingsUtil.settingValueToString(local11_33_m2ac1c895313f0e1f)
                     )
                  );
               }

               MutableComponent local13_51_m2ac1c895313f0e1f = Component.literal(String.format("Old value: %s", local12_37_m2ac1c895313f0e1f));
               local13_51_m2ac1c895313f0e1f.setStyle(
                  local13_51_m2ac1c895313f0e1f.getStyle()
                     .withColor(ChatFormatting.GRAY)
                     .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Click to set the setting back to this value")))
                     .withClickEvent(
                        new ClickEvent(
                           ClickEvent.Action.RUN_COMMAND,
                           IBaritoneChatControl.FORCE_COMMAND_PREFIX
                              + String.format("set %s %s", local11_33_m2ac1c895313f0e1f.getName(), local12_37_m2ac1c895313f0e1f)
                        )
                     )
               );
               this.logDirect(local13_51_m2ac1c895313f0e1f);
               if ((
                     !local11_33_m2ac1c895313f0e1f.getName().equals("chatControl")
                        || (Boolean)local11_33_m2ac1c895313f0e1f.value
                        || Baritone.settings().chatControlAnyway.value
                  )
                  && (
                     !local11_33_m2ac1c895313f0e1f.getName().equals("chatControlAnyway")
                        || (Boolean)local11_33_m2ac1c895313f0e1f.value
                        || Baritone.settings().chatControl.value
                  )) {
                  if (local11_33_m2ac1c895313f0e1f.getName().equals("prefixControl") && !(Boolean)local11_33_m2ac1c895313f0e1f.value) {
                     this.logDirect(
                        "Warning: Prefixed commands will no longer work. If you want to revert this change, use chat control (if enabled) or click the old value listed above.",
                        ChatFormatting.RED
                     );
                  }
               } else {
                  this.logDirect(
                     "Warning: Chat commands will no longer work. If you want to revert this change, use prefix control (if enabled) or click the old value listed above.",
                     ChatFormatting.RED
                  );
               }
            }

            SettingsUtil.save(Baritone.settings());
         }
      }
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "Using the set command, you can manage all of Baritone's settings. Almost every aspect is controlled by these settings - go wild!",
         "",
         "Usage:",
         "> set - Same as `set list`",
         "> set list [page] - View all settings",
         "> set modified [page] - View modified settings",
         "> set <setting> - View the current value of a setting",
         "> set <setting> <value> - Set the value of a setting",
         "> set reset all - Reset ALL SETTINGS to their defaults",
         "> set reset <setting> - Reset a setting to its default",
         "> set toggle <setting> - Toggle a boolean setting",
         "> set save - Save all settings (this is automatic tho)",
         "> set load - Load settings from settings.txt",
         "> set load [filename] - Load settings from another file in your minecraft/baritone"
      );
   }

   public SetCommand(IBaritone arg0_m1dd69ecbc78f59ab) {
      super(arg0_m1dd69ecbc78f59ab, "set", "setting", "settings");
   }
}
