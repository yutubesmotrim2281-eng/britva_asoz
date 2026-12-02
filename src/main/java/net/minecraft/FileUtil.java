package net.minecraft;

import com.mojang.serialization.DataResult;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.io.FilenameUtils;

public class FileUtil {
   private static final Pattern COPY_COUNTER_PATTERN = Pattern.compile("(<name>.*) \\((<count>\\d*)\\)", 66);
   private static final int MAX_FILE_NAME = 255;
   private static final Pattern RESERVED_WINDOWS_FILENAMES = Pattern.compile(".*\\.|(?:COM|CLOCK\\$|CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9])(?:\\..*)?", 2);
   private static final Pattern STRICT_PATH_SEGMENT_CHECK = Pattern.compile("[-._a-z0-9]+");

   public static String getFullResourcePath(String arg0_m21c8ed04b6d1132d) {
      return FilenameUtils.getFullPath(arg0_m21c8ed04b6d1132d).replace(File.separator, "/");
   }

   public static boolean isPathPortable(Path arg0_m7e6958d5d4740b3c) {
      for (Path local2_2_m7e6958d5d4740b3c : arg0_m7e6958d5d4740b3c) {
         if (RESERVED_WINDOWS_FILENAMES.matcher(local2_2_m7e6958d5d4740b3c.toString()).matches()) {
            return false;
         }
      }

      return true;
   }

   public static Path resolvePath(Path arg0_m034ccf2838102a6c, List<String> arg1_m034ccf2838102a6c) {
      int local2_1_m034ccf2838102a6c = arg1_m034ccf2838102a6c.size();

      return switch (local2_1_m034ccf2838102a6c) {
         case 0 -> arg0_m034ccf2838102a6c;
         case 1 -> arg0_m034ccf2838102a6c.resolve(arg1_m034ccf2838102a6c.get(0));
         default -> {
            String[] local3_5_m034ccf2838102a6c = new String[local2_1_m034ccf2838102a6c - 1];

            for (int local4_6_m034ccf2838102a6c = 1; local4_6_m034ccf2838102a6c < local2_1_m034ccf2838102a6c; local4_6_m034ccf2838102a6c++) {
               local3_5_m034ccf2838102a6c[local4_6_m034ccf2838102a6c - 1] = arg1_m034ccf2838102a6c.get(local4_6_m034ccf2838102a6c);
            }

            yield arg0_m034ccf2838102a6c.resolve(arg0_m034ccf2838102a6c.getFileSystem().getPath(arg1_m034ccf2838102a6c.get(0), local3_5_m034ccf2838102a6c));
         }
      };
   }

   public static boolean isPathNormalized(Path arg0_md6d16dfa4b3d7093) {
      Path local1_1_md6d16dfa4b3d7093 = arg0_md6d16dfa4b3d7093.normalize();
      return local1_1_md6d16dfa4b3d7093.equals(arg0_md6d16dfa4b3d7093);
   }

   public static String normalizeResourcePath(String arg0_m32acf899caeb1a3b) {
      return FilenameUtils.normalize(arg0_m32acf899caeb1a3b).replace(File.separator, "/");
   }

   public static String sanitizeName(String arg0_m34f97bfba16bb8d1) {
      for (char local4_2_m34f97bfba16bb8d1 : SharedConstants.ILLEGAL_FILE_CHARACTERS) {
         arg0_m34f97bfba16bb8d1 = arg0_m34f97bfba16bb8d1.replace(local4_2_m34f97bfba16bb8d1, '_');
      }

      return arg0_m34f97bfba16bb8d1.replaceAll("[./\"]", "_");
   }

   public static String findAvailableName(Path arg0_m41cd1b189e0cc0d2, String arg1_m41cd1b189e0cc0d2, String arg2_m41cd1b189e0cc0d2) throws IOException {
      arg1_m41cd1b189e0cc0d2 = sanitizeName(arg1_m41cd1b189e0cc0d2);
      if (RESERVED_WINDOWS_FILENAMES.matcher(arg1_m41cd1b189e0cc0d2).matches()) {
         arg1_m41cd1b189e0cc0d2 = "_" + arg1_m41cd1b189e0cc0d2 + "_";
      }

      Matcher local3_2_m41cd1b189e0cc0d2 = COPY_COUNTER_PATTERN.matcher(arg1_m41cd1b189e0cc0d2);
      int local4_3_m41cd1b189e0cc0d2 = 0;
      if (local3_2_m41cd1b189e0cc0d2.matches()) {
         arg1_m41cd1b189e0cc0d2 = local3_2_m41cd1b189e0cc0d2.group("name");
         local4_3_m41cd1b189e0cc0d2 = Integer.parseInt(local3_2_m41cd1b189e0cc0d2.group("count"));
      }

      if (arg1_m41cd1b189e0cc0d2.length() > 255 - arg2_m41cd1b189e0cc0d2.length()) {
         arg1_m41cd1b189e0cc0d2 = arg1_m41cd1b189e0cc0d2.substring(0, 255 - arg2_m41cd1b189e0cc0d2.length());
      }

      while (true) {
         String local5_6_m41cd1b189e0cc0d2 = arg1_m41cd1b189e0cc0d2;
         if (local4_3_m41cd1b189e0cc0d2 != 0) {
            String local6_7_m41cd1b189e0cc0d2 = " (" + local4_3_m41cd1b189e0cc0d2 + ")";
            int local7_8_m41cd1b189e0cc0d2 = 255 - local6_7_m41cd1b189e0cc0d2.length();
            if (arg1_m41cd1b189e0cc0d2.length() > local7_8_m41cd1b189e0cc0d2) {
               local5_6_m41cd1b189e0cc0d2 = arg1_m41cd1b189e0cc0d2.substring(0, local7_8_m41cd1b189e0cc0d2);
            }

            local5_6_m41cd1b189e0cc0d2 = local5_6_m41cd1b189e0cc0d2 + local6_7_m41cd1b189e0cc0d2;
         }

         local5_6_m41cd1b189e0cc0d2 = local5_6_m41cd1b189e0cc0d2 + arg2_m41cd1b189e0cc0d2;
         Path local6_11_m41cd1b189e0cc0d2 = arg0_m41cd1b189e0cc0d2.resolve(local5_6_m41cd1b189e0cc0d2);

         try {
            Path local7_12_m41cd1b189e0cc0d2 = Files.createDirectory(local6_11_m41cd1b189e0cc0d2);
            Files.deleteIfExists(local7_12_m41cd1b189e0cc0d2);
            return arg0_m41cd1b189e0cc0d2.relativize(local7_12_m41cd1b189e0cc0d2).toString();
         } catch (FileAlreadyExistsException local7_15_m41cd1b189e0cc0d2) {
            local4_3_m41cd1b189e0cc0d2++;
         }
      }
   }

   public static Path createPathToResource(Path arg0_mf05525f1502b4978, String arg1_mf05525f1502b4978, String arg2_mf05525f1502b4978) {
      String local3_1_mf05525f1502b4978 = arg1_mf05525f1502b4978 + arg2_mf05525f1502b4978;
      Path local4_2_mf05525f1502b4978 = Paths.get(local3_1_mf05525f1502b4978);
      if (local4_2_mf05525f1502b4978.endsWith(arg2_mf05525f1502b4978)) {
         throw new InvalidPathException(local3_1_mf05525f1502b4978, "empty resource name");
      } else {
         return arg0_mf05525f1502b4978.resolve(local4_2_mf05525f1502b4978);
      }
   }

   public static void createDirectoriesSafe(Path arg0_m22dd0bf924df37d8) throws IOException {
      Files.createDirectories(Files.exists(arg0_m22dd0bf924df37d8) ? arg0_m22dd0bf924df37d8.toRealPath() : arg0_m22dd0bf924df37d8);
   }

   public static DataResult<List<String>> decomposePath(String arg0_mabd4b726d35ae4a2) {
      int local1_1_mabd4b726d35ae4a2 = arg0_mabd4b726d35ae4a2.indexOf(47);
      if (local1_1_mabd4b726d35ae4a2 == -1) {
         return switch (arg0_mabd4b726d35ae4a2) {
            case "", ".", ".." -> DataResult.error(() -> "Invalid path '" + arg0_mabd4b726d35ae4a2 + "'");
            default -> !isValidStrictPathSegment(arg0_mabd4b726d35ae4a2)
               ? DataResult.error(() -> "Invalid path '" + arg0_mabd4b726d35ae4a2 + "'")
               : DataResult.success(List.of(arg0_mabd4b726d35ae4a2));
         };
      } else {
         List<String> local2_11_mabd4b726d35ae4a2 = new ArrayList<>();
         int local3_12_mabd4b726d35ae4a2 = 0;
         boolean local4_13_mabd4b726d35ae4a2 = false;

         while (true) {
            String local5_14_mabd4b726d35ae4a2 = arg0_mabd4b726d35ae4a2.substring(local3_12_mabd4b726d35ae4a2, local1_1_mabd4b726d35ae4a2);
            switch (local5_14_mabd4b726d35ae4a2) {
               case "":
               case ".":
               case "..":
                  return DataResult.error(() -> "Invalid segment '" + local5_14_mabd4b726d35ae4a2 + "' in path '" + arg0_mabd4b726d35ae4a2 + "'");
            }

            if (!isValidStrictPathSegment(local5_14_mabd4b726d35ae4a2)) {
               return DataResult.error(() -> "Invalid segment '" + local5_14_mabd4b726d35ae4a2 + "' in path '" + arg0_mabd4b726d35ae4a2 + "'");
            }

            local2_11_mabd4b726d35ae4a2.add(local5_14_mabd4b726d35ae4a2);
            if (local4_13_mabd4b726d35ae4a2) {
               return DataResult.success(local2_11_mabd4b726d35ae4a2);
            }

            local3_12_mabd4b726d35ae4a2 = local1_1_mabd4b726d35ae4a2 + 1;
            local1_1_mabd4b726d35ae4a2 = arg0_mabd4b726d35ae4a2.indexOf(47, local3_12_mabd4b726d35ae4a2);
            if (local1_1_mabd4b726d35ae4a2 == -1) {
               local1_1_mabd4b726d35ae4a2 = arg0_mabd4b726d35ae4a2.length();
               local4_13_mabd4b726d35ae4a2 = true;
            }
         }
      }
   }

   public static boolean isValidStrictPathSegment(String arg0_mcf48455193ed3176) {
      return STRICT_PATH_SEGMENT_CHECK.matcher(arg0_mcf48455193ed3176).matches();
   }

   public static void validatePath(String... arg0_m7677314c9545f2cd) {
      if (arg0_m7677314c9545f2cd.length == 0) {
         throw new IllegalArgumentException("Path must have at least one element");
      }

      for (String local4_3_m7677314c9545f2cd : arg0_m7677314c9545f2cd) {
         if (local4_3_m7677314c9545f2cd.equals("..") || local4_3_m7677314c9545f2cd.equals(".") || !isValidStrictPathSegment(local4_3_m7677314c9545f2cd)) {
            throw new IllegalArgumentException("Illegal segment " + local4_3_m7677314c9545f2cd + " in path " + Arrays.toString(arg0_m7677314c9545f2cd));
         }
      }
   }
}
