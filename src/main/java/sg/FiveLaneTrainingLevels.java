package sg;

public final class FiveLaneTrainingLevels {
   public static final char EMPTY_LANE_TOKEN = '.';
   public static final char GROUND_OBSTACLE_TOKEN = '#';
   public static final char RAISED_OBSTACLE_TOKEN = '^';
   public static final char TALL_OBSTACLE_TOKEN = 'X';
   public static final int LANE_COUNT = 5;
   private static final String ALL_GROUND_PATTERN = "#####";
   private static final String ALL_RAISED_PATTERN = "^^^^^";
   private static final String EMPTY_FIRST_LANE_PATTERN = ".XXXX";
   private static final String EMPTY_SECOND_LANE_PATTERN = "X.XXX";
   private static final String EMPTY_CENTER_LANE_PATTERN = "XX.XX";
   private static final String EMPTY_FOURTH_LANE_PATTERN = "XXX.X";
   private static final String EMPTY_LAST_LANE_PATTERN = "XXXX.";
   private static final String GROUND_FIRST_LANE_PATTERN = "#XXXX";
   private static final String GROUND_SECOND_LANE_PATTERN = "X#XXX";
   private static final String GROUND_CENTER_LANE_PATTERN = "XX#XX";
   private static final String GROUND_FOURTH_LANE_PATTERN = "XXX#X";
   private static final String GROUND_LAST_LANE_PATTERN = "XXXX#";
   private static final String RAISED_FIRST_LANE_PATTERN = "^XXXX";
   private static final String RAISED_SECOND_LANE_PATTERN = "X^XXX";
   private static final String RAISED_CENTER_LANE_PATTERN = "XX^XX";
   private static final String RAISED_FOURTH_LANE_PATTERN = "XXX^X";
   private static final String RAISED_LAST_LANE_PATTERN = "XXXX^";
   public static final sg.FiveLaneTrainingLevels.Level[] LEVELS = new sg.FiveLaneTrainingLevels.Level[]{
      new sg.FiveLaneTrainingLevels.Level(
         sg.FiveLaneTrainingLevels.STEREO_NAME,
         new String[]{
            sg.FiveLaneTrainingLevels.STEREO_WAVE_01,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_02,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_03,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_04,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_05,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_06,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_07,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_08,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_09,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_10,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_11,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_12,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_13,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_14,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_15,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_16,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_17,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_18,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_19,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_20,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_21,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_22,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_23,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_24,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_25,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_26,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_27,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_28,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_29,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_30,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_31,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_32,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_33,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_34,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_35,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_36,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_37,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_38,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_39,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_40,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_41,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_42,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_43,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_44,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_45,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_46,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_47,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_48,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_49,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_50,
            sg.FiveLaneTrainingLevels.STEREO_WAVE_51
         }
      ),
      new sg.FiveLaneTrainingLevels.Level(
         sg.FiveLaneTrainingLevels.ZIGZAG_NAME,
         new String[]{
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_01,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_02,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_03,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_04,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_05,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_06,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_07,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_08,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_09,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_10,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_11,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_12,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_13,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_14,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_15,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_16,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_17,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_18,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_19,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_20,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_21,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_22,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_23,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_24,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_25,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_26,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_27,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_28,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_29,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_30,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_31,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_32,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_33,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_34,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_35,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_36,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_37,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_38,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_39,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_40,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_41,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_42,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_43,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_44,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_45,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_46,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_47,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_48,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_49,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_50,
            sg.FiveLaneTrainingLevels.ZIGZAG_WAVE_51
         }
      ),
      new sg.FiveLaneTrainingLevels.Level(
         sg.FiveLaneTrainingLevels.PRESS_NAME,
         new String[]{
            sg.FiveLaneTrainingLevels.PRESS_WAVE_01,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_02,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_03,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_04,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_05,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_06,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_07,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_08,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_09,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_10,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_11,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_12,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_13,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_14,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_15,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_16,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_17,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_18,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_19,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_20,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_21,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_22,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_23,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_24,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_25,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_26,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_27,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_28,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_29,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_30,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_31,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_32,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_33,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_34,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_35,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_36,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_37,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_38,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_39,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_40,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_41,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_42,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_43,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_44,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_45,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_46,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_47,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_48,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_49,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_50,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_51,
            sg.FiveLaneTrainingLevels.PRESS_WAVE_52
         }
      ),
      new sg.FiveLaneTrainingLevels.Level(
         sg.FiveLaneTrainingLevels.HAMMER_NAME,
         new String[]{
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_01,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_02,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_03,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_04,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_05,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_06,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_07,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_08,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_09,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_10,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_11,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_12,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_13,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_14,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_15,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_16,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_17,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_18,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_19,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_20,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_21,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_22,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_23,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_24,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_25,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_26,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_27,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_28,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_29,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_30,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_31,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_32,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_33,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_34,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_35,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_36,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_37,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_38,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_39,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_40,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_41,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_42,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_43,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_44,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_45,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_46,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_47,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_48,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_49,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_50,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_51,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_52,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_53,
            sg.FiveLaneTrainingLevels.HAMMER_WAVE_54
         }
      ),
      new sg.FiveLaneTrainingLevels.Level(
         sg.FiveLaneTrainingLevels.CHAOS_NAME,
         new String[]{
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_01,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_02,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_03,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_04,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_05,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_06,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_07,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_08,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_09,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_10,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_11,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_12,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_13,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_14,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_15,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_16,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_17,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_18,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_19,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_20,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_21,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_22,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_23,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_24,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_25,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_26,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_27,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_28,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_29,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_30,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_31,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_32,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_33,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_34,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_35,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_36,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_37,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_38,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_39,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_40,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_41,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_42,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_43,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_44,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_45,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_46,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_47,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_48,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_49,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_50,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_51,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_52,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_53,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_54,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_55,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_56,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_57,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_58,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_59,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_60,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_61,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_62,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_63,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_64,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_65,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_66,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_67,
            sg.FiveLaneTrainingLevels.CHAOS_WAVE_68
         }
      )
   };
   private static final String STEREO_NAME = "Стерео";
   private static final String STEREO_WAVE_01 = "#####";
   private static final String STEREO_WAVE_02 = "X.XXX";
   private static final String STEREO_WAVE_03 = "#####";
   private static final String STEREO_WAVE_04 = "XXX.X";
   private static final String STEREO_WAVE_05 = "#####";
   private static final String STEREO_WAVE_06 = "XX.XX";
   private static final String STEREO_WAVE_07 = "^^^^^";
   private static final String STEREO_WAVE_08 = "XXXX.";
   private static final String STEREO_WAVE_09 = "#####";
   private static final String STEREO_WAVE_10 = "XXX.X";
   private static final String STEREO_WAVE_11 = "^^^^^";
   private static final String STEREO_WAVE_12 = "X.XXX";
   private static final String STEREO_WAVE_13 = "#####";
   private static final String STEREO_WAVE_14 = "XX.XX";
   private static final String STEREO_WAVE_15 = "XX#XX";
   private static final String STEREO_WAVE_16 = ".XXXX";
   private static final String STEREO_WAVE_17 = "#####";
   private static final String STEREO_WAVE_18 = "XX.XX";
   private static final String STEREO_WAVE_19 = "^^^^^";
   private static final String STEREO_WAVE_20 = "XXX.X";
   private static final String STEREO_WAVE_21 = "#####";
   private static final String STEREO_WAVE_22 = "X.XXX";
   private static final String STEREO_WAVE_23 = "X^XXX";
   private static final String STEREO_WAVE_24 = "XX.XX";
   private static final String STEREO_WAVE_25 = "#####";
   private static final String STEREO_WAVE_26 = "XXXX.";
   private static final String STEREO_WAVE_27 = "#####";
   private static final String STEREO_WAVE_28 = "XX.XX";
   private static final String STEREO_WAVE_29 = "^^^^^";
   private static final String STEREO_WAVE_30 = ".XXXX";
   private static final String STEREO_WAVE_31 = "#####";
   private static final String STEREO_WAVE_32 = "X.XXX";
   private static final String STEREO_WAVE_33 = "#####";
   private static final String STEREO_WAVE_34 = "XXX.X";
   private static final String STEREO_WAVE_35 = "^^^^^";
   private static final String STEREO_WAVE_36 = "XX.XX";
   private static final String STEREO_WAVE_37 = "#####";
   private static final String STEREO_WAVE_38 = "XXXX.";
   private static final String STEREO_WAVE_39 = "^^^^^";
   private static final String STEREO_WAVE_40 = "XX.XX";
   private static final String STEREO_WAVE_41 = "#####";
   private static final String STEREO_WAVE_42 = "X.XXX";
   private static final String STEREO_WAVE_43 = "#####";
   private static final String STEREO_WAVE_44 = ".XXXX";
   private static final String STEREO_WAVE_45 = "^^^^^";
   private static final String STEREO_WAVE_46 = "XX.XX";
   private static final String STEREO_WAVE_47 = "#####";
   private static final String STEREO_WAVE_48 = "XXX.X";
   private static final String STEREO_WAVE_49 = "#####";
   private static final String STEREO_WAVE_50 = "XX.XX";
   private static final String STEREO_WAVE_51 = "^^^^^";
   private static final String ZIGZAG_NAME = "Зигзаг";
   private static final String ZIGZAG_WAVE_01 = "X.XXX";
   private static final String ZIGZAG_WAVE_02 = "XXX.X";
   private static final String ZIGZAG_WAVE_03 = "X.XXX";
   private static final String ZIGZAG_WAVE_04 = "XXX.X";
   private static final String ZIGZAG_WAVE_05 = "#####";
   private static final String ZIGZAG_WAVE_06 = "XX.XX";
   private static final String ZIGZAG_WAVE_07 = ".XXXX";
   private static final String ZIGZAG_WAVE_08 = "XX.XX";
   private static final String ZIGZAG_WAVE_09 = "XXXX.";
   private static final String ZIGZAG_WAVE_10 = "^^^^^";
   private static final String ZIGZAG_WAVE_11 = "XXX.X";
   private static final String ZIGZAG_WAVE_12 = "X.XXX";
   private static final String ZIGZAG_WAVE_13 = "XXX.X";
   private static final String ZIGZAG_WAVE_14 = "XX.XX";
   private static final String ZIGZAG_WAVE_15 = "#####";
   private static final String ZIGZAG_WAVE_16 = ".XXXX";
   private static final String ZIGZAG_WAVE_17 = "XX.XX";
   private static final String ZIGZAG_WAVE_18 = "XXXX.";
   private static final String ZIGZAG_WAVE_19 = "XX.XX";
   private static final String ZIGZAG_WAVE_20 = ".XXXX";
   private static final String ZIGZAG_WAVE_21 = "^^^^^";
   private static final String ZIGZAG_WAVE_22 = "X.XXX";
   private static final String ZIGZAG_WAVE_23 = "XXX.X";
   private static final String ZIGZAG_WAVE_24 = "X.XXX";
   private static final String ZIGZAG_WAVE_25 = "XX#XX";
   private static final String ZIGZAG_WAVE_26 = "XXX.X";
   private static final String ZIGZAG_WAVE_27 = "X.XXX";
   private static final String ZIGZAG_WAVE_28 = "XX.XX";
   private static final String ZIGZAG_WAVE_29 = "XXXX.";
   private static final String ZIGZAG_WAVE_30 = "^^^^^";
   private static final String ZIGZAG_WAVE_31 = "XX.XX";
   private static final String ZIGZAG_WAVE_32 = ".XXXX";
   private static final String ZIGZAG_WAVE_33 = "X.XXX";
   private static final String ZIGZAG_WAVE_34 = "XXX.X";
   private static final String ZIGZAG_WAVE_35 = "XXXX.";
   private static final String ZIGZAG_WAVE_36 = "XX.XX";
   private static final String ZIGZAG_WAVE_37 = "#####";
   private static final String ZIGZAG_WAVE_38 = ".XXXX";
   private static final String ZIGZAG_WAVE_39 = "X.XXX";
   private static final String ZIGZAG_WAVE_40 = "XXX.X";
   private static final String ZIGZAG_WAVE_41 = "XX.XX";
   private static final String ZIGZAG_WAVE_42 = "^^^^^";
   private static final String ZIGZAG_WAVE_43 = "XXXX.";
   private static final String ZIGZAG_WAVE_44 = "XXX.X";
   private static final String ZIGZAG_WAVE_45 = "X.XXX";
   private static final String ZIGZAG_WAVE_46 = ".XXXX";
   private static final String ZIGZAG_WAVE_47 = "XX.XX";
   private static final String ZIGZAG_WAVE_48 = "#####";
   private static final String ZIGZAG_WAVE_49 = "XXX.X";
   private static final String ZIGZAG_WAVE_50 = "X.XXX";
   private static final String ZIGZAG_WAVE_51 = "XX.XX";
   private static final String PRESS_NAME = "Пресс";
   private static final String PRESS_WAVE_01 = "^^^^^";
   private static final String PRESS_WAVE_02 = "X.XXX";
   private static final String PRESS_WAVE_03 = "^^^^^";
   private static final String PRESS_WAVE_04 = "XXX.X";
   private static final String PRESS_WAVE_05 = "^^^^^";
   private static final String PRESS_WAVE_06 = "XX.XX";
   private static final String PRESS_WAVE_07 = "#####";
   private static final String PRESS_WAVE_08 = ".XXXX";
   private static final String PRESS_WAVE_09 = "^^^^^";
   private static final String PRESS_WAVE_10 = "XX.XX";
   private static final String PRESS_WAVE_11 = "X^XXX";
   private static final String PRESS_WAVE_12 = "XX.XX";
   private static final String PRESS_WAVE_13 = "^^^^^";
   private static final String PRESS_WAVE_14 = "XXXX.";
   private static final String PRESS_WAVE_15 = "#####";
   private static final String PRESS_WAVE_16 = "XX.XX";
   private static final String PRESS_WAVE_17 = "^^^^^";
   private static final String PRESS_WAVE_18 = ".XXXX";
   private static final String PRESS_WAVE_19 = "^^^^^";
   private static final String PRESS_WAVE_20 = "X.XXX";
   private static final String PRESS_WAVE_21 = "^^^^^";
   private static final String PRESS_WAVE_22 = "XXX.X";
   private static final String PRESS_WAVE_23 = "XXX#X";
   private static final String PRESS_WAVE_24 = "X.XXX";
   private static final String PRESS_WAVE_25 = "^^^^^";
   private static final String PRESS_WAVE_26 = "XX.XX";
   private static final String PRESS_WAVE_27 = "^^^^^";
   private static final String PRESS_WAVE_28 = "XXXX.";
   private static final String PRESS_WAVE_29 = "XXXX^";
   private static final String PRESS_WAVE_30 = "XX.XX";
   private static final String PRESS_WAVE_31 = "#####";
   private static final String PRESS_WAVE_32 = "X.XXX";
   private static final String PRESS_WAVE_33 = "^^^^^";
   private static final String PRESS_WAVE_34 = "XXX.X";
   private static final String PRESS_WAVE_35 = "^^^^^";
   private static final String PRESS_WAVE_36 = "XX.XX";
   private static final String PRESS_WAVE_37 = "#####";
   private static final String PRESS_WAVE_38 = "XXXX.";
   private static final String PRESS_WAVE_39 = "^^^^^";
   private static final String PRESS_WAVE_40 = "XX.XX";
   private static final String PRESS_WAVE_41 = "^^^^^";
   private static final String PRESS_WAVE_42 = ".XXXX";
   private static final String PRESS_WAVE_43 = "^XXXX";
   private static final String PRESS_WAVE_44 = "XX.XX";
   private static final String PRESS_WAVE_45 = "#####";
   private static final String PRESS_WAVE_46 = "XXX.X";
   private static final String PRESS_WAVE_47 = "^^^^^";
   private static final String PRESS_WAVE_48 = "X.XXX";
   private static final String PRESS_WAVE_49 = "^^^^^";
   private static final String PRESS_WAVE_50 = "XX.XX";
   private static final String PRESS_WAVE_51 = "#####";
   private static final String PRESS_WAVE_52 = "^^^^^";
   private static final String HAMMER_NAME = "Молот";
   private static final String HAMMER_WAVE_01 = "#####";
   private static final String HAMMER_WAVE_02 = "X#XXX";
   private static final String HAMMER_WAVE_03 = "XXX.X";
   private static final String HAMMER_WAVE_04 = "#####";
   private static final String HAMMER_WAVE_05 = "XXX#X";
   private static final String HAMMER_WAVE_06 = "X.XXX";
   private static final String HAMMER_WAVE_07 = "#####";
   private static final String HAMMER_WAVE_08 = "X#XXX";
   private static final String HAMMER_WAVE_09 = "XX.XX";
   private static final String HAMMER_WAVE_10 = "#####";
   private static final String HAMMER_WAVE_11 = "^^^^^";
   private static final String HAMMER_WAVE_12 = "XX#XX";
   private static final String HAMMER_WAVE_13 = ".XXXX";
   private static final String HAMMER_WAVE_14 = "#####";
   private static final String HAMMER_WAVE_15 = "#XXXX";
   private static final String HAMMER_WAVE_16 = "XX.XX";
   private static final String HAMMER_WAVE_17 = "#####";
   private static final String HAMMER_WAVE_18 = "XX#XX";
   private static final String HAMMER_WAVE_19 = "XXXX.";
   private static final String HAMMER_WAVE_20 = "#####";
   private static final String HAMMER_WAVE_21 = "XXXX#";
   private static final String HAMMER_WAVE_22 = "XX.XX";
   private static final String HAMMER_WAVE_23 = "^^^^^";
   private static final String HAMMER_WAVE_24 = "XX#XX";
   private static final String HAMMER_WAVE_25 = "X.XXX";
   private static final String HAMMER_WAVE_26 = "#####";
   private static final String HAMMER_WAVE_27 = "X#XXX";
   private static final String HAMMER_WAVE_28 = "XXX.X";
   private static final String HAMMER_WAVE_29 = "#####";
   private static final String HAMMER_WAVE_30 = "XXX#X";
   private static final String HAMMER_WAVE_31 = "XX.XX";
   private static final String HAMMER_WAVE_32 = "^^^^^";
   private static final String HAMMER_WAVE_33 = "#####";
   private static final String HAMMER_WAVE_34 = "XX#XX";
   private static final String HAMMER_WAVE_35 = ".XXXX";
   private static final String HAMMER_WAVE_36 = "#####";
   private static final String HAMMER_WAVE_37 = "#XXXX";
   private static final String HAMMER_WAVE_38 = "X.XXX";
   private static final String HAMMER_WAVE_39 = "#####";
   private static final String HAMMER_WAVE_40 = "X#XXX";
   private static final String HAMMER_WAVE_41 = "XXX.X";
   private static final String HAMMER_WAVE_42 = "#####";
   private static final String HAMMER_WAVE_43 = "^^^^^";
   private static final String HAMMER_WAVE_44 = "XXX#X";
   private static final String HAMMER_WAVE_45 = "XX.XX";
   private static final String HAMMER_WAVE_46 = "#####";
   private static final String HAMMER_WAVE_47 = "XX#XX";
   private static final String HAMMER_WAVE_48 = "XXXX.";
   private static final String HAMMER_WAVE_49 = "#####";
   private static final String HAMMER_WAVE_50 = "XXXX#";
   private static final String HAMMER_WAVE_51 = "XX.XX";
   private static final String HAMMER_WAVE_52 = "#####";
   private static final String HAMMER_WAVE_53 = "^^^^^";
   private static final String HAMMER_WAVE_54 = "XX#XX";
   private static final String CHAOS_NAME = "Хаос";
   private static final String CHAOS_WAVE_01 = "#####";
   private static final String CHAOS_WAVE_02 = "X.XXX";
   private static final String CHAOS_WAVE_03 = "^^^^^";
   private static final String CHAOS_WAVE_04 = "XXX.X";
   private static final String CHAOS_WAVE_05 = "XXX#X";
   private static final String CHAOS_WAVE_06 = "XX.XX";
   private static final String CHAOS_WAVE_07 = "XX^XX";
   private static final String CHAOS_WAVE_08 = ".XXXX";
   private static final String CHAOS_WAVE_09 = "#####";
   private static final String CHAOS_WAVE_10 = "XX.XX";
   private static final String CHAOS_WAVE_11 = "^^^^^";
   private static final String CHAOS_WAVE_12 = "XXXX.";
   private static final String CHAOS_WAVE_13 = "XXXX#";
   private static final String CHAOS_WAVE_14 = "XXX.X";
   private static final String CHAOS_WAVE_15 = "X.XXX";
   private static final String CHAOS_WAVE_16 = "X#XXX";
   private static final String CHAOS_WAVE_17 = "XX.XX";
   private static final String CHAOS_WAVE_18 = "^^^^^";
   private static final String CHAOS_WAVE_19 = "#####";
   private static final String CHAOS_WAVE_20 = ".XXXX";
   private static final String CHAOS_WAVE_21 = "^XXXX";
   private static final String CHAOS_WAVE_22 = "XX.XX";
   private static final String CHAOS_WAVE_23 = "XX#XX";
   private static final String CHAOS_WAVE_24 = "XXXX.";
   private static final String CHAOS_WAVE_25 = "XXXX^";
   private static final String CHAOS_WAVE_26 = "XX.XX";
   private static final String CHAOS_WAVE_27 = "#####";
   private static final String CHAOS_WAVE_28 = "X.XXX";
   private static final String CHAOS_WAVE_29 = "X^XXX";
   private static final String CHAOS_WAVE_30 = "XXX.X";
   private static final String CHAOS_WAVE_31 = "XXX#X";
   private static final String CHAOS_WAVE_32 = "XX.XX";
   private static final String CHAOS_WAVE_33 = "^^^^^";
   private static final String CHAOS_WAVE_34 = "XXXX.";
   private static final String CHAOS_WAVE_35 = "#####";
   private static final String CHAOS_WAVE_36 = "XX.XX";
   private static final String CHAOS_WAVE_37 = "XX^XX";
   private static final String CHAOS_WAVE_38 = ".XXXX";
   private static final String CHAOS_WAVE_39 = "#XXXX";
   private static final String CHAOS_WAVE_40 = "X.XXX";
   private static final String CHAOS_WAVE_41 = "XXX.X";
   private static final String CHAOS_WAVE_42 = "XXX^X";
   private static final String CHAOS_WAVE_43 = "XX.XX";
   private static final String CHAOS_WAVE_44 = "#####";
   private static final String CHAOS_WAVE_45 = "^^^^^";
   private static final String CHAOS_WAVE_46 = "XXXX.";
   private static final String CHAOS_WAVE_47 = "XXXX#";
   private static final String CHAOS_WAVE_48 = "XX.XX";
   private static final String CHAOS_WAVE_49 = ".XXXX";
   private static final String CHAOS_WAVE_50 = "#XXXX";
   private static final String CHAOS_WAVE_51 = "XX.XX";
   private static final String CHAOS_WAVE_52 = "^^^^^";
   private static final String CHAOS_WAVE_53 = "#####";
   private static final String CHAOS_WAVE_54 = "XXX.X";
   private static final String CHAOS_WAVE_55 = "XXX^X";
   private static final String CHAOS_WAVE_56 = "X.XXX";
   private static final String CHAOS_WAVE_57 = "X#XXX";
   private static final String CHAOS_WAVE_58 = "XX.XX";
   private static final String CHAOS_WAVE_59 = "XX^XX";
   private static final String CHAOS_WAVE_60 = "XXXX.";
   private static final String CHAOS_WAVE_61 = "#####";
   private static final String CHAOS_WAVE_62 = "XX.XX";
   private static final String CHAOS_WAVE_63 = "^^^^^";
   private static final String CHAOS_WAVE_64 = "X.XXX";
   private static final String CHAOS_WAVE_65 = "#####";
   private static final String CHAOS_WAVE_66 = "XXX.X";
   private static final String CHAOS_WAVE_67 = "^^^^^";
   private static final String CHAOS_WAVE_68 = "XX.XX";

   private FiveLaneTrainingLevels() {
   }

   public record Level(String name, String[] waves) {
      public int length() {
         return this.waves.length;
      }
   }
}
