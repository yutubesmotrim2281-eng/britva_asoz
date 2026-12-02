package net.minecraft.client.gui.screens.inventory;

import britva.client.module.impl.utils.BetterMinecraft;
import com.google.common.collect.Ordering;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class EffectsInInventory {
   private static final ResourceLocation EFFECT_BACKGROUND_LARGE_SPRITE = ResourceLocation.withDefaultNamespace("container/inventory/effect_background_large");
   private static final ResourceLocation EFFECT_BACKGROUND_SMALL_SPRITE = ResourceLocation.withDefaultNamespace("container/inventory/effect_background_small");
   private final AbstractContainerScreen<?> screen;
   private final Minecraft minecraft;
   boolean isBetter;

   public void render(GuiGraphics arg0_mdfea0905e14bae6a, int arg1_mdfea0905e14bae6a, int arg2_mdfea0905e14bae6a, float arg3_mdfea0905e14bae6a) {
      boolean var9;
      label29: {
         if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
            BetterMinecraft var10000 = BetterMinecraft.INSTANCE.get();
            if (BetterMinecraft.enhancementOptions.isSelected("Инвентарь")
               && !this.screen.getTitle().getString().contains("Аукцион")
               && !this.screen.getTitle().getString().contains("Категории")
               && !this.screen.getTitle().getString().contains("Хранилище")
               && !this.screen.getTitle().getString().contains("0a1B1C2z2F")
               && !this.screen.getTitle().getString().contains("Выбор категории")
               && !this.screen.getTitle().getString().contains("Категория:")) {
               var9 = true;
               break label29;
            }
         }

         var9 = false;
      }

      boolean local5_3_mdfea0905e14bae6a = var9;
      if (local5_3_mdfea0905e14bae6a) {
         float local6_4_mdfea0905e14bae6a = 0.6F + this.screen.openAnim.floatValue() * 0.4F;
         float local7_5_mdfea0905e14bae6a = this.screen.width / 2.0F;
         float local8_6_mdfea0905e14bae6a = this.screen.height / 2.0F;
         arg0_mdfea0905e14bae6a.pose().pushPose();
         arg0_mdfea0905e14bae6a.pose().translate(local7_5_mdfea0905e14bae6a, local8_6_mdfea0905e14bae6a, 0.0F);
         arg0_mdfea0905e14bae6a.pose().scale(local6_4_mdfea0905e14bae6a, local6_4_mdfea0905e14bae6a, 1.0F);
         arg0_mdfea0905e14bae6a.pose().translate(-local7_5_mdfea0905e14bae6a, -local8_6_mdfea0905e14bae6a, 0.0F);
         this.renderEffects(arg0_mdfea0905e14bae6a, arg1_mdfea0905e14bae6a, arg2_mdfea0905e14bae6a);
         arg0_mdfea0905e14bae6a.pose().popPose();
      } else {
         this.renderEffects(arg0_mdfea0905e14bae6a, arg1_mdfea0905e14bae6a, arg2_mdfea0905e14bae6a);
      }
   }

   private void renderEffects(GuiGraphics arg0_m07e67f52f7a55125, int arg1_m07e67f52f7a55125, int arg2_m07e67f52f7a55125) {
      int local4_1_m07e67f52f7a55125 = this.screen.leftPos + this.screen.imageWidth + 2;
      int local5_2_m07e67f52f7a55125 = this.screen.width - local4_1_m07e67f52f7a55125;
      Collection<MobEffectInstance> local6_3_m07e67f52f7a55125 = this.minecraft.player.getActiveEffects();
      if (!local6_3_m07e67f52f7a55125.isEmpty() && local5_2_m07e67f52f7a55125 >= 32) {
         boolean local7_6_m07e67f52f7a55125 = local5_2_m07e67f52f7a55125 >= 120;
         int local8_7_m07e67f52f7a55125 = 33;
         if (local6_3_m07e67f52f7a55125.size() > 5) {
            local8_7_m07e67f52f7a55125 = 132 / (local6_3_m07e67f52f7a55125.size() - 1);
         }

         Iterable<MobEffectInstance> local9_9_m07e67f52f7a55125 = Ordering.natural().sortedCopy(local6_3_m07e67f52f7a55125);
         this.renderBackgrounds(
            arg0_m07e67f52f7a55125, local4_1_m07e67f52f7a55125, local8_7_m07e67f52f7a55125, local9_9_m07e67f52f7a55125, local7_6_m07e67f52f7a55125
         );
         this.renderIcons(
            arg0_m07e67f52f7a55125, local4_1_m07e67f52f7a55125, local8_7_m07e67f52f7a55125, local9_9_m07e67f52f7a55125, local7_6_m07e67f52f7a55125
         );
         if (local7_6_m07e67f52f7a55125) {
            this.renderLabels(arg0_m07e67f52f7a55125, local4_1_m07e67f52f7a55125, local8_7_m07e67f52f7a55125, local9_9_m07e67f52f7a55125);
         } else if (arg1_m07e67f52f7a55125 >= local4_1_m07e67f52f7a55125 && arg1_m07e67f52f7a55125 <= local4_1_m07e67f52f7a55125 + 33) {
            int local10_11_m07e67f52f7a55125 = this.screen.topPos;
            MobEffectInstance local11_12_m07e67f52f7a55125 = null;

            for (MobEffectInstance local13_14_m07e67f52f7a55125 : local9_9_m07e67f52f7a55125) {
               if (arg2_m07e67f52f7a55125 >= local10_11_m07e67f52f7a55125
                  && arg2_m07e67f52f7a55125 <= local10_11_m07e67f52f7a55125 + local8_7_m07e67f52f7a55125) {
                  local11_12_m07e67f52f7a55125 = local13_14_m07e67f52f7a55125;
               }

               local10_11_m07e67f52f7a55125 += local8_7_m07e67f52f7a55125;
            }

            if (local11_12_m07e67f52f7a55125 != null) {
               List<Component> local12_18_m07e67f52f7a55125 = List.of(
                  this.getEffectName(local11_12_m07e67f52f7a55125),
                  MobEffectUtil.formatDuration(local11_12_m07e67f52f7a55125, 1.0F, this.minecraft.level.tickRateManager().tickrate())
               );
               arg0_m07e67f52f7a55125.renderTooltip(
                  this.screen.getFont(), local12_18_m07e67f52f7a55125, Optional.empty(), arg1_m07e67f52f7a55125, arg2_m07e67f52f7a55125
               );
            }
         }
      }
   }

   private void renderIcons(
      GuiGraphics arg0_m63e0d2857fd0f1d8,
      int arg1_m63e0d2857fd0f1d8,
      int arg2_m63e0d2857fd0f1d8,
      Iterable<MobEffectInstance> arg3_m63e0d2857fd0f1d8,
      boolean arg4_m63e0d2857fd0f1d8
   ) {
      MobEffectTextureManager local6_1_m63e0d2857fd0f1d8 = this.minecraft.getMobEffectTextures();
      int local7_2_m63e0d2857fd0f1d8 = this.screen.topPos;

      for (MobEffectInstance local9_4_m63e0d2857fd0f1d8 : arg3_m63e0d2857fd0f1d8) {
         Holder<MobEffect> local10_5_m63e0d2857fd0f1d8 = local9_4_m63e0d2857fd0f1d8.getEffect();
         TextureAtlasSprite local11_6_m63e0d2857fd0f1d8 = local6_1_m63e0d2857fd0f1d8.get(local10_5_m63e0d2857fd0f1d8);
         arg0_m63e0d2857fd0f1d8.blitSprite(
            RenderType::guiTextured,
            local11_6_m63e0d2857fd0f1d8,
            arg1_m63e0d2857fd0f1d8 + (arg4_m63e0d2857fd0f1d8 ? 6 : 7),
            local7_2_m63e0d2857fd0f1d8 + 7,
            18,
            18
         );
         local7_2_m63e0d2857fd0f1d8 += arg2_m63e0d2857fd0f1d8;
      }
   }

   private Component getEffectName(MobEffectInstance arg0_m9c2c17f7f69b70d4) {
      MutableComponent local2_1_m9c2c17f7f69b70d4 = arg0_m9c2c17f7f69b70d4.getEffect().value().getDisplayName().copy();
      if (arg0_m9c2c17f7f69b70d4.getAmplifier() >= 1 && arg0_m9c2c17f7f69b70d4.getAmplifier() <= 9) {
         local2_1_m9c2c17f7f69b70d4.append(CommonComponents.SPACE)
            .append(Component.translatable("enchantment.level." + (arg0_m9c2c17f7f69b70d4.getAmplifier() + 1)));
      }

      return local2_1_m9c2c17f7f69b70d4;
   }

   private void renderLabels(
      GuiGraphics arg0_m31acec63888fb88e, int arg1_m31acec63888fb88e, int arg2_m31acec63888fb88e, Iterable<MobEffectInstance> arg3_m31acec63888fb88e
   ) {
      int local5_1_m31acec63888fb88e = this.screen.topPos;

      for (MobEffectInstance local7_3_m31acec63888fb88e : arg3_m31acec63888fb88e) {
         Component local8_4_m31acec63888fb88e = this.getEffectName(local7_3_m31acec63888fb88e);
         arg0_m31acec63888fb88e.drawString(
            this.screen.getFont(), local8_4_m31acec63888fb88e, arg1_m31acec63888fb88e + 10 + 18, local5_1_m31acec63888fb88e + 6, 16777215
         );
         Component local9_5_m31acec63888fb88e = MobEffectUtil.formatDuration(
            local7_3_m31acec63888fb88e, 1.0F, this.minecraft.level.tickRateManager().tickrate()
         );
         arg0_m31acec63888fb88e.drawString(
            this.screen.getFont(), local9_5_m31acec63888fb88e, arg1_m31acec63888fb88e + 10 + 18, local5_1_m31acec63888fb88e + 6 + 10, 8355711
         );
         local5_1_m31acec63888fb88e += arg2_m31acec63888fb88e;
      }
   }

   public boolean canSeeEffects() {
      int local1_1_mf7fd4018566e223a = this.screen.leftPos + this.screen.imageWidth + 2;
      int local2_2_mf7fd4018566e223a = this.screen.width - local1_1_mf7fd4018566e223a;
      return local2_2_mf7fd4018566e223a >= 32;
   }

   public EffectsInInventory(AbstractContainerScreen<?> arg0_m973bb013df3ad3a7) {
      boolean var2;
      label12: {
         if (BetterMinecraft.INSTANCE.get().isActiveForPrimarySession()) {
            BetterMinecraft var10001 = BetterMinecraft.INSTANCE.get();
            if (BetterMinecraft.enhancementOptions.isSelected("Инвентарь")) {
               var2 = true;
               break label12;
            }
         }

         var2 = false;
      }

      this.isBetter = var2;
      this.screen = arg0_m973bb013df3ad3a7;
      this.minecraft = Minecraft.getInstance();
   }

   private void renderBackgrounds(
      GuiGraphics arg0_mf8cbabc2cf5570e0,
      int arg1_mf8cbabc2cf5570e0,
      int arg2_mf8cbabc2cf5570e0,
      Iterable<MobEffectInstance> arg3_mf8cbabc2cf5570e0,
      boolean arg4_mf8cbabc2cf5570e0
   ) {
      int local6_1_mf8cbabc2cf5570e0 = this.screen.topPos;

      for (MobEffectInstance local8_3_mf8cbabc2cf5570e0 : arg3_mf8cbabc2cf5570e0) {
         if (arg4_mf8cbabc2cf5570e0) {
            arg0_mf8cbabc2cf5570e0.blitSprite(
               RenderType::guiTextured, EFFECT_BACKGROUND_LARGE_SPRITE, arg1_mf8cbabc2cf5570e0, local6_1_mf8cbabc2cf5570e0, 120, 32
            );
         } else {
            arg0_mf8cbabc2cf5570e0.blitSprite(
               RenderType::guiTextured, EFFECT_BACKGROUND_SMALL_SPRITE, arg1_mf8cbabc2cf5570e0, local6_1_mf8cbabc2cf5570e0, 32, 32
            );
         }

         local6_1_mf8cbabc2cf5570e0 += arg2_mf8cbabc2cf5570e0;
      }
   }
}
