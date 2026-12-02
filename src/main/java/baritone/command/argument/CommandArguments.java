package baritone.command.argument;

import baritone.api.command.argument.ICommandArgument;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CommandArguments {
   private static final Pattern ARG_PATTERN = Pattern.compile("\\S+");

   public static List<ICommandArgument> from(String arg0_me97353a09d85241a, boolean arg1_me97353a09d85241a) {
      List<ICommandArgument> local2_1_me97353a09d85241a = new ArrayList<>();
      Matcher local3_2_me97353a09d85241a = ARG_PATTERN.matcher(arg0_me97353a09d85241a);

      int local4_3_me97353a09d85241a;
      for (local4_3_me97353a09d85241a = -1; local3_2_me97353a09d85241a.find(); local4_3_me97353a09d85241a = local3_2_me97353a09d85241a.end()) {
         local2_1_me97353a09d85241a.add(
            new CommandArgument(
               local2_1_me97353a09d85241a.size(), local3_2_me97353a09d85241a.group(), arg0_me97353a09d85241a.substring(local3_2_me97353a09d85241a.start())
            )
         );
      }

      if (arg1_me97353a09d85241a && local4_3_me97353a09d85241a < arg0_me97353a09d85241a.length()) {
         local2_1_me97353a09d85241a.add(new CommandArgument(local2_1_me97353a09d85241a.size(), "", ""));
      }

      return local2_1_me97353a09d85241a;
   }

   public static List<ICommandArgument> from(String arg0_mfd3b25c5613177b6) {
      return from(arg0_mfd3b25c5613177b6, false);
   }

   public static CommandArgument unknown() {
      return new CommandArgument(-1, "<unknown>", "");
   }

   private CommandArguments() {
   }
}
