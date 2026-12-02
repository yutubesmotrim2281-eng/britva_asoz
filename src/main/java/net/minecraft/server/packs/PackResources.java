package net.minecraft.server.packs;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.server.packs.resources.IoSupplier;

public interface PackResources extends AutoCloseable {
   String METADATA_EXTENSION = ".mcmeta";
   String PACK_META = "pack.mcmeta";

   @Nullable
   IoSupplier<InputStream> getRootResource(String... var1);

   default String packId() {
      return this.location().id();
   }

   @Override
   void close();

   void listResources(PackType var1, String var2, String var3, PackResources.ResourceOutput var4);

   PackLocationInfo location();

   default Optional<KnownPack> knownPackInfo() {
      return this.location().knownPackInfo();
   }

   Set<String> getNamespaces(PackType var1);

   @Nullable
   IoSupplier<InputStream> getResource(PackType var1, ResourceLocation var2);

   @Nullable
   <T> T getMetadataSection(MetadataSectionType<T> var1) throws IOException;

   @FunctionalInterface
   interface ResourceOutput extends BiConsumer<ResourceLocation, IoSupplier<InputStream>> {
   }
}
