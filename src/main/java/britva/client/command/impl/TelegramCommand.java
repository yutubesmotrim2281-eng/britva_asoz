package britva.client.command.impl;

import britva.client.command.ClientCommand;
import britva.client.command.CommandContext;
import java.awt.Desktop;
import java.awt.Desktop.Action;
import java.net.URI;
import java.util.List;
import sg.DisabledTelegramSender;
import sg.TelegramConfig;

public final class TelegramCommand implements ClientCommand {
   private final sg.TelegramConfig config = new sg.TelegramConfig();
   private static final String COMMAND_NAME = "telegram";
   private static final String DESCRIPTION = "настройка Telegram-бота";
   private static final String USAGE = ".telegram <help/bot_token> [client_id]";
   private static final String HELP_SUBCOMMAND = "help";
   private static final String HELP_VIDEO_URL = "https://youtu.be/zIqB371zomA";
   private static final String SAVED_MESSAGE = "Токен и client_id сохранены";
   private static final String REPEATED_SAVED_MESSAGE = "Токен и client_id сохранены";
   private static final String OS_NAME_PROPERTY = "os.name";
   private static final String WINDOWS_MARKER = "win";
   private static final String WINDOWS_OPEN_COMMAND = "rundll32";
   private static final String WINDOWS_URL_HANDLER = "url.dll,FileProtocolHandler";
   private static final String MAC_MARKER = "mac";
   private static final String MAC_OPEN_COMMAND = "open";
   private static final String LINUX_OPEN_COMMAND = "xdg-open";
   private static final String INITIAL_HELP_SUGGESTION = ".telegram help";
   private static final String INITIAL_HELP_PREFIX = ".telegram ";
   private static final String INITIAL_TOKEN_SUGGESTION = ".telegram bot_token";
   private static final String INITIAL_TOKEN_PREFIX = ".telegram ";
   private static final String HELP_SUGGESTION = ".telegram help";
   private static final String TOKEN_SUGGESTION = ".telegram bot_token";
   private static final String SUGGESTION_HELP_SUBCOMMAND = "help";
   private static final String HELP_TITLE = "Telegram";
   private static final String HELP_USAGE = ".telegram help";
   private static final String HELP_DESCRIPTION = "открывает видео по настройке";
   private static final String TOKEN_USAGE = ".telegram <bot_token>";
   private static final String TOKEN_DESCRIPTION = "сохраняет токен бота";
   private static final String TOKEN_AND_CLIENT_ID_USAGE = ".telegram <bot_token> <client_id>";
   private static final String TOKEN_AND_CLIENT_ID_DESCRIPTION = "сохраняет токен и client_id";

   @Override
   public String getUsage() {
      return USAGE;
   }

   private void showHelp(CommandContext context) {
      context.title(HELP_TITLE);
      context.usage(HELP_USAGE, HELP_DESCRIPTION);
      context.usage(TOKEN_USAGE, TOKEN_DESCRIPTION);
      context.usage(TOKEN_AND_CLIENT_ID_USAGE, TOKEN_AND_CLIENT_ID_DESCRIPTION);
   }

   private void addMatchingSuggestion(List<String> suggestions, String suggestion, String prefix) {
      if (suggestion.toLowerCase().startsWith(prefix.toLowerCase())) {
         suggestions.add(suggestion);
      }
   }

   @Override
   public void execute(CommandContext context) {
      if (!context.has(0)) {
         this.showHelp(context);
      } else if (context.arg(0).equals(HELP_SUBCOMMAND)) {
         openUrl(HELP_VIDEO_URL);
      } else {
         String botToken = context.arg(0);
         if (!context.has(1)) {
            this.config.setBotToken(botToken);
            sg.DisabledTelegramSender.botToken = botToken;
            context.ok("Сохранил токен бота. Теперь напишите: .telegram " + botToken + " <client_id>");
         } else {
            String clientId = context.arg(1);
            this.config.setBotToken(botToken);
            this.config.setClientId(clientId);
            sg.DisabledTelegramSender.botToken = botToken;
            sg.DisabledTelegramSender.clientId = clientId;
            context.ok(SAVED_MESSAGE);
            context.ok(REPEATED_SAVED_MESSAGE);
         }
      }
   }

   @Override
   public void suggest(CommandContext context, List<String> suggestions) {
      if (!context.has(0)) {
         this.addMatchingSuggestion(suggestions, INITIAL_HELP_SUGGESTION, INITIAL_HELP_PREFIX);
         this.addMatchingSuggestion(suggestions, INITIAL_TOKEN_SUGGESTION, INITIAL_TOKEN_PREFIX);
      } else {
         String firstArgument = context.arg(0);
         if (!context.has(1) && !context.endsSpace()) {
            this.addMatchingSuggestion(suggestions, HELP_SUGGESTION, ".telegram " + firstArgument);
            this.addMatchingSuggestion(suggestions, TOKEN_SUGGESTION, ".telegram " + firstArgument);
         } else if (!firstArgument.equals(SUGGESTION_HELP_SUBCOMMAND)) {
            if (!context.has(2)) {
               this.addMatchingSuggestion(
                  suggestions,
                  ".telegram " + firstArgument + " <client_id>",
                  ".telegram " + firstArgument + " " + (context.has(1) ? context.arg(1) : "")
               );
            }
         }
      }
   }

   @Override
   public String getName() {
      return COMMAND_NAME;
   }

   @Override
   public String getDescription() {
      return DESCRIPTION;
   }

   static void openUrl(String url) {
      try {
         if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Action.BROWSE)) {
            Desktop.getDesktop().browse(new URI(url));
         } else {
            String osName = System.getProperty(OS_NAME_PROPERTY).toLowerCase();
            if (osName.contains(WINDOWS_MARKER)) {
               new ProcessBuilder(WINDOWS_OPEN_COMMAND, WINDOWS_URL_HANDLER, url).start();
            } else if (osName.contains(MAC_MARKER)) {
               new ProcessBuilder(MAC_OPEN_COMMAND, url).start();
            } else {
               new ProcessBuilder(LINUX_OPEN_COMMAND, url).start();
            }
         }
      } catch (Exception browseFailure) {
      }
   }
}
