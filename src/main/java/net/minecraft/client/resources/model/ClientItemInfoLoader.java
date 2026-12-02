package net.minecraft.client.resources.model;

import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class ClientItemInfoLoader {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final FileToIdConverter LISTER = FileToIdConverter.json("items");

   public static CompletableFuture<ClientItemInfoLoader.LoadedClientInfos> scheduleLoad(ResourceManager var0, Executor var1) {
      return CompletableFuture.<Map<ResourceLocation, Resource>>supplyAsync(() -> LISTER.listMatchingResources(var0), var1)
         .thenCompose(
            var1x -> {
               ArrayList<CompletableFuture<ClientItemInfoLoader.PendingLoad>> var2 = new ArrayList<>(var1x.size());
               var1x.forEach(
                  (var2x, var3) -> var2.add(
                     CompletableFuture.supplyAsync(
                        () -> {
                           ResourceLocation var2xx = LISTER.fileToId(var2x);

                           try (BufferedReader var4 = var3.openAsReader()) {
                              ClientItem var5 = ClientItem.CODEC
                                 .parse(JsonOps.INSTANCE, JsonParser.parseReader(var4))
                                 .ifError(
                                    var2xxx -> LOGGER.error("Couldn't parse item model '{}' from pack '{}': {}", var2xx, var3.sourcePackId(), var2xxx.message())
                                 )
                                 .result()
                                 .orElse(null);
                              return new ClientItemInfoLoader.PendingLoad(var2xx, var5);
                           } catch (Exception var9) {
                              LOGGER.error("Failed to open item model {} from pack '{}'", var2x, var3.sourcePackId(), var9);
                              return new ClientItemInfoLoader.PendingLoad(var2xx, null);
                           }
                        },
                        var1
                     )
                  )
               );
               return Util.sequence(var2).thenApply(var0xx -> {
                  HashMap var1xx = new HashMap();

                  for (ClientItemInfoLoader.PendingLoad var3 : var0xx) {
                     if (var3.clientItemInfo != null) {
                        var1xx.put(var3.id, var3.clientItemInfo);
                     }
                  }

                  return new ClientItemInfoLoader.LoadedClientInfos(var1xx);
               });
            }
         );
   }

   @OnlyIn(Dist.CLIENT)
   public record LoadedClientInfos(Map<ResourceLocation, ClientItem> contents) {
   }

   @OnlyIn(Dist.CLIENT)
   record PendingLoad(ResourceLocation id, @Nullable ClientItem clientItemInfo) {
   }
}
