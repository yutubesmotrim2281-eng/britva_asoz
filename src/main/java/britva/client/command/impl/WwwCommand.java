package britva.client.command.impl;

import britva.client.api.MinecraftAccess;
import britva.client.command.ClientCommand;
import britva.client.command.CommandContext;
import britva.client.util.world.ClientWorldUtils;
import java.util.List;

public final class WwwCommand implements MinecraftAccess, ClientCommand {
   private static final String COMMAND_NAME = "www";
   private static final String USAGE = ".www";
   private static final String MATCH_MESSAGE = "да";
   private static final String NO_MATCH_MESSAGE = "нет";

   @Override
   public String getName() {
      return COMMAND_NAME;
   }

   @Override
   public void execute(CommandContext context) {
      if (ClientWorldUtils.matchesFunTimeTabContext()) {
         context.ok(MATCH_MESSAGE);
      } else {
         context.fail(NO_MATCH_MESSAGE);
      }
   }

   @Override
   public void suggest(CommandContext context, List<String> suggestions) {
   }

   @Override
   public String getDescription() {
      return "";
   }

   @Override
   public String getUsage() {
      return USAGE;
   }
}
