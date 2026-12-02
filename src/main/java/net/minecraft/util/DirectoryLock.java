package net.minecraft.util;

import com.google.common.base.Charsets;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.AccessDeniedException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import net.minecraft.FileUtil;

public class DirectoryLock implements AutoCloseable {
   public static final String LOCK_FILE = "session.lock";
   private final FileChannel lockFile;
   private final FileLock lock;
   private static final ByteBuffer DUMMY;

   public static boolean isLocked(Path arg0_mc7a6a0e784add609) throws IOException {
      Path local1_1_mc7a6a0e784add609 = arg0_mc7a6a0e784add609.resolve("session.lock");

      try (
         FileChannel local3_2_mc7a6a0e784add609 = FileChannel.open(local1_1_mc7a6a0e784add609, StandardOpenOption.WRITE);
         FileLock local4_3_mc7a6a0e784add609 = local3_2_mc7a6a0e784add609.tryLock();
      ) {
         return local4_3_mc7a6a0e784add609 == null;
      } catch (AccessDeniedException local2_21_mc7a6a0e784add609) {
         return true;
      } catch (NoSuchFileException local2_23_mc7a6a0e784add609) {
         return false;
      }
   }

   @Override
   public void close() throws IOException {
      try {
         if (this.lock.isValid()) {
            this.lock.release();
         }
      } finally {
         if (this.lockFile.isOpen()) {
            this.lockFile.close();
         }
      }
   }

   public boolean isValid() {
      return this.lock.isValid();
   }

   private DirectoryLock(FileChannel arg0_m70df5b6324082c79, FileLock arg1_m70df5b6324082c79) {
      this.lockFile = arg0_m70df5b6324082c79;
      this.lock = arg1_m70df5b6324082c79;
   }

   public static DirectoryLock create(Path arg0_m3640bd415b6ec7a3) throws IOException {
      Path local1_1_m3640bd415b6ec7a3 = arg0_m3640bd415b6ec7a3.resolve("session.lock");
      FileUtil.createDirectoriesSafe(arg0_m3640bd415b6ec7a3);
      FileChannel local2_2_m3640bd415b6ec7a3 = FileChannel.open(local1_1_m3640bd415b6ec7a3, StandardOpenOption.CREATE, StandardOpenOption.WRITE);

      try {
         local2_2_m3640bd415b6ec7a3.write(DUMMY.duplicate());
         local2_2_m3640bd415b6ec7a3.force(true);
         FileLock local3_3_m3640bd415b6ec7a3 = local2_2_m3640bd415b6ec7a3.tryLock();
         if (local3_3_m3640bd415b6ec7a3 == null) {
            throw DirectoryLock.LockException.alreadyLocked(local1_1_m3640bd415b6ec7a3);
         } else {
            return new DirectoryLock(local2_2_m3640bd415b6ec7a3, local3_3_m3640bd415b6ec7a3);
         }
      } catch (IOException local3_7_m3640bd415b6ec7a3) {
         try {
            local2_2_m3640bd415b6ec7a3.close();
         } catch (IOException local4_10_m3640bd415b6ec7a3) {
            local3_7_m3640bd415b6ec7a3.addSuppressed(local4_10_m3640bd415b6ec7a3);
         }

         throw local3_7_m3640bd415b6ec7a3;
      }
   }

   static {
      byte[] local0_0_m89c0963c5046a169 = "☃".getBytes(Charsets.UTF_8);
      DUMMY = ByteBuffer.allocateDirect(local0_0_m89c0963c5046a169.length);
      DUMMY.put(local0_0_m89c0963c5046a169);
      DUMMY.flip();
   }

   public static class LockException extends IOException {
      public static DirectoryLock.LockException alreadyLocked(Path var0) {
         return new DirectoryLock.LockException(var0, "already locked (possibly by other Minecraft instance?)");
      }

      private LockException(Path var1, String var2) {
         super(var1.toAbsolutePath() + ": " + var2);
      }
   }
}
