package net.minecraft.client.gui.components.toasts;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TutorialToast implements Toast {
   private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("toast/tutorial");
   public static final int PROGRESS_BAR_WIDTH = 154;
   public static final int PROGRESS_BAR_HEIGHT = 1;
   public static final int PROGRESS_BAR_X = 3;
   public static final int PROGRESS_BAR_MARGIN_BOTTOM = 4;
   private static final int PADDING_TOP = 7;
   private static final int PADDING_BOTTOM = 3;
   private static final int LINE_SPACING = 11;
   private static final int TEXT_LEFT = 30;
   private static final int TEXT_WIDTH = 126;
   private final TutorialToast.Icons icon;
   private final List<FormattedCharSequence> lines;
   private Toast.Visibility visibility = Toast.Visibility.SHOW;
   private long lastSmoothingTime;
   private float smoothedProgress;
   private float progress;
   private final boolean progressable;
   private final int timeToDisplayMs;

   public TutorialToast(
      Font arg0_md1c90609546a495f,
      TutorialToast.Icons arg1_md1c90609546a495f,
      Component arg2_md1c90609546a495f,
      @Nullable Component arg3_md1c90609546a495f,
      boolean arg4_md1c90609546a495f
   ) {
      this(arg0_md1c90609546a495f, arg1_md1c90609546a495f, arg2_md1c90609546a495f, arg3_md1c90609546a495f, arg4_md1c90609546a495f, 0);
   }

   @Override
   public void update(ToastManager arg0_m8655889db7c7099a, long arg1_m8655889db7c7099a) {
      if (this.timeToDisplayMs > 0) {
         this.progress = Math.min((float)arg1_m8655889db7c7099a / this.timeToDisplayMs, 1.0F);
         this.smoothedProgress = this.progress;
         this.lastSmoothingTime = arg1_m8655889db7c7099a;
         if (arg1_m8655889db7c7099a > this.timeToDisplayMs) {
            this.hide();
         }
      } else if (this.progressable) {
         this.smoothedProgress = Mth.clampedLerp(this.smoothedProgress, this.progress, (float)(arg1_m8655889db7c7099a - this.lastSmoothingTime) / 100.0F);
         this.lastSmoothingTime = arg1_m8655889db7c7099a;
      }
   }

   public void updateProgress(float arg0_ma4d5f92bb22401c8) {
      this.progress = arg0_ma4d5f92bb22401c8;
   }

   @Override
   public int height() {
      return 7 + this.contentHeight() + 3;
   }

   @Override
   public Toast.Visibility getWantedVisibility() {
      return this.visibility;
   }

   public void hide() {
      this.visibility = Toast.Visibility.HIDE;
   }

   public TutorialToast(
      Font arg0_mfaf6497b5f5c5427,
      TutorialToast.Icons arg1_mfaf6497b5f5c5427,
      Component arg2_mfaf6497b5f5c5427,
      @Nullable Component arg3_mfaf6497b5f5c5427,
      boolean arg4_mfaf6497b5f5c5427,
      int arg5_mfaf6497b5f5c5427
   ) {
      this.icon = arg1_mfaf6497b5f5c5427;
      this.lines = new ArrayList<>(2);
      this.lines.addAll(arg0_mfaf6497b5f5c5427.split(arg2_mfaf6497b5f5c5427.copy().withColor(-11534256), 126));
      if (arg3_mfaf6497b5f5c5427 != null) {
         this.lines.addAll(arg0_mfaf6497b5f5c5427.split(arg3_mfaf6497b5f5c5427, 126));
      }

      this.progressable = arg4_mfaf6497b5f5c5427;
      this.timeToDisplayMs = arg5_mfaf6497b5f5c5427;
   }

   @Override
   public void render(GuiGraphics arg0_me5e05ddb6d5b1f91, Font arg1_me5e05ddb6d5b1f91, long arg2_me5e05ddb6d5b1f91) {
      int local5_1_me5e05ddb6d5b1f91 = this.height();
      arg0_me5e05ddb6d5b1f91.blitSprite(RenderType::guiTextured, BACKGROUND_SPRITE, 0, 0, this.width(), local5_1_me5e05ddb6d5b1f91);
      this.icon.render(arg0_me5e05ddb6d5b1f91, 6, 6);
      int local6_2_me5e05ddb6d5b1f91 = this.lines.size() * 11;
      int local7_3_me5e05ddb6d5b1f91 = 7 + (this.contentHeight() - local6_2_me5e05ddb6d5b1f91) / 2;

      for (int local8_4_me5e05ddb6d5b1f91 = 0; local8_4_me5e05ddb6d5b1f91 < this.lines.size(); local8_4_me5e05ddb6d5b1f91++) {
         arg0_me5e05ddb6d5b1f91.drawString(
            arg1_me5e05ddb6d5b1f91,
            this.lines.get(local8_4_me5e05ddb6d5b1f91),
            30,
            local7_3_me5e05ddb6d5b1f91 + local8_4_me5e05ddb6d5b1f91 * 11,
            -16777216,
            false
         );
      }

      if (this.progressable) {
         int local8_6_me5e05ddb6d5b1f91 = local5_1_me5e05ddb6d5b1f91 - 4;
         arg0_me5e05ddb6d5b1f91.fill(3, local8_6_me5e05ddb6d5b1f91, 157, local8_6_me5e05ddb6d5b1f91 + 1, -1);
         int local9_7_me5e05ddb6d5b1f91;
         if (this.progress >= this.smoothedProgress) {
            local9_7_me5e05ddb6d5b1f91 = -16755456;
         } else {
            local9_7_me5e05ddb6d5b1f91 = -11206656;
         }

         arg0_me5e05ddb6d5b1f91.fill(
            3, local8_6_me5e05ddb6d5b1f91, (int)(3.0F + 154.0F * this.smoothedProgress), local8_6_me5e05ddb6d5b1f91 + 1, local9_7_me5e05ddb6d5b1f91
         );
      }
   }

   private int contentHeight() {
      return Math.max(this.lines.size(), 2) * 11;
   }

   @OnlyIn(Dist.CLIENT)
   public enum Icons {
      MOVEMENT_KEYS(ResourceLocation.withDefaultNamespace("toast/movement_keys")),
      MOUSE(ResourceLocation.withDefaultNamespace("toast/mouse")),
      TREE(ResourceLocation.withDefaultNamespace("toast/tree")),
      RECIPE_BOOK(ResourceLocation.withDefaultNamespace("toast/recipe_book")),
      WOODEN_PLANKS(ResourceLocation.withDefaultNamespace("toast/wooden_planks")),
      SOCIAL_INTERACTIONS(ResourceLocation.withDefaultNamespace("toast/social_interactions")),
      RIGHT_CLICK(ResourceLocation.withDefaultNamespace("toast/right_click"));

      private final ResourceLocation sprite;

      Icons(ResourceLocation arg2_ma68a4775559666aa) {
         this.sprite = arg2_ma68a4775559666aa;
      }

      public void render(GuiGraphics arg0_m469c2431dea10f68, int arg1_m469c2431dea10f68, int arg2_m469c2431dea10f68) {
         arg0_m469c2431dea10f68.blitSprite(RenderType::guiTextured, this.sprite, arg1_m469c2431dea10f68, arg2_m469c2431dea10f68, 20, 20);
      }
   }
}
