package net.minecraft.client.gui.components.toasts;

import java.util.List;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AdvancementToast implements Toast {
   private static final ResourceLocation BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("toast/advancement");
   public static final int DISPLAY_TIME = 5000;
   private final AdvancementHolder advancement;
   private boolean playedSound;
   private Toast.Visibility wantedVisibility = Toast.Visibility.HIDE;

   @Override
   public void render(GuiGraphics arg0_m0c61e69f5329640e, Font arg1_m0c61e69f5329640e, long arg2_m0c61e69f5329640e) {
      DisplayInfo local5_1_m0c61e69f5329640e = this.advancement.value().display().orElse(null);
      arg0_m0c61e69f5329640e.blitSprite(RenderType::guiTextured, BACKGROUND_SPRITE, 0, 0, this.width(), this.height());
      if (local5_1_m0c61e69f5329640e != null) {
         List<FormattedCharSequence> local6_2_m0c61e69f5329640e = arg1_m0c61e69f5329640e.split(local5_1_m0c61e69f5329640e.getTitle(), 125);
         int local7_5_m0c61e69f5329640e = local5_1_m0c61e69f5329640e.getType() == AdvancementType.CHALLENGE ? -30465 : -256;
         if (local6_2_m0c61e69f5329640e.size() == 1) {
            arg0_m0c61e69f5329640e.drawString(
               arg1_m0c61e69f5329640e, local5_1_m0c61e69f5329640e.getType().getDisplayName(), 30, 7, local7_5_m0c61e69f5329640e, false
            );
            arg0_m0c61e69f5329640e.drawString(arg1_m0c61e69f5329640e, local6_2_m0c61e69f5329640e.get(0), 30, 18, -1, false);
         } else {
            int local8_7_m0c61e69f5329640e = 1500;
            float local9_8_m0c61e69f5329640e = 300.0F;
            if (arg2_m0c61e69f5329640e < 1500L) {
               int local10_9_m0c61e69f5329640e = Mth.floor(Mth.clamp((float)(1500L - arg2_m0c61e69f5329640e) / 300.0F, 0.0F, 1.0F) * 255.0F) << 24 | 67108864;
               arg0_m0c61e69f5329640e.drawString(
                  arg1_m0c61e69f5329640e,
                  local5_1_m0c61e69f5329640e.getType().getDisplayName(),
                  30,
                  11,
                  local7_5_m0c61e69f5329640e | local10_9_m0c61e69f5329640e,
                  false
               );
            } else {
               int local10_12_m0c61e69f5329640e = Mth.floor(Mth.clamp((float)(arg2_m0c61e69f5329640e - 1500L) / 300.0F, 0.0F, 1.0F) * 252.0F) << 24 | 67108864;
               int local11_13_m0c61e69f5329640e = this.height() / 2 - local6_2_m0c61e69f5329640e.size() * 9 / 2;

               for (FormattedCharSequence local13_15_m0c61e69f5329640e : local6_2_m0c61e69f5329640e) {
                  arg0_m0c61e69f5329640e.drawString(
                     arg1_m0c61e69f5329640e, local13_15_m0c61e69f5329640e, 30, local11_13_m0c61e69f5329640e, 16777215 | local10_12_m0c61e69f5329640e, false
                  );
                  local11_13_m0c61e69f5329640e += 9;
               }
            }
         }

         arg0_m0c61e69f5329640e.renderFakeItem(local5_1_m0c61e69f5329640e.getIcon(), 8, 8);
      }
   }

   public AdvancementToast(AdvancementHolder arg0_mc69bc3a06d3bef06) {
      this.advancement = arg0_mc69bc3a06d3bef06;
   }

   @Override
   public Toast.Visibility getWantedVisibility() {
      return this.wantedVisibility;
   }

   @Override
   public void update(ToastManager arg0_mffb0fd4014faef06, long arg1_mffb0fd4014faef06) {
      DisplayInfo local4_1_mffb0fd4014faef06 = this.advancement.value().display().orElse(null);
      if (local4_1_mffb0fd4014faef06 == null) {
         this.wantedVisibility = Toast.Visibility.HIDE;
      } else {
         if (!this.playedSound && arg1_mffb0fd4014faef06 > 0L) {
            this.playedSound = true;
            if (local4_1_mffb0fd4014faef06.getType() == AdvancementType.CHALLENGE) {
               arg0_mffb0fd4014faef06.getMinecraft().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F, 1.0F));
            }
         }

         this.wantedVisibility = arg1_mffb0fd4014faef06 >= 5000.0 * arg0_mffb0fd4014faef06.getNotificationDisplayTimeMultiplier()
            ? Toast.Visibility.HIDE
            : Toast.Visibility.SHOW;
      }
   }
}
