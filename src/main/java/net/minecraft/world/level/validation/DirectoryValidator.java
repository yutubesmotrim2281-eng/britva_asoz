package net.minecraft.world.level.validation;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

public class DirectoryValidator {
   private final PathMatcher symlinkTargetAllowList;

   public DirectoryValidator(PathMatcher arg0_m8bdbc37fe3af5e79) {
      this.symlinkTargetAllowList = arg0_m8bdbc37fe3af5e79;
   }

   public List<ForbiddenSymlinkInfo> validateSymlink(Path arg0_m5bf91b2a6f7ec1c7) throws IOException {
      List<ForbiddenSymlinkInfo> local2_1_m5bf91b2a6f7ec1c7 = new ArrayList<>();
      this.validateSymlink(arg0_m5bf91b2a6f7ec1c7, local2_1_m5bf91b2a6f7ec1c7);
      return local2_1_m5bf91b2a6f7ec1c7;
   }

   public List<ForbiddenSymlinkInfo> validateDirectory(Path arg0_m3ad4121bddd4db31, boolean arg1_m3ad4121bddd4db31) throws IOException {
      List<ForbiddenSymlinkInfo> local3_1_m3ad4121bddd4db31 = new ArrayList<>();

      BasicFileAttributes local4_2_m3ad4121bddd4db31;
      try {
         local4_2_m3ad4121bddd4db31 = Files.readAttributes(arg0_m3ad4121bddd4db31, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
      } catch (NoSuchFileException local5_4_m3ad4121bddd4db31) {
         return local3_1_m3ad4121bddd4db31;
      }

      if (local4_2_m3ad4121bddd4db31.isRegularFile()) {
         throw new IOException("Path " + arg0_m3ad4121bddd4db31 + " is not a directory");
      }

      if (local4_2_m3ad4121bddd4db31.isSymbolicLink()) {
         if (!arg1_m3ad4121bddd4db31) {
            this.validateSymlink(arg0_m3ad4121bddd4db31, local3_1_m3ad4121bddd4db31);
            return local3_1_m3ad4121bddd4db31;
         }

         arg0_m3ad4121bddd4db31 = Files.readSymbolicLink(arg0_m3ad4121bddd4db31);
      }

      this.validateKnownDirectory(arg0_m3ad4121bddd4db31, local3_1_m3ad4121bddd4db31);
      return local3_1_m3ad4121bddd4db31;
   }

   public void validateSymlink(Path arg0_m46a85fe7b22999d2, List<ForbiddenSymlinkInfo> arg1_m46a85fe7b22999d2) throws IOException {
      Path local3_1_m46a85fe7b22999d2 = Files.readSymbolicLink(arg0_m46a85fe7b22999d2);
      if (!this.symlinkTargetAllowList.matches(local3_1_m46a85fe7b22999d2)) {
         arg1_m46a85fe7b22999d2.add(new ForbiddenSymlinkInfo(arg0_m46a85fe7b22999d2, local3_1_m46a85fe7b22999d2));
      }
   }

   public void validateKnownDirectory(Path arg0_mb0352846664b80b6, final List<ForbiddenSymlinkInfo> arg1_mb0352846664b80b6) throws IOException {
      Files.walkFileTree(arg0_mb0352846664b80b6, new SimpleFileVisitor<Path>() {
         public FileVisitResult preVisitDirectory(Path var1, BasicFileAttributes var2) throws IOException {
            this.validateSymlink(var1, var2);
            return super.preVisitDirectory(var1, var2);
         }

         private void validateSymlink(Path var1, BasicFileAttributes var2) throws IOException {
            if (var2.isSymbolicLink()) {
               DirectoryValidator.this.validateSymlink(var1, arg1_mb0352846664b80b6);
            }
         }

         public FileVisitResult visitFile(Path var1, BasicFileAttributes var2) throws IOException {
            this.validateSymlink(var1, var2);
            return super.visitFile(var1, var2);
         }
      });
   }
}
