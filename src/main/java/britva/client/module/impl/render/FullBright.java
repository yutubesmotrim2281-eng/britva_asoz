package britva.client.module.impl.render;

import britva.client.event.Subscribe;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.module.impl.movement.FreeCamera;
import britva.client.setting.ModeSetting;
import britva.client.setting.SliderSetting;
import net.minecraft.core.BlockPos;
import sg.LazyValue;

public class FullBright extends Module {
   public static sg.LazyValue<FullBright> INSTANCE = sg.LazyValue.of(() -> Module.getModule(FullBright.class));
   public ModeSetting mode;
   public SliderSetting gamma;
   private double previousGamma;
   public static double automaticGamma = 1.0;
   private static final String MODULE_NAME = "FullBright";
   private static final String DESCRIPTION = "Яркость мира";
   private static final String MODE_LABEL = "Режим";
   private static final String DEFAULT_MODE = "Автомат";
   private static final String GAMMA_OPTION = "Гамма";
   private static final String AUTOMATIC_OPTION = "Автомат";
   private static final String GAMMA_LABEL = "Гамма";
   private static final float DEFAULT_GAMMA = 3.0F;
   private static final float MAX_GAMMA = 8.0F;
   private static final float GAMMA_STEP = 0.1F;
   private static final double INITIAL_PREVIOUS_GAMMA = -1.0;
   private static final String GAMMA_RESULT_MODE = "Гамма";
   private static final String AUTOMATIC_RESULT_MODE = "Автомат";
   private static final String AUTOMATIC_UPDATE_MODE = "Автомат";
   private static final double DARK_AREA_GAMMA = 2.5;
   private static final double GAMMA_RESPONSE_FACTOR = 0.1;
   private static final double RESET_PREVIOUS_GAMMA = -1.0;
   private static final String GAMMA_VISIBILITY_MODE = "Гамма";

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.player != null && mc.level != null) {
         switch ((String)this.mode.getValue()) {
            case AUTOMATIC_UPDATE_MODE:
               this.updateAutomaticGamma();
         }
      }
   }

   @Override
   protected void onEnabled() {
      super.onEnabled();
      if (mc.options != null) {
         this.previousGamma = mc.options.gamma().get();
         automaticGamma = this.previousGamma;
      }
   }

   private void updateAutomaticGamma() {
      if (this.previousGamma < 0.0) {
         this.previousGamma = mc.options.gamma().get();
      }

      BlockPos brightnessPosition;
      if (FreeCamera.INSTANCE.get().isActiveForPrimarySession()) {
         FreeCamera freeCameraForX = FreeCamera.INSTANCE.get();
         int cameraBlockX = (int)FreeCamera.cameraX;
         FreeCamera freeCameraForY = FreeCamera.INSTANCE.get();
         int cameraBlockY = (int)FreeCamera.cameraY;
         FreeCamera freeCameraForZ = FreeCamera.INSTANCE.get();
         brightnessPosition = new BlockPos(cameraBlockX, cameraBlockY, (int)FreeCamera.cameraZ);
      } else {
         brightnessPosition = mc.player.blockPosition();
      }

      BlockPos samplePosition = brightnessPosition;
      int brightness = mc.level.getMaxLocalRawBrightness(samplePosition);
      double targetGamma;
      if (brightness < 1) {
         targetGamma = DARK_AREA_GAMMA;
      } else if (brightness < 7) {
         targetGamma = 1.0;
      } else {
         targetGamma = 0.0;
      }

      automaticGamma = automaticGamma + (targetGamma - automaticGamma) * GAMMA_RESPONSE_FACTOR;
   }

   public FullBright() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
      this.mode = new ModeSetting(MODE_LABEL, DEFAULT_MODE, GAMMA_OPTION, AUTOMATIC_OPTION);
      this.gamma = new SliderSetting(GAMMA_LABEL, DEFAULT_GAMMA, 0.0F, MAX_GAMMA, GAMMA_STEP).visibleWhen(() -> this.mode.isSelected(GAMMA_VISIBILITY_MODE));
      this.previousGamma = INITIAL_PREVIOUS_GAMMA;
      this.addSettings(this.mode, this.gamma);
   }

   @Override
   protected void onDisabled() {
      super.onDisabled();
      if (this.previousGamma >= 0.0 && mc.options != null) {
         mc.options.gamma().set(this.previousGamma);
      }

      this.previousGamma = RESET_PREVIOUS_GAMMA;
   }

   public double getEffectiveGamma() {
      if (this.mode.isSelected(GAMMA_RESULT_MODE)) {
         return this.gamma.getValue().floatValue();
      } else {
         return this.mode.isSelected(AUTOMATIC_RESULT_MODE) ? automaticGamma : mc.options.gamma().get();
      }
   }
}
