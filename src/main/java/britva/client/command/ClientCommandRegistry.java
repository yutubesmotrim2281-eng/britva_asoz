package britva.client.command;

import britva.client.profile.ProfileRoleChecks;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ClientCommandRegistry {
   private final Map<String, ClientCommand> commands = new LinkedHashMap<>();

   public List<ClientCommand> getAvailableCommands() {
      return this.commands.values().stream().filter(ClientCommandRegistry::isAvailable).sorted(Comparator.comparing(ClientCommand::getName)).toList();
   }

   public List<String> suggestNames(String prefix) {
      List<String> suggestions = new ArrayList<>();
      this.commands.values().forEach(command -> {
         if (!command.getDescription().isEmpty()) {
            if (isAvailable(command)) {
               String commandName = "." + command.getName();
               if (commandName.startsWith(prefix)) {
                  suggestions.add(commandName);
               }
            }
         }
      });
      return suggestions;
   }

   public void register(ClientCommand... commands) {
      Arrays.stream(commands).forEach(command -> this.commands.put(command.getName(), command));
   }

   public ClientCommand get(String name) {
      ClientCommand command = this.commands.get(name);
      return command != null && isAvailable(command) ? command : null;
   }

   private static boolean isAvailable(ClientCommand command) {
      return !command.isAdminOnly() || ProfileRoleChecks.isAdmin();
   }
}
