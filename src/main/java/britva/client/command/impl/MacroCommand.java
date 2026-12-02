package britva.client.command.impl;

import britva.client.BritvaClient;
import britva.client.command.ClientCommand;
import britva.client.command.CommandContext;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;

public final class MacroCommand implements ClientCommand {
   private static final Map<Integer, String> macrosByKey = new LinkedHashMap<>();
   private static boolean initialized = false;
   private static final String[] keySuggestions = new String[]{
      MacroCommand.SUGGEST_KEY_A,
      MacroCommand.SUGGEST_KEY_B,
      MacroCommand.SUGGEST_KEY_C,
      MacroCommand.SUGGEST_KEY_D,
      MacroCommand.SUGGEST_KEY_E,
      MacroCommand.SUGGEST_KEY_F,
      MacroCommand.SUGGEST_KEY_G,
      MacroCommand.SUGGEST_KEY_H,
      MacroCommand.SUGGEST_KEY_I,
      MacroCommand.SUGGEST_KEY_J,
      MacroCommand.SUGGEST_KEY_K,
      MacroCommand.SUGGEST_KEY_L,
      MacroCommand.SUGGEST_KEY_M,
      MacroCommand.SUGGEST_KEY_N,
      MacroCommand.SUGGEST_KEY_O,
      MacroCommand.SUGGEST_KEY_P,
      MacroCommand.SUGGEST_KEY_Q,
      MacroCommand.SUGGEST_KEY_R,
      MacroCommand.SUGGEST_KEY_S,
      MacroCommand.SUGGEST_KEY_T,
      MacroCommand.SUGGEST_KEY_U,
      MacroCommand.SUGGEST_KEY_V,
      MacroCommand.SUGGEST_KEY_W,
      MacroCommand.SUGGEST_KEY_X,
      MacroCommand.SUGGEST_KEY_Y,
      MacroCommand.SUGGEST_KEY_Z,
      MacroCommand.SUGGEST_KEY_0,
      MacroCommand.SUGGEST_KEY_1,
      MacroCommand.SUGGEST_KEY_2,
      MacroCommand.SUGGEST_KEY_3,
      MacroCommand.SUGGEST_KEY_4,
      MacroCommand.SUGGEST_KEY_5,
      MacroCommand.SUGGEST_KEY_6,
      MacroCommand.SUGGEST_KEY_7,
      MacroCommand.SUGGEST_KEY_8,
      MacroCommand.SUGGEST_KEY_9,
      MacroCommand.SUGGEST_KEY_F1,
      MacroCommand.SUGGEST_KEY_F2,
      MacroCommand.SUGGEST_KEY_F3,
      MacroCommand.SUGGEST_KEY_F4,
      MacroCommand.SUGGEST_KEY_F5,
      MacroCommand.SUGGEST_KEY_F6,
      MacroCommand.SUGGEST_KEY_F7,
      MacroCommand.SUGGEST_KEY_F8,
      MacroCommand.SUGGEST_KEY_F9,
      MacroCommand.SUGGEST_KEY_F10,
      MacroCommand.SUGGEST_KEY_F11,
      MacroCommand.SUGGEST_KEY_F12,
      MacroCommand.SUGGEST_KEY_NUMPAD0,
      MacroCommand.SUGGEST_KEY_NUMPAD1,
      MacroCommand.SUGGEST_KEY_NUMPAD2,
      MacroCommand.SUGGEST_KEY_NUMPAD3,
      MacroCommand.SUGGEST_KEY_NUMPAD4,
      MacroCommand.SUGGEST_KEY_NUMPAD5,
      MacroCommand.SUGGEST_KEY_NUMPAD6,
      MacroCommand.SUGGEST_KEY_NUMPAD7,
      MacroCommand.SUGGEST_KEY_NUMPAD8,
      MacroCommand.SUGGEST_KEY_NUMPAD9,
      MacroCommand.SUGGEST_KEY_SPACE,
      MacroCommand.SUGGEST_KEY_SHIFT,
      MacroCommand.SUGGEST_KEY_CTRL,
      MacroCommand.SUGGEST_KEY_ALT,
      MacroCommand.SUGGEST_KEY_TAB,
      MacroCommand.SUGGEST_KEY_UP,
      MacroCommand.SUGGEST_KEY_DOWN,
      MacroCommand.SUGGEST_KEY_LEFT,
      MacroCommand.SUGGEST_KEY_RIGHT,
      MacroCommand.SUGGEST_KEY_HOME,
      MacroCommand.SUGGEST_KEY_END,
      MacroCommand.SUGGEST_KEY_INSERT,
      MacroCommand.SUGGEST_KEY_DELETE,
      MacroCommand.SUGGEST_KEY_PAGEUP,
      MacroCommand.SUGGEST_KEY_PAGEDOWN
   };
   private static final String[] commandSuggestions = new String[]{
      MacroCommand.SUGGEST_COMMAND_SPAWN,
      MacroCommand.SUGGEST_COMMAND_HOME,
      MacroCommand.SUGGEST_COMMAND_TPA,
      MacroCommand.SUGGEST_COMMAND_AH,
      MacroCommand.SUGGEST_COMMAND_MSG,
      MacroCommand.SUGGEST_COMMAND_PAY,
      MacroCommand.SUGGEST_COMMAND_KIT,
      MacroCommand.SUGGEST_COMMAND_WARP,
      MacroCommand.SUGGEST_COMMAND_RTP,
      MacroCommand.SUGGEST_COMMAND_BACK,
      MacroCommand.SUGGEST_COMMAND_SETHOME,
      MacroCommand.SUGGEST_COMMAND_ENDERCHEST,
      MacroCommand.SUGGEST_COMMAND_CRAFT
   };
   private static final String COMMAND_NAME = "macro";
   private static final String DESCRIPTION = "макросы: клавиша → команда";
   private static final String USAGE = ".macro <add|list|remove|clear> ...";
   private static final String USAGE_MESSAGE = "Использование: .macro <add|list|remove|clear>";
   private static final String ADD_SUBCOMMAND = "add";
   private static final String LIST_SUBCOMMAND = "list";
   private static final String REMOVE_SUBCOMMAND = "remove";
   private static final String REMOVE_SUBCOMMAND_ALIAS = "rem";
   private static final String DELETE_SUBCOMMAND_ALIAS = "del";
   private static final String CLEAR_SUBCOMMAND = "clear";
   private static final String UNKNOWN_SUBCOMMAND_MESSAGE = "Неизвестно. Доступно: add, list, remove, clear";
   private static final String ADD_USAGE_MESSAGE = "Использование: .macro add <клавиша> <текст>";
   private static final String EMPTY_MACRO_MESSAGE = "Пустой текст макроса";
   private static final String NO_MACROS_MESSAGE = "Макросов нет";
   private static final String REMOVE_USAGE_MESSAGE = "Использование: .macro remove <клавиша>";
   private static final String SERVER_COMMAND_PREFIX = "/";
   private static final String CONFIG_DIRECTORY_NAME = "britva";
   private static final String MACRO_FILE_NAME = "macros.txt";
   private static final String PARSE_FUNCTION_KEY_PREFIX = "F";
   private static final String PARSE_NUMPAD_KEY_PREFIX = "NUMPAD";
   private static final String PARSE_KEY_SPACE = "SPACE";
   private static final String PARSE_KEY_ENTER = "ENTER";
   private static final String PARSE_KEY_TAB = "TAB";
   private static final String PARSE_KEY_LSHIFT = "LSHIFT";
   private static final String PARSE_KEY_SHIFT = "SHIFT";
   private static final String PARSE_KEY_RSHIFT = "RSHIFT";
   private static final String PARSE_KEY_LCTRL = "LCTRL";
   private static final String PARSE_KEY_CTRL = "CTRL";
   private static final String PARSE_KEY_RCTRL = "RCTRL";
   private static final String PARSE_KEY_LALT = "LALT";
   private static final String PARSE_KEY_ALT = "ALT";
   private static final String PARSE_KEY_RALT = "RALT";
   private static final String PARSE_KEY_UP = "UP";
   private static final String PARSE_KEY_DOWN = "DOWN";
   private static final String PARSE_KEY_LEFT = "LEFT";
   private static final String PARSE_KEY_RIGHT = "RIGHT";
   private static final String PARSE_KEY_CAPS = "CAPS";
   private static final String PARSE_KEY_CAPSLOCK = "CAPSLOCK";
   private static final String PARSE_KEY_ESC = "ESC";
   private static final String PARSE_KEY_ESCAPE = "ESCAPE";
   private static final String PARSE_KEY_BACKSPACE = "BACKSPACE";
   private static final String PARSE_KEY_DELETE = "DELETE";
   private static final String PARSE_KEY_DEL = "DEL";
   private static final String PARSE_KEY_INSERT = "INSERT";
   private static final String PARSE_KEY_INS = "INS";
   private static final String PARSE_KEY_HOME = "HOME";
   private static final String PARSE_KEY_END = "END";
   private static final String PARSE_KEY_PAGEUP = "PAGEUP";
   private static final String PARSE_KEY_PAGEDOWN = "PAGEDOWN";
   private static final String PARSE_KEY_MINUS = "MINUS";
   private static final String PARSE_KEY_EQUAL = "EQUAL";
   private static final String PARSE_KEY_COMMA = "COMMA";
   private static final String PARSE_KEY_PERIOD = "PERIOD";
   private static final String PARSE_KEY_SLASH = "SLASH";
   private static final String PARSE_KEY_SEMICOLON = "SEMICOLON";
   private static final String DISPLAY_KEY_SPACE = "SPACE";
   private static final String DISPLAY_KEY_ENTER = "ENTER";
   private static final String DISPLAY_KEY_TAB = "TAB";
   private static final String DISPLAY_KEY_LSHIFT = "LSHIFT";
   private static final String DISPLAY_KEY_RSHIFT = "RSHIFT";
   private static final String DISPLAY_KEY_LCTRL = "LCTRL";
   private static final String DISPLAY_KEY_RCTRL = "RCTRL";
   private static final String DISPLAY_KEY_LALT = "LALT";
   private static final String DISPLAY_KEY_RALT = "RALT";
   private static final String DISPLAY_KEY_UP = "UP";
   private static final String DISPLAY_KEY_DOWN = "DOWN";
   private static final String DISPLAY_KEY_LEFT = "LEFT";
   private static final String DISPLAY_KEY_RIGHT = "RIGHT";
   private static final String DISPLAY_KEY_CAPS = "CAPS";
   private static final String DISPLAY_KEY_ESC = "ESC";
   private static final String DISPLAY_KEY_BACKSPACE = "BACKSPACE";
   private static final String DISPLAY_KEY_DELETE = "DELETE";
   private static final String DISPLAY_KEY_INSERT = "INSERT";
   private static final String DISPLAY_KEY_HOME = "HOME";
   private static final String DISPLAY_KEY_END = "END";
   private static final String DISPLAY_KEY_PAGEUP = "PAGEUP";
   private static final String DISPLAY_KEY_PAGEDOWN = "PAGEDOWN";
   private static final String DISPLAY_KEY_MINUS = "MINUS";
   private static final String DISPLAY_KEY_EQUAL = "EQUAL";
   private static final String DISPLAY_KEY_COMMA = "COMMA";
   private static final String DISPLAY_KEY_PERIOD = "PERIOD";
   private static final String DISPLAY_KEY_SLASH = "SLASH";
   private static final String DISPLAY_KEY_SEMICOLON = "SEMICOLON";
   private static final String SUGGEST_ADD_SUBCOMMAND = "add";
   private static final String SUGGEST_LIST_SUBCOMMAND = "list";
   private static final String SUGGEST_REMOVE_SUBCOMMAND = "remove";
   private static final String SUGGEST_CLEAR_SUBCOMMAND = "clear";
   private static final String SUGGEST_ADD_KEYS_SUBCOMMAND = "add";
   private static final String SUGGEST_REMOVE_KEYS_SUBCOMMAND = "remove";
   private static final String SUGGEST_REMOVE_KEYS_ALIAS = "rem";
   private static final String SUGGEST_DELETE_KEYS_ALIAS = "del";
   private static final String SUGGEST_KEY_A = "A";
   private static final String SUGGEST_KEY_B = "B";
   private static final String SUGGEST_KEY_C = "C";
   private static final String SUGGEST_KEY_D = "D";
   private static final String SUGGEST_KEY_E = "E";
   private static final String SUGGEST_KEY_F = "F";
   private static final String SUGGEST_KEY_G = "G";
   private static final String SUGGEST_KEY_H = "H";
   private static final String SUGGEST_KEY_I = "I";
   private static final String SUGGEST_KEY_J = "J";
   private static final String SUGGEST_KEY_K = "K";
   private static final String SUGGEST_KEY_L = "L";
   private static final String SUGGEST_KEY_M = "M";
   private static final String SUGGEST_KEY_N = "N";
   private static final String SUGGEST_KEY_O = "O";
   private static final String SUGGEST_KEY_P = "P";
   private static final String SUGGEST_KEY_Q = "Q";
   private static final String SUGGEST_KEY_R = "R";
   private static final String SUGGEST_KEY_S = "S";
   private static final String SUGGEST_KEY_T = "T";
   private static final String SUGGEST_KEY_U = "U";
   private static final String SUGGEST_KEY_V = "V";
   private static final String SUGGEST_KEY_W = "W";
   private static final String SUGGEST_KEY_X = "X";
   private static final String SUGGEST_KEY_Y = "Y";
   private static final String SUGGEST_KEY_Z = "Z";
   private static final String SUGGEST_KEY_0 = "0";
   private static final String SUGGEST_KEY_1 = "1";
   private static final String SUGGEST_KEY_2 = "2";
   private static final String SUGGEST_KEY_3 = "3";
   private static final String SUGGEST_KEY_4 = "4";
   private static final String SUGGEST_KEY_5 = "5";
   private static final String SUGGEST_KEY_6 = "6";
   private static final String SUGGEST_KEY_7 = "7";
   private static final String SUGGEST_KEY_8 = "8";
   private static final String SUGGEST_KEY_9 = "9";
   private static final String SUGGEST_KEY_F1 = "F1";
   private static final String SUGGEST_KEY_F2 = "F2";
   private static final String SUGGEST_KEY_F3 = "F3";
   private static final String SUGGEST_KEY_F4 = "F4";
   private static final String SUGGEST_KEY_F5 = "F5";
   private static final String SUGGEST_KEY_F6 = "F6";
   private static final String SUGGEST_KEY_F7 = "F7";
   private static final String SUGGEST_KEY_F8 = "F8";
   private static final String SUGGEST_KEY_F9 = "F9";
   private static final String SUGGEST_KEY_F10 = "F10";
   private static final String SUGGEST_KEY_F11 = "F11";
   private static final String SUGGEST_KEY_F12 = "F12";
   private static final String SUGGEST_KEY_NUMPAD0 = "NUMPAD0";
   private static final String SUGGEST_KEY_NUMPAD1 = "NUMPAD1";
   private static final String SUGGEST_KEY_NUMPAD2 = "NUMPAD2";
   private static final String SUGGEST_KEY_NUMPAD3 = "NUMPAD3";
   private static final String SUGGEST_KEY_NUMPAD4 = "NUMPAD4";
   private static final String SUGGEST_KEY_NUMPAD5 = "NUMPAD5";
   private static final String SUGGEST_KEY_NUMPAD6 = "NUMPAD6";
   private static final String SUGGEST_KEY_NUMPAD7 = "NUMPAD7";
   private static final String SUGGEST_KEY_NUMPAD8 = "NUMPAD8";
   private static final String SUGGEST_KEY_NUMPAD9 = "NUMPAD9";
   private static final String SUGGEST_KEY_SPACE = "SPACE";
   private static final String SUGGEST_KEY_SHIFT = "SHIFT";
   private static final String SUGGEST_KEY_CTRL = "CTRL";
   private static final String SUGGEST_KEY_ALT = "ALT";
   private static final String SUGGEST_KEY_TAB = "TAB";
   private static final String SUGGEST_KEY_UP = "UP";
   private static final String SUGGEST_KEY_DOWN = "DOWN";
   private static final String SUGGEST_KEY_LEFT = "LEFT";
   private static final String SUGGEST_KEY_RIGHT = "RIGHT";
   private static final String SUGGEST_KEY_HOME = "HOME";
   private static final String SUGGEST_KEY_END = "END";
   private static final String SUGGEST_KEY_INSERT = "INSERT";
   private static final String SUGGEST_KEY_DELETE = "DELETE";
   private static final String SUGGEST_KEY_PAGEUP = "PAGEUP";
   private static final String SUGGEST_KEY_PAGEDOWN = "PAGEDOWN";
   private static final String SUGGEST_COMMAND_SPAWN = "/spawn";
   private static final String SUGGEST_COMMAND_HOME = "/home";
   private static final String SUGGEST_COMMAND_TPA = "/tpa";
   private static final String SUGGEST_COMMAND_AH = "/ah";
   private static final String SUGGEST_COMMAND_MSG = "/msg";
   private static final String SUGGEST_COMMAND_PAY = "/pay";
   private static final String SUGGEST_COMMAND_KIT = "/kit";
   private static final String SUGGEST_COMMAND_WARP = "/warp";
   private static final String SUGGEST_COMMAND_RTP = "/rtp";
   private static final String SUGGEST_COMMAND_BACK = "/back";
   private static final String SUGGEST_COMMAND_SETHOME = "/sethome";
   private static final String SUGGEST_COMMAND_ENDERCHEST = "/enderchest";
   private static final String SUGGEST_COMMAND_CRAFT = "/craft";

   private static String joinArguments(CommandContext context, int startArgument) {
      StringBuilder text = new StringBuilder();

      for (int argumentIndex = startArgument; context.has(argumentIndex); argumentIndex++) {
         if (text.length() > 0) {
            text.append(' ');
         }

         text.append(context.arg(argumentIndex));
      }

      return text.toString().trim();
   }

   private static Path macroFile() {
      return Minecraft.getInstance().gameDirectory.toPath().resolve(CONFIG_DIRECTORY_NAME).resolve(MACRO_FILE_NAME);
   }

   private void addMacro(CommandContext context) {
      if (!context.has(1)) {
         context.fail(ADD_USAGE_MESSAGE);
      } else {
         int key = parseKey(context.arg(1));
         if (key == -1) {
            context.fail("Неизвестная клавиша: " + context.arg(1));
         } else {
            String macroText = joinArguments(context, 2);
            if (macroText.isEmpty()) {
               context.fail(EMPTY_MACRO_MESSAGE);
            } else {
               macrosByKey.put(key, macroText);
               saveMacros();
               context.ok("макрос: " + keyName(key) + " → " + macroText);
            }
         }
      }
   }

   private static String keyName(int key) {
      if (key >= 65 && key <= 90) {
         return String.valueOf((char)(65 + (key - 65)));
      }

      if (key >= 48 && key <= 57) {
         return String.valueOf((char)(48 + (key - 48)));
      }

      if (key >= 290 && key <= 314) {
         return "F" + (key - 290 + 1);
      }

      if (key >= 320 && key <= 329) {
         return "NUMPAD" + (key - 320);
      }

      switch (key) {
         case 32:
            return DISPLAY_KEY_SPACE;
         case 44:
            return DISPLAY_KEY_COMMA;
         case 45:
            return DISPLAY_KEY_MINUS;
         case 46:
            return DISPLAY_KEY_PERIOD;
         case 47:
            return DISPLAY_KEY_SLASH;
         case 59:
            return DISPLAY_KEY_SEMICOLON;
         case 61:
            return DISPLAY_KEY_EQUAL;
         case 256:
            return DISPLAY_KEY_ESC;
         case 257:
            return DISPLAY_KEY_ENTER;
         case 258:
            return DISPLAY_KEY_TAB;
         case 259:
            return DISPLAY_KEY_BACKSPACE;
         case 260:
            return DISPLAY_KEY_INSERT;
         case 261:
            return DISPLAY_KEY_DELETE;
         case 262:
            return DISPLAY_KEY_RIGHT;
         case 263:
            return DISPLAY_KEY_LEFT;
         case 264:
            return DISPLAY_KEY_DOWN;
         case 265:
            return DISPLAY_KEY_UP;
         case 266:
            return DISPLAY_KEY_PAGEUP;
         case 267:
            return DISPLAY_KEY_PAGEDOWN;
         case 268:
            return DISPLAY_KEY_HOME;
         case 269:
            return DISPLAY_KEY_END;
         case 280:
            return DISPLAY_KEY_CAPS;
         case 340:
            return DISPLAY_KEY_LSHIFT;
         case 341:
            return DISPLAY_KEY_LCTRL;
         case 342:
            return DISPLAY_KEY_LALT;
         case 344:
            return DISPLAY_KEY_RSHIFT;
         case 345:
            return DISPLAY_KEY_RCTRL;
         case 346:
            return DISPLAY_KEY_RALT;
         default:
            return "KEY_" + key;
      }
   }

   public static boolean executeForKey(int key) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.screen != null) {
         return false;
      }

      if (BritvaClient.isTextInputActive()) {
         return false;
      }

      if (minecraft.player == null) {
         return false;
      }

      String macroText = macrosByKey.get(key);
      if (macroText == null) {
         return false;
      }

      if (macroText.startsWith(SERVER_COMMAND_PREFIX)) {
         minecraft.player.connection.sendCommand(macroText.substring(1));
      } else {
         minecraft.player.connection.sendChat(macroText);
      }

      return true;
   }

   @Override
   public String getName() {
      return COMMAND_NAME;
   }

   private static void loadMacros() {
      try {
         Path file = macroFile();
         if (!Files.exists(file)) {
            return;
         }

         macrosByKey.clear();

         for (String line : Files.readAllLines(file)) {
            String trimmedLine = line.trim();
            if (!trimmedLine.isEmpty()) {
               int separatorIndex = trimmedLine.indexOf(61);
               if (separatorIndex > 0) {
                  try {
                     int key = Integer.parseInt(trimmedLine.substring(0, separatorIndex).trim());
                     String macroText = trimmedLine.substring(separatorIndex + 1);
                     if (!macroText.isEmpty()) {
                        macrosByKey.put(key, macroText);
                     }
                  } catch (NumberFormatException invalidKey) {
                  }
               }
            }
         }
      } catch (Exception readFailure) {
      }
   }

   private static void saveMacros() {
      try {
         Path file = macroFile();
         Files.createDirectories(file.getParent());
         List<String> lines = new ArrayList<>();

         for (Entry<Integer, String> entry : macrosByKey.entrySet()) {
            lines.add(entry.getKey() + "=" + entry.getValue());
         }

         Files.write(file, lines);
      } catch (Exception writeFailure) {
      }
   }

   private void removeMacro(CommandContext context) {
      if (!context.has(1)) {
         context.fail(REMOVE_USAGE_MESSAGE);
      } else {
         int key = parseKey(context.arg(1));
         if (key != -1 && macrosByKey.containsKey(key)) {
            macrosByKey.remove(key);
            saveMacros();
            context.ok("удалён макрос на " + keyName(key));
         } else {
            context.fail("Макрос на клавише " + context.arg(1) + " не найден");
         }
      }
   }

   public static void initialize() {
      if (!initialized) {
         initialized = true;
         loadMacros();
      }
   }

   @Override
   public String getDescription() {
      return DESCRIPTION;
   }

   private void clearMacros(CommandContext context) {
      int removedCount = macrosByKey.size();
      macrosByKey.clear();
      saveMacros();
      context.ok("очищено макросов: " + removedCount);
   }

   @Override
   public String getUsage() {
      return USAGE;
   }

   @Override
   public void suggest(CommandContext context, List<String> suggestions) {
      if (context.has(0) && (!context.has(0) || context.has(1) || context.endsSpace())) {
         String subcommand = context.arg(0).toLowerCase();
         if (subcommand.equals(SUGGEST_ADD_KEYS_SUBCOMMAND)) {
            if (context.has(1) && (!context.has(1) || context.has(2) || context.endsSpace())) {
               if (!context.has(2) || !context.endsSpace()) {
                  String keyArgument = context.arg(1);
                  String commandPrefix = context.has(2) ? context.arg(2).toLowerCase() : "";

                  for (String commandSuggestion : commandSuggestions) {
                     if (commandSuggestion.toLowerCase().startsWith(commandPrefix)) {
                        suggestions.add(".macro add " + keyArgument + " " + commandSuggestion);
                     }
                  }
               }
            } else {
               String keyPrefix = context.has(1) ? context.arg(1).toUpperCase() : "";

               for (String keySuggestion : keySuggestions) {
                  if (keySuggestion.startsWith(keyPrefix)) {
                     suggestions.add(".macro add " + keySuggestion);
                  }
               }
            }
         } else {
            if ((subcommand.equals(SUGGEST_REMOVE_KEYS_SUBCOMMAND) || subcommand.equals(SUGGEST_REMOVE_KEYS_ALIAS) || subcommand.equals(SUGGEST_DELETE_KEYS_ALIAS))
               && (!context.has(1) || !context.endsSpace())) {
               String keyPrefix = context.has(1) ? context.arg(1).toUpperCase() : "";

               for (Integer key : macrosByKey.keySet()) {
                  String displayName = keyName(key);
                  if (displayName.startsWith(keyPrefix)) {
                     suggestions.add(".macro remove " + displayName);
                  }
               }
            }
         }
      } else {
         String subcommandPrefix = context.has(0) ? context.arg(0).toLowerCase() : "";

         for (String subcommandSuggestion : new String[]{SUGGEST_ADD_SUBCOMMAND, SUGGEST_LIST_SUBCOMMAND, SUGGEST_REMOVE_SUBCOMMAND, SUGGEST_CLEAR_SUBCOMMAND}) {
            if (subcommandSuggestion.startsWith(subcommandPrefix)) {
               suggestions.add(".macro " + subcommandSuggestion);
            }
         }
      }
   }

   private static int parseKey(String keyName) {
      if (keyName != null && !keyName.isEmpty()) {
         String normalizedName = keyName.toUpperCase();
         if (normalizedName.length() == 1) {
            char singleCharacter = normalizedName.charAt(0);
            if (singleCharacter >= 'A' && singleCharacter <= 'Z') {
               return 65 + (singleCharacter - 65);
            }

            if (singleCharacter >= '0' && singleCharacter <= '9') {
               return 48 + (singleCharacter - 48);
            }
         }

         if (normalizedName.startsWith(PARSE_FUNCTION_KEY_PREFIX) && normalizedName.length() >= 2) {
            try {
               int functionKeyIndex = Integer.parseInt(normalizedName.substring(1));
               if (functionKeyIndex >= 1 && functionKeyIndex <= 25) {
                  return 290 + (functionKeyIndex - 1);
               }
            } catch (NumberFormatException invalidFunctionKey) {
            }
         }

         if (normalizedName.startsWith(PARSE_NUMPAD_KEY_PREFIX)) {
            try {
               int numpadIndex = Integer.parseInt(normalizedName.substring(6));
               if (numpadIndex >= 0 && numpadIndex <= 9) {
                  return 320 + numpadIndex;
               }
            } catch (NumberFormatException invalidNumpadKey) {
            }
         }

         switch (normalizedName) {
            case PARSE_KEY_SPACE:
               return 32;
            case PARSE_KEY_ENTER:
               return 257;
            case PARSE_KEY_TAB:
               return 258;
            case PARSE_KEY_LSHIFT:
            case PARSE_KEY_SHIFT:
               return 340;
            case PARSE_KEY_RSHIFT:
               return 344;
            case PARSE_KEY_LCTRL:
            case PARSE_KEY_CTRL:
               return 341;
            case PARSE_KEY_RCTRL:
               return 345;
            case PARSE_KEY_LALT:
            case PARSE_KEY_ALT:
               return 342;
            case PARSE_KEY_RALT:
               return 346;
            case PARSE_KEY_UP:
               return 265;
            case PARSE_KEY_DOWN:
               return 264;
            case PARSE_KEY_LEFT:
               return 263;
            case PARSE_KEY_RIGHT:
               return 262;
            case PARSE_KEY_CAPS:
            case PARSE_KEY_CAPSLOCK:
               return 280;
            case PARSE_KEY_ESC:
            case PARSE_KEY_ESCAPE:
               return 256;
            case PARSE_KEY_BACKSPACE:
               return 259;
            case PARSE_KEY_DELETE:
            case PARSE_KEY_DEL:
               return 261;
            case PARSE_KEY_INSERT:
            case PARSE_KEY_INS:
               return 260;
            case PARSE_KEY_HOME:
               return 268;
            case PARSE_KEY_END:
               return 269;
            case PARSE_KEY_PAGEUP:
               return 266;
            case PARSE_KEY_PAGEDOWN:
               return 267;
            case PARSE_KEY_MINUS:
               return 45;
            case PARSE_KEY_EQUAL:
               return 61;
            case PARSE_KEY_COMMA:
               return 44;
            case PARSE_KEY_PERIOD:
               return 46;
            case PARSE_KEY_SLASH:
               return 47;
            case PARSE_KEY_SEMICOLON:
               return 59;
            default:
               return -1;
         }
      } else {
         return -1;
      }
   }

   @Override
   public void execute(CommandContext context) {
      if (!context.has(0)) {
         context.fail(USAGE_MESSAGE);
      } else {
         String subcommand = context.arg(0).toLowerCase();
         switch (subcommand) {
            case ADD_SUBCOMMAND:
               this.addMacro(context);
               break;
            case LIST_SUBCOMMAND:
               this.listMacros(context);
               break;
            case REMOVE_SUBCOMMAND:
            case REMOVE_SUBCOMMAND_ALIAS:
            case DELETE_SUBCOMMAND_ALIAS:
               this.removeMacro(context);
               break;
            case CLEAR_SUBCOMMAND:
               this.clearMacros(context);
               break;
            default:
               context.fail(UNKNOWN_SUBCOMMAND_MESSAGE);
         }
      }
   }

   static {
      initialize();
   }

   private void listMacros(CommandContext context) {
      if (macrosByKey.isEmpty()) {
         context.fail(NO_MACROS_MESSAGE);
      } else {
         context.title("Макросы (" + macrosByKey.size() + ")");

         for (Entry<Integer, String> entry : macrosByKey.entrySet()) {
            context.item(keyName(entry.getKey()), entry.getValue());
         }
      }
   }
}
