package sg;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

public enum MenuWorldSeason {
   SPRING("Весна", Biomes.CHERRY_GROVE, 0.0F),
   SUMMER("Лето", null, 0.0F),
   AUTUMN("Осень", Biomes.BADLANDS, 0.0F),
   WINTER("Зима", Biomes.SNOWY_PLAINS, 1.0F);

   private static final sg.MenuWorldSeason[] SEASONS = values();
   private final String displayName;
   final ResourceKey<Biome> replacementBiome;
   final float winterFactor;

   MenuWorldSeason(String displayName, ResourceKey<Biome> replacementBiome, float winterFactor) {
      this.displayName = displayName;
      this.replacementBiome = replacementBiome;
      this.winterFactor = winterFactor;
   }

   public String displayName() {
      return this.displayName;
   }

   public sg.MenuWorldSeason next() {
      return SEASONS[(this.ordinal() + 1) % SEASONS.length];
   }
}
