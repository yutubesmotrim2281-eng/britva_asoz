package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Sets;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import java.util.Set;

public class EntityHealthFix extends DataFix {
   private static final Set<String> ENTITIES = Sets.newHashSet(
      "ArmorStand",
      "Bat",
      "Blaze",
      "CaveSpider",
      "Chicken",
      "Cow",
      "Creeper",
      "EnderDragon",
      "Enderman",
      "Endermite",
      "EntityHorse",
      "Ghast",
      "Giant",
      "Guardian",
      "LavaSlime",
      "MushroomCow",
      "Ozelot",
      "Pig",
      "PigZombie",
      "Rabbit",
      "Sheep",
      "Shulker",
      "Silverfish",
      "Skeleton",
      "Slime",
      "SnowMan",
      "Spider",
      "Squid",
      "Villager",
      "VillagerGolem",
      "Witch",
      "WitherBoss",
      "Wolf",
      "Zombie"
   );

   public Dynamic<?> fixTag(Dynamic<?> arg0_m5ffc723497707e05) {
      Optional<Number> local2_1_m5ffc723497707e05 = arg0_m5ffc723497707e05.get("HealF").asNumber().result();
      Optional<Number> local3_2_m5ffc723497707e05 = arg0_m5ffc723497707e05.get("Health").asNumber().result();
      float local4_3_m5ffc723497707e05;
      if (local2_1_m5ffc723497707e05.isPresent()) {
         local4_3_m5ffc723497707e05 = local2_1_m5ffc723497707e05.get().floatValue();
         arg0_m5ffc723497707e05 = arg0_m5ffc723497707e05.remove("HealF");
      } else {
         if (!local3_2_m5ffc723497707e05.isPresent()) {
            return arg0_m5ffc723497707e05;
         }

         local4_3_m5ffc723497707e05 = local3_2_m5ffc723497707e05.get().floatValue();
      }

      return arg0_m5ffc723497707e05.set("Health", arg0_m5ffc723497707e05.createFloat(local4_3_m5ffc723497707e05));
   }

   public EntityHealthFix(Schema arg0_m4974da4d805ddd35, boolean arg1_m4974da4d805ddd35) {
      super(arg0_m4974da4d805ddd35, arg1_m4974da4d805ddd35);
   }

   @Override
   public TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         "EntityHealthFix",
         this.getInputSchema().getType(References.ENTITY),
         arg0_m940330a1bd154240 -> arg0_m940330a1bd154240.update(DSL.remainderFinder(), this::fixTag)
      );
   }
}
