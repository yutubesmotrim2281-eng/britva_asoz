package britva.client.module.impl.render;

import britva.client.BritvaClient;
import britva.client.event.Subscribe;
import britva.client.event.impl.RenderEvent;
import britva.client.module.api.Category;
import britva.client.module.api.Module;
import britva.client.module.impl.combat.AntiBot;
import britva.client.module.impl.player.AutoBuy;
import britva.client.render.ColorUtils;
import britva.client.setting.MultiSelectSetting;
import britva.client.setting.SliderSetting;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import com.mojang.math.Axis;
import sg.ClientTextureCache;

public class Arrows extends Module {
   public static MultiSelectSetting targetFilters = new MultiSelectSetting(Arrows.FILTER_LABEL, Arrows.PLAYERS_OPTION, Arrows.FRIENDS_OPTION);
   static SliderSetting radiusSetting = new SliderSetting(Arrows.RADIUS_LABEL, Arrows.DEFAULT_RADIUS, Arrows.MIN_RADIUS, Arrows.MAX_RADIUS, 1.0F).withDescription(Arrows.RADIUS_DESCRIPTION);
   static SliderSetting sizeSetting = new SliderSetting(Arrows.SIZE_LABEL, Arrows.DEFAULT_SIZE, Arrows.MIN_SIZE, Arrows.MAX_SIZE, Arrows.SIZE_STEP).withDescription(Arrows.SIZE_DESCRIPTION);
   public static float containerRadius = Arrows.DEFAULT_CONTAINER_RADIUS;
   private static float animatedRadius = Arrows.INITIAL_ANIMATED_RADIUS;
   private static float animatedYaw = 0.0F;
   private static final float Ь_ = 0.1F;
   private static final float Ьм = 160.0F;
   private static long previousFrameNanos = 0L;
   private static float frameSpeedScale = 1.0F;
   private static final Map<UUID, Float> angleByPlayer = new HashMap<>();
   private static final Map<UUID, Float> expansionByPlayer = new HashMap<>();
   private static List<Player> cachedPlayers = new ArrayList<>();
   private static long lastPlayerRefreshMillis = 0L;
   ResourceLocation arrowTexture;
   private static final String MODULE_NAME = "Arrows";
   private static final String DESCRIPTION = "Стрелочки на игроков";
   private static final String DYNAMIC_TEXTURE_KEY = "dynamic/triangle";
   private static final float NANOS_PER_SECOND = 1.0E9F;
   private static final float REFERENCE_FRAME_RATE = 160.0F;
   private static final float MAX_FRAME_SPEED_SCALE = 6.0F;
   private static final float SPRINT_RADIUS_BONUS = 10.0F;
   private static final float RADIUS_INTERPOLATION_RATE = 0.05F;
   private static final float YAW_INTERPOLATION_RATE = 0.1F;
   private static final float POSITIVE_HALF_TURN = 180.0F;
   private static final float POSITIVE_WRAP_TURN = 360.0F;
   private static final float NEGATIVE_HALF_TURN = -180.0F;
   private static final float NEGATIVE_WRAP_TURN = 360.0F;
   private static final long PLAYER_REFRESH_MILLIS = 250L;
   private static final String PLAYERS_FILTER_KEY = "Игроки";
   private static final String FRIENDS_FILTER_KEY = "Друзья";
   private static final long GRID_X_MASK = 67108863L;
   private static final long GRID_Z_MASK = 67108863L;
   private static final float CAMERA_YAW_OFFSET = 90.0F;
   private static final float DEGREES_TO_RADIANS = (float) (Math.PI / 180.0);
   private static final float ANGLE_HALF_TURN = 180.0F;
   private static final float ANGLE_QUARTER_TURN = 90.0F;
   private static final float PLAYER_ANGLE_INTERPOLATION_RATE = 0.1F;
   private static final float EXPANSION_STEP = 0.025F;
   private static final int OPAQUE_ALPHA_MASK = -16777216;
   private static final int RGB_MASK = 16777215;
   private static final float SIZE_NORMALIZATION = 12.0F;
   private static final float TEXTURE_ROTATION_OFFSET = 90.0F;
   private static final String TEXTURE_RESOURCE = "image/triangle.png";
   private static final String FILTER_LABEL = "Фильтр";
   private static final String PLAYERS_OPTION = "Игроки";
   private static final String FRIENDS_OPTION = "Друзья";
   private static final String RADIUS_LABEL = "Радиус";
   private static final float DEFAULT_RADIUS = 100.0F;
   private static final float MIN_RADIUS = 10.0F;
   private static final float MAX_RADIUS = 100.0F;
   private static final String RADIUS_DESCRIPTION = "Настройки";
   private static final String SIZE_LABEL = "Размер";
   private static final float DEFAULT_SIZE = 6.7F;
   private static final float MIN_SIZE = 5.0F;
   private static final float MAX_SIZE = 10.0F;
   private static final float SIZE_STEP = 0.1F;
   private static final String SIZE_DESCRIPTION = "Настройки";
   private static final float DEFAULT_CONTAINER_RADIUS = 150.0F;
   private static final float INITIAL_ANIMATED_RADIUS = 32.0F;

   static float wrapDegrees(float degrees) {
      while (degrees > POSITIVE_HALF_TURN) {
         degrees -= POSITIVE_WRAP_TURN;
      }

      while (degrees < NEGATIVE_HALF_TURN) {
         degrees += NEGATIVE_WRAP_TURN;
      }

      return degrees;
   }

   @Subscribe
   public void onPreCameraOverlayRender(RenderEvent.HudRenderEvent.PreCameraOverlayRenderEvent event) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.level != null) {
         updateFrameSpeed();
         float targetRadius = radiusSetting.getValue();
         boolean containerOpen = (
               minecraft.screen instanceof AbstractContainerScreen || minecraft.screen instanceof InventoryScreen
            )
            && !AutoBuy.isSuppressedContainerScreen(minecraft.screen);
         if (containerOpen) {
            targetRadius = containerRadius;
         }

         if (minecraft.player.isSprinting()) {
            targetRadius += SPRINT_RADIUS_BONUS;
         }

         animatedRadius = Mth.lerp(scaleInterpolationRate(RADIUS_INTERPOLATION_RATE), animatedRadius, targetRadius);
         animatedYaw = lerpAngle(scaleInterpolationRate(YAW_INTERPOLATION_RATE), animatedYaw, minecraft.player.getYRot());
         this.renderArrows(minecraft, animatedRadius, event.getGraphics());
      }
   }

   private static float scaleInterpolationRate(float rate) {
      return Math.min(1.0F, rate * frameSpeedScale);
   }

   private void renderArrows(Minecraft minecraft, float radius, GuiGraphics graphics) {
      List<Player> players = getCachedPlayers(minecraft);
      if (!players.isEmpty()) {
         Vec3 cameraPosition = minecraft.gameRenderer.getMainCamera().getPosition();
         int centerX = minecraft.getWindow().getGuiScaledWidth() / 2;
         int centerY = minecraft.getWindow().getGuiScaledHeight() / 2;
         boolean showPlayers = targetFilters.isSelected(PLAYERS_FILTER_KEY);
         boolean showFriends = targetFilters.isSelected(FRIENDS_FILTER_KEY);
         AntiBot antiBot = AntiBot.INSTANCE.get();
         Map<Long, Player> playersByGridCell = new LinkedHashMap<>();

         for (Player candidatePlayer : players) {
            if (candidatePlayer != null
               && candidatePlayer != minecraft.player
               && (!antiBot.isBot(candidatePlayer) || !antiBot.isEnabled())) {
               boolean candidateIsFriend = BritvaClient.getInstance().getFriendManager().isFriend(candidatePlayer);
               if ((showPlayers || candidateIsFriend) && (showFriends || !candidateIsFriend)) {
                  Vec3 candidatePosition = candidatePlayer.position();
                  long gridCellKey = ((long)Math.floor(candidatePosition.x) & GRID_X_MASK) << 26
                     | (long)Math.floor(candidatePosition.z) & GRID_Z_MASK;
                  playersByGridCell.putIfAbsent(gridCellKey, candidatePlayer);
               }
            }
         }

         Set<UUID> visiblePlayerIds = new HashSet<>();

         for (Player visiblePlayer : playersByGridCell.values()) {
            visiblePlayerIds.add(visiblePlayer.getUUID());
         }

         angleByPlayer.keySet().removeIf(playerId -> !visiblePlayerIds.contains(playerId));
         expansionByPlayer.keySet().removeIf(playerId -> !visiblePlayerIds.contains(playerId));

         for (Player player : playersByGridCell.values()) {
            boolean isFriend = BritvaClient.getInstance().getFriendManager().isFriend(player);
            UUID playerId = player.getUUID();
            Vec3 playerPosition = player.position();
            double deltaX = playerPosition.x - cameraPosition.x;
            double deltaZ = playerPosition.z - cameraPosition.z;
            float cameraYawRadians = (animatedYaw + CAMERA_YAW_OFFSET) * DEGREES_TO_RADIANS;
            double rotatedX = deltaX * Math.cos(cameraYawRadians)
               + deltaZ * Math.sin(cameraYawRadians);
            double rotatedZ = deltaZ * Math.cos(cameraYawRadians)
               - deltaX * Math.sin(cameraYawRadians);
            float targetAngle = wrapDegrees(
               (float)Math.toDegrees(Math.atan2(rotatedZ, rotatedX)) - ANGLE_HALF_TURN + ANGLE_QUARTER_TURN
            );
            if (!angleByPlayer.containsKey(playerId)) {
               angleByPlayer.put(playerId, targetAngle);
               expansionByPlayer.put(playerId, 0.0F);
            }

            float animatedAngle = angleByPlayer.getOrDefault(playerId, targetAngle);
            float angleError = wrapDegrees(targetAngle - animatedAngle);
            animatedAngle += angleError * scaleInterpolationRate(PLAYER_ANGLE_INTERPOLATION_RATE);
            angleByPlayer.put(playerId, animatedAngle);
            float expansion = expansionByPlayer.getOrDefault(playerId, 1.0F);
            if (expansion < 1.0F) {
               expansion = Math.min(1.0F, expansion + EXPANSION_STEP * frameSpeedScale);
               expansionByPlayer.put(playerId, expansion);
            }

            double targetX = centerX + Math.cos(Math.toRadians(animatedAngle)) * radius;
            double targetY = centerY + Math.sin(Math.toRadians(animatedAngle)) * radius;
            double renderX = Mth.lerp(expansion, centerX, targetX);
            double renderY = Mth.lerp(expansion, centerY, targetY);
            int baseColor = isFriend ? new Color(0, 255, 0).getRGB() : ColorUtils.getThemeColor();
            int opaqueColor = OPAQUE_ALPHA_MASK | baseColor & RGB_MASK;
            float textureScale = sizeSetting.getValue() / SIZE_NORMALIZATION;
            graphics.pose().pushPose();
            graphics.pose().translate(renderX, renderY, 0.0);
            graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(animatedAngle + TEXTURE_ROTATION_OFFSET));
            graphics.pose().scale(textureScale, textureScale, 1.0F);
            DynamicTexture triangleTexture = sg.ClientTextureCache.get(TEXTURE_RESOURCE);
            assert triangleTexture != null;
            Minecraft.getInstance().getTextureManager().register(this.arrowTexture, triangleTexture);
            graphics.blit(RenderType::guiTextured, this.arrowTexture, -8, -8, 0.0F, 0.0F, 16, 16, 16, 16, opaqueColor);
            graphics.pose().popPose();
         }
      }
   }

   private static float lerpAngle(float progress, float from, float to) {
      return from + wrapDegrees(to - from) * progress;
   }

   private static void updateFrameSpeed() {
      long nowNanos = System.nanoTime();
      if (previousFrameNanos == 0L) {
         previousFrameNanos = nowNanos;
         frameSpeedScale = 1.0F;
      } else {
         float frameSeconds = (float)(nowNanos - previousFrameNanos) / NANOS_PER_SECOND;
         previousFrameNanos = nowNanos;
         float referenceFrameRatio = frameSeconds * REFERENCE_FRAME_RATE;
         if (referenceFrameRatio <= 1.0F) {
            frameSpeedScale = 1.0F;
         } else {
            frameSpeedScale = Mth.clamp(referenceFrameRatio, 1.0F, MAX_FRAME_SPEED_SCALE);
         }
      }
   }

   public Arrows() {
      super(MODULE_NAME, Category.Render, -1, DESCRIPTION);
      this.arrowTexture = ResourceLocation.withDefaultNamespace(DYNAMIC_TEXTURE_KEY);
      this.addSettings(targetFilters, radiusSetting, sizeSetting);
   }

   private static List<Player> getCachedPlayers(Minecraft minecraft) {
      long nowMillis = System.currentTimeMillis();
      if (nowMillis - lastPlayerRefreshMillis > PLAYER_REFRESH_MILLIS || cachedPlayers.isEmpty()) {
         cachedPlayers = new ArrayList<>(minecraft.level.players());
         cachedPlayers.remove(minecraft.player);
         lastPlayerRefreshMillis = nowMillis;
      }

      return cachedPlayers;
   }
}
