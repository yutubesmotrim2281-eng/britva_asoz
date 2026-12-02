package britva.client.audio.equalizer;

public enum EqualizerBand {
   HZ31("31", 31.0F),
   HZ63("63", 63.0F),
   HZ125("125", 125.0F),
   HZ250("250", 250.0F),
   HZ500("500", 500.0F),
   HZ1K("1k", 1000.0F),
   HZ2K("2k", 2000.0F),
   HZ4K("4k", 4000.0F),
   HZ8K("8k", 8000.0F),
   HZ16K("16k", 16000.0F);

   public static final EqualizerBand[] BANDS = values();
   public static final int COUNT = BANDS.length;
   public final String label;
   public final float frequency;

   EqualizerBand(String label, float frequency) {
      this.label = label;
      this.frequency = frequency;
   }
}
