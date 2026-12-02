package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TaggedChoice.TaggedChoiceType;
import java.util.Map;

public class EntityIdFix extends DataFix {
   private static final Map<String, String> ID_MAP = DataFixUtils.make(Maps.newHashMap(), arg0_m217917c5f42eec1e -> {
      arg0_m217917c5f42eec1e.put("AreaEffectCloud", "minecraft:area_effect_cloud");
      arg0_m217917c5f42eec1e.put("ArmorStand", "minecraft:armor_stand");
      arg0_m217917c5f42eec1e.put("Arrow", "minecraft:arrow");
      arg0_m217917c5f42eec1e.put("Bat", "minecraft:bat");
      arg0_m217917c5f42eec1e.put("Blaze", "minecraft:blaze");
      arg0_m217917c5f42eec1e.put("Boat", "minecraft:boat");
      arg0_m217917c5f42eec1e.put("CaveSpider", "minecraft:cave_spider");
      arg0_m217917c5f42eec1e.put("Chicken", "minecraft:chicken");
      arg0_m217917c5f42eec1e.put("Cow", "minecraft:cow");
      arg0_m217917c5f42eec1e.put("Creeper", "minecraft:creeper");
      arg0_m217917c5f42eec1e.put("Donkey", "minecraft:donkey");
      arg0_m217917c5f42eec1e.put("DragonFireball", "minecraft:dragon_fireball");
      arg0_m217917c5f42eec1e.put("ElderGuardian", "minecraft:elder_guardian");
      arg0_m217917c5f42eec1e.put("EnderCrystal", "minecraft:ender_crystal");
      arg0_m217917c5f42eec1e.put("EnderDragon", "minecraft:ender_dragon");
      arg0_m217917c5f42eec1e.put("Enderman", "minecraft:enderman");
      arg0_m217917c5f42eec1e.put("Endermite", "minecraft:endermite");
      arg0_m217917c5f42eec1e.put("EyeOfEnderSignal", "minecraft:eye_of_ender_signal");
      arg0_m217917c5f42eec1e.put("FallingSand", "minecraft:falling_block");
      arg0_m217917c5f42eec1e.put("Fireball", "minecraft:fireball");
      arg0_m217917c5f42eec1e.put("FireworksRocketEntity", "minecraft:fireworks_rocket");
      arg0_m217917c5f42eec1e.put("Ghast", "minecraft:ghast");
      arg0_m217917c5f42eec1e.put("Giant", "minecraft:giant");
      arg0_m217917c5f42eec1e.put("Guardian", "minecraft:guardian");
      arg0_m217917c5f42eec1e.put("Horse", "minecraft:horse");
      arg0_m217917c5f42eec1e.put("Husk", "minecraft:husk");
      arg0_m217917c5f42eec1e.put("Item", "minecraft:item");
      arg0_m217917c5f42eec1e.put("ItemFrame", "minecraft:item_frame");
      arg0_m217917c5f42eec1e.put("LavaSlime", "minecraft:magma_cube");
      arg0_m217917c5f42eec1e.put("LeashKnot", "minecraft:leash_knot");
      arg0_m217917c5f42eec1e.put("MinecartChest", "minecraft:chest_minecart");
      arg0_m217917c5f42eec1e.put("MinecartCommandBlock", "minecraft:commandblock_minecart");
      arg0_m217917c5f42eec1e.put("MinecartFurnace", "minecraft:furnace_minecart");
      arg0_m217917c5f42eec1e.put("MinecartHopper", "minecraft:hopper_minecart");
      arg0_m217917c5f42eec1e.put("MinecartRideable", "minecraft:minecart");
      arg0_m217917c5f42eec1e.put("MinecartSpawner", "minecraft:spawner_minecart");
      arg0_m217917c5f42eec1e.put("MinecartTNT", "minecraft:tnt_minecart");
      arg0_m217917c5f42eec1e.put("Mule", "minecraft:mule");
      arg0_m217917c5f42eec1e.put("MushroomCow", "minecraft:mooshroom");
      arg0_m217917c5f42eec1e.put("Ozelot", "minecraft:ocelot");
      arg0_m217917c5f42eec1e.put("Painting", "minecraft:painting");
      arg0_m217917c5f42eec1e.put("Pig", "minecraft:pig");
      arg0_m217917c5f42eec1e.put("PigZombie", "minecraft:zombie_pigman");
      arg0_m217917c5f42eec1e.put("PolarBear", "minecraft:polar_bear");
      arg0_m217917c5f42eec1e.put("PrimedTnt", "minecraft:tnt");
      arg0_m217917c5f42eec1e.put("Rabbit", "minecraft:rabbit");
      arg0_m217917c5f42eec1e.put("Sheep", "minecraft:sheep");
      arg0_m217917c5f42eec1e.put("Shulker", "minecraft:shulker");
      arg0_m217917c5f42eec1e.put("ShulkerBullet", "minecraft:shulker_bullet");
      arg0_m217917c5f42eec1e.put("Silverfish", "minecraft:silverfish");
      arg0_m217917c5f42eec1e.put("Skeleton", "minecraft:skeleton");
      arg0_m217917c5f42eec1e.put("SkeletonHorse", "minecraft:skeleton_horse");
      arg0_m217917c5f42eec1e.put("Slime", "minecraft:slime");
      arg0_m217917c5f42eec1e.put("SmallFireball", "minecraft:small_fireball");
      arg0_m217917c5f42eec1e.put("SnowMan", "minecraft:snowman");
      arg0_m217917c5f42eec1e.put("Snowball", "minecraft:snowball");
      arg0_m217917c5f42eec1e.put("SpectralArrow", "minecraft:spectral_arrow");
      arg0_m217917c5f42eec1e.put("Spider", "minecraft:spider");
      arg0_m217917c5f42eec1e.put("Squid", "minecraft:squid");
      arg0_m217917c5f42eec1e.put("Stray", "minecraft:stray");
      arg0_m217917c5f42eec1e.put("ThrownEgg", "minecraft:egg");
      arg0_m217917c5f42eec1e.put("ThrownEnderpearl", "minecraft:ender_pearl");
      arg0_m217917c5f42eec1e.put("ThrownExpBottle", "minecraft:xp_bottle");
      arg0_m217917c5f42eec1e.put("ThrownPotion", "minecraft:potion");
      arg0_m217917c5f42eec1e.put("Villager", "minecraft:villager");
      arg0_m217917c5f42eec1e.put("VillagerGolem", "minecraft:villager_golem");
      arg0_m217917c5f42eec1e.put("Witch", "minecraft:witch");
      arg0_m217917c5f42eec1e.put("WitherBoss", "minecraft:wither");
      arg0_m217917c5f42eec1e.put("WitherSkeleton", "minecraft:wither_skeleton");
      arg0_m217917c5f42eec1e.put("WitherSkull", "minecraft:wither_skull");
      arg0_m217917c5f42eec1e.put("Wolf", "minecraft:wolf");
      arg0_m217917c5f42eec1e.put("XPOrb", "minecraft:xp_orb");
      arg0_m217917c5f42eec1e.put("Zombie", "minecraft:zombie");
      arg0_m217917c5f42eec1e.put("ZombieHorse", "minecraft:zombie_horse");
      arg0_m217917c5f42eec1e.put("ZombieVillager", "minecraft:zombie_villager");
   });

   @Override
   public TypeRewriteRule makeRule() {
      TaggedChoiceType<String> local1_1_m1441e4748212e3ef = (TaggedChoiceType<String>)this.getInputSchema().findChoiceType(References.ENTITY);
      TaggedChoiceType<String> local2_2_m1441e4748212e3ef = (TaggedChoiceType<String>)this.getOutputSchema().findChoiceType(References.ENTITY);
      Type<?> local3_3_m1441e4748212e3ef = this.getInputSchema().getType(References.ITEM_STACK);
      Type<?> local4_4_m1441e4748212e3ef = this.getOutputSchema().getType(References.ITEM_STACK);
      return TypeRewriteRule.seq(
         this.convertUnchecked("item stack entity name hook converter", local3_3_m1441e4748212e3ef, local4_4_m1441e4748212e3ef),
         this.fixTypeEverywhere(
            "EntityIdFix",
            local1_1_m1441e4748212e3ef,
            local2_2_m1441e4748212e3ef,
            arg0_meabbd0854270e684 -> arg0_me1e24858ff9905e9 -> arg0_me1e24858ff9905e9.mapFirst(
               arg0_mfae80bde2494d958 -> ID_MAP.getOrDefault(arg0_mfae80bde2494d958, arg0_mfae80bde2494d958)
            )
         )
      );
   }

   public EntityIdFix(Schema arg0_m0e91641be8a85a73, boolean arg1_m0e91641be8a85a73) {
      super(arg0_m0e91641be8a85a73, arg1_m0e91641be8a85a73);
   }
}
