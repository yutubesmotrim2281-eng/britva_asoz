package sg;

import britva.client.module.api.Category;

public final class HudLabelFormatter {
   private static final String UNASSIGNED_KEY = "KEY";
   private static final String MISSING_KEY_LABEL = "—";
   private static final String MOUSE_LEFT_KEY = "MB1";
   private static final String MOUSE_RIGHT_KEY = "MB2";
   private static final String MOUSE_MIDDLE_KEY = "MB3";
   private static final String LEFT_SHIFT_KEY = "L_SHIFT";
   private static final String RIGHT_SHIFT_KEY = "R_SHIFT";
   private static final String LEFT_CONTROL_KEY = "L_CTRL";
   private static final String RIGHT_CONTROL_KEY = "R_CTRL";
   private static final String LEFT_ALT_KEY = "L_ALT";
   private static final String RIGHT_ALT_KEY = "R_ALT";
   private static final String LEFT_SUPER_KEY = "L_SUPER";
   private static final String RIGHT_SUPER_KEY = "R_SUPER";
   private static final String SPACE_KEY = "SPACE";
   private static final String ENTER_KEY = "ENTER";
   private static final String KEYPAD_ENTER_KEY = "KP_ENTER";
   private static final String ESCAPE_KEY = "ESCAPE";
   private static final String BACKSPACE_KEY = "BACK";
   private static final String TAB_KEY = "TAB";
   private static final String DELETE_KEY = "DELETE";
   private static final String INSERT_KEY = "INSRT";
   private static final String HOME_KEY = "HOME";
   private static final String END_KEY = "END";
   private static final String PAGE_UP_KEY = "PAGEUP";
   private static final String PAGE_DOWN_KEY = "PAGEDW";
   private static final String UP_KEY = "UP";
   private static final String DOWN_KEY = "DOWN";
   private static final String LEFT_KEY = "LEFT";
   private static final String RIGHT_KEY = "RIGHT";
   private static final String CAPS_LOCK_KEY = "CLOCK";
   private static final String NUM_LOCK_KEY = "NLOCK";
   private static final String SCROLL_LOCK_KEY = "SCRLOCK";
   private static final String PRINT_SCREEN_KEY = "PRINT";
   private static final String MENU_KEY = "MENU";
   private static final String PAUSE_KEY = "PAUSE";
   private static final String BACKSLASH_KEY = "BACKSLASH";
   private static final String KEYPAD_DECIMAL_KEY = "KP_DECIMAL";
   private static final String KEYPAD_DIVIDE_KEY = "KP_DIVIDE";
   private static final String KEYPAD_MULTIPLY_KEY = "KP_MULTIPLY";
   private static final String KEYPAD_SUBTRACT_KEY = "KP_SUBTRACT";
   private static final String KEYPAD_ADD_KEY = "KP_PLUS";
   private static final String KEYPAD_EQUAL_KEY = "KP_EQUAL";
   private static final String MOUSE_LEFT_LABEL = "ЛКМ";
   private static final String MOUSE_RIGHT_LABEL = "ПКМ";
   private static final String MOUSE_MIDDLE_LABEL = "СКМ";
   private static final String SHIFT_LABEL = "Shift";
   private static final String CONTROL_LABEL = "Ctrl";
   private static final String ALT_LABEL = "Alt";
   private static final String SUPER_LABEL = "Win";
   private static final String SPACE_LABEL = "Space";
   private static final String ENTER_LABEL = "Enter";
   private static final String ESCAPE_LABEL = "Esc";
   private static final String BACKSPACE_LABEL = "Back";
   private static final String TAB_LABEL = "Tab";
   private static final String DELETE_LABEL = "Del";
   private static final String INSERT_LABEL = "Ins";
   private static final String HOME_LABEL = "Home";
   private static final String END_LABEL = "End";
   private static final String PAGE_UP_LABEL = "PgUp";
   private static final String PAGE_DOWN_LABEL = "PgDn";
   private static final String UP_LABEL = "↑";
   private static final String DOWN_LABEL = "↓";
   private static final String LEFT_LABEL = "←";
   private static final String RIGHT_LABEL = "→";
   private static final String CAPS_LOCK_LABEL = "Caps";
   private static final String NUM_LOCK_LABEL = "Num";
   private static final String SCROLL_LOCK_LABEL = "Scroll";
   private static final String PRINT_SCREEN_LABEL = "PrtSc";
   private static final String MENU_LABEL = "Menu";
   private static final String PAUSE_LABEL = "Pause";
   private static final String BACKSLASH_LABEL = "\\";
   private static final String KEYPAD_DECIMAL_LABEL = "Num.";
   private static final String KEYPAD_DIVIDE_LABEL = "Num/";
   private static final String KEYPAD_MULTIPLY_LABEL = "Num*";
   private static final String KEYPAD_SUBTRACT_LABEL = "Num-";
   private static final String KEYPAD_ADD_LABEL = "Num+";
   private static final String KEYPAD_EQUAL_LABEL = "Num=";
   private static final String MOUSE_KEY_PREFIX = "MB";
   private static final String KEYPAD_KEY_PREFIX = "NUMP";

   public static String formatKeyName(String keyName) {
      if (keyName != null && !keyName.isEmpty() && !keyName.equals(UNASSIGNED_KEY)) {
         switch (keyName) {
            case MOUSE_LEFT_KEY:
               return MOUSE_LEFT_LABEL;
            case MOUSE_RIGHT_KEY:
               return MOUSE_RIGHT_LABEL;
            case MOUSE_MIDDLE_KEY:
               return MOUSE_MIDDLE_LABEL;
            case LEFT_SHIFT_KEY:
            case RIGHT_SHIFT_KEY:
               return SHIFT_LABEL;
            case LEFT_CONTROL_KEY:
            case RIGHT_CONTROL_KEY:
               return CONTROL_LABEL;
            case LEFT_ALT_KEY:
            case RIGHT_ALT_KEY:
               return ALT_LABEL;
            case LEFT_SUPER_KEY:
            case RIGHT_SUPER_KEY:
               return SUPER_LABEL;
            case SPACE_KEY:
               return SPACE_LABEL;
            case ENTER_KEY:
            case KEYPAD_ENTER_KEY:
               return ENTER_LABEL;
            case ESCAPE_KEY:
               return ESCAPE_LABEL;
            case BACKSPACE_KEY:
               return BACKSPACE_LABEL;
            case TAB_KEY:
               return TAB_LABEL;
            case DELETE_KEY:
               return DELETE_LABEL;
            case INSERT_KEY:
               return INSERT_LABEL;
            case HOME_KEY:
               return HOME_LABEL;
            case END_KEY:
               return END_LABEL;
            case PAGE_UP_KEY:
               return PAGE_UP_LABEL;
            case PAGE_DOWN_KEY:
               return PAGE_DOWN_LABEL;
            case UP_KEY:
               return UP_LABEL;
            case DOWN_KEY:
               return DOWN_LABEL;
            case LEFT_KEY:
               return LEFT_LABEL;
            case RIGHT_KEY:
               return RIGHT_LABEL;
            case CAPS_LOCK_KEY:
               return CAPS_LOCK_LABEL;
            case NUM_LOCK_KEY:
               return NUM_LOCK_LABEL;
            case SCROLL_LOCK_KEY:
               return SCROLL_LOCK_LABEL;
            case PRINT_SCREEN_KEY:
               return PRINT_SCREEN_LABEL;
            case MENU_KEY:
               return MENU_LABEL;
            case PAUSE_KEY:
               return PAUSE_LABEL;
            case BACKSLASH_KEY:
               return BACKSLASH_LABEL;
            case KEYPAD_DECIMAL_KEY:
               return KEYPAD_DECIMAL_LABEL;
            case KEYPAD_DIVIDE_KEY:
               return KEYPAD_DIVIDE_LABEL;
            case KEYPAD_MULTIPLY_KEY:
               return KEYPAD_MULTIPLY_LABEL;
            case KEYPAD_SUBTRACT_KEY:
               return KEYPAD_SUBTRACT_LABEL;
            case KEYPAD_ADD_KEY:
               return KEYPAD_ADD_LABEL;
            case KEYPAD_EQUAL_KEY:
               return KEYPAD_EQUAL_LABEL;
            default:
               if (keyName.startsWith(MOUSE_KEY_PREFIX)) {
                  return "M" + keyName.substring(2);
               } else {
                  return keyName.startsWith(KEYPAD_KEY_PREFIX) ? "Num" + keyName.substring(4) : keyName;
               }
         }
      } else {
         return MISSING_KEY_LABEL;
      }
   }

   public static int getCategoryIconCode(Category category) {
      if (category == null) {
         return 66;
      }

      return switch (category) {
         case Combat -> 70;
         case Movement -> 97;
         case Render -> 67;
         case Player -> 71;
         case Utils -> 66;
      };
   }

   private HudLabelFormatter() {
   }
}
