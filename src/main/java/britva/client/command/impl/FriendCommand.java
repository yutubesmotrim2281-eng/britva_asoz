package britva.client.command.impl;

import britva.client.BritvaClient;
import britva.client.command.ClientCommand;
import britva.client.command.CommandContext;
import britva.client.friend.FriendManager;
import java.util.List;
import net.minecraft.client.Minecraft;

public final class FriendCommand implements ClientCommand {
   private static final String COMMAND_NAME = "friend";
   private static final String DESCRIPTION = "управление вашими друзьями (не угроза, just facts)";
   private static final String USAGE = ".friend <add/delete/list/clear/reload>";
   private static final String ADD_ACTION = "add";
   private static final String DELETE_ACTION = "delete";
   private static final String CLEAR_ACTION = "clear";
   private static final String LIST_ACTION = "list";
   private static final String RELOAD_ACTION = "reload";
   private static final String ADD_SUGGESTION_ACTION = "add";
   private static final String DELETE_SUGGESTION_ACTION = "delete";
   private static final String DELETE_NAME_REQUIRED = "Вы не написали имя";
   private static final String ADD_NAME_REQUIRED = "Вы не написали имя";
   private static final String CLEARED_MESSAGE = "Очистил список друзей";
   private static final String LIST_TITLE = "Friends";
   private static final String RELOADED_MESSAGE = "Обновил список друзей";
   private static final String HELP_TITLE = "Friends";
   private static final String ADD_HELP_USAGE = ".friend add <name>";
   private static final String ADD_HELP_DESCRIPTION = "добавляет в друзья";
   private static final String DELETE_HELP_USAGE = ".friend delete <name>";
   private static final String DELETE_HELP_DESCRIPTION = "удаляет из друзей";
   private static final String CLEAR_HELP_USAGE = ".friend clear";
   private static final String CLEAR_HELP_DESCRIPTION = "чистит список друзей";
   private static final String LIST_HELP_USAGE = ".friend list";
   private static final String LIST_HELP_DESCRIPTION = "показывает список друзей";
   private static final String RELOAD_HELP_USAGE = ".friend reload";
   private static final String RELOAD_HELP_DESCRIPTION = "загружает друзей с конфига";
   private static final String ADD_SUGGESTION = ".friend add";
   private static final String DELETE_SUGGESTION = ".friend delete";
   private static final String CLEAR_SUGGESTION = ".friend clear";
   private static final String LIST_SUGGESTION = ".friend list";
   private static final String RELOAD_SUGGESTION = ".friend reload";
   private static final String FRIEND_ITEM_COMMAND = "friend";

   private void showHelp(CommandContext context) {
      context.title(HELP_TITLE);
      context.usage(ADD_HELP_USAGE, ADD_HELP_DESCRIPTION);
      context.usage(DELETE_HELP_USAGE, DELETE_HELP_DESCRIPTION);
      context.usage(CLEAR_HELP_USAGE, CLEAR_HELP_DESCRIPTION);
      context.usage(LIST_HELP_USAGE, LIST_HELP_DESCRIPTION);
      context.usage(RELOAD_HELP_USAGE, RELOAD_HELP_DESCRIPTION);
   }

   private void suggestOnlinePlayers(List<String> suggestions, String prefix) {
      if (Minecraft.getInstance().getConnection() != null) {
         Minecraft.getInstance()
            .getConnection()
            .getListedOnlinePlayers()
            .forEach(
               playerInfo -> this.addMatchingSuggestion(
                  suggestions, ".friend add " + playerInfo.getProfile().getName(), ".friend add " + prefix
               )
            );
      }
   }

   @Override
   public void execute(CommandContext context) {
      if (!context.has(0)) {
         this.showHelp(context);
      } else {
         FriendManager friendManager = this.getFriendManager();
         switch (context.arg(0)) {
            case ADD_ACTION:
               this.addFriend(context, friendManager);
               break;
            case DELETE_ACTION:
               this.removeFriend(context, friendManager);
               break;
            case CLEAR_ACTION:
               this.clearFriends(context, friendManager);
               break;
            case LIST_ACTION:
               this.listFriends(context, friendManager);
               break;
            case RELOAD_ACTION:
               this.reloadFriends(context, friendManager);
               break;
            default:
               this.showHelp(context);
         }
      }
   }

   private void removeFriend(CommandContext context, FriendManager friendManager) {
      if (!context.has(1)) {
         context.fail(ADD_NAME_REQUIRED);
      } else if (!friendManager.isFriend(context.arg(1))) {
         context.fail("Друг не найден: " + context.arg(1));
      } else {
         friendManager.removeFriend(context.arg(1));
         context.ok("Удалил друга: " + context.arg(1));
      }
   }

   private void listFriends(CommandContext context, FriendManager friendManager) {
      context.title(LIST_TITLE);
      friendManager.getFriends().stream().sorted().forEach(friendName -> context.item(friendName, FRIEND_ITEM_COMMAND));
   }

   private void reloadFriends(CommandContext context, FriendManager friendManager) {
      friendManager.load();
      context.ok(RELOADED_MESSAGE);
   }

   private void addFriend(CommandContext context, FriendManager friendManager) {
      if (!context.has(1)) {
         context.fail(DELETE_NAME_REQUIRED);
      } else {
         friendManager.addFriend(context.arg(1));
         context.ok("Добавил друга: " + context.arg(1));
      }
   }

   private void suggestActions(List<String> suggestions, String prefix) {
      this.addMatchingSuggestion(suggestions, ADD_SUGGESTION, ".friend " + prefix);
      this.addMatchingSuggestion(suggestions, DELETE_SUGGESTION, ".friend " + prefix);
      this.addMatchingSuggestion(suggestions, CLEAR_SUGGESTION, ".friend " + prefix);
      this.addMatchingSuggestion(suggestions, LIST_SUGGESTION, ".friend " + prefix);
      this.addMatchingSuggestion(suggestions, RELOAD_SUGGESTION, ".friend " + prefix);
   }

   @Override
   public String getDescription() {
      return DESCRIPTION;
   }

   @Override
   public String getName() {
      return COMMAND_NAME;
   }

   private FriendManager getFriendManager() {
      return BritvaClient.getInstance().getFriendManager();
   }

   private void addMatchingSuggestion(List<String> suggestions, String candidate, String prefix) {
      if (candidate.toLowerCase().startsWith(prefix.toLowerCase())) {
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
         } else if (!context.has(2)) {
            if (action.equals(ADD_SUGGESTION_ACTION)) {
               this.suggestOnlinePlayers(suggestions, context.has(1) ? context.arg(1) : "");
            }

            if (action.equals(DELETE_SUGGESTION_ACTION)) {
               this.getFriendManager()
                  .getFriends()
                  .forEach(
                     friendName -> this.addMatchingSuggestion(
                        suggestions, ".friend delete " + friendName, ".friend delete " + context.arg(1)
                     )
                  );
            }
         }
      }
   }

   private void clearFriends(CommandContext context, FriendManager friendManager) {
      friendManager.clear();
      context.ok(CLEARED_MESSAGE);
   }

   @Override
   public String getUsage() {
      return USAGE;
   }
}
