package net.minecraft.world.level.validation;

import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.nio.file.FileSystem;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;

public class PathAllowList implements PathMatcher {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final String COMMENT_PREFIX = "#";
   private final List<PathAllowList.ConfigEntry> entries;
   private final Map<String, PathMatcher> compiledPaths = new ConcurrentHashMap<>();

   public PathAllowList(List<PathAllowList.ConfigEntry> var1) {
      this.entries = var1;
   }

   public static PathAllowList readPlain(BufferedReader var0) {
      return new PathAllowList(var0.lines().flatMap(var0x -> PathAllowList.ConfigEntry.parse(var0x).stream()).toList());
   }

   @Override
   public boolean matches(Path var1) {
      return this.getForFileSystem(var1.getFileSystem()).matches(var1);
   }

   public PathMatcher getForFileSystem(FileSystem var1) {
      return this.compiledPaths.computeIfAbsent(var1.provider().getScheme(), var2 -> {
         List<PathMatcher> var3;
         try {
            var3 = this.entries.stream().map(var1xx -> var1xx.compile(var1)).toList();
         } catch (Exception var5) {
            LOGGER.error("Failed to compile file pattern list", var5);
            return var0 -> false;
         }
         return switch (var3.size()) {
            case 0 -> var0 -> false;
            case 1 -> (PathMatcher)var3.get(0);
            default -> var1xx -> {
               for (PathMatcher var3x : var3) {
                  if (var3x.matches(var1xx)) {
                     return true;
                  }
               }

               return false;
            };
         };
      });
   }

   public record ConfigEntry(PathAllowList.EntryType type, String pattern) {
      public PathMatcher compile(FileSystem arg0_m3b4c578323296998) {
         return this.type().compile(arg0_m3b4c578323296998, this.pattern);
      }

      static Optional<PathAllowList.ConfigEntry> parse(String arg0_mf7f6663abe591d40) {
         if (arg0_mf7f6663abe591d40.isBlank() || arg0_mf7f6663abe591d40.startsWith("#")) {
            return Optional.empty();
         }

         if (!arg0_mf7f6663abe591d40.startsWith("[")) {
            return Optional.of(new PathAllowList.ConfigEntry(PathAllowList.EntryType.PREFIX, arg0_mf7f6663abe591d40));
         }

         int local1_4_mf7f6663abe591d40 = arg0_mf7f6663abe591d40.indexOf(93, 1);
         if (local1_4_mf7f6663abe591d40 == -1) {
            throw new IllegalArgumentException("Unterminated type in line '" + arg0_mf7f6663abe591d40 + "'");
         }

         String local2_6_mf7f6663abe591d40 = arg0_mf7f6663abe591d40.substring(1, local1_4_mf7f6663abe591d40);
         String local3_7_mf7f6663abe591d40 = arg0_mf7f6663abe591d40.substring(local1_4_mf7f6663abe591d40 + 1);

         return switch (local2_6_mf7f6663abe591d40) {
            case "glob", "regex" -> Optional.of(
               new PathAllowList.ConfigEntry(PathAllowList.EntryType.FILESYSTEM, local2_6_mf7f6663abe591d40 + ":" + local3_7_mf7f6663abe591d40)
            );
            case "prefix" -> Optional.of(new PathAllowList.ConfigEntry(PathAllowList.EntryType.PREFIX, local3_7_mf7f6663abe591d40));
            default -> throw new IllegalArgumentException("Unsupported definition type in line '" + arg0_mf7f6663abe591d40 + "'");
         };
      }

      static PathAllowList.ConfigEntry regex(String arg0_mbc2c47c359873a8f) {
         return new PathAllowList.ConfigEntry(PathAllowList.EntryType.FILESYSTEM, "regex:" + arg0_mbc2c47c359873a8f);
      }

      static PathAllowList.ConfigEntry prefix(String arg0_mb771257a8ceb82d6) {
         return new PathAllowList.ConfigEntry(PathAllowList.EntryType.PREFIX, arg0_mb771257a8ceb82d6);
      }

      static PathAllowList.ConfigEntry glob(String arg0_mf4a8ec7fc55b96da) {
         return new PathAllowList.ConfigEntry(PathAllowList.EntryType.FILESYSTEM, "glob:" + arg0_mf4a8ec7fc55b96da);
      }
   }

   @FunctionalInterface
   public interface EntryType {
      PathAllowList.EntryType FILESYSTEM = FileSystem::getPathMatcher;
      PathAllowList.EntryType PREFIX = (var0, var1) -> var1x -> var1x.toString().startsWith(var1);

      PathMatcher compile(FileSystem var1, String var2);
   }
}
