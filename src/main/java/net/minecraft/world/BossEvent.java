package net.minecraft.world;

import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public abstract class BossEvent {
   private final UUID id;
   protected Component name;
   protected float progress;
   protected BossEvent.BossBarColor color;
   protected BossEvent.BossBarOverlay overlay;
   protected boolean darkenScreen;
   protected boolean playBossMusic;
   protected boolean createWorldFog;

   public BossEvent setPlayBossMusic(boolean arg0_m3a3793743b17d858) {
      this.playBossMusic = arg0_m3a3793743b17d858;
      return this;
   }

   public Component getName() {
      return this.name;
   }

   public BossEvent.BossBarColor getColor() {
      return this.color;
   }

   public BossEvent(
      UUID arg0_me55fd890e0cb5cfe,
      Component arg1_me55fd890e0cb5cfe,
      BossEvent.BossBarColor arg2_me55fd890e0cb5cfe,
      BossEvent.BossBarOverlay arg3_me55fd890e0cb5cfe
   ) {
      this.id = arg0_me55fd890e0cb5cfe;
      this.name = arg1_me55fd890e0cb5cfe;
      this.color = arg2_me55fd890e0cb5cfe;
      this.overlay = arg3_me55fd890e0cb5cfe;
      this.progress = 1.0F;
   }

   public boolean shouldDarkenScreen() {
      return this.darkenScreen;
   }

   public void setProgress(float arg0_m73f922be2128d174) {
      this.progress = arg0_m73f922be2128d174;
   }

   public UUID getId() {
      return this.id;
   }

   public void setName(Component arg0_mff4b78d1118c6ab9) {
      this.name = arg0_mff4b78d1118c6ab9;
   }

   public void setColor(BossEvent.BossBarColor arg0_md76e7a3682b3d79c) {
      this.color = arg0_md76e7a3682b3d79c;
   }

   public BossEvent setCreateWorldFog(boolean arg0_m2e7cec98cf70379f) {
      this.createWorldFog = arg0_m2e7cec98cf70379f;
      return this;
   }

   public BossEvent.BossBarOverlay getOverlay() {
      return this.overlay;
   }

   public void setOverlay(BossEvent.BossBarOverlay arg0_m2b86b0d5f4ba3c83) {
      this.overlay = arg0_m2b86b0d5f4ba3c83;
   }

   public boolean shouldCreateWorldFog() {
      return this.createWorldFog;
   }

   public float getProgress() {
      return this.progress;
   }

   public boolean shouldPlayBossMusic() {
      return this.playBossMusic;
   }

   public BossEvent setDarkenScreen(boolean arg0_mb070553378474396) {
      this.darkenScreen = arg0_mb070553378474396;
      return this;
   }

   public enum BossBarColor {
      PINK("pink", ChatFormatting.RED),
      BLUE("blue", ChatFormatting.BLUE),
      RED("red", ChatFormatting.DARK_RED),
      GREEN("green", ChatFormatting.GREEN),
      YELLOW("yellow", ChatFormatting.YELLOW),
      PURPLE("purple", ChatFormatting.DARK_BLUE),
      WHITE("white", ChatFormatting.WHITE);

      private final String name;
      private final ChatFormatting formatting;

      BossBarColor(String var3, ChatFormatting var4) {
         this.name = var3;
         this.formatting = var4;
      }

      public ChatFormatting getFormatting() {
         return this.formatting;
      }

      public String getName() {
         return this.name;
      }

      public static BossEvent.BossBarColor byName(String var0) {
         for (BossEvent.BossBarColor var4 : values()) {
            if (var4.name.equals(var0)) {
               return var4;
            }
         }

         return WHITE;
      }
   }

   public enum BossBarOverlay {
      PROGRESS("progress"),
      NOTCHED_6("notched_6"),
      NOTCHED_10("notched_10"),
      NOTCHED_12("notched_12"),
      NOTCHED_20("notched_20");

      private final String name;

      BossBarOverlay(String var3) {
         this.name = var3;
      }

      public String getName() {
         return this.name;
      }

      public static BossEvent.BossBarOverlay byName(String var0) {
         for (BossEvent.BossBarOverlay var4 : values()) {
            if (var4.name.equals(var0)) {
               return var4;
            }
         }

         return PROGRESS;
      }
   }
}
