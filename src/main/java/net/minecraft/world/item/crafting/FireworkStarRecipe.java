package net.minecraft.world.item.crafting;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.Level;

public class FireworkStarRecipe extends CustomRecipe {
   private static final Map<Item, FireworkExplosion.Shape> SHAPE_BY_ITEM = Map.of(
      Items.FIRE_CHARGE,
      FireworkExplosion.Shape.LARGE_BALL,
      Items.FEATHER,
      FireworkExplosion.Shape.BURST,
      Items.GOLD_NUGGET,
      FireworkExplosion.Shape.STAR,
      Items.SKELETON_SKULL,
      FireworkExplosion.Shape.CREEPER,
      Items.WITHER_SKELETON_SKULL,
      FireworkExplosion.Shape.CREEPER,
      Items.CREEPER_HEAD,
      FireworkExplosion.Shape.CREEPER,
      Items.PLAYER_HEAD,
      FireworkExplosion.Shape.CREEPER,
      Items.DRAGON_HEAD,
      FireworkExplosion.Shape.CREEPER,
      Items.ZOMBIE_HEAD,
      FireworkExplosion.Shape.CREEPER,
      Items.PIGLIN_HEAD,
      FireworkExplosion.Shape.CREEPER
   );
   private static final Ingredient TRAIL_INGREDIENT = Ingredient.of(Items.DIAMOND);
   private static final Ingredient TWINKLE_INGREDIENT = Ingredient.of(Items.GLOWSTONE_DUST);
   private static final Ingredient GUNPOWDER_INGREDIENT = Ingredient.of(Items.GUNPOWDER);

   @Override
   public RecipeSerializer<FireworkStarRecipe> getSerializer() {
      return RecipeSerializer.FIREWORK_STAR;
   }

   public ItemStack assemble(CraftingInput arg0_m91e7954d0d8bcc1c, HolderLookup.Provider arg1_m91e7954d0d8bcc1c) {
      FireworkExplosion.Shape local3_1_m91e7954d0d8bcc1c = FireworkExplosion.Shape.SMALL_BALL;
      boolean local4_2_m91e7954d0d8bcc1c = false;
      boolean local5_3_m91e7954d0d8bcc1c = false;
      IntList local6_4_m91e7954d0d8bcc1c = new IntArrayList();

      for (int local7_5_m91e7954d0d8bcc1c = 0; local7_5_m91e7954d0d8bcc1c < arg0_m91e7954d0d8bcc1c.size(); local7_5_m91e7954d0d8bcc1c++) {
         ItemStack local8_6_m91e7954d0d8bcc1c = arg0_m91e7954d0d8bcc1c.getItem(local7_5_m91e7954d0d8bcc1c);
         if (!local8_6_m91e7954d0d8bcc1c.isEmpty()) {
            FireworkExplosion.Shape local9_7_m91e7954d0d8bcc1c = SHAPE_BY_ITEM.get(local8_6_m91e7954d0d8bcc1c.getItem());
            if (local9_7_m91e7954d0d8bcc1c != null) {
               local3_1_m91e7954d0d8bcc1c = local9_7_m91e7954d0d8bcc1c;
            } else if (TWINKLE_INGREDIENT.test(local8_6_m91e7954d0d8bcc1c)) {
               local4_2_m91e7954d0d8bcc1c = true;
            } else if (TRAIL_INGREDIENT.test(local8_6_m91e7954d0d8bcc1c)) {
               local5_3_m91e7954d0d8bcc1c = true;
            } else if (local8_6_m91e7954d0d8bcc1c.getItem() instanceof DyeItem local10_11_m91e7954d0d8bcc1c) {
               local6_4_m91e7954d0d8bcc1c.add(local10_11_m91e7954d0d8bcc1c.getDyeColor().getFireworkColor());
            }
         }
      }

      ItemStack local7_14_m91e7954d0d8bcc1c = new ItemStack(Items.FIREWORK_STAR);
      local7_14_m91e7954d0d8bcc1c.set(
         DataComponents.FIREWORK_EXPLOSION,
         new FireworkExplosion(local3_1_m91e7954d0d8bcc1c, local6_4_m91e7954d0d8bcc1c, IntList.of(), local5_3_m91e7954d0d8bcc1c, local4_2_m91e7954d0d8bcc1c)
      );
      return local7_14_m91e7954d0d8bcc1c;
   }

   public FireworkStarRecipe(CraftingBookCategory arg0_mcb977528201c2940) {
      super(arg0_mcb977528201c2940);
   }

   public boolean matches(CraftingInput arg0_m1f6688b3a14f53ae, Level arg1_m1f6688b3a14f53ae) {
      if (arg0_m1f6688b3a14f53ae.ingredientCount() < 2) {
         return false;
      }

      boolean local3_2_m1f6688b3a14f53ae = false;
      boolean local4_3_m1f6688b3a14f53ae = false;
      boolean local5_4_m1f6688b3a14f53ae = false;
      boolean local6_5_m1f6688b3a14f53ae = false;
      boolean local7_6_m1f6688b3a14f53ae = false;

      for (int local8_7_m1f6688b3a14f53ae = 0; local8_7_m1f6688b3a14f53ae < arg0_m1f6688b3a14f53ae.size(); local8_7_m1f6688b3a14f53ae++) {
         ItemStack local9_8_m1f6688b3a14f53ae = arg0_m1f6688b3a14f53ae.getItem(local8_7_m1f6688b3a14f53ae);
         if (!local9_8_m1f6688b3a14f53ae.isEmpty()) {
            if (SHAPE_BY_ITEM.containsKey(local9_8_m1f6688b3a14f53ae.getItem())) {
               if (local5_4_m1f6688b3a14f53ae) {
                  return false;
               }

               local5_4_m1f6688b3a14f53ae = true;
            } else if (TWINKLE_INGREDIENT.test(local9_8_m1f6688b3a14f53ae)) {
               if (local7_6_m1f6688b3a14f53ae) {
                  return false;
               }

               local7_6_m1f6688b3a14f53ae = true;
            } else if (TRAIL_INGREDIENT.test(local9_8_m1f6688b3a14f53ae)) {
               if (local6_5_m1f6688b3a14f53ae) {
                  return false;
               }

               local6_5_m1f6688b3a14f53ae = true;
            } else if (GUNPOWDER_INGREDIENT.test(local9_8_m1f6688b3a14f53ae)) {
               if (local3_2_m1f6688b3a14f53ae) {
                  return false;
               }

               local3_2_m1f6688b3a14f53ae = true;
            } else {
               if (!(local9_8_m1f6688b3a14f53ae.getItem() instanceof DyeItem)) {
                  return false;
               }

               local4_3_m1f6688b3a14f53ae = true;
            }
         }
      }

      return local3_2_m1f6688b3a14f53ae && local4_3_m1f6688b3a14f53ae;
   }
}
