package net.minecraft.client.multiplayer;

import britva.client.bot.BotSessionManager;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LevelLoadStatusManager {
   private final LocalPlayer player;
   private final ClientLevel level;
   private final LevelRenderer levelRenderer;
   private LevelLoadStatusManager.Status status = LevelLoadStatusManager.Status.WAITING_FOR_SERVER;
   private long britvaWaitSince;

   public LevelLoadStatusManager(LocalPlayer arg0_m9458fbc481d1f5a1, ClientLevel arg1_m9458fbc481d1f5a1, LevelRenderer arg2_m9458fbc481d1f5a1) {
      this.player = arg0_m9458fbc481d1f5a1;
      this.level = arg1_m9458fbc481d1f5a1;
      this.levelRenderer = arg2_m9458fbc481d1f5a1;
   }

   public void tick() {
      switch (this.status) {
         case WAITING_FOR_PLAYER_CHUNK:
            BlockPos local1_2_m1efaddb1c5efa899 = this.player.blockPosition();
            boolean local2_3_m1efaddb1c5efa899 = this.level.isOutsideBuildHeight(local1_2_m1efaddb1c5efa899.getY());
            boolean local3_4_m1efaddb1c5efa899 = this.level
               .getChunkSource()
               .hasChunk(SectionPos.blockToSectionCoord(local1_2_m1efaddb1c5efa899.getX()), SectionPos.blockToSectionCoord(local1_2_m1efaddb1c5efa899.getZ()));
            boolean local4_7_m1efaddb1c5efa899 = BotSessionManager.getInstance().getForegroundLevel() != this.level;
            boolean local5_10_m1efaddb1c5efa899 = local4_7_m1efaddb1c5efa899
               ? local3_4_m1efaddb1c5efa899
               : this.levelRenderer.isSectionCompiled(local1_2_m1efaddb1c5efa899);
            if (!local5_10_m1efaddb1c5efa899) {
               if (this.britvaWaitSince == 0L) {
                  this.britvaWaitSince = System.currentTimeMillis();
               } else if (System.currentTimeMillis() - this.britvaWaitSince > 3000L) {
                  local5_10_m1efaddb1c5efa899 = true;
               }
            } else {
               this.britvaWaitSince = 0L;
            }

            if (local2_3_m1efaddb1c5efa899 || local5_10_m1efaddb1c5efa899 || this.player.isSpectator() || !this.player.isAlive()) {
               this.status = LevelLoadStatusManager.Status.LEVEL_READY;
            }
         case WAITING_FOR_SERVER:
         case LEVEL_READY:
      }
   }

   public void loadingPacketsReceived() {
      if (this.status == LevelLoadStatusManager.Status.WAITING_FOR_SERVER) {
         this.status = LevelLoadStatusManager.Status.WAITING_FOR_PLAYER_CHUNK;
      }
   }

   public boolean levelReady() {
      return this.status == LevelLoadStatusManager.Status.LEVEL_READY;
   }

   @OnlyIn(Dist.CLIENT)
   enum Status {
      WAITING_FOR_SERVER,
      WAITING_FOR_PLAYER_CHUNK,
      LEVEL_READY;
   }
}
