package sg;

import britva.client.event.Subscribe;
import britva.client.event.impl.PlayerRenderEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.event.impl.WorldChangeEvent;
import britva.client.event.impl.WorldRenderEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class GeometryDashCoordinator {
   public static final sg.GeometryDashCoordinator INSTANCE = new sg.GeometryDashCoordinator();
   private static final sg.GeometryDashGame game = new sg.GeometryDashGame();

   public static void interactWithPanel() {
      game.clickAimedPanel();
   }

   @Subscribe
   public void onHudRender(RenderEvent.HudRenderEvent.HudElementsRenderEvent event) {
      if (game.isActive()) {
         sg.GeometryDashHudRenderer.render(game, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true));
      }
   }

   public static void resetIfActive() {
      if (game.isActive()) {
         game.stop();
      }
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (game.isActive() && Minecraft.getInstance().level != null) {
         sg.GeometryDashWorldRenderer.render(
            game, event.getCamera(), event.getProjectionMatrix(), event.getPartialTick()
         );
      }
   }

   @Subscribe
   public void onWorldChange(WorldChangeEvent event) {
      game.stop();
   }

   private GeometryDashCoordinator() {
   }

   @Subscribe
   public void onPlayerRender(PlayerRenderEvent.PrePlayerRenderEvent event) {
      if (game.isActive()) {
         Player renderedPlayer = event.getPlayer();
         if (renderedPlayer != Minecraft.getInstance().player) {
            event.setCancelled(true);
         }
      }
   }

   public static boolean isControlledPlayer(Entity entity) {
      return game.isTrainingPlayer(entity);
   }

   public static void tick() {
      game.tick();
   }

   public static boolean toggle() {
      if (game.isActive()) {
         game.requestExit();
         return false;
      } else {
         game.start();
         return true;
      }
   }

   public static sg.GeometryDashGame game() {
      return game;
   }

   public static boolean isActive() {
      return game.isActive();
   }
}
