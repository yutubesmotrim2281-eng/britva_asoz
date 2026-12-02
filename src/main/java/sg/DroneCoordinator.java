package sg;

import britva.client.event.Subscribe;
import britva.client.event.impl.RenderEvent;
import britva.client.event.impl.WorldChangeEvent;
import britva.client.event.impl.WorldRenderEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public final class DroneCoordinator {
   public static final sg.DroneCoordinator INSTANCE = new sg.DroneCoordinator();
   private boolean warheadKeyPressed;
   private boolean rollKeyPressed;
   private boolean flipKeyPressed;

   public static boolean isLocallyControlled() {
      return sg.FpvDroneController.isInputOwner();
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null) {
         float partialTick = event.getPartialTick();
         Vec3 cameraPosition = event.getCamera().getPosition();
         sg.FpvDroneWorldRenderer.render(partialTick, cameraPosition);
         sg.ExplosionParticleSystem.render(partialTick, cameraPosition, event.getCamera());
      }
   }

   @Subscribe
   public void onWorldChange(WorldChangeEvent event) {
      sg.FpvDroneController.stopImmediately();
      sg.ExplosionParticleSystem.clear();
   }

   public static void toggleLaunchRecall() {
      sg.FpvDroneController.toggleFlight();
   }

   private DroneCoordinator() {
   }

   private void pollControlKeys(Minecraft minecraft) {
      if (sg.FpvDroneController.isInputOwner() && minecraft.screen == null) {
         long windowHandle = minecraft.getWindow().getWindow();
         boolean warheadKeyDown = isKeyPressed(windowHandle, 71);
         if (warheadKeyDown && !this.warheadKeyPressed) {
            sg.FpvDroneController.toggleArmed();
         }

         this.warheadKeyPressed = warheadKeyDown;
         boolean rollKeyDown = isKeyPressed(windowHandle, 82);
         if (rollKeyDown && !this.rollKeyPressed) {
            sg.FpvDroneController.performRoll();
         }

         this.rollKeyPressed = rollKeyDown;
         boolean flipKeyDown = isKeyPressed(windowHandle, 86);
         if (flipKeyDown && !this.flipKeyPressed) {
            sg.FpvDroneController.performFlip();
         }

         this.flipKeyPressed = flipKeyDown;
      } else {
         this.warheadKeyPressed = this.rollKeyPressed = this.flipKeyPressed = false;
      }
   }

   private static boolean isKeyPressed(long windowHandle, int keyCode) {
      return GLFW.glfwGetKey(windowHandle, keyCode) == 1;
   }

   @Subscribe
   public void onHudRender(RenderEvent.HudRenderEvent.HudElementsRenderEvent event) {
      sg.FpvHudRenderer.render(event.getGraphics());
   }

   public static void tick() {
      sg.FpvAudioPlayer.tickQueue();
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         INSTANCE.pollControlKeys(minecraft);
         sg.FpvDroneController.tick(minecraft);
         if (!sg.FpvDroneController.isOwnedByCurrentPlayer()) {
            sg.FpvDroneController.tickRemoteVisuals();
            if (sg.FpvDroneController.isPhysicalDroneInCurrentDimension()) {
               sg.FpvSoundController.updateRemoteSound(sg.FpvDroneController.STATE.position);
            }
         }

         if (minecraft.level != null) {
            sg.ExplosionParticleSystem.tick(minecraft.level);
            if (sg.FpvDroneController.isOwnedByCurrentPlayer()) {
               sg.FpvDroneController.spawnGroundDust(minecraft);
            }
         }
      }
   }
}
