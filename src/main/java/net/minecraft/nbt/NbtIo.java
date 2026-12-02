package net.minecraft.nbt;

import java.io.BufferedOutputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UTFDataFormatException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.Util;
import net.minecraft.util.DelegateDataOutput;
import net.minecraft.util.FastBufferedInputStream;

public class NbtIo {
   private static final OpenOption[] SYNC_OUTPUT_OPTIONS = new OpenOption[]{
      StandardOpenOption.SYNC, StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
   };

   public static CompoundTag readCompressed(Path arg0_md86c96ee011dc279, NbtAccounter arg1_md86c96ee011dc279) throws IOException {
      try (
         InputStream local3_1_md86c96ee011dc279 = Files.newInputStream(arg0_md86c96ee011dc279);
         InputStream local4_2_md86c96ee011dc279 = new FastBufferedInputStream(local3_1_md86c96ee011dc279);
      ) {
         return readCompressed(local4_2_md86c96ee011dc279, arg1_md86c96ee011dc279);
      }
   }

   public static CompoundTag read(DataInput arg0_ma7857214dc81304d, NbtAccounter arg1_ma7857214dc81304d) throws IOException {
      Tag local2_1_ma7857214dc81304d = readUnnamedTag(arg0_ma7857214dc81304d, arg1_ma7857214dc81304d);
      if (local2_1_ma7857214dc81304d instanceof CompoundTag) {
         return (CompoundTag)local2_1_ma7857214dc81304d;
      } else {
         throw new IOException("Root tag must be a named compound tag");
      }
   }

   public static void writeCompressed(CompoundTag arg0_mba5dfeb0d26a350b, OutputStream arg1_mba5dfeb0d26a350b) throws IOException {
      try (DataOutputStream local2_1_mba5dfeb0d26a350b = createCompressorStream(arg1_mba5dfeb0d26a350b)) {
         write(arg0_mba5dfeb0d26a350b, local2_1_mba5dfeb0d26a350b);
      }
   }

   public static void writeUnnamedTag(Tag arg0_me62749aa9a64122d, DataOutput arg1_me62749aa9a64122d) throws IOException {
      arg1_me62749aa9a64122d.writeByte(arg0_me62749aa9a64122d.getId());
      if (arg0_me62749aa9a64122d.getId() != 0) {
         arg1_me62749aa9a64122d.writeUTF("");
         arg0_me62749aa9a64122d.write(arg1_me62749aa9a64122d);
      }
   }

   private static DataOutputStream createCompressorStream(OutputStream arg0_m225c5d6e8c23cd8e) throws IOException {
      return new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(arg0_m225c5d6e8c23cd8e)));
   }

   public static void write(CompoundTag arg0_m6e46c73e2f6e8468, DataOutput arg1_m6e46c73e2f6e8468) throws IOException {
      writeUnnamedTagWithFallback(arg0_m6e46c73e2f6e8468, arg1_m6e46c73e2f6e8468);
   }

   private static Tag readTagSafe(DataInput arg0_m8a25fc5dbbe78520, NbtAccounter arg1_m8a25fc5dbbe78520, byte arg2_m8a25fc5dbbe78520) {
      try {
         return TagTypes.getType(arg2_m8a25fc5dbbe78520).load(arg0_m8a25fc5dbbe78520, arg1_m8a25fc5dbbe78520);
      } catch (IOException local3_3_m8a25fc5dbbe78520) {
         CrashReport local4_4_m8a25fc5dbbe78520 = CrashReport.forThrowable(local3_3_m8a25fc5dbbe78520, "Loading NBT data");
         CrashReportCategory local5_5_m8a25fc5dbbe78520 = local4_4_m8a25fc5dbbe78520.addCategory("NBT Tag");
         local5_5_m8a25fc5dbbe78520.setDetail("Tag type", arg2_m8a25fc5dbbe78520);
         throw new ReportedNbtException(local4_4_m8a25fc5dbbe78520);
      }
   }

   public static CompoundTag read(DataInput arg0_m52c140a9c6f95057) throws IOException {
      return read(arg0_m52c140a9c6f95057, NbtAccounter.unlimitedHeap());
   }

   public static Tag readAnyTag(DataInput arg0_m83177a0dd9e69a21, NbtAccounter arg1_m83177a0dd9e69a21) throws IOException {
      byte local2_1_m83177a0dd9e69a21 = arg0_m83177a0dd9e69a21.readByte();
      return local2_1_m83177a0dd9e69a21 == 0 ? EndTag.INSTANCE : readTagSafe(arg0_m83177a0dd9e69a21, arg1_m83177a0dd9e69a21, local2_1_m83177a0dd9e69a21);
   }

   public static void parseCompressed(Path arg0_m3c0161d7f57ae878, StreamTagVisitor arg1_m3c0161d7f57ae878, NbtAccounter arg2_m3c0161d7f57ae878) throws IOException {
      try (
         InputStream local3_1_m3c0161d7f57ae878 = Files.newInputStream(arg0_m3c0161d7f57ae878);
         InputStream local4_2_m3c0161d7f57ae878 = new FastBufferedInputStream(local3_1_m3c0161d7f57ae878);
      ) {
         parseCompressed(local4_2_m3c0161d7f57ae878, arg1_m3c0161d7f57ae878, arg2_m3c0161d7f57ae878);
      }
   }

   private static Tag readUnnamedTag(DataInput arg0_ma424cd159566752b, NbtAccounter arg1_ma424cd159566752b) throws IOException {
      byte local2_1_ma424cd159566752b = arg0_ma424cd159566752b.readByte();
      if (local2_1_ma424cd159566752b == 0) {
         return EndTag.INSTANCE;
      }

      StringTag.skipString(arg0_ma424cd159566752b);
      return readTagSafe(arg0_ma424cd159566752b, arg1_ma424cd159566752b, local2_1_ma424cd159566752b);
   }

   private static DataInputStream createDecompressorStream(InputStream arg0_m8340f9a5680fa343) throws IOException {
      return new DataInputStream(new FastBufferedInputStream(new GZIPInputStream(arg0_m8340f9a5680fa343)));
   }

   public static CompoundTag readCompressed(InputStream arg0_m29e2e32b70420c2d, NbtAccounter arg1_m29e2e32b70420c2d) throws IOException {
      try (DataInputStream local3_1_m29e2e32b70420c2d = createDecompressorStream(arg0_m29e2e32b70420c2d)) {
         return read(local3_1_m29e2e32b70420c2d, arg1_m29e2e32b70420c2d);
      }
   }

   public static void writeAnyTag(Tag arg0_md776723bbf14c6a5, DataOutput arg1_md776723bbf14c6a5) throws IOException {
      arg1_md776723bbf14c6a5.writeByte(arg0_md776723bbf14c6a5.getId());
      if (arg0_md776723bbf14c6a5.getId() != 0) {
         arg0_md776723bbf14c6a5.write(arg1_md776723bbf14c6a5);
      }
   }

   @Nullable
   public static CompoundTag read(Path arg0_m29bdafb8874fe1e5) throws IOException {
      if (!Files.exists(arg0_m29bdafb8874fe1e5)) {
         return null;
      }

      try (
         InputStream local2_2_m29bdafb8874fe1e5 = Files.newInputStream(arg0_m29bdafb8874fe1e5);
         DataInputStream local3_3_m29bdafb8874fe1e5 = new DataInputStream(local2_2_m29bdafb8874fe1e5);
      ) {
         return read(local3_3_m29bdafb8874fe1e5, NbtAccounter.unlimitedHeap());
      }
   }

   public static void parseCompressed(InputStream arg0_m4cfb7aa560b641af, StreamTagVisitor arg1_m4cfb7aa560b641af, NbtAccounter arg2_m4cfb7aa560b641af) throws IOException {
      try (DataInputStream local3_1_m4cfb7aa560b641af = createDecompressorStream(arg0_m4cfb7aa560b641af)) {
         parse(local3_1_m4cfb7aa560b641af, arg1_m4cfb7aa560b641af, arg2_m4cfb7aa560b641af);
      }
   }

   public static void writeUnnamedTagWithFallback(Tag arg0_m418eea235477b8ce, DataOutput arg1_m418eea235477b8ce) throws IOException {
      writeUnnamedTag(arg0_m418eea235477b8ce, new NbtIo.StringFallbackDataOutput(arg1_m418eea235477b8ce));
   }

   public static void writeCompressed(CompoundTag arg0_ma59086b29157e370, Path arg1_ma59086b29157e370) throws IOException {
      try (
         OutputStream local2_1_ma59086b29157e370 = Files.newOutputStream(arg1_ma59086b29157e370, SYNC_OUTPUT_OPTIONS);
         OutputStream local3_2_ma59086b29157e370 = new BufferedOutputStream(local2_1_ma59086b29157e370);
      ) {
         writeCompressed(arg0_ma59086b29157e370, local3_2_ma59086b29157e370);
      }
   }

   public static void parse(DataInput arg0_m80c37915bc6d7720, StreamTagVisitor arg1_m80c37915bc6d7720, NbtAccounter arg2_m80c37915bc6d7720) throws IOException {
      TagType<?> local3_1_m80c37915bc6d7720 = TagTypes.getType(arg0_m80c37915bc6d7720.readByte());
      if (local3_1_m80c37915bc6d7720 == EndTag.TYPE) {
         if (arg1_m80c37915bc6d7720.visitRootEntry(EndTag.TYPE) == StreamTagVisitor.ValueResult.CONTINUE) {
            arg1_m80c37915bc6d7720.visitEnd();
         }
      } else {
         switch (arg1_m80c37915bc6d7720.visitRootEntry(local3_1_m80c37915bc6d7720)) {
            case HALT:
            default:
               break;
            case BREAK:
               StringTag.skipString(arg0_m80c37915bc6d7720);
               local3_1_m80c37915bc6d7720.skip(arg0_m80c37915bc6d7720, arg2_m80c37915bc6d7720);
               break;
            case CONTINUE:
               StringTag.skipString(arg0_m80c37915bc6d7720);
               local3_1_m80c37915bc6d7720.parse(arg0_m80c37915bc6d7720, arg1_m80c37915bc6d7720, arg2_m80c37915bc6d7720);
         }
      }
   }

   public static void write(CompoundTag arg0_mbedfb163499ddc21, Path arg1_mbedfb163499ddc21) throws IOException {
      try (
         OutputStream local2_1_mbedfb163499ddc21 = Files.newOutputStream(arg1_mbedfb163499ddc21, SYNC_OUTPUT_OPTIONS);
         OutputStream local3_2_mbedfb163499ddc21 = new BufferedOutputStream(local2_1_mbedfb163499ddc21);
         DataOutputStream local4_3_mbedfb163499ddc21 = new DataOutputStream(local3_2_mbedfb163499ddc21);
      ) {
         write(arg0_mbedfb163499ddc21, local4_3_mbedfb163499ddc21);
      }
   }

   public static class StringFallbackDataOutput extends DelegateDataOutput {
      @Override
      public void writeUTF(String var1) throws IOException {
         try {
            super.writeUTF(var1);
         } catch (UTFDataFormatException var3) {
            Util.logAndPauseIfInIde("Failed to write NBT String", var3);
            super.writeUTF("");
         }
      }

      public StringFallbackDataOutput(DataOutput var1) {
         super(var1);
      }
   }
}
