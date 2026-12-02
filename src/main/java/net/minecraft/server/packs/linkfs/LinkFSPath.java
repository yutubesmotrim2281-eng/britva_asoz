package net.minecraft.server.packs.linkfs;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.ProviderMismatchException;
import java.nio.file.ReadOnlyFileSystemException;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.WatchEvent.Kind;
import java.nio.file.WatchEvent.Modifier;
import java.nio.file.attribute.BasicFileAttributeView;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;

class LinkFSPath implements Path {
   private static final BasicFileAttributes DIRECTORY_ATTRIBUTES = new DummyFileAttributes() {
      @Override
      public boolean isDirectory() {
         return true;
      }

      @Override
      public boolean isRegularFile() {
         return false;
      }
   };
   private static final BasicFileAttributes FILE_ATTRIBUTES = new DummyFileAttributes() {
      @Override
      public boolean isRegularFile() {
         return true;
      }

      @Override
      public boolean isDirectory() {
         return false;
      }
   };
   private static final Comparator<LinkFSPath> PATH_COMPARATOR = Comparator.comparing(LinkFSPath::pathToString);
   private final String name;
   private final LinkFileSystem fileSystem;
   @Nullable
   private final LinkFSPath parent;
   @Nullable
   private List<String> pathToRoot;
   @Nullable
   private String pathString;
   private final PathContents pathContents;

   @Override
   public int hashCode() {
      return this.hasRealContents() ? this.pathContents.hashCode() : this.name.hashCode();
   }

   @Override
   public String toString() {
      return this.pathToString();
   }

   public LinkFileSystem getFileSystem() {
      return this.fileSystem;
   }

   private List<String> pathToRoot() {
      if (this.name.isEmpty()) {
         return List.of();
      }

      if (this.pathToRoot == null) {
         Builder<String> local1_2_mc975a450fd539fef = ImmutableList.builder();
         if (this.parent != null) {
            local1_2_mc975a450fd539fef.addAll(this.parent.pathToRoot());
         }

         local1_2_mc975a450fd539fef.add(this.name);
         this.pathToRoot = local1_2_mc975a450fd539fef.build();
      }

      return this.pathToRoot;
   }

   private LinkFSPath createRelativePath(@Nullable LinkFSPath arg0_m815c42676ef6ce9f, String arg1_m815c42676ef6ce9f) {
      return new LinkFSPath(this.fileSystem, arg1_m815c42676ef6ce9f, arg0_m815c42676ef6ce9f, PathContents.RELATIVE);
   }

   public BasicFileAttributeView getBasicAttributeView() {
      return new BasicFileAttributeView() {
         @Override
         public String name() {
            return "basic";
         }

         @Override
         public BasicFileAttributes readAttributes() throws IOException {
            return LinkFSPath.this.getBasicAttributes();
         }

         @Override
         public void setTimes(FileTime var1, FileTime var2, FileTime var3) {
            throw new ReadOnlyFileSystemException();
         }
      };
   }

   @Nullable
   public Path getTargetPath() {
      return this.pathContents instanceof PathContents.FileContents local1_1_mbed52e838973b327 ? local1_1_mbed52e838973b327.contents() : null;
   }

   public LinkFSPath toAbsolutePath() {
      return this.isAbsolute() ? this : this.fileSystem.rootPath().resolve(this);
   }

   public LinkFSPath getFileName() {
      return this.createRelativePath(null, this.name);
   }

   public LinkFSPath subpath(int arg0_m2cdfc227a6841e4d, int arg1_m2cdfc227a6841e4d) {
      List<String> local3_1_m2cdfc227a6841e4d = this.pathToRoot();
      if (arg0_m2cdfc227a6841e4d >= 0 && arg1_m2cdfc227a6841e4d <= local3_1_m2cdfc227a6841e4d.size() && arg0_m2cdfc227a6841e4d < arg1_m2cdfc227a6841e4d) {
         LinkFSPath local4_2_m2cdfc227a6841e4d = null;

         for (int local5_3_m2cdfc227a6841e4d = arg0_m2cdfc227a6841e4d; local5_3_m2cdfc227a6841e4d < arg1_m2cdfc227a6841e4d; local5_3_m2cdfc227a6841e4d++) {
            local4_2_m2cdfc227a6841e4d = this.createRelativePath(local4_2_m2cdfc227a6841e4d, local3_1_m2cdfc227a6841e4d.get(local5_3_m2cdfc227a6841e4d));
         }

         return local4_2_m2cdfc227a6841e4d;
      } else {
         throw new IllegalArgumentException();
      }
   }

   public BasicFileAttributes getBasicAttributes() throws IOException {
      if (this.pathContents instanceof PathContents.DirectoryContents) {
         return DIRECTORY_ATTRIBUTES;
      } else if (this.pathContents instanceof PathContents.FileContents) {
         return FILE_ATTRIBUTES;
      } else {
         throw new NoSuchFileException(this.pathToString());
      }
   }

   private String pathToString() {
      if (this.pathString == null) {
         StringBuilder local1_1_mbf37dabb804ba808 = new StringBuilder();
         if (this.isAbsolute()) {
            local1_1_mbf37dabb804ba808.append("/");
         }

         Joiner.on("/").appendTo(local1_1_mbf37dabb804ba808, this.pathToRoot());
         this.pathString = local1_1_mbf37dabb804ba808.toString();
      }

      return this.pathString;
   }

   @Override
   public int compareTo(Path arg0_m535daf30d6b48309) {
      LinkFSPath local2_1_m535daf30d6b48309 = this.toLinkPath(arg0_m535daf30d6b48309);
      return PATH_COMPARATOR.compare(this, local2_1_m535daf30d6b48309);
   }

   @Override
   public boolean endsWith(Path arg0_m8d38583c1d0ec592) {
      if (arg0_m8d38583c1d0ec592.isAbsolute() && !this.isAbsolute()) {
         return false;
      }

      if (arg0_m8d38583c1d0ec592 instanceof LinkFSPath local2_2_m8d38583c1d0ec592) {
         if (local2_2_m8d38583c1d0ec592.fileSystem != this.fileSystem) {
            return false;
         }

         List<String> local3_4_m8d38583c1d0ec592 = this.pathToRoot();
         List<String> local4_5_m8d38583c1d0ec592 = local2_2_m8d38583c1d0ec592.pathToRoot();
         int local5_6_m8d38583c1d0ec592 = local4_5_m8d38583c1d0ec592.size();
         int local6_7_m8d38583c1d0ec592 = local3_4_m8d38583c1d0ec592.size() - local5_6_m8d38583c1d0ec592;
         if (local6_7_m8d38583c1d0ec592 < 0) {
            return false;
         }

         for (int local7_9_m8d38583c1d0ec592 = local5_6_m8d38583c1d0ec592 - 1; local7_9_m8d38583c1d0ec592 >= 0; local7_9_m8d38583c1d0ec592--) {
            if (!local4_5_m8d38583c1d0ec592.get(local7_9_m8d38583c1d0ec592)
               .equals(local3_4_m8d38583c1d0ec592.get(local6_7_m8d38583c1d0ec592 + local7_9_m8d38583c1d0ec592))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private LinkFSPath resolve(List<String> arg0_mfb90072d98aebb0d) {
      LinkFSPath local2_1_mfb90072d98aebb0d = this;

      for (String local4_3_mfb90072d98aebb0d : arg0_mfb90072d98aebb0d) {
         local2_1_mfb90072d98aebb0d = local2_1_mfb90072d98aebb0d.resolveName(local4_3_mfb90072d98aebb0d);
      }

      return local2_1_mfb90072d98aebb0d;
   }

   @Override
   public boolean startsWith(Path arg0_mc703fcf8a7d15f5d) {
      if (arg0_mc703fcf8a7d15f5d.isAbsolute() != this.isAbsolute()) {
         return false;
      }

      if (arg0_mc703fcf8a7d15f5d instanceof LinkFSPath local2_2_mc703fcf8a7d15f5d) {
         if (local2_2_mc703fcf8a7d15f5d.fileSystem != this.fileSystem) {
            return false;
         }

         List<String> local3_4_mc703fcf8a7d15f5d = this.pathToRoot();
         List<String> local4_5_mc703fcf8a7d15f5d = local2_2_mc703fcf8a7d15f5d.pathToRoot();
         int local5_6_mc703fcf8a7d15f5d = local4_5_mc703fcf8a7d15f5d.size();
         if (local5_6_mc703fcf8a7d15f5d > local3_4_mc703fcf8a7d15f5d.size()) {
            return false;
         }

         for (int local6_8_mc703fcf8a7d15f5d = 0; local6_8_mc703fcf8a7d15f5d < local5_6_mc703fcf8a7d15f5d; local6_8_mc703fcf8a7d15f5d++) {
            if (!local4_5_mc703fcf8a7d15f5d.get(local6_8_mc703fcf8a7d15f5d).equals(local3_4_mc703fcf8a7d15f5d.get(local6_8_mc703fcf8a7d15f5d))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean isRelativeOrMissing(PathContents arg0_m81aa42d134bfbb3c) {
      return arg0_m81aa42d134bfbb3c == PathContents.MISSING || arg0_m81aa42d134bfbb3c == PathContents.RELATIVE;
   }

   private LinkFSPath toLinkPath(@Nullable Path arg0_mea5df1e244c6b0d5) {
      if (arg0_mea5df1e244c6b0d5 == null) {
         throw new NullPointerException();
      } else if (arg0_mea5df1e244c6b0d5 instanceof LinkFSPath local2_2_mea5df1e244c6b0d5 && local2_2_mea5df1e244c6b0d5.fileSystem == this.fileSystem) {
         return local2_2_mea5df1e244c6b0d5;
      } else {
         throw new ProviderMismatchException();
      }
   }

   public boolean exists() {
      return this.hasRealContents();
   }

   public LinkFSPath getName(int arg0_m3e0f5579e9081187) {
      List<String> local2_1_m3e0f5579e9081187 = this.pathToRoot();
      if (arg0_m3e0f5579e9081187 >= 0 && arg0_m3e0f5579e9081187 < local2_1_m3e0f5579e9081187.size()) {
         return this.createRelativePath(null, local2_1_m3e0f5579e9081187.get(arg0_m3e0f5579e9081187));
      } else {
         throw new IllegalArgumentException("Invalid index: " + arg0_m3e0f5579e9081187);
      }
   }

   @Override
   public WatchKey register(WatchService arg0_m93aae03602ba74be, Kind<?>[] arg1_m93aae03602ba74be, Modifier... arg2_m93aae03602ba74be) {
      throw new UnsupportedOperationException();
   }

   @Override
   public int getNameCount() {
      return this.pathToRoot().size();
   }

   @Override
   public boolean isAbsolute() {
      return this.pathContents != PathContents.RELATIVE;
   }

   public LinkFSPath relativize(Path arg0_mcca95159ebfb9c1b) {
      LinkFSPath local2_1_mcca95159ebfb9c1b = this.toLinkPath(arg0_mcca95159ebfb9c1b);
      if (this.isAbsolute() != local2_1_mcca95159ebfb9c1b.isAbsolute()) {
         throw new IllegalArgumentException("absolute mismatch");
      }

      List<String> local3_3_mcca95159ebfb9c1b = this.pathToRoot();
      List<String> local4_4_mcca95159ebfb9c1b = local2_1_mcca95159ebfb9c1b.pathToRoot();
      if (local3_3_mcca95159ebfb9c1b.size() >= local4_4_mcca95159ebfb9c1b.size()) {
         throw new IllegalArgumentException();
      }

      for (int local5_6_mcca95159ebfb9c1b = 0; local5_6_mcca95159ebfb9c1b < local3_3_mcca95159ebfb9c1b.size(); local5_6_mcca95159ebfb9c1b++) {
         if (!local3_3_mcca95159ebfb9c1b.get(local5_6_mcca95159ebfb9c1b).equals(local4_4_mcca95159ebfb9c1b.get(local5_6_mcca95159ebfb9c1b))) {
            throw new IllegalArgumentException();
         }
      }

      return local2_1_mcca95159ebfb9c1b.subpath(local3_3_mcca95159ebfb9c1b.size(), local4_4_mcca95159ebfb9c1b.size());
   }

   private boolean hasRealContents() {
      return !isRelativeOrMissing(this.pathContents);
   }

   LinkFSPath resolveName(String arg0_mff9c81a609762152) {
      if (isRelativeOrMissing(this.pathContents)) {
         return new LinkFSPath(this.fileSystem, arg0_mff9c81a609762152, this, this.pathContents);
      } else if (this.pathContents instanceof PathContents.DirectoryContents local2_2_mff9c81a609762152) {
         LinkFSPath local3_3_mff9c81a609762152 = local2_2_mff9c81a609762152.children().get(arg0_mff9c81a609762152);
         return local3_3_mff9c81a609762152 != null
            ? local3_3_mff9c81a609762152
            : new LinkFSPath(this.fileSystem, arg0_mff9c81a609762152, this, PathContents.MISSING);
      } else if (this.pathContents instanceof PathContents.FileContents) {
         return new LinkFSPath(this.fileSystem, arg0_mff9c81a609762152, this, PathContents.MISSING);
      } else {
         throw new AssertionError("All content types should be already handled");
      }
   }

   @Override
   public URI toUri() {
      try {
         return new URI("x-mc-link", this.fileSystem.store().name(), this.pathToString(), null);
      } catch (URISyntaxException local1_3_m5b4f0abdf3992702) {
         throw new AssertionError("Failed to create URI", local1_3_m5b4f0abdf3992702);
      }
   }

   @Nullable
   public PathContents.DirectoryContents getDirectoryContents() {
      return this.pathContents instanceof PathContents.DirectoryContents local1_1_m8437006dcbc68118 ? local1_1_m8437006dcbc68118 : null;
   }

   @Nullable
   public LinkFSPath getRoot() {
      return this.isAbsolute() ? this.fileSystem.rootPath() : null;
   }

   @Nullable
   public LinkFSPath getParent() {
      return this.parent;
   }

   @Override
   public boolean equals(Object arg0_m32c110240a34b661) {
      if (arg0_m32c110240a34b661 == this) {
         return true;
      } else if (!(arg0_m32c110240a34b661 instanceof LinkFSPath local2_2_m32c110240a34b661)) {
         return false;
      } else if (this.fileSystem != local2_2_m32c110240a34b661.fileSystem) {
         return false;
      } else {
         boolean local3_4_m32c110240a34b661 = this.hasRealContents();
         if (local3_4_m32c110240a34b661 != local2_2_m32c110240a34b661.hasRealContents()) {
            return false;
         } else {
            return local3_4_m32c110240a34b661
               ? this.pathContents == local2_2_m32c110240a34b661.pathContents
               : Objects.equals(this.parent, local2_2_m32c110240a34b661.parent) && Objects.equals(this.name, local2_2_m32c110240a34b661.name);
         }
      }
   }

   public LinkFSPath toRealPath(LinkOption... arg0_m92a4139980dae99c) {
      return this.toAbsolutePath();
   }

   public LinkFSPath(
      LinkFileSystem arg0_m18e9cbb0b8b7c911, String arg1_m18e9cbb0b8b7c911, @Nullable LinkFSPath arg2_m18e9cbb0b8b7c911, PathContents arg3_m18e9cbb0b8b7c911
   ) {
      this.fileSystem = arg0_m18e9cbb0b8b7c911;
      this.name = arg1_m18e9cbb0b8b7c911;
      this.parent = arg2_m18e9cbb0b8b7c911;
      this.pathContents = arg3_m18e9cbb0b8b7c911;
   }

   @Override
   public File toFile() {
      if (this.pathContents instanceof PathContents.FileContents local1_1_m221254e4d19e18bd) {
         return local1_1_m221254e4d19e18bd.contents().toFile();
      } else {
         throw new UnsupportedOperationException("Path " + this.pathToString() + " does not represent file");
      }
   }

   public LinkFSPath resolve(Path arg0_m90910d7779bfce91) {
      LinkFSPath local2_1_m90910d7779bfce91 = this.toLinkPath(arg0_m90910d7779bfce91);
      return arg0_m90910d7779bfce91.isAbsolute() ? local2_1_m90910d7779bfce91 : this.resolve(local2_1_m90910d7779bfce91.pathToRoot());
   }

   public LinkFSPath normalize() {
      return this;
   }
}
