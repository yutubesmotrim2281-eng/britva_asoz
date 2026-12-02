package britva.client.command;

import britva.client.api.MinecraftAccess;
import britva.client.command.impl.BindsCommand;
import britva.client.command.impl.CombatFollowCommand;
import britva.client.command.impl.ConfigCommand;
import britva.client.command.impl.FriendCommand;
import britva.client.command.impl.GpsCommand;
import britva.client.command.impl.HelpCommand;
import britva.client.command.impl.LogDirectoryCommand;
import britva.client.command.impl.MacroCommand;
import britva.client.command.impl.MemeSoundCommand;
import britva.client.command.impl.MovementTraceCommand;
import britva.client.command.impl.StaffCommand;
import britva.client.command.impl.TelegramCommand;
import britva.client.command.impl.WwwCommand;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import sg.ClientConsoleLog;

public final class ClientCommandDispatcher implements MinecraftAccess {
   private static ClientCommandDispatcher INSTANCE;
   private final ClientCommandRegistry registry = new ClientCommandRegistry();
   private static final String CHAT_COMMAND_PREFIX = ".";
   private static final String UNKNOWN_COMMAND_MESSAGE = "Unknown command";
   private static final String HELP_USAGE = ".help";
   private static final String HELP_DESCRIPTION = "show commands";
   private static final String SUGGESTION_COMMAND_PREFIX = ".";
   private static final String SUGGESTION_ARGUMENT_SEPARATOR = " ";
   private static final String TOKENIZE_COMMAND_PREFIX = ".";
   private static final String TOKEN_SEPARATOR_PATTERN = "\\s+";

   private CommandContext parse(String message) {
      String[] tokens = this.tokenize(message);
      if (tokens.length == 0) {
         return new CommandContext(message, "", new String[0]);
      }

      String[] arguments = new String[tokens.length - 1];
      System.arraycopy(tokens, 1, arguments, 0, arguments.length);
      return new CommandContext(message, tokens[0], arguments);
   }

   public static ClientCommandDispatcher getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new ClientCommandDispatcher();
      }

      return INSTANCE;
   }

   public void register(ClientCommand... commands) {
      this.registry.register(commands);
   }

   private String[] tokenize(String message) {
      String commandText = message.startsWith(TOKENIZE_COMMAND_PREFIX) ? message.substring(1) : message;
      commandText = commandText.trim();
      return commandText.isEmpty() ? new String[0] : commandText.split(TOKEN_SEPARATOR_PATTERN);
   }

   public CompletableFuture<Suggestions> getSuggestions(String message) {
      SuggestionsBuilder builder = new SuggestionsBuilder(message, 0);
      this.suggest(message).forEach(builder::suggest);
      return builder.buildFuture();
   }

   public List<String> suggest(String message) {
      List<String> suggestions = new ArrayList<>();
      if (message != null && message.startsWith(SUGGESTION_COMMAND_PREFIX)) {
         CommandContext context = this.parse(message);
         if (!message.substring(1).contains(SUGGESTION_ARGUMENT_SEPARATOR)) {
            return this.registry.suggestNames(message);
         }

         ClientCommand command = this.registry.get(context.name());

         try {
            if (command != null) {
               command.suggest(context, suggestions);
            }
         } catch (Throwable suggestFailure) {
            sg.ClientConsoleLog.error("command suggest error " + context.name() + ": " + suggestFailure);
         }

         return suggestions;
      } else {
         return suggestions;
      }
   }

   public boolean handleChatMessage(String message) {
      if (message != null && message.startsWith(CHAT_COMMAND_PREFIX)) {
         CommandContext context = this.parse(message);
         if (context.name().isEmpty()) {
            return true;
         }

         ClientCommand command = this.registry.get(context.name());
         if (command == null) {
            context.fail(UNKNOWN_COMMAND_MESSAGE);
            context.usage(HELP_USAGE, HELP_DESCRIPTION);
            return true;
         }

         try {
            command.execute(context);
         } catch (Throwable commandFailure) {
            sg.ClientConsoleLog.error("command error " + context.name() + ": " + commandFailure);
            context.fail("Command failed: " + context.name());
         }

         return true;
      } else {
         return false;
      }
   }

   private ClientCommandDispatcher() {
      this.register(
         new ConfigCommand(),
         new FriendCommand(),
         new MacroCommand(),
         new StaffCommand(),
         new GpsCommand(),
         new MemeSoundCommand(),
         new BindsCommand(),
         new HelpCommand(this.registry),
         new TelegramCommand(),
         new LogDirectoryCommand(),
         new CombatFollowCommand(),
         new WwwCommand(),
         new MovementTraceCommand()
      );
   }
}
