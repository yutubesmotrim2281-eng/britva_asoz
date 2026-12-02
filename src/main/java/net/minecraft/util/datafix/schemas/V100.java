package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V100 extends Schema {
   protected static TypeTemplate equipment(Schema arg0_m8f9265259afea23e) {
      return DSL.optionalFields(
         "ArmorItems",
         DSL.list(References.ITEM_STACK.in(arg0_m8f9265259afea23e)),
         "HandItems",
         DSL.list(References.ITEM_STACK.in(arg0_m8f9265259afea23e)),
         "body_armor_item",
         References.ITEM_STACK.in(arg0_m8f9265259afea23e)
      );
   }

   protected static void registerMob(Schema arg0_m9b0bc8810ee70d23, Map<String, Supplier<TypeTemplate>> arg1_m9b0bc8810ee70d23, String arg2_m9b0bc8810ee70d23) {
      arg0_m9b0bc8810ee70d23.register(arg1_m9b0bc8810ee70d23, arg2_m9b0bc8810ee70d23, () -> equipment(arg0_m9b0bc8810ee70d23));
   }

   public V100(int arg0_m0a9b17db8e49551e, Schema arg1_m0a9b17db8e49551e) {
      super(arg0_m0a9b17db8e49551e, arg1_m0a9b17db8e49551e);
   }

   @Override
   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema arg0_m50c071fb107adb06) {
      Map<String, Supplier<TypeTemplate>> local2_1_m50c071fb107adb06 = super.registerEntities(arg0_m50c071fb107adb06);
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "ArmorStand");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Creeper");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Skeleton");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Spider");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Giant");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Zombie");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Slime");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Ghast");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "PigZombie");
      arg0_m50c071fb107adb06.register(
         local2_1_m50c071fb107adb06,
         "Enderman",
         arg1_m178207c4155e642e -> DSL.optionalFields("carried", References.BLOCK_NAME.in(arg0_m50c071fb107adb06), equipment(arg0_m50c071fb107adb06))
      );
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "CaveSpider");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Silverfish");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Blaze");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "LavaSlime");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "EnderDragon");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "WitherBoss");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Bat");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Witch");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Endermite");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Guardian");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Pig");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Sheep");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Cow");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Chicken");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Squid");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Wolf");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "MushroomCow");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "SnowMan");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Ozelot");
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "VillagerGolem");
      arg0_m50c071fb107adb06.register(
         local2_1_m50c071fb107adb06,
         "EntityHorse",
         arg1_mbc26f97587a5216b -> DSL.optionalFields(
            "Items",
            DSL.list(References.ITEM_STACK.in(arg0_m50c071fb107adb06)),
            "ArmorItem",
            References.ITEM_STACK.in(arg0_m50c071fb107adb06),
            "SaddleItem",
            References.ITEM_STACK.in(arg0_m50c071fb107adb06),
            equipment(arg0_m50c071fb107adb06)
         )
      );
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Rabbit");
      arg0_m50c071fb107adb06.register(
         local2_1_m50c071fb107adb06,
         "Villager",
         arg1_m2ecceebe546bdb88 -> DSL.optionalFields(
            "Inventory",
            DSL.list(References.ITEM_STACK.in(arg0_m50c071fb107adb06)),
            "Offers",
            DSL.optionalFields("Recipes", DSL.list(References.VILLAGER_TRADE.in(arg0_m50c071fb107adb06))),
            equipment(arg0_m50c071fb107adb06)
         )
      );
      registerMob(arg0_m50c071fb107adb06, local2_1_m50c071fb107adb06, "Shulker");
      arg0_m50c071fb107adb06.register(
         local2_1_m50c071fb107adb06,
         "AreaEffectCloud",
         arg1_mef285c7a3a4648d2 -> DSL.optionalFields("Particle", References.PARTICLE.in(arg0_m50c071fb107adb06))
      );
      arg0_m50c071fb107adb06.registerSimple(local2_1_m50c071fb107adb06, "ShulkerBullet");
      return local2_1_m50c071fb107adb06;
   }

   @Override
   public void registerTypes(
      Schema arg0_mdf688aee8e68922e, Map<String, Supplier<TypeTemplate>> arg1_mdf688aee8e68922e, Map<String, Supplier<TypeTemplate>> arg2_mdf688aee8e68922e
   ) {
      super.registerTypes(arg0_mdf688aee8e68922e, arg1_mdf688aee8e68922e, arg2_mdf688aee8e68922e);
      arg0_mdf688aee8e68922e.registerType(
         false,
         References.STRUCTURE,
         () -> DSL.optionalFields(
            "entities",
            DSL.list(DSL.optionalFields("nbt", References.ENTITY_TREE.in(arg0_mdf688aee8e68922e))),
            "blocks",
            DSL.list(DSL.optionalFields("nbt", References.BLOCK_ENTITY.in(arg0_mdf688aee8e68922e))),
            "palette",
            DSL.list(References.BLOCK_STATE.in(arg0_mdf688aee8e68922e))
         )
      );
      arg0_mdf688aee8e68922e.registerType(false, References.BLOCK_STATE, DSL::remainder);
      arg0_mdf688aee8e68922e.registerType(false, References.FLAT_BLOCK_STATE, DSL::remainder);
   }
}
