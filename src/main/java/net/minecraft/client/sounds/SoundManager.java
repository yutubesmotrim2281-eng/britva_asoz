package net.minecraft.client.sounds;

import britva.client.bot.BotSessionManager;
import britva.client.module.impl.player.AutoBuy;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.audio.ListenerTransform;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.Reader;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.Options;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundEventRegistration;
import net.minecraft.client.resources.sounds.SoundEventRegistrationSerializer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.util.valueproviders.MultipliedFloats;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class SoundManager extends SimplePreparableReloadListener<SoundManager.Preparations> {
   public static final ResourceLocation EMPTY_SOUND_LOCATION = ResourceLocation.withDefaultNamespace("empty");
   public static final Sound EMPTY_SOUND = new Sound(EMPTY_SOUND_LOCATION, ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1, Sound.Type.FILE, false, false, 16);
   public static final ResourceLocation INTENTIONALLY_EMPTY_SOUND_LOCATION = ResourceLocation.withDefaultNamespace("intentionally_empty");
   public static final WeighedSoundEvents INTENTIONALLY_EMPTY_SOUND_EVENT = new WeighedSoundEvents(INTENTIONALLY_EMPTY_SOUND_LOCATION, null);
   public static final Sound INTENTIONALLY_EMPTY_SOUND = new Sound(
      INTENTIONALLY_EMPTY_SOUND_LOCATION, ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1, Sound.Type.FILE, false, false, 16
   );
   static final Logger LOGGER = LogUtils.getLogger();
   private static final String SOUNDS_PATH = "sounds.json";
   private static final Gson GSON = new GsonBuilder()
      .registerTypeHierarchyAdapter(Component.class, new Component.SerializerAdapter(RegistryAccess.EMPTY))
      .registerTypeAdapter(SoundEventRegistration.class, new SoundEventRegistrationSerializer())
      .create();
   private static final TypeToken<Map<String, SoundEventRegistration>> SOUND_EVENT_REGISTRATION_TYPE = new TypeToken<Map<String, SoundEventRegistration>>() {};
   private final Map<ResourceLocation, WeighedSoundEvents> registry = Maps.newHashMap();
   private final SoundEngine soundEngine;
   private final Map<ResourceLocation, Resource> soundCache = new HashMap<>();

   protected void apply(SoundManager.Preparations arg0_m66d32354ac96356c, ResourceManager arg1_m66d32354ac96356c, ProfilerFiller arg2_m66d32354ac96356c) {
      arg0_m66d32354ac96356c.apply(this.registry, this.soundCache, this.soundEngine);
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         for (ResourceLocation local5_2_m66d32354ac96356c : this.registry.keySet()) {
            WeighedSoundEvents local6_3_m66d32354ac96356c = this.registry.get(local5_2_m66d32354ac96356c);
            if (!ComponentUtils.isTranslationResolvable(local6_3_m66d32354ac96356c.getSubtitle())
               && BuiltInRegistries.SOUND_EVENT.containsKey(local5_2_m66d32354ac96356c)) {
               LOGGER.error("Missing subtitle {} for sound event: {}", local6_3_m66d32354ac96356c.getSubtitle(), local5_2_m66d32354ac96356c);
            }
         }
      }

      if (LOGGER.isDebugEnabled()) {
         for (ResourceLocation local5_7_m66d32354ac96356c : this.registry.keySet()) {
            if (!BuiltInRegistries.SOUND_EVENT.containsKey(local5_7_m66d32354ac96356c)) {
               LOGGER.debug("Not having sound event for: {}", local5_7_m66d32354ac96356c);
            }
         }
      }

      this.soundEngine.reload();
   }

   @Nullable
   public WeighedSoundEvents getSoundEvent(ResourceLocation arg0_m962d150158b52dfc) {
      return this.registry.get(arg0_m962d150158b52dfc);
   }

   public void reload() {
      this.soundEngine.reload();
   }

   public ListenerTransform getListenerTransform() {
      return this.soundEngine.getListenerTransform();
   }

   public void setVolume(SoundInstance arg0_mdf7b655941146acc, float arg1_mdf7b655941146acc) {
      this.soundEngine.setVolume(arg0_mdf7b655941146acc, arg1_mdf7b655941146acc);
   }

   public void pause() {
      this.soundEngine.pause();
   }

   public void destroy() {
      this.soundEngine.destroy();
   }

   protected SoundManager.Preparations prepare(ResourceManager arg0_m7797ead38503508f, ProfilerFiller arg1_m7797ead38503508f) {
      SoundManager.Preparations local3_1_m7797ead38503508f = new SoundManager.Preparations();

      try (Zone local4_2_m7797ead38503508f = arg1_m7797ead38503508f.zone("list")) {
         local3_1_m7797ead38503508f.listResources(arg0_m7797ead38503508f);
      }

      for (String local5_11_m7797ead38503508f : arg0_m7797ead38503508f.getNamespaces()) {
         try (Zone local6_12_m7797ead38503508f = arg1_m7797ead38503508f.zone(local5_11_m7797ead38503508f)) {
            for (Resource local8_14_m7797ead38503508f : arg0_m7797ead38503508f.getResourceStack(
               ResourceLocation.fromNamespaceAndPath(local5_11_m7797ead38503508f, "sounds.json")
            )) {
               arg1_m7797ead38503508f.push(local8_14_m7797ead38503508f.sourcePackId());

               try (Reader local9_16_m7797ead38503508f = local8_14_m7797ead38503508f.openAsReader()) {
                  arg1_m7797ead38503508f.push("parse");
                  Map<String, SoundEventRegistration> local10_17_m7797ead38503508f = GsonHelper.fromJson(
                     GSON, local9_16_m7797ead38503508f, SOUND_EVENT_REGISTRATION_TYPE
                  );
                  arg1_m7797ead38503508f.popPush("register");

                  for (Entry<String, SoundEventRegistration> local12_19_m7797ead38503508f : local10_17_m7797ead38503508f.entrySet()) {
                     local3_1_m7797ead38503508f.handleRegistration(
                        ResourceLocation.fromNamespaceAndPath(local5_11_m7797ead38503508f, local12_19_m7797ead38503508f.getKey()),
                        local12_19_m7797ead38503508f.getValue()
                     );
                  }

                  arg1_m7797ead38503508f.pop();
               } catch (RuntimeException local9_30_m7797ead38503508f) {
                  LOGGER.warn("Invalid {} in resourcepack: '{}'", "sounds.json", local8_14_m7797ead38503508f.sourcePackId(), local9_30_m7797ead38503508f);
               }

               arg1_m7797ead38503508f.pop();
            }
         } catch (IOException var20) {
         }
      }

      return local3_1_m7797ead38503508f;
   }

   public String getDebugString() {
      return this.soundEngine.getDebugString();
   }

   public List<String> getAvailableSoundDevices() {
      return this.soundEngine.getAvailableSoundDevices();
   }

   public void resume() {
      this.soundEngine.resume();
   }

   public void queueTickingSound(TickableSoundInstance arg0_m9beb3077fa9a154f) {
      if (!britvaMuted()) {
         this.soundEngine.queueTickingSound(arg0_m9beb3077fa9a154f);
      }
   }

   static boolean validateSoundResource(Sound arg0_m9c5ea288b212345c, ResourceLocation arg1_m9c5ea288b212345c, ResourceProvider arg2_m9c5ea288b212345c) {
      ResourceLocation local3_1_m9c5ea288b212345c = arg0_m9c5ea288b212345c.getPath();
      if (arg2_m9c5ea288b212345c.getResource(local3_1_m9c5ea288b212345c).isEmpty()) {
         LOGGER.warn("File {} does not exist, cannot add it to event {}", local3_1_m9c5ea288b212345c, arg1_m9c5ea288b212345c);
         return false;
      } else {
         return true;
      }
   }

   public void emergencyShutdown() {
      this.soundEngine.emergencyShutdown();
   }

   public Collection<ResourceLocation> getAvailableSounds() {
      return this.registry.keySet();
   }

   public void play(SoundInstance arg0_m0d905cb06b6ca62c) {
      if (!britvaMuted()) {
         this.soundEngine.play(arg0_m0d905cb06b6ca62c);
      }
   }

   public void stop() {
      this.soundEngine.stopAll();
   }

   public void tick(boolean arg0_me80993aad17257da) {
      this.soundEngine.tick(arg0_me80993aad17257da);
   }

   public SoundManager(Options arg0_m68c5e25a2adbaa81) {
      this.soundEngine = new SoundEngine(this, arg0_m68c5e25a2adbaa81, ResourceProvider.fromMap(this.soundCache));
   }

   public void stop(@Nullable ResourceLocation arg0_m88146b25857b0922, @Nullable SoundSource arg1_m88146b25857b0922) {
      this.soundEngine.stop(arg0_m88146b25857b0922, arg1_m88146b25857b0922);
   }

   public void stop(SoundInstance arg0_m52a102b04c8dfc2d) {
      this.soundEngine.stop(arg0_m52a102b04c8dfc2d);
   }

   public void updateSource(Camera arg0_me182b6fb87d182ab) {
      this.soundEngine.updateSource(arg0_me182b6fb87d182ab);
   }

   public void playDelayed(SoundInstance arg0_m7211a69664bfa4ac, int arg1_m7211a69664bfa4ac) {
      if (!britvaMuted()) {
         this.soundEngine.playDelayed(arg0_m7211a69664bfa4ac, arg1_m7211a69664bfa4ac);
      }
   }

   public boolean isActive(SoundInstance arg0_m63f11c5643184031) {
      return this.soundEngine.isActive(arg0_m63f11c5643184031);
   }

   public void updateSourceVolume(SoundSource arg0_m8f4dacad836bd481, float arg1_m8f4dacad836bd481) {
      if (arg0_m8f4dacad836bd481 == SoundSource.MASTER && arg1_m8f4dacad836bd481 <= 0.0F) {
         this.stop();
      }

      this.soundEngine.updateCategoryVolume(arg0_m8f4dacad836bd481, arg1_m8f4dacad836bd481);
   }

   public void addListener(SoundEventListener arg0_mc7bb9cc86855074b) {
      this.soundEngine.addEventListener(arg0_mc7bb9cc86855074b);
   }

   public void removeListener(SoundEventListener arg0_m131dc7f79c0b87ae) {
      this.soundEngine.removeEventListener(arg0_m131dc7f79c0b87ae);
   }

   private static boolean britvaMuted() {
      try {
         return BotSessionManager.getInstance().isContextSwapped() ? true : AutoBuy.isScreenSuppressed();
      } catch (Throwable local0_5_me8131f44bb823cf5) {
         return false;
      }
   }

   @OnlyIn(Dist.CLIENT)
   protected static class Preparations {
      final Map<ResourceLocation, WeighedSoundEvents> registry = Maps.newHashMap();
      private Map<ResourceLocation, Resource> soundCache = Map.of();

      void handleRegistration(ResourceLocation arg0_m07ce8b79986f285f, SoundEventRegistration arg1_m07ce8b79986f285f) {
         WeighedSoundEvents local3_1_m07ce8b79986f285f = this.registry.get(arg0_m07ce8b79986f285f);
         boolean local4_4_m07ce8b79986f285f = local3_1_m07ce8b79986f285f == null;
         if (local4_4_m07ce8b79986f285f || arg1_m07ce8b79986f285f.isReplace()) {
            if (!local4_4_m07ce8b79986f285f) {
               SoundManager.LOGGER.debug("Replaced sound event location {}", arg0_m07ce8b79986f285f);
            }

            local3_1_m07ce8b79986f285f = new WeighedSoundEvents(arg0_m07ce8b79986f285f, arg1_m07ce8b79986f285f.getSubtitle());
            this.registry.put(arg0_m07ce8b79986f285f, local3_1_m07ce8b79986f285f);
         }

         ResourceProvider local5_8_m07ce8b79986f285f = ResourceProvider.fromMap(this.soundCache);

         for (final Sound local7_10_m07ce8b79986f285f : arg1_m07ce8b79986f285f.getSounds()) {
            final ResourceLocation local8_11_m07ce8b79986f285f = local7_10_m07ce8b79986f285f.getLocation();
            Weighted<Sound> local9_16_m07ce8b79986f285f;
            switch (local7_10_m07ce8b79986f285f.getType()) {
               case FILE:
                  if (!SoundManager.validateSoundResource(local7_10_m07ce8b79986f285f, arg0_m07ce8b79986f285f, local5_8_m07ce8b79986f285f)) {
                     continue;
                  }

                  local9_16_m07ce8b79986f285f = local7_10_m07ce8b79986f285f;
                  break;
               case SOUND_EVENT:
                  local9_16_m07ce8b79986f285f = new Weighted<Sound>() {
                     @Override
                     public void preloadIfRequired(SoundEngine var1) {
                        WeighedSoundEvents var2 = Preparations.this.registry.get(local8_11_m07ce8b79986f285f);
                        if (var2 != null) {
                           var2.preloadIfRequired(var1);
                        }
                     }

                     @Override
                     public int getWeight() {
                        WeighedSoundEvents var1 = Preparations.this.registry.get(local8_11_m07ce8b79986f285f);
                        return var1 == null ? 0 : var1.getWeight();
                     }

                     public Sound getSound(RandomSource var1) {
                        WeighedSoundEvents var2 = Preparations.this.registry.get(local8_11_m07ce8b79986f285f);
                        if (var2 == null) {
                           return SoundManager.EMPTY_SOUND;
                        }

                        Sound var3 = var2.getSound(var1);
                        return new Sound(
                           var3.getLocation(),
                           new MultipliedFloats(var3.getVolume(), local7_10_m07ce8b79986f285f.getVolume()),
                           new MultipliedFloats(var3.getPitch(), local7_10_m07ce8b79986f285f.getPitch()),
                           local7_10_m07ce8b79986f285f.getWeight(),
                           Sound.Type.FILE,
                           var3.shouldStream() || local7_10_m07ce8b79986f285f.shouldStream(),
                           var3.shouldPreload(),
                           var3.getAttenuationDistance()
                        );
                     }
                  };
                  break;
               default:
                  throw new IllegalStateException("Unknown SoundEventRegistration type: " + local7_10_m07ce8b79986f285f.getType());
            }

            local3_1_m07ce8b79986f285f.addSound(local9_16_m07ce8b79986f285f);
         }
      }

      void listResources(ResourceManager arg0_ma14852bf63dae4fc) {
         this.soundCache = Sound.SOUND_LISTER.listMatchingResources(arg0_ma14852bf63dae4fc);
      }

      public void apply(
         Map<ResourceLocation, WeighedSoundEvents> arg0_ma6e1542fbde2d8f2,
         Map<ResourceLocation, Resource> arg1_ma6e1542fbde2d8f2,
         SoundEngine arg2_ma6e1542fbde2d8f2
      ) {
         arg0_ma6e1542fbde2d8f2.clear();
         arg1_ma6e1542fbde2d8f2.clear();
         arg1_ma6e1542fbde2d8f2.putAll(this.soundCache);

         for (Entry<ResourceLocation, WeighedSoundEvents> local5_2_ma6e1542fbde2d8f2 : this.registry.entrySet()) {
            arg0_ma6e1542fbde2d8f2.put(local5_2_ma6e1542fbde2d8f2.getKey(), local5_2_ma6e1542fbde2d8f2.getValue());
            local5_2_ma6e1542fbde2d8f2.getValue().preloadIfRequired(arg2_ma6e1542fbde2d8f2);
         }
      }
   }
}
