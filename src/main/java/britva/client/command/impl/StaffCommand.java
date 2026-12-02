package britva.client.command.impl;

import britva.client.command.ClientCommand;
import britva.client.command.CommandContext;
import java.io.File;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import sg.StaffConfigStore;

public final class StaffCommand implements ClientCommand {
   private static final String COMMAND_NAME = "staff";
   private static final String DESCRIPTION = "управление стафлистом";
   private static final String USAGE = ".staff <add/delete/list/dir/help>";
   private static final String ADD_ACTION = "add";
   private static final String DELETE_ACTION = "delete";
   private static final String CLEAR_ACTION = "clear";
   private static final String LIST_ACTION = "list";
   private static final String DIRECTORY_ACTION = "dir";
   private static final String HELP_ACTION = "help";
   private static final String ADD_SUGGESTION_ACTION = "add";
   private static final String DELETE_SUGGESTION_ACTION = "delete";
   private static final String TUTORIAL_OPENED_MESSAGE = "Открыл обучение";
   private static final String TUTORIAL_URL = "https://youtu.be/jHegEwHwgjU";
   private static final String ADD_NAME_REQUIRED = "Вы не написали имя";
   private static final String ADD_NAME_USAGE = ".staff add <name>";
   private static final String ADD_LOG_MESSAGE = "add staff";
   private static final String DELETE_NAME_REQUIRED = "Вы не написали имя";
   private static final String DELETE_NAME_USAGE = ".staff delete <name>";
   private static final String DELETE_LOG_MESSAGE = "delete staff";
   private static final String LIST_TITLE = "Staff";
   private static final String CLEARED_MESSAGE = "Стафф-лист очищен";
   private static final String HELP_TITLE = "Staff";
   private static final String ADD_HELP_USAGE = ".staff add <name>";
   private static final String ADD_HELP_DESCRIPTION = "добавить стафф";
   private static final String DELETE_HELP_USAGE = ".staff delete <name>";
   private static final String DELETE_HELP_DESCRIPTION = "удалить стафф";
   private static final String CLEAR_HELP_USAGE = ".staff clear";
   private static final String CLEAR_HELP_DESCRIPTION = "очистить стафф-лист";
   private static final String LIST_HELP_USAGE = ".staff list";
   private static final String LIST_HELP_DESCRIPTION = "показать стафф-лист";
   private static final String DIRECTORY_HELP_USAGE = ".staff dir";
   private static final String DIRECTORY_HELP_DESCRIPTION = "открыть папку с конфигом";
   private static final String TUTORIAL_HELP_USAGE = ".staff help";
   private static final String TUTORIAL_HELP_DESCRIPTION = "поздороваться";
   private static final String ADD_SUGGESTION = ".staff add";
   private static final String DELETE_SUGGESTION = ".staff delete";
   private static final String CLEAR_SUGGESTION = ".staff clear";
   private static final String LIST_SUGGESTION = ".staff list";
   private static final String DIRECTORY_SUGGESTION = ".staff dir";
   private static final String HELP_SUGGESTION = ".staff help";

   @Override
   public String getDescription() {
      return DESCRIPTION;
   }

   private void addMatchingSuggestion(List<String> suggestions, String candidate, String prefix) {
      if (candidate.startsWith(prefix)) {
         suggestions.add(candidate);
      }
   }

   private void openTutorial(CommandContext context) {
      context.ok(TUTORIAL_OPENED_MESSAGE);
      TelegramCommand.openUrl(TUTORIAL_URL);
   }

   private void addPlayerSuggestion(List<String> suggestions, PlayerInfo playerInfo, String prefix) {
      String playerName = playerInfo.getProfile().getName();
      if (playerName.toLowerCase().startsWith(prefix)) {
         suggestions.add(".staff add " + playerName);
      }
   }

   @Override
   public String getName() {
      return COMMAND_NAME;
   }

   private void addStaff(CommandContext context, sg.StaffConfigStore staffStore) {
      if (!context.has(1)) {
         context.fail(ADD_NAME_REQUIRED);
         context.usage(ADD_NAME_USAGE, ADD_LOG_MESSAGE);
      } else {
         staffStore.put(context.arg(1), "");
         context.ok("Добавил стафф: " + context.arg(1));
      }
   }

   @Override
   public void suggest(CommandContext context, List<String> suggestions) {
      if (!context.has(0)) {
         this.suggestActions(suggestions, "");
      } else {
         String action = context.arg(0);
         if (!context.has(1) && !context.endsSpace()) {
            this.suggestActions(suggestions, action);
         } else if (!context.has(2)) {
            if (action.equals(ADD_SUGGESTION_ACTION)) {
               this.suggestOnlinePlayers(suggestions, context.has(1) ? context.arg(1) : "");
            }

            if (action.equals(DELETE_SUGGESTION_ACTION)) {
               sg.StaffConfigStore.getInstance()
                  .getEntries()
                  .forEach(
                     entry -> this.addMatchingSuggestion(
                        suggestions, ".staff delete " + entry.getName(), ".staff delete " + context.arg(1)
                     )
                  );
            }
         }
      }
   }

   private void suggestActions(List<String> suggestions, String prefix) {
      this.addMatchingSuggestion(suggestions, ADD_SUGGESTION, ".staff " + prefix);
      this.addMatchingSuggestion(suggestions, DELETE_SUGGESTION, ".staff " + prefix);
      this.addMatchingSuggestion(suggestions, CLEAR_SUGGESTION, ".staff " + prefix);
      this.addMatchingSuggestion(suggestions, LIST_SUGGESTION, ".staff " + prefix);
      this.addMatchingSuggestion(suggestions, DIRECTORY_SUGGESTION, ".staff " + prefix);
      this.addMatchingSuggestion(suggestions, HELP_SUGGESTION, ".staff " + prefix);
   }

   private void openConfigDirectory(CommandContext context, sg.StaffConfigStore staffStore) {
      File configDirectory = staffStore.getFile().getParentFile();
      if (!configDirectory.exists() && !configDirectory.mkdirs()) {
         context.fail("Не удалось создать папку: " + configDirectory.getAbsolutePath());
      } else {
         Util.getPlatform().openFile(configDirectory);
         context.ok("Открыл папку: " + configDirectory.getAbsolutePath());
      }
   }

   @Override
   public String getUsage() {
      return USAGE;
   }

   private void clearStaff(CommandContext context, sg.StaffConfigStore staffStore) {
      staffStore.clear();
      context.ok(CLEARED_MESSAGE);
   }

   private void removeStaff(CommandContext context, sg.StaffConfigStore staffStore) {
      if (!context.has(1)) {
         context.fail(DELETE_NAME_REQUIRED);
         context.usage(DELETE_NAME_USAGE, DELETE_LOG_MESSAGE);
      } else {
         if (staffStore.remove(context.arg(1))) {
            context.ok("Deleted staff: " + context.arg(1));
         } else {
            context.fail("Стафф не найден: " + context.arg(1));
         }
      }
   }

   @Override
   public void execute(CommandContext context) {
      if (!context.has(0)) {
         this.showHelp(context);
      } else {
         sg.StaffConfigStore staffStore = sg.StaffConfigStore.getInstance();
         switch (context.arg(0)) {
            case ADD_ACTION:
               this.addStaff(context, staffStore);
               break;
            case DELETE_ACTION:
               this.removeStaff(context, staffStore);
               break;
            case CLEAR_ACTION:
               this.clearStaff(context, staffStore);
               break;
            case LIST_ACTION:
               this.listStaff(context, staffStore);
               break;
            case DIRECTORY_ACTION:
               this.openConfigDirectory(context, staffStore);
               break;
            case HELP_ACTION:
               this.openTutorial(context);
               break;
            default:
               this.showHelp(context);
         }
      }
   }

   private void suggestOnlinePlayers(List<String> suggestions, String prefix) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.getConnection() != null) {
         String lowercasePrefix = prefix.toLowerCase();
         minecraft.getConnection()
            .getListedOnlinePlayers()
            .forEach(playerInfo -> this.addPlayerSuggestion(suggestions, playerInfo, lowercasePrefix));
      }
   }

   private void listStaff(CommandContext context, sg.StaffConfigStore staffStore) {
      context.title(LIST_TITLE);
      staffStore.getEntries().forEach(entry -> context.item(entry.getName(), ""));
   }

   private void showHelp(CommandContext context) {
      context.title(HELP_TITLE);
      context.usage(ADD_HELP_USAGE, ADD_HELP_DESCRIPTION);
      context.usage(DELETE_HELP_USAGE, DELETE_HELP_DESCRIPTION);
      context.usage(CLEAR_HELP_USAGE, CLEAR_HELP_DESCRIPTION);
      context.usage(LIST_HELP_USAGE, LIST_HELP_DESCRIPTION);
      context.usage(DIRECTORY_HELP_USAGE, DIRECTORY_HELP_DESCRIPTION);
      context.usage(TUTORIAL_HELP_USAGE, TUTORIAL_HELP_DESCRIPTION);
   }
}
