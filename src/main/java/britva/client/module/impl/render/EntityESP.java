package britva.client.module.impl.render;

import britva.client.BritvaClient;
import britva.client.event.Subscribe;
import britva.client.event.impl.RenderEvent;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import britva.client.setting.BooleanSetting;
import britva.client.setting.ModeSetting;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.SliderSetting;
import britva.client.util.world.ClientWorldUtils;
import it.unimi.dsi.fastutil.ints.Int2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2FloatOpenHashMap;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import sg.LazyValue;
import sg.RenderEffectSettings;

public class EntityESP extends Module {
   public static sg.LazyValue<EntityESP> INSTANCE = sg.LazyValue.of(() -> Module.getModule(EntityESP.class));
   public ModeSetting viewMode;
   public ModeSetting boxMode;
   public SliderSetting boxThickness;
   public final BooleanSetting throughWalls;
   public final SliderSetting opacity;
   public final SliderSetting dashSpeed;
   public ModeSetting healthBarMode;
   public MultiSelectSetting entityTypes;
   private static final int OUTLINE_COLOR = ColorUtils.rgb(0, 0, 0);
   private static final int LOW_HEALTH_COLOR = ColorUtils.rgb(255, 0, 0);
   private static final int FULL_HEALTH_COLOR = ColorUtils.rgb(0, 255, 0);
   private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   };
   private final Matrix4f projection;
   private final Quaternionf inverseCameraRotation;
   private final Vector3f cameraVector;
   private final Vector4f clipVector;
   private final int[] themeColors;
   private final int[] friendColors;
   private final Int2FloatOpenHashMap healthRatiosByEntity;
   private final Int2BooleanOpenHashMap friendFlagsByEntity;
   private Vec3 cameraPosition;
   private Frustum frustum;
   private float renderPartialTick;
   private float screenWidth;
   private float screenHeight;
   private int lineThicknessPixels;
   private int healthBarGapPixels;
   private int cachedTick;
   private boolean drawSquare;
   private boolean drawCorners;
   private boolean themeHealthColor;
   private boolean drawHealthBar;
   private boolean is2DView;
   private boolean showPlayers;
   private boolean showMonsters;
   private boolean showFriends;
   private boolean showAnimals;
   private boolean showVillagers;
   private boolean showUnarmored;
   private boolean showItems;
   private static final String MODULE_NAME = "EntityESP";
   private static final String MODULE_DESCRIPTION = "Подсвечивает сущностей через стены, упрощая их обнаружение";
   private static final String VIEW_MODE_LABEL = "Вид";
   private static final String DEFAULT_VIEW_MODE = "2D";
   private static final String VIEW_2D_OPTION = "2D";
   private static final String VIEW_3D_OPTION = "3D";
   private static final String BOX_MODE_LABEL = "Режим";
   private static final String DEFAULT_BOX_MODE = "Квадрат";
   private static final String BOX_DISABLED_OPTION = "Отключено";
   private static final String BOX_SQUARE_OPTION = "Квадрат";
   private static final String BOX_CORNERS_OPTION = "Углы";
   private static final String BOX_THICKNESS_LABEL = "Толщина";
   private static final float DEFAULT_BOX_THICKNESS = 0.5F;
   private static final float MIN_BOX_THICKNESS = 0.5F;
   private static final float MAX_BOX_THICKNESS = 0.7F;
   private static final float BOX_THICKNESS_STEP = 0.05F;
   private static final String THROUGH_WALLS_LABEL = "Сквозь стены";
   private static final String OPACITY_LABEL = "Прозрачность";
   private static final float DEFAULT_OPACITY = 0.9F;
   private static final float MIN_OPACITY = 0.05F;
   private static final float OPACITY_STEP = 0.05F;
   private static final String DASH_SPEED_LABEL = "Бег пунктира";
   private static final float DEFAULT_DASH_SPEED = 0.5F;
   private static final float DASH_SPEED_STEP = 0.1F;
   private static final String HEALTH_BAR_LABEL = "Бар здоровья";
   private static final String DEFAULT_HEALTH_BAR = "Состояние здоровья";
   private static final String HEALTH_DISABLED_OPTION = "Отключен";
   private static final String HEALTH_STATE_OPTION = "Состояние здоровья";
   private static final String HEALTH_THEME_OPTION = "Клиентский";
   private static final String ENTITY_TYPES_LABEL = "Отображать";
   private static final String PLAYERS_OPTION = "Игроков";
   private static final String MONSTERS_OPTION = "Монстров";
   private static final String FRIENDS_OPTION = "Друзей";
   private static final String ANIMALS_OPTION = "Животных";
   private static final String VILLAGERS_OPTION = "Жителей";
   private static final String UNARMORED_OPTION = "Голых";
   private static final String ITEMS_OPTION = "Предметы";
   private static final String RUSSIAN_ESP_SEARCH_ALIAS = "есп";
   private static final String ESP_SEARCH_ALIAS = "esp";
   private static final String BOX_SEARCH_ALIAS = "рамка";
   private static final String ENTITIES_SEARCH_ALIAS = "сущности";
   private static final String HP_SEARCH_ALIAS = "хп";
   private static final String HEALTH_SEARCH_ALIAS = "здоровье";
   private static final float MISSING_HEALTH_RATIO = -1.0F;
   private static final String DEFAULT_PLAYERS_OPTION = "Игроков";
   private static final String DEFAULT_ITEMS_OPTION = "Предметы";
   private static final String EMPTY_3D_VIEW_OPTION = "3D";
   private static final String EMPTY_BOX_DISABLED_OPTION = "Отключено";
   private static final String EMPTY_HEALTH_DISABLED_OPTION = "Отключен";
   private static final String ACTIVE_PLAYERS_OPTION = "Игроков";
   private static final String ACTIVE_UNARMORED_OPTION = "Голых";
   private static final String ACTIVE_FRIENDS_OPTION = "Друзей";
   private static final String NON_PLAYER_MONSTERS_OPTION = "Монстров";
   private static final String NON_PLAYER_ANIMALS_OPTION = "Животных";
   private static final String NON_PLAYER_VILLAGERS_OPTION = "Жителей";
   private static final String NON_PLAYER_ITEMS_OPTION = "Предметы";
   private static final String ACTIVE_3D_VIEW_OPTION = "3D";
   private static final String FRAME_2D_VIEW_OPTION = "2D";
   private static final String FRAME_SQUARE_OPTION = "Квадрат";
   private static final String FRAME_CORNERS_OPTION = "Углы";
   private static final String FRAME_HEALTH_THEME_OPTION = "Клиентский";
   private static final String FRAME_HEALTH_DISABLED_OPTION = "Отключен";
   private static final double CROUCHING_TOP_INSET = 0.1;
   private static final double STANDING_TOP_INSET = 0.2;
   private static final double MIN_INSET_HEIGHT_SCALE = 2.0;
   private static final float INITIAL_MIN_SCREEN_X = Float.MAX_VALUE;
   private static final float INITIAL_MIN_SCREEN_Y = Float.MAX_VALUE;
   private static final float INITIAL_MAX_SCREEN_X = -Float.MAX_VALUE;
   private static final float INITIAL_MAX_SCREEN_Y = -Float.MAX_VALUE;
   private static final float MIN_CLIP_W = 0.05F;
   private static final float GRADIENT_ALPHA_SCALE = 0.5F;
   private static final float SECOND_GRADIENT_PROGRESS = 0.34F;
   private static final float FOURTH_GRADIENT_PROGRESS = 0.67F;
   private static final float CORNER_LENGTH_SCALE = 0.25F;
   private static final float HEALTH_BOTTOM_ALPHA_SCALE = 0.6F;
   private static final String CACHED_PLAYERS_OPTION = "Игроков";
   private static final String CACHED_MONSTERS_OPTION = "Монстров";
   private static final String CACHED_FRIENDS_OPTION = "Друзей";
   private static final String CACHED_ANIMALS_OPTION = "Животных";
   private static final String CACHED_VILLAGERS_OPTION = "Жителей";
   private static final String CACHED_UNARMORED_OPTION = "Голых";
   private static final String CACHED_ITEMS_OPTION = "Предметы";
   private static final String HEALTH_VISIBILITY_VIEW_OPTION = "2D";
   private static final String DASH_VISIBILITY_VIEW_OPTION = "3D";
   private static final String OPACITY_VISIBILITY_VIEW_OPTION = "3D";
   private static final String WALL_VISIBILITY_VIEW_OPTION = "3D";
   private static final String THICKNESS_VISIBILITY_VIEW_OPTION = "2D";
   private static final String THICKNESS_DISABLED_OPTION = "Отключено";
   private static final String BOX_VISIBILITY_VIEW_OPTION = "2D";

   private boolean isUnarmored(Player player) {
      for (EquipmentSlot slot : ARMOR_SLOTS) {
         if (!player.getItemBySlot(slot).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   private boolean isFriend(Player player) {
      int entityId = player.getId();
      if (this.friendFlagsByEntity.containsKey(entityId)) {
         return this.friendFlagsByEntity.get(entityId);
      }

      boolean friend = BritvaClient.getInstance().getFriendManager().isFriend(player);
      this.friendFlagsByEntity.put(entityId, friend);
      return friend;
   }

   private EntityESP.Rect projectEntityBounds(Entity entity) {
      AABB box = entity.getBoundingBox();
      double interpolationX = Mth.lerp(this.renderPartialTick, entity.xOld, entity.getX()) - entity.getX();
      double interpolationY = Mth.lerp(this.renderPartialTick, entity.yOld, entity.getY()) - entity.getY();
      double interpolationZ = Mth.lerp(this.renderPartialTick, entity.zOld, entity.getZ()) - entity.getZ();
      double topInset = entity.isCrouching() ? CROUCHING_TOP_INSET : STANDING_TOP_INSET;
      if (box.getYsize() <= topInset * MIN_INSET_HEIGHT_SCALE) {
         topInset = 0.0;
      }

      double minX = box.minX + interpolationX;
      double maxX = box.maxX + interpolationX;
      double minY = box.minY + interpolationY;
      double maxY = box.maxY + interpolationY - topInset;
      double minZ = box.minZ + interpolationZ;
      double maxZ = box.maxZ + interpolationZ;
      float minScreenX = INITIAL_MIN_SCREEN_X;
      float minScreenY = INITIAL_MIN_SCREEN_Y;
      float maxScreenX = INITIAL_MAX_SCREEN_X;
      float maxScreenY = INITIAL_MAX_SCREEN_Y;

      for (int cornerIndex = 0; cornerIndex < 8; cornerIndex++) {
         double cornerX = (cornerIndex & 1) == 0 ? minX : maxX;
         double cornerY = (cornerIndex & 2) == 0 ? minY : maxY;
         double cornerZ = (cornerIndex & 4) == 0 ? minZ : maxZ;
         this.cameraVector
            .set(
               (float)(cornerX - this.cameraPosition.x),
               (float)(cornerY - this.cameraPosition.y),
               (float)(cornerZ - this.cameraPosition.z)
            );
         this.inverseCameraRotation.transform(this.cameraVector);
         this.clipVector.set(this.cameraVector.x, this.cameraVector.y, this.cameraVector.z, 1.0F);
         this.projection.transform(this.clipVector);
         if (this.clipVector.w <= MIN_CLIP_W) {
            return null;
         }

         float screenX = (this.clipVector.x / this.clipVector.w + 1.0F) * this.screenWidth / 2.0F;
         float screenY = (1.0F - this.clipVector.y / this.clipVector.w) * this.screenHeight / 2.0F;
         if (screenX < minScreenX) {
            minScreenX = screenX;
         }

         if (screenY < minScreenY) {
            minScreenY = screenY;
         }

         if (screenX > maxScreenX) {
            maxScreenX = screenX;
         }

         if (screenY > maxScreenY) {
            maxScreenY = screenY;
         }
      }

      int left = Math.round(minScreenX);
      int top = Math.round(minScreenY);
      int right = Math.round(maxScreenX);
      int bottom = Math.round(maxScreenY);
      return right - left > this.lineThicknessPixels * 2
            && bottom - top > this.lineThicknessPixels * 2
         ? new EntityESP.Rect(left, top, right, bottom)
         : null;
   }

   private void renderSquare(GuiGraphics graphics, EntityESP.Rect bounds, int[] colors) {
      int thickness = this.lineThicknessPixels;
      this.renderOutline(
         graphics,
         bounds.x1() - thickness,
         bounds.y1() - thickness,
         bounds.x2() + thickness,
         bounds.y2() + thickness,
         thickness
      );
      this.renderOutline(
         graphics,
         bounds.x1() + thickness,
         bounds.y1() + thickness,
         bounds.x2() - thickness,
         bounds.y2() - thickness,
         thickness
      );
      graphics.fillGradient(
         bounds.x1(),
         bounds.y1(),
         bounds.x2(),
         bounds.y1() + thickness,
         colors[2],
         colors[1]
      );
      graphics.fillGradient(
         bounds.x1(),
         bounds.y2() - thickness,
         bounds.x2(),
         bounds.y2(),
         colors[3],
         colors[0]
      );
      graphics.fillGradient(
         bounds.x1(),
         bounds.y1(),
         bounds.x1() + thickness,
         bounds.y2(),
         colors[1],
         colors[0]
      );
      graphics.fillGradient(
         bounds.x2() - thickness,
         bounds.y1(),
         bounds.x2(),
         bounds.y2(),
         colors[2],
         colors[3]
      );
   }

   private boolean hasSelectedNonPlayerTypes() {
      return this.entityTypes.isSelected(NON_PLAYER_MONSTERS_OPTION) || this.entityTypes.isSelected(NON_PLAYER_ANIMALS_OPTION) || this.entityTypes.isSelected(NON_PLAYER_VILLAGERS_OPTION) || this.entityTypes.isSelected(NON_PLAYER_ITEMS_OPTION);
   }

   private void renderOutlinedRect(
      GuiGraphics graphics,
      int left,
      int top,
      int right,
      int bottom,
      int color
   ) {
      graphics.fill(
         left - this.lineThicknessPixels, top - this.lineThicknessPixels, right + this.lineThicknessPixels, bottom + this.lineThicknessPixels, OUTLINE_COLOR
      );
      graphics.fill(left, top, right, bottom, color);
   }

   @Subscribe
   public void onOverlayRender(RenderEvent.HudRenderEvent.PostCameraOverlayRenderEvent event) {
      if (this.frustum != null && mc.level != null && mc.player != null) {
         if (!this.isRenderEmpty()) {
            this.prepareOverlayFrame();
            GuiGraphics graphics = event.getGraphics();
            EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
            float guiScale = (float)window.getGuiScale();
            graphics.pose().pushPose();
            graphics.pose().scale(1.0F / guiScale, 1.0F / guiScale, 1.0F);

            try {
               for (Entity entity : mc.level.entitiesForRendering()) {
                  if (entity != mc.player && entity.isAlive()) {
                     boolean friend = entity instanceof Player player
                        && this.isFriend(player);
                     if (this.shouldRenderEntity(entity, friend)
                        && dispatcher.shouldRender(entity, this.frustum, this.cameraPosition.x, this.cameraPosition.y, this.cameraPosition.z)) {
                        EntityESP.Rect bounds = this.projectEntityBounds(entity);
                        if (bounds != null) {
                           int[] colors = friend ? this.friendColors : this.themeColors;
                           if (this.drawSquare) {
                              this.renderSquare(graphics, bounds, colors);
                           } else if (this.drawCorners) {
                              this.renderCorners(graphics, bounds, colors);
                           }

                           if (this.drawHealthBar && entity instanceof LivingEntity livingEntity) {
                              this.renderHealthBar(graphics, livingEntity, bounds);
                           }
                        }
                     }
                  }
               }
            } finally {
               graphics.pose().popPose();
               graphics.flush();
            }
         }
      }
   }

   private void renderOutline(
      GuiGraphics graphics,
      int left,
      int top,
      int right,
      int bottom,
      int thickness
   ) {
      graphics.fill(
         left, top, right, top + thickness, OUTLINE_COLOR
      );
      graphics.fill(
         left, bottom - thickness, right, bottom, OUTLINE_COLOR
      );
      graphics.fill(
         left,
         top + thickness,
         left + thickness,
         bottom - thickness,
         OUTLINE_COLOR
      );
      graphics.fill(
         right - thickness,
         top + thickness,
         right,
         bottom - thickness,
         OUTLINE_COLOR
      );
   }

   private void updateTickCache() {
      int tick = mc.player.tickCount;
      if (tick != this.cachedTick) {
         this.healthRatiosByEntity.clear();
         this.friendFlagsByEntity.clear();
         this.cachedTick = tick;
         this.showPlayers = this.entityTypes.isSelected(CACHED_PLAYERS_OPTION);
         this.showMonsters = this.entityTypes.isSelected(CACHED_MONSTERS_OPTION);
         this.showFriends = this.entityTypes.isSelected(CACHED_FRIENDS_OPTION);
         this.showAnimals = this.entityTypes.isSelected(CACHED_ANIMALS_OPTION);
         this.showVillagers = this.entityTypes.isSelected(CACHED_VILLAGERS_OPTION);
         this.showUnarmored = this.entityTypes.isSelected(CACHED_UNARMORED_OPTION);
         this.showItems = this.entityTypes.isSelected(CACHED_ITEMS_OPTION);
      }
   }

   private void renderHealthBar(GuiGraphics graphics, LivingEntity entity, EntityESP.Rect bounds) {
      float healthRatio = this.getHealthRatio(entity);
      int right = bounds.x1() - this.healthBarGapPixels;
      int left = right - this.lineThicknessPixels;
      int filledHeight = Math.round(bounds.height() * healthRatio);
      int color = this.themeHealthColor ? this.themeColors[0] : ColorUtils.lerp(LOW_HEALTH_COLOR, FULL_HEALTH_COLOR, healthRatio);
      graphics.fill(
         left - this.lineThicknessPixels,
         bounds.y1() - this.lineThicknessPixels,
         right + this.lineThicknessPixels,
         bounds.y2() + this.lineThicknessPixels,
         OUTLINE_COLOR
      );
      if (filledHeight > 0) {
         graphics.fillGradient(
            left,
            bounds.y2() - filledHeight,
            right,
            bounds.y2(),
            color,
            ColorUtils.multiplyAlpha(color, HEALTH_BOTTOM_ALPHA_SCALE)
         );
      }
   }

   public EntityESP() {
      super(MODULE_NAME, Category.Render, -1, MODULE_DESCRIPTION);
      this.viewMode = new ModeSetting(VIEW_MODE_LABEL, DEFAULT_VIEW_MODE, VIEW_2D_OPTION, VIEW_3D_OPTION);
      this.boxMode = new ModeSetting(BOX_MODE_LABEL, DEFAULT_BOX_MODE, BOX_DISABLED_OPTION, BOX_SQUARE_OPTION, BOX_CORNERS_OPTION).visibleWhen(() -> this.viewMode.isSelected(BOX_VISIBILITY_VIEW_OPTION));
      this.boxThickness = new SliderSetting(BOX_THICKNESS_LABEL, DEFAULT_BOX_THICKNESS, MIN_BOX_THICKNESS, MAX_BOX_THICKNESS, BOX_THICKNESS_STEP).visibleWhen(() -> this.viewMode.isSelected(THICKNESS_VISIBILITY_VIEW_OPTION) && !this.boxMode.isSelected(THICKNESS_DISABLED_OPTION));
      this.throughWalls = new BooleanSetting(THROUGH_WALLS_LABEL, true).visibleWhen(() -> this.viewMode.isSelected(WALL_VISIBILITY_VIEW_OPTION));
      this.opacity = new SliderSetting(OPACITY_LABEL, DEFAULT_OPACITY, MIN_OPACITY, 1.0F, OPACITY_STEP).visibleWhen(() -> this.viewMode.isSelected(OPACITY_VISIBILITY_VIEW_OPTION));
      this.dashSpeed = new SliderSetting(DASH_SPEED_LABEL, DEFAULT_DASH_SPEED, 0.0F, 1.0F, DASH_SPEED_STEP).visibleWhen(() -> this.viewMode.isSelected(DASH_VISIBILITY_VIEW_OPTION));
      this.healthBarMode = new ModeSetting(HEALTH_BAR_LABEL, DEFAULT_HEALTH_BAR, HEALTH_DISABLED_OPTION, HEALTH_STATE_OPTION, HEALTH_THEME_OPTION).visibleWhen(() -> this.viewMode.isSelected(HEALTH_VISIBILITY_VIEW_OPTION));
      this.entityTypes = new MultiSelectSetting(ENTITY_TYPES_LABEL, PLAYERS_OPTION, MONSTERS_OPTION, FRIENDS_OPTION, ANIMALS_OPTION, VILLAGERS_OPTION, UNARMORED_OPTION, ITEMS_OPTION);
      this.projection = new Matrix4f();
      this.inverseCameraRotation = new Quaternionf();
      this.cameraVector = new Vector3f();
      this.clipVector = new Vector4f();
      this.themeColors = new int[4];
      this.friendColors = new int[4];
      this.healthRatiosByEntity = new Int2FloatOpenHashMap();
      this.friendFlagsByEntity = new Int2BooleanOpenHashMap();
      this.cameraPosition = Vec3.ZERO;
      this.screenWidth = 1.0F;
      this.screenHeight = 1.0F;
      this.lineThicknessPixels = 1;
      this.healthBarGapPixels = 4;
      this.cachedTick = -1;
      this.addSettings(this.viewMode, this.boxMode, this.boxThickness, this.throughWalls, this.opacity, this.dashSpeed, this.healthBarMode, this.entityTypes);
      this.addSearchAliases(RUSSIAN_ESP_SEARCH_ALIAS, ESP_SEARCH_ALIAS, BOX_SEARCH_ALIAS, ENTITIES_SEARCH_ALIAS, HP_SEARCH_ALIAS, HEALTH_SEARCH_ALIAS);
      this.healthRatiosByEntity.defaultReturnValue(MISSING_HEALTH_RATIO);
      this.entityTypes.getValue().add(DEFAULT_PLAYERS_OPTION);
      this.entityTypes.getValue().add(DEFAULT_ITEMS_OPTION);
   }

   public boolean isPlayerEffectActive() {
      return this.isActiveForPrimarySession() && this.viewMode.isSelected(ACTIVE_3D_VIEW_OPTION) && this.hasSelectedPlayerTypes();
   }

   private void updateGradientColors(int color, int[] colors) {
      int translucentColor = ColorUtils.multiplyAlpha(color, GRADIENT_ALPHA_SCALE);
      colors[0] = color;
      colors[1] = ColorUtils.lerp(color, translucentColor, SECOND_GRADIENT_PROGRESS);
      colors[2] = translucentColor;
      colors[3] = ColorUtils.lerp(color, translucentColor, FOURTH_GRADIENT_PROGRESS);
   }

   private boolean isRenderEmpty() {
      if (this.entityTypes.getValue().isEmpty()) {
         return true;
      } else {
         return this.viewMode.isSelected(EMPTY_3D_VIEW_OPTION) ? !this.hasSelectedNonPlayerTypes() : this.boxMode.isSelected(EMPTY_BOX_DISABLED_OPTION) && this.healthBarMode.isSelected(EMPTY_HEALTH_DISABLED_OPTION);
      }
   }

   private void prepareOverlayFrame() {
      this.updateTickCache();
      Camera camera = mc.gameRenderer.getMainCamera();
      this.cameraPosition = camera.getPosition();
      this.inverseCameraRotation.set(camera.rotation()).conjugate();
      this.screenWidth = window.getWidth();
      this.screenHeight = window.getHeight();
      float guiScale = (float)window.getGuiScale();
      this.lineThicknessPixels = Math.max(1, Math.round(this.boxThickness.getValue() * guiScale));
      this.healthBarGapPixels = Math.max(1, Math.round(2.0F * guiScale));
      this.is2DView = this.viewMode.isSelected(FRAME_2D_VIEW_OPTION);
      this.drawSquare = this.is2DView ? this.boxMode.isSelected(FRAME_SQUARE_OPTION) : true;
      this.drawCorners = this.is2DView && this.boxMode.isSelected(FRAME_CORNERS_OPTION);
      this.themeHealthColor = this.healthBarMode.isSelected(FRAME_HEALTH_THEME_OPTION);
      this.drawHealthBar = this.is2DView && !this.healthBarMode.isSelected(FRAME_HEALTH_DISABLED_OPTION);
      this.updateGradientColors(ColorUtils.replaceAlpha(ColorUtils.getThemeColor(), 255), this.themeColors);
      this.updateGradientColors(FULL_HEALTH_COLOR, this.friendColors);
   }

   public int getPlayerEffectColor() {
      return sg.RenderEffectSettings.getRgbColor(true, 0.0F);
   }

   @Override
   protected void onDisabled() {
      super.onDisabled();
      this.frustum = null;
      this.healthRatiosByEntity.clear();
      this.friendFlagsByEntity.clear();
      this.cachedTick = -1;
   }

   private boolean shouldRenderEntity(Entity entity, boolean friend) {
      if (entity instanceof Player player) {
         if (!this.is2DView) {
            return false;
         } else if (friend) {
            return this.showFriends;
         } else {
            return this.isUnarmored(player) ? this.showUnarmored : this.showPlayers;
         }
      } else if (entity instanceof AbstractVillager) {
         return this.showVillagers;
      } else if (entity instanceof Monster) {
         return this.showMonsters;
      } else if (entity instanceof Animal) {
         return this.showAnimals;
      } else {
         return entity instanceof ItemEntity ? this.showItems : false;
      }
   }

   private float getHealthRatio(LivingEntity entity) {
      int entityId = entity.getId();
      float cachedRatio = this.healthRatiosByEntity.get(entityId);
      if (cachedRatio >= 0.0F) {
         return cachedRatio;
      }

      float[] health = ClientWorldUtils.getHealth(entity);
      float ratio = Mth.clamp(health[0] / Math.max(1.0F, health[1]), 0.0F, 1.0F);
      this.healthRatiosByEntity.put(entityId, ratio);
      return ratio;
   }

   public int getPlayerEffectCategory(int entityId) {
      if (mc.level != null && mc.player != null) {
         if (mc.level.getEntity(entityId) instanceof Player player) {
            this.updateTickCache();
            if (this.isFriend(player)) {
               return this.showFriends ? 1 : -1;
            } else {
               return (this.isUnarmored(player) ? !this.showUnarmored : !this.showPlayers) ? -1 : 0;
            }
         } else {
            return -1;
         }
      } else {
         return -1;
      }
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (!this.isRenderEmpty() && mc.level != null && mc.player != null) {
         this.renderPartialTick = event.getPartialTick();
         this.projection.set(event.getProjectionMatrix());
         this.frustum = new Frustum(event.getPoseStack().last().pose(), this.projection);
         this.frustum.prepare(event.getCameraX(), event.getCameraY(), event.getCameraZ());
      } else {
         this.frustum = null;
      }
   }

   private boolean hasSelectedPlayerTypes() {
      return this.entityTypes.isSelected(ACTIVE_PLAYERS_OPTION) || this.entityTypes.isSelected(ACTIVE_UNARMORED_OPTION) || this.entityTypes.isSelected(ACTIVE_FRIENDS_OPTION);
   }

   private void renderCorners(GuiGraphics graphics, EntityESP.Rect bounds, int[] colors) {
      int thickness = this.lineThicknessPixels;
      int shortSide = Math.min(bounds.width(), bounds.height());
      int cornerLength = Math.min(
         Math.max(Math.round(shortSide * CORNER_LENGTH_SCALE), thickness * 4), shortSide / 2
      );
      int color = ColorUtils.replaceAlpha(colors[0], 255);
      this.renderOutlinedRect(
         graphics,
         bounds.x1(),
         bounds.y1(),
         bounds.x1() + cornerLength,
         bounds.y1() + thickness,
         color
      );
      this.renderOutlinedRect(
         graphics,
         bounds.x1(),
         bounds.y1(),
         bounds.x1() + thickness,
         bounds.y1() + cornerLength,
         color
      );
      this.renderOutlinedRect(
         graphics,
         bounds.x2() - cornerLength,
         bounds.y1(),
         bounds.x2(),
         bounds.y1() + thickness,
         color
      );
      this.renderOutlinedRect(
         graphics,
         bounds.x2() - thickness,
         bounds.y1(),
         bounds.x2(),
         bounds.y1() + cornerLength,
         color
      );
      this.renderOutlinedRect(
         graphics,
         bounds.x1(),
         bounds.y2() - thickness,
         bounds.x1() + cornerLength,
         bounds.y2(),
         color
      );
      this.renderOutlinedRect(
         graphics,
         bounds.x1(),
         bounds.y2() - cornerLength,
         bounds.x1() + thickness,
         bounds.y2(),
         color
      );
      this.renderOutlinedRect(
         graphics,
         bounds.x2() - cornerLength,
         bounds.y2() - thickness,
         bounds.x2(),
         bounds.y2(),
         color
      );
      this.renderOutlinedRect(
         graphics,
         bounds.x2() - thickness,
         bounds.y2() - cornerLength,
         bounds.x2(),
         bounds.y2(),
         color
      );
   }

   private record Rect(int x1, int y1, int x2, int y2) {
      private int height() {
         return this.y2 - this.y1;
      }

      private int width() {
         return this.x2 - this.x1;
      }
   }
}
