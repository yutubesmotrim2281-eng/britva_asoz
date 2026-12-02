package britva.client.module.impl.render;

import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.SliderSetting;
import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import sg.LazyValue;
import sg.ShaderPackManager;

public class CustomWorld extends Module {
   public static sg.LazyValue<CustomWorld> INSTANCE = sg.LazyValue.of(() -> Module.getModule(CustomWorld.class));
   ModeSetting timeMode;
   public BooleanSetting enhancedFog;
   public SliderSetting fogOpacity;
   public BooleanSetting blockContrast;
   public SliderSetting contrastStrength;
   private static final float ЙЕ = 0.0F;
   private static final float Йю = 128.0F;
   private static final float ЙТ = 0.75F;
   private static final String MODULE_NAME = "CustomWorld";
   private static final String DESCRIPTION = "Изменение мира";
   private static final String TIME_LABEL = "Время суток";
   private static final String DEFAULT_TIME = "Ночь";
   private static final String DAWN_OPTION = "Рассвет";
   private static final String MORNING_OPTION = "Утро";
   private static final String DAY_OPTION = "День";
   private static final String EVENING_OPTION = "Вечер";
   private static final String SUNSET_OPTION = "Заход солнца";
   private static final String NIGHT_OPTION = "Ночь";
   private static final String UNCHANGED_OPTION = "Не менять";
   private static final String ENHANCED_FOG_LABEL = "Улучшенный туман";
   private static final String ENHANCED_FOG_DESCRIPTION = "Туман";
   private static final String FOG_ALPHA_LABEL = "Alpha";
   private static final float DEFAULT_FOG_ALPHA = 30.0F;
   private static final float MIN_FOG_ALPHA = 30.0F;
   private static final float MAX_FOG_ALPHA = 100.0F;
   private static final String FOG_ALPHA_DESCRIPTION = "Туман";
   private static final String BLOCK_CONTRAST_LABEL = "Контраст блоков";
   private static final String BLOCK_CONTRAST_DESCRIPTION = "Контраст";
   private static final String CONTRAST_STRENGTH_LABEL = "Сила";
   private static final float DEFAULT_CONTRAST_STRENGTH = 4.0F;
   private static final float MAX_CONTRAST_STRENGTH = 10.0F;
   private static final String CONTRAST_STRENGTH_DESCRIPTION = "Контраст";
   private static final String ALIAS_FOG_RUSSIAN = "туман";
   private static final String ALIAS_FOG = "fog";
   private static final String ALIAS_HAZE = "дымка";
   private static final String ALIAS_DISTANCE = "даль";
   private static final float SPHERICAL_FOG_END = 128.0F;
   private static final float FOG_RED_SCALE = 255.0F;
   private static final float FOG_GREEN_SCALE = 255.0F;
   private static final float FOG_BLUE_SCALE = 255.0F;
   private static final float SPHERICAL_FOG_ALPHA = 0.75F;
   private static final float RED_TINT_WEIGHT = 0.75F;
   private static final float TINT_RED_SCALE = 255.0F;
   private static final float GREEN_TINT_WEIGHT = 0.75F;
   private static final float TINT_GREEN_SCALE = 255.0F;
   private static final float BLUE_TINT_WEIGHT = 0.75F;
   private static final float TINT_BLUE_SCALE = 255.0F;
   private static final String DAWN_TIME_MODE = "Рассвет";
   private static final String MORNING_TIME_MODE = "Утро";
   private static final String DAY_TIME_MODE = "День";
   private static final String EVENING_TIME_MODE = "Вечер";
   private static final String SUNSET_TIME_MODE = "Заход солнца";
   private static final String NIGHT_TIME_MODE = "Ночь";
   private static final long MORNING_TICKS = 1000L;
   private static final long DAY_TICKS = 6000L;
   private static final long EVENING_TICKS = 12000L;
   private static final long SUNSET_TICKS = 13000L;
   private static final long NIGHT_TICKS = 18000L;
   private static final String UNCHANGED_TIME_MODE = "Не менять";
   private static final float CONTRAST_NORMALIZATION_SCALE = 100.0F;

   public static boolean isEnhancedFogEnabled() {
      CustomWorld module = getActiveFogModule();
      return module != null && module.enhancedFog.getValue();
   }

   public CustomWorld() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
      this.timeMode = new ModeSetting(TIME_LABEL, DEFAULT_TIME, DAWN_OPTION, MORNING_OPTION, DAY_OPTION, EVENING_OPTION, SUNSET_OPTION, NIGHT_OPTION, UNCHANGED_OPTION);
      this.enhancedFog = new BooleanSetting(ENHANCED_FOG_LABEL, true).withDescription(ENHANCED_FOG_DESCRIPTION);
      this.fogOpacity = new SliderSetting(FOG_ALPHA_LABEL, DEFAULT_FOG_ALPHA, MIN_FOG_ALPHA, MAX_FOG_ALPHA, 1.0F).withDescription(FOG_ALPHA_DESCRIPTION).visibleWhen(() -> !this.enhancedFog.getValue());
      this.blockContrast = new BooleanSetting(BLOCK_CONTRAST_LABEL, false).withDescription(BLOCK_CONTRAST_DESCRIPTION);
      this.contrastStrength = new SliderSetting(CONTRAST_STRENGTH_LABEL, DEFAULT_CONTRAST_STRENGTH, 0.0F, MAX_CONTRAST_STRENGTH, 1.0F).withDescription(CONTRAST_STRENGTH_DESCRIPTION).visibleWhen(() -> this.blockContrast.getValue());
      this.addSettings(this.timeMode, this.enhancedFog, this.fogOpacity, this.blockContrast, this.contrastStrength);
      this.addSearchAliases(ALIAS_FOG_RUSSIAN, ALIAS_FOG, ALIAS_HAZE, ALIAS_DISTANCE);
   }

   public static Vector4f tintFogColor(Camera camera, Vector4f fogColor) {
      CustomWorld module = getActiveFogModule();
      if (module != null && module.enhancedFog.getValue()) {
         if (camera.getFluidInCamera() != FogType.NONE) {
            return fogColor;
         }

         if (hasFogVisionEffect(camera.getEntity())) {
            return fogColor;
         }

         int themeColor = ColorUtils.getThemeColor();
         return new Vector4f(
            Mth.lerp(RED_TINT_WEIGHT, fogColor.x(), ColorUtils.red(themeColor) / TINT_RED_SCALE),
            Mth.lerp(GREEN_TINT_WEIGHT, fogColor.y(), ColorUtils.green(themeColor) / TINT_GREEN_SCALE),
            Mth.lerp(BLUE_TINT_WEIGHT, fogColor.z(), ColorUtils.blue(themeColor) / TINT_BLUE_SCALE),
            fogColor.w()
         );
      } else {
         return fogColor;
      }
   }

   public static float getBlockContrastStrength() {
      CustomWorld module = INSTANCE.get();
      return module != null && module.isActiveForPrimarySession() && module.blockContrast.getValue()
         ? module.contrastStrength.getValue() / CONTRAST_NORMALIZATION_SCALE
         : 0.0F;
   }

   private static boolean hasFogVisionEffect(Entity entity) {
      return entity instanceof LivingEntity livingEntity
         && (livingEntity.hasEffect(MobEffects.BLINDNESS) || livingEntity.hasEffect(MobEffects.DARKNESS));
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof ClientboundSetTimePacket timePacket && !this.timeMode.isSelected(UNCHANGED_TIME_MODE)) {
         event.setCancelled(true);
      }
   }

   public static boolean shouldLowerSkyDisc() {
      CustomWorld module = getActiveFogModule();
      return module != null && module.enhancedFog.getValue();
   }

   private static CustomWorld getActiveFogModule() {
      if (sg.ShaderPackManager.hasActivePipeline()) {
         return null;
      }

      CustomWorld module = INSTANCE.get();
      return module != null && module.isActiveForPrimarySession() ? module : null;
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.level != null) {
         long dayTime;
         switch ((String)this.timeMode.getValue()) {
            case DAWN_TIME_MODE:
               dayTime = 0L;
               break;
            case MORNING_TIME_MODE:
               dayTime = MORNING_TICKS;
               break;
            case DAY_TIME_MODE:
               dayTime = DAY_TICKS;
               break;
            case EVENING_TIME_MODE:
               dayTime = EVENING_TICKS;
               break;
            case SUNSET_TIME_MODE:
               dayTime = SUNSET_TICKS;
               break;
            case NIGHT_TIME_MODE:
               dayTime = NIGHT_TICKS;
               break;
            default:
               return;
         }

         mc.level.clientLevelData.setDayTime(dayTime);
      }
   }

   public static FogParameters getCustomFogParameters(Camera camera) {
      CustomWorld module = getActiveFogModule();
      if (module != null && module.enhancedFog.getValue()) {
         if (camera.getFluidInCamera() != FogType.NONE) {
            return null;
         }

         if (hasFogVisionEffect(camera.getEntity())) {
            return null;
         }

         int themeColor = ColorUtils.getThemeColor();
         return new FogParameters(
            0.0F,
            SPHERICAL_FOG_END,
            FogShape.SPHERE,
            ColorUtils.red(themeColor) / FOG_RED_SCALE,
            ColorUtils.green(themeColor) / FOG_GREEN_SCALE,
            ColorUtils.blue(themeColor) / FOG_BLUE_SCALE,
            SPHERICAL_FOG_ALPHA
         );
      } else {
         return null;
      }
   }
}
