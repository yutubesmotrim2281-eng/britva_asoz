package britva.client.module.impl.render;

import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.ModeSetting;
import britva.client.setting.SliderSetting;
import sg.HitParticleMotion;
import sg.RenderEffectSettings;

public class HitParticles extends Module {
   public final ModeSetting motionStyle;
   public final ModeSetting spriteStyle;
   public final SliderSetting count;
   public final SliderSetting lifetimeTicks;
   public final SliderSetting speed;
   public final SliderSetting gravity;
   private static final String MODULE_NAME = "HitParticles";
   private static final String MODULE_DESCRIPTION = "Частицы от ударов";
   private static final String MOTION_STYLE_LABEL = "Анимация";
   private static final String DEFAULT_MOTION_STYLE = "Вихрь";
   private static final String SWIRL_MOTION_OPTION = "Вихрь";
   private static final String SCATTER_MOTION_OPTION = "Брызги";
   private static final String SPRITE_STYLE_LABEL = "Вид";
   private static final String DEFAULT_SPRITE_STYLE = "Крестики";
   private static final String CROSS_SPRITE_OPTION = "Крестики";
   private static final String DOLLAR_SPRITE_OPTION = "Баксы";
   private static final String STAR_SPRITE_OPTION = "Звёзды";
   private static final String ORB_SPRITE_OPTION = "Орбизы";
   private static final String COUNT_LABEL = "Количество";
   private static final float DEFAULT_COUNT = 10.0F;
   private static final float MAX_COUNT = 40.0F;
   private static final String LIFETIME_LABEL = "Время жизни";
   private static final float DEFAULT_LIFETIME_TICKS = 14.0F;
   private static final float MIN_LIFETIME_TICKS = 4.0F;
   private static final float MAX_LIFETIME_TICKS = 60.0F;
   private static final String SPEED_LABEL = "Скорость";
   private static final float DEFAULT_SPEED = 4.0F;
   private static final float MIN_SPEED = 0.5F;
   private static final float MAX_SPEED = 12.0F;
   private static final float SPEED_STEP = 0.5F;
   private static final String GRAVITY_LABEL = "Гравитация";
   private static final float DEFAULT_GRAVITY = 3.0F;
   private static final float MAX_GRAVITY = 10.0F;
   private static final float GRAVITY_STEP = 0.5F;
   private static final String PARTICLES_SEARCH_ALIAS = "частицы";
   private static final String HIT_SEARCH_ALIAS = "удар";
   private static final String PARTICLES_ENGLISH_SEARCH_ALIAS = "particles";
   private static final String SCATTER_MOTION_MATCH_VALUE = "Брызги";
   private static final String DOLLAR_SPRITE_MATCH_VALUE = "Баксы";
   private static final String STAR_SPRITE_MATCH_VALUE = "Звёзды";
   private static final String ORB_SPRITE_MATCH_VALUE = "Орбизы";

   public HitParticles() {
      super(MODULE_NAME, Category.Render, -1, MODULE_DESCRIPTION);
      this.motionStyle = new ModeSetting(MOTION_STYLE_LABEL, DEFAULT_MOTION_STYLE, SWIRL_MOTION_OPTION, SCATTER_MOTION_OPTION);
      this.spriteStyle = new ModeSetting(SPRITE_STYLE_LABEL, DEFAULT_SPRITE_STYLE, CROSS_SPRITE_OPTION, DOLLAR_SPRITE_OPTION, STAR_SPRITE_OPTION, ORB_SPRITE_OPTION);
      this.count = new SliderSetting(COUNT_LABEL, DEFAULT_COUNT, 1.0F, MAX_COUNT, 1.0F);
      this.lifetimeTicks = new SliderSetting(LIFETIME_LABEL, DEFAULT_LIFETIME_TICKS, MIN_LIFETIME_TICKS, MAX_LIFETIME_TICKS, 1.0F);
      this.speed = new SliderSetting(SPEED_LABEL, DEFAULT_SPEED, MIN_SPEED, MAX_SPEED, SPEED_STEP);
      this.gravity = new SliderSetting(GRAVITY_LABEL, DEFAULT_GRAVITY, 0.0F, MAX_GRAVITY, GRAVITY_STEP);
      this.addSettings(this.motionStyle, this.spriteStyle, this.count, this.lifetimeTicks, this.speed, this.gravity);
      this.addSearchAliases(PARTICLES_SEARCH_ALIAS, HIT_SEARCH_ALIAS, PARTICLES_ENGLISH_SEARCH_ALIAS);
   }

   public int getSpriteIndex() {
      if (this.spriteStyle.isSelected(DOLLAR_SPRITE_MATCH_VALUE)) {
         return 1;
      } else if (this.spriteStyle.isSelected(STAR_SPRITE_MATCH_VALUE)) {
         return 2;
      } else {
         return this.spriteStyle.isSelected(ORB_SPRITE_MATCH_VALUE) ? 3 : 0;
      }
   }

   public int getEffectColor() {
      return sg.RenderEffectSettings.getRgbColor(true, 0.0F);
   }

   public sg.HitParticleMotion getMotion() {
      return this.motionStyle.isSelected(SCATTER_MOTION_MATCH_VALUE) ? sg.HitParticleMotion.SCATTER : sg.HitParticleMotion.SWIRL;
   }
}
