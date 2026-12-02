package britva.client.util.world;

import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.bot.BotSessionManager;
import britva.client.module.impl.movement.AutoLeave;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Generated;
import net.minecraft.client.CameraType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class ClientWorldUtils implements MinecraftAccess {
   private static final String[] KNOWN_SERVER_DOMAINS = new String[]{ClientWorldUtils.FUNTIME_ME_DOMAIN, ClientWorldUtils.FUNTIME_SU_DOMAIN};
   private static final String ANARCHY_HEADER_MARKER = "режим: анархия-";
   private static Component cachedTabHeader;
   private static boolean cachedTabMatch;
   private static final Pattern FORMATTING_PATTERN = Pattern.compile(ClientWorldUtils.FORMATTING_REGEX);
   private static final Pattern SECONDS_PATTERN = Pattern.compile(ClientWorldUtils.SECONDS_REGEX);
   private static final Map<Object, ClientWorldUtils.BossbarState> bossbarStates = new WeakHashMap<>();
   public static final Pattern PLAYER_NAME_PATTERN = Pattern.compile(ClientWorldUtils.PLAYER_NAME_REGEX);
   private static volatile ClientWorldUtils.ServerAddress cachedServerAddress;
   private static final int MIN_ANARCHY_PLAYERS = 10;
   private static Objective cachedHealthObjective;
   private static long healthObjectiveCacheTime;
   private static final String TAB_ANARCHY_MARKER = "режим: анархия-";
   private static final long SECOND_CEILING_MILLIS = 999L;
   private static final long MILLIS_PER_SECOND = 1000L;
   private static final long MISSING_SECONDS = -1L;
   private static final long INVALID_SECONDS = -1L;
   private static final double ARMOR_NORMALIZER = 20.0;
   private static final double PROTECTION_LEVEL_WEIGHT = 0.25;
   private static final String FUNTIME_ADDRESS_FRAGMENT = "funtime";
   private static final String SIDEBAR_ANARCHY_MARKER = "Анархия-";
   private static final float INVISIBLE_HEALTH = 20.0F;
   private static final float INVISIBLE_MAX_HEALTH = 20.0F;
   private static final float SCOREBOARD_MAX_HEALTH = 20.0F;
   private static final long HEALTH_CACHE_MILLIS = 500L;
   private static final String HEALTH_OBJECTIVE_MARKER = "Здоровья";
   private static final double FIRST_PERSON_POINT_RADIUS = 0.1;
   private static final double THIRD_PERSON_POINT_RADIUS = 0.5;
   private static final double FIRST_PERSON_ENTITY_RADIUS = 0.5;
   private static final double ENTITY_BOX_EXTRA_HEIGHT = 2.0;
   private static final String AUTO_LEAVE_COUNTDOWN_MARKER = "конца 1 сек.";
   private static final String COMBAT_BOSSBAR_MARKER = "pvp";
   private static final long DEFAULT_COMBAT_SECONDS = 15L;
   private static final long ADD_COMBAT_MILLIS_PER_SECOND = 1000L;
   private static final String KILLER_BEACON_MARKER = "маяк убийца";
   private static final String METEORITE_MARKER = "метеорит";
   private static final long UPDATE_COMBAT_MILLIS_PER_SECOND = 1000L;
   private static final String UTILITY_INSTANTIATION_MESSAGE = "This is a utility class and cannot be instantiated";
   private static final String FUNTIME_ME_DOMAIN = "funtime.me";
   private static final String FUNTIME_SU_DOMAIN = "funtime.su";
   private static final String FORMATTING_REGEX = "(?i)\\u00A7[0-9A-FK-OR]";
   private static final String SECONDS_REGEX = "(\\d+)\\s*сек";
   private static final String PLAYER_NAME_REGEX = "^[A-zА-я0-9_]{3,16}$";

   public static boolean isEntityPositionVisible(Vec3 position) {
      double radius = mc.options.getCameraType() != CameraType.FIRST_PERSON ? 1.0 : FIRST_PERSON_ENTITY_RADIUS;
      AABB box = new AABB(
         position.x - radius,
         position.y - radius,
         position.z - radius,
         position.x + radius,
         position.y + radius + ENTITY_BOX_EXTRA_HEIGHT,
         position.z + radius
      );
      return isBoxVisible(box);
   }

   public static boolean isPointVisible(Vec3 position) {
      if (mc.getCameraEntity() != null && mc.level != null) {
         try {
            Vec3 cameraPosition = mc.gameRenderer.getMainCamera().getPosition();
            Matrix4f projection = mc.gameRenderer
               .getProjectionMatrix(mc.gameRenderer.getFov(mc.gameRenderer.getMainCamera(), mc.getDeltaTracker().getGameTimeDeltaPartialTick(true), true));
            Quaternionf cameraRotation = mc.gameRenderer.getMainCamera().rotation().conjugate(new Quaternionf());
            Matrix4f viewMatrix = new Matrix4f().rotation(cameraRotation);
            Frustum frustum = new Frustum(viewMatrix, projection);
            frustum.prepare(cameraPosition.x, cameraPosition.y, cameraPosition.z);
            double radius = FIRST_PERSON_POINT_RADIUS;
            if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
               radius = THIRD_PERSON_POINT_RADIUS;
            }

            AABB box = new AABB(
               position.add(-radius, -radius, -radius),
               position.add(radius, radius, radius)
            );
            return frustum.isVisible(box);
         } catch (Throwable visibilityFailure) {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean serverAddressContains(String addressFragment) {
      ServerData server = mc.getCurrentServer();
      if (server != null && server.ip != null) {
         String address = server.ip;
         ClientWorldUtils.ServerAddress cachedAddress = cachedServerAddress;
         if (cachedAddress == null || cachedAddress.raw() != address) {
            cachedServerAddress = cachedAddress = new ClientWorldUtils.ServerAddress(
               address, address.toLowerCase()
            );
         }

         return cachedAddress.lower().contains(addressFragment);
      } else {
         return false;
      }
   }

   private static long parseSeconds(String text) {
      Matcher matcher = SECONDS_PATTERN.matcher(text);
      if (!matcher.find()) {
         return MISSING_SECONDS;
      }

      try {
         return Long.parseLong(matcher.group(1));
      } catch (NumberFormatException parseFailure) {
         return INVALID_SECONDS;
      }
   }

   private static Objective getHealthObjective(Scoreboard scoreboard) {
      long nowMillis = System.currentTimeMillis();
      boolean cachedObjectiveExists = cachedHealthObjective != null
         && scoreboard.getObjective(cachedHealthObjective.getName()) == cachedHealthObjective;
      if (cachedObjectiveExists && nowMillis - healthObjectiveCacheTime < HEALTH_CACHE_MILLIS) {
         return cachedHealthObjective;
      }

      healthObjectiveCacheTime = nowMillis;
      cachedHealthObjective = null;

      for (Objective objective : scoreboard.getObjectives()) {
         if (objective.getDisplayName().getString().contains(HEALTH_OBJECTIVE_MARKER)) {
            cachedHealthObjective = objective;
            break;
         }
      }

      return cachedHealthObjective;
   }

   public static float[] getHealth(LivingEntity entity) {
      if (entity.isInvisible()) {
         return new float[]{INVISIBLE_HEALTH, INVISIBLE_MAX_HEALTH};
      }

      float health = entity.getHealth();
      float maxHealth = entity.getMaxHealth();
      if (isFunTimeServer() && mc.level != null) {
         Scoreboard scoreboard = mc.level.getScoreboard();
         if (scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR) != null) {
            Objective objective = getHealthObjective(scoreboard);
            if (objective != null) {
               ReadOnlyScoreInfo score = scoreboard.getPlayerScoreInfo(
                  ScoreHolder.forNameOnly(entity.getScoreboardName()), objective
               );
               if (score != null) {
                  health = score.value();
                  maxHealth = SCOREBOARD_MAX_HEALTH;
               }
            }
         }
      }

      return new float[]{health, maxHealth};
   }

   public static int getOnlinePlayerCount() {
      try {
         return mc.getConnection() == null ? -1 : mc.getConnection().getOnlinePlayers().size();
      } catch (Throwable connectionFailure) {
         return -1;
      }
   }

   public static boolean isInCombat() {
      return getBossbarState().combatActive;
   }

   public static double armorRating(ItemStack stack) {
      double rating = 0.0;
      ItemAttributeModifiers modifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
      if (modifiers != null) {
         for (ItemAttributeModifiers.Entry modifierEntry : modifiers.modifiers()) {
            if (modifierEntry.attribute() == Attributes.ARMOR) {
               rating += modifierEntry.modifier().amount();
            }
         }
      }

      if (stack.isEnchanted()) {
         Holder<Enchantment> protection = mc.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PROTECTION);
         int protectionLevel = EnchantmentHelper.getItemEnchantmentLevel(protection, stack);
         rating += protectionLevel * PROTECTION_LEVEL_WEIGHT;
      }

      return rating;
   }

   public static double effectiveHealth(Entity entity) {
      if (entity instanceof Player player) {
         double armorMultiplier = armorRating(player) / ARMOR_NORMALIZER;
         return (player.getHealth() + player.getAbsorptionAmount()) * armorMultiplier;
      } else {
         return entity instanceof LivingEntity livingEntity
            ? livingEntity.getHealth() + livingEntity.getAbsorptionAmount()
            : 0.0;
      }
   }

   @Generated
   private ClientWorldUtils() {
      throw new UnsupportedOperationException(UTILITY_INSTANTIATION_MESSAGE);
   }

   public static boolean isFunTimeServer() {
      return serverAddressContains(FUNTIME_ADDRESS_FRAGMENT) ? true : getOnlinePlayerCount() > 10 && hasAnarchySidebar();
   }

   public static boolean matchesFunTimeTabContext() {
      BritvaClient client = BritvaClient.getInstance();
      if (client != null && client.privilegedRole) {
         return true;
      }

      if (mc.gui == null) {
         return false;
      }

      Component header = mc.gui.getTabList().getHeader();
      if (header == null) {
         cachedTabHeader = null;
         cachedTabMatch = false;
         return false;
      }

      if (header == cachedTabHeader) {
         return cachedTabMatch;
      }

      cachedTabHeader = header;
      String headerText = header.getString().toLowerCase(Locale.ROOT);
      cachedTabMatch = containsKnownServerDomain(headerText) && headerText.contains(TAB_ANARCHY_MARKER);
      return cachedTabMatch;
   }

   private static boolean intersectsCobweb(AABB box, BlockPos position) {
      BlockState state = mc.level.getBlockState(position);
      return state.getBlock() != Blocks.COBWEB ? false : box.intersects(new AABB(position));
   }

   public static boolean hasAnarchySidebar() {
      if (mc.level == null) {
         return false;
      }

      Scoreboard scoreboard = mc.level.getScoreboard();

      for (Objective objective : scoreboard.getObjectives()) {
         if (objective.getDisplayName().getString().contains(SIDEBAR_ANARCHY_MARKER)) {
            return true;
         }
      }

      return false;
   }

   public static String stripFormatting(String text) {
      return FORMATTING_PATTERN.matcher(text).replaceAll("");
   }

   private static List<BlockPos> nearbyBlocks(BlockPos position) {
      List<BlockPos> positions = new ArrayList<>();

      for (int offsetX = -1; offsetX <= 1; offsetX++) {
         for (int offsetY = -1; offsetY <= 1; offsetY++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
               positions.add(position.offset(offsetX, offsetY, offsetZ));
            }
         }
      }

      return positions;
   }

   public static long getCombatRemainingMillis() {
      ClientWorldUtils.BossbarState state = getBossbarState();
      return !state.combatActive ? 0L : Math.max(0L, state.combatDeadlineMillis - System.currentTimeMillis());
   }

   public static double armorRating(Player player) {
      double rating = 0.0;

      for (ItemStack stack : player.getInventory().armor) {
         if (stack != null && !stack.isEmpty() && stack.has(DataComponents.EQUIPPABLE)) {
            rating += armorRating(stack);
         }
      }

      return rating;
   }

   public static long getCombatRemainingSeconds() {
      ClientWorldUtils.BossbarState state = getBossbarState();
      return !state.combatActive
         ? 0L
         : Math.max(0L, (state.combatDeadlineMillis - System.currentTimeMillis() + SECOND_CEILING_MILLIS) / MILLIS_PER_SECOND);
   }

   public static boolean isSolidBlockAt(double x, double y, double z) {
      return getBlock(new BlockPos((int)x, (int)y, (int)z)).defaultBlockState().isSolid();
   }

   private static boolean containsKnownServerDomain(String text) {
      for (String domain : KNOWN_SERVER_DOMAINS) {
         if (text.contains(domain)) {
            return true;
         }
      }

      return false;
   }

   public static boolean isInvalidPlayerName(String name) {
      return !PLAYER_NAME_PATTERN.matcher(name).matches();
   }

   public static void onBossbarPacket(ClientboundBossEventPacket packet) {
      if (packet.getOperation() == ClientboundBossEventPacket.OperationType.ADD) {
         if (AutoLeave.INSTANCE.get().isActiveForCurrentSession() && stripFormatting(packet.getName().getString()).toLowerCase().contains(AUTO_LEAVE_COUNTDOWN_MARKER)) {
            AutoLeave.deathArenaPending = true;
            AutoLeave.deathArenaTimer.reset();
            AutoLeave.deathArenaCommandPending = true;
         }

         ClientWorldUtils.BossbarState addedState = getBossbarState();
         String bossbarText = stripFormatting(packet.getName().getString()).toLowerCase();
         if (bossbarText.contains(COMBAT_BOSSBAR_MARKER)) {
            addedState.combatActive = true;
            addedState.combatBossbarId = packet.getUniqueId();
            long combatSeconds = parseSeconds(bossbarText);
            addedState.combatDeadlineMillis = System.currentTimeMillis()
               + (combatSeconds > 0L ? combatSeconds : DEFAULT_COMBAT_SECONDS) * ADD_COMBAT_MILLIS_PER_SECOND;
         }

         if (bossbarText.contains(KILLER_BEACON_MARKER) || bossbarText.contains(METEORITE_MARKER)) {
            addedState.eventVisible = true;
            addedState.eventBossbarId = packet.getUniqueId();
         }
      } else if (packet.getOperation() == ClientboundBossEventPacket.OperationType.UPDATE_NAME) {
         ClientWorldUtils.BossbarState updatedState = getBossbarState();
         if (packet.getUniqueId().equals(updatedState.combatBossbarId)) {
            long remainingSeconds = parseSeconds(stripFormatting(packet.getName().getString()).toLowerCase());
            if (remainingSeconds > 0L) {
               updatedState.combatDeadlineMillis = System.currentTimeMillis() + remainingSeconds * UPDATE_COMBAT_MILLIS_PER_SECOND;
            }
         }
      } else if (packet.getOperation() == ClientboundBossEventPacket.OperationType.REMOVE) {
         ClientWorldUtils.BossbarState removedState = getBossbarState();
         if (packet.getUniqueId().equals(removedState.combatBossbarId)) {
            removedState.combatActive = false;
         }

         if (packet.getUniqueId().equals(removedState.eventBossbarId)) {
            removedState.eventVisible = false;
         }
      }
   }

   public static boolean isEventBossbarVisible() {
      return getBossbarState().eventVisible;
   }

   public static boolean isInCobweb() {
      AABB playerBox = mc.player.getBoundingBox();
      BlockPos playerPosition = mc.player.blockPosition();
      return nearbyBlocks(playerPosition)
         .stream()
         .anyMatch(position -> intersectsCobweb(playerBox, position));
   }

   private static ClientWorldUtils.BossbarState getBossbarState() {
      return bossbarStates.computeIfAbsent(BotSessionManager.getInstance().getCurrentOwnerKey(), session -> new ClientWorldUtils.BossbarState());
   }

   public static Block getBlock(BlockPos position) {
      ClientLevel level = BotSessionManager.getInstance().getForegroundLevel();
      return level == null ? Blocks.AIR : level.getBlockState(position).getBlock();
   }

   public static boolean isBoxVisible(AABB box) {
      if (mc.getCameraEntity() != null && mc.level != null) {
         try {
            Vec3 cameraPosition = mc.gameRenderer.getMainCamera().getPosition();
            Matrix4f projection = mc.gameRenderer
               .getProjectionMatrix(mc.gameRenderer.getFov(mc.gameRenderer.getMainCamera(), mc.getDeltaTracker().getGameTimeDeltaPartialTick(true), true));
            Quaternionf cameraRotation = mc.gameRenderer.getMainCamera().rotation().conjugate(new Quaternionf());
            Matrix4f viewMatrix = new Matrix4f().rotation(cameraRotation);
            Frustum frustum = new Frustum(viewMatrix, projection);
            frustum.prepare(cameraPosition.x, cameraPosition.y, cameraPosition.z);
            double padding = 1.0;
            AABB inflatedBox = box.inflate(padding);
            return frustum.isVisible(inflatedBox);
         } catch (Throwable visibilityFailure) {
            return false;
         }
      } else {
         return false;
      }
   }

   private static final class BossbarState {
      boolean combatActive;
      UUID combatBossbarId;
      long combatDeadlineMillis;
      boolean eventVisible;
      UUID eventBossbarId;
   }

   private record ServerAddress(String raw, String lower) {
   }
}
