package britva.client.module.impl.render;

import britva.client.event.Subscribe;
import britva.client.event.impl.PlayerUpdateEvent;
import britva.client.event.impl.RenderEvent;
import britva.client.event.impl.WorldRenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.render.ColorUtils;
import britva.client.render.GuiTransform;
import britva.client.render.font.FontRenderer;
import britva.client.render.font.Fonts;
import britva.client.setting.BooleanSetting;
import britva.client.setting.MultiSelectSetting;
import britva.client.ui.theme.ThemeRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import ru.hogoshi.Animation;
import ru.hogoshi.util.Easings;
import sg.LazyValue;
import sg.InverseCameraBobbing;
import sg.RoundedRectBatch;
import sg.RectangleLayers;
import sg.TrailRibbonMeshBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;
import sg.ShaderGuiDrawing;

public class Prediction extends Module {
   public static sg.LazyValue<Prediction> INSTANCE = sg.LazyValue.of(() -> Module.getModule(Prediction.class));
   public MultiSelectSetting projectileTypes;
   public BooleanSetting fromHand;
   public BooleanSetting throughWalls;
   public BooleanSetting labelsEnabled;
   private static final int INITIAL_MAX_PREDICTION_TICKS = 150;
   private static final double INITIAL_AIR_DRAG = 0.99;
   private static final int VICTIM_COLOR = ColorUtils.rgb(255, 55, 55);
   private static final double INITIAL_MARK_DISTANCE = 10.0;
   private static final double INITIAL_RIBBON_WIDTH = 1.2;
   private static final double INITIAL_HAND_SIDE_OFFSET = 0.35;
   private static final double INITIAL_HAND_DOWN_OFFSET = 0.22;
   private static final int INITIAL_FIRST_SEGMENT_SUBDIVISIONS = 4;
   private static final double INITIAL_HAND_NEAR_DISTANCE = 0.6;
   private static final double INITIAL_ANIMATION_SECONDS = 0.18;
   private final List<Prediction.Shot> worldShots;
   private final List<Prediction.Shot> handShots;
   private final Prediction.Mark[] handMarks;
   private final Animation handVisibilityAnimation;
   private boolean hadHandShots;
   private final double[] displayedHandPointCounts;
   private double frameSeconds;
   private double worldUnitsPerPixel;
   private Vec3 smoothedPlayerMovement;
   private long lastFrameNanos;
   private Vec3 cameraRight;
   private Vec3 cameraUp;
   private Vec3 handSideDirection;
   private Vec3 cameraDown;
   private double[] pathCoordinates;
   private int pathPointCount;
   private final sg.TrailRibbonMeshBuilder ribbonBuilder;
   private final Prediction.TrailSink trailSink;
   private final Map<Integer, Prediction.Label> labelsByEntityId;
   private final List<Prediction.Plan> planPool;
   private final List<List<Prediction.Plan>> plansByLayer;
   private int activePlanCount;
   private float[] layerRectangles;
   private int[] layerIndices;
   private float projectedX;
   private float projectedY;
   private int updateRevision;
   private final ThemeRenderer theme;
   private final Matrix4f projection;
   private final Quaternionf inverseCameraRotation;
   private final Quaternionf cameraRotation;
   private final Vector3f cameraVector;
   private final Vector3f projectionPosition;
   private final Vector4f projectionClip;
   private Vec3 cameraPosition;
   private float halfScreenWidth;
   private float halfScreenHeight;
   private static final float INITIAL_LABEL_LEFT_PADDING = 4.0F;
   private static final float INITIAL_LABEL_TEXT_GAP = 4.0F;
   private static final float INITIAL_LABEL_RADIUS = 5.0F;
   private static final String MODULE_NAME = "Prediction";
   private static final String MODULE_DESCRIPTION = "Показывает, куда прилетит жемчуг, стрела или зелье";
   private static final String PROJECTILE_TYPES_LABEL = "Отображать";
   private static final String PEARL_OPTION = "Жемчуг";
   private static final String TRIDENT_OPTION = "Трезубцы";
   private static final String SNOWBALL_OPTION = "Снежки";
   private static final String ARROW_OPTION = "Стрелы";
   private static final String POTION_OPTION = "Зелья";
   private static final String FROM_HAND_LABEL = "Из руки";
   private static final String THROUGH_WALLS_LABEL = "Через стены";
   private static final String LABELS_LABEL = "Подписи";
   private static final double INITIAL_FRAME_SECONDS = 0.05;
   private static final double INITIAL_WORLD_UNITS_PER_PIXEL = 0.002;
   private static final String PREDICTION_SEARCH_ALIAS = "предсказание";
   private static final String TRAJECTORY_SEARCH_ALIAS = "траектория";
   private static final String PEARL_RUSSIAN_SEARCH_ALIAS = "жемчуг";
   private static final String PEARL_SEARCH_ALIAS = "pearl";
   private static final String ARROWS_SEARCH_ALIAS = "стрелы";
   private static final String POTIONS_SEARCH_ALIAS = "зелья";
   private static final String DEFAULT_PEARL_OPTION = "Жемчуг";
   private static final String DEFAULT_TRIDENT_OPTION = "Трезубцы";
   private static final String DEFAULT_SNOWBALL_OPTION = "Снежки";
   private static final String DEFAULT_ARROW_OPTION = "Стрелы";
   private static final String DEFAULT_POTION_OPTION = "Зелья";
   private static final double MAX_WORLD_SHOT_DISTANCE_SQUARED = 4096.0;
   private static final double DEFAULT_FRAME_SECONDS = 0.05;
   private static final double MAX_FRAME_SECONDS = 0.1;
   private static final double NANOS_PER_SECOND = 1.0E9;
   private static final double MOVEMENT_SMOOTHING_SECONDS = 0.08;
   private static final float PEARL_SHOOT_SPEED = 1.5F;
   private static final float POTION_PITCH_OFFSET = -20.0F;
   private static final float TRIDENT_SHOOT_SPEED = 2.5F;
   private static final float MIN_BOW_POWER = 0.1F;
   private static final float BOW_SPEED_SCALE = 3.0F;
   private static final float MULTISHOT_LEFT_SPEED = 3.15F;
   private static final float MULTISHOT_LEFT_YAW = -10.0F;
   private static final float MULTISHOT_CENTER_SPEED = 3.15F;
   private static final float MULTISHOT_RIGHT_SPEED = 3.15F;
   private static final float MULTISHOT_RIGHT_YAW = 10.0F;
   private static final float CROSSBOW_SHOOT_SPEED = 3.15F;
   private static final double HAND_EYE_Y_OFFSET = 0.1;
   private static final double AIR_DRAG = 0.99;
   private static final double ENTITY_SEARCH_INFLATION = 1.5;
   private static final double INITIAL_VICTIM_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double INITIAL_OWNER_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final String SELECT_PEARL_OPTION = "Жемчуг";
   private static final String SELECT_TRIDENT_OPTION = "Трезубцы";
   private static final String SELECT_SNOWBALL_OPTION = "Снежки";
   private static final String SELECT_ARROW_OPTION = "Стрелы";
   private static final String SELECT_POTION_OPTION = "Зелья";
   private static final double MIN_HORIZONTAL_MOVEMENT = 0.01;
   private static final double MIN_VERTICAL_MOVEMENT = 0.2;
   private static final float MIN_PROJECTION_Y_SCALE = 1.0E-4F;
   private static final double PIXEL_TO_WORLD_SCALE = 2.0;
   private static final double DEFAULT_PIXEL_TO_WORLD_SCALE = 0.002;
   private static final double CAMERA_DOWN_SCALE = -1.0;
   private static final double LEFT_HAND_SIDE_SCALE = -1.0;
   private static final double HAND_FADE_IN_SECONDS = 0.18;
   private static final double HAND_PATH_SMOOTHING_SECONDS = 0.09;
   private static final double MIN_HAND_TRAIL_VISIBILITY = 0.01;
   private static final double RIBBON_WIDTH_PIXELS = 1.2;
   private static final double MIN_HAND_TRAIL_DISTANCE = 0.6;
   private static final double HAND_X_SIDE_OFFSET = 0.35;
   private static final double HAND_X_DOWN_OFFSET = 0.22;
   private static final double HAND_Y_SIDE_OFFSET = 0.35;
   private static final double HAND_Y_DOWN_OFFSET = 0.22;
   private static final double HAND_Z_SIDE_OFFSET = 0.35;
   private static final double HAND_Z_DOWN_OFFSET = 0.22;
   private static final float MARK_LINE_WIDTH = 1.5F;
   private static final float MIN_IMPACT_VISIBILITY = 0.01F;
   private static final float VICTIM_FILL_ALPHA_SCALE = 0.3F;
   private static final float BLOCK_FILL_ALPHA_SCALE = 0.55F;
   private static final float BLOCK_FILL_BASE_SCALE = 0.7F;
   private static final float BLOCK_FILL_VISIBILITY_SCALE = 0.3F;
   private static final double FAR_IMPACT_DISTANCE_SQUARED = 100.0;
   private static final double MARK_TRANSITION_SECONDS = 0.18;
   private static final double MIN_MARK_ANIMATION = 0.01;
   private static final double MIN_MARK_RENDER_VISIBILITY = 0.01;
   private static final double MARK_BASE_SCALE = 0.85;
   private static final double MARK_VISIBILITY_SCALE = 0.15;
   private static final double MARK_CENTER_X_SCALE = 0.5;
   private static final double MARK_CENTER_Y_SCALE = 0.5;
   private static final double MARK_CENTER_Z_SCALE = 0.5;
   private static final double BLOCK_FACE_NORMAL_OFFSET = 0.01;
   private static final double HORIZONTAL_FACE_NORMAL_THRESHOLD = 0.9;
   private static final double BLOCK_FACE_SIDE_SIZE = 0.22;
   private static final double BLOCK_FACE_UP_SIZE = 0.22;
   private static final String FLIGHT_TIME_FORMAT = " • %.1f сек";
   private static final float TICKS_PER_SECOND = 20.0F;
   private static final float INVALID_LABEL_WIDTH = -1.0F;
   private static final double LABEL_FADE_IN_SECONDS = 0.18;
   private static final double LABEL_FADE_OUT_SECONDS = 0.36;
   private static final double MIN_LABEL_VISIBILITY = 0.01;
   private static final float LABEL_MATERIAL_RADIUS = 5.0F;
   private static final float LABEL_FILL_RADIUS = 5.0F;
   private static final float LABEL_OUTLINE_RADIUS = 5.0F;
   private static final float LABEL_OUTLINE_WIDTH = 0.5F;
   private static final float BATCH_LABEL_FONT_SIZE = 8.0F;
   private static final float BATCH_LABEL_HEIGHT_PADDING = 8.0F;
   private static final float BATCH_ITEM_HEIGHT_SCALE = 1.2F;
   private static final float BATCH_ITEM_LEFT_PADDING = 4.0F;
   private static final float BATCH_TEXT_LEFT_PADDING = 4.0F;
   private static final float BATCH_ITEM_TEXT_GAP = 4.0F;
   private static final float LABEL_ALPHA_SCALE = 255.0F;
   private static final float LABEL_DISTANCE_SCALE_DIVISOR = 26.0F;
   private static final float MAX_LABEL_DISTANCE_SCALE = 2.2F;
   private static final float LABEL_SCALE_DIVISOR = 1.5F;
   private static final float LABEL_FONT_SIZE = 8.0F;
   private static final float LABEL_HEIGHT_PADDING = 8.0F;
   private static final float LABEL_ITEM_HEIGHT_PADDING = 8.0F;
   private static final float LABEL_ITEM_HEIGHT_SCALE = 1.2F;
   private static final float LABEL_LEFT_PADDING = 4.0F;
   private static final float LABEL_ITEM_TEXT_GAP = 4.0F;
   private static final float LABEL_RIGHT_PADDING = 4.0F;
   private static final String THROWN_PEARL_NAME_FRAGMENT = "Брошенный эндер-жемчуг";
   private static final String PEARL_DISPLAY_NAME = "Эндер-жемчуг";
   private static final float MIN_LABEL_CLIP_W = 0.05F;
   private static final float LABEL_SCREEN_LEFT_MARGIN = -120.0F;
   private static final float LABEL_SCREEN_TOP_MARGIN = -80.0F;
   private static final float LABEL_SCREEN_RIGHT_MARGIN = 120.0F;
   private static final float LABEL_SCREEN_BOTTOM_MARGIN = 80.0F;

   private void emitQuad(
      BufferBuilder buffer,
      int color,
      double x1,
      double y1,
      double z1,
      double x2,
      double y2,
      double z2,
      double x3,
      double y3,
      double z3,
      double x4,
      double y4,
      double z4
   ) {
      this.emitVertex(buffer, x1, y1, z1, color);
      this.emitVertex(buffer, x2, y2, z2, color);
      this.emitVertex(buffer, x3, y3, z3, color);
      this.emitVertex(buffer, x4, y4, z4, color);
   }

   private void emitVertex(BufferBuilder buffer, Vec3 position, int color) {
      this.emitVertex(buffer, position.x, position.y, position.z, color);
   }

   private void updateMovementSmoothing() {
      long nowNanos = System.nanoTime();
      this.frameSeconds = this.lastFrameNanos == 0L ? DEFAULT_FRAME_SECONDS : Math.min(MAX_FRAME_SECONDS, (nowNanos - this.lastFrameNanos) / NANOS_PER_SECOND);
      this.lastFrameNanos = nowNanos;
      Vec3 movement = mc.player.getKnownMovement();
      Vec3 groundAdjustedMovement = new Vec3(
         movement.x, mc.player.onGround() ? 0.0 : movement.y, movement.z
      );
      this.smoothedPlayerMovement = this.smoothedPlayerMovement.add(groundAdjustedMovement.subtract(this.smoothedPlayerMovement).scale(this.smoothingFactor(MOVEMENT_SMOOTHING_SECONDS)));
   }

   private Component getProjectileName(Entity entity) {
      if (entity instanceof ThrownPotion potion) {
         return potion.getItem().getHoverName();
      } else {
         Component name = entity.getDisplayName();
         return name.getString().contains(THROWN_PEARL_NAME_FRAGMENT) ? Component.literal(PEARL_DISPLAY_NAME) : name;
      }
   }

   private int getShotColor(Prediction.Shot shot) {
      return shot.victim() != null ? VICTIM_COLOR : ColorUtils.replaceAlpha(ColorUtils.getThemeColor(), 255);
   }

   private void appendPathPoint(double x, double y, double z) {
      int offset = this.pathPointCount * 3;
      if (offset + 3 > this.pathCoordinates.length) {
         this.pathCoordinates = Arrays.copyOf(this.pathCoordinates, this.pathCoordinates.length * 2);
      }

      this.pathCoordinates[offset] = x;
      this.pathCoordinates[offset + 1] = y;
      this.pathCoordinates[offset + 2] = z;
      this.pathPointCount++;
   }

   private void emitBoxFaces(BufferBuilder buffer, AABB box, int color) {
      double minX = box.minX;
      double minY = box.minY;
      double minZ = box.minZ;
      double maxX = box.maxX;
      double maxY = box.maxY;
      double maxZ = box.maxZ;
      this.emitQuad(
         buffer,
         color,
         minX,
         minY,
         minZ,
         maxX,
         minY,
         minZ,
         maxX,
         minY,
         maxZ,
         minX,
         minY,
         maxZ
      );
      this.emitQuad(
         buffer,
         color,
         minX,
         maxY,
         minZ,
         minX,
         maxY,
         maxZ,
         maxX,
         maxY,
         maxZ,
         maxX,
         maxY,
         minZ
      );
      this.emitQuad(
         buffer,
         color,
         minX,
         minY,
         minZ,
         minX,
         maxY,
         minZ,
         maxX,
         maxY,
         minZ,
         maxX,
         minY,
         minZ
      );
      this.emitQuad(
         buffer,
         color,
         minX,
         minY,
         maxZ,
         maxX,
         minY,
         maxZ,
         maxX,
         maxY,
         maxZ,
         minX,
         maxY,
         maxZ
      );
      this.emitQuad(
         buffer,
         color,
         minX,
         minY,
         minZ,
         minX,
         minY,
         maxZ,
         minX,
         maxY,
         maxZ,
         minX,
         maxY,
         minZ
      );
      this.emitQuad(
         buffer,
         color,
         maxX,
         minY,
         minZ,
         maxX,
         maxY,
         minZ,
         maxX,
         maxY,
         maxZ,
         maxX,
         minY,
         maxZ
      );
   }

   @Subscribe
   public void onOverlayRender(RenderEvent.HudRenderEvent.PostCameraOverlayRenderEvent event) {
      if (mc.level != null && mc.player != null) {
         if (!this.labelsEnabled.getValue()) {
            this.labelsByEntityId.clear();
         }

         if (!this.worldShots.isEmpty() || !this.handShots.isEmpty() || !this.labelsByEntityId.isEmpty()) {
            if (this.labelsEnabled.getValue()) {
               this.halfScreenWidth = window.getWidth() / 2.0F;
               this.halfScreenHeight = window.getHeight() / 2.0F;
               GuiGraphics graphics = event.getGraphics();
               this.renderLabels(graphics);
            }
         }
      }
   }

   private ItemStack getProjectileStack(Entity entity) {
      if (entity instanceof ThrowableItemProjectile throwable) {
         return throwable.getItem();
      } else {
         return entity instanceof AbstractArrow arrow
            ? arrow.getPickupItemStackOrigin()
            : new ItemStack(Items.ARROW);
      }
   }

   private void emitVertex(
      BufferBuilder buffer,
      double x,
      double y,
      double z,
      int color
   ) {
      buffer.addVertex(
            (float)(x - this.cameraPosition.x), (float)(y - this.cameraPosition.y), (float)(z - this.cameraPosition.z)
         )
         .setColor(color);
   }

   private void emitLine(
      BufferBuilder buffer,
      int color,
      double x1,
      double y1,
      double z1,
      double x2,
      double y2,
      double z2
   ) {
      this.emitVertex(buffer, x1, y1, z1, color);
      this.emitVertex(buffer, x2, y2, z2, color);
   }

   private void emitBlockFace(BufferBuilder buffer, BlockHitResult hit, int color, float scale) {
      Direction face = hit.getDirection();
      Vec3 normal = face.getUnitVec3();
      Vec3 center = hit.getLocation().add(normal.scale(BLOCK_FACE_NORMAL_OFFSET));
      Vec3 referenceAxis = Math.abs(normal.y) > HORIZONTAL_FACE_NORMAL_THRESHOLD ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
      Vec3 side = normal.cross(referenceAxis).normalize().scale(BLOCK_FACE_SIDE_SIZE * scale);
      Vec3 up = normal.cross(side).normalize().scale(BLOCK_FACE_UP_SIZE * scale);
      this.emitVertex(
         buffer, center.subtract(side).subtract(up), color
      );
      this.emitVertex(buffer, center.add(side).subtract(up), color);
      this.emitVertex(buffer, center.add(side).add(up), color);
      this.emitVertex(buffer, center.subtract(side).add(up), color);
   }

   private boolean hasVisibleHandMark() {
      for (Prediction.Mark mark : this.handMarks) {
         if (mark.visibilityAnimation.getValue() > MIN_MARK_ANIMATION) {
            return true;
         }
      }

      return false;
   }

   public Prediction() {
      super(MODULE_NAME, Category.Render, -1, MODULE_DESCRIPTION);
      this.projectileTypes = new MultiSelectSetting(PROJECTILE_TYPES_LABEL, PEARL_OPTION, TRIDENT_OPTION, SNOWBALL_OPTION, ARROW_OPTION, POTION_OPTION);
      this.fromHand = new BooleanSetting(FROM_HAND_LABEL, true);
      this.throughWalls = new BooleanSetting(THROUGH_WALLS_LABEL, true);
      this.labelsEnabled = new BooleanSetting(LABELS_LABEL, true);
      this.worldShots = new ArrayList<>();
      this.handShots = new ArrayList<>();
      this.handMarks = new Prediction.Mark[]{new Prediction.Mark(), new Prediction.Mark(), new Prediction.Mark()};
      this.handVisibilityAnimation = new Animation();
      this.displayedHandPointCounts = new double[3];
      this.frameSeconds = INITIAL_FRAME_SECONDS;
      this.worldUnitsPerPixel = INITIAL_WORLD_UNITS_PER_PIXEL;
      this.smoothedPlayerMovement = Vec3.ZERO;
      this.cameraRight = new Vec3(1.0, 0.0, 0.0);
      this.cameraUp = new Vec3(0.0, 1.0, 0.0);
      this.handSideDirection = Vec3.ZERO;
      this.cameraDown = Vec3.ZERO;
      this.pathCoordinates = new double[768];
      this.ribbonBuilder = new sg.TrailRibbonMeshBuilder();
      this.trailSink = new Prediction.TrailSink();
      this.labelsByEntityId = new HashMap<>();
      this.planPool = new ArrayList<>();
      this.plansByLayer = new ArrayList<>();
      this.layerRectangles = new float[64];
      this.layerIndices = new int[16];
      this.theme = new ThemeRenderer();
      this.projection = new Matrix4f();
      this.inverseCameraRotation = new Quaternionf();
      this.cameraRotation = new Quaternionf();
      this.cameraVector = new Vector3f();
      this.projectionPosition = new Vector3f();
      this.projectionClip = new Vector4f();
      this.cameraPosition = Vec3.ZERO;
      this.halfScreenWidth = 1.0F;
      this.halfScreenHeight = 1.0F;
      this.addSettings(this.projectileTypes, this.fromHand, this.throughWalls, this.labelsEnabled);
      this.addSearchAliases(PREDICTION_SEARCH_ALIAS, TRAJECTORY_SEARCH_ALIAS, PEARL_RUSSIAN_SEARCH_ALIAS, PEARL_SEARCH_ALIAS, ARROWS_SEARCH_ALIAS, POTIONS_SEARCH_ALIAS);
      this.projectileTypes.getValue().add(DEFAULT_PEARL_OPTION);
      this.projectileTypes.getValue().add(DEFAULT_TRIDENT_OPTION);
      this.projectileTypes.getValue().add(DEFAULT_SNOWBALL_OPTION);
      this.projectileTypes.getValue().add(DEFAULT_ARROW_OPTION);
      this.projectileTypes.getValue().add(DEFAULT_POTION_OPTION);
   }

   private void emitShotImpactFill(BufferBuilder buffer, Prediction.Shot shot, float partialTick) {
      int color = this.getShotColor(shot);
      float visibility = shot.fromHand() ? (float)this.handVisibilityAnimation.getValue() : 1.0F;
      if (!(visibility < MIN_IMPACT_VISIBILITY)) {
         if (shot.victim() != null) {
            this.emitBoxFaces(
               buffer,
               this.getInterpolatedEntityBounds(shot.victim(), partialTick),
               ColorUtils.multiplyAlpha(color, VICTIM_FILL_ALPHA_SCALE * visibility)
            );
         } else if (shot.block() != null && !this.usesBlockOutline(shot)) {
            this.emitBlockFace(
               buffer,
               shot.block(),
               ColorUtils.multiplyAlpha(color, BLOCK_FILL_ALPHA_SCALE * visibility),
               BLOCK_FILL_BASE_SCALE + BLOCK_FILL_VISIBILITY_SCALE * visibility
            );
         }
      }
   }

   private void emitBoxEdges(BufferBuilder buffer, AABB box, int color) {
      double minX = box.minX;
      double minY = box.minY;
      double minZ = box.minZ;
      double maxX = box.maxX;
      double maxY = box.maxY;
      double maxZ = box.maxZ;
      this.emitLine(
         buffer,
         color,
         minX,
         minY,
         minZ,
         maxX,
         minY,
         minZ
      );
      this.emitLine(
         buffer,
         color,
         maxX,
         minY,
         minZ,
         maxX,
         minY,
         maxZ
      );
      this.emitLine(
         buffer,
         color,
         maxX,
         minY,
         maxZ,
         minX,
         minY,
         maxZ
      );
      this.emitLine(
         buffer,
         color,
         minX,
         minY,
         maxZ,
         minX,
         minY,
         minZ
      );
      this.emitLine(
         buffer,
         color,
         minX,
         maxY,
         minZ,
         maxX,
         maxY,
         minZ
      );
      this.emitLine(
         buffer,
         color,
         maxX,
         maxY,
         minZ,
         maxX,
         maxY,
         maxZ
      );
      this.emitLine(
         buffer,
         color,
         maxX,
         maxY,
         maxZ,
         minX,
         maxY,
         maxZ
      );
      this.emitLine(
         buffer,
         color,
         minX,
         maxY,
         maxZ,
         minX,
         maxY,
         minZ
      );
      this.emitLine(
         buffer,
         color,
         minX,
         minY,
         minZ,
         minX,
         maxY,
         minZ
      );
      this.emitLine(
         buffer,
         color,
         maxX,
         minY,
         minZ,
         maxX,
         maxY,
         minZ
      );
      this.emitLine(
         buffer,
         color,
         maxX,
         minY,
         maxZ,
         maxX,
         maxY,
         maxZ
      );
      this.emitLine(
         buffer,
         color,
         minX,
         minY,
         maxZ,
         minX,
         maxY,
         maxZ
      );
   }

   private void renderLabelBatch(GuiGraphics graphics, List<Prediction.Plan> plans) {
      if (!plans.isEmpty()) {
         this.theme
            .renderMaterialRectangles(
               LABEL_MATERIAL_RADIUS,
               batch -> {
                  for (Prediction.Plan plan : plans) {
                     int materialTint = this.theme.materialTint(plan.opacity);
                     if (materialTint != 0) {
                        GuiTransform.pushScale(plan.centerX, plan.centerY, plan.scale);

                        try {
                           batch.drawRect(
                              plan.x,
                              plan.y,
                              plan.width,
                              plan.height,
                              materialTint
                           );
                        } finally {
                           GuiTransform.pop();
                        }
                     }
                  }
               }
            );
         sg.RoundedRectBatch.drawFill(
            LABEL_FILL_RADIUS,
            batch -> {
               for (Prediction.Plan plan : plans) {
                  GuiTransform.pushScale(plan.centerX, plan.centerY, plan.scale);

                  try {
                     batch.drawRect(
                        plan.x,
                        plan.y,
                        plan.width,
                        plan.height,
                        this.theme.panelFill(plan.alphaByte)
                     );
                  } finally {
                     GuiTransform.pop();
                  }
               }
            }
         );
         sg.RoundedRectBatch.drawOutline(
            LABEL_OUTLINE_RADIUS,
            LABEL_OUTLINE_WIDTH,
            batch -> {
               for (Prediction.Plan plan : plans) {
                  GuiTransform.pushScale(plan.centerX, plan.centerY, plan.scale);

                  try {
                     batch.drawRect(
                        plan.x,
                        plan.y,
                        plan.width,
                        plan.height,
                        this.theme.panelOutline(plan.alphaByte)
                     );
                  } finally {
                     GuiTransform.pop();
                  }
               }
            }
         );
         FontRenderer font = Fonts.V8.get(BATCH_LABEL_FONT_SIZE);

         for (Prediction.Plan plan : plans) {
            GuiTransform.pushScale(plan.centerX, plan.centerY, plan.scale);

            try {
               float itemSize = (plan.height - BATCH_LABEL_HEIGHT_PADDING) * BATCH_ITEM_HEIGHT_SCALE;
               sg.ShaderGuiDrawing.ItemTexture.draw(
                  graphics,
                  plan.stack,
                  plan.x + BATCH_ITEM_LEFT_PADDING,
                  plan.y + (plan.height - itemSize) / 2.0F,
                  itemSize,
                  ColorUtils.argb(255, 255, 255, plan.alphaByte)
               );
               font.drawComponentVerticallyCentered(
                  plan.text,
                  plan.x + BATCH_TEXT_LEFT_PADDING + itemSize + BATCH_ITEM_TEXT_GAP,
                  plan.y + plan.height / 2.0F,
                  this.theme.white(plan.alphaByte)
               );
            } finally {
               GuiTransform.pop();
            }
         }
      }
   }

   private void renderImpacts(float partialTick) {
      RenderSystem.setShader(CoreShaders.POSITION_COLOR);
      BufferBuilder fillBuffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);

      for (Prediction.Shot worldFillShot : this.worldShots) {
         this.emitShotImpactFill(fillBuffer, worldFillShot, partialTick);
      }

      for (Prediction.Shot handFillShot : this.handShots) {
         this.emitShotImpactFill(fillBuffer, handFillShot, partialTick);
      }

      this.flushBuffer(fillBuffer);
      RenderSystem.lineWidth(MARK_LINE_WIDTH);
      BufferBuilder lineBuffer = Tesselator.getInstance().begin(VertexFormat.Mode.DEBUG_LINES, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);

      for (Prediction.Shot worldLineShot : this.worldShots) {
         this.emitShotImpactOutline(lineBuffer, worldLineShot, partialTick);
      }

      for (Prediction.Shot handLineShot : this.handShots) {
         this.emitShotImpactOutline(lineBuffer, handLineShot, partialTick);
      }

      this.emitHandMarks(lineBuffer);
      this.flushBuffer(lineBuffer);
      RenderSystem.lineWidth(1.0F);
   }

   private boolean isMovingProjectile(Entity entity) {
      Vec3 velocity = entity.getDeltaMovement();
      return Math.abs(velocity.x) + Math.abs(velocity.z) > MIN_HORIZONTAL_MOVEMENT || Math.abs(velocity.y) > MIN_VERTICAL_MOVEMENT;
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (mc.level != null && mc.player != null) {
         this.projection.set(event.getProjectionMatrix());
         Camera camera = event.getCamera();
         this.cameraPosition = camera.getPosition();
         this.cameraRotation.set(camera.rotation());
         this.inverseCameraRotation.set(camera.rotation()).conjugate();
         float projectionYScale = this.projection.m11();
         this.worldUnitsPerPixel = projectionYScale > MIN_PROJECTION_Y_SCALE ? PIXEL_TO_WORLD_SCALE / (window.getHeight() * projectionYScale) : DEFAULT_PIXEL_TO_WORLD_SCALE;
         this.cameraVector.set(1.0F, 0.0F, 0.0F);
         this.cameraRotation.transform(this.cameraVector);
         this.cameraRight = new Vec3(this.cameraVector.x, this.cameraVector.y, this.cameraVector.z);
         this.cameraVector.set(0.0F, 1.0F, 0.0F);
         this.cameraRotation.transform(this.cameraVector);
         this.cameraUp = new Vec3(this.cameraVector.x, this.cameraVector.y, this.cameraVector.z);
         this.cameraDown = this.cameraUp.scale(CAMERA_DOWN_SCALE);
         this.handSideDirection = mc.player.getMainArm() == HumanoidArm.RIGHT ? this.cameraRight : this.cameraRight.scale(LEFT_HAND_SIDE_SCALE);
         this.ribbonBuilder.configureCamera(this.cameraPosition.x, this.cameraPosition.y, this.cameraPosition.z, this.inverseCameraRotation, this.cameraRight.x, this.cameraRight.y, this.cameraRight.z, this.cameraUp.x, this.cameraUp.y, this.cameraUp.z, this.worldUnitsPerPixel);
         float partialTick = event.getPartialTick();
         this.updateMovementSmoothing();
         this.updateHandShots(partialTick);
         this.updateHandMarks();
         this.handVisibilityAnimation.update();
         boolean hasHandShots = !this.handShots.isEmpty();
         if (hasHandShots && !this.hadHandShots) {
            this.handVisibilityAnimation.animate(1.0, HAND_FADE_IN_SECONDS, Easings.EXPO_OUT);
         }

         if (!hasHandShots) {
            this.handVisibilityAnimation.setValue(0.0);
         }

         this.hadHandShots = hasHandShots;
         if (!this.worldShots.isEmpty() || !this.handShots.isEmpty() || this.hasVisibleHandMark()) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.depthMask(false);
            if (this.throughWalls.getValue()) {
               RenderSystem.disableDepthTest();
            }

            this.renderTrails(partialTick);
            this.renderImpacts(partialTick);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
         }
      }
   }

   private void queueLabelPlan(Prediction.Label label) {
      if (this.projectLabel(label.position)) {
         float opacity = (float)Mth.clamp(label.visibilityAnimation.getValue(), 0.0, 1.0);
         int alphaByte = Math.round(LABEL_ALPHA_SCALE * opacity);
         if (alphaByte > 2) {
            float distance = (float)label.position.distanceTo(mc.player.getEyePosition());
            float scale = Mth.clamp(1.0F + distance / LABEL_DISTANCE_SCALE_DIVISOR, 1.0F, MAX_LABEL_DISTANCE_SCALE) / LABEL_SCALE_DIVISOR;
            FontRenderer font = Fonts.V8.get(LABEL_FONT_SIZE);
            float height = font.fontHeight() + LABEL_HEIGHT_PADDING;
            float itemSize = (height - LABEL_ITEM_HEIGHT_PADDING) * LABEL_ITEM_HEIGHT_SCALE;
            if (label.textWidth < 0.0F) {
               label.textWidth = font.componentWidth(label.component);
            }

            float width = LABEL_LEFT_PADDING + itemSize + LABEL_ITEM_TEXT_GAP + label.textWidth + LABEL_RIGHT_PADDING;
            float y = this.projectedY - height;
            float x = this.projectedX - width / 2.0F;

            while (this.planPool.size() <= this.activePlanCount) {
               this.planPool.add(new Prediction.Plan());
            }

            Prediction.Plan plan = this.planPool.get(this.activePlanCount++);
            plan.centerX = this.projectedX;
            plan.centerY = this.projectedY;
            plan.scale = scale;
            plan.x = x;
            plan.y = y;
            plan.width = width;
            plan.height = height;
            plan.alphaByte = alphaByte;
            plan.opacity = opacity;
            plan.stack = label.itemStack;
            plan.text = label.component;
            plan.scaledX = this.projectedX + (x - this.projectedX) * scale;
            plan.scaledY = this.projectedY + (y - this.projectedY) * scale;
            plan.scaledWidth = width * scale;
            plan.scaledHeight = height * scale;
         }
      }
   }

   private void renderTrails(float partialTick) {
      RenderSystem.setShader(CoreShaders.POSITION_COLOR);
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);

      for (Prediction.Shot shot : this.worldShots) {
         this.preparePathCoordinates(shot, partialTick);
         this.emitTrailRibbon(buffer, this.getShotColor(shot), this.pathPointCount, 1.0);
      }

      double handOpacity = this.handVisibilityAnimation.getValue();

      for (int handShotIndex = 0; handShotIndex < this.displayedHandPointCounts.length; handShotIndex++) {
         if (handShotIndex >= this.handShots.size()) {
            this.displayedHandPointCounts[handShotIndex] = 0.0;
         } else {
            this.preparePathCoordinates(this.handShots.get(handShotIndex), 0.0F);
            this.displayedHandPointCounts[handShotIndex] = this.displayedHandPointCounts[handShotIndex] + (this.pathPointCount - this.displayedHandPointCounts[handShotIndex]) * this.smoothingFactor(HAND_PATH_SMOOTHING_SECONDS);
            if (handOpacity > MIN_HAND_TRAIL_VISIBILITY) {
               this.emitTrailRibbon(
                  buffer, this.getShotColor(this.handShots.get(handShotIndex)), this.displayedHandPointCounts[handShotIndex], handOpacity
               );
            }
         }
      }

      this.flushBuffer(buffer);
   }

   private Entity getProjectileOwner(Entity entity) {
      if (entity instanceof Projectile projectile) {
         Entity owner = projectile.getOwner();
         if (owner != null) {
            return owner;
         }

         Entity nearestPlayer = null;
         double nearestDistanceSquared = INITIAL_OWNER_DISTANCE_SQUARED;

         for (Player player : mc.level.players()) {
            double distanceSquared = player.distanceToSqr(entity);
            if (distanceSquared < nearestDistanceSquared) {
               nearestDistanceSquared = distanceSquared;
               nearestPlayer = player;
            }
         }

         return nearestPlayer;
      } else {
         return null;
      }
   }

   private boolean usesBlockOutline(Prediction.Shot shot) {
      return shot.entity() instanceof ThrownPotion || this.isFarImpact(shot);
   }

   private void emitHandMarks(BufferBuilder buffer) {
      int color = ColorUtils.replaceAlpha(ColorUtils.getThemeColor(), 255);

      for (Prediction.Mark mark : this.handMarks) {
         double visibility = mark.visibilityAnimation.getValue();
         if (!(visibility < MIN_MARK_RENDER_VISIBILITY) && mark.targetBounds != null) {
            AABB bounds = this.interpolateMarkBounds(mark);
            double scale = MARK_BASE_SCALE + MARK_VISIBILITY_SCALE * visibility;
            double centerX = (bounds.minX + bounds.maxX) * MARK_CENTER_X_SCALE;
            double centerY = (bounds.minY + bounds.maxY) * MARK_CENTER_Y_SCALE;
            double centerZ = (bounds.minZ + bounds.maxZ) * MARK_CENTER_Z_SCALE;
            AABB scaledBounds = new AABB(
               centerX + (bounds.minX - centerX) * scale,
               centerY + (bounds.minY - centerY) * scale,
               centerZ + (bounds.minZ - centerZ) * scale,
               centerX + (bounds.maxX - centerX) * scale,
               centerY + (bounds.maxY - centerY) * scale,
               centerZ + (bounds.maxZ - centerZ) * scale
            );
            this.emitBoxEdges(
               buffer, scaledBounds, ColorUtils.multiplyAlpha(color, (float)visibility)
            );
         }
      }
   }

   private Arrow createArrow(ItemStack weaponStack) {
      return new Arrow(mc.level, mc.player, new ItemStack(Items.ARROW), weaponStack);
   }

   private void emitShotImpactOutline(BufferBuilder buffer, Prediction.Shot shot, float partialTick) {
      if (shot.victim() != null) {
         this.emitBoxEdges(buffer, this.getInterpolatedEntityBounds(shot.victim(), partialTick), VICTIM_COLOR);
      } else {
         if (shot.block() != null && this.usesBlockOutline(shot) && !shot.fromHand()) {
            this.emitBoxEdges(buffer, this.getBlockBounds(shot.block().getBlockPos()), this.getShotColor(shot));
         }
      }
   }

   private void predictHandProjectile(
      Projectile projectile, float speed, float yawOffset, float pitchOffset, float partialTick
   ) {
      if (this.isSelectedProjectile(projectile)) {
         Vec3 start = new Vec3(
            Mth.lerp(partialTick, mc.player.xOld, mc.player.getX()),
            Mth.lerp(partialTick, mc.player.yOld, mc.player.getY()) + mc.player.getEyeHeight() - HAND_EYE_Y_OFFSET,
            Mth.lerp(partialTick, mc.player.zOld, mc.player.getZ())
         );
         projectile.setPos(start.x, start.y, start.z);
         projectile.shootFromRotation(
            mc.player, mc.player.getXRot(), mc.player.getYRot() + yawOffset, pitchOffset, speed, 0.0F
         );
         Vec3 movement = mc.player.getKnownMovement();
         Vec3 groundAdjustedMovement = new Vec3(
            movement.x, mc.player.onGround() ? 0.0 : movement.y, movement.z
         );
         projectile.setDeltaMovement(projectile.getDeltaMovement().subtract(groundAdjustedMovement).add(this.smoothedPlayerMovement));
         Prediction.Shot shot = this.predictShot(
            projectile, projectile.position(), projectile.getDeltaMovement(), true
         );
         if (shot != null) {
            this.handShots.add(shot);
         }
      }
   }

   private Prediction.Shot predictShot(Entity entity, Vec3 start, Vec3 velocity, boolean fromHand) {
      List<Vec3> path = new ArrayList<>();
      Vec3 position = start;
      Entity victim = null;
      BlockHitResult blockHit = null;
      Entity owner = this.getProjectileOwner(entity);
      int ticks = 0;
      boolean arrow = entity instanceof AbstractArrow;
      double gravity = entity.getGravity();
      double drag = AIR_DRAG;

      for (int tick = 0; tick < 150; tick++) {
         if (!arrow) {
            velocity = velocity.subtract(0.0, gravity, 0.0).scale(drag);
         }

         Vec3 nextPosition = position.add(velocity);
         if (arrow) {
            velocity = velocity.scale(drag).subtract(0.0, gravity, 0.0);
         }

         ticks = tick + 1;
         BlockHitResult hit = mc.level
            .clip(
               new ClipContext(
                  position, nextPosition, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity
               )
            );
         if (hit.getType() != HitResult.Type.MISS) {
            path.add(hit.getLocation());
            blockHit = hit;
            break;
         }

         path.add(nextPosition);
         position = nextPosition;
      }

      if (path.isEmpty()) {
         return null;
      }

      victim = this.findPathVictim(entity, owner, start, path);
      if (victim != null) {
         ticks = path.size();
      }

      return new Prediction.Shot(
         entity,
         start,
         path,
         ticks,
         victim,
         blockHit,
         fromHand,
         owner
      );
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      this.updateRevision++;
      this.worldShots.clear();
      if (mc.level != null && mc.player != null) {
         for (Entity entity : mc.level.entitiesForRendering()) {
            if (this.isSelectedProjectile(entity) && this.isMovingProjectile(entity) && !(entity.distanceToSqr(mc.player) > MAX_WORLD_SHOT_DISTANCE_SQUARED)) {
               Prediction.Shot shot = this.predictShot(
                  entity, entity.position(), entity.getDeltaMovement(), false
               );
               if (shot != null) {
                  this.worldShots.add(shot);
               }
            }
         }
      }
   }

   private Entity findPathVictim(Entity projectile, Entity owner, Vec3 start, List<Vec3> path) {
      double minX = start.x;
      double minY = start.y;
      double minZ = start.z;
      double maxX = start.x;
      double maxY = start.y;
      double maxZ = start.z;

      for (Vec3 point : path) {
         if (point.x < minX) {
            minX = point.x;
         } else if (point.x > maxX) {
            maxX = point.x;
         }

         if (point.y < minY) {
            minY = point.y;
         } else if (point.y > maxY) {
            maxY = point.y;
         }

         if (point.z < minZ) {
            minZ = point.z;
         } else if (point.z > maxZ) {
            maxZ = point.z;
         }
      }

      AABB searchBounds = new AABB(
            minX,
            minY,
            minZ,
            maxX,
            maxY,
            maxZ
         )
         .inflate(ENTITY_SEARCH_INFLATION);
      List<Entity> candidates = mc.level
         .getEntities(
            projectile,
            searchBounds,
            entity -> entity != owner
               && entity != projectile
               && entity.isAlive()
               && !(entity instanceof ItemEntity)
               && !(entity instanceof Projectile)
         );
      if (candidates.isEmpty()) {
         return null;
      }

      Vec3 segmentStart = start;

      for (int segmentIndex = 0; segmentIndex < path.size(); segmentIndex++) {
         Vec3 segmentEnd = path.get(segmentIndex);
         Entity victim = null;
         double nearestDistanceSquared = INITIAL_VICTIM_DISTANCE_SQUARED;

         for (Entity candidate : candidates) {
            AABB bounds = candidate.getBoundingBox().inflate(candidate.getPickRadius());
            Optional<Vec3> hit = bounds.clip(segmentStart, segmentEnd);
            if (!hit.isEmpty()) {
               double distanceSquared = segmentStart.distanceToSqr(hit.get());
               if (distanceSquared < nearestDistanceSquared) {
                  nearestDistanceSquared = distanceSquared;
                  victim = candidate;
               }
            }
         }

         if (victim != null) {
            if (segmentIndex + 1 < path.size()) {
               path.subList(segmentIndex + 1, path.size()).clear();
            }

            return victim;
         }

         segmentStart = segmentEnd;
      }

      return null;
   }

   private void updateHandShots(float partialTick) {
      this.handShots.clear();
      if (this.fromHand.getValue()) {
         if (mc.options == null || mc.options.getCameraType().isFirstPerson()) {
            ItemStack stack = mc.player.getMainHandItem();
            boolean usingItem = mc.player.isUsingItem();
            if (stack.getItem() instanceof EnderpearlItem) {
               this.predictHandProjectile(new ThrownEnderpearl(mc.level, mc.player, stack), PEARL_SHOOT_SPEED, 0.0F, 0.0F, partialTick);
            } else if (stack.getItem() instanceof SnowballItem) {
               this.predictHandProjectile(new Snowball(mc.level, mc.player, stack), SnowballItem.PROJECTILE_SHOOT_POWER, 0.0F, 0.0F, partialTick);
            } else if (stack.getItem() instanceof ThrowablePotionItem) {
               this.predictHandProjectile(
                  new ThrownPotion(mc.level, mc.player, stack),
                  ThrowablePotionItem.PROJECTILE_SHOOT_POWER,
                  0.0F,
                  POTION_PITCH_OFFSET,
                  partialTick
               );
            } else if (stack.getItem() instanceof TridentItem && usingItem) {
               this.predictHandProjectile(new ThrownTrident(mc.level, mc.player, stack), TRIDENT_SHOOT_SPEED, 0.0F, 0.0F, partialTick);
            } else if (stack.getItem() instanceof BowItem && usingItem) {
               float bowPower = BowItem.getPowerForTime(
                  stack.getUseDuration(mc.player) - mc.player.getUseItemRemainingTicks()
               );
               if (bowPower >= MIN_BOW_POWER) {
                  this.predictHandProjectile(this.createArrow(stack), bowPower * BOW_SPEED_SCALE, 0.0F, 0.0F, partialTick);
               }
            } else if (stack.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(stack)) {
               if (this.hasMultishot(stack)) {
                  this.predictHandProjectile(this.createArrow(stack), MULTISHOT_LEFT_SPEED, MULTISHOT_LEFT_YAW, 0.0F, partialTick);
                  this.predictHandProjectile(this.createArrow(stack), MULTISHOT_CENTER_SPEED, 0.0F, 0.0F, partialTick);
                  this.predictHandProjectile(this.createArrow(stack), MULTISHOT_RIGHT_SPEED, MULTISHOT_RIGHT_YAW, 0.0F, partialTick);
               } else {
                  this.predictHandProjectile(this.createArrow(stack), CROSSBOW_SHOOT_SPEED, 0.0F, 0.0F, partialTick);
               }
            }
         }
      }
   }

   private void preparePathCoordinates(Prediction.Shot shot, float partialTick) {
      this.pathPointCount = 0;
      List<Vec3> path = shot.path();
      if (shot.fromHand()) {
         Vec3 previousPoint = shot.start();
         boolean firstSegment = true;

         for (Vec3 point : path) {
            int subdivisions = firstSegment ? 4 : 1;
            firstSegment = false;

            for (int subdivisionIndex = 1; subdivisionIndex <= subdivisions; subdivisionIndex++) {
               double progress = (double)subdivisionIndex / subdivisions;
               double x = previousPoint.x
                  + (point.x - previousPoint.x) * progress;
               double y = previousPoint.y
                  + (point.y - previousPoint.y) * progress;
               double z = previousPoint.z
                  + (point.z - previousPoint.z) * progress;
               double toCameraX = this.cameraPosition.x - x;
               double toCameraY = this.cameraPosition.y - y;
               double toCameraZ = this.cameraPosition.z - z;
               if (!(
                  Math.sqrt(
                        toCameraX * toCameraX
                           + toCameraY * toCameraY
                           + toCameraZ * toCameraZ
                     )
                     < MIN_HAND_TRAIL_DISTANCE
               )) {
                  this.appendHandPathPoint(x, y, z);
               }
            }

            previousPoint = point;
         }
      } else {
         Entity entity = shot.entity();
         this.appendPathPoint(
            Mth.lerp(partialTick, entity.xOld, entity.getX()),
            Mth.lerp(partialTick, entity.yOld, entity.getY()),
            Mth.lerp(partialTick, entity.zOld, entity.getZ())
         );
         Vec3 start = shot.start();
         if (partialTick > 0.0F) {
            Vec3 firstPoint = path.get(0);
            this.appendPathPoint(
               start.x + (firstPoint.x - start.x) * partialTick,
               start.y + (firstPoint.y - start.y) * partialTick,
               start.z + (firstPoint.z - start.z) * partialTick
            );
         } else {
            this.appendPathPoint(start.x, start.y, start.z);
         }

         for (int pointIndex = 0; pointIndex < path.size(); pointIndex++) {
            Vec3 pathPoint = path.get(pointIndex);
            if (partialTick > 0.0F && pointIndex + 1 < path.size()) {
               Vec3 nextPoint = path.get(pointIndex + 1);
               this.appendPathPoint(
                  pathPoint.x + (nextPoint.x - pathPoint.x) * partialTick,
                  pathPoint.y + (nextPoint.y - pathPoint.y) * partialTick,
                  pathPoint.z + (nextPoint.z - pathPoint.z) * partialTick
               );
            } else {
               this.appendPathPoint(pathPoint.x, pathPoint.y, pathPoint.z);
            }
         }
      }
   }

   private void appendHandPathPoint(double x, double y, double z) {
      this.cameraVector.set((float)(x - this.cameraPosition.x), (float)(y - this.cameraPosition.y), (float)(z - this.cameraPosition.z));
      this.inverseCameraRotation.transform(this.cameraVector);
      sg.InverseCameraBobbing.removeBobbing(this.cameraVector);
      this.cameraRotation.transform(this.cameraVector);
      this.appendPathPoint(
         this.cameraPosition.x + this.cameraVector.x + this.handSideDirection.x * HAND_X_SIDE_OFFSET + this.cameraDown.x * HAND_X_DOWN_OFFSET,
         this.cameraPosition.y + this.cameraVector.y + this.handSideDirection.y * HAND_Y_SIDE_OFFSET + this.cameraDown.y * HAND_Y_DOWN_OFFSET,
         this.cameraPosition.z + this.cameraVector.z + this.handSideDirection.z * HAND_Z_SIDE_OFFSET + this.cameraDown.z * HAND_Z_DOWN_OFFSET
      );
   }

   private boolean projectLabel(Vec3 position) {
      this.projectionPosition.set((float)(position.x - this.cameraPosition.x), (float)(position.y - this.cameraPosition.y), (float)(position.z - this.cameraPosition.z));
      this.inverseCameraRotation.transform(this.projectionPosition);
      this.projectionClip.set(this.projectionPosition.x, this.projectionPosition.y, this.projectionPosition.z, 1.0F);
      this.projection.transform(this.projectionClip);
      if (this.projectionClip.w <= MIN_LABEL_CLIP_W) {
         return false;
      } else {
         float screenX = (this.projectionClip.x / this.projectionClip.w + 1.0F) * this.halfScreenWidth / 2.0F;
         float screenY = (1.0F - this.projectionClip.y / this.projectionClip.w) * this.halfScreenHeight / 2.0F;
         if (!(screenX < LABEL_SCREEN_LEFT_MARGIN)
            && !(screenY < LABEL_SCREEN_TOP_MARGIN)
            && !(screenX > this.halfScreenWidth + LABEL_SCREEN_RIGHT_MARGIN)
            && !(screenY > this.halfScreenHeight + LABEL_SCREEN_BOTTOM_MARGIN)) {
            this.projectedX = screenX;
            this.projectedY = screenY;
            return true;
         } else {
            return false;
         }
      }
   }

   @Override
   protected void onDisabled() {
      super.onDisabled();
      this.worldShots.clear();
      this.handShots.clear();
      this.labelsByEntityId.clear();
   }

   private AABB getBlockBounds(BlockPos position) {
      VoxelShape shape = mc.level.getBlockState(position).getShape(mc.level, position);
      AABB bounds = shape.isEmpty() ? new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : shape.bounds();
      return bounds.move(position.getX(), position.getY(), position.getZ());
   }

   private void flushBuffer(BufferBuilder buffer) {
      MeshData mesh = buffer.build();
      if (mesh != null) {
         com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
      }
   }

   private boolean isSelectedProjectile(Entity entity) {
      if (entity instanceof ThrownEnderpearl) {
         return this.projectileTypes.isSelected(SELECT_PEARL_OPTION);
      }

      if (!(entity instanceof ThrownTrident trident)) {
         if (entity instanceof Snowball) {
            return this.projectileTypes.isSelected(SELECT_SNOWBALL_OPTION);
         } else if (entity instanceof Arrow) {
            return this.projectileTypes.isSelected(SELECT_ARROW_OPTION);
         } else {
            return entity instanceof ThrownPotion ? this.projectileTypes.isSelected(SELECT_POTION_OPTION) : false;
         }
      } else {
         return this.projectileTypes.isSelected(SELECT_TRIDENT_OPTION) && trident.clientSideReturnTridentTickCount <= 0;
      }
   }

   private boolean hasMultishot(ItemStack stack) {
      if (mc.level == null) {
         return false;
      }

      try {
         Holder<Enchantment> multishot = mc.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.MULTISHOT);
         return EnchantmentHelper.getItemEnchantmentLevel(multishot, stack) > 0;
      } catch (Throwable ignoredRegistryFailure) {
         return false;
      }
   }

   private double smoothingFactor(double timeConstantSeconds) {
      return 1.0 - Math.exp(-this.frameSeconds / timeConstantSeconds);
   }

   private boolean isFarImpact(Prediction.Shot shot) {
      Vec3 impact = shot.path().get(shot.path().size() - 1);
      return impact.distanceToSqr(mc.player.getEyePosition()) > FAR_IMPACT_DISTANCE_SQUARED;
   }

   private void renderLabelPlans(GuiGraphics graphics) {
      if (this.activePlanCount != 0) {
         if (this.layerRectangles.length < this.activePlanCount * 4) {
            this.layerRectangles = new float[this.activePlanCount * 4];
            this.layerIndices = new int[this.activePlanCount];
         }

         for (int rectangleIndex = 0; rectangleIndex < this.activePlanCount; rectangleIndex++) {
            Prediction.Plan plan = this.planPool.get(rectangleIndex);
            int offset = rectangleIndex * 4;
            this.layerRectangles[offset] = plan.scaledX;
            this.layerRectangles[offset + 1] = plan.scaledY;
            this.layerRectangles[offset + 2] = plan.scaledWidth;
            this.layerRectangles[offset + 3] = plan.scaledHeight;
         }

         int layerCount = sg.RectangleLayers.assignLayers(this.layerRectangles, this.activePlanCount, this.layerIndices);

         while (this.plansByLayer.size() < layerCount) {
            this.plansByLayer.add(new ArrayList<>());
         }

         for (int clearLayerIndex = 0; clearLayerIndex < layerCount; clearLayerIndex++) {
            this.plansByLayer.get(clearLayerIndex).clear();
         }

         for (int planIndex = 0; planIndex < this.activePlanCount; planIndex++) {
            this.plansByLayer.get(this.layerIndices[planIndex]).add(this.planPool.get(planIndex));
         }

         for (int renderLayerIndex = 0; renderLayerIndex < layerCount; renderLayerIndex++) {
            this.renderLabelBatch(graphics, this.plansByLayer.get(renderLayerIndex));
         }
      }
   }

   private void updateHandMarks() {
      double transitionSeconds = MARK_TRANSITION_SECONDS;

      for (int markIndex = 0; markIndex < this.handMarks.length; markIndex++) {
         Prediction.Mark mark = this.handMarks[markIndex];
         mark.visibilityAnimation.update();
         mark.positionAnimation.update();
         BlockHitResult hit = null;
         if (markIndex < this.handShots.size()) {
            Prediction.Shot shot = this.handShots.get(markIndex);
            if (shot.victim() == null && shot.block() != null && this.usesBlockOutline(shot)) {
               hit = shot.block();
            }
         }

         if (hit == null) {
            if (mark.visible) {
               mark.visibilityAnimation.animate(0.0, transitionSeconds, Easings.EXPO_OUT);
            }

            mark.visible = false;
            mark.blockPosition = null;
         } else {
            BlockPos blockPosition = hit.getBlockPos();
            AABB bounds = this.getBlockBounds(blockPosition);
            if (!mark.visible) {
               mark.fromBounds = bounds;
               mark.targetBounds = bounds;
               mark.positionAnimation.setValue(1.0);
               mark.visibilityAnimation.animate(1.0, transitionSeconds, Easings.EXPO_OUT);
               mark.visible = true;
            } else if (!blockPosition.equals(mark.blockPosition)) {
               mark.fromBounds = this.interpolateMarkBounds(mark);
               mark.targetBounds = bounds;
               mark.positionAnimation.setValue(0.0);
               mark.positionAnimation.animate(1.0, transitionSeconds, Easings.EXPO_OUT);
            }

            mark.blockPosition = blockPosition;
         }
      }
   }

   private void emitTrailRibbon(BufferBuilder buffer, int color, double displayedPointCount, double opacity) {
      this.trailSink.buffer = buffer;
      this.ribbonBuilder
         .emitRibbon(
            this.pathCoordinates,
            this.pathPointCount,
            displayedPointCount,
            opacity,
            RIBBON_WIDTH_PIXELS,
            ColorUtils.multiplyAlpha(color, (float)opacity),
            ColorUtils.multiplyAlpha(color, 0.0F),
            this.trailSink
         );
   }

   private AABB interpolateMarkBounds(Prediction.Mark mark) {
      if (mark.fromBounds != null && mark.targetBounds != null) {
         double progress = mark.positionAnimation.getValue();
         return new AABB(
            mark.fromBounds.minX + (mark.targetBounds.minX - mark.fromBounds.minX) * progress,
            mark.fromBounds.minY + (mark.targetBounds.minY - mark.fromBounds.minY) * progress,
            mark.fromBounds.minZ + (mark.targetBounds.minZ - mark.fromBounds.minZ) * progress,
            mark.fromBounds.maxX + (mark.targetBounds.maxX - mark.fromBounds.maxX) * progress,
            mark.fromBounds.maxY + (mark.targetBounds.maxY - mark.fromBounds.maxY) * progress,
            mark.fromBounds.maxZ + (mark.targetBounds.maxZ - mark.fromBounds.maxZ) * progress
         );
      } else {
         return mark.targetBounds;
      }
   }

   private void renderLabels(GuiGraphics graphics) {
      for (Prediction.Shot shot : this.worldShots) {
         Prediction.Label label = this.labelsByEntityId
            .computeIfAbsent(shot.entity().getId(), entityId -> new Prediction.Label());
         label.position = shot.path().get(shot.path().size() - 1);
         if (label.lastUpdateRevision != this.updateRevision) {
            label.lastUpdateRevision = this.updateRevision;
            label.component = this.getProjectileName(shot.entity())
               .copy()
               .append(Component.literal(String.format(Locale.ROOT, FLIGHT_TIME_FORMAT, shot.ticks() / TICKS_PER_SECOND)));
            label.itemStack = this.getProjectileStack(shot.entity());
            label.textWidth = INVALID_LABEL_WIDTH;
         }

         label.seen = true;
         if (!label.visible) {
            label.visible = true;
            label.visibilityAnimation.animate(1.0, LABEL_FADE_IN_SECONDS, Easings.EXPO_OUT);
         }
      }

      this.theme.updateMaterialStyle(1.0F);
      this.activePlanCount = 0;
      Iterator<Entry<Integer, Prediction.Label>> iterator = this.labelsByEntityId.entrySet().iterator();

      while (iterator.hasNext()) {
         Prediction.Label cachedLabel = iterator.next().getValue();
         cachedLabel.visibilityAnimation.update();
         if (!cachedLabel.seen && cachedLabel.visible) {
            cachedLabel.visible = false;
            cachedLabel.visibilityAnimation.animate(0.0, LABEL_FADE_OUT_SECONDS, Easings.EXPO_OUT);
         }

         if (!cachedLabel.seen && cachedLabel.visibilityAnimation.getValue() < MIN_LABEL_VISIBILITY) {
            iterator.remove();
         } else {
            this.queueLabelPlan(cachedLabel);
            cachedLabel.seen = false;
         }
      }

      this.renderLabelPlans(graphics);
   }

   private AABB getInterpolatedEntityBounds(Entity entity, float partialTick) {
      return entity.getBoundingBox()
         .move(
            Mth.lerp(partialTick, entity.xOld, entity.getX()) - entity.getX(),
            Mth.lerp(partialTick, entity.yOld, entity.getY()) - entity.getY(),
            Mth.lerp(partialTick, entity.zOld, entity.getZ()) - entity.getZ()
         );
   }

   private static final class Label {
      private final Animation visibilityAnimation = new Animation();
      private Vec3 position = Vec3.ZERO;
      private Component component = Component.empty();
      private ItemStack itemStack = ItemStack.EMPTY;
      private boolean seen;
      private boolean visible;
      private int lastUpdateRevision = -1;
      private float textWidth;
      private static final float INITIAL_TEXT_WIDTH = -1.0F;

      private Label() {
         this.textWidth = INITIAL_TEXT_WIDTH;
      }
   }

   private static final class Mark {
      private final Animation visibilityAnimation = new Animation();
      private final Animation positionAnimation = new Animation();
      private AABB fromBounds;
      private AABB targetBounds;
      private BlockPos blockPosition;
      private boolean visible;
   }

   private static final class Plan {
      private float centerX;
      private float centerY;
      private float scale;
      private float x;
      private float y;
      private float width;
      private float height;
      private float scaledX;
      private float scaledY;
      private float scaledWidth;
      private float scaledHeight;
      private float opacity;
      private int alphaByte;
      private ItemStack stack = ItemStack.EMPTY;
      private Component text = Component.empty();
   }

   private record Shot(Entity entity, Vec3 start, List<Vec3> path, int ticks, Entity victim, BlockHitResult block, boolean fromHand, Entity owner) {
   }

   private final class TrailSink implements sg.TrailRibbonMeshBuilder.Sink {
      private BufferBuilder buffer;

      @Override
      public void vertex(double x, double y, double z, int color) {
         Prediction.this.emitVertex(this.buffer, x, y, z, color);
      }
   }
}
