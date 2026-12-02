package sg;

import britva.client.render.ColorUtils;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class ClientConsoleLog {
   private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern(sg.ClientConsoleLog.TIME_PATTERN);
   private static final String ANSI_RESET = "\u001b[0m";
   private static final String LEADING_PADDING = "  ";
   private static final String TIME_PADDING = "  ";
   private static final String BRAND_PADDING = "  ";
   private static final String TOPIC_PADDING = "  ";
   private static final String MESSAGE_PADDING = "  ";
   private static final String TRAILING_PADDING = "  ";
   private static final String LINE_RESET = "\u001b[0m";
   private static final String BRAND_TEXT = "BRITVA";
   private static final String BRAND_RESET = "\u001b[0m";
   private static final String TIME_PATTERN = "HH:mm:ss";

   public static void plain(String message) {
      write(sg.ClientConsoleLog.Level.NOTHING, "", message);
   }

   private static String foregroundEscape(int rgb) {
      return "\u001b[38;2;"
         + ColorUtils.red(rgb)
         + ";"
         + ColorUtils.green(rgb)
         + ";"
         + ColorUtils.blue(rgb)
         + "m";
   }

   public static void info(String message) {
      write(sg.ClientConsoleLog.Level.INFO, "", message);
   }

   private static void write(sg.ClientConsoleLog.Level level, String topic, String message) {
      try {
         PrintStream stream = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
         stream.println(format(level, topic, message));
      } catch (Exception error) {
         System.err.println("Logger error: " + error);
      }
   }

   private static String formatMessage(String message, int background) {
      return foregroundEscape(ColorUtils.rgb(220, 220, 220)) + backgroundEscape(background) + message + "\u001b[0m";
   }

   public static void debug(String topic, String message) {
      write(sg.ClientConsoleLog.Level.DEBUG, topic, message);
   }

   public static void error(String message) {
      write(sg.ClientConsoleLog.Level.ERROR, "", message);
   }

   public static void debug(String message) {
      write(sg.ClientConsoleLog.Level.DEBUG, "", message);
   }

   private static String formatBrand(int background) {
      String brand = BRAND_TEXT;
      int startColor = ColorUtils.rgb(140, 255, 255);
      int endColor = ColorUtils.rgb(119, 193, 212);
      StringBuilder formattedBrand = new StringBuilder();
      formattedBrand.append(backgroundEscape(background));

      for (int index = 0; index < brand.length(); index++) {
         float progress = (float)index / Math.max(brand.length() - 1, 1);
         int color = ColorUtils.lerp(startColor, endColor, progress);
         formattedBrand.append(foregroundEscape(color)).append(brand.charAt(index));
      }

      formattedBrand.append(BRAND_RESET).append(backgroundEscape(background));
      return formattedBrand.toString();
   }

   private static String formatLevel(sg.ClientConsoleLog.Level level) {
      return level.label.isEmpty()
         ? ""
         : "\u001b[0m" + foregroundEscape(level.foreground) + backgroundEscape(level.background) + " " + level.label + " \u001b[0m";
   }

   private static String formatTopic(String topic, int background) {
      return foregroundEscape(ColorUtils.rgb(120, 160, 200)) + backgroundEscape(background) + topic + "\u001b[0m" + backgroundEscape(background);
   }

   public static void error(String topic, String message) {
      write(sg.ClientConsoleLog.Level.ERROR, topic, message);
   }

   private static String formatTime(int background) {
      String time = LocalTime.now().format(TIME_FORMAT);
      return foregroundEscape(ColorUtils.rgb(222, 210, 159))
         + backgroundEscape(background)
         + time
         + "\u001b[0m"
         + backgroundEscape(background);
   }

   private static String backgroundEscape(int rgb) {
      return "\u001b[48;2;"
         + ColorUtils.red(rgb)
         + ";"
         + ColorUtils.green(rgb)
         + ";"
         + ColorUtils.blue(rgb)
         + "m";
   }

   public static void info(String topic, String message) {
      write(sg.ClientConsoleLog.Level.INFO, topic, message);
   }

   public static void warn(String topic, String message) {
      write(sg.ClientConsoleLog.Level.WARN, topic, message);
   }

   private static String format(sg.ClientConsoleLog.Level level, String topic, String message) {
      int background = ColorUtils.rgb(30, 31, 34);
      StringBuilder line = new StringBuilder();
      line.append(backgroundEscape(background));
      line.append(LEADING_PADDING);
      line.append(formatTime(background));
      line.append(TIME_PADDING);
      line.append(formatBrand(background));
      line.append(BRAND_PADDING);
      line.append(formatLevel(level));
      if (!topic.isEmpty()) {
         line.append(TOPIC_PADDING);
         line.append(backgroundEscape(background));
         line.append(formatTopic(topic, background));
      }

      line.append(MESSAGE_PADDING);
      line.append(backgroundEscape(background));
      line.append(formatMessage(message, background));
      line.append(TRAILING_PADDING);
      line.append(LINE_RESET);
      return line.toString();
   }

   public static void plain(String topic, String message) {
      write(sg.ClientConsoleLog.Level.NOTHING, topic, message);
   }

   public static void warn(String message) {
      write(sg.ClientConsoleLog.Level.WARN, "", message);
   }

   public enum Level {
      DEBUG("D", ColorUtils.rgb(174, 213, 129), ColorUtils.rgb(33, 33, 33)),
      INFO("I", ColorUtils.rgb(41, 182, 246), ColorUtils.rgb(13, 13, 13)),
      WARN("W", ColorUtils.rgb(255, 183, 77), ColorUtils.rgb(33, 22, 0)),
      ERROR("E", ColorUtils.rgb(239, 83, 80), ColorUtils.rgb(33, 0, 0)),
      NOTHING("", ColorUtils.rgb(196, 64, 255), ColorUtils.rgb(20, 0, 40));

      final String label;
      final int foreground;
      final int background;

      Level(String label, int foreground, int background) {
         this.label = label;
         this.foreground = foreground;
         this.background = background;
      }
   }
}
