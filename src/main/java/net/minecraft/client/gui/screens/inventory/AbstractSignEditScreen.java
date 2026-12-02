package net.minecraft.client.gui.screens.inventory;

import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector3f;
import com.mojang.blaze3d.platform.Lighting;

@OnlyIn(Dist.CLIENT)
public abstract class AbstractSignEditScreen extends Screen {
   protected final SignBlockEntity sign;
   private SignText text;
   private final String[] messages;
   private final boolean isFrontText;
   protected final WoodType woodType;
   private int frame;
   private int line;
   @Nullable
   private TextFieldHelper signField;

   @Override
   public boolean keyPressed(int arg0_mb5cb934f93bf7b2f, int arg1_mb5cb934f93bf7b2f, int arg2_mb5cb934f93bf7b2f) {
      if (arg0_mb5cb934f93bf7b2f == 265) {
         this.line = this.line - 1 & 3;
         this.signField.setCursorToEnd();
         return true;
      }

      if (arg0_mb5cb934f93bf7b2f != 264 && arg0_mb5cb934f93bf7b2f != 257 && arg0_mb5cb934f93bf7b2f != 335) {
         return this.signField.keyPressed(arg0_mb5cb934f93bf7b2f)
            ? true
            : super.keyPressed(arg0_mb5cb934f93bf7b2f, arg1_mb5cb934f93bf7b2f, arg2_mb5cb934f93bf7b2f);
      }

      this.line = this.line + 1 & 3;
      this.signField.setCursorToEnd();
      return true;
   }

   @Override
   public void removed() {
      ClientPacketListener local1_1_mc9e0d379723a3ae9 = this.minecraft.getConnection();
      if (local1_1_mc9e0d379723a3ae9 != null) {
         local1_1_mc9e0d379723a3ae9.send(
            new ServerboundSignUpdatePacket(this.sign.getBlockPos(), this.isFrontText, this.messages[0], this.messages[1], this.messages[2], this.messages[3])
         );
      }
   }

   @Override
   protected void init() {
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, arg0_m6b52b452fe84b88b -> this.onDone())
            .bounds(this.width / 2 - 100, this.height / 4 + 144, 200, 20)
            .build()
      );
      this.signField = new TextFieldHelper(
         () -> this.messages[this.line],
         this::setMessage,
         TextFieldHelper.createClipboardGetter(this.minecraft),
         TextFieldHelper.createClipboardSetter(this.minecraft),
         arg0_m2956bbba5840f115 -> this.minecraft.font.width(arg0_m2956bbba5840f115) <= this.sign.getMaxTextLineWidth()
      );
   }

   @Override
   public void render(GuiGraphics arg0_m8c40994c43c36b97, int arg1_m8c40994c43c36b97, int arg2_m8c40994c43c36b97, float arg3_m8c40994c43c36b97) {
      super.render(arg0_m8c40994c43c36b97, arg1_m8c40994c43c36b97, arg2_m8c40994c43c36b97, arg3_m8c40994c43c36b97);
      arg0_m8c40994c43c36b97.flush();
      com.mojang.blaze3d.platform.Lighting.setupForFlatItems();
      arg0_m8c40994c43c36b97.drawCenteredString(this.font, this.title, this.width / 2, 40, 16777215);
      this.renderSign(arg0_m8c40994c43c36b97);
      arg0_m8c40994c43c36b97.flush();
      com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
   }

   public AbstractSignEditScreen(SignBlockEntity arg0_m759116c04c7efe1a, boolean arg1_m759116c04c7efe1a, boolean arg2_m759116c04c7efe1a) {
      this(arg0_m759116c04c7efe1a, arg1_m759116c04c7efe1a, arg2_m759116c04c7efe1a, Component.translatable("sign.edit"));
   }

   @Override
   public boolean charTyped(char arg0_m2fcec3c64c56dd83, int arg1_m2fcec3c64c56dd83) {
      this.signField.charTyped(arg0_m2fcec3c64c56dd83);
      return true;
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m15413c0ab4d92255, int arg1_m15413c0ab4d92255, int arg2_m15413c0ab4d92255, float arg3_m15413c0ab4d92255) {
      this.renderTransparentBackground(arg0_m15413c0ab4d92255);
   }

   private void renderSignText(GuiGraphics arg0_md94dfceb35ee63f4) {
      arg0_md94dfceb35ee63f4.pose().translate(0.0F, 0.0F, 4.0F);
      Vector3f local2_1_md94dfceb35ee63f4 = this.getSignTextScale();
      arg0_md94dfceb35ee63f4.pose().scale(local2_1_md94dfceb35ee63f4.x(), local2_1_md94dfceb35ee63f4.y(), local2_1_md94dfceb35ee63f4.z());
      int local3_4_md94dfceb35ee63f4 = this.text.hasGlowingText() ? this.text.getColor().getTextColor() : AbstractSignRenderer.getDarkColor(this.text);
      boolean local4_7_md94dfceb35ee63f4 = this.frame / 6 % 2 == 0;
      int local5_8_md94dfceb35ee63f4 = this.signField.getCursorPos();
      int local6_9_md94dfceb35ee63f4 = this.signField.getSelectionPos();
      int local7_10_md94dfceb35ee63f4 = 4 * this.sign.getTextLineHeight() / 2;
      int local8_11_md94dfceb35ee63f4 = this.line * this.sign.getTextLineHeight() - local7_10_md94dfceb35ee63f4;

      for (int local9_12_md94dfceb35ee63f4 = 0; local9_12_md94dfceb35ee63f4 < this.messages.length; local9_12_md94dfceb35ee63f4++) {
         String local10_13_md94dfceb35ee63f4 = this.messages[local9_12_md94dfceb35ee63f4];
         if (local10_13_md94dfceb35ee63f4 != null) {
            if (this.font.isBidirectional()) {
               local10_13_md94dfceb35ee63f4 = this.font.bidirectionalShaping(local10_13_md94dfceb35ee63f4);
            }

            int local11_15_md94dfceb35ee63f4 = -this.font.width(local10_13_md94dfceb35ee63f4) / 2;
            arg0_md94dfceb35ee63f4.drawString(
               this.font,
               local10_13_md94dfceb35ee63f4,
               local11_15_md94dfceb35ee63f4,
               local9_12_md94dfceb35ee63f4 * this.sign.getTextLineHeight() - local7_10_md94dfceb35ee63f4,
               local3_4_md94dfceb35ee63f4,
               false
            );
            if (local9_12_md94dfceb35ee63f4 == this.line && local5_8_md94dfceb35ee63f4 >= 0 && local4_7_md94dfceb35ee63f4) {
               int local12_16_md94dfceb35ee63f4 = this.font
                  .width(local10_13_md94dfceb35ee63f4.substring(0, Math.max(Math.min(local5_8_md94dfceb35ee63f4, local10_13_md94dfceb35ee63f4.length()), 0)));
               int local13_17_md94dfceb35ee63f4 = local12_16_md94dfceb35ee63f4 - this.font.width(local10_13_md94dfceb35ee63f4) / 2;
               if (local5_8_md94dfceb35ee63f4 >= local10_13_md94dfceb35ee63f4.length()) {
                  arg0_md94dfceb35ee63f4.drawString(
                     this.font, "_", local13_17_md94dfceb35ee63f4, local8_11_md94dfceb35ee63f4, local3_4_md94dfceb35ee63f4, false
                  );
               }
            }
         }
      }

      for (int local9_20_md94dfceb35ee63f4 = 0; local9_20_md94dfceb35ee63f4 < this.messages.length; local9_20_md94dfceb35ee63f4++) {
         String local10_21_md94dfceb35ee63f4 = this.messages[local9_20_md94dfceb35ee63f4];
         if (local10_21_md94dfceb35ee63f4 != null && local9_20_md94dfceb35ee63f4 == this.line && local5_8_md94dfceb35ee63f4 >= 0) {
            int local11_22_md94dfceb35ee63f4 = this.font
               .width(local10_21_md94dfceb35ee63f4.substring(0, Math.max(Math.min(local5_8_md94dfceb35ee63f4, local10_21_md94dfceb35ee63f4.length()), 0)));
            int local12_23_md94dfceb35ee63f4 = local11_22_md94dfceb35ee63f4 - this.font.width(local10_21_md94dfceb35ee63f4) / 2;
            if (local4_7_md94dfceb35ee63f4 && local5_8_md94dfceb35ee63f4 < local10_21_md94dfceb35ee63f4.length()) {
               arg0_md94dfceb35ee63f4.fill(
                  local12_23_md94dfceb35ee63f4,
                  local8_11_md94dfceb35ee63f4 - 1,
                  local12_23_md94dfceb35ee63f4 + 1,
                  local8_11_md94dfceb35ee63f4 + this.sign.getTextLineHeight(),
                  ARGB.opaque(local3_4_md94dfceb35ee63f4)
               );
            }

            if (local6_9_md94dfceb35ee63f4 != local5_8_md94dfceb35ee63f4) {
               int local13_25_md94dfceb35ee63f4 = Math.min(local5_8_md94dfceb35ee63f4, local6_9_md94dfceb35ee63f4);
               int local14_26_md94dfceb35ee63f4 = Math.max(local5_8_md94dfceb35ee63f4, local6_9_md94dfceb35ee63f4);
               int local15_27_md94dfceb35ee63f4 = this.font.width(local10_21_md94dfceb35ee63f4.substring(0, local13_25_md94dfceb35ee63f4))
                  - this.font.width(local10_21_md94dfceb35ee63f4) / 2;
               int local16_28_md94dfceb35ee63f4 = this.font.width(local10_21_md94dfceb35ee63f4.substring(0, local14_26_md94dfceb35ee63f4))
                  - this.font.width(local10_21_md94dfceb35ee63f4) / 2;
               int local17_29_md94dfceb35ee63f4 = Math.min(local15_27_md94dfceb35ee63f4, local16_28_md94dfceb35ee63f4);
               int local18_30_md94dfceb35ee63f4 = Math.max(local15_27_md94dfceb35ee63f4, local16_28_md94dfceb35ee63f4);
               arg0_md94dfceb35ee63f4.fill(
                  RenderType.guiTextHighlight(),
                  local17_29_md94dfceb35ee63f4,
                  local8_11_md94dfceb35ee63f4,
                  local18_30_md94dfceb35ee63f4,
                  local8_11_md94dfceb35ee63f4 + this.sign.getTextLineHeight(),
                  -16776961
               );
            }
         }
      }
   }

   protected void offsetSign(GuiGraphics arg0_mbfbacc388e07cea4, BlockState arg1_mbfbacc388e07cea4) {
      arg0_mbfbacc388e07cea4.pose().translate(this.width / 2.0F, 90.0F, 50.0F);
   }

   @Override
   public void onClose() {
      this.onDone();
   }

   protected abstract void renderSignBackground(GuiGraphics var1);

   private void setMessage(String arg0_m55221b21444b8b76) {
      this.messages[this.line] = arg0_m55221b21444b8b76;
      this.text = this.text.setMessage(this.line, Component.literal(arg0_m55221b21444b8b76));
      this.sign.setText(this.text, this.isFrontText);
   }

   @Override
   public void tick() {
      this.frame++;
      if (!this.isValid()) {
         this.onDone();
      }
   }

   private void onDone() {
      this.minecraft.setScreen(null);
   }

   private void renderSign(GuiGraphics arg0_m20a0ae578bf0a801) {
      arg0_m20a0ae578bf0a801.pose().pushPose();
      this.offsetSign(arg0_m20a0ae578bf0a801, this.sign.getBlockState());
      arg0_m20a0ae578bf0a801.pose().pushPose();
      this.renderSignBackground(arg0_m20a0ae578bf0a801);
      arg0_m20a0ae578bf0a801.pose().popPose();
      this.renderSignText(arg0_m20a0ae578bf0a801);
      arg0_m20a0ae578bf0a801.pose().popPose();
   }

   private boolean isValid() {
      return this.minecraft != null
         && this.minecraft.player != null
         && !this.sign.isRemoved()
         && !this.sign.playerIsTooFarAwayToEdit(this.minecraft.player.getUUID());
   }

   public AbstractSignEditScreen(
      SignBlockEntity arg0_mecf97278f54166b9, boolean arg1_mecf97278f54166b9, boolean arg2_mecf97278f54166b9, Component arg3_mecf97278f54166b9
   ) {
      super(arg3_mecf97278f54166b9);
      this.sign = arg0_mecf97278f54166b9;
      this.text = arg0_mecf97278f54166b9.getText(arg1_mecf97278f54166b9);
      this.isFrontText = arg1_mecf97278f54166b9;
      this.woodType = SignBlock.getWoodType(arg0_mecf97278f54166b9.getBlockState().getBlock());
      this.messages = IntStream.range(0, 4)
         .mapToObj(arg1_mdc332e6905a9c375 -> this.text.getMessage(arg1_mdc332e6905a9c375, arg2_mecf97278f54166b9))
         .map(Component::getString)
         .toArray(String[]::new);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   protected abstract Vector3f getSignTextScale();
}
