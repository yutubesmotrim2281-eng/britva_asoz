package net.minecraft.client.gui.screens;

import britva.client.bot.BotSession;
import britva.client.bot.BotSessionManager;
import britva.client.chat.ClientChat;
import britva.client.command.ClientCommandDispatcher;
import britva.client.command.impl.MemeSoundCommand;
import britva.client.event.EventBus;
import britva.client.event.impl.ChatScreenClickEvent;
import britva.client.module.impl.player.AutoBuy;
import britva.client.util.time.Stopwatch;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.StringUtils;
import sg.HudEditor;
import sg.HudDraggable;
import sg.BotChatTabs;

@OnlyIn(Dist.CLIENT)
public class ChatScreen extends Screen {
   public static final double MOUSE_SCROLL_SPEED = 7.0;
   private static final Component USAGE_TEXT = Component.translatable("chat_screen.usage");
   private static final int TOOLTIP_MAX_WIDTH = 210;
   private String historyBuffer = "";
   private int historyPos = -1;
   protected EditBox input;
   private String initial;
   CommandSuggestions commandSuggestions;
   private String historyOwner;
   public static boolean omagad = false;
   public static Stopwatch tok = new Stopwatch();
   public static int time = 0;

   public void moveInHistory(int arg0_m66689720bf1c5b02) {
      String local2_1_m66689720bf1c5b02 = sg.BotChatTabs.getSelectedNick();
      if (!Objects.equals(local2_1_m66689720bf1c5b02, this.historyOwner)) {
         this.historyOwner = local2_1_m66689720bf1c5b02;
         this.historyPos = sg.BotChatTabs.getSelectedChat().getRecentChat().size();
         this.historyBuffer = this.input.getValue();
      }

      int local3_3_m66689720bf1c5b02 = this.historyPos + arg0_m66689720bf1c5b02;
      int local4_4_m66689720bf1c5b02 = sg.BotChatTabs.getSelectedChat().getRecentChat().size();
      local3_3_m66689720bf1c5b02 = Mth.clamp(local3_3_m66689720bf1c5b02, 0, local4_4_m66689720bf1c5b02);
      if (local3_3_m66689720bf1c5b02 != this.historyPos) {
         if (local3_3_m66689720bf1c5b02 == local4_4_m66689720bf1c5b02) {
            this.historyPos = local4_4_m66689720bf1c5b02;
            this.input.setValue(this.historyBuffer);
         } else {
            if (this.historyPos == local4_4_m66689720bf1c5b02) {
               this.historyBuffer = this.input.getValue();
            }

            this.input.setValue(sg.BotChatTabs.getSelectedChat().getRecentChat().get(local3_3_m66689720bf1c5b02));
            this.commandSuggestions.setAllowSuggestions(false);
            this.historyPos = local3_3_m66689720bf1c5b02;
         }
      }
   }

   private void britvaUpdateSuggestions() {
      BotSession local1_1_m63ef961b60fa22ad = sg.BotChatTabs.getSelectedSession();
      if (local1_1_m63ef961b60fa22ad == null) {
         this.commandSuggestions.updateCommandInfo();
      } else {
         BotSession local2_3_m63ef961b60fa22ad = sg.BotChatTabs.getPlayableSelectedSession();
         if (local2_3_m63ef961b60fa22ad != null) {
            BotSessionManager.getInstance().runInSessionContext(local2_3_m63ef961b60fa22ad, () -> this.commandSuggestions.updateCommandInfo());
         }
      }
   }

   @Override
   public boolean mouseReleased(double arg0_m7c26f9c25d30d6e6, double arg1_m7c26f9c25d30d6e6, int arg2_m7c26f9c25d30d6e6) {
      sg.HudEditor.getInstance().onMouseReleased();
      return super.mouseReleased(arg0_m7c26f9c25d30d6e6, arg1_m7c26f9c25d30d6e6, arg2_m7c26f9c25d30d6e6);
   }

   private void onEdited(String arg0_me0962d5b3a8901f4) {
      String local2_1_me0962d5b3a8901f4 = this.input.getValue();
      this.commandSuggestions.setAllowSuggestions(!local2_1_me0962d5b3a8901f4.equals(this.initial));
      this.britvaUpdateSuggestions();
   }

   public ChatScreen(String arg0_mc258c68c1a7cf4ea) {
      super(Component.translatable("chat_screen.title"));
      this.initial = arg0_mc258c68c1a7cf4ea;
   }

   public String normalizeChatMessage(String arg0_mda6d4176087ff0b1) {
      return StringUtil.trimChatMessage(StringUtils.normalizeSpace(arg0_mda6d4176087ff0b1.trim()));
   }

   @Override
   public boolean mouseDragged(
      double arg0_m726cecb89086d0f4, double arg1_m726cecb89086d0f4, int arg2_m726cecb89086d0f4, double arg3_m726cecb89086d0f4, double arg4_m726cecb89086d0f4
   ) {
      sg.HudEditor.getInstance().onMouseDragged(arg0_m726cecb89086d0f4, arg1_m726cecb89086d0f4);
      return super.mouseDragged(arg0_m726cecb89086d0f4, arg1_m726cecb89086d0f4, arg2_m726cecb89086d0f4, arg3_m726cecb89086d0f4, arg4_m726cecb89086d0f4);
   }

   @Override
   public void renderBackground(GuiGraphics arg0_m6bd845aa4a4dd2e5, int arg1_m6bd845aa4a4dd2e5, int arg2_m6bd845aa4a4dd2e5, float arg3_m6bd845aa4a4dd2e5) {
   }

   @Override
   protected void updateNarrationState(NarrationElementOutput arg0_m680dbe31f37b9ef5) {
      arg0_m680dbe31f37b9ef5.add(NarratedElementType.TITLE, this.getTitle());
      arg0_m680dbe31f37b9ef5.add(NarratedElementType.USAGE, USAGE_TEXT);
      String local2_1_m680dbe31f37b9ef5 = this.input.getValue();
      if (!local2_1_m680dbe31f37b9ef5.isEmpty()) {
         arg0_m680dbe31f37b9ef5.nest().add(NarratedElementType.TITLE, Component.translatable("chat_screen.message", local2_1_m680dbe31f37b9ef5));
      }
   }

   @Override
   public void removed() {
      sg.BotChatTabs.onChatScreenRemoved();
      if (this.minecraft != null) {
         this.minecraft.gui.getChat().resetChatScroll();
      }

      sg.HudEditor.getInstance().clearGroupSelection();
   }

   @Override
   protected void insertText(String arg0_m6a77998e010480b2, boolean arg1_m6a77998e010480b2) {
      if (arg1_m6a77998e010480b2) {
         this.input.setValue(arg0_m6a77998e010480b2);
      } else {
         this.input.insertText(arg0_m6a77998e010480b2);
      }
   }

   @Override
   public void resize(Minecraft arg0_m2713a649e72e9a11, int arg1_m2713a649e72e9a11, int arg2_m2713a649e72e9a11) {
      String local4_1_m2713a649e72e9a11 = this.input.getValue();
      this.init(arg0_m2713a649e72e9a11, arg1_m2713a649e72e9a11, arg2_m2713a649e72e9a11);
      this.setChatLine(local4_1_m2713a649e72e9a11);
      this.britvaUpdateSuggestions();
   }

   @Override
   public void render(GuiGraphics arg0_m0067db844f507034, int arg1_m0067db844f507034, int arg2_m0067db844f507034, float arg3_m0067db844f507034) {
      sg.BotChatTabs.getSelectedChat()
         .render(arg0_m0067db844f507034, this.minecraft.gui.getGuiTicks(), arg1_m0067db844f507034, arg2_m0067db844f507034, true);
      sg.BotChatTabs.renderTabs(arg0_m0067db844f507034);
      arg0_m0067db844f507034.fill(2, this.height - 14, this.width - 2, this.height - 2, this.minecraft.options.getBackgroundColor(Integer.MIN_VALUE));
      this.input.render(arg0_m0067db844f507034, arg1_m0067db844f507034, arg2_m0067db844f507034, arg3_m0067db844f507034);
      sg.BotChatTabs.renderSelectedBotLabel(arg0_m0067db844f507034);
      super.render(arg0_m0067db844f507034, arg1_m0067db844f507034, arg2_m0067db844f507034, arg3_m0067db844f507034);
      arg0_m0067db844f507034.pose().pushPose();
      arg0_m0067db844f507034.pose().translate(0.0F, 0.0F, 200.0F);
      this.commandSuggestions.render(arg0_m0067db844f507034, arg1_m0067db844f507034, arg2_m0067db844f507034);
      arg0_m0067db844f507034.pose().popPose();
      GuiMessageTag local5_1_m0067db844f507034 = this.minecraft.gui.getChat().getMessageTagAt(arg1_m0067db844f507034, arg2_m0067db844f507034);
      if (local5_1_m0067db844f507034 != null && local5_1_m0067db844f507034.text() != null) {
         arg0_m0067db844f507034.renderTooltip(
            this.font, this.font.split(local5_1_m0067db844f507034.text(), 210), arg1_m0067db844f507034, arg2_m0067db844f507034
         );
      } else {
         Style local6_3_m0067db844f507034 = this.getComponentStyleAt(arg1_m0067db844f507034, arg2_m0067db844f507034);
         if (local6_3_m0067db844f507034 != null && local6_3_m0067db844f507034.getHoverEvent() != null) {
            arg0_m0067db844f507034.renderComponentHoverEffect(this.font, local6_3_m0067db844f507034, arg1_m0067db844f507034, arg2_m0067db844f507034);
         }
      }
   }

   @Override
   protected void setInitialFocus() {
      this.setInitialFocus(this.input);
   }

   @Override
   public boolean mouseScrolled(double arg0_m0f62c57344baf198, double arg1_m0f62c57344baf198, double arg2_m0f62c57344baf198, double arg3_m0f62c57344baf198) {
      arg3_m0f62c57344baf198 = Mth.clamp(arg3_m0f62c57344baf198, -1.0, 1.0);
      if (sg.BotChatTabs.mouseScrolled(arg0_m0f62c57344baf198, arg1_m0f62c57344baf198, arg3_m0f62c57344baf198)) {
         return true;
      }

      if (this.commandSuggestions.mouseScrolled(arg3_m0f62c57344baf198)) {
         return true;
      }

      if (!hasShiftDown()) {
         arg3_m0f62c57344baf198 *= 7.0;
      }

      sg.BotChatTabs.getSelectedChat().scrollChat((int)arg3_m0f62c57344baf198);
      return true;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   protected void init() {
      this.historyOwner = sg.BotChatTabs.getSelectedNick();
      this.historyPos = sg.BotChatTabs.getSelectedChat().getRecentChat().size();
      this.input = new EditBox(this.minecraft.fontFilterFishy, 4, this.height - 12, this.width - 4, 12, Component.translatable("chat.editBox")) {
         @Override
         protected MutableComponent createNarrationMessage() {
            return super.createNarrationMessage().append(ChatScreen.this.commandSuggestions.getNarrationMessage());
         }
      };
      this.input.setMaxLength(256);
      this.input.setBordered(false);
      this.input.setValue(this.initial);
      this.input.setResponder(this::onEdited);
      this.input.setCanLoseFocus(false);
      this.addWidget(this.input);
      this.commandSuggestions = new CommandSuggestions(this.minecraft, this, this.input, this.font, false, false, 1, 10, true, -805306368);
      this.commandSuggestions.setAllowHiding(false);
      this.britvaUpdateSuggestions();

      for (sg.HudDraggable local2_2_m6599784d86f7079c : sg.HudEditor.getInstance().getDraggables()) {
         local2_2_m6599784d86f7079c.getDragState().setDragging(false);
      }
   }

   @Nullable
   private Style getComponentStyleAt(double arg0_m483f5fe0bad90424, double arg1_m483f5fe0bad90424) {
      return sg.BotChatTabs.getSelectedChat().getClickedComponentStyleAt(arg0_m483f5fe0bad90424, arg1_m483f5fe0bad90424);
   }

   private void setChatLine(String arg0_m5905f8f85eb4ad1e) {
      this.input.setValue(arg0_m5905f8f85eb4ad1e);
   }

   @Override
   public boolean mouseClicked(double arg0_m9de231ef117eaea4, double arg1_m9de231ef117eaea4, int arg2_m9de231ef117eaea4) {
      ChatScreenClickEvent local6_1_m9de231ef117eaea4 = new ChatScreenClickEvent(arg0_m9de231ef117eaea4, arg1_m9de231ef117eaea4, arg2_m9de231ef117eaea4);
      EventBus.getInstance().post(local6_1_m9de231ef117eaea4);
      if (local6_1_m9de231ef117eaea4.isCancelled()) {
         return true;
      }

      if (sg.HudEditor.getInstance().onMousePressed(arg0_m9de231ef117eaea4, arg1_m9de231ef117eaea4, arg2_m9de231ef117eaea4)) {
         return true;
      }

      if (arg2_m9de231ef117eaea4 == 0 && sg.BotChatTabs.mouseClicked(arg0_m9de231ef117eaea4, arg1_m9de231ef117eaea4)) {
         return true;
      }

      if (this.commandSuggestions.mouseClicked((int)arg0_m9de231ef117eaea4, (int)arg1_m9de231ef117eaea4, arg2_m9de231ef117eaea4)) {
         return true;
      }

      if (arg2_m9de231ef117eaea4 == 0) {
         ChatComponent local7_6_m9de231ef117eaea4 = sg.BotChatTabs.getSelectedChat();
         if (local7_6_m9de231ef117eaea4.handleChatQueueClicked(arg0_m9de231ef117eaea4, arg1_m9de231ef117eaea4)) {
            return true;
         }

         Style local8_8_m9de231ef117eaea4 = this.getComponentStyleAt(arg0_m9de231ef117eaea4, arg1_m9de231ef117eaea4);
         if (local8_8_m9de231ef117eaea4 != null) {
            BotSession local9_9_m9de231ef117eaea4 = sg.BotChatTabs.getPlayableSelectedSession();
            Style local10_10_m9de231ef117eaea4 = local8_8_m9de231ef117eaea4;
            boolean[] local11_11_m9de231ef117eaea4 = new boolean[]{false};
            Runnable local12_12_m9de231ef117eaea4 = () -> local11_11_m9de231ef117eaea4[0] = this.handleComponentClicked(local10_10_m9de231ef117eaea4);
            if (local9_9_m9de231ef117eaea4 == null) {
               local12_12_m9de231ef117eaea4.run();
            } else {
               BotSessionManager.getInstance().runInSessionContext(local9_9_m9de231ef117eaea4, local12_12_m9de231ef117eaea4);
            }

            if (local11_11_m9de231ef117eaea4[0]) {
               this.initial = this.input.getValue();
               return true;
            }
         }
      }

      return this.input.mouseClicked(arg0_m9de231ef117eaea4, arg1_m9de231ef117eaea4, arg2_m9de231ef117eaea4)
         ? true
         : super.mouseClicked(arg0_m9de231ef117eaea4, arg1_m9de231ef117eaea4, arg2_m9de231ef117eaea4);
   }

   @Override
   public boolean keyPressed(int arg0_m8bf9ee822e072e33, int arg1_m8bf9ee822e072e33, int arg2_m8bf9ee822e072e33) {
      if (this.commandSuggestions.keyPressed(arg0_m8bf9ee822e072e33, arg1_m8bf9ee822e072e33, arg2_m8bf9ee822e072e33)) {
         return true;
      } else if (super.keyPressed(arg0_m8bf9ee822e072e33, arg1_m8bf9ee822e072e33, arg2_m8bf9ee822e072e33)) {
         return true;
      } else if (arg0_m8bf9ee822e072e33 == 256) {
         this.minecraft.setScreen(null);
         return true;
      } else if (arg0_m8bf9ee822e072e33 == 257 || arg0_m8bf9ee822e072e33 == 335) {
         this.handleChatInput(this.input.getValue(), true);
         this.minecraft.setScreen(null);
         return true;
      } else if (arg0_m8bf9ee822e072e33 == 265) {
         this.moveInHistory(-1);
         return true;
      } else if (arg0_m8bf9ee822e072e33 == 264) {
         this.moveInHistory(1);
         return true;
      } else if (arg0_m8bf9ee822e072e33 == 266) {
         sg.BotChatTabs.getSelectedChat().scrollChat(sg.BotChatTabs.getSelectedChat().getLinesPerPage() - 1);
         return true;
      } else if (arg0_m8bf9ee822e072e33 == 267) {
         sg.BotChatTabs.getSelectedChat().scrollChat(-sg.BotChatTabs.getSelectedChat().getLinesPerPage() + 1);
         return true;
      } else {
         return false;
      }
   }

   public void handleChatInput(String arg0_mcd5ffde766e696d8, boolean arg1_mcd5ffde766e696d8) {
      arg0_mcd5ffde766e696d8 = this.normalizeChatMessage(arg0_mcd5ffde766e696d8);
      if (!arg0_mcd5ffde766e696d8.isEmpty()) {
         if (arg1_mcd5ffde766e696d8) {
            sg.BotChatTabs.getSelectedChat().addRecentChat(arg0_mcd5ffde766e696d8);
         }

         if (arg0_mcd5ffde766e696d8.equals(".omg")) {
            tok.reset();
            time = 19500;
            omagad = !omagad;
            if (omagad) {
               MemeSoundCommand.playSound("wensday", 65.0F, false);
            } else {
               MemeSoundCommand.stopAudio();
            }

            return;
         }

         if (arg0_mcd5ffde766e696d8.equals(".omagad")) {
            tok.reset();
            time = 15000;
            omagad = !omagad;
            if (omagad) {
               MemeSoundCommand.playSound("olen", 65.0F, false);
            } else {
               MemeSoundCommand.stopAudio();
            }

            return;
         }

         if (ClientCommandDispatcher.getInstance().handleChatMessage(arg0_mcd5ffde766e696d8)) {
            return;
         }

         String local3_13_mcd5ffde766e696d8 = arg0_mcd5ffde766e696d8;
         BotSession local4_14_mcd5ffde766e696d8 = sg.BotChatTabs.getSelectedSession();
         if (AutoBuy.isEnabledForOwner(local4_14_mcd5ffde766e696d8)) {
            ClientChat.send("§cОтправка в чат отключена");
            return;
         }

         Runnable local5_16_mcd5ffde766e696d8 = () -> {
            if (this.minecraft.player != null) {
               if (local3_13_mcd5ffde766e696d8.startsWith("/")) {
                  this.minecraft.player.connection.sendCommand(local3_13_mcd5ffde766e696d8.substring(1));
               } else {
                  this.minecraft.player.connection.sendChat(local3_13_mcd5ffde766e696d8);
               }
            }
         };
         if (local4_14_mcd5ffde766e696d8 == null) {
            local5_16_mcd5ffde766e696d8.run();
         } else {
            BotSession local6_18_mcd5ffde766e696d8 = sg.BotChatTabs.getPlayableSelectedSession();
            if (local6_18_mcd5ffde766e696d8 == null) {
               ClientChat.send("§c[Bot] " + local4_14_mcd5ffde766e696d8.getNickname() + " сейчас не в игре — сообщение не отправлено");
               return;
            }

            BotSessionManager.getInstance().runInSessionContext(local6_18_mcd5ffde766e696d8, local5_16_mcd5ffde766e696d8);
         }
      }
   }
}
