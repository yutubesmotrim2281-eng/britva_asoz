package com.mojang.realmsclient.gui;

import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.util.RealmsTextureManager;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RealmsWorldSlotButton extends Button {
   private static final ResourceLocation SLOT_FRAME_SPRITE = ResourceLocation.withDefaultNamespace("widget/slot_frame");
   private static final ResourceLocation CHECKMARK_SPRITE = ResourceLocation.withDefaultNamespace("icon/checkmark");
   public static final ResourceLocation EMPTY_SLOT_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/realms/empty_frame.png");
   public static final ResourceLocation DEFAULT_WORLD_SLOT_1 = ResourceLocation.withDefaultNamespace("textures/gui/title/background/panorama_0.png");
   public static final ResourceLocation DEFAULT_WORLD_SLOT_2 = ResourceLocation.withDefaultNamespace("textures/gui/title/background/panorama_2.png");
   public static final ResourceLocation DEFAULT_WORLD_SLOT_3 = ResourceLocation.withDefaultNamespace("textures/gui/title/background/panorama_3.png");
   private static final Component SLOT_ACTIVE_TOOLTIP = Component.translatable("mco.configure.world.slot.tooltip.active");
   private static final Component SWITCH_TO_MINIGAME_SLOT_TOOLTIP = Component.translatable("mco.configure.world.slot.tooltip.minigame");
   private static final Component SWITCH_TO_WORLD_SLOT_TOOLTIP = Component.translatable("mco.configure.world.slot.tooltip");
   static final Component MINIGAME = Component.translatable("mco.worldSlot.minigame");
   private static final int WORLD_NAME_MAX_WIDTH = 64;
   private static final String DOTS = "...";
   private final int slotIndex;
   @Nullable
   private RealmsWorldSlotButton.State state;

   static RealmsWorldSlotButton.Action getAction(RealmsServer arg0_mf69a01d38ec28b35, boolean arg1_mf69a01d38ec28b35, boolean arg2_mf69a01d38ec28b35) {
      if (arg1_mf69a01d38ec28b35 && !arg0_mf69a01d38ec28b35.expired && arg0_mf69a01d38ec28b35.state != RealmsServer.State.UNINITIALIZED) {
         return RealmsWorldSlotButton.Action.JOIN;
      } else {
         return !arg1_mf69a01d38ec28b35 && (!arg2_mf69a01d38ec28b35 || !arg0_mf69a01d38ec28b35.expired)
            ? RealmsWorldSlotButton.Action.SWITCH_SLOT
            : RealmsWorldSlotButton.Action.NOTHING;
      }
   }

   public RealmsWorldSlotButton(
      int arg0_mf99c39f828352de0,
      int arg1_mf99c39f828352de0,
      int arg2_mf99c39f828352de0,
      int arg3_mf99c39f828352de0,
      int arg4_mf99c39f828352de0,
      Button.OnPress arg5_mf99c39f828352de0
   ) {
      super(
         arg0_mf99c39f828352de0,
         arg1_mf99c39f828352de0,
         arg2_mf99c39f828352de0,
         arg3_mf99c39f828352de0,
         CommonComponents.EMPTY,
         arg5_mf99c39f828352de0,
         DEFAULT_NARRATION
      );
      this.slotIndex = arg4_mf99c39f828352de0;
   }

   private void setTooltipAndNarration(RealmsWorldSlotButton.State arg0_m7d180caf573930bd, @Nullable String arg1_m7d180caf573930bd) {
      Component local3_6_m7d180caf573930bd = switch (arg0_m7d180caf573930bd.action) {
         case SWITCH_SLOT -> arg0_m7d180caf573930bd.minigame ? SWITCH_TO_MINIGAME_SLOT_TOOLTIP : SWITCH_TO_WORLD_SLOT_TOOLTIP;
         case JOIN -> SLOT_ACTIVE_TOOLTIP;
         default -> null;
      };
      if (local3_6_m7d180caf573930bd != null) {
         this.setTooltip(Tooltip.create(local3_6_m7d180caf573930bd));
      }

      MutableComponent local4_8_m7d180caf573930bd = Component.literal(arg0_m7d180caf573930bd.slotName);
      if (arg0_m7d180caf573930bd.minigame && arg1_m7d180caf573930bd != null) {
         local4_8_m7d180caf573930bd = local4_8_m7d180caf573930bd.append(CommonComponents.SPACE).append(arg1_m7d180caf573930bd);
      }

      this.setMessage(local4_8_m7d180caf573930bd);
   }

   @Override
   public void renderWidget(GuiGraphics arg0_mf91b17644cbf1ccf, int arg1_mf91b17644cbf1ccf, int arg2_mf91b17644cbf1ccf, float arg3_mf91b17644cbf1ccf) {
      if (this.state != null) {
         int local5_1_mf91b17644cbf1ccf = this.getX();
         int local6_2_mf91b17644cbf1ccf = this.getY();
         boolean local7_3_mf91b17644cbf1ccf = this.isHoveredOrFocused();
         ResourceLocation local8_4_mf91b17644cbf1ccf;
         if (this.state.minigame) {
            local8_4_mf91b17644cbf1ccf = RealmsTextureManager.worldTemplate(String.valueOf(this.state.imageId), this.state.image);
         } else if (this.state.empty) {
            local8_4_mf91b17644cbf1ccf = EMPTY_SLOT_LOCATION;
         } else if (this.state.image != null && this.state.imageId != -1L) {
            local8_4_mf91b17644cbf1ccf = RealmsTextureManager.worldTemplate(String.valueOf(this.state.imageId), this.state.image);
         } else if (this.slotIndex == 1) {
            local8_4_mf91b17644cbf1ccf = DEFAULT_WORLD_SLOT_1;
         } else if (this.slotIndex == 2) {
            local8_4_mf91b17644cbf1ccf = DEFAULT_WORLD_SLOT_2;
         } else if (this.slotIndex == 3) {
            local8_4_mf91b17644cbf1ccf = DEFAULT_WORLD_SLOT_3;
         } else {
            local8_4_mf91b17644cbf1ccf = EMPTY_SLOT_LOCATION;
         }

         int local9_17_mf91b17644cbf1ccf = -1;
         if (this.state.isCurrentlyActiveSlot) {
            local9_17_mf91b17644cbf1ccf = ARGB.colorFromFloat(1.0F, 0.56F, 0.56F, 0.56F);
         }

         arg0_mf91b17644cbf1ccf.blit(
            RenderType::guiTextured,
            local8_4_mf91b17644cbf1ccf,
            local5_1_mf91b17644cbf1ccf + 3,
            local6_2_mf91b17644cbf1ccf + 3,
            0.0F,
            0.0F,
            74,
            74,
            74,
            74,
            74,
            74,
            local9_17_mf91b17644cbf1ccf
         );
         if (local7_3_mf91b17644cbf1ccf && this.state.action != RealmsWorldSlotButton.Action.NOTHING) {
            arg0_mf91b17644cbf1ccf.blitSprite(RenderType::guiTextured, SLOT_FRAME_SPRITE, local5_1_mf91b17644cbf1ccf, local6_2_mf91b17644cbf1ccf, 80, 80);
         } else if (this.state.isCurrentlyActiveSlot) {
            arg0_mf91b17644cbf1ccf.blitSprite(
               RenderType::guiTextured,
               SLOT_FRAME_SPRITE,
               local5_1_mf91b17644cbf1ccf,
               local6_2_mf91b17644cbf1ccf,
               80,
               80,
               ARGB.colorFromFloat(1.0F, 0.8F, 0.8F, 0.8F)
            );
         } else {
            arg0_mf91b17644cbf1ccf.blitSprite(
               RenderType::guiTextured,
               SLOT_FRAME_SPRITE,
               local5_1_mf91b17644cbf1ccf,
               local6_2_mf91b17644cbf1ccf,
               80,
               80,
               ARGB.colorFromFloat(1.0F, 0.56F, 0.56F, 0.56F)
            );
         }

         if (this.state.isCurrentlyActiveSlot) {
            arg0_mf91b17644cbf1ccf.blitSprite(RenderType::guiTextured, CHECKMARK_SPRITE, local5_1_mf91b17644cbf1ccf + 67, local6_2_mf91b17644cbf1ccf + 4, 9, 8);
         }

         if (this.state.hardcore) {
            arg0_mf91b17644cbf1ccf.blitSprite(
               RenderType::guiTextured, RealmsMainScreen.HARDCORE_MODE_SPRITE, local5_1_mf91b17644cbf1ccf + 3, local6_2_mf91b17644cbf1ccf + 4, 9, 8
            );
         }

         Font local10_24_mf91b17644cbf1ccf = Minecraft.getInstance().font;
         String local11_25_mf91b17644cbf1ccf = this.state.slotName;
         if (local10_24_mf91b17644cbf1ccf.width(local11_25_mf91b17644cbf1ccf) > 64) {
            local11_25_mf91b17644cbf1ccf = local10_24_mf91b17644cbf1ccf.plainSubstrByWidth(
                  local11_25_mf91b17644cbf1ccf, 64 - local10_24_mf91b17644cbf1ccf.width("...")
               )
               + "...";
         }

         arg0_mf91b17644cbf1ccf.drawCenteredString(
            local10_24_mf91b17644cbf1ccf, local11_25_mf91b17644cbf1ccf, local5_1_mf91b17644cbf1ccf + 40, local6_2_mf91b17644cbf1ccf + 66, -1
         );
         arg0_mf91b17644cbf1ccf.drawCenteredString(
            local10_24_mf91b17644cbf1ccf,
            RealmsMainScreen.getVersionComponent(this.state.slotVersion, this.state.compatibility.isCompatible()),
            local5_1_mf91b17644cbf1ccf + 40,
            local6_2_mf91b17644cbf1ccf + 80 + 2,
            -1
         );
      }
   }

   public void setServerData(RealmsServer arg0_m41fbbcccda3923fc) {
      this.state = new RealmsWorldSlotButton.State(arg0_m41fbbcccda3923fc, this.slotIndex);
      this.setTooltipAndNarration(this.state, arg0_m41fbbcccda3923fc.minigameName);
   }

   @Nullable
   public RealmsWorldSlotButton.State getState() {
      return this.state;
   }

   @OnlyIn(Dist.CLIENT)
   public enum Action {
      NOTHING,
      SWITCH_SLOT,
      JOIN;
   }

   @OnlyIn(Dist.CLIENT)
   public static class State {
      final boolean isCurrentlyActiveSlot;
      final String slotName;
      final String slotVersion;
      final RealmsServer.Compatibility compatibility;
      final long imageId;
      @Nullable
      final String image;
      public final boolean empty;
      public final boolean minigame;
      public final RealmsWorldSlotButton.Action action;
      public final boolean hardcore;

      public State(RealmsServer arg0_m9356c8e906271269, int arg1_m9356c8e906271269) {
         this.minigame = arg1_m9356c8e906271269 == 4;
         if (this.minigame) {
            this.isCurrentlyActiveSlot = arg0_m9356c8e906271269.isMinigameActive();
            this.slotName = RealmsWorldSlotButton.MINIGAME.getString();
            this.imageId = arg0_m9356c8e906271269.minigameId;
            this.image = arg0_m9356c8e906271269.minigameImage;
            this.empty = arg0_m9356c8e906271269.minigameId == -1;
            this.slotVersion = "";
            this.compatibility = RealmsServer.Compatibility.UNVERIFIABLE;
            this.hardcore = false;
         } else {
            RealmsWorldOptions local3_6_m9356c8e906271269 = arg0_m9356c8e906271269.slots.get(arg1_m9356c8e906271269);
            this.isCurrentlyActiveSlot = arg0_m9356c8e906271269.activeSlot == arg1_m9356c8e906271269 && !arg0_m9356c8e906271269.isMinigameActive();
            this.slotName = local3_6_m9356c8e906271269.getSlotName(arg1_m9356c8e906271269);
            this.imageId = local3_6_m9356c8e906271269.templateId;
            this.image = local3_6_m9356c8e906271269.templateImage;
            this.empty = local3_6_m9356c8e906271269.empty;
            this.slotVersion = local3_6_m9356c8e906271269.version;
            this.compatibility = local3_6_m9356c8e906271269.compatibility;
            this.hardcore = local3_6_m9356c8e906271269.hardcore;
         }

         this.action = RealmsWorldSlotButton.getAction(arg0_m9356c8e906271269, this.isCurrentlyActiveSlot, this.minigame);
      }
   }
}
