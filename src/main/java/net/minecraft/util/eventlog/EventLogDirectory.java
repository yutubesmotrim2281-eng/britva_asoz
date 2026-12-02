package net.minecraft.util.eventlog;

import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import javax.annotation.Nullable;
import org.slf4j.Logger;

public class EventLogDirectory {
   static final Logger LOGGER = LogUtils.getLogger();
   private static final int COMPRESS_BUFFER_SIZE = 4096;
   private static final String COMPRESSED_EXTENSION = ".gz";
   private final Path root;
   private final String extension;

   private EventLogDirectory(Path arg0_mb1712aa0463a1415, String arg1_mb1712aa0463a1415) {
      this.root = arg0_mb1712aa0463a1415;
      this.extension = arg1_mb1712aa0463a1415;
   }

   @Nullable
   private EventLogDirectory.File parseFile(Path arg0_m4527749479feeecd) {
      String local2_1_m4527749479feeecd = arg0_m4527749479feeecd.getFileName().toString();
      int local3_2_m4527749479feeecd = local2_1_m4527749479feeecd.indexOf(46);
      if (local3_2_m4527749479feeecd == -1) {
         return null;
      }

      EventLogDirectory.FileId local4_4_m4527749479feeecd = EventLogDirectory.FileId.parse(local2_1_m4527749479feeecd.substring(0, local3_2_m4527749479feeecd));
      if (local4_4_m4527749479feeecd != null) {
         String local5_5_m4527749479feeecd = local2_1_m4527749479feeecd.substring(local3_2_m4527749479feeecd);
         if (local5_5_m4527749479feeecd.equals(this.extension)) {
            return new EventLogDirectory.RawFile(arg0_m4527749479feeecd, local4_4_m4527749479feeecd);
         }

         if (local5_5_m4527749479feeecd.equals(this.extension + ".gz")) {
            return new EventLogDirectory.CompressedFile(arg0_m4527749479feeecd, local4_4_m4527749479feeecd);
         }
      }

      return null;
   }

   public EventLogDirectory.FileList listFiles() throws IOException {
      try (Stream<Path> local2_1_me4d81b088e88b571 = Files.list(this.root)) {
         return new EventLogDirectory.FileList(
            local2_1_me4d81b088e88b571.filter(arg0_mfaa3b2bb3d11f2ca -> Files.isRegularFile(arg0_mfaa3b2bb3d11f2ca))
               .map(this::parseFile)
               .filter(Objects::nonNull)
               .toList()
         );
      }
   }

   static void tryCompress(Path arg0_mff9a36591160a717, Path arg1_mff9a36591160a717) throws IOException {
      if (Files.exists(arg1_mff9a36591160a717)) {
         throw new IOException("Compressed target file already exists: " + arg1_mff9a36591160a717);
      }

      try (FileChannel local2_2_mff9a36591160a717 = FileChannel.open(arg0_mff9a36591160a717, StandardOpenOption.WRITE, StandardOpenOption.READ)) {
         FileLock local3_3_mff9a36591160a717 = local2_2_mff9a36591160a717.tryLock();
         if (local3_3_mff9a36591160a717 == null) {
            throw new IOException("Raw log file is already locked, cannot compress: " + arg0_mff9a36591160a717);
         }

         writeCompressed(local2_2_mff9a36591160a717, arg1_mff9a36591160a717);
         local2_2_mff9a36591160a717.truncate(0L);
      }

      Files.delete(arg0_mff9a36591160a717);
   }

   public EventLogDirectory.RawFile createNewFile(LocalDate arg0_mb3225f30cf612a26) throws IOException {
      int local2_1_mb3225f30cf612a26 = 1;
      Set<EventLogDirectory.FileId> local3_2_mb3225f30cf612a26 = this.listFiles().ids();

      EventLogDirectory.FileId local4_3_mb3225f30cf612a26;
      do {
         local4_3_mb3225f30cf612a26 = new EventLogDirectory.FileId(arg0_mb3225f30cf612a26, local2_1_mb3225f30cf612a26++);
      } while (local3_2_mb3225f30cf612a26.contains(local4_3_mb3225f30cf612a26));

      EventLogDirectory.RawFile local5_4_mb3225f30cf612a26 = new EventLogDirectory.RawFile(
         this.root.resolve(local4_3_mb3225f30cf612a26.toFileName(this.extension)), local4_3_mb3225f30cf612a26
      );
      Files.createFile(local5_4_mb3225f30cf612a26.path());
      return local5_4_mb3225f30cf612a26;
   }

   public static EventLogDirectory open(Path arg0_m57cb395d6fddf2e6, String arg1_m57cb395d6fddf2e6) throws IOException {
      Files.createDirectories(arg0_m57cb395d6fddf2e6);
      return new EventLogDirectory(arg0_m57cb395d6fddf2e6, arg1_m57cb395d6fddf2e6);
   }

   private static void writeCompressed(ReadableByteChannel arg0_m82f2244477a8818b, Path arg1_m82f2244477a8818b) throws IOException {
      try (OutputStream local2_1_m82f2244477a8818b = new GZIPOutputStream(Files.newOutputStream(arg1_m82f2244477a8818b))) {
         byte[] local3_2_m82f2244477a8818b = new byte[4096];
         ByteBuffer local4_3_m82f2244477a8818b = ByteBuffer.wrap(local3_2_m82f2244477a8818b);

         while (arg0_m82f2244477a8818b.read(local4_3_m82f2244477a8818b) >= 0) {
            local4_3_m82f2244477a8818b.flip();
            local2_1_m82f2244477a8818b.write(local3_2_m82f2244477a8818b, 0, local4_3_m82f2244477a8818b.limit());
            local4_3_m82f2244477a8818b.clear();
         }
      }
   }

   public record CompressedFile(Path path, EventLogDirectory.FileId id) implements EventLogDirectory.File {
      @Override
      public EventLogDirectory.CompressedFile compress() {
         return this;
      }

      @Nullable
      @Override
      public Reader openReader() throws IOException {
         return !Files.exists(this.path) ? null : new BufferedReader(new InputStreamReader(new GZIPInputStream(Files.newInputStream(this.path))));
      }
   }

   public interface File {
      @Nullable
      Reader openReader() throws IOException;

      EventLogDirectory.CompressedFile compress() throws IOException;

      EventLogDirectory.FileId id();

      Path path();
   }

   public record FileId(LocalDate date, int index) {
      private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.BASIC_ISO_DATE;

      public String toFileName(String arg0_m66c126740a9b0881) {
         return this + arg0_m66c126740a9b0881;
      }

      @Override
      public String toString() {
         return DATE_FORMATTER.format(this.date) + "-" + this.index;
      }

      @Nullable
      public static EventLogDirectory.FileId parse(String arg0_m679faa7e36c5db64) {
         int local1_1_m679faa7e36c5db64 = arg0_m679faa7e36c5db64.indexOf("-");
         if (local1_1_m679faa7e36c5db64 == -1) {
            return null;
         }

         String local2_3_m679faa7e36c5db64 = arg0_m679faa7e36c5db64.substring(0, local1_1_m679faa7e36c5db64);
         String local3_4_m679faa7e36c5db64 = arg0_m679faa7e36c5db64.substring(local1_1_m679faa7e36c5db64 + 1);

         try {
            return new EventLogDirectory.FileId(LocalDate.parse(local2_3_m679faa7e36c5db64, DATE_FORMATTER), Integer.parseInt(local3_4_m679faa7e36c5db64));
         } catch (DateTimeParseException | NumberFormatException local4_7_m679faa7e36c5db64) {
            return null;
         }
      }
   }

   public static class FileList implements Iterable<EventLogDirectory.File> {
      private final List<EventLogDirectory.File> files;

      public EventLogDirectory.FileList prune(LocalDate arg0_m2b0e21371696eea0, int arg1_m2b0e21371696eea0) {
         this.files.removeIf(arg2_m43e9e6dd0401b35e -> {
            EventLogDirectory.FileId local3_1_m43e9e6dd0401b35e = arg2_m43e9e6dd0401b35e.id();
            LocalDate local4_2_m43e9e6dd0401b35e = local3_1_m43e9e6dd0401b35e.date().plusDays(arg1_m2b0e21371696eea0);
            if (!arg0_m2b0e21371696eea0.isBefore(local4_2_m43e9e6dd0401b35e)) {
               try {
                  Files.delete(arg2_m43e9e6dd0401b35e.path());
                  return true;
               } catch (IOException local5_6_m43e9e6dd0401b35e) {
                  EventLogDirectory.LOGGER.warn("Failed to delete expired event log file: {}", arg2_m43e9e6dd0401b35e.path(), local5_6_m43e9e6dd0401b35e);
               }
            }

            return false;
         });
         return this;
      }

      public Set<EventLogDirectory.FileId> ids() {
         return this.files.stream().map(EventLogDirectory.File::id).collect(Collectors.toSet());
      }

      public EventLogDirectory.FileList compressAll() {
         ListIterator<EventLogDirectory.File> local1_1_mc49d7be8979fac77 = this.files.listIterator();

         while (local1_1_mc49d7be8979fac77.hasNext()) {
            EventLogDirectory.File local2_2_mc49d7be8979fac77 = local1_1_mc49d7be8979fac77.next();

            try {
               local1_1_mc49d7be8979fac77.set(local2_2_mc49d7be8979fac77.compress());
            } catch (IOException local3_5_mc49d7be8979fac77) {
               EventLogDirectory.LOGGER.warn("Failed to compress event log file: {}", local2_2_mc49d7be8979fac77.path(), local3_5_mc49d7be8979fac77);
            }
         }

         return this;
      }

      public Stream<EventLogDirectory.File> stream() {
         return this.files.stream();
      }

      FileList(List<EventLogDirectory.File> arg0_mb125cd3718f8ed34) {
         this.files = new ArrayList<>(arg0_mb125cd3718f8ed34);
      }

      @Override
      public Iterator<EventLogDirectory.File> iterator() {
         return this.files.iterator();
      }
   }

   public record RawFile(Path path, EventLogDirectory.FileId id) implements EventLogDirectory.File {
      public FileChannel openChannel() throws IOException {
         return FileChannel.open(this.path, StandardOpenOption.WRITE, StandardOpenOption.READ);
      }

      @Override
      public EventLogDirectory.CompressedFile compress() throws IOException {
         Path var1 = this.path.resolveSibling(this.path.getFileName().toString() + ".gz");
         EventLogDirectory.tryCompress(this.path, var1);
         return new EventLogDirectory.CompressedFile(var1, this.id);
      }

      @Nullable
      @Override
      public Reader openReader() throws IOException {
         return Files.exists(this.path) ? Files.newBufferedReader(this.path) : null;
      }
   }
}
