package net.minecraft.client;

import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.event.impl.CharTypedEvent;
import britva.client.event.impl.KeyPressEvent;
import britva.client.event.impl.KeyboardBindEvent;
import britva.client.module.impl.player.AutoBuy;
import com.google.common.base.MoreObjects;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.TextureUtil;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.debug.GameModeSwitcherScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.NativeModuleLister;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.ClipboardManager;
import sg.ShaderPackManager;
import sg.GameInputPassthroughScreen;

@OnlyIn(Dist.CLIENT)
public class KeyboardHandler {
   public static final int DEBUG_CRASH_TIME = 10000;
   private final Minecraft minecraft;
   private final com.mojang.blaze3d.platform.ClipboardManager clipboardManager = new com.mojang.blaze3d.platform.ClipboardManager();
   private long debugCrashKeyTime = -1L;
   private long debugCrashKeyReportedTime = -1L;
   private long debugCrashKeyReportedCount = -1L;
   private boolean handledDebugKey;

   public KeyboardHandler(Minecraft arg0_m7ea80aa93e94b8e3) {
      this.minecraft = arg0_m7ea80aa93e94b8e3;
   }

   private void debugComponent(ChatFormatting arg0_md45f50333acd146a, Component arg1_md45f50333acd146a) {
      this.minecraft
         .gui
         .getChat()
         .addMessage(
            Component.empty()
               .append(Component.translatable("debug.prefix").withStyle(arg0_md45f50333acd146a, ChatFormatting.BOLD))
               .append(CommonComponents.SPACE)
               .append(arg1_md45f50333acd146a)
         );
   }

   private void debugFeedback(String arg0_m4fc96f14630fa615, Object... arg1_m4fc96f14630fa615) {
      this.debugFeedbackComponent(Component.literal(MessageFormat.format(arg0_m4fc96f14630fa615, arg1_m4fc96f14630fa615)));
   }

   public void tick() {
      if (this.debugCrashKeyTime > 0L) {
         long local1_1_m1b33822551194e4e = Util.getMillis();
         long local3_2_m1b33822551194e4e = 10000L - (local1_1_m1b33822551194e4e - this.debugCrashKeyTime);
         long local5_3_m1b33822551194e4e = local1_1_m1b33822551194e4e - this.debugCrashKeyReportedTime;
         if (local3_2_m1b33822551194e4e < 0L) {
            if (Screen.hasControlDown()) {
               com.mojang.blaze3d.Blaze3D.youJustLostTheGame();
            }

            String local7_5_m1b33822551194e4e = "Manually triggered debug crash";
            CrashReport local8_6_m1b33822551194e4e = new CrashReport("Manually triggered debug crash", new Throwable("Manually triggered debug crash"));
            CrashReportCategory local9_7_m1b33822551194e4e = local8_6_m1b33822551194e4e.addCategory("Manual crash details");
            NativeModuleLister.addCrashSection(local9_7_m1b33822551194e4e);
            throw new ReportedException(local8_6_m1b33822551194e4e);
         }

         if (local5_3_m1b33822551194e4e >= 1000L) {
            if (this.debugCrashKeyReportedCount == 0L) {
               this.debugFeedbackTranslated("debug.crash.message");
            } else {
               this.debugWarningTranslated("debug.crash.warning", Mth.ceil((float)local3_2_m1b33822551194e4e / 1000.0F));
            }

            this.debugCrashKeyReportedTime = local1_1_m1b33822551194e4e;
            this.debugCrashKeyReportedCount++;
         }
      }
   }

   private void debugFeedbackComponent(Component arg0_mc983c41beb184215) {
      this.debugComponent(ChatFormatting.YELLOW, arg0_mc983c41beb184215);
   }

   private void copyCreateEntityCommand(ResourceLocation arg0_m69c49bec9d6b71ef, Vec3 arg1_m69c49bec9d6b71ef, @Nullable CompoundTag arg2_m69c49bec9d6b71ef) {
      String local4_2_m69c49bec9d6b71ef;
      if (arg2_m69c49bec9d6b71ef != null) {
         arg2_m69c49bec9d6b71ef.remove("UUID");
         arg2_m69c49bec9d6b71ef.remove("Pos");
         arg2_m69c49bec9d6b71ef.remove("Dimension");
         String local5_1_m69c49bec9d6b71ef = NbtUtils.toPrettyComponent(arg2_m69c49bec9d6b71ef).getString();
         local4_2_m69c49bec9d6b71ef = String.format(
            Locale.ROOT,
            "/summon %s %.2f %.2f %.2f %s",
            arg0_m69c49bec9d6b71ef,
            arg1_m69c49bec9d6b71ef.x,
            arg1_m69c49bec9d6b71ef.y,
            arg1_m69c49bec9d6b71ef.z,
            local5_1_m69c49bec9d6b71ef
         );
      } else {
         local4_2_m69c49bec9d6b71ef = String.format(
            Locale.ROOT, "/summon %s %.2f %.2f %.2f", arg0_m69c49bec9d6b71ef, arg1_m69c49bec9d6b71ef.x, arg1_m69c49bec9d6b71ef.y, arg1_m69c49bec9d6b71ef.z
         );
      }

      this.setClipboard(local4_2_m69c49bec9d6b71ef);
   }

   public void keyPress(
      long arg0_mab0307cc57bc01d4, int arg1_mab0307cc57bc01d4, int arg2_mab0307cc57bc01d4, int arg3_mab0307cc57bc01d4, int arg4_mab0307cc57bc01d4
   ) {
      if (arg0_mab0307cc57bc01d4 == this.minecraft.getWindow().getWindow()) {
         KeyPressEvent local7_1_mab0307cc57bc01d4 = new KeyPressEvent(
            arg1_mab0307cc57bc01d4, arg2_mab0307cc57bc01d4, arg3_mab0307cc57bc01d4, arg4_mab0307cc57bc01d4
         );
         BritvaClient.getInstance().getEventBus().post(local7_1_mab0307cc57bc01d4);
         if (local7_1_mab0307cc57bc01d4.isCancelled()) {
            local7_1_mab0307cc57bc01d4.setCancelled(false);
            return;
         }

         this.minecraft.getFramerateLimitTracker().onInputReceived();
         boolean local8_3_mab0307cc57bc01d4 = InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 292);
         if (this.debugCrashKeyTime > 0L) {
            if (!InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 67) || !local8_3_mab0307cc57bc01d4) {
               this.debugCrashKeyTime = -1L;
            }
         } else if (InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), 67) && local8_3_mab0307cc57bc01d4) {
            this.handledDebugKey = true;
            this.debugCrashKeyTime = Util.getMillis();
            this.debugCrashKeyReportedTime = Util.getMillis();
            this.debugCrashKeyReportedCount = 0L;
         }

         if (arg1_mab0307cc57bc01d4 == 296
            && arg3_mab0307cc57bc01d4 == 1
            && (this.minecraft.screen == null || this.minecraft.screen instanceof TitleScreen)
            && sg.ShaderPackManager.requestBufferDump()) {
            return;
         }

         Screen local9_9_mab0307cc57bc01d4 = this.minecraft.screen;
         if (local9_9_mab0307cc57bc01d4 != null) {
            switch (arg1_mab0307cc57bc01d4) {
               case 258:
                  this.minecraft.setLastInputType(InputType.KEYBOARD_TAB);
               case 259:
               case 260:
               case 261:
               default:
                  break;
               case 262:
               case 263:
               case 264:
               case 265:
                  this.minecraft.setLastInputType(InputType.KEYBOARD_ARROW);
            }
         }

         if ((arg3_mab0307cc57bc01d4 == 1 || arg3_mab0307cc57bc01d4 == 0)
            && MinecraftAccess.mc.screen == null
            && (!(this.minecraft.screen instanceof KeyBindsScreen) || ((KeyBindsScreen)local9_9_mab0307cc57bc01d4).lastKeySelection <= Util.getMillis() - 20L)) {
            BritvaClient.getInstance().getEventBus().post(new KeyboardBindEvent(arg1_mab0307cc57bc01d4, arg3_mab0307cc57bc01d4));
         }

         if (arg3_mab0307cc57bc01d4 == 1
            && (!(this.minecraft.screen instanceof KeyBindsScreen) || ((KeyBindsScreen)local9_9_mab0307cc57bc01d4).lastKeySelection <= Util.getMillis() - 20L)) {
            if (this.minecraft.options.keyFullscreen.matches(arg1_mab0307cc57bc01d4, arg2_mab0307cc57bc01d4)) {
               this.minecraft.getWindow().toggleFullScreen();
               this.minecraft.options.fullscreen().set(this.minecraft.getWindow().isFullscreen());
               return;
            }

            if (this.minecraft.options.keyScreenshot.matches(arg1_mab0307cc57bc01d4, arg2_mab0307cc57bc01d4)) {
               if (Screen.hasControlDown()) {
               }

               Screenshot.grab(
                  this.minecraft.gameDirectory,
                  this.minecraft.getMainRenderTarget(),
                  arg0_ma065882d43341e0e -> this.minecraft.execute(() -> this.minecraft.gui.getChat().addMessage(arg0_ma065882d43341e0e))
               );
               return;
            }
         }

         if (arg3_mab0307cc57bc01d4 != 0) {
            boolean local10_24_mab0307cc57bc01d4 = local9_9_mab0307cc57bc01d4 == null
               || !(local9_9_mab0307cc57bc01d4.getFocused() instanceof EditBox)
               || !((EditBox)local9_9_mab0307cc57bc01d4.getFocused()).canConsumeInput();
            if (local10_24_mab0307cc57bc01d4) {
               if (Screen.hasControlDown()
                  && arg1_mab0307cc57bc01d4 == 66
                  && this.minecraft.getNarrator().isActive()
                  && this.minecraft.options.narratorHotkey().get()) {
                  boolean local11_27_mab0307cc57bc01d4 = this.minecraft.options.narrator().get() == NarratorStatus.OFF;
                  this.minecraft.options.narrator().set(NarratorStatus.byId(this.minecraft.options.narrator().get().getId() + 1));
                  this.minecraft.options.save();
                  if (local9_9_mab0307cc57bc01d4 != null) {
                     local9_9_mab0307cc57bc01d4.updateNarratorStatus(local11_27_mab0307cc57bc01d4);
                  }
               }

               LocalPlayer var18 = this.minecraft.player;
            }
         }

         if (local9_9_mab0307cc57bc01d4 != null) {
            try {
               if (arg3_mab0307cc57bc01d4 != 1 && arg3_mab0307cc57bc01d4 != 2) {
                  if (arg3_mab0307cc57bc01d4 == 0
                     && local9_9_mab0307cc57bc01d4.keyReleased(arg1_mab0307cc57bc01d4, arg2_mab0307cc57bc01d4, arg4_mab0307cc57bc01d4)) {
                     return;
                  }
               } else {
                  local9_9_mab0307cc57bc01d4.afterKeyboardAction();
                  if (local9_9_mab0307cc57bc01d4.keyPressed(arg1_mab0307cc57bc01d4, arg2_mab0307cc57bc01d4, arg4_mab0307cc57bc01d4)) {
                     return;
                  }
               }
            } catch (Throwable local10_36_mab0307cc57bc01d4) {
               CrashReport local11_37_mab0307cc57bc01d4 = CrashReport.forThrowable(local10_36_mab0307cc57bc01d4, "keyPressed event handler");
               local9_9_mab0307cc57bc01d4.fillCrashDetails(local11_37_mab0307cc57bc01d4);
               CrashReportCategory local12_38_mab0307cc57bc01d4 = local11_37_mab0307cc57bc01d4.addCategory("Key");
               local12_38_mab0307cc57bc01d4.setDetail("Key", arg1_mab0307cc57bc01d4);
               local12_38_mab0307cc57bc01d4.setDetail("Scancode", arg2_mab0307cc57bc01d4);
               local12_38_mab0307cc57bc01d4.setDetail("Mods", arg4_mab0307cc57bc01d4);
               throw new ReportedException(local11_37_mab0307cc57bc01d4);
            }
         }

         InputConstants.Key local10_40_mab0307cc57bc01d4 = InputConstants.getKey(arg1_mab0307cc57bc01d4, arg2_mab0307cc57bc01d4);
         Screen local13_41_mab0307cc57bc01d4 = this.minecraft.screen;
         boolean local11_47_mab0307cc57bc01d4 = local13_41_mab0307cc57bc01d4 == null
            || local13_41_mab0307cc57bc01d4 instanceof sg.GameInputPassthroughScreen local14_42_mab0307cc57bc01d4 && local14_42_mab0307cc57bc01d4.passesGameInput()
            || AutoBuy.isSuppressedContainerScreen(local13_41_mab0307cc57bc01d4);
         boolean local12_52_mab0307cc57bc01d4;
         if (local11_47_mab0307cc57bc01d4
            || this.minecraft.screen instanceof PauseScreen local14_48_mab0307cc57bc01d4 && !local14_48_mab0307cc57bc01d4.showsPauseMenu()) {
            local12_52_mab0307cc57bc01d4 = true;
         } else {
            local12_52_mab0307cc57bc01d4 = false;
         }

         boolean local13_53_mab0307cc57bc01d4 = local12_52_mab0307cc57bc01d4;
         if (arg3_mab0307cc57bc01d4 == 0) {
            KeyMapping.set(local10_40_mab0307cc57bc01d4, false);
            if (local13_53_mab0307cc57bc01d4 && arg1_mab0307cc57bc01d4 == 292) {
               if (this.handledDebugKey) {
                  this.handledDebugKey = false;
               } else {
                  this.minecraft.getDebugOverlay().toggleOverlay();
               }
            }
         } else {
            boolean local14_56_mab0307cc57bc01d4 = false;
            if (local13_53_mab0307cc57bc01d4) {
               if (arg1_mab0307cc57bc01d4 == 293 && this.minecraft.gameRenderer != null) {
                  this.minecraft.gameRenderer.togglePostEffect();
               }

               if (arg1_mab0307cc57bc01d4 == 256) {
                  this.minecraft.pauseGame(local8_3_mab0307cc57bc01d4);
                  local14_56_mab0307cc57bc01d4 |= local8_3_mab0307cc57bc01d4;
               }

               local14_56_mab0307cc57bc01d4 |= local8_3_mab0307cc57bc01d4 && this.handleDebugKeys(arg1_mab0307cc57bc01d4);
               this.handledDebugKey |= local14_56_mab0307cc57bc01d4;
               if (arg1_mab0307cc57bc01d4 == 290) {
                  this.minecraft.options.hideGui = !this.minecraft.options.hideGui;
               }

               if (this.minecraft.getDebugOverlay().showProfilerChart()
                  && !local8_3_mab0307cc57bc01d4
                  && arg1_mab0307cc57bc01d4 >= 48
                  && arg1_mab0307cc57bc01d4 <= 57) {
                  this.minecraft.getDebugOverlay().getProfilerPieChart().profilerPieChartKeyPress(arg1_mab0307cc57bc01d4 - 48);
               }
            }

            if (local11_47_mab0307cc57bc01d4) {
               if (local14_56_mab0307cc57bc01d4) {
                  KeyMapping.set(local10_40_mab0307cc57bc01d4, false);
               } else {
                  KeyMapping.set(local10_40_mab0307cc57bc01d4, true);
                  KeyMapping.click(local10_40_mab0307cc57bc01d4);
               }
            }
         }
      }
   }

   public void setClipboard(String arg0_m449e9df8660ba00d) {
      if (!arg0_m449e9df8660ba00d.isEmpty()) {
         this.clipboardManager.setClipboard(this.minecraft.getWindow().getWindow(), arg0_m449e9df8660ba00d);
      }
   }

   private boolean handleDebugKeys(int arg0_m12b9fe4127e98494) {
      if (this.debugCrashKeyTime > 0L && this.debugCrashKeyTime < Util.getMillis() - 100L) {
         return true;
      }

      switch (arg0_m12b9fe4127e98494) {
         case 49:
            this.minecraft.getDebugOverlay().toggleProfilerChart();
            return true;
         case 50:
            this.minecraft.getDebugOverlay().toggleFpsCharts();
            return true;
         case 51:
            this.minecraft.getDebugOverlay().toggleNetworkCharts();
            return true;
         case 65:
            this.minecraft.levelRenderer.allChanged();
            this.debugFeedbackTranslated("debug.reload_chunks.message");
            return true;
         case 66:
            boolean local2_9_m12b9fe4127e98494 = !this.minecraft.getEntityRenderDispatcher().shouldRenderHitBoxes();
            this.minecraft.getEntityRenderDispatcher().setRenderHitBoxes(local2_9_m12b9fe4127e98494);
            this.debugFeedbackTranslated(local2_9_m12b9fe4127e98494 ? "debug.show_hitboxes.on" : "debug.show_hitboxes.off");
            return true;
         case 67:
            if (this.minecraft.player.isReducedDebugInfo()) {
               return false;
            } else {
               ClientPacketListener local3_14_m12b9fe4127e98494 = this.minecraft.player.connection;
               if (local3_14_m12b9fe4127e98494 == null) {
                  return false;
               }

               this.debugFeedbackTranslated("debug.copy_location.message");
               this.setClipboard(
                  String.format(
                     Locale.ROOT,
                     "/execute in %s run tp @s %.2f %.2f %.2f %.2f %.2f",
                     this.minecraft.player.level().dimension().location(),
                     this.minecraft.player.getX(),
                     this.minecraft.player.getY(),
                     this.minecraft.player.getZ(),
                     this.minecraft.player.getYRot(),
                     this.minecraft.player.getXRot()
                  )
               );
               return true;
            }
         case 68:
            if (this.minecraft.gui != null) {
               this.minecraft.gui.getChat().clearMessages(false);
            }

            return true;
         case 71:
            boolean local3_19_m12b9fe4127e98494 = this.minecraft.debugRenderer.switchRenderChunkborder();
            this.debugFeedbackTranslated(local3_19_m12b9fe4127e98494 ? "debug.chunk_boundaries.on" : "debug.chunk_boundaries.off");
            return true;
         case 72:
            this.minecraft.options.advancedItemTooltips = !this.minecraft.options.advancedItemTooltips;
            this.debugFeedbackTranslated(this.minecraft.options.advancedItemTooltips ? "debug.advanced_tooltips.on" : "debug.advanced_tooltips.off");
            this.minecraft.options.save();
            return true;
         case 73:
            if (!this.minecraft.player.isReducedDebugInfo()) {
               this.copyRecreateCommand(this.minecraft.player.hasPermissions(2), !Screen.hasShiftDown());
            }

            return true;
         case 76:
            if (this.minecraft.debugClientMetricsStart(this::debugFeedbackComponent)) {
               this.debugFeedbackTranslated("debug.profiling.start", 10);
            }

            return true;
         case 78:
            if (!this.minecraft.player.hasPermissions(2)) {
               this.debugFeedbackTranslated("debug.creative_spectator.error");
            } else if (!this.minecraft.player.isSpectator()) {
               this.minecraft.player.connection.sendUnsignedCommand("gamemode spectator");
            } else {
               this.minecraft
                  .player
                  .connection
                  .sendUnsignedCommand("gamemode " + MoreObjects.firstNonNull(this.minecraft.gameMode.getPreviousPlayerMode(), GameType.CREATIVE).getName());
            }

            return true;
         case 80:
            this.minecraft.options.pauseOnLostFocus = !this.minecraft.options.pauseOnLostFocus;
            this.minecraft.options.save();
            this.debugFeedbackTranslated(this.minecraft.options.pauseOnLostFocus ? "debug.pause_focus.on" : "debug.pause_focus.off");
            return true;
         case 81:
            this.debugFeedbackTranslated("debug.help.message");
            ChatComponent local4_43_m12b9fe4127e98494 = this.minecraft.gui.getChat();
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.reload_chunks.help"));
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.show_hitboxes.help"));
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.copy_location.help"));
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.clear_chat.help"));
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.chunk_boundaries.help"));
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.advanced_tooltips.help"));
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.inspect.help"));
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.profiling.help"));
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.creative_spectator.help"));
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.pause_focus.help"));
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.help.help"));
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.dump_dynamic_textures.help"));
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.reload_resourcepacks.help"));
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.pause.help"));
            local4_43_m12b9fe4127e98494.addMessage(Component.translatable("debug.gamemodes.help"));
            return true;
         case 83:
            Path local5_45_m12b9fe4127e98494 = this.minecraft.gameDirectory.toPath().toAbsolutePath();
            Path local6_46_m12b9fe4127e98494 = TextureUtil.getDebugTexturePath(local5_45_m12b9fe4127e98494);
            this.minecraft.getTextureManager().dumpAllSheets(local6_46_m12b9fe4127e98494);
            Component local7_47_m12b9fe4127e98494 = Component.literal(local5_45_m12b9fe4127e98494.relativize(local6_46_m12b9fe4127e98494).toString())
               .withStyle(ChatFormatting.UNDERLINE)
               .withStyle(
                  arg1_mdaf94a20074c071d -> arg1_mdaf94a20074c071d.withClickEvent(
                     new ClickEvent(ClickEvent.Action.OPEN_FILE, local6_46_m12b9fe4127e98494.toFile().toString())
                  )
               );
            this.debugFeedbackTranslated("debug.dump_dynamic_textures", local7_47_m12b9fe4127e98494);
            return true;
         case 84:
            this.debugFeedbackTranslated("debug.reload_resourcepacks.message");
            this.minecraft.reloadResourcePacks();
            return true;
         case 293:
            if (!this.minecraft.player.hasPermissions(2)) {
               this.debugFeedbackTranslated("debug.gamemodes.error");
            } else {
               this.minecraft.setScreen(new GameModeSwitcherScreen());
            }

            return true;
         default:
            return false;
      }
   }

   private void copyCreateBlockCommand(BlockState arg0_m9840a3de0462c927, BlockPos arg1_m9840a3de0462c927, @Nullable CompoundTag arg2_m9840a3de0462c927) {
      StringBuilder local4_1_m9840a3de0462c927 = new StringBuilder(BlockStateParser.serialize(arg0_m9840a3de0462c927));
      if (arg2_m9840a3de0462c927 != null) {
         local4_1_m9840a3de0462c927.append(arg2_m9840a3de0462c927);
      }

      String local5_3_m9840a3de0462c927 = String.format(
         Locale.ROOT,
         "/setblock %d %d %d %s",
         arg1_m9840a3de0462c927.getX(),
         arg1_m9840a3de0462c927.getY(),
         arg1_m9840a3de0462c927.getZ(),
         local4_1_m9840a3de0462c927
      );
      this.setClipboard(local5_3_m9840a3de0462c927);
   }

   private void charTyped(long arg0_ma96f0132b4fd6922, int arg1_ma96f0132b4fd6922, int arg2_ma96f0132b4fd6922) {
      if (arg0_ma96f0132b4fd6922 == this.minecraft.getWindow().getWindow()) {
         if (Character.isBmpCodePoint(arg1_ma96f0132b4fd6922)) {
            CharTypedEvent local5_1_ma96f0132b4fd6922 = new CharTypedEvent((char)arg1_ma96f0132b4fd6922, arg2_ma96f0132b4fd6922);
            BritvaClient.getInstance().getEventBus().post(local5_1_ma96f0132b4fd6922);
            if (local5_1_ma96f0132b4fd6922.isCancelled()) {
               local5_1_ma96f0132b4fd6922.setCancelled(false);
               return;
            }
         }

         Screen local5_3_ma96f0132b4fd6922 = this.minecraft.screen;
         if (local5_3_ma96f0132b4fd6922 != null && this.minecraft.getOverlay() == null) {
            try {
               if (Character.isBmpCodePoint(arg1_ma96f0132b4fd6922)) {
                  local5_3_ma96f0132b4fd6922.charTyped((char)arg1_ma96f0132b4fd6922, arg2_ma96f0132b4fd6922);
               } else if (Character.isValidCodePoint(arg1_ma96f0132b4fd6922)) {
                  local5_3_ma96f0132b4fd6922.charTyped(Character.highSurrogate(arg1_ma96f0132b4fd6922), arg2_ma96f0132b4fd6922);
                  local5_3_ma96f0132b4fd6922.charTyped(Character.lowSurrogate(arg1_ma96f0132b4fd6922), arg2_ma96f0132b4fd6922);
               }
            } catch (Throwable local6_8_ma96f0132b4fd6922) {
               CrashReport local7_9_ma96f0132b4fd6922 = CrashReport.forThrowable(local6_8_ma96f0132b4fd6922, "charTyped event handler");
               local5_3_ma96f0132b4fd6922.fillCrashDetails(local7_9_ma96f0132b4fd6922);
               CrashReportCategory local8_10_ma96f0132b4fd6922 = local7_9_ma96f0132b4fd6922.addCategory("Key");
               local8_10_ma96f0132b4fd6922.setDetail("Codepoint", arg1_ma96f0132b4fd6922);
               local8_10_ma96f0132b4fd6922.setDetail("Mods", arg2_ma96f0132b4fd6922);
               throw new ReportedException(local7_9_ma96f0132b4fd6922);
            }
         }
      }
   }

   public void setup(long arg0_mfffe2e8271e2eff9) {
      InputConstants.setupKeyboardCallbacks(
         arg0_mfffe2e8271e2eff9,
         (arg0_m25f5273fa6cbea3a, arg1_m25f5273fa6cbea3a, arg2_m25f5273fa6cbea3a, arg3_m25f5273fa6cbea3a, arg4_m25f5273fa6cbea3a) -> this.minecraft
            .execute(
               () -> this.keyPress(arg0_m25f5273fa6cbea3a, arg1_m25f5273fa6cbea3a, arg2_m25f5273fa6cbea3a, arg3_m25f5273fa6cbea3a, arg4_m25f5273fa6cbea3a)
            ),
         (arg0_m47d4a81c1622baa3, arg1_m47d4a81c1622baa3, arg2_m47d4a81c1622baa3) -> this.minecraft
            .execute(() -> this.charTyped(arg0_m47d4a81c1622baa3, arg1_m47d4a81c1622baa3, arg2_m47d4a81c1622baa3))
      );
   }

   private void debugFeedbackTranslated(String arg0_m5f3a9e27d25363d1, Object... arg1_m5f3a9e27d25363d1) {
      this.debugFeedbackComponent(Component.translatableEscape(arg0_m5f3a9e27d25363d1, arg1_m5f3a9e27d25363d1));
   }

   public String getClipboard() {
      return this.clipboardManager.getClipboard(this.minecraft.getWindow().getWindow(), (arg0_m946138313d283c59, arg1_m946138313d283c59) -> {
         if (arg0_m946138313d283c59 != 65545) {
            this.minecraft.getWindow().defaultErrorCallback(arg0_m946138313d283c59, arg1_m946138313d283c59);
         }
      });
   }

   private void debugWarningTranslated(String arg0_mb76c79a7eb5d9017, Object... arg1_mb76c79a7eb5d9017) {
      this.debugComponent(ChatFormatting.RED, Component.translatableEscape(arg0_mb76c79a7eb5d9017, arg1_mb76c79a7eb5d9017));
   }

   private void copyRecreateCommand(boolean arg0_me39c72a452bbc4bc, boolean arg1_me39c72a452bbc4bc) {
      HitResult local3_1_me39c72a452bbc4bc = this.minecraft.hitResult;
      if (local3_1_me39c72a452bbc4bc != null) {
         switch (local3_1_me39c72a452bbc4bc.getType()) {
            case BLOCK:
               BlockPos local4_3_me39c72a452bbc4bc = ((BlockHitResult)local3_1_me39c72a452bbc4bc).getBlockPos();
               Level local5_4_me39c72a452bbc4bc = this.minecraft.player.level();
               BlockState local6_5_me39c72a452bbc4bc = local5_4_me39c72a452bbc4bc.getBlockState(local4_3_me39c72a452bbc4bc);
               if (arg0_me39c72a452bbc4bc) {
                  if (arg1_me39c72a452bbc4bc) {
                     this.minecraft.player.connection.getDebugQueryHandler().queryBlockEntityTag(local4_3_me39c72a452bbc4bc, arg2_m15b43d570d563199 -> {
                        this.copyCreateBlockCommand(local6_5_me39c72a452bbc4bc, local4_3_me39c72a452bbc4bc, arg2_m15b43d570d563199);
                        this.debugFeedbackTranslated("debug.inspect.server.block");
                     });
                  } else {
                     BlockEntity local7_7_me39c72a452bbc4bc = local5_4_me39c72a452bbc4bc.getBlockEntity(local4_3_me39c72a452bbc4bc);
                     CompoundTag local8_10_me39c72a452bbc4bc = local7_7_me39c72a452bbc4bc != null
                        ? local7_7_me39c72a452bbc4bc.saveWithoutMetadata(local5_4_me39c72a452bbc4bc.registryAccess())
                        : null;
                     this.copyCreateBlockCommand(local6_5_me39c72a452bbc4bc, local4_3_me39c72a452bbc4bc, local8_10_me39c72a452bbc4bc);
                     this.debugFeedbackTranslated("debug.inspect.client.block");
                  }
               } else {
                  this.copyCreateBlockCommand(local6_5_me39c72a452bbc4bc, local4_3_me39c72a452bbc4bc, null);
                  this.debugFeedbackTranslated("debug.inspect.client.block");
               }
               break;
            case ENTITY:
               Entity local7_14_me39c72a452bbc4bc = ((EntityHitResult)local3_1_me39c72a452bbc4bc).getEntity();
               ResourceLocation local8_15_me39c72a452bbc4bc = BuiltInRegistries.ENTITY_TYPE.getKey(local7_14_me39c72a452bbc4bc.getType());
               if (arg0_me39c72a452bbc4bc) {
                  if (arg1_me39c72a452bbc4bc) {
                     this.minecraft.player.connection.getDebugQueryHandler().queryEntityTag(local7_14_me39c72a452bbc4bc.getId(), arg2_mc6f5ef77e99d7227 -> {
                        this.copyCreateEntityCommand(local8_15_me39c72a452bbc4bc, local7_14_me39c72a452bbc4bc.position(), arg2_mc6f5ef77e99d7227);
                        this.debugFeedbackTranslated("debug.inspect.server.entity");
                     });
                  } else {
                     CompoundTag local9_17_me39c72a452bbc4bc = local7_14_me39c72a452bbc4bc.saveWithoutId(new CompoundTag());
                     this.copyCreateEntityCommand(local8_15_me39c72a452bbc4bc, local7_14_me39c72a452bbc4bc.position(), local9_17_me39c72a452bbc4bc);
                     this.debugFeedbackTranslated("debug.inspect.client.entity");
                  }
               } else {
                  this.copyCreateEntityCommand(local8_15_me39c72a452bbc4bc, local7_14_me39c72a452bbc4bc.position(), null);
                  this.debugFeedbackTranslated("debug.inspect.client.entity");
               }
         }
      }
   }
}
