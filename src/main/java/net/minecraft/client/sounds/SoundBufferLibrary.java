package net.minecraft.client.sounds;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.audio.SoundBuffer;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.minecraft.Util;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SoundBufferLibrary {
   private final ResourceProvider resourceManager;
   private final Map<ResourceLocation, CompletableFuture<SoundBuffer>> cache = Maps.newHashMap();

   public CompletableFuture<AudioStream> getStream(ResourceLocation arg0_mf57feb1480f41d35, boolean arg1_mf57feb1480f41d35) {
      return CompletableFuture.supplyAsync(
         () -> {
            try {
               InputStream local3_1_m1919ae9430fa4935 = this.resourceManager.open(arg0_mf57feb1480f41d35);
               return arg1_mf57feb1480f41d35
                  ? new LoopingAudioStream(JOrbisAudioStream::new, local3_1_m1919ae9430fa4935)
                  : new JOrbisAudioStream(local3_1_m1919ae9430fa4935);
            } catch (IOException local3_5_m1919ae9430fa4935) {
               throw new CompletionException(local3_5_m1919ae9430fa4935);
            }
         },
         Util.nonCriticalIoPool()
      );
   }

   public CompletableFuture<?> preload(Collection<Sound> arg0_m214422ca5c57f8fa) {
      return CompletableFuture.allOf(
         arg0_m214422ca5c57f8fa.stream()
            .map(arg0_m52d46d82fcfa8fd7 -> this.getCompleteBuffer(arg0_m52d46d82fcfa8fd7.getPath()))
            .toArray(CompletableFuture[]::new)
      );
   }

   public SoundBufferLibrary(ResourceProvider arg0_m6300a60c1638c25c) {
      this.resourceManager = arg0_m6300a60c1638c25c;
   }

   public CompletableFuture<SoundBuffer> getCompleteBuffer(ResourceLocation arg0_m4ca35593fc156db2) {
      return this.cache.computeIfAbsent(arg0_m4ca35593fc156db2, arg0_madf365d16ad63659 -> CompletableFuture.supplyAsync(() -> {
         try (
            InputStream local3_1_m51ec0ff1b7e8f45b = this.resourceManager.open(arg0_madf365d16ad63659);
            FiniteAudioStream local4_2_m51ec0ff1b7e8f45b = new JOrbisAudioStream(local3_1_m51ec0ff1b7e8f45b);
         ) {
            ByteBuffer local5_3_m51ec0ff1b7e8f45b = local4_2_m51ec0ff1b7e8f45b.readAll();
            return new SoundBuffer(local5_3_m51ec0ff1b7e8f45b, local4_2_m51ec0ff1b7e8f45b.getFormat());
         } catch (IOException local2_19_m51ec0ff1b7e8f45b) {
            throw new CompletionException(local2_19_m51ec0ff1b7e8f45b);
         }
      }, Util.nonCriticalIoPool()));
   }

   public void clear() {
      this.cache.values().forEach(arg0_m8147b28752794d8e -> arg0_m8147b28752794d8e.thenAccept(SoundBuffer::discardAlBuffer));
      this.cache.clear();
   }
}
