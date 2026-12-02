package britva.client.module.impl.player;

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
import britva.client.setting.ModeSetting;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.SliderSetting;
import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import britva.client.util.time.Stopwatch;
import britva.client.util.world.ClientWorldUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import sg.LazyValue;
import sg.WorldLineQuads;
import com.mojang.blaze3d.vertex.BufferUploader;
import sg.ShaderGuiDrawing;

public class EventHelper extends Module {
   public static sg.LazyValue<EventHelper> INSTANCE = sg.LazyValue.of(() -> Module.getModule(EventHelper.class));
   public ModeSetting eventMode;
   public BooleanSetting hidePlayers;
   public SliderSetting keepPlayersRadius;
   BooleanSetting renderItems;
   BooleanSetting renderBestChest;
   BooleanSetting autoLoot;
   MultiSelectSetting itemTypes;
   int playerRemovalInitialization;
   boolean previousHidePlayers;
   private Matrix4f projection;
   private Vec3 cameraPosition;
   private final Quaternionf inverseCameraRotation;
   private float halfScreenWidth;
   private float halfScreenHeight;
   private final Map<Integer, EventHelper.State> itemStates;
   private long lastPredictionUpdateMillis;
   private static final long йI = 50L;
   private static final int е9 = 40;
   private static final int ех = 2;
   private static final double 西ю = 2.0;
   private static final long йК = 250L;
   private long lastChestScanMillis;
   private BlockPos bestChest;
   private final EventHelper.ChestState chestState;
   private final Stopwatch lootStopwatch;
   private static final String MODULE_NAME = "EventHelper";
   private static final String MODULE_DESCRIPTION = "Помощник по ивентам";
   private static final String EVENT_MODE_LABEL = "Ивент";
   private static final String DEFAULT_EVENT_MODE = "Маяк";
   private static final String BEACON_OPTION = "Маяк";
   private static final String METEORITE_OPTION = "Метеорит";
   private static final String VOLCANO_OPTION = "Вулкан";
   private static final String GEYSER_OPTION = "Гейзер";
   private static final String HIDE_PLAYERS_LABEL = "Удалять игроков";
   private static final String HIDE_PLAYERS_DESCRIPTION = "Настройки";
   private static final String KEEP_PLAYERS_RADIUS_LABEL = "Не удалять в радиусе";
   private static final float DEFAULT_KEEP_PLAYERS_RADIUS = 5.0F;
   private static final float MIN_KEEP_PLAYERS_RADIUS = 3.0F;
   private static final float MAX_KEEP_PLAYERS_RADIUS = 10.0F;
   private static final String KEEP_PLAYERS_RADIUS_DESCRIPTION = "Настройки";
   private static final String RENDER_ITEMS_LABEL = "Подсветка предметов";
   private static final String RENDER_ITEMS_DESCRIPTION = "Настройки";
   private static final String RENDER_BEST_CHEST_LABEL = "Подсветка лучшего сундука";
   private static final String RENDER_BEST_CHEST_DESCRIPTION = "Настройки";
   private static final String AUTO_LOOT_LABEL = "Автолут сундука";
   private static final String AUTO_LOOT_DESCRIPTION = "Настройки";
   private static final String ITEM_TYPES_LABEL = "Предметы";
   private static final String SHELL_OPTION = "Раковина";
   private static final String DYE_OPTION = "Краситель";
   private static final String GUNPOWDER_OPTION = "Порох";
   private static final String MEMBRANE_OPTION = "Мембрана";
   private static final String ITEM_TYPES_DESCRIPTION = "Настройки";
   private static final String EVENTS_SEARCH_ALIAS = "ивенты";
   private static final String HELPER_SEARCH_ALIAS = "помощник";
   private static final String RUSSIAN_HELPER_SEARCH_ALIAS = "хелпер";
   private static final String VOLCANO_SEARCH_ALIAS = "вулкан";
   private static final String BEACON_SEARCH_ALIAS = "маяк";
   private static final String GEYSER_SEARCH_ALIAS = "гейзер";
   private static final String METEORITE_SEARCH_ALIAS = "метеорит";
   private static final String AUTO_LOOT_SEARCH_ALIAS = "автолут";
   private static final String HIDE_SEARCH_ALIAS = "удалять";
   private static final String HIDING_SEARCH_ALIAS = "удаление";
   private static final String PLAYERS_SEARCH_ALIAS = "игроки";
   private static final String REMOVE_PLAYERS_SEARCH_ALIAS = "removeplayers";
   private static final String AUTO_MYST_RUSSIAN_SEARCH_ALIAS = "автомист";
   private static final String CHEST_STEALER_RUSSIAN_SEARCH_ALIAS = "честстилер";
   private static final String STEALER_SEARCH_ALIAS = "стилер";
   private static final String AUTO_MYST_SEARCH_ALIAS = "automyst";
   private static final String CHEST_STEALER_SEARCH_ALIAS = "cheststealer";
   private static final String MYSTIC_CHEST_TITLE_FRAGMENT = "мистический сундук";
   private static final double LOOT_DELAY_MILLIS = 150.0;
   private static final String PLAYER_RADIUS_VOLCANO_OPTION = "Вулкан";
   private static final String PLAYER_RADIUS_GEYSER_OPTION = "Гейзер";
   private static final float MIN_CHEST_BOX_VISIBILITY = 0.01F;
   private static final long PREDICTION_UPDATE_INTERVAL_MILLIS = 50L;
   private static final String RENDER_ITEMS_VOLCANO_OPTION = "Вулкан";
   private static final String RENDER_ITEMS_GEYSER_OPTION = "Гейзер";
   private static final float AIRBORNE_CONFIRMATION_TICKS = 4.0F;
   private static final float MIN_ITEM_STATE_VISIBILITY = 0.01F;
   private static final String BEST_CHEST_BEACON_OPTION = "Маяк";
   private static final String BEST_CHEST_METEORITE_OPTION = "Метеорит";
   private static final long CHEST_SCAN_INTERVAL_MILLIS = 250L;
   private static final String METEORITE_RANKING_OPTION = "Метеорит";
   private static final int INITIAL_CHEST_SCORE = Integer.MAX_VALUE;
   private static final double MAX_CHEST_DISTANCE_SQUARED = 400.0;
   private static final double CHEST_CENTER_X_OFFSET = 0.5;
   private static final double CHEST_CENTER_Y_OFFSET = 0.5;
   private static final double CHEST_CENTER_Z_OFFSET = 0.5;
   private static final double PLAYER_CHEST_RADIUS = 2.0;
   private static final double MIN_LOOK_DISTANCE = 0.01;
   private static final double MAX_LOOK_DISTANCE = 8.0;
   private static final double MIN_LOOK_DOT = 0.94;
   private static final float CHEST_BOX_HALF_SIZE_SCALE = 0.5F;
   private static final double CHEST_BOX_LINE_WIDTH = 2.0;
   private static final double CHEST_LABEL_CENTER_X_OFFSET = 0.5;
   private static final double CHEST_LABEL_CENTER_Y_OFFSET = 0.5;
   private static final double CHEST_LABEL_CENTER_Z_OFFSET = 0.5;
   private static final double CHEST_TARGET_CHANGE_DISTANCE = 0.01;
   private static final float MIN_CHEST_LABEL_VISIBILITY = 0.01F;
   private static final double CHEST_LABEL_Y_OFFSET = 0.7;
   private static final float CHEST_LABEL_ALPHA_SCALE = 255.0F;
   private static final String BEST_CHEST_LABEL = "Лучший сундук";
   private static final float CHEST_LABEL_FONT_SIZE = 14.0F;
   private static final float CHEST_LABEL_PADDING = 5.0F;
   private static final float CHEST_LABEL_MIN_SCALE = 0.6F;
   private static final float CHEST_LABEL_VISIBILITY_SCALE = 0.4F;
   private static final float CHEST_LABEL_RADIUS = 3.0F;
   private static final float CHEST_LABEL_BACKGROUND_ALPHA = 170.0F;
   private static final String DYE_NAME_FRAGMENT = "Упс.";
   private static final String DYE_MATCH_OPTION = "Краситель";
   private static final String DYE_LABEL = "Краситель";
   private static final String MEMBRANE_NAME_FRAGMENT = "Упс.";
   private static final String MEMBRANE_MATCH_OPTION = "Мембрана";
   private static final String MEMBRANE_LABEL = "Мембрана";
   private static final String GUNPOWDER_NAME_FRAGMENT = "Упс.";
   private static final String GUNPOWDER_MATCH_OPTION = "Порох";
   private static final String GUNPOWDER_LABEL = "Порох";
   private static final String SHELL_NAME_FRAGMENT = "Упс.";
   private static final String SHELL_MATCH_OPTION = "Раковина";
   private static final String SHELL_LABEL = "Раковина";
   private static final float MIN_ITEM_LABEL_VISIBILITY = 0.01F;
   private static final double ITEM_TARGET_CHANGE_DISTANCE = 0.01;
   private static final double ITEM_TELEPORT_DISTANCE = 3.0;
   private static final double ITEM_LABEL_Y_OFFSET = 0.5;
   private static final float ITEM_LABEL_ALPHA_SCALE = 255.0F;
   private static final float MIN_DISPLAYED_FALL_TICKS = 5.0F;
   private static final String FALL_SECONDS_FORMAT = "%.1f";
   private static final float TICKS_PER_SECOND = 20.0F;
   private static final float ITEM_LABEL_FONT_SIZE = 14.0F;
   private static final float ITEM_LABEL_PADDING = 4.0F;
   private static final float ITEM_TEXT_GAP = 18.0F;
   private static final float ITEM_LABEL_MIN_SCALE = 0.6F;
   private static final float ITEM_LABEL_VISIBILITY_SCALE = 0.4F;
   private static final float ITEM_LABEL_RADIUS = 3.0F;
   private static final float ITEM_LABEL_BACKGROUND_ALPHA = 150.0F;
   private static final float ITEM_ICON_X_OFFSET = 4.0F;
   private static final float ITEM_ICON_CENTER_HEIGHT = 25.0F;
   private static final float ITEM_ICON_SIZE = 23.0F;
   private static final float ITEM_LABEL_TEXT_X_OFFSET = 18.0F;
   private static final double MAX_GROUND_PROBE_SPEED = 0.1;
   private static final double GROUND_PROBE_Y_OFFSET = -0.3;
   private static final double ITEM_HALF_WIDTH_DIVISOR = 2.0;
   private static final double LANDING_SMOOTH_SNAP_DISTANCE = 2.0;
   private static final double LANDING_SMOOTH_PROGRESS = 0.25;
   private static final double SLIDE_X_DRAG = 0.6;
   private static final double SLIDE_Z_DRAG = 0.6;
   private static final double MIN_SLIDE_SPEED_SQUARED = 1.0E-4;
   private static final float MIN_CLIP_W = 0.05F;
   private static final double WATER_DRAG = 0.8;
   private static final double AIR_DRAG = 0.98;
   private static final double GRAVITY_ACCELERATION = -0.04;
   private static final String ITEM_TYPES_VOLCANO_VISIBILITY = "Вулкан";
   private static final String ITEM_TYPES_GEYSER_VISIBILITY = "Гейзер";
   private static final String AUTO_LOOT_BEACON_VISIBILITY = "Маяк";
   private static final String AUTO_LOOT_METEORITE_VISIBILITY = "Метеорит";
   private static final String BEST_CHEST_BEACON_VISIBILITY = "Маяк";
   private static final String BEST_CHEST_METEORITE_VISIBILITY = "Метеорит";
   private static final String RENDER_ITEMS_VOLCANO_VISIBILITY = "Вулкан";
   private static final String RENDER_ITEMS_GEYSER_VISIBILITY = "Гейзер";
   private static final String RADIUS_VOLCANO_VISIBILITY = "Вулкан";
   private static final String RADIUS_GEYSER_VISIBILITY = "Гейзер";
   private static final String HIDE_PLAYERS_BEACON_VISIBILITY = "Маяк";
   private static final String HIDE_PLAYERS_METEORITE_VISIBILITY = "Метеорит";
   private static final String HIDE_PLAYERS_VOLCANO_VISIBILITY = "Вулкан";
   private static final String HIDE_PLAYERS_GEYSER_VISIBILITY = "Гейзер";

   private void findBestChest() {
      if (mc.player != null && mc.level != null) {
         List<Player> players = new ArrayList<>();

         for (Player candidatePlayer : mc.level.players()) {
            if (candidatePlayer != mc.player
               && candidatePlayer instanceof AbstractClientPlayer
               && !candidatePlayer.isRemoved()) {
               players.add(candidatePlayer);
            }
         }

         boolean meteorite = this.eventMode.isSelected(METEORITE_RANKING_OPTION);
         BlockPos bestPosition = null;
         int bestScore = INITIAL_CHEST_SCORE;
         double maxDistanceSquared = MAX_CHEST_DISTANCE_SQUARED;
         Vec3 playerPosition = mc.player.position();
         int playerChunkX = mc.player.chunkPosition().x;
         int playerChunkZ = mc.player.chunkPosition().z;

         for (int chunkX = playerChunkX - 2;
            chunkX <= playerChunkX + 2;
            chunkX++
         ) {
            for (int chunkZ = playerChunkZ - 2;
               chunkZ <= playerChunkZ + 2;
               chunkZ++
            ) {
               LevelChunk chunk = mc.level.getChunkSource().getChunkNow(chunkX, chunkZ);
               if (chunk != null) {
                  for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                     if (blockEntity instanceof EnderChestBlockEntity) {
                        BlockPos chestPosition = blockEntity.getBlockPos();
                        Vec3 chestCenter = new Vec3(
                           chestPosition.getX() + CHEST_CENTER_X_OFFSET, chestPosition.getY() + CHEST_CENTER_Y_OFFSET, chestPosition.getZ() + CHEST_CENTER_Z_OFFSET
                        );
                        if (!(playerPosition.distanceToSqr(chestCenter) > maxDistanceSquared)) {
                           int nearbyPlayers = 0;
                           int lookingPlayers = 0;

                           for (Player player : players) {
                              if (this.isLookingAtChest(player, chestCenter)) {
                                 lookingPlayers++;
                              }

                              if (!meteorite) {
                                 double distance = player.position().distanceTo(chestCenter);
                                 if (distance <= PLAYER_CHEST_RADIUS) {
                                    nearbyPlayers++;
                                 }
                              }
                           }

                           int score = meteorite
                              ? lookingPlayers
                              : nearbyPlayers * 2 + lookingPlayers;
                           if (score < bestScore) {
                              bestScore = score;
                              bestPosition = chestPosition;
                           }
                        }
                     }
                  }
               }
            }
         }

         this.bestChest = bestPosition;
      } else {
         this.bestChest = null;
      }
   }

   private EventHelper.Prediction predictItemLanding(ItemEntity item, Vec3 previousLanding) {
      Vec3 initialVelocity = item.getDeltaMovement();
      Vec3 position = item.position();
      boolean groundBelow = false;
      if (Math.abs(initialVelocity.y) < MAX_GROUND_PROBE_SPEED) {
         ClipContext groundProbe = new ClipContext(
            position,
            position.add(0.0, GROUND_PROBE_Y_OFFSET, 0.0),
            ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,
            item
         );
         groundBelow = mc.level.clip(groundProbe).getType() == HitResult.Type.BLOCK;
      }

      if (!item.onGround() && !groundBelow) {
         Vec3 velocity = initialVelocity;
         double halfWidth = item.getBbWidth() / ITEM_HALF_WIDTH_DIVISOR;
         double height = item.getBbHeight();
         Vec3 landing = position;
         int fallTicks = 0;

         for (int tick = 0; tick < 300; tick++) {
            AABB box = new AABB(
               position.x - halfWidth,
               position.y,
               position.z - halfWidth,
               position.x + halfWidth,
               position.y + height,
               position.z + halfWidth
            );
            Vec3 movement = this.clipVerticalMovement(box, velocity, item);
            boolean landed = movement.y != velocity.y && velocity.y < 0.0;
            Vec3 nextPosition = position.add(movement);
            fallTicks++;
            if (landed) {
               landing = this.simulateGroundSlide(
                  nextPosition, new Vec3(movement.x, 0.0, movement.z), item
               );
               break;
            }

            position = nextPosition;
            velocity = this.applyItemPhysics((Entity)item, velocity);
            landing = position;
            if (position.y < mc.level.getMinY()) {
               break;
            }
         }

         Vec3 smoothedLanding = previousLanding == null
            ? landing
            : this.smoothLanding(previousLanding, landing);
         return new EventHelper.Prediction(landing, smoothedLanding, fallTicks);
      } else {
         Vec3 groundedPosition = position;
         return new EventHelper.Prediction(
            groundedPosition,
            previousLanding == null ? groundedPosition : this.smoothLanding(previousLanding, groundedPosition),
            0.0F
         );
      }
   }

   private void renderChestLabel(GuiGraphics graphics) {
      boolean hasChest = this.bestChest != null;
      this.chestState.visibilityAnimation.animateTo(hasChest ? 1.0F : 0.0F);
      float visibility = this.chestState.visibilityAnimation.getValue();
      if (hasChest) {
         Vec3 chestCenter = new Vec3(this.bestChest.getX() + CHEST_LABEL_CENTER_X_OFFSET, this.bestChest.getY() + CHEST_LABEL_CENTER_Y_OFFSET, this.bestChest.getZ() + CHEST_LABEL_CENTER_Z_OFFSET);
         if (this.chestState.displayPosition == null) {
            this.chestState.displayPosition = chestCenter;
            this.chestState.fromPosition = chestCenter;
            this.chestState.targetPosition = chestCenter;
            this.chestState.positionAnimation.snapTo(1.0F);
         }

         if (this.chestState.targetPosition == null || this.chestState.targetPosition.distanceTo(chestCenter) > CHEST_TARGET_CHANGE_DISTANCE) {
            this.chestState.fromPosition = this.chestState.displayPosition;
            this.chestState.targetPosition = chestCenter;
            this.chestState.positionAnimation.snapTo(0.0F);
         }

         this.chestState.positionAnimation.animateTo(1.0F);
         float positionProgress = this.chestState.positionAnimation.getValue();
         this.chestState.displayPosition = this.chestState.fromPosition.add(this.chestState.targetPosition.subtract(this.chestState.fromPosition).scale(positionProgress));
      }

      if (!(visibility <= MIN_CHEST_LABEL_VISIBILITY) && this.chestState.displayPosition != null) {
         Vec3 labelPosition = this.chestState.displayPosition.add(0.0, CHEST_LABEL_Y_OFFSET, 0.0);
         Vec3 screenPosition = this.project(labelPosition.x, labelPosition.y, labelPosition.z);
         if (screenPosition != null) {
            float screenX = (float)screenPosition.x;
            float screenY = (float)screenPosition.y;
            int alphaByte = Math.round(CHEST_LABEL_ALPHA_SCALE * visibility);
            String label = BEST_CHEST_LABEL;
            FontRenderer font = Fonts.V8.get(CHEST_LABEL_FONT_SIZE);
            float textWidth = font.stringWidth(label);
            float lineHeight = font.fontHeight();
            float padding = CHEST_LABEL_PADDING;
            float panelWidth = textWidth + padding * 2.0F;
            float panelHeight = lineHeight + padding * 2.0F;
            float panelX = screenX - panelWidth / 2.0F;
            float panelY = screenY - panelHeight;
            float scale = CHEST_LABEL_MIN_SCALE + CHEST_LABEL_VISIBILITY_SCALE * visibility;
            GuiTransform.pushScale(screenX, screenY, scale);

            try {
               sg.ShaderGuiDrawing.Rounded.draw(
                  panelX,
                  Math.round(panelY),
                  panelWidth,
                  panelHeight,
                  CHEST_LABEL_RADIUS,
                  ColorUtils.argb(29, 29, 29, Math.round(CHEST_LABEL_BACKGROUND_ALPHA * visibility))
               );
               font.drawString(
                  label,
                  panelX + padding,
                  panelY + (panelHeight - lineHeight) / 2.0F,
                  ColorUtils.argb(255, 255, 255, alphaByte)
               );
            } finally {
               GuiTransform.pop();
            }
         }
      }
   }

   private void renderChestBox(Vec3 position, float visibility) {
      Vec3 cameraPosition = mc.gameRenderer.getMainCamera().getPosition();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableDepthTest();
      RenderSystem.disableCull();
      RenderSystem.setShader(CoreShaders.POSITION_COLOR);
      BufferBuilder buffer = sg.WorldLineQuads.begin();
      float halfSize = CHEST_BOX_HALF_SIZE_SCALE * visibility;
      double centerX = position.x - cameraPosition.x;
      double centerY = position.y - cameraPosition.y;
      double centerZ = position.z - cameraPosition.z;
      double minX = centerX - halfSize;
      double minY = centerY - halfSize;
      double minZ = centerZ - halfSize;
      double maxX = centerX + halfSize;
      double maxY = centerY + halfSize;
      double maxZ = centerZ + halfSize;
      float[] color = new float[]{1.0F, 1.0F, 1.0F, visibility};
      sg.WorldLineQuads.appendBoxOutline(
         buffer,
         minX,
         minY,
         minZ,
         maxX,
         maxY,
         maxZ,
         sg.WorldLineQuads.screenWidthScale(CHEST_BOX_LINE_WIDTH),
         color
      );
      com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(buffer.buildOrThrow());
      RenderSystem.enableCull();
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   @Override
   protected void onDisabled() {
      super.onDisabled();
      if (this.hidePlayers.getValue() && mc.level != null) {
         for (Player player : mc.level.players()) {
            if (player instanceof AbstractClientPlayer && player != mc.player) {
               player.setBoundingBox(player.makeBoundingBox());
            }
         }
      }

      this.bestChest = null;
   }

   private Vec3 smoothLanding(Vec3 previousLanding, Vec3 landing) {
      double distance = previousLanding.distanceTo(landing);
      double progress = distance > LANDING_SMOOTH_SNAP_DISTANCE ? 1.0 : LANDING_SMOOTH_PROGRESS;
      return previousLanding.add(landing.subtract(previousLanding).scale(progress));
   }

   @Subscribe
   public void onPlayerUpdate(PlayerUpdateEvent event) {
      if (this.autoLoot.getValue()
         && mc.screen instanceof AbstractContainerScreen<?> screen
         && screen.getMenu() instanceof ChestMenu chestMenu
         && screen.getTitle().getString().toLowerCase().contains(MYSTIC_CHEST_TITLE_FRAGMENT)) {
         if (!this.lootStopwatch.hasElapsed(LOOT_DELAY_MILLIS, true)) {
            return;
         }

         int chestSlots = chestMenu.getRowCount() * 9;
         boolean cooldownActive = false;

         for (int cooldownSlot = 0; cooldownSlot < chestSlots; cooldownSlot++) {
            ItemStack stack = chestMenu.getSlot(cooldownSlot).getItem();
            if (!stack.isEmpty() && mc.player.getCooldowns().isOnCooldown(stack)) {
               cooldownActive = true;
               break;
            }
         }

         if (cooldownActive) {
            return;
         }

         List<Integer> occupiedSlots = new ArrayList<>();

         for (int scanSlot = 0; scanSlot < chestSlots; scanSlot++) {
            if (!chestMenu.getSlot(scanSlot).getItem().isEmpty()) {
               occupiedSlots.add(scanSlot);
            }
         }

         if (occupiedSlots.isEmpty()) {
            return;
         }

         int selectedSlot = occupiedSlots.get((int)(Math.random() * occupiedSlots.size()));
         mc.gameMode.handleInventoryMouseClick(chestMenu.containerId, selectedSlot, 0, ClickType.QUICK_MOVE, mc.player);
         this.lootStopwatch.reset();
      }

      if (this.playerRemovalInitialization == -1) {
         this.previousHidePlayers = this.hidePlayers.getValue();
         this.playerRemovalInitialization = 0;
      } else {
         if (this.previousHidePlayers != this.hidePlayers.getValue()) {
            if (this.previousHidePlayers) {
               for (Player restorePlayer : mc.level.players()) {
                  if (restorePlayer instanceof AbstractClientPlayer && restorePlayer != mc.player) {
                     restorePlayer.setBoundingBox(restorePlayer.makeBoundingBox());
                  }
               }
            }

            this.previousHidePlayers = this.hidePlayers.getValue();
         }

         if (mc.player != null && mc.level != null) {
            if (this.hidePlayers.getValue()) {
               for (Player player : mc.level.players()) {
                  if (player instanceof AbstractClientPlayer && player != mc.player) {
                     boolean hidePlayer;
                     if (!this.eventMode.isSelected(PLAYER_RADIUS_VOLCANO_OPTION) && !this.eventMode.isSelected(PLAYER_RADIUS_GEYSER_OPTION)) {
                        hidePlayer = true;
                     } else {
                        hidePlayer = mc.player.distanceTo(player) > this.keepPlayersRadius.getValue().intValue();
                     }

                     if (hidePlayer) {
                        player.setBoundingBox(
                           new AABB(
                              player.getX(),
                              player.getY(),
                              player.getZ(),
                              player.getX(),
                              player.getY(),
                              player.getZ()
                           )
                        );
                     } else {
                        player.setBoundingBox(player.makeBoundingBox());
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public void onOverlayRender(RenderEvent.HudRenderEvent.PostCameraOverlayRenderEvent event) {
      if (mc.level != null && mc.player != null) {
         Camera camera = mc.gameRenderer.getMainCamera();
         this.cameraPosition = camera.getPosition();
         this.inverseCameraRotation.set(camera.rotation()).conjugate();
         this.halfScreenWidth = mc.getWindow().getWidth() / 2.0F;
         this.halfScreenHeight = mc.getWindow().getHeight() / 2.0F;
         GuiGraphics graphics = event.getGraphics();
         long nowMillis = System.currentTimeMillis();
         boolean updatePredictions = nowMillis - this.lastPredictionUpdateMillis >= PREDICTION_UPDATE_INTERVAL_MILLIS;
         if (updatePredictions) {
            this.lastPredictionUpdateMillis = nowMillis;
         }

         if (this.renderItems.getValue() && (this.eventMode.isSelected(RENDER_ITEMS_VOLCANO_OPTION) || this.eventMode.isSelected(RENDER_ITEMS_GEYSER_OPTION))) {
            this.itemStates.values().forEach(state -> state.seen = false);

            for (Entity entity : mc.level.entitiesForRendering()) {
               if (entity instanceof ItemEntity item) {
                  ItemStack stack = item.getItem();
                  if (!stack.isEmpty()) {
                     EventHelper.State cachedState = this.itemStates.get(item.getId());
                     String label = cachedState != null
                        ? cachedState.label
                        : this.getSelectedItemLabel(stack);
                     if (label != null) {
                        EventHelper.State state = cachedState != null
                           ? cachedState
                           : this.itemStates.computeIfAbsent(item.getId(), entityId -> new EventHelper.State());
                        state.seen = true;
                        state.label = label;
                        state.stack = stack.copy();
                        state.onGround = item.onGround();
                        state.ageTicks = item.tickCount;
                        if (updatePredictions || !state.predictionInitialized) {
                           EventHelper.Prediction prediction = this.predictItemLanding(item, state.predictedLanding);
                           state.predictedLanding = prediction.smoothLanding;
                           state.latestFallTicks = prediction.fallTicks;
                           state.predictionInitialized = true;
                           if (state.displayedFallTicks <= 1.0F && prediction.fallTicks > AIRBORNE_CONFIRMATION_TICKS) {
                              state.airborneConfirmations++;
                              if (state.airborneConfirmations >= 3) {
                                 state.displayedFallTicks = prediction.fallTicks;
                              }
                           } else {
                              state.airborneConfirmations = 0;
                              state.displayedFallTicks = prediction.fallTicks;
                           }
                        }
                     }
                  }
               }
            }

            Iterator<Entry<Integer, EventHelper.State>> iterator = this.itemStates.entrySet().iterator();

            while (iterator.hasNext()) {
               Entry<Integer, EventHelper.State> entry = iterator.next();
               EventHelper.State renderState = entry.getValue();
               renderState.visibilityAnimation.animateTo(renderState.seen ? 1.0F : 0.0F);
               if (!renderState.seen && renderState.visibilityAnimation.getValue() <= MIN_ITEM_STATE_VISIBILITY) {
                  iterator.remove();
               } else if (renderState.predictedLanding != null && renderState.stack != null && !renderState.stack.isEmpty()) {
                  this.renderItemLabel(graphics, renderState);
               }
            }
         } else if (!this.itemStates.isEmpty()) {
            this.itemStates.clear();
         }

         boolean findBestChest = this.renderBestChest.getValue()
            && (this.eventMode.isSelected(BEST_CHEST_BEACON_OPTION) || this.eventMode.isSelected(BEST_CHEST_METEORITE_OPTION))
            && ClientWorldUtils.isEventBossbarVisible();
         if (findBestChest) {
            if (nowMillis - this.lastChestScanMillis >= CHEST_SCAN_INTERVAL_MILLIS) {
               this.lastChestScanMillis = nowMillis;
               this.findBestChest();
            }
         } else {
            this.bestChest = null;
         }

         this.renderChestLabel(graphics);
      }
   }

   private Vec3 simulateGroundSlide(Vec3 position, Vec3 velocity, Entity entity) {
      Vec3 slideVelocity = velocity;
      Vec3 slidePosition = position;

      for (int tick = 0; tick < 40; tick++) {
         slideVelocity = slideVelocity.multiply(SLIDE_X_DRAG, 0.0, SLIDE_Z_DRAG);
         if (slideVelocity.horizontalDistanceSqr() < MIN_SLIDE_SPEED_SQUARED) {
            break;
         }

         Vec3 nextPosition = slidePosition.add(slideVelocity.x, 0.0, slideVelocity.z);
         ClipContext clipContext = new ClipContext(
            slidePosition, nextPosition, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity
         );
         BlockHitResult hit = mc.level.clip(clipContext);
         if (hit.getType() == HitResult.Type.BLOCK) {
            slidePosition = hit.getLocation();
            break;
         }

         slidePosition = nextPosition;
      }

      return slidePosition;
   }

   private void renderItemLabel(GuiGraphics graphics, EventHelper.State state) {
      float visibility = state.visibilityAnimation.getValue();
      if (!(visibility <= MIN_ITEM_LABEL_VISIBILITY)) {
         Vec3 landing = state.predictedLanding;
         if (landing != null) {
            if (state.displayPosition == null) {
               state.displayPosition = landing;
               state.fromPosition = landing;
               state.targetPosition = landing;
               state.positionAnimation.snapTo(1.0F);
            }

            if (state.targetPosition == null || state.targetPosition.distanceTo(landing) > ITEM_TARGET_CHANGE_DISTANCE) {
               if (state.targetPosition != null && state.targetPosition.distanceTo(landing) > ITEM_TELEPORT_DISTANCE) {
                  state.displayPosition = landing;
                  state.fromPosition = landing;
                  state.targetPosition = landing;
                  state.positionAnimation.snapTo(1.0F);
               } else {
                  state.fromPosition = state.displayPosition;
                  state.targetPosition = landing;
                  state.positionAnimation.snapTo(0.0F);
               }
            }

            state.positionAnimation.animateTo(1.0F);
            float positionProgress = state.positionAnimation.getValue();
            state.displayPosition = state.fromPosition
               .add(state.targetPosition.subtract(state.fromPosition).scale(positionProgress));
            Vec3 labelPosition = state.displayPosition;
            Vec3 screenPosition = this.project(
               labelPosition.x, labelPosition.y + ITEM_LABEL_Y_OFFSET, labelPosition.z
            );
            if (screenPosition != null) {
               float screenX = (float)screenPosition.x;
               float screenY = (float)screenPosition.y;
               int alphaByte = Math.round(ITEM_LABEL_ALPHA_SCALE * visibility);
               String label = state.label;
               if (!state.onGround && state.displayedFallTicks >= MIN_DISPLAYED_FALL_TICKS) {
                  label = state.label + " " + String.format(FALL_SECONDS_FORMAT, state.displayedFallTicks / TICKS_PER_SECOND) + "с";
               }

               boolean aged = !state.seen || state.ageTicks >= 40;
               state.ageColorAnimation.animateTo(aged ? 1.0F : 0.0F);
               float ageColorProgress = state.ageColorAnimation.getValue();
               int freshRed = 45;
               int freshGreen = 29;
               int freshBlue = 31;
               int agedRed = 29;
               int agedGreen = 45;
               int agedBlue = 31;
               int red = Math.round(
                  freshRed + (agedRed - freshRed) * ageColorProgress
               );
               int green = Math.round(
                  freshGreen + (agedGreen - freshGreen) * ageColorProgress
               );
               int blue = Math.round(
                  freshBlue + (agedBlue - freshBlue) * ageColorProgress
               );
               FontRenderer font = Fonts.V8.get(ITEM_LABEL_FONT_SIZE);
               float textWidth = font.stringWidth(label);
               float lineHeight = font.fontHeight();
               float padding = ITEM_LABEL_PADDING;
               float panelWidth = textWidth + padding * 2.0F + ITEM_TEXT_GAP;
               float panelHeight = lineHeight + padding * 2.0F;
               float panelX = screenX - panelWidth / 2.0F;
               float panelY = screenY - panelHeight;
               float scale = ITEM_LABEL_MIN_SCALE + ITEM_LABEL_VISIBILITY_SCALE * visibility;
               GuiTransform.pushScale(screenX, screenY, scale);

               try {
                  sg.ShaderGuiDrawing.Rounded.draw(
                     panelX,
                     Math.round(panelY),
                     panelWidth,
                     panelHeight,
                     ITEM_LABEL_RADIUS,
                     ColorUtils.argb(
                        red, green, blue, Math.round(ITEM_LABEL_BACKGROUND_ALPHA * visibility)
                     )
                  );
                  sg.ShaderGuiDrawing.ItemTexture.draw(
                     graphics,
                     state.stack,
                     panelX + padding - ITEM_ICON_X_OFFSET,
                     panelY + (panelHeight - ITEM_ICON_CENTER_HEIGHT) / 2.0F,
                     ITEM_ICON_SIZE,
                     ColorUtils.argb(255, 255, 255, alphaByte)
                  );
                  font.drawString(
                     label,
                     panelX + ITEM_LABEL_TEXT_X_OFFSET + padding,
                     panelY + (panelHeight - lineHeight) / 2.0F,
                     ColorUtils.argb(255, 255, 255, alphaByte)
                  );
               } finally {
                  GuiTransform.pop();
               }
            }
         }
      }
   }

   private Vec3 project(double x, double y, double z) {
      Vector3f cameraVector = new Vector3f(
         (float)(x - this.cameraPosition.x), (float)(y - this.cameraPosition.y), (float)(z - this.cameraPosition.z)
      );
      this.inverseCameraRotation.transform(cameraVector);
      Vector4f clipVector = this.projection.transform(new Vector4f(cameraVector, 1.0F));
      if (clipVector.w <= MIN_CLIP_W) {
         return null;
      }

      float screenX = (clipVector.x / clipVector.w + 1.0F) * this.halfScreenWidth / 2.0F;
      float screenY = (1.0F - clipVector.y / clipVector.w) * this.halfScreenHeight / 2.0F;
      return new Vec3(screenX, screenY, clipVector.z / clipVector.w);
   }

   private Vec3 applyItemPhysics(Entity entity, Vec3 velocity) {
      if (entity.isInWater()) {
         velocity = velocity.scale(WATER_DRAG);
      } else {
         velocity = velocity.scale(AIR_DRAG);
      }

      if (!entity.isNoGravity()) {
         velocity = velocity.add(0.0, GRAVITY_ACCELERATION, 0.0);
      }

      return velocity;
   }

   private String getSelectedItemLabel(ItemStack stack) {
      if (stack.getItem() == Items.GRAY_DYE
         && stack.getDisplayName().getString().contains(DYE_NAME_FRAGMENT)
         && this.itemTypes.getValue().contains(DYE_MATCH_OPTION)) {
         return DYE_LABEL;
      } else if (stack.getItem() == Items.PHANTOM_MEMBRANE
         && stack.getDisplayName().getString().contains(MEMBRANE_NAME_FRAGMENT)
         && this.itemTypes.getValue().contains(MEMBRANE_MATCH_OPTION)) {
         return MEMBRANE_LABEL;
      } else if (stack.getItem() == Items.GUNPOWDER
         && stack.getDisplayName().getString().contains(GUNPOWDER_NAME_FRAGMENT)
         && this.itemTypes.getValue().contains(GUNPOWDER_MATCH_OPTION)) {
         return GUNPOWDER_LABEL;
      } else {
         return stack.getItem() == Items.NAUTILUS_SHELL
               && stack.getDisplayName().getString().contains(SHELL_NAME_FRAGMENT)
               && this.itemTypes.getValue().contains(SHELL_MATCH_OPTION)
            ? SHELL_LABEL
            : null;
      }
   }

   private Vec3 clipVerticalMovement(AABB box, Vec3 movement, Entity entity) {
      double deltaY = movement.y;
      if (deltaY != 0.0) {
         double edgeY = deltaY < 0.0 ? box.minY : box.maxY;
         ClipContext clipContext = new ClipContext(
            new Vec3(box.getCenter().x, edgeY, box.getCenter().z),
            new Vec3(box.getCenter().x, edgeY + deltaY, box.getCenter().z),
            ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,
            entity
         );
         BlockHitResult hit = mc.level.clip(clipContext);
         if (hit.getType() == HitResult.Type.BLOCK) {
            return new Vec3(movement.x, hit.getLocation().y - edgeY, movement.z);
         }
      }

      return movement;
   }

   public EventHelper() {
      super(MODULE_NAME, Category.Player, -1, MODULE_DESCRIPTION);
      this.eventMode = new ModeSetting(EVENT_MODE_LABEL, DEFAULT_EVENT_MODE, BEACON_OPTION, METEORITE_OPTION, VOLCANO_OPTION, GEYSER_OPTION);
      this.hidePlayers = new BooleanSetting(HIDE_PLAYERS_LABEL, true)
         .visibleWhen(() -> this.eventMode.isSelected(HIDE_PLAYERS_BEACON_VISIBILITY) || this.eventMode.isSelected(HIDE_PLAYERS_METEORITE_VISIBILITY) || this.eventMode.isSelected(HIDE_PLAYERS_VOLCANO_VISIBILITY) || this.eventMode.isSelected(HIDE_PLAYERS_GEYSER_VISIBILITY))
         .withDescription(HIDE_PLAYERS_DESCRIPTION);
      this.keepPlayersRadius = new SliderSetting(KEEP_PLAYERS_RADIUS_LABEL, DEFAULT_KEEP_PLAYERS_RADIUS, MIN_KEEP_PLAYERS_RADIUS, MAX_KEEP_PLAYERS_RADIUS, 1.0F)
         .visibleWhen(() -> this.hidePlayers.getValue() && (this.eventMode.isSelected(RADIUS_VOLCANO_VISIBILITY) || this.eventMode.isSelected(RADIUS_GEYSER_VISIBILITY)))
         .withDescription(KEEP_PLAYERS_RADIUS_DESCRIPTION);
      this.renderItems = new BooleanSetting(RENDER_ITEMS_LABEL, true).visibleWhen(() -> this.eventMode.isSelected(RENDER_ITEMS_VOLCANO_VISIBILITY) || this.eventMode.isSelected(RENDER_ITEMS_GEYSER_VISIBILITY)).withDescription(RENDER_ITEMS_DESCRIPTION);
      this.renderBestChest = new BooleanSetting(RENDER_BEST_CHEST_LABEL, true).visibleWhen(() -> this.eventMode.isSelected(BEST_CHEST_BEACON_VISIBILITY) || this.eventMode.isSelected(BEST_CHEST_METEORITE_VISIBILITY)).withDescription(RENDER_BEST_CHEST_DESCRIPTION);
      this.autoLoot = new BooleanSetting(AUTO_LOOT_LABEL, true).visibleWhen(() -> this.eventMode.isSelected(AUTO_LOOT_BEACON_VISIBILITY) || this.eventMode.isSelected(AUTO_LOOT_METEORITE_VISIBILITY)).withDescription(AUTO_LOOT_DESCRIPTION);
      this.itemTypes = new MultiSelectSetting(ITEM_TYPES_LABEL, SHELL_OPTION, DYE_OPTION, GUNPOWDER_OPTION, MEMBRANE_OPTION)
         .visibleWhen(() -> this.renderItems.getValue() && (this.eventMode.isSelected(ITEM_TYPES_VOLCANO_VISIBILITY) || this.eventMode.isSelected(ITEM_TYPES_GEYSER_VISIBILITY)))
         .withDescription(ITEM_TYPES_DESCRIPTION);
      this.playerRemovalInitialization = -1;
      this.previousHidePlayers = false;
      this.projection = new Matrix4f();
      this.cameraPosition = Vec3.ZERO;
      this.inverseCameraRotation = new Quaternionf();
      this.halfScreenWidth = 1.0F;
      this.halfScreenHeight = 1.0F;
      this.itemStates = new HashMap<>();
      this.lastPredictionUpdateMillis = 0L;
      this.lastChestScanMillis = 0L;
      this.chestState = new EventHelper.ChestState();
      this.lootStopwatch = new Stopwatch();
      this.addSearchAliases(EVENTS_SEARCH_ALIAS, HELPER_SEARCH_ALIAS, RUSSIAN_HELPER_SEARCH_ALIAS, VOLCANO_SEARCH_ALIAS, BEACON_SEARCH_ALIAS, GEYSER_SEARCH_ALIAS, METEORITE_SEARCH_ALIAS, AUTO_LOOT_SEARCH_ALIAS, HIDE_SEARCH_ALIAS, HIDING_SEARCH_ALIAS, PLAYERS_SEARCH_ALIAS, REMOVE_PLAYERS_SEARCH_ALIAS, AUTO_MYST_RUSSIAN_SEARCH_ALIAS, CHEST_STEALER_RUSSIAN_SEARCH_ALIAS, STEALER_SEARCH_ALIAS, AUTO_MYST_SEARCH_ALIAS, CHEST_STEALER_SEARCH_ALIAS);
      this.addSettings(this.eventMode, this.hidePlayers, this.keepPlayersRadius, this.renderItems, this.renderBestChest, this.autoLoot, this.itemTypes);
   }

   private boolean isLookingAtChest(Player player, Vec3 chestCenter) {
      Vec3 eyePosition = player.getEyePosition();
      Vec3 lookDirection = player.getLookAngle().normalize();
      Vec3 toChest = chestCenter.subtract(eyePosition);
      double distance = toChest.length();
      if (!(distance < MIN_LOOK_DISTANCE) && !(distance > MAX_LOOK_DISTANCE)) {
         Vec3 chestDirection = toChest.normalize();
         return lookDirection.dot(chestDirection) > MIN_LOOK_DOT;
      } else {
         return false;
      }
   }

   @Subscribe
   public void onWorldRender(WorldRenderEvent event) {
      if (mc.level != null && mc.player != null) {
         this.projection.set(event.getProjectionMatrix());
         if (this.chestState.displayPosition != null && this.chestState.visibilityAnimation.getValue() > MIN_CHEST_BOX_VISIBILITY) {
            this.renderChestBox(this.chestState.displayPosition, this.chestState.visibilityAnimation.getValue());
         }
      }
   }

   private static class ChestState {
      private final Animation visibilityAnimation;
      private final Animation positionAnimation;
      private Vec3 displayPosition;
      private Vec3 fromPosition;
      private Vec3 targetPosition;
      private static final long VISIBILITY_DURATION_MILLIS = 240L;
      private static final long POSITION_DURATION_MILLIS = 300L;

      private ChestState() {
         this.visibilityAnimation = new Animation(Easing.CUBIC_OUT, VISIBILITY_DURATION_MILLIS);
         this.positionAnimation = new Animation(Easing.SINE_IN_OUT, POSITION_DURATION_MILLIS);
      }
   }

   private record Prediction(Vec3 landing, Vec3 smoothLanding, float fallTicks) {
   }

   private static class State {
      private final Animation visibilityAnimation;
      private final Animation positionAnimation;
      private final Animation ageColorAnimation;
      private Vec3 predictedLanding;
      private Vec3 displayPosition;
      private Vec3 fromPosition;
      private Vec3 targetPosition;
      private float latestFallTicks;
      private float displayedFallTicks;
      private int airborneConfirmations;
      private int ageTicks;
      private boolean onGround;
      private boolean seen;
      private boolean predictionInitialized;
      private String label;
      private ItemStack stack;
      private static final long VISIBILITY_DURATION_MILLIS = 240L;
      private static final long POSITION_DURATION_MILLIS = 250L;
      private static final long AGE_COLOR_DURATION_MILLIS = 150L;

      private State() {
         this.visibilityAnimation = new Animation(Easing.CUBIC_OUT, VISIBILITY_DURATION_MILLIS);
         this.positionAnimation = new Animation(Easing.SINE_IN_OUT, POSITION_DURATION_MILLIS);
         this.ageColorAnimation = new Animation(Easing.SINE_IN_OUT, AGE_COLOR_DURATION_MILLIS);
         this.label = "";
         this.stack = ItemStack.EMPTY;
      }
   }
}
