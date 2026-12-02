package britva.client.command.impl;

import britva.client.command.ClientCommand;
import britva.client.command.CommandContext;
import britva.client.module.impl.hud.Events;
import britva.client.module.impl.render.HUD;
import java.util.List;
import net.minecraft.client.Minecraft;

public final class GpsCommand implements ClientCommand {
   private static final String COMMAND_NAME = "gps";
   private static final String DESCRIPTION = "ставит GPS-метку в мире (до 3 штук)";
   private static final String USAGE = ".gps <x> [y] <z> [имя]  |  .gps off [имя|номер]";
   private static final String REMOVE_ACTION = "off";
   private static final String ALL_REMOVED_MESSAGE = "Удалил все метки";
   private static final String PLAYER_MISSING_MESSAGE = "Игрок не найден";
   private static final String COORDINATE_USAGE = "Нужно: .gps <x> <z> [имя]  или  .gps <x> <y> <z> [имя]";
   private static final String INVALID_COORDINATES_MESSAGE = "Координаты должны быть числами";
   private static final String MARKER_LIMIT_MESSAGE = "Уже стоят 3 метки, убери одну через .gps off";
   private static final String HUD_REQUIRED_MESSAGE = "Включите HUD";
   private static final String REMOVE_SUGGESTION_ACTION = "off";
   private static final String X_PLACEHOLDER = "x";
   private static final String REMOVE_SUGGESTION = "off";
   private static final String Y_PLACEHOLDER = "y";
   private static final String SECOND_COORDINATE_PLACEHOLDER = "z";
   private static final String THIRD_COORDINATE_PLACEHOLDER = "z";
   private static final String SECOND_COORDINATE_NAME_SUGGESTION = "Дом";
   private static final String THIRD_COORDINATE_NAME_SUGGESTION = "Дом";
   private static final String EMPTY_COMMAND = ".gps";
   private static final String HELP_TITLE = "GPS";
   private static final String PLANAR_HELP_USAGE = ".gps <x> <z> [имя]";
   private static final String PLANAR_HELP_DESCRIPTION = "метка на высоте игрока";
   private static final String SPATIAL_HELP_USAGE = ".gps <x> <y> <z> [имя]";
   private static final String SPATIAL_HELP_DESCRIPTION = "метка с высотой";
   private static final String REMOVE_ALL_HELP_USAGE = ".gps off";
   private static final String REMOVE_ALL_HELP_DESCRIPTION = "убрать все метки";
   private static final String REMOVE_ONE_HELP_USAGE = ".gps off <имя|номер>";
   private static final String REMOVE_ONE_HELP_DESCRIPTION = "убрать одну метку";

   private int getSuggestionArgumentIndex(CommandContext context) {
      int argumentIndex = 0;

      while (context.has(argumentIndex)) {
         argumentIndex++;
      }

      if (argumentIndex == 0) {
         return 0;
      } else {
         return context.endsSpace() ? argumentIndex : argumentIndex - 1;
      }
   }

   @Override
   public String getUsage() {
      return USAGE;
   }

   @Override
   public void execute(CommandContext context) {
      if (!context.has(0)) {
         this.showHelp(context);
      } else if (context.arg(0).equalsIgnoreCase(REMOVE_ACTION)) {
         if (this.requireHud(context)) {
            if (!context.has(1)) {
               Events.clearGpsMarkers();
               context.ok(ALL_REMOVED_MESSAGE);
            } else if (this.isInteger(context.arg(1))) {
               if (Events.removeGpsSlot(Integer.parseInt(context.arg(1)))) {
                  context.ok("Убрал метку " + context.arg(1));
               } else {
                  context.fail("Метка не найдена: " + context.arg(1));
               }
            } else {
               String markerSelector = this.joinArguments(context, 1);
               if (Events.removeGpsByName(markerSelector)) {
                  context.ok("Убрал метку: " + markerSelector);
               } else {
                  context.fail("Метка не найдена: " + markerSelector);
               }
            }
         }
      } else if (Minecraft.getInstance().player == null) {
         context.fail(PLAYER_MISSING_MESSAGE);
      } else if (this.requireHud(context)) {
         int x;
         int y;
         int z;
         String markerName;
         try {
            if (!context.has(1)) {
               context.fail(COORDINATE_USAGE);
               return;
            }

            x = Integer.parseInt(context.arg(0));
            boolean hasHeightCoordinate = context.has(2) && this.isInteger(context.arg(2));
            if (hasHeightCoordinate) {
               y = Integer.parseInt(context.arg(1));
               z = Integer.parseInt(context.arg(2));
               markerName = this.joinArguments(context, 3);
            } else {
               z = Integer.parseInt(context.arg(1));
               y = (int)Math.round(Minecraft.getInstance().player.getY());
               markerName = this.joinArguments(context, 2);
            }
         } catch (NumberFormatException invalidCoordinate) {
            context.fail(INVALID_COORDINATES_MESSAGE);
            return;
         }

         int markerIndex = Events.addGpsMarker(
            x,
            y,
            z,
            markerName.isBlank() ? null : markerName
         );
         if (markerIndex == -1) {
            context.fail(MARKER_LIMIT_MESSAGE);
         } else {
            String displayName = markerName.isBlank() ? "Метка " + markerIndex : markerName;
            context.ok(
               "Поставил метку '"
                  + displayName
                  + "': "
                  + x
                  + " "
                  + y
                  + " "
                  + z
            );
         }
      }
   }

   private void showHelp(CommandContext context) {
      context.title(HELP_TITLE);
      context.usage(PLANAR_HELP_USAGE, PLANAR_HELP_DESCRIPTION);
      context.usage(SPATIAL_HELP_USAGE, SPATIAL_HELP_DESCRIPTION);
      context.usage(REMOVE_ALL_HELP_USAGE, REMOVE_ALL_HELP_DESCRIPTION);
      context.usage(REMOVE_ONE_HELP_USAGE, REMOVE_ONE_HELP_DESCRIPTION);
   }

   @Override
   public String getName() {
      return COMMAND_NAME;
   }

   @Override
   public void suggest(CommandContext context, List<String> suggestions) {
      int argumentIndex = this.getSuggestionArgumentIndex(context);
      if (context.has(argumentIndex)) {
         context.arg(argumentIndex);
      } else {
         String unusedText = "";
      }

      if (argumentIndex == 0) {
         this.addArgumentSuggestion(suggestions, context, argumentIndex, REMOVE_SUGGESTION_ACTION);
         this.addArgumentSuggestion(suggestions, context, argumentIndex, X_PLACEHOLDER);
      } else if (!context.arg(0).equalsIgnoreCase(REMOVE_SUGGESTION)) {
         if (argumentIndex == 1) {
            this.addArgumentSuggestion(suggestions, context, argumentIndex, Y_PLACEHOLDER);
            this.addArgumentSuggestion(suggestions, context, argumentIndex, SECOND_COORDINATE_PLACEHOLDER);
         } else if (argumentIndex == 2) {
            this.addArgumentSuggestion(suggestions, context, argumentIndex, THIRD_COORDINATE_PLACEHOLDER);
            this.addArgumentSuggestion(suggestions, context, argumentIndex, SECOND_COORDINATE_NAME_SUGGESTION);
         } else {
            this.addArgumentSuggestion(suggestions, context, argumentIndex, THIRD_COORDINATE_NAME_SUGGESTION);
         }
      } else if (argumentIndex == 1) {
         for (String markerName : Events.gpsMarkerNames()) {
            this.addArgumentSuggestion(suggestions, context, argumentIndex, markerName);
         }
      }
   }

   private String joinArguments(CommandContext context, int startIndex) {
      StringBuilder joined = new StringBuilder();

      for (int index = startIndex; context.has(index); index++) {
         if (joined.length() > 0) {
            joined.append(' ');
         }

         joined.append(context.arg(index));
      }

      return joined.toString();
   }

   private boolean requireHud(CommandContext context) {
      HUD hud = HUD.INSTANCE.get();
      if (hud != null && hud.isEnabled()) {
         return true;
      }

      context.fail(HUD_REQUIRED_MESSAGE);
      return false;
   }

   @Override
   public String getDescription() {
      return DESCRIPTION;
   }

   private void addArgumentSuggestion(List<String> suggestions, CommandContext context, int argumentIndex, String candidate) {
      StringBuilder commandBuilder = new StringBuilder(EMPTY_COMMAND);

      for (int index = 0; index < argumentIndex; index++) {
         commandBuilder.append(' ').append(context.arg(index));
      }

      commandBuilder.append(' ').append(candidate);
      String commandPrefix = commandBuilder.toString();
      String argumentPrefix = context.has(argumentIndex) ? context.arg(argumentIndex) : "";
      if (candidate.toLowerCase().startsWith(argumentPrefix.toLowerCase())) {
         suggestions.add(commandPrefix);
      }
   }

   private boolean isInteger(String text) {
      if (text != null && !text.isEmpty()) {
         try {
            Integer.parseInt(text);
            return true;
         } catch (NumberFormatException invalidInteger) {
            return false;
         }
      } else {
         return false;
      }
   }

   private void addMatchingSuggestion(List<String> suggestions, String candidate, String prefix) {
      if (candidate.toLowerCase().startsWith(prefix.toLowerCase())) {
         suggestions.add(candidate);
      }
   }
}
