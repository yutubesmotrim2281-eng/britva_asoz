package sg;

import britva.client.event.Subscribe;
import britva.client.event.impl.PlayerRenderEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.event.impl.WorldChangeEvent;
import britva.client.event.impl.WorldRenderEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class NeuroBoostCoordinator {
   public static final sg.NeuroBoostCoordinator INSTANCE = new sg.NeuroBoostCoordinator();
   private static final sg.CombatTrainingSession game = new sg.CombatTrainingSession();

   public static boolean toggle() {
      if (game.isActive()) {
         game.requestExit();
         return false;
      } else {
         game.start();
         return true;
      }
   }

   private NeuroBoostCoordinator() {
   }

   public static void tickRooms() {
      game.tick();
      sg.GeometryDashCoordinator.tick();
   }

   public static void onAttack() {
      game.attackOrActivatePanel();
      sg.GeometryDashCoordinator.interactWithPanel();
   }

   public static void updateServerHealth(float health, int foodLevel, float saturation) {
      if (game.isActive()) {
         game.savePlayerVitals(health, foodLevel, saturation);
      } else {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null) {
            player.hurtTo(health);
            player.getFoodData().setFoodLevel(foodLevel);
            player.getFoodData().setSaturation(saturation);
         }
      }
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (game.isActive() && Minecraft.getInstance().level != null) {
         sg.NeuroBoostWorldPanelRenderer.render(
            game, event.getCamera(), event.getProjectionMatrix(), event.getPartialTick()
         );
      }
   }

   @Subscribe
   public void onPlayerRender(PlayerRenderEvent.PrePlayerRenderEvent event) {
      if (game.isActive()) {
         Player renderedPlayer = event.getPlayer();
         if (renderedPlayer != Minecraft.getInstance().player) {
            if (!game.isTrainingBot(renderedPlayer)) {
               event.setCancelled(true);
            }
         }
      }
   }

   public static boolean isActive() {
      return game.isActive();
   }

   public static boolean isControlledPlayer(Entity entity) {
      return game.isTrainingPlayer(entity) || sg.GeometryDashCoordinator.isControlledPlayer(entity);
   }

   @Subscribe
   public void onWorldChange(WorldChangeEvent event) {
      game.stop();
   }

   public static void resetRooms() {
      sg.GeometryDashCoordinator.resetIfActive();
      if (game.isActive()) {
         game.stop();
      }
   }

   public static sg.CombatTrainingSession game() {
      return game;
   }

   public static boolean isOpponent(Entity entity) {
      return game.isActive() && game.isTrainingBot(entity);
   }

   @Subscribe
   public void onHudRender(RenderEvent.HudRenderEvent.HudElementsRenderEvent event) {
      if (game.isActive()) {
         sg.NeuroBoostHudRenderer.render(game, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true));
      }
   }
}
