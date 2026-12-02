package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;

public class GoatHornIdFix extends ItemStackTagFix {
   private static final String[] INSTRUMENTS = new String[]{
      "minecraft:ponder_goat_horn",
      "minecraft:sing_goat_horn",
      "minecraft:seek_goat_horn",
      "minecraft:feel_goat_horn",
      "minecraft:admire_goat_horn",
      "minecraft:call_goat_horn",
      "minecraft:yearn_goat_horn",
      "minecraft:dream_goat_horn"
   };

   public GoatHornIdFix(Schema arg0_maaf1c7ac44268842) {
      super(arg0_maaf1c7ac44268842, "GoatHornIdFix", arg0_mc1a2ec4c133e52d0 -> arg0_mc1a2ec4c133e52d0.equals("minecraft:goat_horn"));
   }

   @Override
   protected <T> Dynamic<T> fixItemStackTag(Dynamic<T> arg0_m8b3a29c1a4882b43) {
      int local2_1_m8b3a29c1a4882b43 = arg0_m8b3a29c1a4882b43.get("SoundVariant").asInt(0);
      String local3_4_m8b3a29c1a4882b43 = INSTRUMENTS[local2_1_m8b3a29c1a4882b43 >= 0 && local2_1_m8b3a29c1a4882b43 < INSTRUMENTS.length
         ? local2_1_m8b3a29c1a4882b43
         : 0];
      return arg0_m8b3a29c1a4882b43.remove("SoundVariant").set("instrument", arg0_m8b3a29c1a4882b43.createString(local3_4_m8b3a29c1a4882b43));
   }
}
