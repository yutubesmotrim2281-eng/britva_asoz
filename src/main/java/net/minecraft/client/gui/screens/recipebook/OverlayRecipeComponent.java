package net.minecraft.client.gui.screens.recipebook;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.recipebook.PlaceRecipeHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class OverlayRecipeComponent implements GuiEventListener, Renderable {
   private static final ResourceLocation OVERLAY_RECIPE_SPRITE = ResourceLocation.withDefaultNamespace("recipe_book/overlay_recipe");
   private static final int MAX_ROW = 4;
   private static final int MAX_ROW_LARGE = 5;
   private static final float ITEM_RENDER_SCALE = 0.375F;
   public static final int BUTTON_SIZE = 25;
   private final List<OverlayRecipeComponent.OverlayRecipeButton> recipeButtons = Lists.newArrayList();
   private boolean isVisible;
   private int x;
   private int y;
   private RecipeCollection collection = RecipeCollection.EMPTY;
   @Nullable
   private RecipeDisplayId lastRecipeClicked;
   final SlotSelectTime slotSelectTime;
   private final boolean isFurnaceMenu;

   @Override
   public boolean isMouseOver(double arg0_m9be0d339ac8a9908, double arg1_m9be0d339ac8a9908) {
      return false;
   }

   public boolean isVisible() {
      return this.isVisible;
   }

   public void init(
      RecipeCollection arg0_m3e58f24a71db591e,
      ContextMap arg1_m3e58f24a71db591e,
      boolean arg2_m3e58f24a71db591e,
      int arg3_m3e58f24a71db591e,
      int arg4_m3e58f24a71db591e,
      int arg5_m3e58f24a71db591e,
      int arg6_m3e58f24a71db591e,
      float arg7_m3e58f24a71db591e
   ) {
      this.collection = arg0_m3e58f24a71db591e;
      List<RecipeDisplayEntry> local9_1_m3e58f24a71db591e = arg0_m3e58f24a71db591e.getSelectedRecipes(RecipeCollection.CraftableStatus.CRAFTABLE);
      List<RecipeDisplayEntry> local10_4_m3e58f24a71db591e = arg2_m3e58f24a71db591e
         ? Collections.emptyList()
         : arg0_m3e58f24a71db591e.getSelectedRecipes(RecipeCollection.CraftableStatus.NOT_CRAFTABLE);
      int local11_5_m3e58f24a71db591e = local9_1_m3e58f24a71db591e.size();
      int local12_6_m3e58f24a71db591e = local11_5_m3e58f24a71db591e + local10_4_m3e58f24a71db591e.size();
      int local13_9_m3e58f24a71db591e = local12_6_m3e58f24a71db591e <= 16 ? 4 : 5;
      int local14_10_m3e58f24a71db591e = (int)Math.ceil((float)local12_6_m3e58f24a71db591e / local13_9_m3e58f24a71db591e);
      this.x = arg3_m3e58f24a71db591e;
      this.y = arg4_m3e58f24a71db591e;
      float local15_11_m3e58f24a71db591e = this.x + Math.min(local12_6_m3e58f24a71db591e, local13_9_m3e58f24a71db591e) * 25;
      float local16_12_m3e58f24a71db591e = arg5_m3e58f24a71db591e + 50;
      if (local15_11_m3e58f24a71db591e > local16_12_m3e58f24a71db591e) {
         this.x = (int)(this.x - arg7_m3e58f24a71db591e * (int)((local15_11_m3e58f24a71db591e - local16_12_m3e58f24a71db591e) / arg7_m3e58f24a71db591e));
      }

      float local17_14_m3e58f24a71db591e = this.y + local14_10_m3e58f24a71db591e * 25;
      float local18_15_m3e58f24a71db591e = arg6_m3e58f24a71db591e + 50;
      if (local17_14_m3e58f24a71db591e > local18_15_m3e58f24a71db591e) {
         this.y = (int)(this.y - arg7_m3e58f24a71db591e * Mth.ceil((local17_14_m3e58f24a71db591e - local18_15_m3e58f24a71db591e) / arg7_m3e58f24a71db591e));
      }

      float local19_17_m3e58f24a71db591e = this.y;
      float local20_18_m3e58f24a71db591e = arg6_m3e58f24a71db591e - 100;
      if (local19_17_m3e58f24a71db591e < local20_18_m3e58f24a71db591e) {
         this.y = (int)(this.y - arg7_m3e58f24a71db591e * Mth.ceil((local19_17_m3e58f24a71db591e - local20_18_m3e58f24a71db591e) / arg7_m3e58f24a71db591e));
      }

      this.isVisible = true;
      this.recipeButtons.clear();

      for (int local21_20_m3e58f24a71db591e = 0; local21_20_m3e58f24a71db591e < local12_6_m3e58f24a71db591e; local21_20_m3e58f24a71db591e++) {
         boolean local22_23_m3e58f24a71db591e = local21_20_m3e58f24a71db591e < local11_5_m3e58f24a71db591e;
         RecipeDisplayEntry local23_26_m3e58f24a71db591e = local22_23_m3e58f24a71db591e
            ? local9_1_m3e58f24a71db591e.get(local21_20_m3e58f24a71db591e)
            : local10_4_m3e58f24a71db591e.get(local21_20_m3e58f24a71db591e - local11_5_m3e58f24a71db591e);
         int local24_27_m3e58f24a71db591e = this.x + 4 + 25 * (local21_20_m3e58f24a71db591e % local13_9_m3e58f24a71db591e);
         int local25_28_m3e58f24a71db591e = this.y + 5 + 25 * (local21_20_m3e58f24a71db591e / local13_9_m3e58f24a71db591e);
         if (this.isFurnaceMenu) {
            this.recipeButtons
               .add(
                  new OverlayRecipeComponent.OverlaySmeltingRecipeButton(
                     local24_27_m3e58f24a71db591e,
                     local25_28_m3e58f24a71db591e,
                     local23_26_m3e58f24a71db591e.id(),
                     local23_26_m3e58f24a71db591e.display(),
                     arg1_m3e58f24a71db591e,
                     local22_23_m3e58f24a71db591e
                  )
               );
         } else {
            this.recipeButtons
               .add(
                  new OverlayRecipeComponent.OverlayCraftingRecipeButton(
                     local24_27_m3e58f24a71db591e,
                     local25_28_m3e58f24a71db591e,
                     local23_26_m3e58f24a71db591e.id(),
                     local23_26_m3e58f24a71db591e.display(),
                     arg1_m3e58f24a71db591e,
                     local22_23_m3e58f24a71db591e
                  )
               );
         }
      }

      this.lastRecipeClicked = null;
   }

   @Override
   public boolean isFocused() {
      return false;
   }

   @Override
   public boolean mouseClicked(double arg0_m7d66df2a1ff6cc8b, double arg1_m7d66df2a1ff6cc8b, int arg2_m7d66df2a1ff6cc8b) {
      if (arg2_m7d66df2a1ff6cc8b != 0) {
         return false;
      }

      for (OverlayRecipeComponent.OverlayRecipeButton local7_3_m7d66df2a1ff6cc8b : this.recipeButtons) {
         if (local7_3_m7d66df2a1ff6cc8b.mouseClicked(arg0_m7d66df2a1ff6cc8b, arg1_m7d66df2a1ff6cc8b, arg2_m7d66df2a1ff6cc8b)) {
            this.lastRecipeClicked = local7_3_m7d66df2a1ff6cc8b.recipe;
            return true;
         }
      }

      return false;
   }

   @Nullable
   public RecipeDisplayId getLastRecipeClicked() {
      return this.lastRecipeClicked;
   }

   @Override
   public void setFocused(boolean arg0_mf9750167fa6cac3d) {
   }

   public RecipeCollection getRecipeCollection() {
      return this.collection;
   }

   public void setVisible(boolean arg0_me9b446243d4ef4b0) {
      this.isVisible = arg0_me9b446243d4ef4b0;
   }

   @Override
   public void render(GuiGraphics arg0_mb5b9043ccc492a26, int arg1_mb5b9043ccc492a26, int arg2_mb5b9043ccc492a26, float arg3_mb5b9043ccc492a26) {
      if (this.isVisible) {
         arg0_mb5b9043ccc492a26.pose().pushPose();
         arg0_mb5b9043ccc492a26.pose().translate(0.0F, 0.0F, 1000.0F);
         int local5_3_mb5b9043ccc492a26 = this.recipeButtons.size() <= 16 ? 4 : 5;
         int local6_4_mb5b9043ccc492a26 = Math.min(this.recipeButtons.size(), local5_3_mb5b9043ccc492a26);
         int local7_5_mb5b9043ccc492a26 = Mth.ceil((float)this.recipeButtons.size() / local5_3_mb5b9043ccc492a26);
         int local8_6_mb5b9043ccc492a26 = 4;
         arg0_mb5b9043ccc492a26.blitSprite(
            RenderType::guiTextured, OVERLAY_RECIPE_SPRITE, this.x, this.y, local6_4_mb5b9043ccc492a26 * 25 + 8, local7_5_mb5b9043ccc492a26 * 25 + 8
         );

         for (OverlayRecipeComponent.OverlayRecipeButton local10_8_mb5b9043ccc492a26 : this.recipeButtons) {
            local10_8_mb5b9043ccc492a26.render(arg0_mb5b9043ccc492a26, arg1_mb5b9043ccc492a26, arg2_mb5b9043ccc492a26, arg3_mb5b9043ccc492a26);
         }

         arg0_mb5b9043ccc492a26.pose().popPose();
      }
   }

   public OverlayRecipeComponent(SlotSelectTime arg0_mc7f388e4c2da739d, boolean arg1_mc7f388e4c2da739d) {
      this.slotSelectTime = arg0_mc7f388e4c2da739d;
      this.isFurnaceMenu = arg1_mc7f388e4c2da739d;
   }

   @OnlyIn(Dist.CLIENT)
   class OverlayCraftingRecipeButton extends OverlayRecipeComponent.OverlayRecipeButton {
      private static final ResourceLocation ENABLED_SPRITE = ResourceLocation.withDefaultNamespace("recipe_book/crafting_overlay");
      private static final ResourceLocation HIGHLIGHTED_ENABLED_SPRITE = ResourceLocation.withDefaultNamespace("recipe_book/crafting_overlay_highlighted");
      private static final ResourceLocation DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("recipe_book/crafting_overlay_disabled");
      private static final ResourceLocation HIGHLIGHTED_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace(
         "recipe_book/crafting_overlay_disabled_highlighted"
      );
      private static final int GRID_WIDTH = 3;
      private static final int GRID_HEIGHT = 3;

      private static List<OverlayRecipeComponent.OverlayRecipeButton.Pos> calculateIngredientsPositions(
         RecipeDisplay arg0_m676beeb9b2114ac7, ContextMap arg1_m676beeb9b2114ac7
      ) {
         List<OverlayRecipeComponent.OverlayRecipeButton.Pos> local2_1_m676beeb9b2114ac7 = new ArrayList<>();
         Objects.requireNonNull(arg0_m676beeb9b2114ac7);
         switch (arg0_m676beeb9b2114ac7) {
            case ShapedCraftingRecipeDisplay local5_4_m676beeb9b2114ac7:
               PlaceRecipeHelper.placeRecipe(
                  3,
                  3,
                  local5_4_m676beeb9b2114ac7.width(),
                  local5_4_m676beeb9b2114ac7.height(),
                  local5_4_m676beeb9b2114ac7.ingredients(),
                  (arg2_m777cf1a4817a6fc0, arg3_m777cf1a4817a6fc0, arg4_m777cf1a4817a6fc0, arg5_m777cf1a4817a6fc0) -> {
                     List<ItemStack> local6_1_m777cf1a4817a6fc0 = arg2_m777cf1a4817a6fc0.resolveForStacks(arg1_m676beeb9b2114ac7);
                     if (!local6_1_m777cf1a4817a6fc0.isEmpty()) {
                        local2_1_m676beeb9b2114ac7.add(createGridPos(arg4_m777cf1a4817a6fc0, arg5_m777cf1a4817a6fc0, local6_1_m777cf1a4817a6fc0));
                     }
                  }
               );
               break;
            case ShapelessCraftingRecipeDisplay local6_6_m676beeb9b2114ac7:
               label19: {
                  List<SlotDisplay> local7_7_m676beeb9b2114ac7 = local6_6_m676beeb9b2114ac7.ingredients();

                  for (int local8_8_m676beeb9b2114ac7 = 0; local8_8_m676beeb9b2114ac7 < local7_7_m676beeb9b2114ac7.size(); local8_8_m676beeb9b2114ac7++) {
                     List<ItemStack> local9_9_m676beeb9b2114ac7 = local7_7_m676beeb9b2114ac7.get(local8_8_m676beeb9b2114ac7)
                        .resolveForStacks(arg1_m676beeb9b2114ac7);
                     if (!local9_9_m676beeb9b2114ac7.isEmpty()) {
                        local2_1_m676beeb9b2114ac7.add(
                           createGridPos(local8_8_m676beeb9b2114ac7 % 3, local8_8_m676beeb9b2114ac7 / 3, local9_9_m676beeb9b2114ac7)
                        );
                     }
                  }
                  break label19;
               }
            default:
         }

         return local2_1_m676beeb9b2114ac7;
      }

      @Override
      protected ResourceLocation getSprite(boolean arg0_m70b6c1350e35ae71) {
         if (arg0_m70b6c1350e35ae71) {
            return this.isHoveredOrFocused() ? HIGHLIGHTED_ENABLED_SPRITE : ENABLED_SPRITE;
         } else {
            return this.isHoveredOrFocused() ? HIGHLIGHTED_DISABLED_SPRITE : DISABLED_SPRITE;
         }
      }

      public OverlayCraftingRecipeButton(
         int arg1_mc2f58501f62d3f87,
         int arg2_mc2f58501f62d3f87,
         RecipeDisplayId arg3_mc2f58501f62d3f87,
         RecipeDisplay arg4_mc2f58501f62d3f87,
         ContextMap arg5_mc2f58501f62d3f87,
         boolean arg6_mc2f58501f62d3f87
      ) {
         super(
            arg1_mc2f58501f62d3f87,
            arg2_mc2f58501f62d3f87,
            arg3_mc2f58501f62d3f87,
            arg6_mc2f58501f62d3f87,
            calculateIngredientsPositions(arg4_mc2f58501f62d3f87, arg5_mc2f58501f62d3f87)
         );
      }
   }

   @OnlyIn(Dist.CLIENT)
   abstract class OverlayRecipeButton extends AbstractWidget {
      final RecipeDisplayId recipe;
      private final boolean isCraftable;
      private final List<OverlayRecipeComponent.OverlayRecipeButton.Pos> slots;

      @Override
      public void updateWidgetNarration(NarrationElementOutput arg0_m197cdab3459f67ef) {
         this.defaultButtonNarrationText(arg0_m197cdab3459f67ef);
      }

      protected static OverlayRecipeComponent.OverlayRecipeButton.Pos createGridPos(
         int arg0_mc989d85796de5b9f, int arg1_mc989d85796de5b9f, List<ItemStack> arg2_mc989d85796de5b9f
      ) {
         return new OverlayRecipeComponent.OverlayRecipeButton.Pos(3 + arg0_mc989d85796de5b9f * 7, 3 + arg1_mc989d85796de5b9f * 7, arg2_mc989d85796de5b9f);
      }

      public OverlayRecipeButton(
         int arg1_m1dff63226d1b451a,
         int arg2_m1dff63226d1b451a,
         RecipeDisplayId arg3_m1dff63226d1b451a,
         boolean arg4_m1dff63226d1b451a,
         List<OverlayRecipeComponent.OverlayRecipeButton.Pos> arg5_m1dff63226d1b451a
      ) {
         super(arg1_m1dff63226d1b451a, arg2_m1dff63226d1b451a, 24, 24, CommonComponents.EMPTY);
         this.slots = arg5_m1dff63226d1b451a;
         this.recipe = arg3_m1dff63226d1b451a;
         this.isCraftable = arg4_m1dff63226d1b451a;
      }

      protected abstract ResourceLocation getSprite(boolean var1);

      @Override
      public void renderWidget(GuiGraphics arg0_m56039d1993ea10a0, int arg1_m56039d1993ea10a0, int arg2_m56039d1993ea10a0, float arg3_m56039d1993ea10a0) {
         arg0_m56039d1993ea10a0.blitSprite(RenderType::guiTextured, this.getSprite(this.isCraftable), this.getX(), this.getY(), this.width, this.height);
         float local5_1_m56039d1993ea10a0 = this.getX() + 2;
         float local6_2_m56039d1993ea10a0 = this.getY() + 2;
         float local7_3_m56039d1993ea10a0 = 150.0F;

         for (OverlayRecipeComponent.OverlayRecipeButton.Pos local9_5_m56039d1993ea10a0 : this.slots) {
            arg0_m56039d1993ea10a0.pose().pushPose();
            arg0_m56039d1993ea10a0.pose()
               .translate(local5_1_m56039d1993ea10a0 + local9_5_m56039d1993ea10a0.x, local6_2_m56039d1993ea10a0 + local9_5_m56039d1993ea10a0.y, 150.0F);
            arg0_m56039d1993ea10a0.pose().scale(0.375F, 0.375F, 1.0F);
            arg0_m56039d1993ea10a0.pose().translate(-8.0F, -8.0F, 0.0F);
            arg0_m56039d1993ea10a0.renderItem(local9_5_m56039d1993ea10a0.selectIngredient(OverlayRecipeComponent.this.slotSelectTime.currentIndex()), 0, 0);
            arg0_m56039d1993ea10a0.pose().popPose();
         }
      }

      @OnlyIn(Dist.CLIENT)
      protected record Pos(int x, int y, List<ItemStack> ingredients) {
         public Pos {
            if (ingredients.isEmpty()) {
               throw new IllegalArgumentException("Ingredient list must be non-empty");
            }
         }

         public ItemStack selectIngredient(int arg0_ma8b193f90dae550a) {
            return this.ingredients.get(arg0_ma8b193f90dae550a % this.ingredients.size());
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   class OverlaySmeltingRecipeButton extends OverlayRecipeComponent.OverlayRecipeButton {
      private static final ResourceLocation ENABLED_SPRITE = ResourceLocation.withDefaultNamespace("recipe_book/furnace_overlay");
      private static final ResourceLocation HIGHLIGHTED_ENABLED_SPRITE = ResourceLocation.withDefaultNamespace("recipe_book/furnace_overlay_highlighted");
      private static final ResourceLocation DISABLED_SPRITE = ResourceLocation.withDefaultNamespace("recipe_book/furnace_overlay_disabled");
      private static final ResourceLocation HIGHLIGHTED_DISABLED_SPRITE = ResourceLocation.withDefaultNamespace(
         "recipe_book/furnace_overlay_disabled_highlighted"
      );

      @Override
      protected ResourceLocation getSprite(boolean arg0_md044f4b9d57fac45) {
         if (arg0_md044f4b9d57fac45) {
            return this.isHoveredOrFocused() ? HIGHLIGHTED_ENABLED_SPRITE : ENABLED_SPRITE;
         } else {
            return this.isHoveredOrFocused() ? HIGHLIGHTED_DISABLED_SPRITE : DISABLED_SPRITE;
         }
      }

      private static List<OverlayRecipeComponent.OverlayRecipeButton.Pos> calculateIngredientsPositions(
         RecipeDisplay arg0_m2cac523a55aef2de, ContextMap arg1_m2cac523a55aef2de
      ) {
         if (arg0_m2cac523a55aef2de instanceof FurnaceRecipeDisplay local2_1_m2cac523a55aef2de) {
            List<ItemStack> local3_2_m2cac523a55aef2de = local2_1_m2cac523a55aef2de.ingredient().resolveForStacks(arg1_m2cac523a55aef2de);
            if (!local3_2_m2cac523a55aef2de.isEmpty()) {
               return List.of(createGridPos(1, 1, local3_2_m2cac523a55aef2de));
            }
         }

         return List.of();
      }

      public OverlaySmeltingRecipeButton(
         int arg1_ma38e98a233fc0e77,
         int arg2_ma38e98a233fc0e77,
         RecipeDisplayId arg3_ma38e98a233fc0e77,
         RecipeDisplay arg4_ma38e98a233fc0e77,
         ContextMap arg5_ma38e98a233fc0e77,
         boolean arg6_ma38e98a233fc0e77
      ) {
         super(
            arg1_ma38e98a233fc0e77,
            arg2_ma38e98a233fc0e77,
            arg3_ma38e98a233fc0e77,
            arg6_ma38e98a233fc0e77,
            calculateIngredientsPositions(arg4_ma38e98a233fc0e77, arg5_ma38e98a233fc0e77)
         );
      }
   }
}
