package britva.client.command;

import java.util.List;

public interface ClientCommand {
   String getName();

   default void suggest(CommandContext context, List<String> suggestions) {
   }

   void execute(CommandContext context);

   default String getUsage() {
      return "." + this.getName();
   }

   default boolean isAdminOnly() {
      return false;
   }

   String getDescription();
}
