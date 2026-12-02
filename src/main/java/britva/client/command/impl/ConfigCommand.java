package britva.client.command.impl;

import britva.client.command.ClientCommand;
import britva.client.command.CommandContext;
import britva.client.config.ModuleConfigSerializer;
import java.util.List;

public final class ConfigCommand implements ClientCommand {
   private static final String COMMAND_NAME = "cfg";
   private static final String DESCRIPTION = "управление конфигами";
   private static final String USAGE = ".cfg <save/load/delete/dir/list>";
   private static final String SAVE_ACTION = "save";
   private static final String LOAD_ACTION = "load";
   private static final String DELETE_ACTION = "delete";
   private static final String DIRECTORY_ACTION = "dir";
   private static final String LIST_ACTION = "list";
   private static final String LOAD_NAME_REQUIRED = "Вы не написали имя конфига";
   private static final String LOAD_USAGE = ".cfg load <name>";
   private static final String LOAD_DESCRIPTION = "load config";
   private static final String DELETE_NAME_REQUIRED = "Вы не написали имя конфига";
   private static final String DELETE_USAGE = ".cfg delete <name>";
   private static final String DELETE_DESCRIPTION = "delete config";
   private static final String DIRECTORY_OPENED_MESSAGE = "Открыл папку конфигов";
   private static final String CONFIG_LIST_TITLE = "Configs";
   private static final String LOAD_SUGGESTION_ACTION = "load";
   private static final String DELETE_SUGGESTION_ACTION = "delete";
   private static final String HELP_TITLE = "Config";
   private static final String SAVE_HELP_USAGE = ".cfg save [name]";
   private static final String SAVE_HELP_DESCRIPTION = "сохраняет конфиг";
   private static final String LOAD_HELP_USAGE = ".cfg load <name>";
   private static final String LOAD_HELP_DESCRIPTION = "загружает конфиг";
   private static final String DELETE_HELP_USAGE = ".cfg delete <name>";
   private static final String DELETE_HELP_DESCRIPTION = "удаляет конфиг";
   private static final String DIRECTORY_HELP_USAGE = ".cfg dir";
   private static final String DIRECTORY_HELP_DESCRIPTION = "открывает папку конфигов";
   private static final String LIST_HELP_USAGE = ".cfg list";
   private static final String LIST_HELP_DESCRIPTION = "показывает конфиги";
   private static final String SAVE_SUGGESTION = ".cfg save";
   private static final String LOAD_SUGGESTION = ".cfg load";
   private static final String DIRECTORY_SUGGESTION = ".cfg dir";
   private static final String DELETE_SUGGESTION = ".cfg delete";
   private static final String LIST_SUGGESTION = ".cfg list";
   private static final String CURRENT_CONFIG_PREFIX = "* ";

   private void suggestActions(List<String> suggestions, String prefix) {
      this.addMatchingSuggestion(suggestions, SAVE_SUGGESTION, ".cfg " + prefix);
      this.addMatchingSuggestion(suggestions, LOAD_SUGGESTION, ".cfg " + prefix);
      this.addMatchingSuggestion(suggestions, DIRECTORY_SUGGESTION, ".cfg " + prefix);
      this.addMatchingSuggestion(suggestions, DELETE_SUGGESTION, ".cfg " + prefix);
      this.addMatchingSuggestion(suggestions, LIST_SUGGESTION, ".cfg " + prefix);
   }

   @Override
   public String getUsage() {
      return USAGE;
   }

   @Override
   public void execute(CommandContext context) {
      if (!context.has(0)) {
         this.showHelp(context);
      } else {
         ModuleConfigSerializer serializer = ModuleConfigSerializer.getInstance();
         switch (context.arg(0)) {
            case SAVE_ACTION:
               serializer.save(context.has(1) ? context.arg(1) : serializer.getCurrentConfigName());
               context.ok("Сохранил конфиг: " + serializer.getCurrentConfigName());
               break;
            case LOAD_ACTION:
               if (!context.has(1)) {
                  context.fail(LOAD_NAME_REQUIRED);
                  context.usage(LOAD_USAGE, LOAD_DESCRIPTION);
                  return;
               }

               if (serializer.load(context.arg(1))) {
                  context.ok("Загрузил конфиг: " + serializer.getCurrentConfigName());
               }
               break;
            case DELETE_ACTION:
               if (!context.has(1)) {
                  context.fail(DELETE_NAME_REQUIRED);
                  context.usage(DELETE_USAGE, DELETE_DESCRIPTION);
                  return;
               }

               if (serializer.deleteConfig(context.arg(1))) {
                  context.ok("Удалил конфиг: " + context.arg(1));
               } else {
                  context.fail("Удалить не получилось: " + context.arg(1));
               }
               break;
            case DIRECTORY_ACTION:
               serializer.openConfigDirectory();
               context.ok(DIRECTORY_OPENED_MESSAGE);
               break;
            case LIST_ACTION:
               context.title(CONFIG_LIST_TITLE);
               serializer.listConfigs()
                  .forEach(
                     config -> context.item(
                        (config.current() ? CURRENT_CONFIG_PREFIX : "") + config.name(),
                        config.player() + " | " + serializer.formatDate(config.created())
                     )
                  );
               break;
            default:
               this.showHelp(context);
         }
      }
   }

   private void showHelp(CommandContext context) {
      context.title(HELP_TITLE);
      context.usage(SAVE_HELP_USAGE, SAVE_HELP_DESCRIPTION);
      context.usage(LOAD_HELP_USAGE, LOAD_HELP_DESCRIPTION);
      context.usage(DELETE_HELP_USAGE, DELETE_HELP_DESCRIPTION);
      context.usage(DIRECTORY_HELP_USAGE, DIRECTORY_HELP_DESCRIPTION);
      context.usage(LIST_HELP_USAGE, LIST_HELP_DESCRIPTION);
   }

   private void addMatchingSuggestion(List<String> suggestions, String candidate, String prefix) {
      if (candidate.startsWith(prefix)) {
         suggestions.add(candidate);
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
         } else {
            if (action.equals(LOAD_SUGGESTION_ACTION) || action.equals(DELETE_SUGGESTION_ACTION)) {
               String namePrefix = context.has(1) ? context.arg(1) : "";
               ModuleConfigSerializer.getInstance()
                  .listConfigs()
                  .forEach(
                     config -> this.addMatchingSuggestion(
                        suggestions,
                        ".cfg " + action + " " + config.name(),
                        ".cfg " + action + " " + namePrefix
                     )
                  );
            }
         }
      }
   }

   @Override
   public String getDescription() {
      return DESCRIPTION;
   }

   @Override
   public String getName() {
      return COMMAND_NAME;
   }
}
