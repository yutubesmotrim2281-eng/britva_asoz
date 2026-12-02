package britva.client.command.impl;

import britva.client.BritvaClient;
import britva.client.chat.ClientChat;
import britva.client.command.ClientCommand;
import britva.client.command.CommandContext;
import britva.client.module.api.Module;
import britva.client.util.input.KeyNames;
import java.util.ArrayList;
import java.util.List;

public final class BindsCommand implements ClientCommand {
   private static final String COMMAND_NAME = "binds";
   private static final String DESCRIPTION = "управление биндами функций";
   private static final String USAGE = ".binds <list|clear>";
   private static final String MISSING_ARGUMENT_MESSAGE = "Использование: .binds list | .binds clear";
   private static final String LIST_SUBCOMMAND = "list";
   private static final String CLEAR_SUBCOMMAND = "clear";
   private static final String UNKNOWN_SUBCOMMAND_MESSAGE = "Неизвестная подкоманда. Используй: list или clear";
   private static final String EMPTY_BINDS_MESSAGE = "Нет назначенных биндов";
   private static final String UNBOUND_LABEL = "нет";
   private static final String LIST_SUGGESTION = "list";
   private static final String CLEAR_SUGGESTION = "clear";

   @Override
   public void suggest(CommandContext context, List<String> suggestions) {
      if (!context.has(0) || !context.endsSpace()) {
         String prefix = context.has(0) ? context.arg(0).toLowerCase() : "";

         for (String subcommand : new String[]{LIST_SUGGESTION, CLEAR_SUGGESTION}) {
            if (subcommand.startsWith(prefix)) {
               suggestions.add(".binds " + subcommand);
            }
         }
      }
   }

   @Override
   public void execute(CommandContext context) {
      if (!context.has(0)) {
         context.fail(MISSING_ARGUMENT_MESSAGE);
      } else {
         String subcommand = context.arg(0).toLowerCase();
         switch (subcommand) {
            case LIST_SUBCOMMAND:
               this.listBinds(context);
               break;
            case CLEAR_SUBCOMMAND:
               this.clearBinds(context);
               break;
            default:
               context.fail(UNKNOWN_SUBCOMMAND_MESSAGE);
         }
      }
   }

   private List<Module> modules() {
      return BritvaClient.getInstance().getModules().getModules();
   }

   @Override
   public String getUsage() {
      return USAGE;
   }

   @Override
   public String getName() {
      return COMMAND_NAME;
   }

   private void clearBinds(CommandContext context) {
      int clearedCount = 0;

      for (Module module : this.modules()) {
         if (module.getKeybind() != -1) {
            module.setKeybind(-1);
            clearedCount++;
         }
      }

      context.ok("Снято биндов: " + clearedCount);
   }

   private void listBinds(CommandContext context) {
      List<Module> boundModules = new ArrayList<>();

      for (Module module : this.modules()) {
         if (module.getKeybind() != -1) {
            boundModules.add(module);
         }
      }

      if (boundModules.isEmpty()) {
         context.ok(EMPTY_BINDS_MESSAGE);
      } else {
         ClientChat.send("§e=== Бинды (" + boundModules.size() + ") ===");

         for (Module module : boundModules) {
            ClientChat.send("§f" + module.getName() + " §7-> §a" + this.keyDisplayName(module.getKeybind()));
         }
      }
   }

   @Override
   public String getDescription() {
      return DESCRIPTION;
   }

   private String keyDisplayName(int keyCode) {
      if (keyCode == -1) {
         return UNBOUND_LABEL;
      }

      String displayName = KeyNames.getInstance().getDisplayName(keyCode);
      return displayName.isEmpty() ? "key " + keyCode : displayName;
   }
}
