package britva.client.module.impl.render;

import britva.client.event.Subscribe;
import britva.client.event.impl.OverlayRenderEvent;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.setting.MultiSelectSetting;
import net.minecraft.world.effect.MobEffects;
import sg.LazyValue;

public class NoRender extends Module {
   public static sg.LazyValue<NoRender> INSTANCE = sg.LazyValue.of(() -> Module.getModule(NoRender.class));
   int initializationState = -1;
   boolean previousLavaSelected = false;
   boolean previousWaterSelected = false;
   public MultiSelectSetting hiddenElements;
   private static final String MODULE_NAME = "NoRender";
   private static final String DESCRIPTION = "Убирает лишний рендер";
   private static final String HIDDEN_ELEMENTS_LABEL = "Удалять";
   private static final String FIRE_OPTION = "Огонь";
   private static final String BOSS_LINE_OPTION = "Линию босса";
   private static final String TOTEM_OPTION = "Аним тотема";
   private static final String TITLES_OPTION = "Тайтлы";
   private static final String SCOREBOARD_OPTION = "Таблицу";
   private static final String FOG_OPTION = "Туман";
   private static final String CAMERA_SHAKE_OPTION = "Тряску камеры";
   private static final String EFFECTS_OPTION = "Эффекты";
   private static final String DARKNESS_OPTION = "Тьма";
   private static final String RAIN_OPTION = "Дождь";
   private static final String WITHER_OPTION = "Визер";
   private static final String LAVA_OPTION = "Лаву";
   private static final String WATER_OPTION = "Воду";
   private static final String ALIAS_NO_RENDER_RUSSIAN = "Норендер";
   private static final String ALIAS_ANTI_RENDER_RUSSIAN = "Антирендер";
   private static final String ALIAS_ANTI_RENDER = "AntiRender";
   private static final String INITIAL_LAVA_SELECTION = "Лаву";
   private static final String INITIAL_WATER_SELECTION = "Воду";
   private static final String LAVA_SELECTION_COMPARISON = "Лаву";
   private static final String LAVA_SELECTION_UPDATE = "Лаву";
   private static final String WATER_SELECTION_COMPARISON = "Воду";
   private static final String WATER_SELECTION_UPDATE = "Воду";
   private static final String FIRE_SELECTION = "Огонь";
   private static final String BOSS_LINE_SELECTION = "Линию босса";
   private static final String SCOREBOARD_SELECTION = "Таблицу";
   private static final String TITLES_SELECTION = "Тайтлы";
   private static final String TOTEM_SELECTION = "Аним тотема";
   private static final String LAVA_FOG_SELECTION = "Лаву";
   private static final String FOG_SELECTION = "Туман";
   private static final String HURT_SELECTION = "Тряску камеры";
   private static final String INVENTORY_BACKGROUND_SELECTION = "Фон инвентаря";
   private static final String RAIN_SELECTION = "Дождь";
   private static final String EFFECTS_SELECTION = "Эффекты";
   private static final String DARKNESS_SELECTION = "Тьма";

   public NoRender() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
      this.hiddenElements = new MultiSelectSetting(HIDDEN_ELEMENTS_LABEL, FIRE_OPTION, BOSS_LINE_OPTION, TOTEM_OPTION, TITLES_OPTION, SCOREBOARD_OPTION, FOG_OPTION, CAMERA_SHAKE_OPTION, EFFECTS_OPTION, DARKNESS_OPTION, RAIN_OPTION, WITHER_OPTION, LAVA_OPTION, WATER_OPTION);
      this.addSettings(this.hiddenElements);
      this.addSearchAliases(ALIAS_NO_RENDER_RUSSIAN, ALIAS_ANTI_RENDER_RUSSIAN, ALIAS_ANTI_RENDER);
   }

   private void handleOverlay(OverlayRenderEvent event) {
      if (event.type == OverlayRenderEvent.OverlayType.FIRE_OVERLAY && this.hiddenElements.getValue().contains(FIRE_SELECTION)) {
         event.setCancelled(true);
      }

      if (event.type == OverlayRenderEvent.OverlayType.BOSS_LINE && this.hiddenElements.getValue().contains(BOSS_LINE_SELECTION)) {
         event.setCancelled(true);
      }

      if (event.type == OverlayRenderEvent.OverlayType.SCOREBOARD && this.hiddenElements.getValue().contains(SCOREBOARD_SELECTION)) {
         event.setCancelled(true);
      }

      if (event.type == OverlayRenderEvent.OverlayType.TITLES && this.hiddenElements.getValue().contains(TITLES_SELECTION)) {
         event.setCancelled(true);
      }

      if (event.type == OverlayRenderEvent.OverlayType.TOTEM && this.hiddenElements.getValue().contains(TOTEM_SELECTION)) {
         event.setCancelled(true);
      }

      if (mc.player != null
         && mc.player.isInLava()
         && INSTANCE.get().hiddenElements.isSelected(LAVA_FOG_SELECTION)
         && INSTANCE.get().isActiveForPrimarySession()
         && event.type == OverlayRenderEvent.OverlayType.FOG) {
         event.setCancelled(true);
      }

      if (event.type == OverlayRenderEvent.OverlayType.FOG && this.hiddenElements.getValue().contains(FOG_SELECTION)) {
         event.setCancelled(true);
      }

      if (event.type == OverlayRenderEvent.OverlayType.HURT && this.hiddenElements.getValue().contains(HURT_SELECTION)) {
         event.setCancelled(true);
      }

      if (event.type == OverlayRenderEvent.OverlayType.CONTAINER && this.hiddenElements.getValue().contains(INVENTORY_BACKGROUND_SELECTION)) {
         event.setCancelled(true);
      }
   }

   private void removeVisualEffects(PlayerUpdateEvent event) {
      if (mc.level != null && mc.player != null) {
         boolean suppressRain = mc.level.isRaining() && this.hiddenElements.getValue().contains(RAIN_SELECTION);
         boolean removeEffects = (mc.player.hasEffect(MobEffects.BLINDNESS) || mc.player.hasEffect(MobEffects.CONFUSION))
            && this.hiddenElements.getValue().contains(EFFECTS_SELECTION);
         if (suppressRain) {
            mc.level.setRainLevel(0.0F);
            mc.level.setThunderLevel(0.0F);
         }

         if (removeEffects) {
            mc.player.removeEffect(MobEffects.CONFUSION);
            mc.player.removeEffect(MobEffects.BLINDNESS);
         }

         if (this.hiddenElements.isSelected(DARKNESS_SELECTION) && mc.player.hasEffect(MobEffects.DARKNESS)) {
            mc.player.removeEffect(MobEffects.DARKNESS);
         }
      }
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      this.removeVisualEffects(event);
      if (this.initializationState == -1) {
         this.previousLavaSelected = this.hiddenElements.isSelected(INITIAL_LAVA_SELECTION);
         this.previousWaterSelected = this.hiddenElements.isSelected(INITIAL_WATER_SELECTION);
         this.initializationState = 1;
      } else {
         if (this.previousLavaSelected != this.hiddenElements.isSelected(LAVA_SELECTION_COMPARISON)) {
            mc.levelRenderer.allChanged();
            this.previousLavaSelected = this.hiddenElements.isSelected(LAVA_SELECTION_UPDATE);
         }

         if (this.previousWaterSelected != this.hiddenElements.isSelected(WATER_SELECTION_COMPARISON)) {
            mc.levelRenderer.allChanged();
            this.previousWaterSelected = this.hiddenElements.isSelected(WATER_SELECTION_UPDATE);
         }
      }
   }

   @Subscribe
   public void onOverlay(OverlayRenderEvent event) {
      this.handleOverlay(event);
   }
}
