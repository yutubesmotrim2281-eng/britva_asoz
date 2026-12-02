package britva.client.util.input;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import lombok.Generated;

public class KeyNames implements KeyNameLookup {
   private final Map<String, Integer> codesByName = new HashMap<>();
   private final Map<Integer, String> namesByCode = new HashMap<>();
   private static final KeyNames INSTANCE = new KeyNames();
   private static final String KEY_MB1 = "MB1";
   private static final String KEY_MB2 = "MB2";
   private static final String KEY_MB3 = "MB3";
   private static final String KEY_MB4 = "MB4";
   private static final String KEY_MB5 = "MB5";
   private static final String KEY_MB6 = "MB6";
   private static final String KEY_MB7 = "MB7";
   private static final String KEY_MB8 = "MB8";
   private static final String KEY_A = "A";
   private static final String KEY_B = "B";
   private static final String KEY_C = "C";
   private static final String KEY_D = "D";
   private static final String KEY_E = "E";
   private static final String KEY_F = "F";
   private static final String KEY_G = "G";
   private static final String KEY_H = "H";
   private static final String KEY_I = "I";
   private static final String KEY_J = "J";
   private static final String KEY_K = "K";
   private static final String KEY_L = "L";
   private static final String KEY_M = "M";
   private static final String KEY_N = "N";
   private static final String KEY_O = "O";
   private static final String KEY_P = "P";
   private static final String KEY_Q = "Q";
   private static final String KEY_R = "R";
   private static final String KEY_S = "S";
   private static final String KEY_T = "T";
   private static final String KEY_U = "U";
   private static final String KEY_V = "V";
   private static final String KEY_W = "W";
   private static final String KEY_X = "X";
   private static final String KEY_Y = "Y";
   private static final String KEY_Z = "Z";
   private static final String KEY_0 = "0";
   private static final String KEY_1 = "1";
   private static final String KEY_2 = "2";
   private static final String KEY_3 = "3";
   private static final String KEY_4 = "4";
   private static final String KEY_5 = "5";
   private static final String KEY_6 = "6";
   private static final String KEY_7 = "7";
   private static final String KEY_8 = "8";
   private static final String KEY_9 = "9";
   private static final String KEY_F1 = "F1";
   private static final String KEY_F2 = "F2";
   private static final String KEY_F3 = "F3";
   private static final String KEY_F4 = "F4";
   private static final String KEY_F5 = "F5";
   private static final String KEY_F6 = "F6";
   private static final String KEY_F7 = "F7";
   private static final String KEY_F8 = "F8";
   private static final String KEY_F9 = "F9";
   private static final String KEY_F10 = "F10";
   private static final String KEY_F11 = "F11";
   private static final String KEY_F12 = "F12";
   private static final String KEY_F13 = "F13";
   private static final String KEY_F14 = "F14";
   private static final String KEY_F15 = "F15";
   private static final String KEY_F16 = "F16";
   private static final String KEY_F17 = "F17";
   private static final String KEY_F18 = "F18";
   private static final String KEY_F19 = "F19";
   private static final String KEY_F20 = "F20";
   private static final String KEY_F21 = "F21";
   private static final String KEY_F22 = "F22";
   private static final String KEY_F23 = "F23";
   private static final String KEY_F24 = "F24";
   private static final String KEY_F25 = "F25";
   private static final String KEY_NUMP0 = "NUMP0";
   private static final String KEY_NUMP1 = "NUMP1";
   private static final String KEY_NUMP2 = "NUMP2";
   private static final String KEY_NUMP3 = "NUMP3";
   private static final String KEY_NUMP4 = "NUMP4";
   private static final String KEY_NUMP5 = "NUMP5";
   private static final String KEY_NUMP6 = "NUMP6";
   private static final String KEY_NUMP7 = "NUMP7";
   private static final String KEY_NUMP8 = "NUMP8";
   private static final String KEY_NUMP9 = "NUMP9";
   private static final String KEY_SPACE = "SPACE";
   private static final String KEY_ENTER = "ENTER";
   private static final String KEY_ESCAPE = "ESCAPE";
   private static final String KEY_HOME = "HOME";
   private static final String KEY_INSRT = "INSRT";
   private static final String KEY_DELETE = "DELETE";
   private static final String KEY_END = "END";
   private static final String KEY_PAGEUP = "PAGEUP";
   private static final String KEY_PAGEDW = "PAGEDW";
   private static final String KEY_RIGHT = "RIGHT";
   private static final String KEY_LEFT = "LEFT";
   private static final String KEY_DOWN = "DOWN";
   private static final String KEY_UP = "UP";
   private static final String KEY_R_SHIFT = "R_SHIFT";
   private static final String KEY_L_SHIFT = "L_SHIFT";
   private static final String KEY_R_CTRL = "R_CTRL";
   private static final String KEY_L_CTRL = "L_CTRL";
   private static final String KEY_R_ALT = "R_ALT";
   private static final String KEY_L_ALT = "L_ALT";
   private static final String KEY_R_SUPER = "R_SUPER";
   private static final String KEY_L_SUPER = "L_SUPER";
   private static final String KEY_MENU = "MENU";
   private static final String KEY_CLOCK = "CLOCK";
   private static final String KEY_NLOCK = "NLOCK";
   private static final String KEY_SCRLOCK = "SCRLOCK";
   private static final String KEY_PRINT = "PRINT";
   private static final String KEY_KP_DECIMAL = "KP_DECIMAL";
   private static final String KEY_KP_DIVIDE = "KP_DIVIDE";
   private static final String KEY_KP_MULTIPLY = "KP_MULTIPLY";
   private static final String KEY_KP_SUBTRACT = "KP_SUBTRACT";
   private static final String KEY_KP_PLUS = "KP_PLUS";
   private static final String KEY_KP_ENTER = "KP_ENTER";
   private static final String KEY_KP_EQUAL = "KP_EQUAL";
   private static final String KEY_APOSTROPHE = "'";
   private static final String KEY_COMMA = ",";
   private static final String KEY_PERIOD = ".";
   private static final String KEY_SLASH = "/";
   private static final String KEY_MINUS = "-";
   private static final String KEY_EQUALS = "=";
   private static final String KEY_SEMICOLON = ";";
   private static final String KEY_LEFT_BRACKET = "[";
   private static final String KEY_BACKSLASH = "BACKSLASH";
   private static final String KEY_RIGHT_BRACKET = "]";
   private static final String KEY_GRAVE_ACCENT = "`";
   private static final String KEY_W1 = "W1";
   private static final String KEY_W2 = "W2";
   private static final String KEY_BACK = "BACK";
   private static final String KEY_PAUSE = "PAUSE";
   private static final String KEY_TAB = "TAB";

   public KeyNames() {
      this.registerKeys();
      this.buildReverseMap();
   }

   @Override
   public String getName(int keyCode) {
      return this.namesByCode.getOrDefault(keyCode, "");
   }

   private void registerKeys() {
      this.codesByName.put(KEY_MB1, -100);
      this.codesByName.put(KEY_MB2, -99);
      this.codesByName.put(KEY_MB3, -98);
      this.codesByName.put(KEY_MB4, -97);
      this.codesByName.put(KEY_MB5, -96);
      this.codesByName.put(KEY_MB6, -95);
      this.codesByName.put(KEY_MB7, -94);
      this.codesByName.put(KEY_MB8, -93);
      this.codesByName.put(KEY_A, 65);
      this.codesByName.put(KEY_B, 66);
      this.codesByName.put(KEY_C, 67);
      this.codesByName.put(KEY_D, 68);
      this.codesByName.put(KEY_E, 69);
      this.codesByName.put(KEY_F, 70);
      this.codesByName.put(KEY_G, 71);
      this.codesByName.put(KEY_H, 72);
      this.codesByName.put(KEY_I, 73);
      this.codesByName.put(KEY_J, 74);
      this.codesByName.put(KEY_K, 75);
      this.codesByName.put(KEY_L, 76);
      this.codesByName.put(KEY_M, 77);
      this.codesByName.put(KEY_N, 78);
      this.codesByName.put(KEY_O, 79);
      this.codesByName.put(KEY_P, 80);
      this.codesByName.put(KEY_Q, 81);
      this.codesByName.put(KEY_R, 82);
      this.codesByName.put(KEY_S, 83);
      this.codesByName.put(KEY_T, 84);
      this.codesByName.put(KEY_U, 85);
      this.codesByName.put(KEY_V, 86);
      this.codesByName.put(KEY_W, 87);
      this.codesByName.put(KEY_X, 88);
      this.codesByName.put(KEY_Y, 89);
      this.codesByName.put(KEY_Z, 90);
      this.codesByName.put(KEY_0, 48);
      this.codesByName.put(KEY_1, 49);
      this.codesByName.put(KEY_2, 50);
      this.codesByName.put(KEY_3, 51);
      this.codesByName.put(KEY_4, 52);
      this.codesByName.put(KEY_5, 53);
      this.codesByName.put(KEY_6, 54);
      this.codesByName.put(KEY_7, 55);
      this.codesByName.put(KEY_8, 56);
      this.codesByName.put(KEY_9, 57);
      this.codesByName.put(KEY_F1, 290);
      this.codesByName.put(KEY_F2, 291);
      this.codesByName.put(KEY_F3, 292);
      this.codesByName.put(KEY_F4, 293);
      this.codesByName.put(KEY_F5, 294);
      this.codesByName.put(KEY_F6, 295);
      this.codesByName.put(KEY_F7, 296);
      this.codesByName.put(KEY_F8, 297);
      this.codesByName.put(KEY_F9, 298);
      this.codesByName.put(KEY_F10, 299);
      this.codesByName.put(KEY_F11, 300);
      this.codesByName.put(KEY_F12, 301);
      this.codesByName.put(KEY_F13, 302);
      this.codesByName.put(KEY_F14, 303);
      this.codesByName.put(KEY_F15, 304);
      this.codesByName.put(KEY_F16, 305);
      this.codesByName.put(KEY_F17, 306);
      this.codesByName.put(KEY_F18, 307);
      this.codesByName.put(KEY_F19, 308);
      this.codesByName.put(KEY_F20, 309);
      this.codesByName.put(KEY_F21, 310);
      this.codesByName.put(KEY_F22, 311);
      this.codesByName.put(KEY_F23, 312);
      this.codesByName.put(KEY_F24, 313);
      this.codesByName.put(KEY_F25, 314);
      this.codesByName.put(KEY_NUMP0, 320);
      this.codesByName.put(KEY_NUMP1, 321);
      this.codesByName.put(KEY_NUMP2, 322);
      this.codesByName.put(KEY_NUMP3, 323);
      this.codesByName.put(KEY_NUMP4, 324);
      this.codesByName.put(KEY_NUMP5, 325);
      this.codesByName.put(KEY_NUMP6, 326);
      this.codesByName.put(KEY_NUMP7, 327);
      this.codesByName.put(KEY_NUMP8, 328);
      this.codesByName.put(KEY_NUMP9, 329);
      this.codesByName.put(KEY_SPACE, 32);
      this.codesByName.put(KEY_ENTER, 257);
      this.codesByName.put(KEY_ESCAPE, 256);
      this.codesByName.put(KEY_HOME, 268);
      this.codesByName.put(KEY_INSRT, 260);
      this.codesByName.put(KEY_DELETE, 261);
      this.codesByName.put(KEY_END, 269);
      this.codesByName.put(KEY_PAGEUP, 266);
      this.codesByName.put(KEY_PAGEDW, 267);
      this.codesByName.put(KEY_RIGHT, 262);
      this.codesByName.put(KEY_LEFT, 263);
      this.codesByName.put(KEY_DOWN, 264);
      this.codesByName.put(KEY_UP, 265);
      this.codesByName.put(KEY_R_SHIFT, 344);
      this.codesByName.put(KEY_L_SHIFT, 340);
      this.codesByName.put(KEY_R_CTRL, 345);
      this.codesByName.put(KEY_L_CTRL, 341);
      this.codesByName.put(KEY_R_ALT, 346);
      this.codesByName.put(KEY_L_ALT, 342);
      this.codesByName.put(KEY_R_SUPER, 347);
      this.codesByName.put(KEY_L_SUPER, 343);
      this.codesByName.put(KEY_MENU, 348);
      this.codesByName.put(KEY_CLOCK, 280);
      this.codesByName.put(KEY_NLOCK, 282);
      this.codesByName.put(KEY_SCRLOCK, 281);
      this.codesByName.put(KEY_PRINT, 283);
      this.codesByName.put(KEY_KP_DECIMAL, 330);
      this.codesByName.put(KEY_KP_DIVIDE, 331);
      this.codesByName.put(KEY_KP_MULTIPLY, 332);
      this.codesByName.put(KEY_KP_SUBTRACT, 333);
      this.codesByName.put(KEY_KP_PLUS, 334);
      this.codesByName.put(KEY_KP_ENTER, 335);
      this.codesByName.put(KEY_KP_EQUAL, 336);
      this.codesByName.put(KEY_APOSTROPHE, 39);
      this.codesByName.put(KEY_COMMA, 44);
      this.codesByName.put(KEY_PERIOD, 46);
      this.codesByName.put(KEY_SLASH, 47);
      this.codesByName.put(KEY_MINUS, 45);
      this.codesByName.put(KEY_EQUALS, 61);
      this.codesByName.put(KEY_SEMICOLON, 59);
      this.codesByName.put(KEY_LEFT_BRACKET, 91);
      this.codesByName.put(KEY_BACKSLASH, 92);
      this.codesByName.put(KEY_RIGHT_BRACKET, 93);
      this.codesByName.put(KEY_GRAVE_ACCENT, 96);
      this.codesByName.put(KEY_W1, 161);
      this.codesByName.put(KEY_W2, 162);
      this.codesByName.put(KEY_BACK, 259);
      this.codesByName.put(KEY_PAUSE, 284);
      this.codesByName.put(KEY_TAB, 258);
   }

   private void buildReverseMap() {
      for (Entry<String, Integer> entry : this.codesByName.entrySet()) {
         this.namesByCode.put(entry.getValue(), entry.getKey());
      }
   }

   @Generated
   public Map<Integer, String> getNamesByCode() {
      return this.namesByCode;
   }

   @Generated
   public Map<String, Integer> getCodesByName() {
      return this.codesByName;
   }

   @Override
   public int getCode(String keyName) {
      return this.codesByName.getOrDefault(keyName, -1);
   }

   @Override
   public String getDisplayName(int keyCode) {
      return this.getName(keyCode);
   }

   public static KeyNames getInstance() {
      return INSTANCE;
   }
}
