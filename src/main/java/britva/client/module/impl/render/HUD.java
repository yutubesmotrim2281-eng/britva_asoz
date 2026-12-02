package britva.client.module.impl.render;

import britva.client.event.Subscribe;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.module.impl.hud.ArmorList;
import britva.client.module.impl.hud.BaseFinderHud;
import britva.client.module.impl.hud.Cooldowns;
import britva.client.module.impl.hud.Coordinates;
import britva.client.module.impl.hud.Events;
import britva.client.module.impl.hud.HotKeys;
import britva.client.module.impl.hud.Keystrokes;
import britva.client.module.impl.hud.Notifications;
import britva.client.module.impl.hud.Potions;
import britva.client.module.impl.hud.StaffList;
import britva.client.module.impl.hud.TargetHud;
import britva.client.module.impl.hud.VBSuckerHud;
import britva.client.module.impl.hud.Watermark;
import britva.client.module.impl.player.BaseFinder;
import britva.client.module.impl.player.VBSucker;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.SliderSetting;
import sg.LazyValue;

public class HUD extends Module {
   public static sg.LazyValue<HUD> INSTANCE = sg.LazyValue.of(() -> Module.getModule(HUD.class));
   Watermark watermark = new Watermark();
   HotKeys hotKeys = new HotKeys();
   ArmorList armorList = new ArmorList();
   Potions potions = new Potions();
   Cooldowns cooldowns = new Cooldowns();
   StaffList staffList = new StaffList();
   Coordinates coordinates = new Coordinates();
   Events events = new Events();
   Keystrokes keystrokes = new Keystrokes();
   TargetHud targetHud = new TargetHud();
   BaseFinderHud baseFinderHud = new BaseFinderHud();
   VBSuckerHud vBSuckerHud = new VBSuckerHud();
   Notifications notifications = new Notifications();
   public MultiSelectSetting visibleElements;
   public BooleanSetting windowListV2Migrated;
   public ModeSetting armorLayout;
   public BooleanSetting hideNearbyEventHud;
   public BooleanSetting hideInactiveHud;
   public static final float чЛ = 90.0F;
   public SliderSetting hudScale;
   private static final String MODULE_NAME = "HUD";
   private static final String DESCRIPTION = "Визуальная часть клиента";
   private static final String ELEMENTS_LABEL = "Худ";
   private static final String WATERMARK_OPTION = "WaterMark";
   private static final String ARMOR_OPTION = "ArmorList";
   private static final String COOLDOWNS_OPTION = "CoolDowns";
   private static final String COORDINATES_OPTION = "Coordinates";
   private static final String EVENTS_OPTION = "Events";
   private static final String HOTKEYS_OPTION = "HotKeys";
   private static final String KEYSTROKES_OPTION = "KeyStrokes";
   private static final String POTIONS_OPTION = "Potions";
   private static final String STAFF_OPTION = "StaffList";
   private static final String TARGET_OPTION = "TargetHUD";
   private static final String WINDOW_LIST_V2_LABEL = "Список окон v2";
   private static final String LAYOUT_LABEL = "Mode";
   private static final String DEFAULT_LAYOUT = "Horizontal";
   private static final String HORIZONTAL_LAYOUT = "Horizontal";
   private static final String VERTICAL_LAYOUT = "Vertical";
   private static final String HIDE_NEARBY_EVENTS_LABEL = "Скрывать в 10 метрах";
   private static final String HIDE_INACTIVE_LABEL = "Скрывать неактивный худ";
   private static final String SCALE_LABEL = "Размер худа";
   private static final float DEFAULT_SCALE = 90.0F;
   private static final float MIN_SCALE = 50.0F;
   private static final float MAX_SCALE = 150.0F;
   private static final float SCALE_STEP = 5.0F;
   private static final String WATERMARK_SELECTION = "WaterMark";
   private static final String ARMOR_SELECTION = "ArmorList";
   private static final String COOLDOWNS_SELECTION = "CoolDowns";
   private static final String COORDINATES_SELECTION = "Coordinates";
   private static final String HOTKEYS_SELECTION = "HotKeys";
   private static final String KEYSTROKES_SELECTION = "KeyStrokes";
   private static final String POTIONS_SELECTION = "Potions";
   private static final String STAFF_SELECTION = "StaffList";
   private static final String TARGET_SELECTION = "TargetHUD";

   @Override
   public void onConfigLoaded() {
      if (!this.windowListV2Migrated.getValue()) {
         if (this.visibleElements.getValue().isEmpty()) {
            this.visibleElements.getValue().addAll(this.visibleElements.getOptions());
         }

         this.windowListV2Migrated.setValue(true);
      }
   }

   private void setElementEnabled(Module element, boolean enabled) {
      if (enabled && !element.isEnabled()) {
         element.setEnabled(true);
      } else if (!enabled && element.isEnabled()) {
         element.setEnabled(false);
      }
   }

   @Override
   protected void onDisabled() {
      super.onDisabled();
      this.syncElementStates();
   }

   private void syncSelectedElement(Module element, String option) {
      this.setElementEnabled(element, this.isEnabled() && this.visibleElements.isSelected(option));
   }

   public HUD() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
      this.visibleElements = new MultiSelectSetting(ELEMENTS_LABEL, WATERMARK_OPTION, ARMOR_OPTION, COOLDOWNS_OPTION, COORDINATES_OPTION, EVENTS_OPTION, HOTKEYS_OPTION, KEYSTROKES_OPTION, POTIONS_OPTION, STAFF_OPTION, TARGET_OPTION)
         .visibleWhen(false);
      this.windowListV2Migrated = new BooleanSetting(WINDOW_LIST_V2_LABEL, false).visibleWhen(false);
      this.armorLayout = new ModeSetting(LAYOUT_LABEL, DEFAULT_LAYOUT, HORIZONTAL_LAYOUT, VERTICAL_LAYOUT).visibleWhen(false);
      this.hideNearbyEventHud = new BooleanSetting(HIDE_NEARBY_EVENTS_LABEL, true).visibleWhen(false);
      this.hideInactiveHud = new BooleanSetting(HIDE_INACTIVE_LABEL, true);
      this.hudScale = new SliderSetting(SCALE_LABEL, DEFAULT_SCALE, MIN_SCALE, MAX_SCALE, SCALE_STEP).visibleWhen(false);
      this.addSettings(this.hudScale, this.visibleElements, this.hideInactiveHud, this.armorLayout, this.hideNearbyEventHud, this.windowListV2Migrated);
      this.visibleElements.getValue().addAll(this.visibleElements.getOptions());
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      this.syncElementStates();
   }

   @Override
   protected void onEnabled() {
      super.onEnabled();
      this.syncElementStates();
   }

   public void syncElementStates() {
      this.syncSelectedElement(this.watermark, WATERMARK_SELECTION);
      this.syncSelectedElement(this.armorList, ARMOR_SELECTION);
      this.syncSelectedElement(this.cooldowns, COOLDOWNS_SELECTION);
      this.syncSelectedElement(this.coordinates, COORDINATES_SELECTION);
      this.setElementEnabled(this.events, this.isEnabled());
      this.syncSelectedElement(this.hotKeys, HOTKEYS_SELECTION);
      this.syncSelectedElement(this.keystrokes, KEYSTROKES_SELECTION);
      this.syncSelectedElement(this.potions, POTIONS_SELECTION);
      this.syncSelectedElement(this.staffList, STAFF_SELECTION);
      this.syncSelectedElement(this.targetHud, TARGET_SELECTION);
      this.setElementEnabled(this.baseFinderHud, this.isEnabled() && BaseFinder.isHudEnabled());
      this.setElementEnabled(this.vBSuckerHud, this.isEnabled() && VBSucker.isHudEnabled());
      this.setElementEnabled(this.notifications, this.isEnabled());
   }
}
