package britva.client.module.impl.player;

import britva.client.config.LootSelectionConfig;
import britva.client.event.Subscribe;
import britva.client.event.impl.EventPacket;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.screen.loot.LootGui;
import britva.client.setting.ActionSetting;
import britva.client.setting.BooleanSetting;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.SliderSetting;
import java.util.List;
import lombok.Generated;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import sg.LazyValue;
import sg.LootSelectionModel;
import sg.VolcanoLootCatalog;

public class VBSucker extends Module {
   private final MultiSelectSetting lootItems;
   private final ActionSetting configureLoot;
   private final BooleanSetting discardDisabledLoot;
   private final SliderSetting searchRadius;
   private final SliderSetting minimumPlannedTargets;
   private final SliderSetting playerAvoidance;
   private final SliderSetting maxItemHoldTime;
   private final BooleanSetting dynamicTargetUpdates;
   private final BooleanSetting walkOnMagma;
   private final SliderSetting patrolPointSpacing;
   private final SliderSetting patrolStartDelay;
   private final BooleanSetting renderBoxes;
   private final BooleanSetting renderNames;
   private final BooleanSetting renderHud;
   private final SliderSetting targetLossTime;
   private final SliderSetting reactionTicks;
   private final SliderSetting attackerRetreatDistance;
   private final SliderSetting retreatHealth;
   private final SliderSetting eventPickupDelayTicks;
   private final BooleanSetting directWalk;
   public static final sg.LazyValue<VBSucker> INSTANCE = sg.LazyValue.of(() -> Module.getModule(VBSucker.class));
   private final VBSucker.VBSettings settings;
   private final VBSuckerTargetPlanner targetPlanner;
   private final VBSuckerDebugRenderer debugRenderer;
   private final VBSuckerPathingController pathingController;
   private final VBSuckerTraceRecorder traceRecorder;
   private final VBSuckerInventoryManager inventoryManager;
   private static final String MODULE_NAME = "VBSucker";
   private static final String MODULE_DESCRIPTION = "Vulcan item route";
   private static final String LOOT_ITEMS_LABEL = "Предметы";
   private static final String GUNPOWDER_OPTION = "Gunpowder";
   private static final String MEMBRANE_OPTION = "Membrane";
   private static final String SHELL_OPTION = "Shell";
   private static final String DYE_OPTION = "Dye";
   private static final String CONFIGURE_LOOT_LABEL = "Что лутать";
   private static final String CONFIGURE_LOOT_ACTION = "Открыть";
   private static final String CONFIGURE_LOOT_ICON = "i";
   private static final String DISCARD_DISABLED_LOOT_LABEL = "Выкидывать выключенное";
   private static final String SEARCH_RADIUS_LABEL = "Радиус поиска";
   private static final float DEFAULT_SEARCH_RADIUS = 70.0F;
   private static final float MIN_SEARCH_RADIUS = 10.0F;
   private static final float MAX_SEARCH_RADIUS = 90.0F;
   private static final String MINIMUM_PLANNED_TARGETS_LABEL = "Мин. кол-во планирования целей";
   private static final float DEFAULT_MINIMUM_PLANNED_TARGETS = 8.0F;
   private static final float MAX_MINIMUM_PLANNED_TARGETS = 8.0F;
   private static final String PLAYER_AVOIDANCE_LABEL = "Боятся игроков";
   private static final float MAX_PLAYER_AVOIDANCE = 3.0F;
   private static final float PLAYER_AVOIDANCE_STEP = 0.05F;
   private static final String MAX_ITEM_HOLD_TIME_LABEL = "Макс. удержание предмета";
   private static final float DEFAULT_MAX_ITEM_HOLD_TIME = 4.5F;
   private static final float MAX_ITEM_HOLD_TIME = 6.0F;
   private static final float ITEM_HOLD_TIME_STEP = 0.25F;
   private static final String DYNAMIC_TARGET_UPDATES_LABEL = "Динамическое обновление списка";
   private static final String WALK_ON_MAGMA_LABEL = "Ходить по магме";
   private static final String PATROL_POINT_SPACING_LABEL = "Шаг точек патруля";
   private static final float DEFAULT_PATROL_POINT_SPACING = 45.0F;
   private static final float MIN_PATROL_POINT_SPACING = 45.0F;
   private static final float MAX_PATROL_POINT_SPACING = 120.0F;
   private static final float PATROL_POINT_SPACING_STEP = 5.0F;
   private static final String PATROL_START_DELAY_LABEL = "Время начала патруля";
   private static final float MAX_PATROL_START_DELAY = 3.0F;
   private static final float PATROL_START_DELAY_STEP = 0.05F;
   private static final String RENDER_BOXES_LABEL = "Рендер боксов";
   private static final String RENDER_NAMES_LABEL = "Рендер названий";
   private static final String RENDER_HUD_LABEL = "Худ";
   private static final String TARGET_LOSS_TIME_LABEL = "Время потери цели";
   private static final float DEFAULT_TARGET_LOSS_TIME = 0.08F;
   private static final float MAX_TARGET_LOSS_TIME = 1.5F;
   private static final float TARGET_LOSS_TIME_STEP = 0.01F;
   private static final String REACTION_TICKS_LABEL = "Реакция, тиков";
   private static final float MAX_REACTION_TICKS = 24.0F;
   private static final String ATTACKER_RETREAT_DISTANCE_LABEL = "Уход от бьющих, блоков";
   private static final float DEFAULT_ATTACKER_RETREAT_DISTANCE = 4.0F;
   private static final float MAX_ATTACKER_RETREAT_DISTANCE = 10.0F;
   private static final float ATTACKER_RETREAT_DISTANCE_STEP = 0.5F;
   private static final String RETREAT_HEALTH_LABEL = "Отступать при хп";
   private static final float DEFAULT_RETREAT_HEALTH = 8.0F;
   private static final float MAX_RETREAT_HEALTH = 14.0F;
   private static final String EVENT_PICKUP_DELAY_TICKS_LABEL = "Задержка подбора ивента, тиков";
   private static final float DEFAULT_EVENT_PICKUP_DELAY_TICKS = 60.0F;
   private static final float MIN_EVENT_PICKUP_DELAY_TICKS = 10.0F;
   private static final float MAX_EVENT_PICKUP_DELAY_TICKS = 100.0F;
   private static final float EVENT_PICKUP_DELAY_TICKS_STEP = 5.0F;
   private static final String DIRECT_WALK_LABEL = "Прямой ход";
   private static final String MODULE_SEARCH_ALIAS = "vbsucker";
   private static final String VULCAN_SEARCH_ALIAS = "vulcan";
   private static final String BARITONE_SEARCH_ALIAS = "baritone";
   private static final String ITEM_ROUTE_SEARCH_ALIAS = "item route";
   private static final String GUNPOWDER_SEARCH_ALIAS = "gunpowder";
   private static final String MEMBRANE_SEARCH_ALIAS = "membrane";
   private static final String SHELL_SEARCH_ALIAS = "shell";
   private static final String DYE_SEARCH_ALIAS = "dye";
   private static final String RUSSIAN_VOLCANO_SEARCH_ALIAS = "вулкан";
   private static final double REACH_DISTANCE = 1.05;
   private static final double PATROL_RADIUS = 11.0;

   @Generated
   public SliderSetting getAttackerRetreatDistance() {
      return this.attackerRetreatDistance;
   }

   @Generated
   public BooleanSetting getDirectWalk() {
      return this.directWalk;
   }

   @Override
   public void onEnabled() {
      super.onEnabled();
      this.resetRoute();
      this.pathingController.resetBrainForEnable();
      this.inventoryManager.reset();
      VBSuckerPerformanceProfiler.setEnabled(true);
   }

   @Subscribe
   public void onOverlayRender(RenderEvent.HudRenderEvent.PostCameraOverlayRenderEvent event) {
      if (mc.player != null && mc.level != null) {
         long frameStartNanos = VBSuckerPerformanceProfiler.beginStage(VBSuckerPerformanceProfiler.Stage.FRAME2D);
         this.debugRenderer.renderOverlay(event.getGraphics());
         VBSuckerPerformanceProfiler.endStage(VBSuckerPerformanceProfiler.Stage.FRAME2D, frameStartNanos);
      }
   }

   @Generated
   public BooleanSetting getDynamicTargetUpdates() {
      return this.dynamicTargetUpdates;
   }

   private void resetRoute() {
      this.targetPlanner.reset();
      this.debugRenderer.clear();
      this.pathingController.resetControl();
   }

   @Generated
   public MultiSelectSetting getLootItems() {
      return this.lootItems;
   }

   @Generated
   public VBSuckerTraceRecorder getTraceRecorder() {
      return this.traceRecorder;
   }

   public boolean isCatalogItem(Item item) {
      return sg.VolcanoLootCatalog.specialItemId(item) != null;
   }

   public double getReachDistance() {
      return REACH_DISTANCE;
   }

   @Generated
   public SliderSetting getMaxItemHoldTime() {
      return this.maxItemHoldTime;
   }

   @Generated
   public SliderSetting getPatrolPointSpacing() {
      return this.patrolPointSpacing;
   }

   @Generated
   public SliderSetting getPatrolStartDelay() {
      return this.patrolStartDelay;
   }

   @Generated
   public SliderSetting getTargetLossTime() {
      return this.targetLossTime;
   }

   VBSuckerTraceRecorder traceRecorder() {
      return this.traceRecorder;
   }

   @Generated
   public BooleanSetting getWalkOnMagma() {
      return this.walkOnMagma;
   }

   @Generated
   public SliderSetting getReactionTicks() {
      return this.reactionTicks;
   }

   @Generated
   public VBSucker.VBSettings getVbSettings() {
      return this.settings;
   }

   public VBSucker() {
      super(MODULE_NAME, Category.Player, -1, MODULE_DESCRIPTION);
      this.lootItems = new MultiSelectSetting(LOOT_ITEMS_LABEL, GUNPOWDER_OPTION, MEMBRANE_OPTION, SHELL_OPTION, DYE_OPTION);
      this.configureLoot = new ActionSetting(CONFIGURE_LOOT_LABEL, CONFIGURE_LOOT_ACTION, () -> LootGui.toggle(sg.LootSelectionModel.forVolcanoLoot())).withIcon(CONFIGURE_LOOT_ICON);
      this.discardDisabledLoot = new BooleanSetting(DISCARD_DISABLED_LOOT_LABEL, true);
      this.searchRadius = new SliderSetting(SEARCH_RADIUS_LABEL, DEFAULT_SEARCH_RADIUS, MIN_SEARCH_RADIUS, MAX_SEARCH_RADIUS, 1.0F);
      this.minimumPlannedTargets = new SliderSetting(MINIMUM_PLANNED_TARGETS_LABEL, DEFAULT_MINIMUM_PLANNED_TARGETS, 1.0F, MAX_MINIMUM_PLANNED_TARGETS, 1.0F);
      this.playerAvoidance = new SliderSetting(PLAYER_AVOIDANCE_LABEL, 0.0F, 0.0F, MAX_PLAYER_AVOIDANCE, PLAYER_AVOIDANCE_STEP);
      this.maxItemHoldTime = new SliderSetting(MAX_ITEM_HOLD_TIME_LABEL, DEFAULT_MAX_ITEM_HOLD_TIME, 2.0F, MAX_ITEM_HOLD_TIME, ITEM_HOLD_TIME_STEP);
      this.dynamicTargetUpdates = new BooleanSetting(DYNAMIC_TARGET_UPDATES_LABEL, true);
      this.walkOnMagma = new BooleanSetting(WALK_ON_MAGMA_LABEL, true);
      this.patrolPointSpacing = new SliderSetting(PATROL_POINT_SPACING_LABEL, DEFAULT_PATROL_POINT_SPACING, MIN_PATROL_POINT_SPACING, MAX_PATROL_POINT_SPACING, PATROL_POINT_SPACING_STEP);
      this.patrolStartDelay = new SliderSetting(PATROL_START_DELAY_LABEL, 0.0F, 0.0F, MAX_PATROL_START_DELAY, PATROL_START_DELAY_STEP);
      this.renderBoxes = new BooleanSetting(RENDER_BOXES_LABEL, true);
      this.renderNames = new BooleanSetting(RENDER_NAMES_LABEL, true);
      this.renderHud = new BooleanSetting(RENDER_HUD_LABEL, true);
      this.targetLossTime = new SliderSetting(TARGET_LOSS_TIME_LABEL, DEFAULT_TARGET_LOSS_TIME, 0.0F, MAX_TARGET_LOSS_TIME, TARGET_LOSS_TIME_STEP);
      this.reactionTicks = new SliderSetting(REACTION_TICKS_LABEL, 2.0F, 0.0F, MAX_REACTION_TICKS, 1.0F);
      this.attackerRetreatDistance = new SliderSetting(ATTACKER_RETREAT_DISTANCE_LABEL, DEFAULT_ATTACKER_RETREAT_DISTANCE, 0.0F, MAX_ATTACKER_RETREAT_DISTANCE, ATTACKER_RETREAT_DISTANCE_STEP);
      this.retreatHealth = new SliderSetting(RETREAT_HEALTH_LABEL, DEFAULT_RETREAT_HEALTH, 0.0F, MAX_RETREAT_HEALTH, 1.0F);
      this.eventPickupDelayTicks = new SliderSetting(EVENT_PICKUP_DELAY_TICKS_LABEL, DEFAULT_EVENT_PICKUP_DELAY_TICKS, MIN_EVENT_PICKUP_DELAY_TICKS, MAX_EVENT_PICKUP_DELAY_TICKS, EVENT_PICKUP_DELAY_TICKS_STEP);
      this.directWalk = new BooleanSetting(DIRECT_WALK_LABEL, true);
      this.settings = VBSucker.VBSettings.defaults();
      this.addSettings(this.configureLoot, this.discardDisabledLoot, this.lootItems);
      this.lootItems.visibleWhen(false);
      this.addSearchAliases(MODULE_SEARCH_ALIAS, VULCAN_SEARCH_ALIAS, BARITONE_SEARCH_ALIAS, ITEM_ROUTE_SEARCH_ALIAS, GUNPOWDER_SEARCH_ALIAS, MEMBRANE_SEARCH_ALIAS, SHELL_SEARCH_ALIAS, DYE_SEARCH_ALIAS, RUSSIAN_VOLCANO_SEARCH_ALIAS);
      this.lootItems.getValue().addAll(this.lootItems.getOptions());
      this.targetPlanner = new VBSuckerTargetPlanner(this);
      this.debugRenderer = new VBSuckerDebugRenderer(this);
      this.pathingController = new VBSuckerPathingController(this);
      this.traceRecorder = new VBSuckerTraceRecorder(this);
      this.inventoryManager = new VBSuckerInventoryManager(this);
   }

   @Generated
   public VBSuckerPathingController getPathingController() {
      return this.pathingController;
   }

   @Generated
   public BooleanSetting getRenderNames() {
      return this.renderNames;
   }

   @Generated
   public VBSuckerDebugRenderer getDebugRenderer() {
      return this.debugRenderer;
   }

   public static List<String> getHudLines() {
      VBSucker module = INSTANCE.get();
      return module == null
         ? List.of()
         : module.debugRenderer.buildHudLines(module.targetPlanner.targets());
   }

   public static boolean isHudEnabled() {
      VBSucker module = INSTANCE.get();
      return module != null && module.renderHud.getValue() && module.isEnabled();
   }

   @Generated
   public SliderSetting getMinimumPlannedTargets() {
      return this.minimumPlannedTargets;
   }

   @Generated
   public BooleanSetting getRenderHud() {
      return this.renderHud;
   }

   @Generated
   public BooleanSetting getDiscardDisabledLoot() {
      return this.discardDisabledLoot;
   }

   @Generated
   public ActionSetting getConfigureLoot() {
      return this.configureLoot;
   }

   @Generated
   public BooleanSetting getRenderBoxes() {
      return this.renderBoxes;
   }

   public double getPatrolRadius() {
      return PATROL_RADIUS;
   }

   @Generated
   public SliderSetting getEventPickupDelayTicks() {
      return this.eventPickupDelayTicks;
   }

   public boolean isSupportedItem(Item item) {
      return this.isCatalogItem(item);
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (mc.player != null && mc.level != null) {
         long stageStartNanos = VBSuckerPerformanceProfiler.beginStage(VBSuckerPerformanceProfiler.Stage.TARGETS);
         this.targetPlanner.tickTargets();
         VBSuckerPerformanceProfiler.endStage(VBSuckerPerformanceProfiler.Stage.TARGETS, stageStartNanos);
         stageStartNanos = VBSuckerPerformanceProfiler.beginStage(VBSuckerPerformanceProfiler.Stage.NAV);
         this.pathingController
            .tickPlanning(
               this.targetPlanner.targets(),
               this.targetPlanner.lootCandidates(this.targetPlanner.plannerTick()),
               this.targetPlanner.patrolAnchorVector()
            );
         VBSuckerPerformanceProfiler.endStage(VBSuckerPerformanceProfiler.Stage.NAV, stageStartNanos);
         stageStartNanos = VBSuckerPerformanceProfiler.beginStage(VBSuckerPerformanceProfiler.Stage.INV);
         this.inventoryManager.update(this.pathingController.getCurrentPlan());
         VBSuckerPerformanceProfiler.endStage(VBSuckerPerformanceProfiler.Stage.INV, stageStartNanos);
         stageStartNanos = VBSuckerPerformanceProfiler.beginStage(VBSuckerPerformanceProfiler.Stage.PATH);
         this.debugRenderer.updateSnapshots(this.targetPlanner.targets());
         VBSuckerPerformanceProfiler.endStage(VBSuckerPerformanceProfiler.Stage.PATH, stageStartNanos);
         VBSuckerPerformanceProfiler.flushIfDue();
      } else {
         this.resetRoute();
      }
   }

   @Generated
   public SliderSetting getRetreatHealth() {
      return this.retreatHealth;
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (mc.player != null && mc.level != null) {
         long frameStartNanos = VBSuckerPerformanceProfiler.beginStage(VBSuckerPerformanceProfiler.Stage.FRAME3D);
         this.debugRenderer.captureCamera(event.getProjectionMatrix());
         this.debugRenderer.renderWorld();
         VBSuckerPerformanceProfiler.endStage(VBSuckerPerformanceProfiler.Stage.FRAME3D, frameStartNanos);
      }
   }

   @Generated
   public SliderSetting getPlayerAvoidance() {
      return this.playerAvoidance;
   }

   @Generated
   public VBSuckerInventoryManager getInventoryManager() {
      return this.inventoryManager;
   }

   @Generated
   public VBSuckerTargetPlanner getTargetPlanner() {
      return this.targetPlanner;
   }

   public boolean isSelectedLootStack(ItemStack stack) {
      return sg.VolcanoLootCatalog.matchesSelection(stack, LootSelectionConfig.getVbLootConfig()::isEnabled);
   }

   @Override
   public void onDisabled() {
      super.onDisabled();
      VBSuckerPerformanceProfiler.setEnabled(false);
      this.inventoryManager.reset();
      this.resetRoute();
   }

   @Subscribe
   public void onPacket(EventPacket event) {
      if (event.isReceive() && mc.player != null) {
         if (event.getPacket() instanceof ClientboundDamageEventPacket damagePacket
            && damagePacket.entityId() == mc.player.getId()) {
            this.pathingController.recordDamageSource(damagePacket.sourceCauseId());
         }

         if (event.getPacket() instanceof ClientboundTakeItemEntityPacket takeItemPacket) {
            this.pathingController.recordItemPickup(takeItemPacket.getItemId(), takeItemPacket.getPlayerId());
         }
      }
   }

   @Generated
   public SliderSetting getSearchRadius() {
      return this.searchRadius;
   }

   record NavSettings(
      int goalRange,
      long blockTime,
      long failGrace,
      long noTargetGrace,
      double progressEpsilon,
      long minRepathDelay,
      long maxRepathDelay,
      double reissueDistSq,
      double switchPenalty
   ) {
   }

   record RenderSettings(double pathYOffset, double nameYOffset, float lineWidth, float alpha) {
   }

   record ScoreSettings(
      double itemWeight,
      double distWeight,
      double travelWeight,
      double contestGround,
      double contestAir,
      double waitBonus,
      double stackBonus,
      double ageBonus,
      double airbornePenalty,
      double chainPenalty,
      double contestRadiusSq,
      double airborneTravelPenalty,
      double descendPenalty,
      double goalBlend
   ) {
   }

   record TargetSettings(
      int reachMinNodes,
      int reachMaxNodes,
      long snapshotRebuild,
      long snapshotStale,
      int standCacheMax,
      long standCacheCleanup,
      int goalCandidates,
      long queueMemory,
      float farRangeThreshold,
      int nearAnchorRadius,
      int farAnchorRadius,
      int anchorVertical
   ) {
   }

   record VBSettings(VBSucker.NavSettings nav, VBSucker.TargetSettings target, VBSucker.ScoreSettings score, VBSucker.RenderSettings rendering) {
      static VBSucker.VBSettings defaults() {
         return new VBSucker.VBSettings(
            new VBSucker.NavSettings(0, 2200L, 350L, 180L, 0.14, 45L, 95L, 0.5, 0.3),
            new VBSucker.TargetSettings(2200, 7600, 150L, 700L, 45000, 2400L, 8, 12000L, 45.0F, 1, 2, 3),
            new VBSucker.ScoreSettings(1.0, 0.55, 1.55, 3.8, 2.2, 1.0, 0.026, 0.005, 0.85, 0.24, 9.0, 6.0, 2.0, 0.9),
            new VBSucker.RenderSettings(0.06, 0.25, 2.0F, 0.95F)
         );
      }
   }
}
