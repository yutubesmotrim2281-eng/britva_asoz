package net.minecraft.server.packs.linkfs;

import java.io.IOException;
import java.net.URI;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.AccessDeniedException;
import java.nio.file.AccessMode;
import java.nio.file.CopyOption;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.FileStore;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.NotDirectoryException;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.ProviderMismatchException;
import java.nio.file.ReadOnlyFileSystemException;
import java.nio.file.StandardOpenOption;
import java.nio.file.DirectoryStream.Filter;
import java.nio.file.attribute.BasicFileAttributeView;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.FileAttributeView;
import java.nio.file.spi.FileSystemProvider;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;

class LinkFSProvider extends FileSystemProvider {
   public static final String SCHEME = "x-mc-link";

   @Override
   public <A extends BasicFileAttributes> A readAttributes(Path arg0_m530f388a314e06e3, Class<A> arg1_m530f388a314e06e3, LinkOption... arg2_m530f388a314e06e3) throws IOException {
      LinkFSPath local4_1_m530f388a314e06e3 = toLinkPath(arg0_m530f388a314e06e3).toAbsolutePath();
      if (arg1_m530f388a314e06e3 == BasicFileAttributes.class) {
         return (A)local4_1_m530f388a314e06e3.getBasicAttributes();
      } else {
         throw new UnsupportedOperationException("Attributes of type " + arg1_m530f388a314e06e3.getName() + " not supported");
      }
   }

   @Override
   public Path getPath(URI arg0_m37e9d23f49005cff) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean isSameFile(Path arg0_m73484c66e3949c1b, Path arg1_m73484c66e3949c1b) {
      return arg0_m73484c66e3949c1b instanceof LinkFSPath
         && arg1_m73484c66e3949c1b instanceof LinkFSPath
         && arg0_m73484c66e3949c1b.equals(arg1_m73484c66e3949c1b);
   }

   @Override
   public void copy(Path arg0_m6d5a104883827b93, Path arg1_m6d5a104883827b93, CopyOption... arg2_m6d5a104883827b93) {
      throw new ReadOnlyFileSystemException();
   }

   @Override
   public void checkAccess(Path arg0_mb0d2c84792bd1722, AccessMode... arg1_mb0d2c84792bd1722) throws IOException {
      if (arg1_mb0d2c84792bd1722.length == 0 && !toLinkPath(arg0_mb0d2c84792bd1722).exists()) {
         throw new NoSuchFileException(arg0_mb0d2c84792bd1722.toString());
      }

      AccessMode[] local3_2_mb0d2c84792bd1722 = arg1_mb0d2c84792bd1722;
      int local4_3_mb0d2c84792bd1722 = arg1_mb0d2c84792bd1722.length;
      int local5_4_mb0d2c84792bd1722 = 0;

      while (local5_4_mb0d2c84792bd1722 < local4_3_mb0d2c84792bd1722) {
         AccessMode local6_5_mb0d2c84792bd1722 = local3_2_mb0d2c84792bd1722[local5_4_mb0d2c84792bd1722];
         switch (local6_5_mb0d2c84792bd1722) {
            case READ:
               if (!toLinkPath(arg0_mb0d2c84792bd1722).exists()) {
                  throw new NoSuchFileException(arg0_mb0d2c84792bd1722.toString());
               }
            default:
               local5_4_mb0d2c84792bd1722++;
               break;
            case EXECUTE:
            case WRITE:
               throw new AccessDeniedException(local6_5_mb0d2c84792bd1722.toString());
         }
      }
   }

   @Override
   public FileSystem getFileSystem(URI arg0_m05097097676ab8f2) {
      throw new UnsupportedOperationException();
   }

   private static LinkFSPath toLinkPath(@Nullable Path arg0_m72bedfe577225139) {
      if (arg0_m72bedfe577225139 == null) {
         throw new NullPointerException();
      } else if (arg0_m72bedfe577225139 instanceof LinkFSPath) {
         return (LinkFSPath)arg0_m72bedfe577225139;
      } else {
         throw new ProviderMismatchException();
      }
   }

   @Override
   public SeekableByteChannel newByteChannel(
      Path arg0_m4c38781d01ea4545, Set<? extends OpenOption> arg1_m4c38781d01ea4545, FileAttribute<?>... arg2_m4c38781d01ea4545
   ) throws IOException {
      if (!arg1_m4c38781d01ea4545.contains(StandardOpenOption.CREATE_NEW)
         && !arg1_m4c38781d01ea4545.contains(StandardOpenOption.CREATE)
         && !arg1_m4c38781d01ea4545.contains(StandardOpenOption.APPEND)
         && !arg1_m4c38781d01ea4545.contains(StandardOpenOption.WRITE)) {
         Path local4_1_m4c38781d01ea4545 = toLinkPath(arg0_m4c38781d01ea4545).toAbsolutePath().getTargetPath();
         if (local4_1_m4c38781d01ea4545 == null) {
            throw new NoSuchFileException(arg0_m4c38781d01ea4545.toString());
         } else {
            return Files.newByteChannel(local4_1_m4c38781d01ea4545, arg1_m4c38781d01ea4545, arg2_m4c38781d01ea4545);
         }
      } else {
         throw new UnsupportedOperationException();
      }
   }

   @Override
   public boolean isHidden(Path arg0_m4925f27d26b718e3) {
      return false;
   }

   @Override
   public void createDirectory(Path arg0_m35a0803793e4be78, FileAttribute<?>... arg1_m35a0803793e4be78) {
      throw new ReadOnlyFileSystemException();
   }

   @Override
   public String getScheme() {
      return "x-mc-link";
   }

   @Override
   public void move(Path arg0_mbe191740eb4cd339, Path arg1_mbe191740eb4cd339, CopyOption... arg2_mbe191740eb4cd339) {
      throw new ReadOnlyFileSystemException();
   }

   @Nullable
   @Override
   public <V extends FileAttributeView> V getFileAttributeView(
      Path arg0_m188c8db36998bf90, Class<V> arg1_m188c8db36998bf90, LinkOption... arg2_m188c8db36998bf90
   ) {
      LinkFSPath local4_1_m188c8db36998bf90 = toLinkPath(arg0_m188c8db36998bf90);
      return (V)(arg1_m188c8db36998bf90 == BasicFileAttributeView.class ? local4_1_m188c8db36998bf90.getBasicAttributeView() : null);
   }

   @Override
   public FileStore getFileStore(Path arg0_me791a64a63756c70) {
      return toLinkPath(arg0_me791a64a63756c70).getFileSystem().store();
   }

   @Override
   public DirectoryStream<Path> newDirectoryStream(Path arg0_mf58ae6dd16f8dc10, final Filter<? super Path> arg1_mf58ae6dd16f8dc10) throws IOException {
      final PathContents.DirectoryContents local3_1_mf58ae6dd16f8dc10 = toLinkPath(arg0_mf58ae6dd16f8dc10).toAbsolutePath().getDirectoryContents();
      if (local3_1_mf58ae6dd16f8dc10 == null) {
         throw new NotDirectoryException(arg0_mf58ae6dd16f8dc10.toString());
      } else {
         return new DirectoryStream<Path>() {
            @Override
            public void close() {
            }

            @Override
            public Iterator<Path> iterator() {
               return local3_1_mf58ae6dd16f8dc10.children().values().stream().filter(var1 -> {
                  try {
                     return arg1_mf58ae6dd16f8dc10.accept(var1);
                  } catch (IOException var3) {
                     throw new DirectoryIteratorException(var3);
                  }
               }).map(var0 -> (Path)var0).iterator();
            }
         };
      }
   }

   @Override
   public Map<String, Object> readAttributes(Path arg0_m00e7b2b6241540a9, String arg1_m00e7b2b6241540a9, LinkOption... arg2_m00e7b2b6241540a9) {
      throw new UnsupportedOperationException();
   }

   @Override
   public FileSystem newFileSystem(URI arg0_mecbed54b803c90f1, Map<String, ?> arg1_mecbed54b803c90f1) {
      throw new UnsupportedOperationException();
   }

   @Override
   public void delete(Path arg0_m4035d455dc60bbf8) {
      throw new ReadOnlyFileSystemException();
   }

   @Override
   public void setAttribute(Path arg0_mbe12010301ffd7c6, String arg1_mbe12010301ffd7c6, Object arg2_mbe12010301ffd7c6, LinkOption... arg3_mbe12010301ffd7c6) {
      throw new ReadOnlyFileSystemException();
   }
}
