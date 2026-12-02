package britva.client.audio.equalizer;

import java.util.ArrayList;
import java.util.List;

public final class EqualizerPresets {
   private static final List<EqualizerPreset> PRESETS = createPresets();
   private static final String FLAT_NAME = "Плоский";
   private static final String BASS_NAME = "Бас";
   private static final float BASS_PREAMP = 0.85F;
   private static final float BASS_HZ31_GAIN = 6.0F;
   private static final float BASS_HZ63_GAIN = 5.0F;
   private static final float BASS_HZ125_GAIN = 3.0F;
   private static final float BASS_HZ2K_GAIN = -1.0F;
   private static final float BASS_HZ4K_GAIN = -2.0F;
   private static final float BASS_HZ8K_GAIN = -2.0F;
   private static final float BASS_HZ16K_GAIN = -1.0F;
   private static final String BASS_BOOST_NAME = "Басок";
   private static final float BASS_BOOST_PREAMP = 0.8F;
   private static final float BASS_BOOST_HZ31_GAIN = 10.0F;
   private static final float BASS_BOOST_HZ63_GAIN = 9.0F;
   private static final float BASS_BOOST_HZ125_GAIN = 6.0F;
   private static final float BASS_BOOST_HZ2K_GAIN = -1.0F;
   private static final float BASS_BOOST_HZ4K_GAIN = -2.0F;
   private static final float BASS_BOOST_HZ8K_GAIN = -2.0F;
   private static final float BASS_BOOST_HZ16K_GAIN = -1.0F;
   private static final String RADAR_NAME = "Радар";
   private static final float RADAR_PREAMP = 0.8F;
   private static final float RADAR_HZ31_GAIN = -8.0F;
   private static final float RADAR_HZ63_GAIN = -8.0F;
   private static final float RADAR_HZ125_GAIN = -6.0F;
   private static final float RADAR_HZ250_GAIN = -2.0F;
   private static final float RADAR_HZ1K_GAIN = 4.0F;
   private static final float RADAR_HZ2K_GAIN = 8.0F;
   private static final float RADAR_HZ4K_GAIN = 7.0F;
   private static final float RADAR_HZ8K_GAIN = 4.0F;
   private static final String SLEDGEHAMMER_NAME = "Кувалда";
   private static final float SLEDGEHAMMER_PREAMP = 0.85F;
   private static final float SLEDGEHAMMER_HZ31_GAIN = 3.0F;
   private static final float SLEDGEHAMMER_HZ63_GAIN = 5.0F;
   private static final float SLEDGEHAMMER_HZ125_GAIN = 4.0F;
   private static final float SLEDGEHAMMER_HZ500_GAIN = -2.0F;
   private static final float SLEDGEHAMMER_HZ1K_GAIN = -1.0F;
   private static final float SLEDGEHAMMER_HZ2K_GAIN = 3.0F;
   private static final float SLEDGEHAMMER_HZ4K_GAIN = 5.0F;
   private static final float SLEDGEHAMMER_HZ16K_GAIN = -2.0F;
   private static final String CRYSTAL_NAME = "Хрусталь";
   private static final float CRYSTAL_PREAMP = 0.85F;
   private static final float CRYSTAL_HZ31_GAIN = -6.0F;
   private static final float CRYSTAL_HZ63_GAIN = -5.0F;
   private static final float CRYSTAL_HZ125_GAIN = -3.0F;
   private static final float CRYSTAL_HZ250_GAIN = -1.0F;
   private static final float CRYSTAL_HZ2K_GAIN = 3.0F;
   private static final float CRYSTAL_HZ4K_GAIN = 5.0F;
   private static final float CRYSTAL_HZ8K_GAIN = 7.0F;
   private static final float CRYSTAL_HZ16K_GAIN = 9.0F;
   private static final String RADIO_NAME = "Рация";
   private static final float RADIO_HZ31_GAIN = -12.0F;
   private static final float RADIO_HZ63_GAIN = -12.0F;
   private static final float RADIO_HZ125_GAIN = -10.0F;
   private static final float RADIO_HZ250_GAIN = -4.0F;
   private static final float RADIO_HZ500_GAIN = 4.0F;
   private static final float RADIO_HZ1K_GAIN = 6.0F;
   private static final float RADIO_HZ2K_GAIN = 4.0F;
   private static final float RADIO_HZ4K_GAIN = -6.0F;
   private static final float RADIO_HZ8K_GAIN = -12.0F;
   private static final float RADIO_HZ16K_GAIN = -12.0F;
   private static final String CAVE_NAME = "Пещера";
   private static final float CAVE_PREAMP = 0.9F;
   private static final float CAVE_HZ63_GAIN = 4.0F;
   private static final float CAVE_HZ125_GAIN = 3.0F;
   private static final float CAVE_HZ500_GAIN = -2.0F;
   private static final float CAVE_HZ1K_GAIN = -5.0F;
   private static final float CAVE_HZ2K_GAIN = -9.0F;
   private static final float CAVE_HZ4K_GAIN = -12.0F;
   private static final float CAVE_HZ8K_GAIN = -12.0F;
   private static final float CAVE_HZ16K_GAIN = -12.0F;

   public static boolean contains(String name) {
      return get(name) != null;
   }

   private static EqualizerPreset create(String name, float preamp, float... gains) {
      EqualizerProfile profile = EqualizerProfile.createDefault();

      for (EqualizerBand band : EqualizerBand.BANDS) {
         if (band.ordinal() < gains.length) {
            profile.setGain(band, gains[band.ordinal()]);
         }
      }

      profile.preamp = preamp;
      return EqualizerPreset.of(name, profile, true);
   }

   private EqualizerPresets() {
   }

   public static EqualizerPreset get(String name) {
      if (name == null) {
         return null;
      }

      String trimmedName = name.trim();

      for (EqualizerPreset preset : PRESETS) {
         if (preset.name().equalsIgnoreCase(trimmedName)) {
            return preset;
         }
      }

      return null;
   }

   private static List<EqualizerPreset> createPresets() {
      List<EqualizerPreset> presets = new ArrayList<>();
      presets.add(create(FLAT_NAME, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      presets.add(create(BASS_NAME, BASS_PREAMP, BASS_HZ31_GAIN, BASS_HZ63_GAIN, BASS_HZ125_GAIN, 1.0F, 0.0F, 0.0F, BASS_HZ2K_GAIN, BASS_HZ4K_GAIN, BASS_HZ8K_GAIN, BASS_HZ16K_GAIN));
      presets.add(create(BASS_BOOST_NAME, BASS_BOOST_PREAMP, BASS_BOOST_HZ31_GAIN, BASS_BOOST_HZ63_GAIN, BASS_BOOST_HZ125_GAIN, 2.0F, 0.0F, 0.0F, BASS_BOOST_HZ2K_GAIN, BASS_BOOST_HZ4K_GAIN, BASS_BOOST_HZ8K_GAIN, BASS_BOOST_HZ16K_GAIN));
      presets.add(create(RADAR_NAME, RADAR_PREAMP, RADAR_HZ31_GAIN, RADAR_HZ63_GAIN, RADAR_HZ125_GAIN, RADAR_HZ250_GAIN, 0.0F, RADAR_HZ1K_GAIN, RADAR_HZ2K_GAIN, RADAR_HZ4K_GAIN, RADAR_HZ8K_GAIN, 1.0F));
      presets.add(create(SLEDGEHAMMER_NAME, SLEDGEHAMMER_PREAMP, SLEDGEHAMMER_HZ31_GAIN, SLEDGEHAMMER_HZ63_GAIN, SLEDGEHAMMER_HZ125_GAIN, 1.0F, SLEDGEHAMMER_HZ500_GAIN, SLEDGEHAMMER_HZ1K_GAIN, SLEDGEHAMMER_HZ2K_GAIN, SLEDGEHAMMER_HZ4K_GAIN, 1.0F, SLEDGEHAMMER_HZ16K_GAIN));
      presets.add(create(CRYSTAL_NAME, CRYSTAL_PREAMP, CRYSTAL_HZ31_GAIN, CRYSTAL_HZ63_GAIN, CRYSTAL_HZ125_GAIN, CRYSTAL_HZ250_GAIN, 0.0F, 1.0F, CRYSTAL_HZ2K_GAIN, CRYSTAL_HZ4K_GAIN, CRYSTAL_HZ8K_GAIN, CRYSTAL_HZ16K_GAIN));
      presets.add(create(RADIO_NAME, 1.0F, RADIO_HZ31_GAIN, RADIO_HZ63_GAIN, RADIO_HZ125_GAIN, RADIO_HZ250_GAIN, RADIO_HZ500_GAIN, RADIO_HZ1K_GAIN, RADIO_HZ2K_GAIN, RADIO_HZ4K_GAIN, RADIO_HZ8K_GAIN, RADIO_HZ16K_GAIN));
      presets.add(create(CAVE_NAME, CAVE_PREAMP, 2.0F, CAVE_HZ63_GAIN, CAVE_HZ125_GAIN, 1.0F, CAVE_HZ500_GAIN, CAVE_HZ1K_GAIN, CAVE_HZ2K_GAIN, CAVE_HZ4K_GAIN, CAVE_HZ8K_GAIN, CAVE_HZ16K_GAIN));
      return List.copyOf(presets);
   }

   public static List<EqualizerPreset> getAll() {
      return PRESETS;
   }
}
