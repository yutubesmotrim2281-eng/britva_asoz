package britva.client.command.impl;

import britva.client.command.ClientCommand;
import britva.client.command.ClientCommandRegistry;
import britva.client.command.CommandContext;

public final class HelpCommand implements ClientCommand {
   private final ClientCommandRegistry registry;
   private static final String COMMAND_NAME = "help";
   private static final String DESCRIPTION = "показывает доступные команды";
   private static final String TITLE = "Commands";

   @Override
   public String getDescription() {
      return DESCRIPTION;
   }

   @Override
   public void execute(CommandContext context) {
      context.title(TITLE);
      this.registry
         .getAvailableCommands()
         .stream()
         .filter(command -> !command.getDescription().isEmpty())
         .forEach(command -> context.usage(command.getUsage(), command.getDescription()));
   }

   @Override
   public String getName() {
      return COMMAND_NAME;
   }

   public HelpCommand(ClientCommandRegistry registry) {
      this.registry = registry;
   }
}
