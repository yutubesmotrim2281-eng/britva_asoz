package net.minecraft.server.packs;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.slf4j.Logger;

public class VanillaPackResources implements PackResources {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final PackLocationInfo location;
   private final BuiltInMetadata metadata;
   private final Set<String> namespaces;
   private final List<Path> rootPaths;
   private final Map<PackType, List<Path>> pathsForType;

   @Override
   public void close() {
   }

   VanillaPackResources(
      PackLocationInfo arg0_m9da596245a609eb4,
      BuiltInMetadata arg1_m9da596245a609eb4,
      Set<String> arg2_m9da596245a609eb4,
      List<Path> arg3_m9da596245a609eb4,
      Map<PackType, List<Path>> arg4_m9da596245a609eb4
   ) {
      this.location = arg0_m9da596245a609eb4;
      this.metadata = arg1_m9da596245a609eb4;
      this.namespaces = arg2_m9da596245a609eb4;
      this.rootPaths = arg3_m9da596245a609eb4;
      this.pathsForType = arg4_m9da596245a609eb4;
   }

   @Override
   public PackLocationInfo location() {
      return this.location;
   }

   @Nullable
   @Override
   public IoSupplier<InputStream> getRootResource(String... arg0_m7bf7fe75f646a7fc) {
      FileUtil.validatePath(arg0_m7bf7fe75f646a7fc);
      List<String> local2_1_m7bf7fe75f646a7fc = List.of(arg0_m7bf7fe75f646a7fc);

      for (Path local4_3_m7bf7fe75f646a7fc : this.rootPaths) {
         Path local5_4_m7bf7fe75f646a7fc = FileUtil.resolvePath(local4_3_m7bf7fe75f646a7fc, local2_1_m7bf7fe75f646a7fc);
         if (Files.exists(local5_4_m7bf7fe75f646a7fc) && PathPackResources.validatePath(local5_4_m7bf7fe75f646a7fc)) {
            return IoSupplier.create(local5_4_m7bf7fe75f646a7fc);
         }
      }

      return null;
   }

   public ResourceProvider asProvider() {
      return arg0_ma4dc3a57b3030295 -> Optional.ofNullable(this.getResource(PackType.CLIENT_RESOURCES, arg0_ma4dc3a57b3030295))
         .map(arg0_m42db245c4b372d68 -> new Resource(this, (IoSupplier<InputStream>)arg0_m42db245c4b372d68));
   }

   @Nullable
   @Override
   public IoSupplier<InputStream> getResource(PackType arg0_mc5e515c4b948696b, ResourceLocation arg1_mc5e515c4b948696b) {
      return FileUtil.decomposePath(arg1_mc5e515c4b948696b.getPath())
         .mapOrElse(
            arg2_m42a297dd5640ec66 -> {
               String local4_1_m42a297dd5640ec66 = arg1_mc5e515c4b948696b.getNamespace();

               for (Path local6_3_m42a297dd5640ec66 : this.pathsForType.get(arg0_mc5e515c4b948696b)) {
                  Path local7_4_m42a297dd5640ec66 = FileUtil.resolvePath(
                     local6_3_m42a297dd5640ec66.resolve(local4_1_m42a297dd5640ec66), (List<String>)arg2_m42a297dd5640ec66
                  );
                  if (Files.exists(local7_4_m42a297dd5640ec66) && PathPackResources.validatePath(local7_4_m42a297dd5640ec66)) {
                     return IoSupplier.create(local7_4_m42a297dd5640ec66);
                  }
               }

               return null;
            },
            arg1_m198479d95f7cc15d -> {
               LOGGER.error("Invalid path {}: {}", arg1_mc5e515c4b948696b, arg1_m198479d95f7cc15d.message());
               return null;
            }
         );
   }

   private static void getResources(
      PackResources.ResourceOutput arg0_mb3bdabdfabd235e1, String arg1_mb3bdabdfabd235e1, Path arg2_mb3bdabdfabd235e1, List<String> arg3_mb3bdabdfabd235e1
   ) {
      Path local4_1_mb3bdabdfabd235e1 = arg2_mb3bdabdfabd235e1.resolve(arg1_mb3bdabdfabd235e1);
      PathPackResources.listPath(arg1_mb3bdabdfabd235e1, local4_1_mb3bdabdfabd235e1, arg3_mb3bdabdfabd235e1, arg0_mb3bdabdfabd235e1);
   }

   @Override
   public void listResources(
      PackType arg0_mf217c367317ced20, String arg1_mf217c367317ced20, String arg2_mf217c367317ced20, PackResources.ResourceOutput arg3_mf217c367317ced20
   ) {
      FileUtil.decomposePath(arg2_mf217c367317ced20)
         .ifSuccess(
            arg3_m30f58b97b56e9a36 -> {
               List<Path> local5_1_m30f58b97b56e9a36 = this.pathsForType.get(arg0_mf217c367317ced20);
               int local6_2_m30f58b97b56e9a36 = local5_1_m30f58b97b56e9a36.size();
               if (local6_2_m30f58b97b56e9a36 == 1) {
                  getResources(arg3_mf217c367317ced20, arg1_mf217c367317ced20, local5_1_m30f58b97b56e9a36.get(0), (List<String>)arg3_m30f58b97b56e9a36);
               } else if (local6_2_m30f58b97b56e9a36 > 1) {
                  Map<ResourceLocation, IoSupplier<InputStream>> local7_4_m30f58b97b56e9a36 = new HashMap<>();

                  for (int local8_5_m30f58b97b56e9a36 = 0; local8_5_m30f58b97b56e9a36 < local6_2_m30f58b97b56e9a36 - 1; local8_5_m30f58b97b56e9a36++) {
                     getResources(
                        local7_4_m30f58b97b56e9a36::putIfAbsent,
                        arg1_mf217c367317ced20,
                        local5_1_m30f58b97b56e9a36.get(local8_5_m30f58b97b56e9a36),
                        (List<String>)arg3_m30f58b97b56e9a36
                     );
                  }

                  Path local8_7_m30f58b97b56e9a36 = local5_1_m30f58b97b56e9a36.get(local6_2_m30f58b97b56e9a36 - 1);
                  if (local7_4_m30f58b97b56e9a36.isEmpty()) {
                     getResources(arg3_mf217c367317ced20, arg1_mf217c367317ced20, local8_7_m30f58b97b56e9a36, (List<String>)arg3_m30f58b97b56e9a36);
                  } else {
                     getResources(
                        local7_4_m30f58b97b56e9a36::putIfAbsent, arg1_mf217c367317ced20, local8_7_m30f58b97b56e9a36, (List<String>)arg3_m30f58b97b56e9a36
                     );
                     local7_4_m30f58b97b56e9a36.forEach(arg3_mf217c367317ced20);
                  }
               }
            }
         )
         .ifError(arg1_m0c9f9b44f3611120 -> LOGGER.error("Invalid path {}: {}", arg2_mf217c367317ced20, arg1_m0c9f9b44f3611120.message()));
   }

   public void listRawPaths(PackType arg0_m40116681f6589e6a, ResourceLocation arg1_m40116681f6589e6a, Consumer<Path> arg2_m40116681f6589e6a) {
      FileUtil.decomposePath(arg1_m40116681f6589e6a.getPath()).ifSuccess(arg3_m73180bb9ee5cd4ca -> {
         String local5_1_m73180bb9ee5cd4ca = arg1_m40116681f6589e6a.getNamespace();

         for (Path local7_3_m73180bb9ee5cd4ca : this.pathsForType.get(arg0_m40116681f6589e6a)) {
            Path local8_4_m73180bb9ee5cd4ca = local7_3_m73180bb9ee5cd4ca.resolve(local5_1_m73180bb9ee5cd4ca);
            arg2_m40116681f6589e6a.accept(FileUtil.resolvePath(local8_4_m73180bb9ee5cd4ca, (List<String>)arg3_m73180bb9ee5cd4ca));
         }
      }).ifError(arg1_mc03879de2e997711 -> LOGGER.error("Invalid path {}: {}", arg1_m40116681f6589e6a, arg1_mc03879de2e997711.message()));
   }

   @Override
   public Set<String> getNamespaces(PackType arg0_m0331805b4a2d7352) {
      return this.namespaces;
   }

   @Nullable
   @Override
   public <T> T getMetadataSection(MetadataSectionType<T> arg0_m10bb19adf9565321) {
      IoSupplier<InputStream> local2_1_m10bb19adf9565321 = this.getRootResource("pack.mcmeta");
      if (local2_1_m10bb19adf9565321 != null) {
         try (InputStream local3_3_m10bb19adf9565321 = local2_1_m10bb19adf9565321.get()) {
            T local4_4_m10bb19adf9565321 = AbstractPackResources.getMetadataFromStream(arg0_m10bb19adf9565321, local3_3_m10bb19adf9565321);
            if (local4_4_m10bb19adf9565321 == null) {
               return this.metadata.get(arg0_m10bb19adf9565321);
            }

            return local4_4_m10bb19adf9565321;
         } catch (IOException var8) {
         }
      }

      return this.metadata.get(arg0_m10bb19adf9565321);
   }
}
