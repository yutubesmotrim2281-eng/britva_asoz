package net.minecraft.client.gui.components;

import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.event.impl.OverlayRenderEvent;
import britva.client.event.impl.RenderEvent;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BossHealthOverlay {
   private static final ResourceLocation[] BAR_BACKGROUND_SPRITES = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("boss_bar/pink_background"),
      ResourceLocation.withDefaultNamespace("boss_bar/blue_background"),
      ResourceLocation.withDefaultNamespace("boss_bar/red_background"),
      ResourceLocation.withDefaultNamespace("boss_bar/green_background"),
      ResourceLocation.withDefaultNamespace("boss_bar/yellow_background"),
      ResourceLocation.withDefaultNamespace("boss_bar/purple_background"),
      ResourceLocation.withDefaultNamespace("boss_bar/white_background")
   };
   private static final ResourceLocation[] BAR_PROGRESS_SPRITES = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("boss_bar/pink_progress"),
      ResourceLocation.withDefaultNamespace("boss_bar/blue_progress"),
      ResourceLocation.withDefaultNamespace("boss_bar/red_progress"),
      ResourceLocation.withDefaultNamespace("boss_bar/green_progress"),
      ResourceLocation.withDefaultNamespace("boss_bar/yellow_progress"),
      ResourceLocation.withDefaultNamespace("boss_bar/purple_progress"),
      ResourceLocation.withDefaultNamespace("boss_bar/white_progress")
   };
   private static final ResourceLocation[] OVERLAY_BACKGROUND_SPRITES = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("boss_bar/notched_6_background"),
      ResourceLocation.withDefaultNamespace("boss_bar/notched_10_background"),
      ResourceLocation.withDefaultNamespace("boss_bar/notched_12_background"),
      ResourceLocation.withDefaultNamespace("boss_bar/notched_20_background")
   };
   private static final ResourceLocation[] OVERLAY_PROGRESS_SPRITES = new ResourceLocation[]{
      ResourceLocation.withDefaultNamespace("boss_bar/notched_6_progress"),
      ResourceLocation.withDefaultNamespace("boss_bar/notched_10_progress"),
      ResourceLocation.withDefaultNamespace("boss_bar/notched_12_progress"),
      ResourceLocation.withDefaultNamespace("boss_bar/notched_20_progress")
   };
   private final Minecraft minecraft;
   final Map<UUID, LerpingBossEvent> events = Maps.newLinkedHashMap();
   public static boolean isHub = false;
   Minecraft mc = Minecraft.getInstance();
   public static boolean prova = false;
   public static String bossText = "";

   public void britvaUpdateState() {
      if (!this.events.isEmpty()) {
         for (LerpingBossEvent local2_2_m1215216218d47060 : this.events.values()) {
            String local3_3_m1215216218d47060 = local2_2_m1215216218d47060.getName().getString();
            prova = local3_3_m1215216218d47060.contains("У вас осталось времени");
            bossText = local3_3_m1215216218d47060;
         }
      }

      this.updateHubStatus();
   }

   public void render(GuiGraphics arg0_md86b09746f03c52d) {
      OverlayRenderEvent local2_1_md86b09746f03c52d = new OverlayRenderEvent(OverlayRenderEvent.OverlayType.BOSS_LINE);
      BritvaClient.getInstance().getEventBus().post(local2_1_md86b09746f03c52d);
      if (local2_1_md86b09746f03c52d.isCancelled()) {
         local2_1_md86b09746f03c52d.setCancelled(false);
      } else {
         if (!this.events.isEmpty()) {
            ProfilerFiller local3_3_md86b09746f03c52d = Profiler.get();
            local3_3_md86b09746f03c52d.push("bossHealth");
            int local4_4_md86b09746f03c52d = arg0_md86b09746f03c52d.guiWidth();
            int local5_5_md86b09746f03c52d = 12;

            for (LerpingBossEvent local7_7_md86b09746f03c52d : this.events.values()) {
               int local8_8_md86b09746f03c52d = local4_4_md86b09746f03c52d / 2 - 91;
               this.drawBar(arg0_md86b09746f03c52d, local8_8_md86b09746f03c52d, local5_5_md86b09746f03c52d, local7_7_md86b09746f03c52d);
               Component local9_9_md86b09746f03c52d = local7_7_md86b09746f03c52d.getName();
               String local10_10_md86b09746f03c52d = local9_9_md86b09746f03c52d.getString();
               prova = local10_10_md86b09746f03c52d.contains("У вас осталось времени");
               bossText = local10_10_md86b09746f03c52d;
               int local11_11_md86b09746f03c52d = this.minecraft.font.width(local9_9_md86b09746f03c52d);
               int local12_12_md86b09746f03c52d = local4_4_md86b09746f03c52d / 2 - local11_11_md86b09746f03c52d / 2;
               int local13_13_md86b09746f03c52d = local5_5_md86b09746f03c52d - 9;
               arg0_md86b09746f03c52d.drawString(
                  this.minecraft.font, local9_9_md86b09746f03c52d, local12_12_md86b09746f03c52d, local13_13_md86b09746f03c52d, 16777215
               );
               local5_5_md86b09746f03c52d += 19;
               if (local5_5_md86b09746f03c52d >= arg0_md86b09746f03c52d.guiHeight() / 3) {
                  break;
               }
            }

            local3_3_md86b09746f03c52d.pop();
         }

         this.updateHubStatus();
         BritvaClient.getInstance()
            .getEventBus()
            .post(new RenderEvent.HudRenderEvent.PostBossOverlayRenderEvent(MinecraftAccess.partialTick, arg0_md86b09746f03c52d, this.minecraft.getWindow()));
      }
   }

   private void drawBar(
      GuiGraphics arg0_mf2372272fd406978,
      int arg1_mf2372272fd406978,
      int arg2_mf2372272fd406978,
      BossEvent arg3_mf2372272fd406978,
      int arg4_mf2372272fd406978,
      ResourceLocation[] arg5_mf2372272fd406978,
      ResourceLocation[] arg6_mf2372272fd406978
   ) {
      arg0_mf2372272fd406978.blitSprite(
         RenderType::guiTextured,
         arg5_mf2372272fd406978[arg3_mf2372272fd406978.getColor().ordinal()],
         182,
         5,
         0,
         0,
         arg1_mf2372272fd406978,
         arg2_mf2372272fd406978,
         arg4_mf2372272fd406978,
         5
      );
      if (arg3_mf2372272fd406978.getOverlay() != BossEvent.BossBarOverlay.PROGRESS) {
         arg0_mf2372272fd406978.blitSprite(
            RenderType::guiTextured,
            arg6_mf2372272fd406978[arg3_mf2372272fd406978.getOverlay().ordinal() - 1],
            182,
            5,
            0,
            0,
            arg1_mf2372272fd406978,
            arg2_mf2372272fd406978,
            arg4_mf2372272fd406978,
            5
         );
      }
   }

   private void drawBar(GuiGraphics arg0_mb256dfbba1e5be42, int arg1_mb256dfbba1e5be42, int arg2_mb256dfbba1e5be42, BossEvent arg3_mb256dfbba1e5be42) {
      this.drawBar(
         arg0_mb256dfbba1e5be42,
         arg1_mb256dfbba1e5be42,
         arg2_mb256dfbba1e5be42,
         arg3_mb256dfbba1e5be42,
         182,
         BAR_BACKGROUND_SPRITES,
         OVERLAY_BACKGROUND_SPRITES
      );
      int local5_1_mb256dfbba1e5be42 = Mth.lerpDiscrete(arg3_mb256dfbba1e5be42.getProgress(), 0, 182);
      if (local5_1_mb256dfbba1e5be42 > 0) {
         this.drawBar(
            arg0_mb256dfbba1e5be42,
            arg1_mb256dfbba1e5be42,
            arg2_mb256dfbba1e5be42,
            arg3_mb256dfbba1e5be42,
            local5_1_mb256dfbba1e5be42,
            BAR_PROGRESS_SPRITES,
            OVERLAY_PROGRESS_SPRITES
         );
      }
   }

   public boolean shouldPlayMusic() {
      if (!this.events.isEmpty()) {
         for (BossEvent local2_2_mb32a34d794569b6e : this.events.values()) {
            if (local2_2_mb32a34d794569b6e.shouldPlayBossMusic()) {
               return true;
            }
         }
      }

      return false;
   }

   public void reset() {
      this.events.clear();
   }

   public void update(ClientboundBossEventPacket arg0_m90990465dc76f584) {
      arg0_m90990465dc76f584.dispatch(
         new ClientboundBossEventPacket.Handler() {
            @Override
            public void updateStyle(UUID arg0_mc16b9681b21cb5c1, BossEvent.BossBarColor arg1_mc16b9681b21cb5c1, BossEvent.BossBarOverlay arg2_mc16b9681b21cb5c1) {
               LerpingBossEvent local4_1_mc16b9681b21cb5c1 = BossHealthOverlay.this.events.get(arg0_mc16b9681b21cb5c1);
               if (local4_1_mc16b9681b21cb5c1 != null) {
                  local4_1_mc16b9681b21cb5c1.setColor(arg1_mc16b9681b21cb5c1);
                  local4_1_mc16b9681b21cb5c1.setOverlay(arg2_mc16b9681b21cb5c1);
               }
            }

            @Override
            public void updateProgress(UUID arg0_md0ef65a539fe7fe3, float arg1_md0ef65a539fe7fe3) {
               LerpingBossEvent local3_1_md0ef65a539fe7fe3 = BossHealthOverlay.this.events.get(arg0_md0ef65a539fe7fe3);
               if (local3_1_md0ef65a539fe7fe3 != null) {
                  local3_1_md0ef65a539fe7fe3.setProgress(arg1_md0ef65a539fe7fe3);
               }
            }

            @Override
            public void add(
               UUID arg0_m79fbe9470a20d30c,
               Component arg1_m79fbe9470a20d30c,
               float arg2_m79fbe9470a20d30c,
               BossEvent.BossBarColor arg3_m79fbe9470a20d30c,
               BossEvent.BossBarOverlay arg4_m79fbe9470a20d30c,
               boolean arg5_m79fbe9470a20d30c,
               boolean arg6_m79fbe9470a20d30c,
               boolean arg7_m79fbe9470a20d30c
            ) {
               BossHealthOverlay.this.events
                  .put(
                     arg0_m79fbe9470a20d30c,
                     new LerpingBossEvent(
                        arg0_m79fbe9470a20d30c,
                        arg1_m79fbe9470a20d30c,
                        arg2_m79fbe9470a20d30c,
                        arg3_m79fbe9470a20d30c,
                        arg4_m79fbe9470a20d30c,
                        arg5_m79fbe9470a20d30c,
                        arg6_m79fbe9470a20d30c,
                        arg7_m79fbe9470a20d30c
                     )
                  );
            }

            @Override
            public void remove(UUID arg0_me325cea44afe4eda) {
               BossHealthOverlay.this.events.remove(arg0_me325cea44afe4eda);
            }

            @Override
            public void updateName(UUID arg0_m289939cc299d6adf, Component arg1_m289939cc299d6adf) {
               LerpingBossEvent local3_1_m289939cc299d6adf = BossHealthOverlay.this.events.get(arg0_m289939cc299d6adf);
               if (local3_1_m289939cc299d6adf != null) {
                  local3_1_m289939cc299d6adf.setName(arg1_m289939cc299d6adf);
               }
            }

            @Override
            public void updateProperties(
               UUID arg0_mc94c9c68b647995b, boolean arg1_mc94c9c68b647995b, boolean arg2_mc94c9c68b647995b, boolean arg3_mc94c9c68b647995b
            ) {
               LerpingBossEvent local5_1_mc94c9c68b647995b = BossHealthOverlay.this.events.get(arg0_mc94c9c68b647995b);
               if (local5_1_mc94c9c68b647995b != null) {
                  local5_1_mc94c9c68b647995b.setDarkenScreen(arg1_mc94c9c68b647995b);
                  local5_1_mc94c9c68b647995b.setPlayBossMusic(arg2_mc94c9c68b647995b);
                  local5_1_mc94c9c68b647995b.setCreateWorldFog(arg3_mc94c9c68b647995b);
               }
            }
         }
      );
   }

   public boolean shouldCreateWorldFog() {
      if (!this.events.isEmpty()) {
         for (BossEvent local2_2_m05f59e55c5358193 : this.events.values()) {
            if (local2_2_m05f59e55c5358193.shouldCreateWorldFog()) {
               return true;
            }
         }
      }

      return false;
   }

   public Collection<LerpingBossEvent> britvaEvents() {
      return this.events.values();
   }

   private void updateHubStatus() {
      if (this.mc.level != null && this.mc.player != null) {
         if (this.mc.level.dimension() == Level.NETHER) {
            isHub = false;
         } else {
            boolean local1_4_mc6701555aa9a09e3 = this.updateAnarchy();
            if (local1_4_mc6701555aa9a09e3) {
               isHub = false;
            } else {
               boolean local2_6_mc6701555aa9a09e3 = false;

               for (Entity local4_8_mc6701555aa9a09e3 : this.mc.level.entitiesForRendering()) {
                  if (local4_8_mc6701555aa9a09e3 != this.mc.player && "s_funtime_3".equals(local4_8_mc6701555aa9a09e3.getName().getString())) {
                     local2_6_mc6701555aa9a09e3 = true;
                     break;
                  }
               }

               isHub = local2_6_mc6701555aa9a09e3;
            }
         }
      } else {
         isHub = false;
      }
   }

   public BossHealthOverlay(Minecraft arg0_m4828cf2266890831) {
      this.minecraft = arg0_m4828cf2266890831;
   }

   boolean updateAnarchy() {
      if (this.mc.level == null) {
         return false;
      }

      Scoreboard local1_2_md80341713fff88d9 = this.mc.level.getScoreboard();

      for (Objective local3_4_md80341713fff88d9 : local1_2_md80341713fff88d9.getObjectives()) {
         String local4_5_md80341713fff88d9 = local3_4_md80341713fff88d9.getDisplayName().getString();
         if (local4_5_md80341713fff88d9.contains("Анархия-")) {
            return true;
         }
      }

      return false;
   }

   public boolean shouldDarkenScreen() {
      if (!this.events.isEmpty()) {
         for (BossEvent local2_2_m484e7cc1c1fe32bd : this.events.values()) {
            if (local2_2_m484e7cc1c1fe32bd.shouldDarkenScreen()) {
               return true;
            }
         }
      }

      return false;
   }

   @Generated
   public Map<UUID, LerpingBossEvent> getEvents() {
      return this.events;
   }
}
