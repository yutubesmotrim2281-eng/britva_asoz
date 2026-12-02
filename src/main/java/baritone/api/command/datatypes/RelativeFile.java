package baritone.api.command.datatypes;

import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.utils.Helper;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystems;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;

public enum RelativeFile implements IDatatypePost<File, File> {
   INSTANCE;

   public File apply(IDatatypeContext arg0_m2041e60a11743801, File arg1_m2041e60a11743801) throws CommandException {
      if (arg1_m2041e60a11743801 == null) {
         arg1_m2041e60a11743801 = new File("./");
      }

      Path local3_2_m2041e60a11743801;
      try {
         local3_2_m2041e60a11743801 = FileSystems.getDefault().getPath(arg0_m2041e60a11743801.getConsumer().getString());
      } catch (InvalidPathException local4_4_m2041e60a11743801) {
         throw new IllegalArgumentException("invalid path");
      }

      return getCanonicalFileUnchecked(arg1_m2041e60a11743801.toPath().resolve(local3_2_m2041e60a11743801).toFile());
   }

   @Override
   public Stream<String> tabComplete(IDatatypeContext arg0_m0f6a52d104f0a49a) {
      return Stream.empty();
   }

   private static File getCanonicalFileUnchecked(File arg0_mbc77527be1b6eb4c) {
      try {
         return arg0_mbc77527be1b6eb4c.getCanonicalFile();
      } catch (IOException local1_3_mbc77527be1b6eb4c) {
         throw new UncheckedIOException(local1_3_mbc77527be1b6eb4c);
      }
   }

   public static Stream<String> tabComplete(IArgConsumer arg0_ma8122cbd434206b1, File arg1_ma8122cbd434206b1) throws CommandException {
      File local2_1_ma8122cbd434206b1 = getCanonicalFileUnchecked(arg1_ma8122cbd434206b1);
      String local3_2_ma8122cbd434206b1 = arg0_ma8122cbd434206b1.getString();
      Path local4_3_ma8122cbd434206b1 = FileSystems.getDefault().getPath(local3_2_ma8122cbd434206b1);
      Path local5_6_ma8122cbd434206b1 = local4_3_ma8122cbd434206b1.isAbsolute() ? local4_3_ma8122cbd434206b1.getRoot() : local2_1_ma8122cbd434206b1.toPath();
      boolean local6_9_ma8122cbd434206b1 = !local3_2_ma8122cbd434206b1.isEmpty() && !local3_2_ma8122cbd434206b1.endsWith(File.separator);
      File local7_12_ma8122cbd434206b1 = local4_3_ma8122cbd434206b1.isAbsolute()
         ? local4_3_ma8122cbd434206b1.toFile()
         : new File(local2_1_ma8122cbd434206b1, local3_2_ma8122cbd434206b1);
      return Stream.of(
            Objects.requireNonNull(
               getCanonicalFileUnchecked(local6_9_ma8122cbd434206b1 ? local7_12_ma8122cbd434206b1.getParentFile() : local7_12_ma8122cbd434206b1).listFiles()
            )
         )
         .map(
            arg2_md6a2bf39dfbda55f -> (
                  local4_3_ma8122cbd434206b1.isAbsolute()
                     ? arg2_md6a2bf39dfbda55f
                     : local5_6_ma8122cbd434206b1.relativize(arg2_md6a2bf39dfbda55f.toPath()).toString()
               )
               + (arg2_md6a2bf39dfbda55f.isDirectory() ? File.separator : "")
         )
         .filter(arg1_m6c20f0dfe06d3298 -> arg1_m6c20f0dfe06d3298.toLowerCase(Locale.US).startsWith(local3_2_ma8122cbd434206b1.toLowerCase(Locale.US)))
         .filter(arg0_m119ee599f61454f1 -> !arg0_m119ee599f61454f1.contains(" "));
   }

   @Deprecated
   public static File gameDir() {
      return gameDir(Helper.mc);
   }

   public static File gameDir(Minecraft arg0_m2479934c7dfd04fd) {
      File local1_1_m2479934c7dfd04fd = arg0_m2479934c7dfd04fd.gameDirectory.getAbsoluteFile();
      return local1_1_m2479934c7dfd04fd.getName().equals(".") ? local1_1_m2479934c7dfd04fd.getParentFile() : local1_1_m2479934c7dfd04fd;
   }
}
