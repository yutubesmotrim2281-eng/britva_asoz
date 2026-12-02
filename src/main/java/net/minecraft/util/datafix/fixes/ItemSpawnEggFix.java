package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class ItemSpawnEggFix extends DataFix {
   private static final String[] ID_TO_ENTITY = DataFixUtils.make(new String[256], arg0_m7af8f34ee7e9968b -> {
      arg0_m7af8f34ee7e9968b[1] = "Item";
      arg0_m7af8f34ee7e9968b[2] = "XPOrb";
      arg0_m7af8f34ee7e9968b[7] = "ThrownEgg";
      arg0_m7af8f34ee7e9968b[8] = "LeashKnot";
      arg0_m7af8f34ee7e9968b[9] = "Painting";
      arg0_m7af8f34ee7e9968b[10] = "Arrow";
      arg0_m7af8f34ee7e9968b[11] = "Snowball";
      arg0_m7af8f34ee7e9968b[12] = "Fireball";
      arg0_m7af8f34ee7e9968b[13] = "SmallFireball";
      arg0_m7af8f34ee7e9968b[14] = "ThrownEnderpearl";
      arg0_m7af8f34ee7e9968b[15] = "EyeOfEnderSignal";
      arg0_m7af8f34ee7e9968b[16] = "ThrownPotion";
      arg0_m7af8f34ee7e9968b[17] = "ThrownExpBottle";
      arg0_m7af8f34ee7e9968b[18] = "ItemFrame";
      arg0_m7af8f34ee7e9968b[19] = "WitherSkull";
      arg0_m7af8f34ee7e9968b[20] = "PrimedTnt";
      arg0_m7af8f34ee7e9968b[21] = "FallingSand";
      arg0_m7af8f34ee7e9968b[22] = "FireworksRocketEntity";
      arg0_m7af8f34ee7e9968b[23] = "TippedArrow";
      arg0_m7af8f34ee7e9968b[24] = "SpectralArrow";
      arg0_m7af8f34ee7e9968b[25] = "ShulkerBullet";
      arg0_m7af8f34ee7e9968b[26] = "DragonFireball";
      arg0_m7af8f34ee7e9968b[30] = "ArmorStand";
      arg0_m7af8f34ee7e9968b[41] = "Boat";
      arg0_m7af8f34ee7e9968b[42] = "MinecartRideable";
      arg0_m7af8f34ee7e9968b[43] = "MinecartChest";
      arg0_m7af8f34ee7e9968b[44] = "MinecartFurnace";
      arg0_m7af8f34ee7e9968b[45] = "MinecartTNT";
      arg0_m7af8f34ee7e9968b[46] = "MinecartHopper";
      arg0_m7af8f34ee7e9968b[47] = "MinecartSpawner";
      arg0_m7af8f34ee7e9968b[40] = "MinecartCommandBlock";
      arg0_m7af8f34ee7e9968b[50] = "Creeper";
      arg0_m7af8f34ee7e9968b[51] = "Skeleton";
      arg0_m7af8f34ee7e9968b[52] = "Spider";
      arg0_m7af8f34ee7e9968b[53] = "Giant";
      arg0_m7af8f34ee7e9968b[54] = "Zombie";
      arg0_m7af8f34ee7e9968b[55] = "Slime";
      arg0_m7af8f34ee7e9968b[56] = "Ghast";
      arg0_m7af8f34ee7e9968b[57] = "PigZombie";
      arg0_m7af8f34ee7e9968b[58] = "Enderman";
      arg0_m7af8f34ee7e9968b[59] = "CaveSpider";
      arg0_m7af8f34ee7e9968b[60] = "Silverfish";
      arg0_m7af8f34ee7e9968b[61] = "Blaze";
      arg0_m7af8f34ee7e9968b[62] = "LavaSlime";
      arg0_m7af8f34ee7e9968b[63] = "EnderDragon";
      arg0_m7af8f34ee7e9968b[64] = "WitherBoss";
      arg0_m7af8f34ee7e9968b[65] = "Bat";
      arg0_m7af8f34ee7e9968b[66] = "Witch";
      arg0_m7af8f34ee7e9968b[67] = "Endermite";
      arg0_m7af8f34ee7e9968b[68] = "Guardian";
      arg0_m7af8f34ee7e9968b[69] = "Shulker";
      arg0_m7af8f34ee7e9968b[90] = "Pig";
      arg0_m7af8f34ee7e9968b[91] = "Sheep";
      arg0_m7af8f34ee7e9968b[92] = "Cow";
      arg0_m7af8f34ee7e9968b[93] = "Chicken";
      arg0_m7af8f34ee7e9968b[94] = "Squid";
      arg0_m7af8f34ee7e9968b[95] = "Wolf";
      arg0_m7af8f34ee7e9968b[96] = "MushroomCow";
      arg0_m7af8f34ee7e9968b[97] = "SnowMan";
      arg0_m7af8f34ee7e9968b[98] = "Ozelot";
      arg0_m7af8f34ee7e9968b[99] = "VillagerGolem";
      arg0_m7af8f34ee7e9968b[100] = "EntityHorse";
      arg0_m7af8f34ee7e9968b[101] = "Rabbit";
      arg0_m7af8f34ee7e9968b[120] = "Villager";
      arg0_m7af8f34ee7e9968b[200] = "EnderCrystal";
   });

   @Override
   public TypeRewriteRule makeRule() {
      Schema local1_1_m769d626745703d5e = this.getInputSchema();
      Type<?> local2_2_m769d626745703d5e = local1_1_m769d626745703d5e.getType(References.ITEM_STACK);
      OpticFinder<Pair<String, String>> local3_3_m769d626745703d5e = DSL.fieldFinder(
         "id", DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString())
      );
      OpticFinder<String> local4_4_m769d626745703d5e = DSL.fieldFinder("id", DSL.string());
      OpticFinder<?> local5_5_m769d626745703d5e = local2_2_m769d626745703d5e.findField("tag");
      OpticFinder<?> local6_6_m769d626745703d5e = local5_5_m769d626745703d5e.type().findField("EntityTag");
      OpticFinder<?> local7_7_m769d626745703d5e = DSL.typeFinder(local1_1_m769d626745703d5e.getTypeRaw(References.ENTITY));
      Type<?> local8_8_m769d626745703d5e = this.getOutputSchema().getTypeRaw(References.ENTITY);
      return this.fixTypeEverywhereTyped(
         "ItemSpawnEggFix",
         local2_2_m769d626745703d5e,
         arg6_m3237910826aba519 -> {
            Optional<Pair<String, String>> local7_1_m3237910826aba519 = arg6_m3237910826aba519.getOptional(local3_3_m769d626745703d5e);
            if (local7_1_m3237910826aba519.isPresent() && Objects.equals(local7_1_m3237910826aba519.get().getSecond(), "minecraft:spawn_egg")) {
               Dynamic<?> local8_2_m3237910826aba519 = arg6_m3237910826aba519.get(DSL.remainderFinder());
               short local9_3_m3237910826aba519 = local8_2_m3237910826aba519.get("Damage").asShort((short)0);
               Optional<? extends Typed<?>> local10_4_m3237910826aba519 = arg6_m3237910826aba519.getOptionalTyped(local5_5_m769d626745703d5e);
               Optional<? extends Typed<?>> local11_5_m3237910826aba519 = local10_4_m3237910826aba519.flatMap(
                  arg1_m1a46c7537ff247c7 -> arg1_m1a46c7537ff247c7.getOptionalTyped(local6_6_m769d626745703d5e)
               );
               Optional<? extends Typed<?>> local12_6_m3237910826aba519 = local11_5_m3237910826aba519.flatMap(
                  arg1_mcafc1386f72476b3 -> arg1_mcafc1386f72476b3.getOptionalTyped(local7_7_m769d626745703d5e)
               );
               Optional<String> local13_7_m3237910826aba519 = local12_6_m3237910826aba519.flatMap(
                  arg1_ma164078f4d34a892 -> arg1_ma164078f4d34a892.getOptional(local4_4_m769d626745703d5e)
               );
               Typed<?> local14_8_m3237910826aba519 = arg6_m3237910826aba519;
               String local15_9_m3237910826aba519 = ID_TO_ENTITY[local9_3_m3237910826aba519 & 0xFF];
               if (local15_9_m3237910826aba519 != null
                  && (local13_7_m3237910826aba519.isEmpty() || !Objects.equals(local13_7_m3237910826aba519.get(), local15_9_m3237910826aba519))) {
                  Typed<?> local16_11_m3237910826aba519 = arg6_m3237910826aba519.getOrCreateTyped(local5_5_m769d626745703d5e);
                  Typed<?> local17_12_m3237910826aba519 = local16_11_m3237910826aba519.getOrCreateTyped(local6_6_m769d626745703d5e);
                  Typed<?> local18_13_m3237910826aba519 = local17_12_m3237910826aba519.getOrCreateTyped(local7_7_m769d626745703d5e);
                  Dynamic<?> local19_14_m3237910826aba519 = local8_2_m3237910826aba519;
                  Typed<?> local20_15_m3237910826aba519 = Util.writeAndReadTypedOrThrow(
                     local18_13_m3237910826aba519,
                     local8_8_m769d626745703d5e,
                     arg2_m813afa14d81e1b5c -> arg2_m813afa14d81e1b5c.set("id", local19_14_m3237910826aba519.createString(local15_9_m3237910826aba519))
                  );
                  local14_8_m3237910826aba519 = arg6_m3237910826aba519.set(
                     local5_5_m769d626745703d5e,
                     local16_11_m3237910826aba519.set(
                        local6_6_m769d626745703d5e, local17_12_m3237910826aba519.set(local7_7_m769d626745703d5e, local20_15_m3237910826aba519)
                     )
                  );
               }

               if (local9_3_m3237910826aba519 != 0) {
                  local8_2_m3237910826aba519 = local8_2_m3237910826aba519.set("Damage", local8_2_m3237910826aba519.createShort((short)0));
                  local14_8_m3237910826aba519 = local14_8_m3237910826aba519.set(DSL.remainderFinder(), local8_2_m3237910826aba519);
               }

               return local14_8_m3237910826aba519;
            } else {
               return arg6_m3237910826aba519;
            }
         }
      );
   }

   public ItemSpawnEggFix(Schema arg0_m3ffdddc492cb9273, boolean arg1_m3ffdddc492cb9273) {
      super(arg0_m3ffdddc492cb9273, arg1_m3ffdddc492cb9273);
   }
}
