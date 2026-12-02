package net.minecraft.client.gui.components.toasts;

import britva.client.bot.BotSessionManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RecipeToast implements Toast {
   private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("toast/recipe");
   private static final long DISPLAY_TIME = 5000L;
   private static final Component TITLE_TEXT = Component.translatable("recipe.toast.title");
   private static final Component DESCRIPTION_TEXT = Component.translatable("recipe.toast.description");
   private final List<RecipeToast.Entry> recipeItems = new ArrayList<>();
   private long lastChanged;
   private boolean changed;
   private Toast.Visibility wantedVisibility = Toast.Visibility.HIDE;
   private int displayedRecipeIndex;

   @Override
   public void render(GuiGraphics arg0_m32a0897bd0aa9c13, Font arg1_m32a0897bd0aa9c13, long arg2_m32a0897bd0aa9c13) {
      arg0_m32a0897bd0aa9c13.blitSprite(RenderType::guiTextured, BACKGROUND_SPRITE, 0, 0, this.width(), this.height());
      arg0_m32a0897bd0aa9c13.drawString(arg1_m32a0897bd0aa9c13, TITLE_TEXT, 30, 7, -11534256, false);
      arg0_m32a0897bd0aa9c13.drawString(arg1_m32a0897bd0aa9c13, DESCRIPTION_TEXT, 30, 18, -16777216, false);
      RecipeToast.Entry local5_1_m32a0897bd0aa9c13 = this.recipeItems.get(this.displayedRecipeIndex);
      arg0_m32a0897bd0aa9c13.pose().pushPose();
      arg0_m32a0897bd0aa9c13.pose().scale(0.6F, 0.6F, 1.0F);
      arg0_m32a0897bd0aa9c13.renderFakeItem(local5_1_m32a0897bd0aa9c13.categoryItem(), 3, 3);
      arg0_m32a0897bd0aa9c13.pose().popPose();
      arg0_m32a0897bd0aa9c13.renderFakeItem(local5_1_m32a0897bd0aa9c13.unlockedItem(), 8, 8);
   }

   @Override
   public void update(ToastManager arg0_m46b426a18c4f5810, long arg1_m46b426a18c4f5810) {
      if (this.changed) {
         this.lastChanged = arg1_m46b426a18c4f5810;
         this.changed = false;
      }

      if (this.recipeItems.isEmpty()) {
         this.wantedVisibility = Toast.Visibility.HIDE;
      } else {
         this.wantedVisibility = arg1_m46b426a18c4f5810 - this.lastChanged >= 5000.0 * arg0_m46b426a18c4f5810.getNotificationDisplayTimeMultiplier()
            ? Toast.Visibility.HIDE
            : Toast.Visibility.SHOW;
      }

      this.displayedRecipeIndex = (int)(
         arg1_m46b426a18c4f5810
            / Math.max(1.0, 5000.0 * arg0_m46b426a18c4f5810.getNotificationDisplayTimeMultiplier() / this.recipeItems.size())
            % this.recipeItems.size()
      );
   }

   public static void addOrUpdate(ToastManager arg0_m0231ee942a653da1, RecipeDisplay arg1_m0231ee942a653da1) {
      if (!BotSessionManager.getInstance().isContextSwapped()) {
         RecipeToast local2_2_m0231ee942a653da1 = arg0_m0231ee942a653da1.getToast(RecipeToast.class, NO_TOKEN);
         if (local2_2_m0231ee942a653da1 == null) {
            local2_2_m0231ee942a653da1 = new RecipeToast();
            arg0_m0231ee942a653da1.addToast(local2_2_m0231ee942a653da1);
         }

         ContextMap local3_4_m0231ee942a653da1 = SlotDisplayContext.fromLevel(arg0_m0231ee942a653da1.getMinecraft().level);
         ItemStack local4_5_m0231ee942a653da1 = arg1_m0231ee942a653da1.craftingStation().resolveForFirstStack(local3_4_m0231ee942a653da1);
         ItemStack local5_6_m0231ee942a653da1 = arg1_m0231ee942a653da1.result().resolveForFirstStack(local3_4_m0231ee942a653da1);
         local2_2_m0231ee942a653da1.addItem(local4_5_m0231ee942a653da1, local5_6_m0231ee942a653da1);
      }
   }

   @Override
   public Toast.Visibility getWantedVisibility() {
      return this.wantedVisibility;
   }

   private RecipeToast() {
   }

   private void addItem(ItemStack arg0_m164abbabaa4a9298, ItemStack arg1_m164abbabaa4a9298) {
      this.recipeItems.add(new RecipeToast.Entry(arg0_m164abbabaa4a9298, arg1_m164abbabaa4a9298));
      this.changed = true;
   }

   @OnlyIn(Dist.CLIENT)
   record Entry(ItemStack categoryItem, ItemStack unlockedItem) {
   }
}
