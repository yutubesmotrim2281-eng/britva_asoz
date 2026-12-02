package sg;

import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.config.ModuleConfigSerializer;
import britva.client.event.Subscribe;
import britva.client.event.impl.MouseButtonEvent;
import britva.client.event.impl.MouseScrollEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.module.api.HudElementModule;
import britva.client.module.impl.render.HUD;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.Fonts;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import org.lwjgl.glfw.GLFW;

public class HudEditor implements MinecraftAccess {
   private static sg.HudEditor instance;
   private final List<sg.HudDraggable> draggables = new ArrayList<>();
   private final List<sg.HudEditor.DragGroup> dragGroups = new ArrayList<>();
   private GuiGraphics graphics;
   private sg.HudDraggable pendingGroupPartner;
   private final Animation controlsReveal;
   private final Animation snapGridReveal;
   private final Animation relocateButtonReveal;
   private final Animation relocateButtonHover;
   private boolean backendPassActive;
   private static final float йЖ = 34.0F;
   private final sg.HudWidgetContextMenu contextMenu;
   private final Map<sg.HudDraggable, sg.UiContourGeometry> outlineContours;
   private static final float йЩ = 0.45F;
   private static final float йl = 6.0F;
   private float groupShadowStrength;
   private sg.HudDraggable hoveredDraggable;
   private HudElementModule hoveredAddableModule;
   private final Map<HudElementModule, sg.SpringFloatAnimation> addableModuleHoverAnimations;
   private float mouseX;
   private float mouseY;
   private boolean interactionEnabled;
   private final sg.HudScaleTooltip scaleTooltip;
   private boolean hudScaleChanged;
   private final sg.HudEditorOverlayRenderer.Reset reset;
   private sg.HudEditor.Box resetButtonBounds;
   private sg.HudEditor.Snap snap;
   private final sg.HudEditorOverlayRenderer.Guides guides;
   private boolean subscribedToEvents;
   private boolean deleteKeyWasDown;
   private boolean chatWasOpen;
   public float initialGuiScale;
   private float localHudScale;
   private static final float й8 = 1.0F;
   private static final float й5 = 1.3F;
   private static final float й衣 = 0.1F;
   private boolean localScaleLoaded;
   private HudElementModule contextMenuModule;
   private final Map<Object, Long> drawOrders;
   private long nextDrawOrder;
   private static final long CONTROLS_REVEAL_DURATION_MS = 220L;
   private static final long SNAP_GRID_REVEAL_DURATION_MS = 220L;
   private static final long RELOCATE_REVEAL_DURATION_MS = 220L;
   private static final long RELOCATE_HOVER_DURATION_MS = 160L;
   private static final float CONTROLS_OVERLAY_VISIBILITY_EPSILON = 0.01F;
   private static final float RELOCATE_OVERLAY_VISIBILITY_EPSILON = 0.01F;
   private static final float CONTROLS_DRAW_EPSILON = 0.01F;
   private static final float HELP_PANEL_HEIGHT = 34.0F;
   private static final float RELOCATE_DRAW_EPSILON = 0.01F;
   private static final double RELOCATE_MOUSE_X_DIVISOR = 2.0;
   private static final double RELOCATE_MOUSE_Y_DIVISOR = 2.0;
   private static final double TOOLTIP_MOUSE_X_DIVISOR = 2.0;
   private static final double TOOLTIP_MOUSE_Y_DIVISOR = 2.0;
   private static final float RESET_BUTTON_TOP_GAP = 5.0F;
   private static final float RESET_BUTTON_SLIDE_DISTANCE = 8.0F;
   private static final double RESET_MOUSE_X_DIVISOR = 2.0;
   private static final double RESET_MOUSE_Y_DIVISOR = 2.0;
   private static final float RESET_BACKEND_HEIGHT = 22.0F;
   private static final float RESET_HITBOX_HEIGHT = 22.0F;
   private static final float RESET_ALL_HUD_SCALE = 90.0F;
   private static final float DEFAULT_LAYOUT_REFERENCE_WIDTH = 960.0F;
   private static final float DEFAULT_LAYOUT_REFERENCE_HEIGHT = 540.0F;
   private static final double CONTEXT_MENU_MOUSE_X_DIVISOR = 2.0;
   private static final double CONTEXT_MENU_MOUSE_Y_DIVISOR = 2.0;
   private static final float MIN_ADDABLE_WIDTH = 4.0F;
   private static final float MIN_ADDABLE_HEIGHT = 4.0F;
   private static final float ADDABLE_LABEL_VISIBILITY_EPSILON = 0.01F;
   private static final double SCROLL_MOUSE_X_DIVISOR = 2.0;
   private static final double SCROLL_MOUSE_Y_DIVISOR = 2.0;
   private static final float MAX_SCROLL_LOCAL_SCALE = 1.3F;
   private static final float LOCAL_SCALE_SCROLL_INCREASE = 0.1F;
   private static final float LOCAL_SCALE_SCROLL_DECREASE = -0.1F;
   private static final double MIDDLE_CLICK_MOUSE_X_DIVISOR = 2.0;
   private static final double MIDDLE_CLICK_MOUSE_Y_DIVISOR = 2.0;
   private static final float MIDDLE_CLICK_HUD_SCALE_RESET = 90.0F;
   private static final float HUD_PASS_GRID_VISIBILITY_EPSILON = 0.01F;
   private static final double FRAME_MOUSE_X_DIVISOR = 2.0;
   private static final double FRAME_MOUSE_Y_DIVISOR = 2.0;
   private static final float GROUP_HOVER_SHADOW_WEIGHT = 0.3F;
   private static final double PRESS_MOUSE_X_DIVISOR = 2.0;
   private static final double PRESS_MOUSE_Y_DIVISOR = 2.0;
   private static final float RESET_PRESS_REVEAL_THRESHOLD = 0.5F;
   private static final double DRAG_MOUSE_X_DIVISOR = 2.0;
   private static final double DRAG_MOUSE_Y_DIVISOR = 2.0;
   private static final double HIT_TEST_MOUSE_X_DIVISOR = 2.0;
   private static final double HIT_TEST_MOUSE_Y_DIVISOR = 2.0;
   private static final float ITEM_OUTLINE_VISIBILITY_EPSILON = 0.01F;
   private static final float ITEM_OUTLINE_EXPANSION = 3.0F;
   private static final float ITEM_OUTLINE_RADIUS = 11.0F;
   private static final float ITEM_OUTLINE_ALPHA = 100.0F;
   private static final float ITEM_OUTLINE_STROKE_WIDTH = 1.2F;
   private static final float ITEM_GLOW_VISIBILITY_EPSILON = 0.01F;
   private static final float ITEM_GLOW_BASE_PULSE = 0.05F;
   private static final float ITEM_GLOW_INTERACTION_PULSE = 0.03F;
   private static final float ITEM_GLOW_X_EXPANSION = 3.0F;
   private static final float ITEM_GLOW_Y_EXPANSION = 3.0F;
   private static final float ITEM_GLOW_WIDTH_EXPANSION = 6.0F;
   private static final float ITEM_GLOW_HEIGHT_EXPANSION = 6.0F;
   private static final float ITEM_GLOW_RADIUS = 11.0F;
   private static final float DARK_GLOW_ALPHA = 58.0F;
   private static final float DARK_GLOW_SPREAD = 18.0F;
   private static final float DARK_GLOW_BLUR = 4.5F;
   private static final float DARK_GLOW_CUT = 0.9F;
   private static final float DARK_GLOW_POWER = 0.9F;
   private static final float LIGHT_GLOW_ALPHA = 18.0F;
   private static final float LIGHT_GLOW_SPREAD = 6.0F;
   private static final float LIGHT_GLOW_BLUR = 2.5F;
   private static final float LIGHT_GLOW_CUT = 0.5F;
   private static final float LIGHT_GLOW_POWER = 0.55F;
   private static final float GROUP_OUTLINE_VISIBILITY_EPSILON = 0.01F;
   private static final float GROUP_OUTLINE_EXPANSION = 3.0F;
   private static final float GROUP_OUTLINE_RADIUS = 12.0F;
   private static final float GROUP_OUTLINE_ALPHA = 90.0F;
   private static final float GROUP_OUTLINE_STROKE_WIDTH = 1.2F;
   private static final float GROUP_GLOW_VISIBILITY_EPSILON = 0.01F;
   private static final float GROUP_GLOW_BASE_PULSE = 0.05F;
   private static final float GROUP_GLOW_INTERACTION_PULSE = 0.03F;
   private static final float GROUP_GLOW_X_EXPANSION = 3.0F;
   private static final float GROUP_GLOW_Y_EXPANSION = 3.0F;
   private static final float GROUP_GLOW_WIDTH_EXPANSION = 6.0F;
   private static final float GROUP_GLOW_HEIGHT_EXPANSION = 6.0F;
   private static final float GROUP_GLOW_RADIUS = 12.0F;
   private static final float HELP_TEXT_VISIBILITY_EPSILON = 0.01F;
   private static final String SELECT_HELP_TEXT = "Ctrl + Left Click что-бы выделить";
   private static final String CREATE_GROUP_HELP_TEXT = "Ctrl + Left Shift + Left Click что-бы создать группу";
   private static final String SNAP_GRID_HELP_TEXT = "Left Shift + Left Click что-бы вызвать сетку";
   private static final String DISBAND_GROUP_HELP_TEXT = "Ctrl + Left Click + Delete что-бы удалить группу";
   private static final String SETTINGS_AND_SCALE_HELP_TEXT = "ПКМ по окну - настройки окна | Ctrl + колесо над окном - его размер";
   private static final float HELP_LINE_SPACING = 9.0F;
   private static final float ЬЕЮ = 118.0F;
   private static final float HELP_DEFAULT_TOP = 30.0F;
   private static final float HELP_TOP_GUI_SCALE_ONE = 20.0F;
   private static final float HELP_TOP_GUI_SCALE_TWO = 25.0F;
   private static final float HELP_TOP_GUI_SCALE_THREE = 30.0F;
   private static final float HELP_TOP_GUI_SCALE_FOUR = 39.0F;
   private static final float HELP_TOP_GUI_SCALE_FIVE = 48.0F;
   private static final float HELP_TOP_GUI_SCALE_SIX = 56.0F;
   private static final float HELP_TOP_GUI_SCALE_SEVEN = 65.0F;
   private static final float HELP_TOP_GUI_SCALE_EIGHT = 73.0F;
   private static final float HELP_TOP_LARGE_GUI_SCALE = 82.0F;
   private static final float CREATE_GROUP_HELP_ALPHA = 125.0F;
   private static final float SNAP_GRID_HELP_ALPHA = 125.0F;
   private static final float DISBAND_HELP_LINE_INDEX = 3.0F;
   private static final float DISBAND_GROUP_HELP_ALPHA = 125.0F;
   private static final float SELECT_HELP_ALPHA = 125.0F;
   private static final float SETTINGS_HELP_LINE_INDEX = 4.0F;
   private static final float SETTINGS_HELP_ALPHA = 125.0F;
   private static final float RELOCATE_BACKEND_HEIGHT = 22.0F;
   private static final float RELOCATE_BACKEND_TOP = 7.0F;
   private static final float RELOCATE_BACKEND_SLIDE = 12.0F;
   private static final float RELOCATE_IMMEDIATE_WIDTH = 130.0F;
   private static final float RELOCATE_IMMEDIATE_HEIGHT = 25.0F;
   private static final float RELOCATE_IMMEDIATE_SLIDE = 9.0F;
   private static final float RELOCATE_IMMEDIATE_TOP_OFFSET = 11.5F;
   private static final float RELOCATE_IMMEDIATE_VISIBILITY_EPSILON = 0.01F;
   private static final float RELOCATE_BODY_RADIUS = 11.0F;
   private static final float RELOCATE_SHAPE_SMOOTHNESS = 10.0F;
   private static final float RELOCATE_CAP_HEIGHT = 12.0F;
   private static final float RELOCATE_BODY_INSET = 8.0F;
   private static final float RELOCATE_LABEL_ALPHA = 255.0F;
   private static final float RELOCATE_SHADOW_ALPHA = 52.0F;
   private static final float RELOCATE_SHADOW_SPREAD = 12.0F;
   private static final float RELOCATE_SHADOW_BLUR = 3.0F;
   private static final float RELOCATE_SHADOW_CUT = 0.86F;
   private static final float RELOCATE_SHADOW_POWER = 0.86F;
   private static final float RELOCATE_SHADOW_PULSE = 0.04F;
   private static final float RELOCATE_FILL_ALPHA = 230.0F;
   private static final float RELOCATE_HIGHLIGHT_ALPHA = 5.0F;
   private static final String RELOCATE_LABEL_TEXT = "Обновить позицию элементов";
   private static final float RELOCATE_LABEL_FONT_SIZE = 5.5F;
   private static final float HELP_DRAW_FONT_SIZE = 6.0F;
   private static final float HELP_MEASURE_FONT_SIZE = 6.0F;
   private static final float MODULE_REVEAL_VISIBILITY_EPSILON = 0.01F;
   private static final float MODULE_HOVER_SHADOW_WEIGHT = 0.3F;
   private static final float MODULE_HOVER_OUTLINE_WEIGHT = 0.45F;
   private static final float MODULE_CONTOUR_VISIBILITY_EPSILON = 0.01F;
   private static final float RESIZE_WIDTH_EPSILON = 0.001F;
   private static final float RESIZE_HEIGHT_EPSILON = 0.001F;
   private static final float RIGHT_ANCHOR_THRESHOLD = 0.62F;
   private static final float LEFT_ANCHOR_THRESHOLD = 0.38F;
   private static final float CENTER_ANCHOR_WEIGHT = 0.5F;
   private static final float BOTTOM_ANCHOR_THRESHOLD = 0.62F;
   private static final float GROUP_HOVER_OUTLINE_WEIGHT = 0.45F;
   private static final float GROUP_CONTOUR_VISIBILITY_EPSILON = 0.01F;
   private static final float GROUP_UNION_RADIUS = 6.0F;
   private static final float GENERIC_ITEM_CONTOUR_RADIUS = 8.0F;
   private static final float BACKEND_GRID_VISIBILITY_EPSILON = 0.01F;
   private static final float SNAP_GUIDE_VISIBILITY_EPSILON = 0.01F;
   private static final float FADE_SCALE_EXPANSION = 0.11F;
   private static final float GROUP_WIDGET_SPACING = 3.0F;
   private static final float MAX_SNAP_DISTANCE = 8.0F;
   private static final float GRID_EDGE_MARGIN = 6.0F;
   private static final float GRID_INTERVAL_COUNT = 4.0F;
   private static final float IMMEDIATE_GRID_VISIBILITY_EPSILON = 0.01F;
   private static final float IMMEDIATE_GRID_MARGIN = 6.0F;
   private static final float GRID_MINOR_LINE_ALPHA = 70.0F;
   private static final float GRID_CENTER_LINE_ALPHA = 112.0F;
   private static final float GRID_FRAME_ALPHA = 165.0F;
   private static final float GRID_FILL_ALPHA = 18.0F;
   private static final float HORIZONTAL_GRID_DIVISIONS = 4.0F;
   private static final float VERTICAL_GRID_DIVISIONS = 4.0F;
   private static final float RELOCATION_DISTANCE_WEIGHT = 0.001F;
   private static final float RELOCATION_OVERLAP_WEIGHT = 1000.0F;
   private static final float RELOCATION_MOVEMENT_EPSILON = 0.05F;
   private static final String SCALE_WRITE_DIRECTORY = "britva";
   private static final String SCALE_WRITE_FILENAME = "hud_scale.txt";
   private static final String SCALE_READ_DIRECTORY = "britva";
   private static final String SCALE_READ_FILENAME = "hud_scale.txt";
   private static final float MAX_STORED_LOCAL_SCALE = 1.3F;
   private static final String LOCAL_SCALE_NUMBER_FORMAT = "%.2f";

   @Generated
   public float getGroupShadowStrength() {
      return this.groupShadowStrength;
   }

   private void renderDragGroup(sg.HudEditor.DragGroup group, int[] renderIndex) {
      group.syncTargetPositions();
      group.topWidget.getDragState().updateMotion();
      group.bottomWidget.getDragState().updateMotion();
      if (group.shouldSnapCompanion()) {
         group.snapCompanionToRenderedAnchor();
      }

      GuiTransform.pushTransform(
         group.getRenderCenterX(), group.getRenderCenterY(), group.getRenderScale(), this.backendPassActive ? 0.0F : group.getRenderTilt()
      );
      float interactionProgress = group.updateOutlineOpacity();
      float hoverProgress = this.backendPassActive
         ? Math.max(0.0F, group.hoverAnimation.update(this.hoveredDraggable != null && group.contains(this.hoveredDraggable) ? 1.0F : 0.0F))
         : 0.0F;
      if (this.backendPassActive) {
         this.groupShadowStrength = Math.max(group.draggedWidget != null ? interactionProgress : 0.0F, GROUP_HOVER_SHADOW_WEIGHT * hoverProgress);
      } else {
         this.drawGroupInteractionGlow(group, interactionProgress);
      }

      this.renderDraggableModule(group.topWidget, 1.0F, 0.0F, false, false, (int)(renderIndex[0]++));
      if (group.shouldSnapCompanion()) {
         group.snapCompanionToRenderedAnchor();
      } else {
         group.syncTargetPositions();
      }

      this.renderDraggableModule(group.bottomWidget, 1.0F, 0.0F, false, false, (int)(renderIndex[0]++));
      this.groupShadowStrength = 0.0F;
      if (this.backendPassActive) {
         this.drawBackendGroupContour(group, interactionProgress, hoverProgress);
      } else {
         this.drawGroupInteractionOutline(group, interactionProgress);
      }

      GuiTransform.pop();
   }

   private float scoreRelocationCandidate(
      sg.HudEditor.Box originalBounds, List<sg.HudEditor.Block> blocks, sg.HudEditor.Pos candidate
   ) {
      sg.HudEditor.Box candidateBounds = new sg.HudEditor.Box(
         candidate.x(), candidate.y(), originalBounds.w(), originalBounds.h()
      );
      float score = this.getManhattanBoundsDistance(originalBounds, candidateBounds) * RELOCATION_DISTANCE_WEIGHT;

      for (sg.HudEditor.Block block : blocks) {
         if (!block.active()) {
            score += this.getPaddedOverlapArea(candidateBounds, this.getBlockBounds(block)) * RELOCATION_OVERLAP_WEIGHT;
         }
      }

      return score;
   }

   private void addAdjacentRelocationCandidates(List<sg.HudEditor.Pos> candidates, sg.HudEditor.Box movingBounds, sg.HudEditor.Box obstacleBounds) {
      float gap = 2.0F;
      candidates.add(
         this.clampRelocationCandidate(obstacleBounds.x() - movingBounds.w() - gap, movingBounds.y(), movingBounds)
      );
      candidates.add(
         this.clampRelocationCandidate(obstacleBounds.x() + obstacleBounds.w() + gap, movingBounds.y(), movingBounds)
      );
      candidates.add(
         this.clampRelocationCandidate(movingBounds.x(), obstacleBounds.y() - movingBounds.h() - gap, movingBounds)
      );
      candidates.add(
         this.clampRelocationCandidate(movingBounds.x(), obstacleBounds.y() + obstacleBounds.h() + gap, movingBounds)
      );
   }

   private boolean isShiftDown() {
      return GLFW.glfwGetKey(mc.getWindow().getWindow(), 340) == 1;
   }

   private sg.HudDraggable findDraggableByName(String name) {
      return this.draggables
         .stream()
         .filter(
            candidate -> candidate instanceof HudElementModule matchingModule
               && matchingModule.getName().equals(name)
         )
         .findFirst()
         .orElse(null);
   }

   private void resetDragStateToDefault(sg.HudDragState dragState) {
      boolean hasHud = sg.HudRenderCoordinator.hasHud();
      float xScale = hasHud ? this.getViewportExtent(true) / DEFAULT_LAYOUT_REFERENCE_WIDTH : 1.0F;
      float yScale = hasHud ? this.getViewportExtent(false) / DEFAULT_LAYOUT_REFERENCE_HEIGHT : 1.0F;
      dragState.setTargetWhenIdle(
         dragState.getDefaultX() * xScale, dragState.getDefaultY() * yScale
      );
   }

   private sg.HudEditor.Box getRelocateButtonBounds(float reveal) {
      if (sg.HudRenderCoordinator.canRenderHud()) {
         float screenScale = sg.HudRenderCoordinator.screenScale();
         float buttonWidth = sg.HudEditorOverlayRenderer.restoreButtonWidth(sg.HudRenderCoordinator.BACKEND) * screenScale;
         float buttonHeight = RELOCATE_BACKEND_HEIGHT * screenScale;
         return new sg.HudEditor.Box(
            this.getViewportExtent(true) / 2.0F - buttonWidth / 2.0F,
            (RELOCATE_BACKEND_TOP - (1.0F - reveal) * RELOCATE_BACKEND_SLIDE) * screenScale,
            buttonWidth,
            buttonHeight
         );
      } else {
         float immediateWidth = RELOCATE_IMMEDIATE_WIDTH;
         float immediateHeight = RELOCATE_IMMEDIATE_HEIGHT;
         float immediateY = -(1.0F - reveal) * RELOCATE_IMMEDIATE_SLIDE - RELOCATE_IMMEDIATE_TOP_OFFSET;
         return new sg.HudEditor.Box(
            this.getViewportExtent(true) / 2.0F - immediateWidth / 2.0F, immediateY, immediateWidth, immediateHeight
         );
      }
   }

   @Generated
   public boolean wasChatOpen() {
      return this.chatWasOpen;
   }

   @Generated
   public sg.HudEditorOverlayRenderer.Reset getResetControl() {
      return this.reset;
   }

   @Generated
   public boolean isInteractionEnabled() {
      return this.interactionEnabled;
   }

   public void registerDraggable(sg.HudDraggable item) {
      if (!this.draggables.contains(item)) {
         if (item instanceof HudElementModule module) {
            sg.HudLayoutStore.Position savedPosition = sg.HudLayoutStore.getInstance().getPosition(module.getName());
            if (savedPosition != null) {
               module.applyLayout(savedPosition);
            }
         }

         this.draggables.add(item);
         this.restoreStoredGroups();
         if (!this.subscribedToEvents) {
            BritvaClient client = BritvaClient.getInstance();
            if (client != null && client.getEventBus() != null) {
               client.getEventBus().register(this);
               this.subscribedToEvents = true;
            }
         }
      }
   }

   public void reloadLayout() {
      sg.HudLayoutStore.getInstance().load();
      this.draggables
         .stream()
         .filter(candidate -> candidate instanceof HudElementModule)
         .map(candidate -> (HudElementModule)candidate)
         .forEach(module -> {
            sg.HudLayoutStore.Position savedPosition = sg.HudLayoutStore.getInstance().getPosition(module.getName());
            if (savedPosition != null) {
               module.applyLayout(savedPosition);
            }
         });
      this.restoreStoredGroups();
   }

   private void drawContextMenu(sg.GuiGraphicsUiRenderBackend backend) {
      backend.flush();
      float pointerX = (float)(mc.mouseHandler.xpos() / CONTEXT_MENU_MOUSE_X_DIVISOR);
      float pointerY = (float)(mc.mouseHandler.ypos() / CONTEXT_MENU_MOUSE_Y_DIVISOR);
      if (this.contextMenuModule != null && this.contextMenuModule.anchorsSettingsToBounds()) {
         sg.HudDragState contextDragState = this.contextMenuModule.getDragState();
         this.contextMenu
            .repositionBeside(
               new float[]{
                  contextDragState.getRenderX(),
                  contextDragState.getRenderY(),
                  contextDragState.getRenderX() + contextDragState.getWidth(),
                  contextDragState.getRenderY() + contextDragState.getHeight()
               },
               this.getViewportExtent(true),
               this.getViewportExtent(false)
            );
      }

      this.contextMenu.render(backend, pointerX, pointerY);
      backend.flush();
   }

   private void drawItemInteractionOutline(sg.HudDragState dragState, float interactionProgress) {
      if (!(interactionProgress <= ITEM_OUTLINE_VISIBILITY_EPSILON)) {
         float expansion = ITEM_OUTLINE_EXPANSION * interactionProgress;
         sg.ShaderGuiDrawing.DashOutline.draw(
            dragState.getRenderX() - expansion,
            dragState.getRenderY() - expansion,
            dragState.getWidth() + expansion * 2.0F,
            dragState.getHeight() + expansion * 2.0F,
            ITEM_OUTLINE_RADIUS,
            ColorUtils.argb(255, 255, 255, Math.round(ITEM_OUTLINE_ALPHA * interactionProgress)),
            ITEM_OUTLINE_STROKE_WIDTH,
            1.0F
         );
      }
   }

   private boolean shouldBeginSelectedDrag(sg.HudDraggable candidate, sg.HudDraggable pressedItem) {
      if (this.findDragGroup(candidate) != null) {
         return false;
      }

      for (sg.HudEditor.DragGroup selectedGroup : this.dragGroups) {
         if (selectedGroup.selected && selectedGroup.contains(candidate)) {
            return true;
         }
      }

      return candidate == pressedItem || candidate.getDragState().isGroupDragging();
   }

   private float getPaddedOverlapArea(sg.HudEditor.Box firstBounds, sg.HudEditor.Box secondBounds) {
      float gap = 2.0F;
      float overlapWidth = Math.min(
            firstBounds.x() + firstBounds.w(), secondBounds.x() + secondBounds.w()
         )
         - Math.max(firstBounds.x(), secondBounds.x())
         + gap;
      float overlapHeight = Math.min(
            firstBounds.y() + firstBounds.h(), secondBounds.y() + secondBounds.h()
         )
         - Math.max(firstBounds.y(), secondBounds.y())
         + gap;
      return !(overlapWidth <= 0.0F) && !(overlapHeight <= 0.0F) ? overlapWidth * overlapHeight : 0.0F;
   }

   private sg.HudEditor.Axis findNearestGridSnap(
      sg.HudEditor.Axis best, float position, float size, boolean horizontal
   ) {
      float margin = GRID_EDGE_MARGIN;
      float viewportExtent = this.getViewportExtent(horizontal);
      float usableExtent = Math.max(1.0F, viewportExtent - margin * 2.0F);

      for (int gridIndex = 0; gridIndex <= 4; gridIndex++) {
         float guidePosition = margin + usableExtent * gridIndex / GRID_INTERVAL_COUNT;
         best = this.considerEdgeAndCenterSnaps(best, position, size, guidePosition);
      }

      return best;
   }

   @Generated
   public float getMouseX() {
      return this.mouseX;
   }

   @Generated
   public Map<HudElementModule, sg.SpringFloatAnimation> getAddableModuleHoverAnimations() {
      return this.addableModuleHoverAnimations;
   }

   private void renderModuleBackend(HudElementModule module, float scale, boolean interactive, float reveal) {
      sg.HudDragState dragState = module.getDragState();
      sg.GuiGraphicsUiRenderBackend backend = sg.HudRenderCoordinator.BACKEND;
      float renderX = dragState.getRenderX();
      float renderY = dragState.getRenderY();
      float width = dragState.getWidth();
      float height = dragState.getHeight();
      float moduleScale = sg.HudRenderCoordinator.screenScale() * module.getAnimatedScale();
      float windowPadding = 2.0F * moduleScale;
      backend.beginWindow(
         renderX - windowPadding,
         renderY - windowPadding,
         width + windowPadding * 2.0F,
         height + windowPadding * 2.0F
      );
      float interactionProgress = interactive && module.isActiveForPrimarySession()
         ? dragState.getInteractionProgress()
         : 0.0F;
      float hoverProgress = interactive ? dragState.getHoverProgress() : 0.0F;
      int revealToken = sg.UiRevealTransform.begin(
         backend,
         renderX,
         renderY,
         width,
         height,
         reveal,
         scale,
         module.wasVisible()
      );

      try {
         int resizeVersion = dragState.getResizeVersion();
         backend.pushScale(renderX, renderY, moduleScale);
         backend.setGlowMultiplier(module.getGlowMultiplier());
         backend.setShadowStrength(
            Math.max(Math.max(interactive ? dragState.getDragSpringProgress() : 0.0F, this.groupShadowStrength), MODULE_HOVER_SHADOW_WEIGHT * hoverProgress)
         );

         try {
            module.render(backend);
         } finally {
            backend.setShadowStrength(0.0F);
            backend.setGlowMultiplier(1.0F);
            backend.popTransform();
         }

         if (moduleScale != 1.0F && dragState.getResizeVersion() != resizeVersion) {
            dragState.resize(
               dragState.getWidth() * moduleScale,
               dragState.getHeight() * moduleScale
            );
         }

         float outlineStrength = Math.max(interactionProgress, MODULE_HOVER_OUTLINE_WEIGHT * hoverProgress);
         if (interactive && outlineStrength > MODULE_CONTOUR_VISIBILITY_EPSILON) {
            sg.UiContourGeometry contour = this.outlineContours
               .computeIfAbsent(module, contourKey -> new sg.UiContourGeometry());
            contour.resetShapes(dragState.getRenderX(), dragState.getRenderY());
            module.appendOutlineContour(
               contour,
               dragState.getRenderX(),
               dragState.getRenderY(),
               dragState.getWidth(),
               dragState.getHeight(),
               moduleScale
            );
            if (contour.updateContours(sg.HudEditorOverlayRenderer.SELECTION_CONTOUR_PARAMETERS.offset() * sg.HudRenderCoordinator.screenScale())) {
               sg.HudEditorOverlayRenderer.drawSelectionContour(
                  backend, contour, sg.HudRenderCoordinator.screenScale(), outlineStrength, interactionProgress
               );
            }
         }
      } finally {
         sg.UiRevealTransform.end(backend, revealToken);
         module.restoreLayoutIfNeeded();
      }
   }

   private boolean isAddableModuleWithBounds(sg.HudDraggable item) {
      if (item instanceof HudElementModule module && module.canAddToHud()) {
         sg.HudDragState dragState = module.getDragState();
         return dragState.getWidth() > MIN_ADDABLE_WIDTH && dragState.getHeight() > MIN_ADDABLE_HEIGHT;
      } else {
         return false;
      }
   }

   private void renderContextMenuOverlay() {
      if (this.isContextMenuAnimating()) {
         if (sg.HudRenderCoordinator.beginOverlayPass(this.graphics)) {
            GuiTransform.push();

            try {
               this.drawContextMenu(sg.HudRenderCoordinator.BACKEND);
            } finally {
               GuiTransform.pop();
               sg.HudRenderCoordinator.endPass();
            }
         }
      }
   }

   private void drawItemInteractionGlow(HudElementModule module, sg.HudDragState dragState, float interactionProgress) {
      if (!(interactionProgress <= ITEM_GLOW_VISIBILITY_EPSILON)) {
         float pulse = ITEM_GLOW_BASE_PULSE + ITEM_GLOW_INTERACTION_PULSE * interactionProgress;
         this.drawInteractionGlow(
            dragState.getRenderX() - ITEM_GLOW_X_EXPANSION * interactionProgress,
            dragState.getRenderY() - ITEM_GLOW_Y_EXPANSION * interactionProgress,
            dragState.getWidth() + ITEM_GLOW_WIDTH_EXPANSION * interactionProgress,
            dragState.getHeight() + ITEM_GLOW_HEIGHT_EXPANSION * interactionProgress,
            ITEM_GLOW_RADIUS,
            interactionProgress,
            pulse
         );
      }
   }

   private boolean hasDraggingItem() {
      return this.draggables.stream().anyMatch(candidate -> candidate.getDragState().isDragging());
   }

   private void appendDraggableContour(sg.UiContourGeometry contour, sg.HudDraggable item) {
      sg.HudDragState dragState = item.getDragState();
      if (item instanceof HudElementModule module) {
         module.appendOutlineContour(
            contour,
            dragState.getRenderX(),
            dragState.getRenderY(),
            dragState.getWidth(),
            dragState.getHeight(),
            sg.HudRenderCoordinator.screenScale() * module.getAnimatedScale()
         );
      } else {
         contour.addRoundedRectangle(
            dragState.getRenderX(),
            dragState.getRenderY(),
            dragState.getRenderX() + dragState.getWidth(),
            dragState.getRenderY() + dragState.getHeight(),
            GENERIC_ITEM_CONTOUR_RADIUS * sg.HudRenderCoordinator.screenScale()
         );
      }
   }

   private boolean isVisibleGroupOutsideViewport(sg.HudEditor.DragGroup group) {
      if (!this.isVisibleHudModule(group.topWidget) && !this.isVisibleHudModule(group.bottomWidget)) {
         return false;
      }

      sg.HudEditor.Box bounds = group.getTargetBounds();
      return bounds.x() < 0.0F
         || bounds.y() < 0.0F
         || bounds.x() + bounds.w() > this.getViewportExtent(true)
         || bounds.y() + bounds.h() > this.getViewportExtent(false);
   }

   private boolean moveBlockToCandidate(sg.HudEditor.Block block, sg.HudEditor.Pos candidate) {
      sg.HudEditor.Box previousBounds = this.getBlockBounds(block);
      if (block.group() != null) {
         this.moveGroupToCandidate(block.group(), candidate);
      } else {
         sg.HudDragState dragState = block.item().getDragState();
         dragState.setTargetPosition(candidate.x(), candidate.y());
      }

      sg.HudEditor.Box updatedBounds = this.getBlockBounds(block);
      float movementEpsilon = RELOCATION_MOVEMENT_EPSILON;
      return Math.abs(updatedBounds.x() - previousBounds.x()) > movementEpsilon
         || Math.abs(updatedBounds.y() - previousBounds.y()) > movementEpsilon;
   }

   private boolean clickRelocateButton(float pointerX, float pointerY) {
      if (!this.isPointerOverRelocateButton(pointerX, pointerY)) {
         return false;
      }

      this.relocateOffscreenElements();
      return true;
   }

   private void clampGroupTargetToViewport(sg.HudEditor.DragGroup group) {
      sg.HudEditor.Box bounds = group.getTargetBounds();
      float clampedX = this.clampAxisPosition(bounds.x(), bounds.w(), true);
      float clampedY = this.clampAxisPosition(bounds.y(), bounds.h(), false);
      group.offsetAnchorPosition(clampedX - bounds.x(), clampedY - bounds.y());
   }

   private void drawCenteredHelpText(String text, float centerX, float y, int alpha) {
      Fonts.SUS_MEDIUM
         .get(HELP_DRAW_FONT_SIZE)
         .drawStringVerticallyCentered(
            text,
            centerX - Fonts.SUS_MEDIUM.get(HELP_MEASURE_FONT_SIZE).stringWidth(text) / 2.0F,
            y,
            ColorUtils.argb(255, 255, 255, alpha)
         );
   }

   private void moveGroupToCandidate(sg.HudEditor.DragGroup group, sg.HudEditor.Pos candidate) {
      sg.HudEditor.Box bounds = group.getTargetBounds();
      float clampedX = this.clampAxisPosition(candidate.x(), bounds.w(), true);
      float clampedY = this.clampAxisPosition(candidate.y(), bounds.h(), false);
      group.offsetAnchorPosition(clampedX - bounds.x(), clampedY - bounds.y());
   }

   public boolean hasInteractingItem() {
      for (sg.HudDraggable item : this.draggables) {
         if (item.getDragState().isInteracting()) {
            return true;
         }
      }

      return false;
   }

   private HudElementModule findAddableModuleAt(float pointerX, float pointerY) {
      if (sg.HudRenderCoordinator.canRenderHud() && this.isChatOpen()) {
         for (int itemIndex = this.draggables.size() - 1; itemIndex >= 0; itemIndex--) {
            sg.HudDraggable candidate = this.draggables.get(itemIndex);
            if (this.isAddableModuleWithBounds(candidate)
               && candidate.getDragState().contains(pointerX, pointerY)) {
               return (HudElementModule)candidate;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   @Generated
   public sg.HudDraggable getHoveredDraggable() {
      return this.hoveredDraggable;
   }

   private sg.HudEditor.Axis considerAxisSnap(
      sg.HudEditor.Axis best,
      float originalPosition,
      float snappedPosition,
      float itemAnchor,
      float guidePosition
   ) {
      float distance = Math.abs(itemAnchor - guidePosition);
      return distance >= best.dist()
         ? best
         : new sg.HudEditor.Axis(snappedPosition, guidePosition, true, distance);
   }

   @Subscribe
   public void onMouseScroll(MouseScrollEvent event) {
      if (this.isChatOpen()) {
         float pointerX = (float)(mc.mouseHandler.xpos() / SCROLL_MOUSE_X_DIVISOR);
         float pointerY = (float)(mc.mouseHandler.ypos() / SCROLL_MOUSE_Y_DIVISOR);
         if (this.contextMenu.isInteractive()
            && this.contextMenu.mouseScrolled(pointerX, pointerY, event.getScrollAmount())) {
            event.setCancelled(true);
         } else if (this.canEditAtMouse()) {
            if (this.isControlDown()) {
               double scrollAmount = event.getScrollAmount();
               if (scrollAmount != 0.0) {
                  if (this.findDraggableAt(pointerX, pointerY) instanceof HudElementModule) {
                     if (sg.HudRenderCoordinator.hasHud()) {
                        HUD hud = HUD.INSTANCE.get();
                        hud.hudScale
                           .setValue(
                              hud.hudScale.getValue()
                                 + (scrollAmount > 0.0 ? hud.hudScale.getStep() : -hud.hudScale.getStep())
                           );
                        this.hudScaleChanged = true;
                        this.scaleTooltip.show();
                     } else {
                        float previousScale = this.localHudScale;
                        this.localHudScale = Math.max(1.0F, Math.min(MAX_SCROLL_LOCAL_SCALE, this.localHudScale + (scrollAmount > 0.0 ? LOCAL_SCALE_SCROLL_INCREASE : LOCAL_SCALE_SCROLL_DECREASE)));
                        if (this.localHudScale != previousScale) {
                           this.saveLocalHudScale();
                        }
                     }

                     event.setCancelled(true);
                  }
               }
            }
         }
      }
   }

   private void drawGroupInteractionOutline(sg.HudEditor.DragGroup group, float interactionProgress) {
      if (!(interactionProgress <= GROUP_OUTLINE_VISIBILITY_EPSILON)) {
         float expansion = GROUP_OUTLINE_EXPANSION * interactionProgress;
         sg.ShaderGuiDrawing.DashOutline.draw(
            group.getRenderX() - expansion,
            group.getRenderY() - expansion,
            group.getRenderWidth() + expansion * 2.0F,
            group.getRenderHeight() + expansion * 2.0F,
            GROUP_OUTLINE_RADIUS,
            ColorUtils.argb(255, 255, 255, Math.round(GROUP_OUTLINE_ALPHA * interactionProgress)),
            GROUP_OUTLINE_STROKE_WIDTH,
            1.0F
         );
      }
   }

   @Generated
   public boolean wasDeleteKeyDown() {
      return this.deleteKeyWasDown;
   }

   @Generated
   public Animation getSnapGridReveal() {
      return this.snapGridReveal;
   }

   @Generated
   public boolean isSubscribedToEvents() {
      return this.subscribedToEvents;
   }

   private sg.HudEditor.Axis considerEdgeAndCenterSnaps(
      sg.HudEditor.Axis best, float position, float size, float guidePosition
   ) {
      best = this.considerAxisSnap(best, position, guidePosition, position, guidePosition);
      best = this.considerAxisSnap(
         best,
         position,
         guidePosition - size / 2.0F,
         position + size / 2.0F,
         guidePosition
      );
      return this.considerAxisSnap(
         best,
         position,
         guidePosition - size,
         position + size,
         guidePosition
      );
   }

   private float clampAxisPosition(float position, float size, boolean horizontal) {
      float maxPosition = Math.max(0.0F, this.getViewportExtent(horizontal) - size);
      return Math.max(0.0F, Math.min(position, maxPosition));
   }

   @Generated
   public boolean isLocalScaleLoaded() {
      return this.localScaleLoaded;
   }

   private void drawBackendSnapGuides() {
      float gridReveal = this.snapGridReveal.getValue();
      sg.GuiGraphicsUiRenderBackend backend = sg.HudRenderCoordinator.BACKEND;
      if (gridReveal > SNAP_GUIDE_VISIBILITY_EPSILON) {
         backend.beginWindow(0.0F, 0.0F, this.getViewportExtent(true), this.getViewportExtent(false));
      }

      sg.HudEditorOverlayRenderer.drawGuides(
         backend,
         this.getViewportExtent(true),
         this.getViewportExtent(false),
         gridReveal,
         this.guides,
         this.snap.xHit(),
         this.snap.lineX(),
         this.snap.yHit(),
         this.snap.lineY(),
         this.getDraggingBounds()
      );
   }

   private boolean doPaddedBoundsOverlap(sg.HudEditor.Box firstBounds, sg.HudEditor.Box secondBounds) {
      float gap = 2.0F;
      return firstBounds.x() + firstBounds.w() + gap > secondBounds.x()
         && secondBounds.x() + secondBounds.w() + gap > firstBounds.x()
         && firstBounds.y() + firstBounds.h() + gap > secondBounds.y()
         && secondBounds.y() + secondBounds.h() + gap > firstBounds.y();
   }

   @Generated
   public sg.HudEditorOverlayRenderer.Guides getGuideRenderer() {
      return this.guides;
   }

   @Generated
   public Map<Object, Long> getDrawOrders() {
      return this.drawOrders;
   }

   @Generated
   public float getInitialGuiScale() {
      return this.initialGuiScale;
   }

   @Subscribe
   public void onMouseButton(MouseButtonEvent event) {
      if (this.canEditAtMouse()) {
         if (event.getAction() == 1) {
            if (event.getButton() == 2) {
               if (this.isControlDown()) {
                  float pointerX = (float)(mc.mouseHandler.xpos() / MIDDLE_CLICK_MOUSE_X_DIVISOR);
                  float pointerY = (float)(mc.mouseHandler.ypos() / MIDDLE_CLICK_MOUSE_Y_DIVISOR);
                  if (!this.contextMenu.isInteractive() || !this.contextMenu.contains(pointerX, pointerY)) {
                     if (this.findDraggableAt(pointerX, pointerY) instanceof HudElementModule) {
                        if (sg.HudRenderCoordinator.hasHud()) {
                           HUD.INSTANCE.get().hudScale.setValue(MIDDLE_CLICK_HUD_SCALE_RESET);
                           this.hudScaleChanged = true;
                           this.scaleTooltip.show();
                        } else {
                           this.localHudScale = 1.0F;
                           this.saveLocalHudScale();
                        }

                        event.setCancelled(true);
                     }
                  }
               }
            }
         }
      }
   }

   private boolean isContextMenuAnimating() {
      if (!this.isChatOpen()) {
         this.contextMenu.close();
      }

      return this.contextMenu.isOpen();
   }

   private void drawBackendResetControl(sg.GuiGraphicsUiRenderBackend backend, float panelBottom, float reveal, float screenScale) {
      float centerX = this.getViewportExtent(true) / 2.0F;
      float buttonY = panelBottom + RESET_BUTTON_TOP_GAP - (1.0F - reveal) * RESET_BUTTON_SLIDE_DISTANCE;
      float pointerX = (float)(mc.mouseHandler.xpos() / RESET_MOUSE_X_DIVISOR);
      float pointerY = (float)(mc.mouseHandler.ypos() / RESET_MOUSE_Y_DIVISOR);
      sg.HudEditor.Box buttonBounds = new sg.HudEditor.Box(
         centerX - this.reset.measureWidth(backend) / 2.0F * screenScale,
         buttonY * screenScale,
         this.reset.measureWidth(backend) * screenScale,
         RESET_BACKEND_HEIGHT * screenScale
      );
      boolean hovered = pointerX >= buttonBounds.x()
         && pointerX <= buttonBounds.x() + buttonBounds.w()
         && pointerY >= buttonBounds.y()
         && pointerY <= buttonBounds.y() + buttonBounds.h();
      this.reset.draw(backend, centerX, buttonY, reveal, hovered);
      this.resetButtonBounds = this.getResetControlBounds(centerX, buttonY, screenScale);
   }

   private Path getLocalScalePath() {
      return mc.gameDirectory.toPath().resolve(SCALE_WRITE_DIRECTORY).resolve(SCALE_WRITE_FILENAME);
   }

   public boolean onMousePressed(double screenMouseX, double screenMouseY, int button) {
      float pointerX = (float)(screenMouseX * window.getGuiScale() / PRESS_MOUSE_X_DIVISOR);
      float pointerY = (float)(screenMouseY * window.getGuiScale() / PRESS_MOUSE_Y_DIVISOR);
      if (this.contextMenu.isInteractive() && this.contextMenu.mouseClicked(pointerX, pointerY, button)) {
         this.reset.clearConfirmation();
         return true;
      }

      if (this.isPointerOverResetControl(pointerX, pointerY)) {
         if (button == 0 && this.controlsReveal.getValue() >= RESET_PRESS_REVEAL_THRESHOLD && this.reset.click()) {
            this.resetAllLayouts();
         }

         return true;
      } else {
         this.reset.clearConfirmation();
         if (button == 0 && this.clickRelocateButton(pointerX, pointerY)) {
            return false;
         }

         sg.HudDraggable pressedItem = this.findDraggableAt(pointerX, pointerY);
         if (button == 1) {
            if (pressedItem instanceof HudElementModule pressedModule && HUD.INSTANCE.get().isActiveForPrimarySession()) {
               this.clearGroupSelection();
               this.openModuleContextMenu(pressedModule, pointerX, pointerY);
               return true;
            } else {
               HudElementModule addableModule = pressedItem == null && HUD.INSTANCE.get().isActiveForPrimarySession()
                  ? this.findAddableModuleAt(pointerX, pointerY)
                  : null;
               if (addableModule != null) {
                  this.clearGroupSelection();
                  this.openModuleContextMenu(addableModule, pointerX, pointerY);
                  return true;
               } else {
                  return false;
               }
            }
         } else {
            if (button != 0) {
               return false;
            }

            if (pressedItem == null) {
               this.clearGroupSelection();
               return false;
            }

            if (this.isControlShiftDown()) {
               this.selectGroupPartner(pressedItem);
               return false;
            }

            if (this.isControlDown()) {
               this.selectItemOrGroup(pressedItem);
               return false;
            }

            sg.HudEditor.DragGroup pressedGroup = this.findDragGroup(pressedItem);
            if (pressedGroup != null) {
               if (!pressedItem.getDragState().isGroupDragging() && !pressedGroup.selected) {
                  this.clearGroupSelection();
               }

               this.dragGroups
                  .stream()
                  .filter(candidateGroup -> candidateGroup == pressedGroup || candidateGroup.selected)
                  .forEach(
                     draggedGroup -> {
                        draggedGroup.beginDrag(
                           draggedGroup == pressedGroup ? pressedItem : draggedGroup.topWidget,
                           pointerX,
                           pointerY
                        );
                        this.bringToFront(draggedGroup);
                     }
                  );
               this.draggables
                  .stream()
                  .filter(
                     candidateItem -> this.findDragGroup(candidateItem) == null
                        && candidateItem.getDragState().isGroupDragging()
                  )
                  .forEach(draggedItem -> {
                     draggedItem.getDragState().beginDrag(pointerX, pointerY);
                     this.bringToFront(draggedItem);
                  });
               this.bringToFront(pressedGroup);
               return false;
            } else {
               if (!pressedItem.getDragState().isGroupDragging()) {
                  this.clearGroupSelection();
               }

               this.dragGroups
                  .stream()
                  .filter(candidateGroup -> candidateGroup.selected)
                  .forEach(
                     selectedGroup -> selectedGroup.beginDrag(
                        selectedGroup.topWidget, pointerX, pointerY
                     )
                  );
               this.draggables
                  .stream()
                  .filter(candidateItem -> this.shouldBeginSelectedDrag(candidateItem, pressedItem))
                  .forEach(draggedItem -> {
                     draggedItem.getDragState().beginDrag(pointerX, pointerY);
                     this.bringToFront(draggedItem);
                  });
               this.bringToFront(pressedItem);
               return false;
            }
         }
      }
   }

   @Generated
   public sg.HudScaleTooltip getScaleTooltip() {
      return this.scaleTooltip;
   }

   private HudEditor() {
      this.controlsReveal = new Animation(Easing.CUBIC_OUT, CONTROLS_REVEAL_DURATION_MS);
      this.snapGridReveal = new Animation(Easing.CUBIC_OUT, SNAP_GRID_REVEAL_DURATION_MS);
      this.relocateButtonReveal = new Animation(Easing.CUBIC_OUT, RELOCATE_REVEAL_DURATION_MS);
      this.relocateButtonHover = new Animation(Easing.CUBIC_OUT, RELOCATE_HOVER_DURATION_MS);
      this.contextMenu = new sg.HudWidgetContextMenu();
      this.outlineContours = new IdentityHashMap<>();
      this.addableModuleHoverAnimations = new HashMap<>();
      this.scaleTooltip = new sg.HudScaleTooltip();
      this.reset = new sg.HudEditorOverlayRenderer.Reset();
      this.snap = new sg.HudEditor.Snap(0.0F, 0.0F, 0.0F, 0.0F, false, false);
      this.guides = new sg.HudEditorOverlayRenderer.Guides();
      this.subscribedToEvents = false;
      this.deleteKeyWasDown = false;
      this.chatWasOpen = false;
      this.initialGuiScale = (float)mc.getWindow().getGuiScale();
      this.localHudScale = 1.0F;
      this.localScaleLoaded = false;
      this.drawOrders = new IdentityHashMap<>();
      this.loadLocalHudScaleOnce();
   }

   private void renderDraggable(sg.HudDraggable item, int[] renderIndex) {
      sg.HudDragState dragState = item.getDragState();
      dragState.updateMotion();
      if (this.backendPassActive) {
         dragState.updateHoverProgress(item == this.hoveredDraggable);
      }

      this.renderDraggableModule(
         item,
         this.backendPassActive ? dragState.getSpringScale() : dragState.getAnimatedDragScale(),
         this.backendPassActive ? 0.0F : dragState.getTilt(),
         true,
         true,
         (int)(renderIndex[0]++)
      );
   }

   private void openModuleContextMenu(final HudElementModule module, float pointerX, float pointerY) {
      this.contextMenuModule = module;
      sg.HudDragState dragState = module.getDragState();
      float[] anchorBounds = module.anchorsSettingsToBounds()
         ? new float[]{
            dragState.getRenderX(),
            dragState.getRenderY(),
            dragState.getRenderX() + dragState.getWidth(),
            dragState.getRenderY() + dragState.getHeight()
         }
         : null;
      this.contextMenu.open(new sg.HudWidgetContextMenu.Target() {
         @Override
         public List<sg.HudWidgetContextMenu.Option> options() {
            return module.getSettingsOptions();
         }

         @Override
         public void hide() {
            module.removeFromHud();
         }

         @Override
         public String title() {
            return module.getSettingsTitle();
         }

         @Override
         public boolean canToggleVisibility() {
            return module.canRemoveFromHud();
         }

         @Override
         public void setScale(float scale) {
            sg.HudPreferencesStore.getInstance().setScale(module.getName(), scale);
         }

         @Override
         public boolean isHidden() {
            return module.canAddToHud();
         }

         @Override
         public void show() {
            module.addToHud();
         }

         @Override
         public void reset() {
            sg.HudPreferencesStore.getInstance().setScale(module.getName(), 1.0F);
            sg.HudPreferencesStore.getInstance().save();
            sg.HudEditor.this.resetDragStateToDefault(module.getDragState());
            sg.HudEditor.this.saveModuleLayout(module);
         }

         @Override
         public int icon() {
            return module.getIconCode();
         }

         @Override
         public float scale() {
            return module.getConfiguredScale();
         }
      }, pointerX, pointerY, this.getViewportExtent(true), this.getViewportExtent(false), sg.HudRenderCoordinator.screenScale(), anchorBounds);
   }

   public void onMouseDragged(double screenMouseX, double screenMouseY) {
      float pointerX = (float)(screenMouseX * window.getGuiScale() / DRAG_MOUSE_X_DIVISOR);
      float pointerY = (float)(screenMouseY * window.getGuiScale() / DRAG_MOUSE_Y_DIVISOR);
      if (this.contextMenu.isDragging()) {
         this.contextMenu.mouseDragged(pointerX, pointerY);
      } else {
         this.draggables
            .stream()
            .filter(candidateItem -> this.findDragGroup(candidateItem) == null)
            .forEach(draggedItem -> draggedItem.getDragState().updateDragPosition(pointerX, pointerY));
         this.dragGroups.forEach(draggedGroup -> draggedGroup.updateDragPosition(pointerX, pointerY));
         this.dragGroups.forEach(this::snapDraggingGroup);
         this.dragGroups.forEach(this::clampDraggingGroup);
         this.draggables.forEach(this::snapDraggingItem);
         this.resolveDraggingOverlaps();
      }
   }

   private void selectGroupPartner(sg.HudDraggable item) {
      if (this.findDragGroup(item) == null) {
         if (this.pendingGroupPartner == null) {
            this.clearGroupSelection();
            this.pendingGroupPartner = item;
            item.getDragState().setGroupDragging(true);
         } else if (this.pendingGroupPartner != item) {
            this.createDragGroup(this.pendingGroupPartner, item);
            this.pendingGroupPartner = null;
         }
      }
   }

   private void saveDraggableLayout(sg.HudDraggable item) {
      if (item instanceof HudElementModule module) {
         this.saveModuleLayout(module);
      }
   }

   @Subscribe
   public void onHudElementsRender(RenderEvent.HudRenderEvent.HudElementsRenderEvent event) {
      if (this.isChatOpen() == event.isChatOpen()) {
         this.renderHudElements(event.getGraphics());
      }
   }

   private static float getScaledCornerRadius(HudElementModule module, float scale, float width, float height) {
      return Math.min(module.getCornerRadius(), Math.min(width, height) / scale / 2.0F)
         * scale;
   }

   private float[] getDraggingBounds() {
      for (sg.HudEditor.DragGroup group : this.dragGroups) {
         if (group.draggedWidget != null) {
            sg.HudEditor.Box bounds = group.getTargetBounds();
            return new float[]{bounds.x(), bounds.y(), bounds.w(), bounds.h()};
         }
      }

      for (sg.HudDraggable item : this.draggables) {
         sg.HudDragState dragState = item.getDragState();
         if (dragState.isDragging() && this.findDragGroup(item) == null) {
            return new float[]{
               dragState.getRenderX(),
               dragState.getRenderY(),
               dragState.getWidth(),
               dragState.getHeight()
            };
         }
      }

      return null;
   }

   @Generated
   public Animation getControlsReveal() {
      return this.controlsReveal;
   }

   @Generated
   public sg.HudEditor.Box getResetButtonBounds() {
      return this.resetButtonBounds;
   }

   private void relocateOffscreenElements() {
      this.dragGroups.stream().filter(this::isVisibleGroupOutsideViewport).forEach(this::clampGroupTargetToViewport);
      this.draggables
         .stream()
         .filter(this::isVisibleHudModule)
         .filter(candidateItem -> this.findDragGroup(candidateItem) == null)
         .filter(this::isItemTargetOutsideViewport)
         .forEach(
            offscreenItem -> {
               sg.HudDragState dragState = offscreenItem.getDragState();
               dragState.setTargetWhenIdle(
                  this.clampAxisPosition(dragState.getTargetX(), dragState.getWidth(), true),
                  this.clampAxisPosition(dragState.getTargetY(), dragState.getHeight(), false)
               );
               this.saveDraggableLayout(offscreenItem);
            }
         );
      this.saveUngroupedLayouts();
      this.updateStoredGroups();
   }

   public boolean isPointerOverEditorControl(float pointerX, float pointerY) {
      return this.contextMenu.contains(pointerX, pointerY)
         || this.isPointerOverResetControl(pointerX, pointerY)
         || this.isPointerOverRelocateButton(pointerX, pointerY);
   }

   @Generated
   public sg.HudDraggable getPendingGroupPartner() {
      return this.pendingGroupPartner;
   }

   private void snapDraggingGroup(sg.HudEditor.DragGroup group) {
      if (this.isShiftDown() && group.draggedWidget != null) {
         sg.HudEditor.Box bounds = group.getTargetBounds();
         sg.HudEditor.Axis xSnap = this.findGroupSnapAxis(group, bounds.x(), bounds.w(), true);
         sg.HudEditor.Axis ySnap = this.findGroupSnapAxis(
            group, bounds.y(), bounds.h(), false
         );
         this.snap = new sg.HudEditor.Snap(
            xSnap.pos(),
            ySnap.pos(),
            xSnap.line(),
            ySnap.line(),
            xSnap.hit(),
            ySnap.hit()
         );
         group.offsetDraggedPosition(
            xSnap.pos() - bounds.x(), ySnap.pos() - bounds.y()
         );
      }
   }

   private sg.HudEditor.DragGroup findDragGroup(sg.HudDraggable item) {
      for (sg.HudEditor.DragGroup candidateGroup : this.dragGroups) {
         if (candidateGroup.contains(item)) {
            return candidateGroup;
         }
      }

      return null;
   }

   private sg.HudEditor.Axis findItemSnapAxis(
      sg.HudDraggable item, float position, float size, boolean horizontal
   ) {
      return this.findSnapAxisExcludingGroup(item, position, size, horizontal, null);
   }

   @Generated
   public long getNextDrawOrder() {
      return this.nextDrawOrder;
   }

   private void updateChatLifecycle() {
      boolean chatOpen = this.isChatOpen();
      if (this.chatWasOpen && !chatOpen) {
         boolean hadInteraction = this.hasInteractingItem();
         this.clearGroupSelection();
         if (hadInteraction) {
            this.saveUngroupedLayouts();
            this.updateStoredGroups();
         }

         sg.HudPreferencesStore.getInstance().save();
         if (this.hudScaleChanged) {
            this.hudScaleChanged = false;
            ModuleConfigSerializer.getInstance().saveCurrent();
         }
      }

      this.chatWasOpen = chatOpen;
   }

   private void saveUngroupedLayouts() {
      this.draggables
         .stream()
         .filter(
            candidate -> this.findDragGroup(candidate) == null && candidate instanceof HudElementModule
         )
         .map(candidate -> (HudElementModule)candidate)
         .forEach(this::saveModuleLayout);
   }

   @Generated
   public HudElementModule getHoveredAddableModule() {
      return this.hoveredAddableModule;
   }

   private void bringToFront(Object entry) {
      this.drawOrders.put(entry, ++this.nextDrawOrder);
   }

   public static float readLocalHudScale() {
      try {
         Path scalePath = mc.gameDirectory.toPath().resolve(SCALE_READ_DIRECTORY).resolve(SCALE_READ_FILENAME);
         if (!Files.exists(scalePath)) {
            return 1.0F;
         }

         float storedScale = Float.parseFloat(Files.readString(scalePath).trim().replace(',', '.'));
         return Math.max(1.0F, Math.min(MAX_STORED_LOCAL_SCALE, storedScale));
      } catch (Exception readFailure) {
         return 1.0F;
      }
   }

   private void drawAddableModuleLabels() {
      float controlsProgress = this.controlsReveal.getValue();
      if (controlsProgress <= ADDABLE_LABEL_VISIBILITY_EPSILON) {
         this.addableModuleHoverAnimations.clear();
      } else {
         sg.GuiGraphicsUiRenderBackend backend = sg.HudRenderCoordinator.BACKEND;

         for (sg.HudDraggable item : this.draggables) {
            if (this.isAddableModuleWithBounds(item)) {
               HudElementModule module = (HudElementModule)item;
               sg.HudDragState dragState = module.getDragState();
               float moduleScale = sg.HudRenderCoordinator.screenScale() * module.getAnimatedScale();
               sg.SpringFloatAnimation hoverAnimation = this.addableModuleHoverAnimations
                  .computeIfAbsent(module, hoverKey -> new sg.SpringFloatAnimation(sg.SpringFloatAnimation.CRITICAL_180MS, 0.0F));
               float hoverProgress = Math.max(
                  0.0F, Math.min(1.0F, hoverAnimation.update(module == this.hoveredAddableModule ? 1.0F : 0.0F))
               );
               backend.pushScale(
                  dragState.getRenderX(), dragState.getRenderY(), moduleScale
               );
               sg.HudEditorOverlayRenderer.drawHiddenWidget(
                  backend,
                  dragState.getRenderX(),
                  dragState.getRenderY(),
                  dragState.getWidth() / moduleScale,
                  dragState.getHeight() / moduleScale,
                  module.getSettingsTitle(),
                  hoverProgress,
                  controlsProgress
               );
               backend.popTransform();
            }
         }
      }
   }

   private void loadLocalHudScaleOnce() {
      if (!this.localScaleLoaded) {
         this.localScaleLoaded = true;
         this.localHudScale = readLocalHudScale();
      }
   }

   private void drawBackendSnapGrid() {
      this.snapGridReveal.animateTo(this.isChatOpen() && this.isShiftDown() && this.hasDraggingItem() ? 1.0F : 0.0F);
      float gridReveal = this.snapGridReveal.getValue();
      if (!(gridReveal <= BACKEND_GRID_VISIBILITY_EPSILON)) {
         sg.GuiGraphicsUiRenderBackend backend = sg.HudRenderCoordinator.BACKEND;
         backend.beginWindow(0.0F, 0.0F, this.getViewportExtent(true), this.getViewportExtent(false));
         sg.HudEditorOverlayRenderer.drawSafeArea(backend, this.getViewportExtent(true), this.getViewportExtent(false), gridReveal);
      }
   }

   private void saveModuleLayout(HudElementModule module) {
      module.saveLayout();
   }

   private sg.HudEditor.Pos clampRelocationCandidate(float x, float y, sg.HudEditor.Box bounds) {
      return new sg.HudEditor.Pos(
         this.clampAxisPosition(x, bounds.w(), true), this.clampAxisPosition(y, bounds.h(), false)
      );
   }

   private boolean hasOffscreenElements() {
      return this.dragGroups.stream().anyMatch(this::isVisibleGroupOutsideViewport)
         || this.draggables.stream().filter(this::isVisibleHudModule).anyMatch(this::isItemTargetOutsideViewport);
   }

   private sg.HudEditor.Axis findGroupSnapAxis(
      sg.HudEditor.DragGroup group, float position, float size, boolean horizontal
   ) {
      return this.findSnapAxisExcludingGroup(null, position, size, horizontal, group);
   }

   private sg.HudEditor.Axis findSnapAxisExcludingGroup(
      sg.HudDraggable item,
      float position,
      float size,
      boolean horizontal,
      sg.HudEditor.DragGroup excludedGroup
   ) {
      float maxDistance = MAX_SNAP_DISTANCE;
      sg.HudEditor.Axis best = new sg.HudEditor.Axis(position, 0.0F, false, maxDistance);
      best = this.findNearestGridSnap(best, position, size, horizontal);

      for (sg.HudDraggable otherItem : this.draggables) {
         if (otherItem != item
            && this.isVisibleHudModule(otherItem)
            && (excludedGroup == null || !excludedGroup.contains(otherItem))) {
            sg.HudDragState otherDragState = otherItem.getDragState();
            float leadingEdge = horizontal
               ? otherDragState.getRenderX()
               : otherDragState.getRenderY();
            float trailingEdge = leadingEdge
               + (horizontal ? otherDragState.getWidth() : otherDragState.getHeight());
            float center = (leadingEdge + trailingEdge) / 2.0F;
            best = this.considerEdgeAndCenterSnaps(best, position, size, leadingEdge);
            best = this.considerEdgeAndCenterSnaps(best, position, size, center);
            best = this.considerEdgeAndCenterSnaps(best, position, size, trailingEdge);
         }
      }

      return best;
   }

   private List<Object> getRenderEntriesInOrder() {
      List<Object> entries = new ArrayList<>();
      List<sg.HudDraggable> groupedItems = new ArrayList<>();

      for (sg.HudEditor.DragGroup group : this.dragGroups) {
         if (this.isVisibleHudModule(group.topWidget)
            && this.isVisibleHudModule(group.bottomWidget)) {
            entries.add(group);
            groupedItems.add(group.topWidget);
            groupedItems.add(group.bottomWidget);
         }
      }

      for (sg.HudDraggable item : this.draggables) {
         if (!groupedItems.contains(item) && this.isVisibleHudModule(item)) {
            entries.add(item);
         }
      }

      entries.sort(Comparator.comparingLong(this::getDrawOrder));
      return entries;
   }

   @Subscribe
   public void onTopGuiRender(RenderEvent.HudRenderEvent.TopGuiRenderEvent event) {
      if (this.isChatOpen() == event.isChatOpen()) {
         this.graphics = event.getGraphics();
         if (sg.HudRenderCoordinator.canRenderHud()) {
            this.drawBackendEditorOverlay();
         } else {
            GuiTransform.push();
            if (HUD.INSTANCE.get().isActiveForPrimarySession()) {
               this.drawImmediateHelp();
            }

            this.drawImmediateRelocateButton();
            GuiTransform.pop();
            this.renderContextMenuOverlay();
         }
      }
   }

   private void resolveBlockOverlaps(sg.HudEditor.Block block, List<sg.HudEditor.Block> blocks) {
      int maxAttempts = Math.max(6, blocks.size() * 2);

      for (int attempt = 0; attempt < maxAttempts; attempt++) {
         List<sg.HudEditor.Block> overlappingBlocks = this.findInactiveOverlappingBlocks(block, blocks);
         if (overlappingBlocks.isEmpty()) {
            return;
         }

         sg.HudEditor.Pos candidate = this.findBestRelocationCandidate(block, blocks, overlappingBlocks);
         if (candidate == null || !this.moveBlockToCandidate(block, candidate)) {
            return;
         }
      }
   }

   @Generated
   public float getMouseY() {
      return this.mouseY;
   }

   private String getDraggableName(sg.HudDraggable item) {
      return item instanceof HudElementModule module ? module.getName() : null;
   }

   private void drawImmediateRelocateButton() {
      this.relocateButtonReveal.animateTo(this.isChatOpen() && this.hasOffscreenElements() ? 1.0F : 0.0F);
      float reveal = this.relocateButtonReveal.getValue();
      if (!(reveal <= RELOCATE_IMMEDIATE_VISIBILITY_EPSILON)) {
         sg.HudEditor.Box buttonBounds = this.getRelocateButtonBounds(reveal);
         float bodyRadius = RELOCATE_BODY_RADIUS;
         float smoothness = RELOCATE_SHAPE_SMOOTHNESS;
         float capHeight = RELOCATE_CAP_HEIGHT;
         float bodyInset = RELOCATE_BODY_INSET;
         int labelAlpha = Math.round(RELOCATE_LABEL_ALPHA * reveal);
         sg.ShaderGuiDrawing.SmoothShape.Part capShape = sg.ShaderGuiDrawing.SmoothShape.part(
            0.0F, 0.0F, buttonBounds.w(), capHeight, 0.0F, 0.0F, 0.0F, 0.0F, smoothness, 1.0F
         );
         sg.ShaderGuiDrawing.SmoothShape.Part bodyShape = sg.ShaderGuiDrawing.SmoothShape.part(
            bodyInset,
            capHeight - bodyRadius,
            buttonBounds.w() - bodyInset * 2.0F,
            buttonBounds.h() - capHeight + bodyRadius,
            bodyRadius,
            bodyRadius,
            bodyRadius,
            bodyRadius,
            smoothness,
            1.0F
         );
         sg.ShaderGuiDrawing.Shadow.draw(
            buttonBounds.x() + bodyInset,
            buttonBounds.y() + capHeight - bodyRadius,
            buttonBounds.w() - bodyInset * 2.0F,
            buttonBounds.h() - capHeight + bodyRadius,
            bodyRadius,
            ColorUtils.argb(0, 0, 0, Math.round(RELOCATE_SHADOW_ALPHA * reveal)),
            RELOCATE_SHADOW_SPREAD,
            RELOCATE_SHADOW_BLUR,
            RELOCATE_SHADOW_CUT,
            RELOCATE_SHADOW_POWER,
            RELOCATE_SHADOW_PULSE
         );
         sg.ShaderGuiDrawing.SmoothShape.draw(
            buttonBounds.x(),
            buttonBounds.y(),
            buttonBounds.w(),
            buttonBounds.h(),
            smoothness,
            ColorUtils.argb(12, 12, 12, Math.round(RELOCATE_FILL_ALPHA * reveal)),
            capShape,
            bodyShape
         );
         sg.ShaderGuiDrawing.SmoothShape.draw(
            buttonBounds.x(),
            buttonBounds.y(),
            buttonBounds.w(),
            buttonBounds.h(),
            smoothness,
            ColorUtils.argb(255, 255, 255, Math.round(RELOCATE_HIGHLIGHT_ALPHA * reveal)),
            capShape,
            bodyShape
         );
         String label = RELOCATE_LABEL_TEXT;
         Fonts.SUS_MEDIUM
            .get(RELOCATE_LABEL_FONT_SIZE)
            .drawStringCenteredBoth(
               label,
               buttonBounds.x() + buttonBounds.w() / 2.0F,
               buttonBounds.y() + capHeight + (buttonBounds.h() - capHeight) / 2.0F,
               ColorUtils.argb(255, 255, 255, labelAlpha)
            );
      }
   }

   private long getDrawOrder(Object entry) {
      Long order = this.drawOrders.get(entry);
      return order == null ? 0L : order;
   }

   private void drawBackendGroupContour(sg.HudEditor.DragGroup group, float interactionProgress, float hoverProgress) {
      float outlineStrength = Math.max(interactionProgress, GROUP_HOVER_OUTLINE_WEIGHT * hoverProgress);
      if (!(outlineStrength <= GROUP_CONTOUR_VISIBILITY_EPSILON)) {
         float screenScale = sg.HudRenderCoordinator.screenScale();
         sg.UiContourGeometry contour = group.outlineGeometry;
         sg.HudDragState topDragState = group.topWidget.getDragState();
         contour.resetShapes(topDragState.getRenderX(), topDragState.getRenderY());
         contour.setGroupUnionRadius(GROUP_UNION_RADIUS * screenScale);
         this.appendDraggableContour(contour, group.topWidget);
         contour.beginGroup(0.0F);
         this.appendDraggableContour(contour, group.bottomWidget);
         if (contour.updateContours(sg.HudEditorOverlayRenderer.SELECTION_CONTOUR_PARAMETERS.offset() * screenScale)) {
            sg.HudEditorOverlayRenderer.drawSelectionContour(sg.HudRenderCoordinator.BACKEND, contour, screenScale, outlineStrength, interactionProgress);
         }
      }
   }

   private sg.HudEditor.Box getResetControlBounds(float centerX, float y, float screenScale) {
      float buttonWidth = this.reset.width();
      return new sg.HudEditor.Box(
         centerX - buttonWidth / 2.0F * screenScale,
         y * screenScale,
         buttonWidth * screenScale,
         RESET_HITBOX_HEIGHT * screenScale
      );
   }

   private boolean isPointerOverRelocateButton(float pointerX, float pointerY) {
      if (this.isChatOpen() && this.hasOffscreenElements()) {
         sg.HudEditor.Box buttonBounds = this.getRelocateButtonBounds(1.0F);
         return pointerX >= buttonBounds.x()
            && pointerX <= buttonBounds.x() + buttonBounds.w()
            && pointerY >= buttonBounds.y()
            && pointerY <= buttonBounds.y() + buttonBounds.h();
      } else {
         return false;
      }
   }

   private void updateStoredGroups() {
      sg.HudLayoutStore.getInstance()
         .setGroups(
            this.dragGroups
               .stream()
               .filter(candidateGroup -> !candidateGroup.dissolving)
               .map(
                  group -> new sg.HudLayoutStore.HudGroup(
                     this.getDraggableName(group.topWidget),
                     this.getDraggableName(group.bottomWidget),
                     group.getTopTargetX(),
                     group.getTopTargetY()
                  )
               )
               .filter(savedGroup -> savedGroup.top != null && savedGroup.bottom != null)
               .toList()
         );
   }

   private void drawBackendEditorOverlay() {
      this.reset.setInteractionEnabled(this.isChatOpen());
      boolean hudActive = HUD.INSTANCE.get().isActiveForPrimarySession();
      if (hudActive) {
         this.controlsReveal.animateTo(this.isChatOpen() ? 1.0F : 0.0F);
      }

      this.relocateButtonReveal.animateTo(this.isChatOpen() && this.hasOffscreenElements() ? 1.0F : 0.0F);
      float controlsProgress = hudActive ? this.controlsReveal.getValue() : 0.0F;
      float relocateProgress = this.relocateButtonReveal.getValue();
      boolean menuAnimating = this.isContextMenuAnimating();
      boolean tooltipVisible = this.scaleTooltip.isVisible();
      if (!(controlsProgress <= CONTROLS_OVERLAY_VISIBILITY_EPSILON) || !(relocateProgress <= RELOCATE_OVERLAY_VISIBILITY_EPSILON) || menuAnimating || tooltipVisible) {
         if (sg.HudRenderCoordinator.beginOverlayPass(this.graphics)) {
            GuiTransform.push();

            try {
               sg.GuiGraphicsUiRenderBackend backend = sg.HudRenderCoordinator.BACKEND;
               float screenScale = sg.HudRenderCoordinator.screenScale();
               if (controlsProgress > CONTROLS_DRAW_EPSILON) {
                  backend.pushScale(this.getViewportExtent(true) / 2.0F, 0.0F, screenScale);
                  float panelBottom = sg.HudEditorOverlayRenderer.drawHelpPanel(backend, this.getViewportExtent(true), HELP_PANEL_HEIGHT, controlsProgress);
                  this.drawBackendResetControl(backend, panelBottom, controlsProgress, screenScale);
                  backend.popTransform();
               } else {
                  this.resetButtonBounds = null;
               }

               if (relocateProgress > RELOCATE_DRAW_EPSILON) {
                  sg.HudEditor.Box relocateBounds = this.getRelocateButtonBounds(relocateProgress);
                  float relocateMouseX = (float)(mc.mouseHandler.xpos() / RELOCATE_MOUSE_X_DIVISOR);
                  float relocateMouseY = (float)(mc.mouseHandler.ypos() / RELOCATE_MOUSE_Y_DIVISOR);
                  boolean relocateHovered = relocateMouseX >= relocateBounds.x()
                     && relocateMouseX <= relocateBounds.x() + relocateBounds.w()
                     && relocateMouseY >= relocateBounds.y()
                     && relocateMouseY <= relocateBounds.y() + relocateBounds.h();
                  this.relocateButtonHover.animateTo(relocateHovered ? 1.0F : 0.0F);
                  backend.pushScale(relocateBounds.x(), relocateBounds.y(), screenScale);
                  sg.HudEditorOverlayRenderer.drawRestoreButton(
                     backend,
                     relocateBounds.x(),
                     relocateBounds.y(),
                     relocateBounds.w() / screenScale,
                     relocateProgress,
                     this.relocateButtonHover.getValue()
                  );
                  backend.popTransform();
               }

               if (tooltipVisible) {
                  float tooltipMouseX = (float)(mc.mouseHandler.xpos() / TOOLTIP_MOUSE_X_DIVISOR);
                  float tooltipMouseY = (float)(mc.mouseHandler.ypos() / TOOLTIP_MOUSE_Y_DIVISOR);
                  this.scaleTooltip
                     .draw(
                        backend,
                        tooltipMouseX,
                        tooltipMouseY,
                        screenScale,
                        Math.round(HUD.INSTANCE.get().hudScale.getValue()),
                        this.getViewportExtent(true),
                        this.getViewportExtent(false)
                     );
               }

               if (menuAnimating) {
                  this.drawContextMenu(backend);
               }
            } finally {
               GuiTransform.pop();
               sg.HudRenderCoordinator.endPass();
            }
         }
      }
   }

   @Generated
   public List<sg.HudEditor.DragGroup> getDragGroups() {
      return this.dragGroups;
   }

   private void clampDraggingGroup(sg.HudEditor.DragGroup group) {
      if (group.draggedWidget != null) {
         sg.HudEditor.Box bounds = group.getTargetBounds();
         float clampedX = this.clampAxisPosition(bounds.x(), bounds.w(), true);
         float clampedY = this.clampAxisPosition(bounds.y(), bounds.h(), false);
         group.offsetDraggedPosition(clampedX - bounds.x(), clampedY - bounds.y());
      }
   }

   private sg.HudEditor.Box getBlockBounds(sg.HudEditor.Block block) {
      if (block.group() != null) {
         return block.group().getTargetBounds();
      }

      sg.HudDragState dragState = block.item().getDragState();
      return new sg.HudEditor.Box(
         dragState.getTargetX(),
         dragState.getTargetY(),
         dragState.getWidth(),
         dragState.getHeight()
      );
   }

   public void unregisterDraggable(sg.HudDraggable item) {
      this.draggables.remove(item);
      this.dragGroups.removeIf(containingGroup -> containingGroup.contains(item));
      this.updateStoredGroups();
      if (this.draggables.isEmpty() && this.subscribedToEvents) {
         BritvaClient client = BritvaClient.getInstance();
         if (client != null && client.getEventBus() != null) {
            client.getEventBus().unregister(this);
            this.subscribedToEvents = false;
         }
      }
   }

   public void updateDraggableMotion() {
      this.draggables.forEach(item -> item.getDragState().updateMotion());
   }

   private void drawGroupInteractionGlow(sg.HudEditor.DragGroup group, float interactionProgress) {
      if (!(interactionProgress <= GROUP_GLOW_VISIBILITY_EPSILON)) {
         float pulse = GROUP_GLOW_BASE_PULSE + GROUP_GLOW_INTERACTION_PULSE * interactionProgress;
         this.drawInteractionGlow(
            group.getRenderX() - GROUP_GLOW_X_EXPANSION * interactionProgress,
            group.getRenderY() - GROUP_GLOW_Y_EXPANSION * interactionProgress,
            group.getRenderWidth() + GROUP_GLOW_WIDTH_EXPANSION * interactionProgress,
            group.getRenderHeight() + GROUP_GLOW_HEIGHT_EXPANSION * interactionProgress,
            GROUP_GLOW_RADIUS,
            interactionProgress,
            pulse
         );
      }
   }

   private float getFadeScale(float reveal) {
      float expansion = FADE_SCALE_EXPANSION;
      return 1.0F + (1.0F - reveal) * expansion;
   }

   private float getManhattanBoundsDistance(sg.HudEditor.Box firstBounds, sg.HudEditor.Box secondBounds) {
      return Math.abs(firstBounds.x() - secondBounds.x()) + Math.abs(firstBounds.y() - secondBounds.y());
   }

   @Generated
   public sg.HudWidgetContextMenu getContextMenu() {
      return this.contextMenu;
   }

   @Generated
   public Animation getRelocateButtonReveal() {
      return this.relocateButtonReveal;
   }

   private boolean isControlDown() {
      return GLFW.glfwGetKey(mc.getWindow().getWindow(), 341) == 1;
   }

   public boolean isPointerOverDraggable(double rawMouseX, double rawMouseY) {
      return this.findDraggableAt((float)(rawMouseX / HIT_TEST_MOUSE_X_DIVISOR), (float)(rawMouseY / HIT_TEST_MOUSE_Y_DIVISOR)) != null;
   }

   public void saveLayoutAndPreferences() {
      this.saveUngroupedLayouts();
      this.updateStoredGroups();
      sg.HudLayoutStore.getInstance().save();
      sg.HudPreferencesStore.getInstance().save();
   }

   private sg.HudEditor.Snap calculateItemSnap(sg.HudDraggable item) {
      sg.HudDragState dragState = item.getDragState();
      sg.HudEditor.Axis xSnap = this.findItemSnapAxis(
         item, dragState.getTargetX(), dragState.getWidth(), true
      );
      sg.HudEditor.Axis ySnap = this.findItemSnapAxis(
         item, dragState.getTargetY(), dragState.getHeight(), false
      );
      return new sg.HudEditor.Snap(
         xSnap.pos(),
         ySnap.pos(),
         xSnap.line(),
         ySnap.line(),
         xSnap.hit(),
         ySnap.hit()
      );
   }

   private boolean isVisibleHudModule(sg.HudDraggable item) {
      return item instanceof HudElementModule module && module.isVisibleOrFading();
   }

   private void renderModuleImmediate(
      HudElementModule module,
      float scale,
      float tilt,
      boolean interactive,
      float reveal
   ) {
      sg.HudDragState dragState = module.getDragState();
      float revealScale = scale * this.getFadeScale(reveal);
      if (module.beginOpacityLayer(reveal)) {
         GuiTransform.pushTransform(
            dragState.getRenderX() + dragState.getWidth() / 2.0F,
            dragState.getRenderY() + dragState.getHeight() / 2.0F,
            revealScale,
            tilt
         );

         try {
            float interactionProgress = interactive && module.isActiveForPrimarySession()
               ? dragState.getInteractionProgress()
               : 0.0F;
            this.drawItemInteractionGlow(module, dragState, interactionProgress);
            module.renderImmediate();
            this.drawItemInteractionOutline(dragState, interactionProgress);
         } finally {
            GuiTransform.pop();
            module.endOpacityLayer();
         }
      }
   }

   private void createDragGroup(sg.HudDraggable firstItem, sg.HudDraggable secondItem) {
      this.dragGroups.removeIf(existingGroup -> existingGroup.contains(firstItem) || existingGroup.contains(secondItem));
      sg.HudDragState firstDragState = firstItem.getDragState();
      sg.HudDragState secondDragState = secondItem.getDragState();
      sg.HudDraggable topItem = firstDragState.getRenderY() <= secondDragState.getRenderY()
         ? firstItem
         : secondItem;
      sg.HudDraggable bottomItem = topItem == firstItem ? secondItem : firstItem;
      float centerX = (
            firstDragState.getRenderX()
               + firstDragState.getWidth() / 2.0F
               + secondDragState.getRenderX()
               + secondDragState.getWidth() / 2.0F
         )
         / 2.0F;
      topItem.getDragState()
         .setTargetWhenIdle(
            centerX - topItem.getDragState().getWidth() / 2.0F,
            topItem.getDragState().getRenderY()
         );
      bottomItem.getDragState()
         .setTargetWhenIdle(
            centerX - bottomItem.getDragState().getWidth() / 2.0F,
            topItem.getDragState().getRenderY() + topItem.getDragState().getHeight() + GROUP_WIDGET_SPACING
         );
      this.clearGroupSelection();
      sg.HudEditor.DragGroup newGroup = new sg.HudEditor.DragGroup(topItem, bottomItem);
      newGroup.selected = false;
      topItem.getDragState().setGroupDragging(false);
      bottomItem.getDragState().setGroupDragging(false);
      this.dragGroups.add(newGroup);
      this.updateStoredGroups();
   }

   private void snapDraggingItem(sg.HudDraggable item) {
      if (this.findDragGroup(item) == null) {
         if (this.isShiftDown() && item.getDragState().isDragging()) {
            this.snap = this.calculateItemSnap(item);
            item.getDragState().setClampedDragPosition(this.snap.x(), this.snap.y());
         }
      }
   }

   private float getViewportExtent(boolean horizontal) {
      float halfGuiScale = (float)mc.getWindow().getGuiScale() / 2.0F;
      return (horizontal ? mc.getWindow().getGuiScaledWidth() : mc.getWindow().getGuiScaledHeight()) * halfGuiScale;
   }

   public boolean isContextMenuFor(HudElementModule module) {
      return this.contextMenu.isInteractive() && this.contextMenuModule == module;
   }

   private void handleDeleteKey() {
      boolean deleteDown = GLFW.glfwGetKey(mc.getWindow().getWindow(), 261) == 1;
      if (deleteDown && !this.deleteKeyWasDown) {
         boolean[] groupsChanged = new boolean[]{false};
         this.dragGroups.removeIf(selectedGroup -> {
            if (!selectedGroup.selected) {
               return false;
            }

            selectedGroup.topWidget.getDragState().setGroupDragging(false);
            selectedGroup.bottomWidget.getDragState().setGroupDragging(false);
            selectedGroup.startDissolve();
            this.saveDraggableLayout(selectedGroup.topWidget);
            this.saveDraggableLayout(selectedGroup.bottomWidget);
            groupsChanged[0] = true;
            return false;
         });
         if (groupsChanged[0]) {
            this.updateStoredGroups();
         }
      }

      this.deleteKeyWasDown = deleteDown;
   }

   @Generated
   public float getLocalHudScale() {
      return this.localHudScale;
   }

   private void selectItemOrGroup(sg.HudDraggable item) {
      sg.HudEditor.DragGroup group = this.findDragGroup(item);
      if (group == null) {
         item.getDragState().setGroupDragging(true);
      } else {
         group.selected = true;
         group.topWidget.getDragState().setGroupDragging(true);
         group.bottomWidget.getDragState().setGroupDragging(true);
      }
   }

   private List<sg.HudEditor.Block> getRelocationBlocks() {
      List<sg.HudEditor.Block> blocks = new ArrayList<>();
      this.dragGroups
         .stream()
         .filter(
            candidateGroup -> this.isVisibleHudModule(candidateGroup.topWidget)
               && this.isVisibleHudModule(candidateGroup.bottomWidget)
         )
         .forEach(
            group -> blocks.add(
               new sg.HudEditor.Block(null, group, group.draggedWidget != null)
            )
         );
      this.draggables
         .stream()
         .filter(candidateItem -> this.findDragGroup(candidateItem) == null)
         .filter(this::isVisibleHudModule)
         .forEach(
            item -> blocks.add(
               new sg.HudEditor.Block(item, null, item.getDragState().isDragging())
            )
         );
      return blocks;
   }

   public void onMouseReleased() {
      this.contextMenu.stopDragging();
      sg.HudPreferencesStore.getInstance().save();
      this.resolveDraggingOverlaps();
      this.dragGroups.forEach(sg.HudEditor.DragGroup::endDrag);
      this.draggables.forEach(item -> item.getDragState().endDrag());
      this.saveUngroupedLayouts();
      this.updateStoredGroups();
   }

   private void drawInteractionGlow(
      float x,
      float y,
      float width,
      float height,
      float radius,
      float interactionProgress,
      float pulse
   ) {
      sg.ShaderGuiDrawing.Shadow.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.argb(0, 0, 0, Math.round(DARK_GLOW_ALPHA * interactionProgress)),
         DARK_GLOW_SPREAD,
         DARK_GLOW_BLUR,
         DARK_GLOW_CUT,
         DARK_GLOW_POWER,
         pulse
      );
      sg.ShaderGuiDrawing.Shadow.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.argb(255, 255, 255, Math.round(LIGHT_GLOW_ALPHA * interactionProgress)),
         LIGHT_GLOW_SPREAD,
         LIGHT_GLOW_BLUR,
         LIGHT_GLOW_CUT,
         LIGHT_GLOW_POWER,
         pulse
      );
   }

   @Generated
   public List<sg.HudDraggable> getDraggables() {
      return this.draggables;
   }

   private sg.HudDraggable findDraggableAt(float pointerX, float pointerY) {
      boolean useScaledBounds = sg.HudRenderCoordinator.canRenderHud();
      List<Object> entries = this.getRenderEntriesInOrder();

      for (int entryIndex = entries.size() - 1; entryIndex >= 0; entryIndex--) {
         Object entry = entries.get(entryIndex);
         if (entry instanceof sg.HudEditor.DragGroup group) {
            if (this.containsInteractivePoint(group.bottomWidget, pointerX, pointerY, useScaledBounds)) {
               return group.bottomWidget;
            }

            if (this.containsInteractivePoint(
               group.topWidget, pointerX, pointerY, useScaledBounds
            )) {
               return group.topWidget;
            }
         } else if (this.containsInteractivePoint(
            (sg.HudDraggable)entry, pointerX, pointerY, useScaledBounds
         )) {
            return (sg.HudDraggable)entry;
         }
      }

      return null;
   }

   public void resetAllLayouts() {
      this.clearGroupSelection();
      this.dragGroups.forEach(sg.HudEditor.DragGroup::startDissolve);
      this.draggables
         .stream()
         .filter(candidate -> candidate instanceof HudElementModule)
         .map(candidate -> (HudElementModule)candidate)
         .forEach(module -> {
            sg.HudDragState dragState = module.getDragState();
            dragState.setGroupDragging(false);
            this.resetDragStateToDefault(dragState);
            this.saveModuleLayout(module);
         });
      this.updateStoredGroups();
      sg.HudLayoutStore.getInstance().save();
      sg.HudPreferencesStore.getInstance().clear();
      this.localHudScale = 1.0F;
      this.saveLocalHudScale();
      HUD hud = HUD.INSTANCE.get();
      if (hud != null) {
         hud.hudScale.setValue(RESET_ALL_HUD_SCALE);
         this.hudScaleChanged = false;
         ModuleConfigSerializer.getInstance().saveCurrent();
      }
   }

   private void resolveDraggingOverlaps() {
      if (this.hasDraggingItem()) {
         List<sg.HudEditor.Block> blocks = this.getRelocationBlocks();
         blocks.stream()
            .filter(sg.HudEditor.Block::active)
            .forEach(activeBlock -> this.resolveBlockOverlaps(activeBlock, blocks));
      }
   }

   private void renderDraggableModule(
      sg.HudDraggable item,
      float scale,
      float tilt,
      boolean interactive,
      boolean preserveAnchor,
      int renderIndex
   ) {
      if (item instanceof HudElementModule module) {
         float reveal = module.getVisibilityAlpha()
            * sg.HudRenderCoordinator.hudTransitionReveal(renderIndex)
            * (this.backendPassActive ? sg.HudRenderCoordinator.worldEntryReveal(renderIndex) : 1.0F);
         if (!(reveal <= MODULE_REVEAL_VISIBILITY_EPSILON)) {
            sg.HudDragState dragState = module.getDragState();
            float previousWidth = dragState.getWidth();
            float previousHeight = dragState.getHeight();
            boolean sizeChanged = dragState.isSizeChanged();
            if (this.backendPassActive) {
               this.renderModuleBackend(module, scale, interactive, reveal);
            } else {
               this.renderModuleImmediate(module, scale, tilt, interactive, reveal);
            }

            if (preserveAnchor && sizeChanged && (this.backendPassActive || sg.HudRenderCoordinator.isHudTransitionRecent())) {
               this.preserveResizeAnchor(dragState, previousWidth, previousHeight);
            }
         }
      }
   }

   private sg.HudEditor.Pos findBestRelocationCandidate(
      sg.HudEditor.Block block, List<sg.HudEditor.Block> blocks, List<sg.HudEditor.Block> overlappingBlocks
   ) {
      sg.HudEditor.Box bounds = this.getBlockBounds(block);
      List<sg.HudEditor.Pos> candidates = new ArrayList<>();
      overlappingBlocks.forEach(obstacleBlock -> this.addAdjacentRelocationCandidates(candidates, bounds, this.getBlockBounds(obstacleBlock)));
      if (candidates.isEmpty()) {
         return null;
      }

      candidates.sort(
         (firstCandidate, secondCandidate) -> Float.compare(
            this.scoreRelocationCandidate(bounds, blocks, firstCandidate),
            this.scoreRelocationCandidate(bounds, blocks, secondCandidate)
         )
      );
      return candidates.getFirst();
   }

   private void drawImmediateHelp() {
      this.controlsReveal.animateTo(this.isChatOpen() ? 1.0F : 0.0F);
      float reveal = this.controlsReveal.getValue();
      if (!(reveal <= HELP_TEXT_VISIBILITY_EPSILON)) {
         String selectionHelp = SELECT_HELP_TEXT;
         String groupingHelp = CREATE_GROUP_HELP_TEXT;
         String snappingHelp = SNAP_GRID_HELP_TEXT;
         String disbandHelp = DISBAND_GROUP_HELP_TEXT;
         String settingsHelp = SETTINGS_AND_SCALE_HELP_TEXT;
         float lineSpacing = HELP_LINE_SPACING;
         float unusedLayoutValue = ЬЕЮ;
         float topY = HELP_DEFAULT_TOP;
         float centerX = this.getViewportExtent(true) / 2.0F;
         if (mc.options.guiScale().get() == 1) {
            topY = HELP_TOP_GUI_SCALE_ONE;
         } else if (mc.options.guiScale().get() == 2) {
            topY = HELP_TOP_GUI_SCALE_TWO;
         } else if (mc.options.guiScale().get() == 3) {
            topY = HELP_TOP_GUI_SCALE_THREE;
         } else if (mc.options.guiScale().get() == 4) {
            topY = HELP_TOP_GUI_SCALE_FOUR;
         } else if (mc.options.guiScale().get() == 5) {
            topY = HELP_TOP_GUI_SCALE_FIVE;
         } else if (mc.options.guiScale().get() == 6) {
            topY = HELP_TOP_GUI_SCALE_SIX;
         } else if (mc.options.guiScale().get() == 7) {
            topY = HELP_TOP_GUI_SCALE_SEVEN;
         } else if (mc.options.guiScale().get() == 8) {
            topY = HELP_TOP_GUI_SCALE_EIGHT;
         } else {
            topY = HELP_TOP_LARGE_GUI_SCALE;
         }

         this.drawCenteredHelpText(
            groupingHelp,
            centerX,
            topY + lineSpacing,
            Math.round(CREATE_GROUP_HELP_ALPHA * reveal)
         );
         this.drawCenteredHelpText(
            snappingHelp,
            centerX,
            topY + lineSpacing * 2.0F,
            Math.round(SNAP_GRID_HELP_ALPHA * reveal)
         );
         this.drawCenteredHelpText(
            disbandHelp,
            centerX,
            topY + lineSpacing * DISBAND_HELP_LINE_INDEX,
            Math.round(DISBAND_GROUP_HELP_ALPHA * reveal)
         );
         this.drawCenteredHelpText(selectionHelp, centerX, topY, Math.round(SELECT_HELP_ALPHA * reveal));
         this.drawCenteredHelpText(
            settingsHelp,
            centerX,
            topY + lineSpacing * SETTINGS_HELP_LINE_INDEX,
            Math.round(SETTINGS_HELP_ALPHA * reveal)
         );
      }
   }

   public void clearGroupSelection() {
      this.pendingGroupPartner = null;
      this.dragGroups.forEach(sg.HudEditor.DragGroup::clearSelectionAndDrag);
      this.draggables.forEach(item -> item.getDragState().endGroupDrag());
   }

   private boolean isChatOpen() {
      return mc.screen instanceof ChatScreen;
   }

   @Generated
   public Animation getRelocateButtonHover() {
      return this.relocateButtonHover;
   }

   @Generated
   public Map<sg.HudDraggable, sg.UiContourGeometry> getOutlineContours() {
      return this.outlineContours;
   }

   @Generated
   public boolean isBackendPassActive() {
      return this.backendPassActive;
   }

   private boolean isItemTargetOutsideViewport(sg.HudDraggable item) {
      sg.HudDragState dragState = item.getDragState();
      float targetX = dragState.getTargetX();
      float targetY = dragState.getTargetY();
      return targetX < 0.0F
         || targetY < 0.0F
         || targetX + dragState.getWidth() > this.getViewportExtent(true)
         || targetY + dragState.getHeight() > this.getViewportExtent(false);
   }

   private List<sg.HudEditor.Block> findInactiveOverlappingBlocks(sg.HudEditor.Block block, List<sg.HudEditor.Block> blocks) {
      return blocks.stream()
         .filter(candidateBlock -> !candidateBlock.active())
         .filter(otherBlock -> this.doPaddedBoundsOverlap(this.getBlockBounds(block), this.getBlockBounds(otherBlock)))
         .toList();
   }

   @Generated
   public boolean hasHudScaleChanged() {
      return this.hudScaleChanged;
   }

   private void preserveResizeAnchor(sg.HudDragState dragState, float previousWidth, float previousHeight) {
      if (!dragState.isDragging()) {
         float widthDelta = dragState.getWidth() - previousWidth;
         float heightDelta = dragState.getHeight() - previousHeight;
         if (!(Math.abs(widthDelta) < RESIZE_WIDTH_EPSILON) || !(Math.abs(heightDelta) < RESIZE_HEIGHT_EPSILON)) {
            float horizontalCenterFraction = (dragState.getTargetX() + previousWidth / 2.0F) / Math.max(1.0F, this.getViewportExtent(true));
            float verticalCenterFraction = (dragState.getTargetY() + previousHeight / 2.0F) / Math.max(1.0F, this.getViewportExtent(false));
            float horizontalAnchor = horizontalCenterFraction > RIGHT_ANCHOR_THRESHOLD ? 1.0F : (horizontalCenterFraction < LEFT_ANCHOR_THRESHOLD ? 0.0F : CENTER_ANCHOR_WEIGHT);
            float verticalAnchor = verticalCenterFraction > BOTTOM_ANCHOR_THRESHOLD ? 1.0F : 0.0F;
            if (horizontalAnchor != 0.0F || verticalAnchor != 0.0F) {
               dragState.translate(-widthDelta * horizontalAnchor, -heightDelta * verticalAnchor);
            }
         }
      }
   }

   private boolean containsInteractivePoint(
      sg.HudDraggable item, float pointerX, float pointerY, boolean useScaledBounds
   ) {
      if (item instanceof HudElementModule inactiveModule && !inactiveModule.isActiveForPrimarySession()) {
         return false;
      } else {
         return useScaledBounds && item instanceof HudElementModule scaledModule
            ? scaledModule.containsPoint(pointerX, pointerY, sg.HudRenderCoordinator.screenScale() * scaledModule.getAnimatedScale())
            : item.getDragState().contains(pointerX, pointerY);
      }
   }

   @Generated
   public GuiGraphics getGraphics() {
      return this.graphics;
   }

   private void restoreStoredGroups() {
      this.dragGroups.clear();
      sg.HudLayoutStore.getInstance().getGroups().forEach(savedGroup -> {
         sg.HudDraggable topItem = this.findDraggableByName(savedGroup.top);
         sg.HudDraggable bottomItem = this.findDraggableByName(savedGroup.bottom);
         if (topItem != null && bottomItem != null && topItem != bottomItem) {
            if (this.findDragGroup(topItem) == null && this.findDragGroup(bottomItem) == null) {
               sg.HudEditor.DragGroup restoredGroup = new sg.HudEditor.DragGroup(topItem, bottomItem);
               if (savedGroup.x != null && savedGroup.y != null) {
                  restoredGroup.setTopPositionAndResetTilt(savedGroup.x, savedGroup.y);
               }

               this.dragGroups.add(restoredGroup);
            }
         }
      });
   }

   private boolean isPointerOverResetControl(float pointerX, float pointerY) {
      if (this.isChatOpen() && this.resetButtonBounds != null && sg.HudRenderCoordinator.canRenderHud()) {
         sg.HudEditor.Box buttonBounds = this.resetButtonBounds;
         return pointerX >= buttonBounds.x()
            && pointerX <= buttonBounds.x() + buttonBounds.w()
            && pointerY >= buttonBounds.y()
            && pointerY <= buttonBounds.y() + buttonBounds.h();
      } else {
         return false;
      }
   }

   public static sg.HudEditor getInstance() {
      if (instance == null) {
         instance = new sg.HudEditor();
      }

      return instance;
   }

   private boolean canEditAtMouse() {
      if (!this.isChatOpen()) {
         return false;
      } else {
         HUD hud = HUD.INSTANCE.get();
         if (hud != null && hud.isActiveForPrimarySession()) {
            Minecraft game = Minecraft.getInstance();
            return this.isPointerOverDraggable(game.mouseHandler.xpos(), game.mouseHandler.ypos());
         } else {
            return false;
         }
      }
   }

   public void renderHudElements(GuiGraphics guiGraphics) {
      this.updateChatLifecycle();
      if (!this.draggables.isEmpty()) {
         this.graphics = guiGraphics;
         this.handleDeleteKey();
         this.dragGroups
            .removeIf(
               candidateGroup -> !this.draggables.contains(candidateGroup.topWidget)
                  || !this.draggables.contains(candidateGroup.bottomWidget)
                  || candidateGroup.isDissolveComplete()
            );
         this.backendPassActive = sg.HudRenderCoordinator.canRenderHud()
            && (this.snapGridReveal.getValue() > HUD_PASS_GRID_VISIBILITY_EPSILON || this.draggables.stream().anyMatch(this::isVisibleHudModule))
            && sg.HudRenderCoordinator.beginHudPass(guiGraphics);
         int[] renderIndex = new int[]{0};
         this.hoveredDraggable = null;
         this.mouseX = (float)(mc.mouseHandler.xpos() / FRAME_MOUSE_X_DIVISOR);
         this.mouseY = (float)(mc.mouseHandler.ypos() / FRAME_MOUSE_Y_DIVISOR);
         this.interactionEnabled = this.backendPassActive && this.isChatOpen() && !this.hasDraggingItem() && !this.isContextMenuAnimating();
         this.hoveredAddableModule = null;
         if (this.interactionEnabled && !this.isPointerOverResetControl(this.mouseX, this.mouseY) && !this.isPointerOverRelocateButton(this.mouseX, this.mouseY)) {
            this.hoveredDraggable = this.findDraggableAt(this.mouseX, this.mouseY);
            if (this.hoveredDraggable == null) {
               this.hoveredAddableModule = this.findAddableModuleAt(this.mouseX, this.mouseY);
            }
         }

         GuiTransform.push();

         try {
            if (this.backendPassActive) {
               this.drawBackendSnapGrid();
            } else {
               this.drawImmediateSnapGrid();
            }

            if (this.backendPassActive) {
               this.drawAddableModuleLabels();
            }

            for (Object entry : this.getRenderEntriesInOrder()) {
               if (entry instanceof sg.HudEditor.DragGroup group) {
                  this.renderDragGroup(group, renderIndex);
               } else {
                  this.renderDraggable((sg.HudDraggable)entry, renderIndex);
               }
            }

            if (this.backendPassActive) {
               this.drawBackendSnapGuides();
            }
         } finally {
            GuiTransform.pop();
            if (this.backendPassActive) {
               sg.HudRenderCoordinator.endPass();
            }

            this.backendPassActive = false;
         }
      }
   }

   @Generated
   public sg.HudEditor.Snap getSnap() {
      return this.snap;
   }

   private void drawImmediateSnapGrid() {
      this.snapGridReveal.animateTo(this.isChatOpen() && this.isShiftDown() && this.hasDraggingItem() ? 1.0F : 0.0F);
      float gridReveal = this.snapGridReveal.getValue();
      if (!(gridReveal <= IMMEDIATE_GRID_VISIBILITY_EPSILON)) {
         float margin = IMMEDIATE_GRID_MARGIN;
         float viewportWidth = this.getViewportExtent(true);
         float viewportHeight = this.getViewportExtent(false);
         float lineWidth = 1.0F;
         int minorLineAlpha = Math.round(GRID_MINOR_LINE_ALPHA * gridReveal);
         int centerLineAlpha = Math.round(GRID_CENTER_LINE_ALPHA * gridReveal);
         int frameAlpha = Math.round(GRID_FRAME_ALPHA * gridReveal);
         int fillAlpha = Math.round(GRID_FILL_ALPHA * gridReveal);
         sg.ShaderGuiDrawing.Rounded.draw(
            margin,
            margin,
            viewportWidth - margin * 2.0F,
            viewportHeight - margin * 2.0F,
            2.0F,
            ColorUtils.argb(255, 255, 255, fillAlpha)
         );
         sg.ShaderGuiDrawing.RoundedOutline.draw(
            margin,
            margin,
            viewportWidth - margin * 2.0F,
            viewportHeight - margin * 2.0F,
            2.0F,
            ColorUtils.argb(255, 255, 255, frameAlpha),
            lineWidth
         );

         for (int gridIndex = 1; gridIndex < 4; gridIndex++) {
            float verticalLineX = margin
               + (viewportWidth - margin * 2.0F) * gridIndex / HORIZONTAL_GRID_DIVISIONS;
            float horizontalLineY = margin
               + (viewportHeight - margin * 2.0F) * gridIndex / VERTICAL_GRID_DIVISIONS;
            int lineAlpha = gridIndex == 2 ? centerLineAlpha : minorLineAlpha;
            sg.ShaderGuiDrawing.Rounded.draw(
               verticalLineX,
               margin,
               lineWidth,
               viewportHeight - margin * 2.0F,
               0.0F,
               ColorUtils.argb(255, 255, 255, lineAlpha)
            );
            sg.ShaderGuiDrawing.Rounded.draw(
               margin,
               horizontalLineY,
               viewportWidth - margin * 2.0F,
               lineWidth,
               0.0F,
               ColorUtils.argb(255, 255, 255, lineAlpha)
            );
         }

         if (this.snap.xHit()) {
            sg.ShaderGuiDrawing.Rounded.draw(
               this.snap.lineX(),
               margin,
               lineWidth,
               viewportHeight - margin * 2.0F,
               0.0F,
               ColorUtils.argb(255, 255, 255, frameAlpha)
            );
         }

         if (this.snap.yHit()) {
            sg.ShaderGuiDrawing.Rounded.draw(
               margin,
               this.snap.lineY(),
               viewportWidth - margin * 2.0F,
               lineWidth,
               0.0F,
               ColorUtils.argb(255, 255, 255, frameAlpha)
            );
         }
      }
   }

   private void saveLocalHudScale() {
      try {
         Path scalePath = this.getLocalScalePath();
         Files.createDirectories(scalePath.getParent());
         Files.writeString(scalePath, String.format(Locale.US, LOCAL_SCALE_NUMBER_FORMAT, this.localHudScale));
      } catch (Exception writeFailure) {
      }
   }

   private boolean isControlShiftDown() {
      return this.isControlDown() && GLFW.glfwGetKey(mc.getWindow().getWindow(), 340) == 1;
   }

   @Generated
   public HudElementModule getContextMenuModule() {
      return this.contextMenuModule;
   }

   private record Axis(float pos, float line, boolean hit, float dist) {
   }

   private record Block(sg.HudDraggable item, sg.HudEditor.DragGroup group, boolean active) {
   }

   private record Box(float x, float y, float w, float h) {
   }

   private static final class DragGroup {
      private final sg.HudDraggable topWidget;
      private final sg.HudDraggable bottomWidget;
      private final Animation outlineAnimation;
      private final sg.SpringFloatAnimation hoverAnimation;
      private final sg.UiContourGeometry outlineGeometry;
      private sg.HudDraggable draggedWidget;
      private sg.HudDraggable anchorWidget;
      private float dragOffsetX;
      private float dragOffsetY;
      private boolean selected;
      private boolean syncCompanionImmediately;
      private boolean dissolving;
      private boolean skipFirstDissolveCheck;
      private static final long OUTLINE_FADE_DURATION_MILLIS = 180L;
      private static final float TARGET_STACK_GAP = 3.0F;
      private static final float RENDER_STACK_GAP = 3.0F;
      private static final float MIN_DISSOLVE_START_OPACITY = 0.01F;
      private static final float DISSOLVE_COMPLETE_OPACITY = 0.01F;
      private static final float BOUNDS_STACK_GAP = 3.0F;
      private static final float TOP_X_SETTLE_EPSILON = 0.8F;
      private static final float TOP_Y_SETTLE_EPSILON = 0.8F;
      private static final float BOTTOM_X_SETTLE_EPSILON = 0.8F;
      private static final float BOTTOM_Y_SETTLE_EPSILON = 0.8F;

      private float getRenderHeight() {
         sg.HudDragState topDragState = this.topWidget.getDragState();
         sg.HudDragState bottomDragState = this.bottomWidget.getDragState();
         return Math.max(
               topDragState.getRenderY() + topDragState.getHeight(),
               bottomDragState.getRenderY() + bottomDragState.getHeight()
            )
            - this.getRenderY();
      }

      private float getRenderY() {
         return Math.min(this.topWidget.getDragState().getRenderY(), this.bottomWidget.getDragState().getRenderY());
      }

      private sg.HudEditor.Box getTargetBounds() {
         float gap = BOUNDS_STACK_GAP;
         sg.HudDragState topDragState = this.topWidget.getDragState();
         sg.HudDragState bottomDragState = this.bottomWidget.getDragState();
         float topX;
         float topY;
         float bottomX;
         float bottomY;
         if (this.anchorWidget == this.bottomWidget) {
            bottomX = bottomDragState.getTargetX();
            bottomY = bottomDragState.getTargetY();
            topX = bottomX
               + bottomDragState.getWidth() / 2.0F
               - topDragState.getWidth() / 2.0F;
            topY = bottomY - topDragState.getHeight() - gap;
         } else {
            topX = topDragState.getTargetX();
            topY = topDragState.getTargetY();
            bottomX = topX
               + topDragState.getWidth() / 2.0F
               - bottomDragState.getWidth() / 2.0F;
            bottomY = topY + topDragState.getHeight() + gap;
         }

         float boundsX = Math.min(topX, bottomX);
         float boundsY = Math.min(topY, bottomY);
         float boundsWidth = Math.max(
               topX + topDragState.getWidth(),
               bottomX + bottomDragState.getWidth()
            )
            - boundsX;
         float boundsHeight = Math.max(
               topY + topDragState.getHeight(),
               bottomY + bottomDragState.getHeight()
            )
            - boundsY;
         return new sg.HudEditor.Box(boundsX, boundsY, boundsWidth, boundsHeight);
      }

      private float getRenderScale() {
         return Math.max(this.topWidget.getDragState().getAnimatedDragScale(), this.bottomWidget.getDragState().getAnimatedDragScale());
      }

      private void endDrag() {
         if (this.draggedWidget != null) {
            this.draggedWidget = null;
            this.syncCompanionImmediately = true;
            if (!this.selected) {
               this.topWidget.getDragState().setGroupDragging(false);
               this.bottomWidget.getDragState().setGroupDragging(false);
            }
         }
      }

      private DragGroup(sg.HudDraggable topWidget, sg.HudDraggable bottomWidget) {
         this.outlineAnimation = new Animation(Easing.SINE_IN_OUT, OUTLINE_FADE_DURATION_MILLIS);
         this.hoverAnimation = new sg.SpringFloatAnimation(sg.SpringFloatAnimation.UNDERDAMPED_300MS, 0.0F);
         this.outlineGeometry = new sg.UiContourGeometry();
         this.topWidget = topWidget;
         this.bottomWidget = bottomWidget;
         this.anchorWidget = topWidget;
      }

      private boolean contains(sg.HudDraggable widget) {
         return widget == this.topWidget || widget == this.bottomWidget;
      }

      private void clearSelectionAndDrag() {
         this.selected = false;
         this.draggedWidget = null;
         this.syncCompanionImmediately = true;
         this.topWidget.getDragState().endGroupDrag();
         this.bottomWidget.getDragState().endGroupDrag();
      }

      private float getRenderTilt() {
         return (this.topWidget.getDragState().getTilt() + this.bottomWidget.getDragState().getTilt()) / 2.0F;
      }

      private void offsetAnchorPosition(float deltaX, float deltaY) {
         sg.HudDragState anchorDragState = this.anchorWidget.getDragState();
         anchorDragState.setTargetPosition(
            anchorDragState.getTargetX() + deltaX, anchorDragState.getTargetY() + deltaY
         );
         this.syncTargetPositions();
         this.syncCompanionImmediately = true;
      }

      private void setTopPositionAndResetTilt(float topX, float topY) {
         this.topWidget.getDragState().setPositionAndResetTilt(topX, topY);
         this.syncTargetPositions();
         this.bottomWidget.getDragState().setPositionAndResetTilt(this.bottomWidget.getDragState().getTargetX(), this.bottomWidget.getDragState().getTargetY());
         this.syncCompanionImmediately = true;
      }

      private void snapCompanionToRenderedAnchor() {
         float gap = RENDER_STACK_GAP;
         sg.HudDragState topDragState = this.topWidget.getDragState();
         sg.HudDragState bottomDragState = this.bottomWidget.getDragState();
         if (this.anchorWidget == this.bottomWidget) {
            float bottomCenterX = bottomDragState.getRenderX() + bottomDragState.getWidth() / 2.0F;
            topDragState.setPositionAndResetVelocity(
               bottomCenterX - topDragState.getWidth() / 2.0F,
               bottomDragState.getRenderY() - topDragState.getHeight() - gap
            );
         } else {
            float topCenterX = topDragState.getRenderX() + topDragState.getWidth() / 2.0F;
            bottomDragState.setPositionAndResetVelocity(
               topCenterX - bottomDragState.getWidth() / 2.0F,
               topDragState.getRenderY() + topDragState.getHeight() + gap
            );
         }
      }

      private float updateOutlineOpacity() {
         this.outlineAnimation.animateTo(this.dissolving || !this.selected && this.draggedWidget == null && this.syncCompanionImmediately ? 0.0F : 1.0F);
         return this.outlineAnimation.getValue();
      }

      private float getRenderCenterX() {
         return this.getRenderX() + this.getRenderWidth() / 2.0F;
      }

      private float getRenderWidth() {
         sg.HudDragState topDragState = this.topWidget.getDragState();
         sg.HudDragState bottomDragState = this.bottomWidget.getDragState();
         return Math.max(
               topDragState.getRenderX() + topDragState.getWidth(),
               bottomDragState.getRenderX() + bottomDragState.getWidth()
            )
            - this.getRenderX();
      }

      private boolean isPositionSettled() {
         sg.HudDragState topDragState = this.topWidget.getDragState();
         sg.HudDragState bottomDragState = this.bottomWidget.getDragState();
         return Math.abs(topDragState.getRenderX() - topDragState.getTargetX()) < TOP_X_SETTLE_EPSILON
            && Math.abs(topDragState.getRenderY() - topDragState.getTargetY()) < TOP_Y_SETTLE_EPSILON
            && Math.abs(bottomDragState.getRenderX() - bottomDragState.getTargetX()) < BOTTOM_X_SETTLE_EPSILON
            && Math.abs(bottomDragState.getRenderY() - bottomDragState.getTargetY()) < BOTTOM_Y_SETTLE_EPSILON;
      }

      private void beginDrag(sg.HudDraggable grabbedWidget, float mouseX, float mouseY) {
         this.draggedWidget = grabbedWidget;
         this.anchorWidget = grabbedWidget;
         this.syncCompanionImmediately = true;
         this.topWidget.getDragState().setGroupDragging(this.selected);
         this.bottomWidget.getDragState().setGroupDragging(this.selected);
         this.topWidget.getDragState().setDragging(false);
         this.bottomWidget.getDragState().setDragging(false);
         sg.HudDragState grabbedDragState = grabbedWidget.getDragState();
         grabbedDragState.updateMotion();
         grabbedDragState.setDragging(true);
         grabbedDragState.setTargetPosition(grabbedDragState.getRenderX(), grabbedDragState.getRenderY());
         this.dragOffsetX = mouseX - grabbedDragState.getRenderX();
         this.dragOffsetY = mouseY - grabbedDragState.getRenderY();
      }

      private boolean shouldFollowRenderedAnchor() {
         return this.draggedWidget == null && !this.syncCompanionImmediately;
      }

      private float[] packPositions(float topX, float topY, float bottomX, float bottomY) {
         return new float[]{topX, topY, bottomX, bottomY};
      }

      private float getTopTargetY() {
         return this.topWidget.getDragState().getTargetY();
      }

      private float getTopTargetX() {
         return this.topWidget.getDragState().getTargetX();
      }

      private boolean isDissolveComplete() {
         if (!this.dissolving) {
            return false;
         } else if (this.skipFirstDissolveCheck) {
            this.skipFirstDissolveCheck = false;
            return false;
         } else {
            this.outlineAnimation.animateTo(0.0F);
            return this.outlineAnimation.getValue() <= DISSOLVE_COMPLETE_OPACITY;
         }
      }

      private boolean shouldSnapCompanion() {
         if (this.draggedWidget != null) {
            return true;
         }

         if (this.syncCompanionImmediately) {
            return true;
         }

         this.syncCompanionImmediately = this.isPositionSettled();
         return false;
      }

      private void updateDragPosition(float mouseX, float mouseY) {
         if (this.draggedWidget != null) {
            sg.HudDragState draggedDragState = this.draggedWidget.getDragState();
            draggedDragState.setTargetPosition(mouseX - this.dragOffsetX, mouseY - this.dragOffsetY);
            this.syncTargetPositions();
         }
      }

      private float getRenderCenterY() {
         return this.getRenderY() + this.getRenderHeight() / 2.0F;
      }

      private void offsetDraggedPosition(float deltaX, float deltaY) {
         if (this.draggedWidget != null) {
            sg.HudDragState draggedDragState = this.draggedWidget.getDragState();
            draggedDragState.setTargetPosition(
               draggedDragState.getTargetX() + deltaX, draggedDragState.getTargetY() + deltaY
            );
            this.syncTargetPositions();
         }
      }

      private float getRenderX() {
         return Math.min(this.topWidget.getDragState().getRenderX(), this.bottomWidget.getDragState().getRenderX());
      }

      private void startDissolve() {
         this.selected = false;
         this.dissolving = true;
         this.skipFirstDissolveCheck = true;
         if (this.outlineAnimation.getValue() <= MIN_DISSOLVE_START_OPACITY) {
            this.outlineAnimation.snapTo(1.0F);
         }
      }

      private void syncTargetPositions() {
         float gap = TARGET_STACK_GAP;
         sg.HudDragState topDragState = this.topWidget.getDragState();
         sg.HudDragState bottomDragState = this.bottomWidget.getDragState();
         if (this.anchorWidget == this.bottomWidget) {
            float bottomAnchorX = this.shouldFollowRenderedAnchor() ? bottomDragState.getRenderX() : bottomDragState.getTargetX();
            float bottomAnchorY = this.shouldFollowRenderedAnchor() ? bottomDragState.getRenderY() : bottomDragState.getTargetY();
            float bottomCenterX = bottomAnchorX + bottomDragState.getWidth() / 2.0F;
            float[] positionsAboveBottom = this.packPositions(
               bottomCenterX - topDragState.getWidth() / 2.0F,
               bottomAnchorY - topDragState.getHeight() - gap,
               bottomAnchorX,
               bottomAnchorY
            );
            topDragState.setTargetPosition(positionsAboveBottom[0], positionsAboveBottom[1]);
            bottomDragState.setTargetPosition(positionsAboveBottom[2], positionsAboveBottom[3]);
         } else {
            float topAnchorX = this.shouldFollowRenderedAnchor() ? topDragState.getRenderX() : topDragState.getTargetX();
            float topAnchorY = this.shouldFollowRenderedAnchor() ? topDragState.getRenderY() : topDragState.getTargetY();
            float topCenterX = topAnchorX + topDragState.getWidth() / 2.0F;
            float[] positionsBelowTop = this.packPositions(
               topAnchorX,
               topAnchorY,
               topCenterX - bottomDragState.getWidth() / 2.0F,
               topAnchorY + topDragState.getHeight() + gap
            );
            topDragState.setTargetPosition(positionsBelowTop[0], positionsBelowTop[1]);
            bottomDragState.setTargetPosition(positionsBelowTop[2], positionsBelowTop[3]);
         }
      }
   }

   private record Pos(float x, float y) {
   }

   private record Snap(float x, float y, float lineX, float lineY, boolean xHit, boolean yHit) {
   }
}
