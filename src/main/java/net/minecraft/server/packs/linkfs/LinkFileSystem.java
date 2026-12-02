package net.minecraft.server.packs.linkfs;

import com.google.common.base.Splitter;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.nio.file.FileStore;
import java.nio.file.FileSystem;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.WatchService;
import java.nio.file.attribute.UserPrincipalLookupService;
import java.nio.file.spi.FileSystemProvider;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;

public class LinkFileSystem extends FileSystem {
   private static final Set<String> VIEWS = Set.of("basic");
   public static final String PATH_SEPARATOR = "/";
   private static final Splitter PATH_SPLITTER = Splitter.on('/');
   private final FileStore store;
   private final FileSystemProvider provider = new LinkFSProvider();
   private final LinkFSPath root;

   @Override
   public void close() {
   }

   private static LinkFSPath buildPath(LinkFileSystem.DirectoryEntry var0, LinkFileSystem var1, String var2, @Nullable LinkFSPath var3) {
      Object2ObjectOpenHashMap var4 = new Object2ObjectOpenHashMap();
      LinkFSPath var5 = new LinkFSPath(var1, var2, var3, new PathContents.DirectoryContents(var4));
      var0.files.forEach((var3x, var4x) -> var4.put(var3x, new LinkFSPath(var1, var3x, var5, new PathContents.FileContents(var4x))));
      var0.children.forEach((var3x, var4x) -> var4.put(var3x, buildPath(var4x, var1, var3x, var5)));
      var4.trim();
      return var5;
   }

   @Override
   public PathMatcher getPathMatcher(String var1) {
      throw new UnsupportedOperationException();
   }

   @Override
   public Path getPath(String var1, String... var2) {
      java.util.stream.Stream<java.lang.String> var3 = Stream.of(var1);
      if (var2.length > 0) {
         var3 = Stream.concat(var3, Stream.of(var2));
      }

      String var4 = var3.collect(Collectors.joining("/"));
      if (var4.equals("/")) {
         return this.root;
      }

      if (var4.startsWith("/")) {
         LinkFSPath var8 = this.root;

         for (String var10 : PATH_SPLITTER.split(var4.substring(1))) {
            if (var10.isEmpty()) {
               throw new IllegalArgumentException("Empty paths not allowed");
            }

            var8 = var8.resolveName(var10);
         }

         return var8;
      } else {
         LinkFSPath var5 = null;

         for (String var7 : PATH_SPLITTER.split(var4)) {
            if (var7.isEmpty()) {
               throw new IllegalArgumentException("Empty paths not allowed");
            }

            var5 = new LinkFSPath(this, var7, var5, PathContents.RELATIVE);
         }

         if (var5 == null) {
            throw new IllegalArgumentException("Empty paths not allowed");
         } else {
            return var5;
         }
      }
   }

   @Override
   public String getSeparator() {
      return "/";
   }

   @Override
   public Iterable<Path> getRootDirectories() {
      return List.of(this.root);
   }

   @Override
   public FileSystemProvider provider() {
      return this.provider;
   }

   public FileStore store() {
      return this.store;
   }

   @Override
   public Iterable<FileStore> getFileStores() {
      return List.of(this.store);
   }

   @Override
   public WatchService newWatchService() {
      throw new UnsupportedOperationException();
   }

   @Override
   public Set<String> supportedFileAttributeViews() {
      return VIEWS;
   }

   public LinkFSPath rootPath() {
      return this.root;
   }

   @Override
   public boolean isOpen() {
      return true;
   }

   @Override
   public boolean isReadOnly() {
      return true;
   }

   LinkFileSystem(String var1, LinkFileSystem.DirectoryEntry var2) {
      this.store = new LinkFSFileStore(var1);
      this.root = buildPath(var2, this, "", null);
   }

   @Override
   public UserPrincipalLookupService getUserPrincipalLookupService() {
      throw new UnsupportedOperationException();
   }

   public static LinkFileSystem.Builder builder() {
      return new LinkFileSystem.Builder();
   }

   public static class Builder {
      private final LinkFileSystem.DirectoryEntry root = new LinkFileSystem.DirectoryEntry();

      public LinkFileSystem.Builder put(List<String> arg0_m62f204e9feb8673c, String arg1_m62f204e9feb8673c, Path arg2_m62f204e9feb8673c) {
         LinkFileSystem.DirectoryEntry local4_1_m62f204e9feb8673c = this.root;

         for (String local6_3_m62f204e9feb8673c : arg0_m62f204e9feb8673c) {
            local4_1_m62f204e9feb8673c = local4_1_m62f204e9feb8673c.children
               .computeIfAbsent(local6_3_m62f204e9feb8673c, arg0_m4dbc4b89658022ef -> new LinkFileSystem.DirectoryEntry());
         }

         local4_1_m62f204e9feb8673c.files.put(arg1_m62f204e9feb8673c, arg2_m62f204e9feb8673c);
         return this;
      }

      public FileSystem build(String arg0_mf0bd6ced1385787a) {
         return new LinkFileSystem(arg0_mf0bd6ced1385787a, this.root);
      }

      public LinkFileSystem.Builder put(List<String> arg0_m6d72a49bc8081032, Path arg1_m6d72a49bc8081032) {
         if (arg0_m6d72a49bc8081032.isEmpty()) {
            throw new IllegalArgumentException("Path can't be empty");
         }

         int local3_2_m6d72a49bc8081032 = arg0_m6d72a49bc8081032.size() - 1;
         return this.put(
            arg0_m6d72a49bc8081032.subList(0, local3_2_m6d72a49bc8081032), arg0_m6d72a49bc8081032.get(local3_2_m6d72a49bc8081032), arg1_m6d72a49bc8081032
         );
      }
   }

   record DirectoryEntry(Map<String, LinkFileSystem.DirectoryEntry> children, Map<String, Path> files) {
      public DirectoryEntry() {
         this(new HashMap<>(), new HashMap<>());
      }
   }
}
