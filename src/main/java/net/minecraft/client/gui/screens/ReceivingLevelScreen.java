package net.minecraft.client.gui.screens;

import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import sg.LoadingScreenRenderer;
import sg.ShaderPackManager;

@OnlyIn(Dist.CLIENT)
public class ReceivingLevelScreen extends Screen {
   private static final Component DOWNLOADING_TERRAIN_TEXT = Component.translatable("multiplayer.downloadingTerrain");
   private static final long CHUNK_LOADING_START_WAIT_LIMIT_MS = 30000L;
   private final long createdAt;
   private final BooleanSupplier levelReceived;
   private final ReceivingLevelScreen.Reason reason;
   @Nullable
   private TextureAtlasSprite cachedNetherPortalSprite;

   private TextureAtlasSprite getNetherPortalSprite() {
      if (this.cachedNetherPortalSprite != null) {
         return this.cachedNetherPortalSprite;
      }

      this.cachedNetherPortalSprite = this.minecraft.getBlockRenderer().getBlockModelShaper().getParticleIcon(Blocks.NETHER_PORTAL.defaultBlockState());
      return this.cachedNetherPortalSprite;
   }

   @Override
   public void tick() {
      boolean local1_3_m37a730f5cd70f78e = this.levelReceived.getAsBoolean() && sg.ShaderPackManager.isWorldReadyForRendering();
      if (local1_3_m37a730f5cd70f78e || Util.getMillis() > this.createdAt + 30000L) {
         this.onClose();
      }
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   public ReceivingLevelScreen(BooleanSupplier arg0_m9b7889c632d83853, ReceivingLevelScreen.Reason arg1_m9b7889c632d83853) {
      super(GameNarrator.NO_TITLE);
      this.levelReceived = arg0_m9b7889c632d83853;
      this.reason = arg1_m9b7889c632d83853;
      this.createdAt = Util.getMillis();
   }

   @Override
   public void render(GuiGraphics arg0_m4bb232fedfba4c11, int arg1_m4bb232fedfba4c11, int arg2_m4bb232fedfba4c11, float arg3_m4bb232fedfba4c11) {
      if (this.reason == ReceivingLevelScreen.Reason.OTHER) {
         sg.LoadingScreenRenderer.renderProgress(arg0_m4bb232fedfba4c11, this.width, this.height, "Вход в мир", "Загрузка местности", -1.0F);
      } else {
         super.render(arg0_m4bb232fedfba4c11, arg1_m4bb232fedfba4c11, arg2_m4bb232fedfba4c11, arg3_m4bb232fedfba4c11);
         arg0_m4bb232fedfba4c11.drawCenteredString(this.font, DOWNLOADING_TERRAIN_TEXT, this.width / 2, this.height / 2 - 50, -1);
      }
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void onClose() {
      this.minecraft.getNarrator().sayNow(Component.translatable("narrator.ready_to_play"));
      super.onClose();
   }

   @Override
   public void renderBackground(GuiGraphics arg0_md160e39cb9ae9e4c, int arg1_md160e39cb9ae9e4c, int arg2_md160e39cb9ae9e4c, float arg3_md160e39cb9ae9e4c) {
      switch (this.reason) {
         case NETHER_PORTAL:
            arg0_md160e39cb9ae9e4c.blitSprite(
               RenderType::guiOpaqueTexturedBackground,
               this.getNetherPortalSprite(),
               0,
               0,
               arg0_md160e39cb9ae9e4c.guiWidth(),
               arg0_md160e39cb9ae9e4c.guiHeight()
            );
            break;
         case END_PORTAL:
            arg0_md160e39cb9ae9e4c.fillRenderType(RenderType.endPortal(), 0, 0, this.width, this.height, 0);
            break;
         case OTHER:
            this.renderPanorama(arg0_md160e39cb9ae9e4c, arg3_md160e39cb9ae9e4c);
            this.renderBlurredBackground();
            this.renderMenuBackground(arg0_md160e39cb9ae9e4c);
      }
   }

   @Override
   protected boolean shouldNarrateNavigation() {
      return false;
   }

   @OnlyIn(Dist.CLIENT)
   public enum Reason {
      NETHER_PORTAL,
      END_PORTAL,
      OTHER;
   }
}
