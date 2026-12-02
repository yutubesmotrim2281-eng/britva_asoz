package britva.client.module.impl.render;

import britva.client.BritvaClient;
import britva.client.event.Subscribe;
import britva.client.event.impl.ChatScreenClickEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.friend.FriendManager;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.module.impl.combat.AntiBot;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.FontRenderer;
import britva.client.render.font.Fonts;
import britva.client.setting.BooleanSetting;
import britva.client.ui.theme.ThemeRenderer;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import britva.client.util.world.ClientWorldUtils;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.glfw.GLFW;
import sg.LazyValue;
import sg.RoundedRectBatch;
import sg.RectangleLayers;
import sg.ExpandablePanelRenderer;
import sg.RollingTextRenderer;
import sg.ShaderGuiDrawing;
import sg.ViewportVisibility;

public class NameTags extends Module {
   public static sg.LazyValue<NameTags> INSTANCE = sg.LazyValue.of(() -> Module.getModule(NameTags.class));
   public BooleanSetting privileges;
   public BooleanSetting optimization;
   public BooleanSetting hideFriendNames;
   public BooleanSetting hideBots;
   private final ThemeRenderer theme;
   private final sg.ExpandablePanelRenderer panelRenderer;
   private final List<Player> visiblePlayers;
   private final Map<UUID, NameTags.State> statesByUuid;
   private final Map<UUID, NameTags.Box> boxesByUuid;
   private UUID hoveredPlayerUuid;
   private Frustum frustum;
   private Matrix4f projection;
   private float renderPartialTick;
   private static final Vector4f PANEL_PADDING = new Vector4f(NameTags.PANEL_FRIEND_LEFT_PADDING, NameTags.PANEL_LEFT_PADDING, NameTags.PANEL_RIGHT_PADDING, NameTags.PANEL_BOTTOM_PADDING);
   private static final Vector4f NAME_PADDING = new Vector4f(NameTags.NAME_LEFT_PADDING, NameTags.NAME_TOP_PADDING, NameTags.NAME_RIGHT_PADDING, NameTags.NAME_BOTTOM_PADDING);
   private static final Vector4f CONTENT_SPACING = new Vector4f(NameTags.FRIEND_CONTENT_GAP, NameTags.NAME_HEALTH_ICON_GAP, NameTags.HEALTH_ICON_TEXT_GAP, NameTags.NAME_TAG_VERTICAL_GAP);
   private static final Component HIDDEN_FRIEND_NAME = Component.literal(NameTags.HIDDEN_FRIEND_NAME_TEXT);
   private static final String INITIAL_ADD_FRIEND_ACTION = "Добавить в друзья";
   private static final String INITIAL_REMOVE_FRIEND_ACTION = "Убрать из друзей";
   private float friendIconWidth;
   private float healthIconWidth;
   private float friendIconHeight;
   private float healthIconHeight;
   private float textLineHeight;
   private float friendIconTopOffset;
   private float healthIconTopOffset;
   private final Vector3f projectionPosition;
   private final Vector4f projectionClip;
   private final HashSet<UUID> seenUuids;
   private final List<NameTags.Plan> batchedPlans;
   private final List<List<NameTags.Plan>> plansByLayer;
   private float[] layerRectangles;
   private int[] layerIndices;
   private final List<NameTags.Plan> hoverPlans;
   private static final double INITIAL_MAX_VANILLA_DISTANCE_SQUARED = 49.0;
   private static final float INITIAL_VIEWPORT_MARGIN = 0.12F;
   private final Vector3f cullingPosition;
   private final Vector4f cullingClip;
   private final Quaternionf cullingRotation;
   private boolean projectionReady;
   private Vec3 cameraPosition;
   private final Quaternionf inverseCameraRotation;
   private float halfScreenWidth;
   private float halfScreenHeight;
   private static final String MODULE_NAME = "NameTags";
   private static final String PRIVILEGES_LABEL = "Привилегии";
   private static final String OPTIMIZATION_LABEL = "Оптимизация";
   private static final String HIDE_FRIEND_NAMES_LABEL = "Скрывать ники друзей";
   private static final String HIDE_FRIEND_NAMES_DESCRIPTION = "Other";
   private static final String HIDE_BOTS_LABEL = "Скрывать ботов";
   private static final String HIDE_BOTS_DESCRIPTION = "Other";
   private static final String NAMETAG_SEARCH_ALIAS = "неймтег";
   private static final String NICKNAME_SEARCH_ALIAS = "никнейм";
   private static final String PLAYER_SEARCH_ALIAS = "игрок";
   private static final String RENDER_SEARCH_ALIAS = "рендер";
   private static final double MAX_VANILLA_DISTANCE_SQUARED = 49.0;
   private static final double NAME_ATTACHMENT_Y_OFFSET = 0.5;
   private static final float VIEWPORT_MARGIN = 0.12F;
   private static final float MEASURE_ICON_SIZE = 10.0F;
   private static final float MEASURE_TEXT_SIZE = 10.0F;
   private static final String MEASURE_FRIEND_WIDTH_GLYPH = "z";
   private static final String MEASURE_HEALTH_WIDTH_GLYPH = "F";
   private static final String MEASURE_FRIEND_HEIGHT_GLYPH = "z";
   private static final String MEASURE_HEALTH_HEIGHT_GLYPH = "F";
   private static final String MEASURE_FRIEND_TOP_GLYPH = "z";
   private static final String MEASURE_HEALTH_TOP_GLYPH = "F";
   private static final float NAME_FONT_SIZE = 10.0F;
   private static final float NONEMPTY_NAME_SCALE = 0.65F;
   private static final float HOVER_PLAN_THRESHOLD = 0.002F;
   private static final float BATCH_PANEL_RADIUS = 7.0F;
   private static final float BATCH_NAME_RADIUS = 4.0F;
   private static final float BATCH_ICON_SIZE = 10.0F;
   private static final float BATCH_TEXT_SIZE = 10.0F;
   private static final float BATCH_PANEL_OUTLINE_WIDTH = 0.5F;
   private static final float MIN_CLIP_W = 0.05F;
   private static final float SCREEN_LEFT_MARGIN = -80.0F;
   private static final float SCREEN_TOP_MARGIN = -40.0F;
   private static final float SCREEN_RIGHT_MARGIN = 80.0F;
   private static final float SCREEN_BOTTOM_MARGIN = 40.0F;
   private static final float PLAN_ICON_SIZE = 10.0F;
   private static final float PLAN_TEXT_SIZE = 10.0F;
   private static final float PLAN_PANEL_RADIUS = 7.0F;
   private static final float PLAN_NAME_RADIUS = 4.0F;
   private static final String ADD_FRIEND_ACTION = "Добавить в друзья";
   private static final String REMOVE_FRIEND_ACTION = "Убрать из друзей";
   private static final float HOVER_CONTENT_SHIFT = 0.65F;
   private static final float INDIVIDUAL_PANEL_RADIUS = 7.0F;
   private static final float INDIVIDUAL_NAME_RADIUS = 4.0F;
   private static final float INDIVIDUAL_ICON_SIZE = 10.0F;
   private static final float INDIVIDUAL_TEXT_SIZE = 10.0F;
   private static final float NORMAL_CONTENT_ALPHA_SCALE = 255.0F;
   private static final float ACTION_ALPHA_SCALE = 255.0F;
   private static final float HOVER_ACTION_SHIFT = 0.65F;
   private static final String FRIEND_WIDTH_GLYPH = "z";
   private static final String FRIEND_HEIGHT_GLYPH = "z";
   private static final String HEALTH_WIDTH_GLYPH = "F";
   private static final String FRIEND_DRAW_GLYPH = "z";
   private static final String FRIEND_TOP_GLYPH = "z";
   private static final String HEALTH_HEIGHT_GLYPH = "F";
   private static final String HEALTH_DRAW_GLYPH = "F";
   private static final String HEALTH_TOP_GLYPH = "F";
   private static final float PANEL_OUTLINE_WIDTH = 0.5F;
   private static final float NAME_FILL_ALPHA_NORMALIZER = 255.0F;
   private static final float NAME_OUTLINE_ALPHA_NORMALIZER = 255.0F;
   private static final String UNKNOWN_HEALTH_TEXT = "Неизвестно";
   private static final float HOVER_RESET_THRESHOLD = 0.01F;
   private static final float BATCH_FRIEND_ALPHA_SCALE = 255.0F;
   private static final String BATCH_FRIEND_GLYPH = "z";
   private static final String BATCH_HEALTH_GLYPH = "F";
   private static final float PANEL_FRIEND_LEFT_PADDING = 6.0F;
   private static final float PANEL_LEFT_PADDING = 4.0F;
   private static final float PANEL_RIGHT_PADDING = 6.0F;
   private static final float PANEL_BOTTOM_PADDING = 4.0F;
   private static final float NAME_LEFT_PADDING = 4.0F;
   private static final float NAME_TOP_PADDING = 3.0F;
   private static final float NAME_RIGHT_PADDING = 4.0F;
   private static final float NAME_BOTTOM_PADDING = 3.0F;
   private static final float FRIEND_CONTENT_GAP = 4.0F;
   private static final float NAME_HEALTH_ICON_GAP = 4.0F;
   private static final float HEALTH_ICON_TEXT_GAP = 4.0F;
   private static final float NAME_TAG_VERTICAL_GAP = 6.0F;
   private static final String HIDDEN_FRIEND_NAME_TEXT = "britva";

   @Subscribe
   public void onChatClick(ChatScreenClickEvent event) {
      if (this.isChatOpen() && event.getButton() == 0) {
         NameTags.Box clickedBox = this.findClickedBox(this.getMouseX(), this.getMouseY());
         if (clickedBox != null) {
            this.getFriendManager().toggleFriend(clickedBox.player().getName().getString());
            event.cancel();
         }
      }
   }

   private boolean shouldRenderPlayer(Player player, Vec3 cameraPosition) {
      if (player == null || player == mc.player || player.isRemoved()) {
         return false;
      } else if (this.frustum == null) {
         return false;
      } else {
         return this.hideBots.getValue() && AntiBot.INSTANCE.get().isBot(player) && AntiBot.INSTANCE.get().isActiveForPrimarySession()
            ? false
            : mc.getEntityRenderDispatcher()
               .shouldRender(player, this.frustum, cameraPosition.x, cameraPosition.y, cameraPosition.z);
      }
   }

   private FriendManager getFriendManager() {
      return BritvaClient.getInstance().getFriendManager();
   }

   private float getMouseY() {
      float coordinateDivisor = 2.0F;
      return (float)mc.mouseHandler.ypos() / coordinateDivisor;
   }

   private boolean isNameAttachmentVisible(double x, double y, double z) {
      if (this.projectionReady && mc.gameRenderer != null) {
         Camera camera = mc.gameRenderer.getMainCamera();
         Vec3 cameraPosition = camera.getPosition();
         this.cullingPosition
            .set(
               (float)(x - cameraPosition.x),
               (float)(y - cameraPosition.y),
               (float)(z - cameraPosition.z)
            );
         this.cullingRotation.set(camera.rotation()).conjugate();
         return sg.ViewportVisibility.isVisible(this.projection, this.cullingRotation, this.cullingPosition, this.cullingClip, VIEWPORT_MARGIN);
      } else {
         return true;
      }
   }

   public static boolean shouldCullVanillaNameTag(EntityRenderState renderState) {
      NameTags module = INSTANCE.get();
      if (module.optimization.getValue() && mc.player != null) {
         if (mc.player.distanceToSqr(renderState.x, renderState.y, renderState.z) > MAX_VANILLA_DISTANCE_SQUARED) {
            return true;
         }

         Vec3 attachment = renderState.nameTagAttachment;
         double x = attachment == null
            ? renderState.x
            : renderState.x + attachment.x;
         double y = attachment == null
            ? renderState.y
            : renderState.y + attachment.y + NAME_ATTACHMENT_Y_OFFSET;
         double z = attachment == null
            ? renderState.z
            : renderState.z + attachment.z;
         return !module.isNameAttachmentVisible(x, y, z);
      } else {
         return false;
      }
   }

   private boolean isChatOpen() {
      return mc.screen instanceof ChatScreen;
   }

   private NameTags.Box createScaledBox(
      Player player,
      float x,
      float y,
      float width,
      float height,
      float centerX,
      float centerY,
      float scale
   ) {
      return new NameTags.Box(
         player,
         centerX + (x - centerX) * scale,
         centerY + (y - centerY) * scale,
         width * scale,
         height * scale
      );
   }

   private void renderPlans() {
      int planCount = this.batchedPlans.size();
      if (planCount == 0) {
         for (NameTags.Plan hoverPlan : this.hoverPlans) {
            this.renderHoverPlan(hoverPlan);
         }
      } else {
         if (this.layerRectangles.length < planCount * 4) {
            this.layerRectangles = new float[planCount * 4];
            this.layerIndices = new int[planCount];
         }

         for (int rectangleIndex = 0; rectangleIndex < planCount; rectangleIndex++) {
            NameTags.Box box = this.batchedPlans.get(rectangleIndex).box();
            int offset = rectangleIndex * 4;
            this.layerRectangles[offset] = box.x();
            this.layerRectangles[offset + 1] = box.y();
            this.layerRectangles[offset + 2] = box.w();
            this.layerRectangles[offset + 3] = box.h();
         }

         int layerCount = sg.RectangleLayers.assignLayers(this.layerRectangles, planCount, this.layerIndices);
         this.plansByLayer.clear();

         for (int layerIndex = 0; layerIndex < layerCount; layerIndex++) {
            this.plansByLayer.add(new ArrayList<>());
         }

         for (int planIndex = 0; planIndex < planCount; planIndex++) {
            this.plansByLayer.get(this.layerIndices[planIndex]).add(this.batchedPlans.get(planIndex));
         }

         for (List<NameTags.Plan> layer : this.plansByLayer) {
            this.renderPlanBatch(layer);
         }

         for (NameTags.Plan hoverPlan : this.hoverPlans) {
            this.renderHoverPlan(hoverPlan);
         }
      }
   }

   private NameTags.Box getEffectiveHoverBox(Entry<UUID, NameTags.Box> entry) {
      NameTags.State state = this.statesByUuid.get(entry.getKey());
      return state != null && state.hoverBox != null ? state.hoverBox : entry.getValue();
   }

   private void drawNamePanel(
      float x,
      float y,
      float width,
      float height,
      float radius,
      int alphaByte
   ) {
      sg.ShaderGuiDrawing.RoundedPanel.draw(
         x,
         y,
         width,
         height,
         radius,
         ColorUtils.argb(255, 255, 255, Math.round(3 * alphaByte / NAME_FILL_ALPHA_NORMALIZER)),
         ColorUtils.argb(255, 255, 255, Math.round(5 * alphaByte / NAME_OUTLINE_ALPHA_NORMALIZER)),
         1.0F
      );
   }

   private void renderPlanBatch(List<NameTags.Plan> plans) {
      if (!plans.isEmpty()) {
         float panelRadius = BATCH_PANEL_RADIUS;
         float nameRadius = BATCH_NAME_RADIUS;
         float iconSize = BATCH_ICON_SIZE;
         float textSize = BATCH_TEXT_SIZE;
         int panelFill = this.theme.panelFill(255);
         int panelOutline = this.theme.panelOutline(255);
         int nameFill = ColorUtils.argb(255, 255, 255, 3);
         int nameOutline = ColorUtils.argb(255, 255, 255, 5);
         int materialTint = this.theme.materialTint(1.0F);
         if (materialTint != 0) {
            this.theme
               .renderMaterialRectangles(
                  panelRadius,
                  batch -> {
                     for (NameTags.Plan plan : plans) {
                        GuiTransform.pushScale(plan.cx(), plan.cy(), plan.scale());

                        try {
                           batch.drawRect(
                              plan.x(),
                              plan.y(),
                              plan.totalW(),
                              plan.totalH(),
                              materialTint
                           );
                        } finally {
                           GuiTransform.pop();
                        }
                     }
                  }
               );
         }

         sg.RoundedRectBatch.drawFill(
            panelRadius,
            batch -> {
               for (NameTags.Plan plan : plans) {
                  GuiTransform.pushScale(plan.cx(), plan.cy(), plan.scale());

                  try {
                     batch.drawRect(
                        plan.x(),
                        plan.y(),
                        plan.totalW(),
                        plan.totalH(),
                        panelFill
                     );
                  } finally {
                     GuiTransform.pop();
                  }
               }
            }
         );
         sg.RoundedRectBatch.drawOutline(
            panelRadius,
            BATCH_PANEL_OUTLINE_WIDTH,
            batch -> {
               for (NameTags.Plan plan : plans) {
                  GuiTransform.pushScale(plan.cx(), plan.cy(), plan.scale());

                  try {
                     batch.drawRect(
                        plan.x(),
                        plan.y(),
                        plan.totalW(),
                        plan.totalH(),
                        panelOutline
                     );
                  } finally {
                     GuiTransform.pop();
                  }
               }
            }
         );
         sg.RoundedRectBatch.drawFill(
            nameRadius,
            batch -> {
               for (NameTags.Plan plan : plans) {
                  GuiTransform.pushScale(plan.cx(), plan.cy(), plan.scale());

                  try {
                     batch.drawRect(
                        plan.boxX(),
                        plan.boxY(),
                        plan.boxW(),
                        plan.boxH(),
                        nameFill
                     );
                  } finally {
                     GuiTransform.pop();
                  }
               }
            }
         );
         sg.RoundedRectBatch.drawOutline(
            nameRadius,
            1.0F,
            batch -> {
               for (NameTags.Plan plan : plans) {
                  GuiTransform.pushScale(plan.cx(), plan.cy(), plan.scale());

                  try {
                     batch.drawRect(
                        plan.boxX(),
                        plan.boxY(),
                        plan.boxW(),
                        plan.boxH(),
                        nameOutline
                     );
                  } finally {
                     GuiTransform.pop();
                  }
               }
            }
         );
         FontRenderer iconFont = Fonts.ICONS_NEW.get(iconSize);
         iconFont.drawBatch(
            batch -> {
               for (NameTags.Plan plan : plans) {
                  GuiTransform.pushScale(plan.cx(), plan.cy(), plan.scale());

                  try {
                     int friendAlpha = Math.round(BATCH_FRIEND_ALPHA_SCALE * plan.friendV());
                     if (friendAlpha > 2) {
                        batch.drawString(
                           BATCH_FRIEND_GLYPH,
                           plan.contentX(),
                           plan.centerY() - this.friendIconHeight / 2.0F - this.friendIconTopOffset,
                           ColorUtils.argb(155, 219, 177, friendAlpha)
                        );
                     }

                     batch.drawString(
                        BATCH_HEALTH_GLYPH,
                        plan.hpIconX(),
                        plan.centerY() - this.healthIconHeight / 2.0F - this.healthIconTopOffset,
                        ColorUtils.withAlpha(plan.health().color(), 255)
                     );
                  } finally {
                     GuiTransform.pop();
                  }
               }
            }
         );
         FontRenderer textFont = Fonts.V8.get(textSize);
         textFont.drawBatch(
            batch -> {
               for (NameTags.Plan plan : plans) {
                  GuiTransform.pushScale(plan.cx(), plan.cy(), plan.scale());

                  try {
                     batch.drawComponent(
                        plan.name(),
                        plan.boxX() + NAME_PADDING.x,
                        plan.boxY() + NAME_PADDING.y,
                        this.theme.white(255)
                     );
                     plan.state()
                        .healthTextRenderer
                        .render(
                           batch,
                           Fonts.V8,
                           textSize,
                           plan.health().text(),
                           plan.hpX(),
                           plan.centerY(),
                           ColorUtils.withAlpha(plan.health().color(), 255)
                        );
                  } finally {
                     GuiTransform.pop();
                  }
               }
            }
         );
      }
   }

   private UUID findHoveredPlayerUuid(float mouseX, float mouseY) {
      return mc.player == null
         ? null
         : this.boxesByUuid
            .entrySet()
            .stream()
            .filter(
               entry -> this.getEffectiveHoverBox((Entry<UUID, NameTags.Box>)entry)
                  .contains(mouseX, mouseY)
            )
            .min(Comparator.comparingDouble(entry -> entry.getValue().player().distanceToSqr(mc.player)))
            .map(Entry::getKey)
            .orElse(null);
   }

   private NameTags.Box findClickedBox(float mouseX, float mouseY) {
      return mc.player == null
         ? null
         : this.boxesByUuid
            .values()
            .stream()
            .filter(box -> box.contains(mouseX, mouseY))
            .min(Comparator.comparingDouble(box -> box.player().distanceToSqr(mc.player)))
            .orElse(null);
   }

   private void drawTagPanel(
      float x,
      float y,
      float width,
      float height,
      float radius,
      int alphaByte
   ) {
      this.theme.drawMaterialPanel(x, y, width, height, radius, 1.0F);
      sg.ShaderGuiDrawing.RoundedPanel.draw(
         x,
         y,
         width,
         height,
         radius,
         this.theme.panelFill(alphaByte),
         this.theme.panelOutline(alphaByte),
         PANEL_OUTLINE_WIDTH
      );
   }

   private NameTags.Plan createPlan(
      Component name,
      Player player,
      float centerX,
      float centerY,
      float scale,
      float nameWidth
   ) {
      float iconSize = PLAN_ICON_SIZE;
      float textSize = PLAN_TEXT_SIZE;
      float panelRadius = PLAN_PANEL_RADIUS;
      float nameRadius = PLAN_NAME_RADIUS;
      Vector4f panelPadding = PANEL_PADDING;
      Vector4f namePadding = NAME_PADDING;
      Vector4f contentSpacing = CONTENT_SPACING;
      String addFriendText = ADD_FRIEND_ACTION;
      String removeFriendText = REMOVE_FRIEND_ACTION;
      NameTags.State state = this.statesByUuid.computeIfAbsent(player.getUUID(), uuid -> new NameTags.State());
      NameTags.Health health = this.getHealthLabel(player);
      boolean friend = this.getFriendManager().isFriend(player);
      state.friendAnimation.animateTo(friend ? 1.0F : 0.0F);
      NameTags.Box previousBox = this.boxesByUuid.get(player.getUUID());
      this.updateHoverState(player, state, previousBox);
      float friendProgress = state.friendAnimation.getValue();
      float hoverProgress = state.hoverAnimation.getValue();
      FontRenderer textFont = Fonts.V8.get(textSize);
      float friendWidth = this.friendIconWidth;
      float healthIconWidth = this.healthIconWidth;
      float healthTextWidth = state.healthTextRenderer
         .measureAnimatedWidth(Fonts.V8, textSize, health.text());
      float lineHeight = this.textLineHeight;
      float friendHeight = this.friendIconHeight;
      float healthIconHeight = this.healthIconHeight;
      float nameBoxWidth = namePadding.x + nameWidth + namePadding.z;
      float nameBoxHeight = namePadding.y + lineHeight + namePadding.w;
      float friendContentWidth = (friendWidth + contentSpacing.x) * friendProgress;
      float normalContentWidth = friendContentWidth
         + nameBoxWidth
         + contentSpacing.y
         + healthIconWidth
         + contentSpacing.z
         + healthTextWidth;
      float contentHeight = Math.max(
         nameBoxHeight,
         Math.max(friendHeight * friendProgress, Math.max(healthIconHeight, lineHeight))
      );
      state.action.setText(friend ? removeFriendText : addFriendText);
      float actionWidth = state.action.measureAnimatedWidth(textFont);
      float leftPadding = Mth.lerp(friendProgress, panelPadding.y, panelPadding.x);
      float contentWidth = Mth.lerp(hoverProgress, normalContentWidth, actionWidth);
      float totalWidth = leftPadding + contentWidth + panelPadding.z;
      float totalHeight = panelPadding.y + contentHeight + panelPadding.w;
      float x = centerX - totalWidth / 2.0F;
      float y = centerY - totalHeight - contentSpacing.w;
      NameTags.Box box = this.createScaledBox(
         player,
         x,
         y,
         totalWidth,
         totalHeight,
         centerX,
         centerY,
         scale
      );
      this.boxesByUuid.put(player.getUUID(), box);
      state.moveHoverBoxCenter(box);
      float contentX = x + leftPadding;
      float normalCenterY = y + panelPadding.y + contentHeight / 2.0F;
      float contentCenterY = normalCenterY + contentHeight * HOVER_CONTENT_SHIFT * hoverProgress;
      float nameBoxX = contentX + (this.friendIconWidth + contentSpacing.x) * friendProgress;
      float nameBoxY = contentCenterY - nameBoxHeight / 2.0F;
      float healthIconX = nameBoxX + nameBoxWidth + contentSpacing.y;
      float healthTextX = healthIconX + this.healthIconWidth + contentSpacing.z;
      return new NameTags.Plan(
         name,
         state,
         health,
         box,
         centerX,
         centerY,
         scale,
         x,
         y,
         totalWidth,
         totalHeight,
         contentX,
         contentCenterY,
         nameBoxX,
         nameBoxY,
         nameBoxWidth,
         nameBoxHeight,
         healthIconX,
         healthTextX,
         friendProgress,
         hoverProgress
      );
   }

   private NameTags.Health getHealthLabel(Player player) {
      if (player.isInvisible()) {
         return new NameTags.Health(UNKNOWN_HEALTH_TEXT, ColorUtils.argb(163, 163, 163, 255));
      }

      float[] health = ClientWorldUtils.getHealth(player);
      return new NameTags.Health(String.valueOf(Math.round(health[0])), ColorUtils.argb(246, 163, 159, 255));
   }

   private float getMouseX() {
      float coordinateDivisor = 2.0F;
      return (float)mc.mouseHandler.xpos() / coordinateDivisor;
   }

   private float getHalfScreenDimension(boolean horizontal) {
      float coordinateDivisor = 2.0F;
      return (horizontal ? mc.getWindow().getWidth() : mc.getWindow().getHeight()) / coordinateDivisor;
   }

   private void updateHoverState(Player player, NameTags.State state, NameTags.Box box) {
      boolean wasHovering = state.hoverAnimation.getTargetValue() > 0.0F;
      if (!this.isChatOpen()) {
         state.hoverBox = null;
         state.hoverAnimation.animateTo(0.0F);
      } else {
         boolean selected = player.getUUID().equals(this.hoveredPlayerUuid);
         if (!wasHovering && state.hoverBox == null && selected && box != null && !this.isLeftMouseDown()) {
            state.hoverBox = box;
         }

         boolean hovered = selected
            && state.hoverBox != null
            && state.hoverBox.contains(this.getMouseX(), this.getMouseY());
         state.hoverAnimation.animateTo(hovered ? 1.0F : 0.0F);
         if (!hovered && state.hoverAnimation.getValue() <= HOVER_RESET_THRESHOLD) {
            state.hoverBox = null;
         }
      }
   }

   private void drawNormalContent(
      Component name,
      NameTags.State state,
      NameTags.Health health,
      float contentX,
      float centerY,
      float nameBoxWidth,
      float nameBoxHeight,
      Vector4f namePadding,
      Vector4f contentSpacing,
      float iconSize,
      float textSize,
      float nameRadius,
      int alphaByte
   ) {
      if (alphaByte > 2) {
         FontRenderer iconFont = Fonts.ICONS_NEW.get(iconSize);
         FontRenderer textFont = Fonts.V8.get(textSize);
         float friendProgress = state.friendAnimation.getValue();
         float friendWidth = iconFont.stringWidth(FRIEND_WIDTH_GLYPH);
         float friendHeight = iconFont.visualHeight(FRIEND_HEIGHT_GLYPH);
         float nameBoxX = contentX + (friendWidth + contentSpacing.x) * friendProgress;
         float nameBoxY = centerY - nameBoxHeight / 2.0F;
         float healthIconX = nameBoxX + nameBoxWidth + contentSpacing.y;
         float healthTextX = healthIconX + iconFont.stringWidth(HEALTH_WIDTH_GLYPH) + contentSpacing.z;
         int friendAlpha = Math.round(alphaByte * friendProgress);
         iconFont.drawString(
            FRIEND_DRAW_GLYPH,
            contentX,
            centerY - friendHeight / 2.0F - iconFont.visualTop(FRIEND_TOP_GLYPH),
            ColorUtils.argb(155, 219, 177, friendAlpha)
         );
         this.drawNamePanel(
            nameBoxX,
            nameBoxY,
            nameBoxWidth,
            nameBoxHeight,
            nameRadius,
            alphaByte
         );
         textFont.drawComponent(
            name,
            nameBoxX + namePadding.x,
            nameBoxY + namePadding.y,
            this.theme.white(alphaByte)
         );
         float healthIconHeight = iconFont.visualHeight(HEALTH_HEIGHT_GLYPH);
         iconFont.drawString(
            HEALTH_DRAW_GLYPH,
            healthIconX,
            centerY - healthIconHeight / 2.0F - iconFont.visualTop(HEALTH_TOP_GLYPH),
            ColorUtils.withAlpha(health.color(), alphaByte)
         );
         state.healthTextRenderer
            .draw(
               Fonts.V8,
               textSize,
               health.text(),
               healthTextX,
               centerY,
               ColorUtils.withAlpha(health.color(), alphaByte)
            );
      }
   }

   public NameTags() {
      super(MODULE_NAME, Category.Render, -1);
      this.privileges = new BooleanSetting(PRIVILEGES_LABEL, true);
      this.optimization = new BooleanSetting(OPTIMIZATION_LABEL, true);
      this.hideFriendNames = new BooleanSetting(HIDE_FRIEND_NAMES_LABEL, true).withDescription(HIDE_FRIEND_NAMES_DESCRIPTION);
      this.hideBots = new BooleanSetting(HIDE_BOTS_LABEL, true).withDescription(HIDE_BOTS_DESCRIPTION);
      this.theme = new ThemeRenderer();
      this.panelRenderer = new sg.ExpandablePanelRenderer(this.theme);
      this.visiblePlayers = new ArrayList<>();
      this.statesByUuid = new HashMap<>();
      this.boxesByUuid = new HashMap<>();
      this.projection = new Matrix4f();
      this.projectionPosition = new Vector3f();
      this.projectionClip = new Vector4f();
      this.seenUuids = new HashSet<>();
      this.batchedPlans = new ArrayList<>();
      this.plansByLayer = new ArrayList<>();
      this.layerRectangles = new float[256];
      this.layerIndices = new int[64];
      this.hoverPlans = new ArrayList<>();
      this.cullingPosition = new Vector3f();
      this.cullingClip = new Vector4f();
      this.cullingRotation = new Quaternionf();
      this.cameraPosition = Vec3.ZERO;
      this.inverseCameraRotation = new Quaternionf();
      this.halfScreenWidth = 1.0F;
      this.halfScreenHeight = 1.0F;
      this.addSettings(this.privileges, this.optimization, this.hideFriendNames, this.hideBots);
      this.addSearchAliases(NAMETAG_SEARCH_ALIAS, NICKNAME_SEARCH_ALIAS, PLAYER_SEARCH_ALIAS, RENDER_SEARCH_ALIAS);
   }

   private void queuePlayerPlan(Player player) {
      Vec3 screenPosition = this.projectPlayerHead(player);
      if (screenPosition == null) {
         NameTags.State state = this.statesByUuid.get(player.getUUID());
         if (state != null) {
            state.resetHover();
         }

         this.boxesByUuid.remove(player.getUUID());
      } else {
         Component name = this.getDisplayName(player, this.getFriendManager().isFriend(player));
         float nameWidth = Fonts.V8.get(NAME_FONT_SIZE).componentWidth(name);
         NameTags.Plan plan = this.createPlan(
            name,
            player,
            (float)screenPosition.x,
            (float)screenPosition.y,
            nameWidth <= 0.0F ? 1.0F : NONEMPTY_NAME_SCALE,
            nameWidth
         );
         if (plan.hover() > HOVER_PLAN_THRESHOLD) {
            this.hoverPlans.add(plan);
         } else {
            this.batchedPlans.add(plan);
         }
      }
   }

   private Vec3 projectPlayerHead(Player player) {
      double x = Mth.lerp(this.renderPartialTick, player.xOld, player.getX());
      double y = Mth.lerp(this.renderPartialTick, player.yOld, player.getY()) + player.getBbHeight();
      double z = Mth.lerp(this.renderPartialTick, player.zOld, player.getZ());
      Vector3f relativePosition = this.projectionPosition
         .set((float)(x - this.cameraPosition.x), (float)(y - this.cameraPosition.y), (float)(z - this.cameraPosition.z));
      this.inverseCameraRotation.transform(relativePosition);
      Vector4f clipPosition = this.projection.transform(this.projectionClip.set(relativePosition, 1.0F));
      if (clipPosition.w <= MIN_CLIP_W) {
         return null;
      }

      float screenX = (clipPosition.x / clipPosition.w + 1.0F) * this.halfScreenWidth / 2.0F;
      float screenY = (1.0F - clipPosition.y / clipPosition.w) * this.halfScreenHeight / 2.0F;
      return !(screenX < SCREEN_LEFT_MARGIN)
            && !(screenY < SCREEN_TOP_MARGIN)
            && !(screenX > this.halfScreenWidth + SCREEN_RIGHT_MARGIN)
            && !(screenY > this.halfScreenHeight + SCREEN_BOTTOM_MARGIN)
         ? new Vec3(screenX, screenY, clipPosition.z / clipPosition.w)
         : null;
   }

   @Subscribe
   public void onOverlayRender(RenderEvent.HudRenderEvent.PostCameraOverlayRenderEvent event) {
      if (mc.level != null && mc.player != null && !this.visiblePlayers.isEmpty()) {
         Camera camera = mc.gameRenderer.getMainCamera();
         this.cameraPosition = camera.getPosition();
         this.inverseCameraRotation.set(camera.rotation()).conjugate();
         this.halfScreenWidth = this.getHalfScreenDimension(true);
         this.halfScreenHeight = this.getHalfScreenDimension(false);
         this.theme.updateMaterialStyle(1.0F);
         this.hoveredPlayerUuid = this.isChatOpen() ? this.findHoveredPlayerUuid(this.getMouseX(), this.getMouseY()) : null;
         FontRenderer iconFont = Fonts.ICONS_NEW.get(MEASURE_ICON_SIZE);
         FontRenderer textFont = Fonts.V8.get(MEASURE_TEXT_SIZE);
         this.friendIconWidth = iconFont.stringWidth(MEASURE_FRIEND_WIDTH_GLYPH);
         this.healthIconWidth = iconFont.stringWidth(MEASURE_HEALTH_WIDTH_GLYPH);
         this.friendIconHeight = iconFont.visualHeight(MEASURE_FRIEND_HEIGHT_GLYPH);
         this.healthIconHeight = iconFont.visualHeight(MEASURE_HEALTH_HEIGHT_GLYPH);
         this.friendIconTopOffset = iconFont.visualTop(MEASURE_FRIEND_TOP_GLYPH);
         this.healthIconTopOffset = iconFont.visualTop(MEASURE_HEALTH_TOP_GLYPH);
         this.textLineHeight = textFont.fontHeight();
         this.batchedPlans.clear();
         this.hoverPlans.clear();
         this.visiblePlayers.forEach(this::queuePlayerPlan);
         this.renderPlans();
         this.seenUuids.clear();

         for (Player player : this.visiblePlayers) {
            this.seenUuids.add(player.getUUID());
         }

         this.statesByUuid.keySet().removeIf(uuid -> !this.seenUuids.contains(uuid));
         this.boxesByUuid.keySet().removeIf(uuid -> !this.seenUuids.contains(uuid));
      } else {
         this.boxesByUuid.clear();
         this.statesByUuid.values().forEach(NameTags.State::resetHover);
      }
   }

   private boolean isLeftMouseDown() {
      return GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), 0) == 1;
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (mc.level != null && mc.player != null) {
         this.renderPartialTick = event.getPartialTick();
         this.projection.set(event.getProjectionMatrix());
         this.projectionReady = true;
         this.frustum = new Frustum(event.getPoseStack().last().pose(), this.projection);
         this.frustum.prepare(event.getCameraX(), event.getCameraY(), event.getCameraZ());
         Vec3 cameraPosition = mc.gameRenderer.getMainCamera().getPosition();
         this.visiblePlayers.clear();
         mc.level.players().forEach(player -> {
            if (this.shouldRenderPlayer(player, cameraPosition)) {
               this.visiblePlayers.add(player);
            }
         });
      }
   }

   private void renderHoverPlan(NameTags.Plan plan) {
      float panelRadius = INDIVIDUAL_PANEL_RADIUS;
      float nameRadius = INDIVIDUAL_NAME_RADIUS;
      float iconSize = INDIVIDUAL_ICON_SIZE;
      float textSize = INDIVIDUAL_TEXT_SIZE;
      FontRenderer textFont = Fonts.V8.get(textSize);
      float hoverProgress = plan.hover();
      GuiTransform.pushScale(plan.cx(), plan.cy(), plan.scale());

      try {
         this.drawTagPanel(
            plan.x(),
            plan.y(),
            plan.totalW(),
            plan.totalH(),
            panelRadius,
            255
         );
         this.panelRenderer.clipTransformedRect(plan.x(), plan.y(), plan.totalW(), plan.totalH());
         this.drawNormalContent(
            plan.name(),
            plan.state(),
            plan.health(),
            plan.contentX(),
            plan.centerY(),
            plan.boxW(),
            plan.boxH(),
            NAME_PADDING,
            CONTENT_SPACING,
            iconSize,
            textSize,
            nameRadius,
            Math.round(NORMAL_CONTENT_ALPHA_SCALE * (1.0F - hoverProgress))
         );
         int actionAlpha = Math.round(ACTION_ALPHA_SCALE * hoverProgress);
         if (actionAlpha > 2) {
            float actionYOffset = (plan.totalH() - PANEL_PADDING.y - PANEL_PADDING.w) * HOVER_ACTION_SHIFT;
            plan.state()
               .action
               .draw(
                  plan.x() + plan.totalW() / 2.0F,
                  plan.centerY() - actionYOffset,
                  textFont,
                  this.theme.white(actionAlpha)
               );
         }

         this.panelRenderer.clearScissor();
      } finally {
         GuiTransform.pop();
      }
   }

   private Component getDisplayName(Player player, boolean friend) {
      if (this.hideFriendNames.getValue() && friend) {
         return HIDDEN_FRIEND_NAME;
      }

      if (!this.privileges.getValue()) {
         return Component.literal(player.getName().getString());
      }

      PlayerInfo playerInfo = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(player.getUUID());
      return playerInfo != null && playerInfo.getTabListDisplayName() != null
         ? playerInfo.getTabListDisplayName()
         : player.getDisplayName();
   }

   private static class Action {
      private final Animation transitionAnimation;
      private String previousText;
      private String currentText;
      private static final long TRANSITION_DURATION_MILLIS = 240L;
      private static final float TRANSITION_DISTANCE = 5.0F;

      private void draw(float centerX, float centerY, FontRenderer font, int color) {
         if (ColorUtils.alpha(color) > 2) {
            float transitionProgress = this.transitionAnimation.getValue();
            float transitionDistance = TRANSITION_DISTANCE;
            this.drawCenteredText(
               this.previousText,
               centerX,
               centerY + transitionDistance * transitionProgress,
               font,
               ColorUtils.withAlpha(color, Math.round(ColorUtils.alpha(color) * (1.0F - transitionProgress)))
            );
            this.drawCenteredText(
               this.currentText,
               centerX,
               centerY - transitionDistance * (1.0F - transitionProgress),
               font,
               ColorUtils.withAlpha(color, Math.round(ColorUtils.alpha(color) * transitionProgress))
            );
         }
      }

      private void setText(String text) {
         if (this.currentText.isEmpty()) {
            this.previousText = this.currentText = text;
            this.transitionAnimation.snapTo(1.0F);
         } else if (!this.currentText.equals(text)) {
            this.previousText = this.currentText;
            this.currentText = text;
            this.transitionAnimation.snapTo(0.0F);
         }

         this.transitionAnimation.animateTo(1.0F);
      }

      private float measureAnimatedWidth(FontRenderer font) {
         return Mth.lerp(this.transitionAnimation.getValue(), font.stringWidth(this.previousText), font.stringWidth(this.currentText));
      }

      private Action() {
         this.transitionAnimation = new Animation(Easing.CUBIC_OUT, TRANSITION_DURATION_MILLIS);
         this.previousText = "";
         this.currentText = "";
      }

      private void drawCenteredText(
         String text,
         float centerX,
         float centerY,
         FontRenderer font,
         int color
      ) {
         if (!text.isEmpty() && ColorUtils.alpha(color) > 2) {
            font.drawString(
               text,
               centerX - font.stringWidth(text) / 2.0F,
               centerY - font.fontHeight() / 2.0F,
               color
            );
         }
      }
   }

   private record Box(Player player, float x, float y, float w, float h) {
      private float cy() {
         return this.y + this.h / 2.0F;
      }

      private boolean contains(float mouseX, float mouseY) {
         return mouseX >= this.x
            && mouseY >= this.y
            && mouseX <= this.x + this.w
            && mouseY <= this.y + this.h;
      }

      private float cx() {
         return this.x + this.w / 2.0F;
      }

      private NameTags.Box moveCenter(float centerX, float centerY) {
         return new NameTags.Box(this.player, centerX - this.w / 2.0F, centerY - this.h / 2.0F, this.w, this.h);
      }
   }

   private record Health(String text, int color) {
   }

   private record Plan(
      Component name,
      NameTags.State state,
      NameTags.Health health,
      NameTags.Box box,
      float cx,
      float cy,
      float scale,
      float x,
      float y,
      float totalW,
      float totalH,
      float contentX,
      float centerY,
      float boxX,
      float boxY,
      float boxW,
      float boxH,
      float hpIconX,
      float hpX,
      float friendV,
      float hover
   ) {
   }

   private static class State {
      private final Animation friendAnimation;
      private final Animation hoverAnimation;
      private final sg.RollingTextRenderer healthTextRenderer;
      private final NameTags.Action action;
      private NameTags.Box hoverBox;
      private static final long FRIEND_DURATION_MILLIS = 240L;
      private static final long HOVER_DURATION_MILLIS = 220L;
      private static final long HEALTH_TRANSITION_DURATION_MILLIS = 240L;
      private static final float HEALTH_TRANSITION_DISTANCE = 5.0F;

      private void moveHoverBoxCenter(NameTags.Box box) {
         if (this.hoverBox != null) {
            this.hoverBox = this.hoverBox.moveCenter(box.cx(), box.cy());
         }
      }

      private void resetHover() {
         this.hoverBox = null;
         this.hoverAnimation.snapTo(0.0F);
      }

      private State() {
         this.friendAnimation = new Animation(Easing.CUBIC_OUT, FRIEND_DURATION_MILLIS);
         this.hoverAnimation = new Animation(Easing.CUBIC_OUT, HOVER_DURATION_MILLIS);
         this.healthTextRenderer = new sg.RollingTextRenderer(Easing.CUBIC_OUT, HEALTH_TRANSITION_DURATION_MILLIS, HEALTH_TRANSITION_DISTANCE);
         this.action = new NameTags.Action();
      }
   }
}
