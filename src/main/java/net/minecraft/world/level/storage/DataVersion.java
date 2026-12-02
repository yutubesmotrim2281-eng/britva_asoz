package net.minecraft.world.level.storage;

public class DataVersion {
   private final int version;
   private final String series;
   public static String MAIN_SERIES = "main";

   public String getSeries() {
      return this.series;
   }

   public DataVersion(int arg0_mc2dd56ae6b5c2f1e) {
      this(arg0_mc2dd56ae6b5c2f1e, MAIN_SERIES);
   }

   public DataVersion(int arg0_md0ba71a224ad0cc4, String arg1_md0ba71a224ad0cc4) {
      this.version = arg0_md0ba71a224ad0cc4;
      this.series = arg1_md0ba71a224ad0cc4;
   }

   public boolean isSideSeries() {
      return !this.series.equals(MAIN_SERIES);
   }

   public boolean isCompatible(DataVersion arg0_mf801fb95153d8aa6) {
      return this.getSeries().equals(arg0_mf801fb95153d8aa6.getSeries());
   }

   public int getVersion() {
      return this.version;
   }
}
