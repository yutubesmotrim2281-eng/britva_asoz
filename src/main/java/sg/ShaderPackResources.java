package sg;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystemNotFoundException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

final class ShaderPackResources implements AutoCloseable {
   private final String classpathRoot;
   private final Path directory;
   private final FileSystem fileSystem;
   private Set<String> fileIndex;
   private boolean indexed;
   Map<String, String> optionValues = Map.of();
   private static final String CLASSPATH_ROOT_SEPARATOR = "/";
   private static final String PROPERTIES_SUFFIX = ".properties";
   private static final String FILE_URI_SCHEME = "file";
   private static final String JAR_URI_SCHEME = "jar";
   private static final String LINE_SPLIT_PATTERN = "\\R";
   private static final String INCLUDE_DIRECTIVE_PREFIX = "#include";
   private static final String ABSOLUTE_INCLUDE_PREFIX = "/";
   private static final String PATH_COMPONENT_SEPARATOR = "/";
   private static final String CURRENT_DIRECTORY_COMPONENT = ".";
   private static final String PARENT_DIRECTORY_COMPONENT = "..";
   private static final String NORMALIZED_PATH_SEPARATOR = "/";

   String readUtf8(String path) {
      byte[] bytes = this.readBytes(path);
      return bytes == null ? null : new String(bytes, StandardCharsets.UTF_8);
   }

   Boolean isDirectory(String path) {
      if (this.directory == null) {
         return null;
      }

      try {
         return Files.isDirectory(this.directory.resolve(normalizePath(path)));
      } catch (RuntimeException invalidPath) {
         return false;
      }
   }

   String readLatin1(String path) {
      byte[] bytes = this.readBytes(path);
      return bytes == null ? null : new String(bytes, StandardCharsets.ISO_8859_1);
   }

   private void expandIncludes(String path, StringBuilder output, Set<String> activeIncludes) {
      String source = this.readWithOptions(path);
      if (source == null) {
         throw new IllegalStateException("Нет файла " + path);
      }

      for (String line : source.split(LINE_SPLIT_PATTERN, -1)) {
         String trimmedLine = line.trim();
         if (trimmedLine.startsWith(INCLUDE_DIRECTIVE_PREFIX)) {
            String include = includePath(trimmedLine);
            if (include == null) {
               output.append(line).append('\n');
            } else {
               String includedPath = resolveInclude(path, include);
               if (!activeIncludes.add(includedPath)) {
                  throw new IllegalStateException("Зацикленный #include " + includedPath);
               }

               this.expandIncludes(includedPath, output, activeIncludes);
               activeIncludes.remove(includedPath);
            }
         } else {
            output.append(line).append('\n');
         }
      }
   }

   static String resolveInclude(String sourcePath, String includePath) {
      if (includePath.startsWith(ABSOLUTE_INCLUDE_PREFIX)) {
         return normalizePath(includePath);
      }

      int separatorIndex = sourcePath.lastIndexOf(47);
      String parentPath = separatorIndex < 0 ? "" : sourcePath.substring(0, separatorIndex + 1);
      return normalizePath(parentPath + includePath);
   }

   static String normalizePath(String path) {
      Deque<String> segments = new ArrayDeque<>();

      for (String segment : path.split(PATH_COMPONENT_SEPARATOR)) {
         if (!segment.isEmpty() && !segment.equals(CURRENT_DIRECTORY_COMPONENT)) {
            if (segment.equals(PARENT_DIRECTORY_COMPONENT)) {
               segments.pollLast();
            } else {
               segments.addLast(segment);
            }
         }
      }

      return String.join(NORMALIZED_PATH_SEPARATOR, segments);
   }

   byte[] readBytes(String path) {
      String normalizedPath = normalizePath(path);
      if (normalizedPath == null) {
         return null;
      }

      if (this.directory != null) {
         try {
            Path file = this.directory.resolve(normalizedPath);
            return Files.isRegularFile(file) ? Files.readAllBytes(file) : null;
         } catch (IOException | RuntimeException readFailure) {
            return null;
         }
      } else {
         try (InputStream input = sg.ShaderPackResources.class.getResourceAsStream(this.classpathRoot + normalizedPath)) {
            return input == null ? null : input.readAllBytes();
         } catch (IOException resourceReadFailure) {
            return null;
         }
      }
   }

   private Set<String> fileIndex() {
      if (!this.indexed) {
         this.indexed = true;
         this.fileIndex = this.buildFileIndex();
      }

      return this.fileIndex;
   }

   List<String> listFiles() {
      Set<String> index = this.fileIndex();
      List<String> files = new ArrayList<>(index == null ? Set.of() : index);
      Collections.sort(files);
      return files;
   }

   private static String includePath(String line) {
      int startIndex = line.indexOf(34);
      int endIndex = startIndex < 0 ? -1 : line.indexOf(34, startIndex + 1);
      if (startIndex < 0 || endIndex < 0) {
         startIndex = line.indexOf(60);
         endIndex = startIndex < 0 ? -1 : line.indexOf(62, startIndex + 1);
      }

      return startIndex >= 0 && endIndex >= 0
         ? line.substring(startIndex + 1, endIndex).trim()
         : null;
   }

   ShaderPackResources(String classpathRoot) {
      this.classpathRoot = classpathRoot.endsWith(CLASSPATH_ROOT_SEPARATOR) ? classpathRoot : classpathRoot + "/";
      this.directory = null;
      this.fileSystem = null;
   }

   @Override
   public void close() {
      if (this.fileSystem != null) {
         try {
            this.fileSystem.close();
         } catch (IOException closeFailure) {
         }
      }
   }

   private Set<String> buildFileIndex() {
      if (this.directory != null) {
         return indexDirectory(this.directory);
      }

      try {
         URL resourceUrl = sg.ShaderPackResources.class.getResource(this.classpathRoot);
         if (resourceUrl == null) {
            return null;
         }

         URI resourceUri = resourceUrl.toURI();
         if (FILE_URI_SCHEME.equals(resourceUri.getScheme())) {
            return indexDirectory(Paths.get(resourceUri));
         }

         if (JAR_URI_SCHEME.equals(resourceUri.getScheme())) {
            boolean createdFileSystem = false;

            FileSystem resourceFileSystem;
            try {
               resourceFileSystem = FileSystems.getFileSystem(resourceUri);
            } catch (FileSystemNotFoundException missingFileSystem) {
               resourceFileSystem = FileSystems.newFileSystem(resourceUri, Map.of());
               createdFileSystem = true;
            }

            try {
               return indexDirectory(resourceFileSystem.getPath(this.classpathRoot));
            } finally {
               if (createdFileSystem) {
                  resourceFileSystem.close();
               }
            }
         }
      } catch (IOException | RuntimeException | URISyntaxException indexFailure) {
      }

      return null;
   }

   private static Set<String> indexDirectory(Path directory) {
      Set<String> files = new HashSet<>();

      try (Stream<Path> paths = Files.walk(directory)) {
         paths.filter(path -> Files.isRegularFile(path))
            .forEach(
               path -> files.add(
                  normalizePath(directory.relativize(path).toString().replace('\\', '/'))
               )
            );
      } catch (IOException | RuntimeException indexFailure) {
         return null;
      }

      return files.isEmpty() ? null : files;
   }

   String readWithOptions(String path) {
      String source = this.readUtf8(path);
      return path.endsWith(PROPERTIES_SUFFIX) ? source : sg.ShaderPackOptionsModel.applyOverridesToSource(source, this.optionValues);
   }

   ShaderPackResources(Path directory, FileSystem fileSystem) {
      this.classpathRoot = "";
      this.directory = directory;
      this.fileSystem = fileSystem;
   }

   String readExpandedSource(String path) {
      if (!this.exists(path)) {
         return null;
      }

      StringBuilder output = new StringBuilder();
      this.expandIncludes(normalizePath(path), output, new HashSet<>());
      return output.toString();
   }

   boolean exists(String path) {
      String normalizedPath = normalizePath(path);
      if (normalizedPath == null) {
         return false;
      }

      Set<String> index = this.fileIndex();
      if (index != null) {
         return index.contains(normalizedPath);
      }

      if (this.directory != null) {
         try {
            return Files.isRegularFile(this.directory.resolve(normalizedPath));
         } catch (RuntimeException invalidPath) {
            return false;
         }
      } else {
         return sg.ShaderPackResources.class.getResource(this.classpathRoot + normalizedPath) != null;
      }
   }
}
