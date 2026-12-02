package sg;

import britva.client.audio.equalizer.EqualizerBand;
import britva.client.audio.equalizer.EqualizerProfile;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.openal.ALCapabilities;
import org.lwjgl.openal.EXTEfx;

public final class OpenAlEqualizer {
   private static final int рщ = 6;
   private static final float[] LOW_CUTOFFS_HZ = new float[]{
      sg.OpenAlEqualizer.LOW_CUTOFF_0_HZ, sg.OpenAlEqualizer.LOW_CUTOFF_1_HZ, sg.OpenAlEqualizer.LOW_CUTOFF_2_HZ, sg.OpenAlEqualizer.LOW_CUTOFF_3_HZ, sg.OpenAlEqualizer.LOW_CUTOFF_4_HZ, sg.OpenAlEqualizer.LOW_CUTOFF_5_HZ
   };
   private static final float[] LOW_BAND_COEFFICIENTS = new float[]{sg.OpenAlEqualizer.LOW_31HZ_COEFFICIENT, sg.OpenAlEqualizer.LOW_63HZ_COEFFICIENT, sg.OpenAlEqualizer.LOW_125HZ_COEFFICIENT};
   private static final float[] MID1_CENTERS_HZ = new float[]{
      sg.OpenAlEqualizer.MID1_CENTER_0_HZ, sg.OpenAlEqualizer.MID1_CENTER_1_HZ, sg.OpenAlEqualizer.MID1_CENTER_2_HZ, sg.OpenAlEqualizer.MID1_CENTER_3_HZ, sg.OpenAlEqualizer.MID1_CENTER_4_HZ, sg.OpenAlEqualizer.MID1_CENTER_5_HZ
   };
   private static final float[] MID2_CENTERS_HZ = new float[]{
      sg.OpenAlEqualizer.MID2_CENTER_0_HZ, sg.OpenAlEqualizer.MID2_CENTER_1_HZ, sg.OpenAlEqualizer.MID2_CENTER_2_HZ, sg.OpenAlEqualizer.MID2_CENTER_3_HZ, sg.OpenAlEqualizer.MID2_CENTER_4_HZ, sg.OpenAlEqualizer.MID2_CENTER_5_HZ
   };
   private static final float н_ = 12000.0F;
   private static final float нм = 1.23F;
   private static final Object LOCK = new Object();
   private static final Set<Integer> sources = new LinkedHashSet<>();
   private static boolean initialized;
   private static boolean unsupported;
   private static String error = "";
   private static final int[] effectSlots = new int[6];
   private static final int[] effects = new int[6];
   private static int directFilter;
   private static boolean enabled;
   private static final EqualizerProfile profile = EqualizerProfile.createDefault();
   private static final String NO_EFX_ERROR = "звуковое устройство не умеет EFX";
   private static final String NO_CHAIN_ERROR = "драйвер звука не умеет цепочку эффектов";
   private static final String SLOT_ALLOCATION_ERROR = "звуковое устройство не дало слоты эффектов";
   private static final int EFFECT_TYPE_PARAMETER = 32769;
   private static final String NO_EQUALIZER_ERROR = "драйвер не поддерживает эффект эквалайзера";
   private static final String CHAIN_LINK_ERROR = "драйвер не дал сцепить эффекты";
   private static final int FILTER_TYPE_PARAMETER = 32769;
   private static final String DIRECT_FILTER_ERROR = "драйвер не дал фильтр прямого пути";
   private static final float HIGH_BAND_COEFFICIENT = 1.23F;
   private static final float HIGH_CUTOFF_HZ = 12000.0F;
   private static final int ATTACH_AUXILIARY_SEND_PARAMETER = 131078;
   private static final int ATTACH_DIRECT_FILTER_PARAMETER = 131077;
   private static final int ATTACH_SEND_GAIN_AUTO_PARAMETER = 131080;
   private static final int DETACH_AUXILIARY_SEND_PARAMETER = 131078;
   private static final int DETACH_DIRECT_FILTER_PARAMETER = 131077;
   private static final int DETACH_SEND_GAIN_AUTO_PARAMETER = 131080;
   private static final double DECIBEL_BASE = 10.0;
   private static final double DECIBEL_DIVISOR = 20.0;
   private static final float MIN_GAIN = 0.126F;
   private static final float MAX_GAIN = 7.943F;
   private static final float LOW_CUTOFF_0_HZ = 50.0F;
   private static final float LOW_CUTOFF_1_HZ = 50.0F;
   private static final float LOW_CUTOFF_2_HZ = 90.0F;
   private static final float LOW_CUTOFF_3_HZ = 90.0F;
   private static final float LOW_CUTOFF_4_HZ = 180.0F;
   private static final float LOW_CUTOFF_5_HZ = 180.0F;
   private static final float LOW_31HZ_COEFFICIENT = 1.27F;
   private static final float LOW_63HZ_COEFFICIENT = 2.79F;
   private static final float LOW_125HZ_COEFFICIENT = 2.4F;
   private static final float MID1_CENTER_0_HZ = 250.0F;
   private static final float MID1_CENTER_1_HZ = 500.0F;
   private static final float MID1_CENTER_2_HZ = 1000.0F;
   private static final float MID1_CENTER_3_HZ = 2000.0F;
   private static final float MID1_CENTER_4_HZ = 250.0F;
   private static final float MID1_CENTER_5_HZ = 250.0F;
   private static final float MID2_CENTER_0_HZ = 4000.0F;
   private static final float MID2_CENTER_1_HZ = 8000.0F;
   private static final float MID2_CENTER_2_HZ = 4000.0F;
   private static final float MID2_CENTER_3_HZ = 4000.0F;
   private static final float MID2_CENTER_4_HZ = 4000.0F;
   private static final float MID2_CENTER_5_HZ = 4000.0F;

   public static void updateProfile(EqualizerProfile newProfile) {
      synchronized (LOCK) {
         profile.copyFrom(newProfile);
         if (enabled && initialized) {
            applyProfile();
         }
      }
   }

   public static void cleanup() {
      synchronized (LOCK) {
         sources.clear();
         if (initialized) {
            try {
               for (int stage = 0; stage < 6; stage++) {
                  EXTEfx.alAuxiliaryEffectSloti(effectSlots[stage], 1, 0);
                  EXTEfx.alDeleteAuxiliaryEffectSlots(effectSlots[stage]);
                  EXTEfx.alDeleteEffects(effects[stage]);
               }

               EXTEfx.alDeleteFilters(directFilter);
               AL10.alGetError();
            } catch (Throwable var3) {
            }
         }

         initialized = false;
         Arrays.fill(effectSlots, 0);
         Arrays.fill(effects, 0);
         directFilter = 0;
      }
   }

   private static boolean ensureActive() {
      if (initialized) {
         return true;
      }

      if (!initializeEffects()) {
         return false;
      }

      applyProfile();
      configureAllSources(true);
      return true;
   }

   private static boolean initializeEffects() {
      if (initialized) {
         return true;
      }

      if (unsupported) {
         return false;
      }

      try {
         ALCapabilities capabilities = AL.getCapabilities();
         if (capabilities == null) {
            return false;
         }

         if (!capabilities.ALC_EXT_EFX) {
            return markUnsupported(NO_EFX_ERROR);
         }

         if (!capabilities.AL_SOFT_effect_target) {
            return markUnsupported(NO_CHAIN_ERROR);
         }

         AL10.alGetError();

         for (int stage = 0; stage < 6; stage++) {
            effectSlots[stage] = EXTEfx.alGenAuxiliaryEffectSlots();
            effects[stage] = EXTEfx.alGenEffects();
         }

         directFilter = EXTEfx.alGenFilters();
         if (AL10.alGetError() != 0) {
            return markUnsupported(SLOT_ALLOCATION_ERROR);
         }

         for (int stage = 0; stage < 6; stage++) {
            EXTEfx.alEffecti(effects[stage], EFFECT_TYPE_PARAMETER, 12);
         }

         if (AL10.alGetError() != 0) {
            return markUnsupported(NO_EQUALIZER_ERROR);
         }

         for (int stage = 0; stage < 5; stage++) {
            EXTEfx.alAuxiliaryEffectSloti(effectSlots[stage], 6556, effectSlots[stage + 1]);
         }

         if (AL10.alGetError() != 0) {
            return markUnsupported(CHAIN_LINK_ERROR);
         }

         EXTEfx.alFilteri(directFilter, FILTER_TYPE_PARAMETER, 1);
         EXTEfx.alFilterf(directFilter, 1, 0.0F);
         EXTEfx.alFilterf(directFilter, 2, 0.0F);
         if (AL10.alGetError() != 0) {
            return markUnsupported(DIRECT_FILTER_ERROR);
         }

         initialized = true;
         return true;
      } catch (Throwable ignored) {
         initialized = false;
         return false;
      }
   }

   private static float decibelsToGain(float decibels) {
      if (!Float.isFinite(decibels)) {
         return 1.0F;
      }

      float gain = (float)Math.pow(DECIBEL_BASE, decibels / DECIBEL_DIVISOR);
      return Math.max(MIN_GAIN, Math.min(MAX_GAIN, gain));
   }

   private static void configureSource(int source, boolean attach) {
      try {
         if (attach) {
            AL11.alSource3i(source, ATTACH_AUXILIARY_SEND_PARAMETER, effectSlots[0], 0, 0);
            AL10.alSourcei(source, ATTACH_DIRECT_FILTER_PARAMETER, directFilter);
            AL10.alSourcef(source, ATTACH_SEND_GAIN_AUTO_PARAMETER, 1.0F);
         } else {
            AL11.alSource3i(source, DETACH_AUXILIARY_SEND_PARAMETER, 0, 0, 0);
            AL10.alSourcei(source, DETACH_DIRECT_FILTER_PARAMETER, 0);
            AL10.alSourcef(source, DETACH_SEND_GAIN_AUTO_PARAMETER, 0.0F);
         }

         AL10.alGetError();
      } catch (Throwable var3) {
      }
   }

   private static boolean markUnsupported(String message) {
      unsupported = true;
      initialized = false;
      error = message;
      return false;
   }

   private OpenAlEqualizer() {
   }

   public static void registerSource(int source) {
      synchronized (LOCK) {
         sources.add(source);
         if (enabled) {
            if (ensureActive()) {
               configureSource(source, true);
            }
         }
      }
   }

   public static void disable() {
      synchronized (LOCK) {
         if (enabled) {
            enabled = false;
            if (initialized) {
               configureAllSources(false);
            }
         }
      }
   }

   public static void unregisterSource(int source) {
      synchronized (LOCK) {
         sources.remove(source);
      }
   }

   private static void applyProfile() {
      try {
         float lowestBandDb = LOW_BAND_COEFFICIENTS[0] * profile.getGain(EqualizerBand.HZ31) - LOW_BAND_COEFFICIENTS[1] * profile.getGain(EqualizerBand.HZ63);
         float lowBandDb = LOW_BAND_COEFFICIENTS[1] * profile.getGain(EqualizerBand.HZ63) - LOW_BAND_COEFFICIENTS[2] * profile.getGain(EqualizerBand.HZ125);
         float upperLowBandDb = LOW_BAND_COEFFICIENTS[2] * profile.getGain(EqualizerBand.HZ125);
         float[] lowGainsDb = new float[]{
            lowestBandDb / 2.0F,
            lowestBandDb / 2.0F,
            lowBandDb / 2.0F,
            lowBandDb / 2.0F,
            upperLowBandDb / 2.0F,
            upperLowBandDb / 2.0F
         };
         float[] mid1GainsDb = new float[]{
            profile.getGain(EqualizerBand.HZ250), profile.getGain(EqualizerBand.HZ500), profile.getGain(EqualizerBand.HZ1K), profile.getGain(EqualizerBand.HZ2K), 0.0F, 0.0F
         };
         float[] mid2GainsDb = new float[]{profile.getGain(EqualizerBand.HZ4K), profile.getGain(EqualizerBand.HZ8K), 0.0F, 0.0F, 0.0F, 0.0F};
         float highGainDb = HIGH_BAND_COEFFICIENT * profile.getGain(EqualizerBand.HZ16K);

         for (int stage = 0; stage < 6; stage++) {
            int effect = effects[stage];
            EXTEfx.alEffectf(effect, 2, LOW_CUTOFFS_HZ[stage]);
            EXTEfx.alEffectf(effect, 1, decibelsToGain(lowGainsDb[stage]));
            EXTEfx.alEffectf(effect, 4, MID1_CENTERS_HZ[stage]);
            EXTEfx.alEffectf(effect, 5, 1.0F);
            EXTEfx.alEffectf(effect, 3, decibelsToGain(mid1GainsDb[stage]));
            EXTEfx.alEffectf(effect, 7, MID2_CENTERS_HZ[stage]);
            EXTEfx.alEffectf(effect, 8, 1.0F);
            EXTEfx.alEffectf(effect, 6, decibelsToGain(mid2GainsDb[stage]));
            EXTEfx.alEffectf(effect, 10, HIGH_CUTOFF_HZ);
            EXTEfx.alEffectf(effect, 9, decibelsToGain(stage == 0 ? highGainDb : 0.0F));
            EXTEfx.alAuxiliaryEffectSloti(effectSlots[stage], 1, effects[stage]);
            EXTEfx.alAuxiliaryEffectSlotf(effectSlots[stage], 2, stage == 0 ? Math.max(0.0F, Math.min(1.0F, profile.preamp)) : 1.0F);
         }

         AL10.alGetError();
      } catch (Throwable failure) {
         error = "OpenAL: " + failure;
      }
   }

   public static boolean isActive() {
      synchronized (LOCK) {
         return enabled && initialized;
      }
   }

   public static boolean enable(EqualizerProfile newProfile) {
      synchronized (LOCK) {
         profile.copyFrom(newProfile);
         enabled = true;
         ensureActive();
         if (unsupported) {
            enabled = false;
            return false;
         } else {
            return true;
         }
      }
   }

   public static String errorMessage() {
      synchronized (LOCK) {
         return unsupported ? error : "";
      }
   }

   private static void configureAllSources(boolean attach) {
      for (Integer source : sources) {
         configureSource(source, attach);
      }
   }
}
