package net.minecraft.client;

import com.mojang.logging.LogUtils;
import com.mojang.text2speech.Narrator;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.main.SilentInitException;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class GameNarrator {
   public static final Component NO_TITLE = CommonComponents.EMPTY;
   private static final Logger LOGGER = LogUtils.getLogger();
   private final Minecraft minecraft;
   private final Narrator narrator = Narrator.getNarrator();

   public void sayNow(Component arg0_mdcff944db07b7ffe) {
      this.sayNow(arg0_mdcff944db07b7ffe.getString());
   }

   public void sayChat(Component arg0_m06a6a00f944712a5) {
      if (this.getStatus().shouldNarrateChat()) {
         String local2_1_m06a6a00f944712a5 = arg0_m06a6a00f944712a5.getString();
         this.logNarratedMessage(local2_1_m06a6a00f944712a5);
         this.narrator.say(local2_1_m06a6a00f944712a5, false);
      }
   }

   public void sayNow(String arg0_m03107a3950231dcb) {
      if (this.getStatus().shouldNarrateSystem() && !arg0_m03107a3950231dcb.isEmpty()) {
         this.logNarratedMessage(arg0_m03107a3950231dcb);
         if (this.narrator.active()) {
            this.narrator.clear();
            this.narrator.say(arg0_m03107a3950231dcb, true);
         }
      }
   }

   public void checkStatus(boolean arg0_md761001ed96b1f86) {
      if (arg0_md761001ed96b1f86
         && !this.isActive()
         && !TinyFileDialogs.tinyfd_messageBox(
            "Minecraft",
            "Failed to initialize text-to-speech library. Do you want to continue?\nIf this problem persists, please report it at bugs.mojang.com",
            "yesno",
            "error",
            true
         )) {
         throw new GameNarrator.NarratorInitException("Narrator library is not active");
      }
   }

   public void destroy() {
      this.narrator.destroy();
   }

   public boolean isActive() {
      return this.narrator.active();
   }

   public void clear() {
      if (this.getStatus() != NarratorStatus.OFF && this.narrator.active()) {
         this.narrator.clear();
      }
   }

   public void updateNarratorStatus(NarratorStatus arg0_m517bdfb5b2637d38) {
      this.clear();
      this.narrator.say(Component.translatable("options.narrator").append(" : ").append(arg0_m517bdfb5b2637d38.getName()).getString(), true);
      ToastManager local2_1_m517bdfb5b2637d38 = Minecraft.getInstance().getToastManager();
      if (this.narrator.active()) {
         if (arg0_m517bdfb5b2637d38 == NarratorStatus.OFF) {
            SystemToast.addOrUpdate(
               local2_1_m517bdfb5b2637d38, SystemToast.SystemToastId.NARRATOR_TOGGLE, Component.translatable("narrator.toast.disabled"), null
            );
         } else {
            SystemToast.addOrUpdate(
               local2_1_m517bdfb5b2637d38,
               SystemToast.SystemToastId.NARRATOR_TOGGLE,
               Component.translatable("narrator.toast.enabled"),
               arg0_m517bdfb5b2637d38.getName()
            );
         }
      } else {
         SystemToast.addOrUpdate(
            local2_1_m517bdfb5b2637d38,
            SystemToast.SystemToastId.NARRATOR_TOGGLE,
            Component.translatable("narrator.toast.disabled"),
            Component.translatable("options.narrator.notavailable")
         );
      }
   }

   public void say(Component arg0_me1d2eaf9db7a8bd8) {
      String local2_1_me1d2eaf9db7a8bd8 = arg0_me1d2eaf9db7a8bd8.getString();
      if (this.getStatus().shouldNarrateSystem() && !local2_1_me1d2eaf9db7a8bd8.isEmpty()) {
         this.logNarratedMessage(local2_1_me1d2eaf9db7a8bd8);
         this.narrator.say(local2_1_me1d2eaf9db7a8bd8, false);
      }
   }

   private void logNarratedMessage(String arg0_m2c4dbfc3d775b6b5) {
      if (SharedConstants.IS_RUNNING_IN_IDE) {
         LOGGER.debug("Narrating: {}", arg0_m2c4dbfc3d775b6b5.replaceAll("\n", "\\\\n"));
      }
   }

   private NarratorStatus getStatus() {
      return this.minecraft.options.narrator().get();
   }

   public GameNarrator(Minecraft arg0_m1d8001c5b24f5b1f) {
      this.minecraft = arg0_m1d8001c5b24f5b1f;
   }

   @OnlyIn(Dist.CLIENT)
   public static class NarratorInitException extends SilentInitException {
      public NarratorInitException(String var1) {
         super(var1);
      }
   }
}
