package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Map;

public class BannerPatternFormatFix extends NamedEntityFix {
   private static final Map<String, String> PATTERN_ID_MAP = Map.ofEntries(
      Map.entry("b", "minecraft:base"),
      Map.entry("bl", "minecraft:square_bottom_left"),
      Map.entry("br", "minecraft:square_bottom_right"),
      Map.entry("tl", "minecraft:square_top_left"),
      Map.entry("tr", "minecraft:square_top_right"),
      Map.entry("bs", "minecraft:stripe_bottom"),
      Map.entry("ts", "minecraft:stripe_top"),
      Map.entry("ls", "minecraft:stripe_left"),
      Map.entry("rs", "minecraft:stripe_right"),
      Map.entry("cs", "minecraft:stripe_center"),
      Map.entry("ms", "minecraft:stripe_middle"),
      Map.entry("drs", "minecraft:stripe_downright"),
      Map.entry("dls", "minecraft:stripe_downleft"),
      Map.entry("ss", "minecraft:small_stripes"),
      Map.entry("cr", "minecraft:cross"),
      Map.entry("sc", "minecraft:straight_cross"),
      Map.entry("bt", "minecraft:triangle_bottom"),
      Map.entry("tt", "minecraft:triangle_top"),
      Map.entry("bts", "minecraft:triangles_bottom"),
      Map.entry("tts", "minecraft:triangles_top"),
      Map.entry("ld", "minecraft:diagonal_left"),
      Map.entry("rd", "minecraft:diagonal_up_right"),
      Map.entry("lud", "minecraft:diagonal_up_left"),
      Map.entry("rud", "minecraft:diagonal_right"),
      Map.entry("mc", "minecraft:circle"),
      Map.entry("mr", "minecraft:rhombus"),
      Map.entry("vh", "minecraft:half_vertical"),
      Map.entry("hh", "minecraft:half_horizontal"),
      Map.entry("vhr", "minecraft:half_vertical_right"),
      Map.entry("hhb", "minecraft:half_horizontal_bottom"),
      Map.entry("bo", "minecraft:border"),
      Map.entry("cbo", "minecraft:curly_border"),
      Map.entry("gra", "minecraft:gradient"),
      Map.entry("gru", "minecraft:gradient_up"),
      Map.entry("bri", "minecraft:bricks"),
      Map.entry("glb", "minecraft:globe"),
      Map.entry("cre", "minecraft:creeper"),
      Map.entry("sku", "minecraft:skull"),
      Map.entry("flo", "minecraft:flower"),
      Map.entry("moj", "minecraft:mojang"),
      Map.entry("pig", "minecraft:piglin")
   );

   @Override
   protected Typed<?> fix(Typed<?> arg0_mc9934756383f695c) {
      return arg0_mc9934756383f695c.update(DSL.remainderFinder(), BannerPatternFormatFix::fixTag);
   }

   public BannerPatternFormatFix(Schema arg0_m91e048835886cc5a) {
      super(arg0_m91e048835886cc5a, false, "BannerPatternFormatFix", References.BLOCK_ENTITY, "minecraft:banner");
   }

   public static String fixColor(int arg0_m1bfa7936c687e393) {
      return switch (arg0_m1bfa7936c687e393) {
         case 1 -> "orange";
         case 2 -> "magenta";
         case 3 -> "light_blue";
         case 4 -> "yellow";
         case 5 -> "lime";
         case 6 -> "pink";
         case 7 -> "gray";
         case 8 -> "light_gray";
         case 9 -> "cyan";
         case 10 -> "purple";
         case 11 -> "blue";
         case 12 -> "brown";
         case 13 -> "green";
         case 14 -> "red";
         case 15 -> "black";
         default -> "white";
      };
   }

   private static Dynamic<?> fixLayer(Dynamic<?> arg0_me24296fd3e4cb662) {
      arg0_me24296fd3e4cb662 = arg0_me24296fd3e4cb662.renameAndFixField(
         "Pattern",
         "pattern",
         arg0_m98cb41c78c46a97e -> DataFixUtils.orElse(
            arg0_m98cb41c78c46a97e.asString()
               .map(arg0_mccc986bd26f88934 -> PATTERN_ID_MAP.getOrDefault(arg0_mccc986bd26f88934, arg0_mccc986bd26f88934))
               .map(arg0_m98cb41c78c46a97e::createString)
               .result(),
            arg0_m98cb41c78c46a97e
         )
      );
      arg0_me24296fd3e4cb662 = arg0_me24296fd3e4cb662.set("color", arg0_me24296fd3e4cb662.createString(fixColor(arg0_me24296fd3e4cb662.get("Color").asInt(0))));
      return arg0_me24296fd3e4cb662.remove("Color");
   }

   private static Dynamic<?> fixTag(Dynamic<?> arg0_m9415d230a80f107e) {
      return arg0_m9415d230a80f107e.renameAndFixField(
         "Patterns",
         "patterns",
         arg0_m9a554f936fdcecfd -> arg0_m9a554f936fdcecfd.createList(arg0_m9a554f936fdcecfd.asStream().map(BannerPatternFormatFix::fixLayer))
      );
   }
}
