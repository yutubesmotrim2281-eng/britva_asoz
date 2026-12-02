package britva.client.module.impl.player;

import britva.client.BritvaClient;
import britva.client.api.MinecraftAccess;
import britva.client.bot.BotSessionManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Objective;

public class XrayMiningEnvironment implements MinecraftAccess {
   static final int шЮ = 10;
   private static final int шЛ = 2;
   private static final int ш_ = 150;
   private static final int шм = 20;
   private static final int шШ = 10;
   private static final int шд = 30;
   private static final int жч = 115;
   private static final double Бс = 2.0;
   private static final double Бу = 11.0;
   private static final int жЬ = 8;
   private boolean scanActive;
   private boolean waitingForScanPermit;
   private int scanX;
   private int scanY;
   private int scanZ;
   private BlockPos bestMiningPosition;
   private float bestMiningScore;
   private float bestNetherrackPercentage;
   private BlockPos scanOrigin;
   private final HashMap<Long, long[]> netherrackSamplesByCell = new HashMap<>();
   Map<BlockPos, Boolean> basaltChecksByPosition = new HashMap<>();
   private int completedScans = 0;
   private static final String RUSSIAN_FIRE_RESISTANCE_FRAGMENT = "огнестойк";
   private static final String FIRE_RESISTANCE_FRAGMENT = "fire resistance";
   private static final String ANARCHY_OBJECTIVE_FRAGMENT = "Анархия-";
   private static final String ANARCHY_OBJECTIVE_DELIMITER = "Анархия-";
   private static final String NON_DIGIT_REGEX = "\\D";
   private static final double LOOK_CENTER_X_OFFSET = 0.5;
   private static final double LOOK_CENTER_Y_OFFSET = 0.5;
   private static final double LOOK_CENTER_Z_OFFSET = 0.5;
   private static final double RETREAT_CENTER_X_OFFSET = 0.5;
   private static final double RETREAT_CENTER_Z_OFFSET = 0.5;
   private static final double MIN_RETREAT_DISTANCE = 8.0;
   private static final double RETREAT_DISTANCE_VARIATION = 2.0;
   private static final double MIN_RETREAT_DIRECTION_DISTANCE = 0.5;
   private static final double BASE_RETREAT_WEIGHT = 0.35;
   private static final double RETREAT_ALIGNMENT_WEIGHT = 1.6;
   private static final double MIN_PLACEMENT_DIRECTION_DISTANCE = 0.5;
   private static final double VERTICAL_PLACEMENT_ALIGNMENT = 0.5;
   private static final double BASE_PLACEMENT_WEIGHT = 0.5;
   private static final double LOWER_PLACEMENT_WEIGHT = 1.5;
   private static final double HIGHER_PLACEMENT_WEIGHT = 0.35;
   private static final double OPEN_HEADROOM_WEIGHT = 1.6;
   private static final double BLOCKED_HEADROOM_WEIGHT = 0.6;
   private static final double INITIAL_NEAREST_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double MAX_PLACEMENT_DISTANCE_SQUARED = 9.0;
   private static final double BOT_SCAN_SECONDS = 11.0;
   private static final double PRIMARY_SCAN_SECONDS = 2.0;
   private static final double TICKS_PER_SECOND = 20.0;
   private static final float INITIAL_MINING_SCORE = -1.0F;
   private static final float INITIAL_DENSITY_THRESHOLD = 60.0F;
   private static final float INITIAL_DISTANCE_PENALTY = 0.03F;
   private static final float DENSITY_BONUS_THRESHOLD = 60.0F;
   private static final float DENSITY_BONUS = 25.0F;
   private static final double DISTANCE_SCORE_PENALTY = 0.03F;
   private static final int CELL_X_MASK = 4194303;
   private static final int CELL_Y_MASK = 1048575;
   private static final int CELL_Z_MASK = 4194303;
   private static final float SAMPLE_PERCENT_SCALE = 100.0F;
   private static final float NETHERRACK_SCORE_SCALE = 100.0F;
   private static final float AIR_SCORE_PENALTY = 50.0F;
   private static final float LAVA_SCORE_PENALTY = 70.0F;
   private static final String BASALT_DELTAS_ID = "minecraft:basalt_deltas";
   private static final String LEAVE_FRIENDS_OPTION = "Лив от друзей";

   void updateAnarchyFromScoreboard() {
      for (Objective objective : mc.level.getScoreboard().getObjectives()) {
         String title = objective.getDisplayName().getString();
         if (title.contains(ANARCHY_OBJECTIVE_FRAGMENT)) {
            String[] titleParts = title.split(ANARCHY_OBJECTIVE_DELIMITER);
            if (titleParts.length > 1) {
               String anarchy = titleParts[1].replaceAll(NON_DIGIT_REGEX, "");
               if (!anarchy.isEmpty()) {
                  BritvaClient.getInstance().getModules().getXrayBaritone().currentAnarchyDigits = anarchy;
               }
            }
            break;
         }
      }
   }

   String findOtherPlayerName() {
      return mc.level == null
         ? ""
         : mc.level
            .players()
            .stream()
            .filter(player -> player != mc.player)
            .filter(player -> !BotSessionManager.getInstance().isKnownAccountName(player.getName().getString()))
            .filter(
               player -> !BritvaClient.getInstance().getFriendManager().isFriend(player.getName().getString())
                  || BritvaClient.getInstance().getModules().getXrayBaritone().extraFunctionsSetting.isSelected(LEAVE_FRIENDS_OPTION)
            )
            .findFirst()
            .map(player -> player.getName().getString())
            .orElse("");
   }

   int countUsablePickaxes() {
      if (mc.player == null) {
         return 0;
      }

      int count = 0;
      ItemStack offhandStack = mc.player.getOffhandItem();
      if (!offhandStack.isEmpty()
         && (offhandStack.getItem() == Items.DIAMOND_PICKAXE || offhandStack.getItem() == Items.NETHERITE_PICKAXE)
         && offhandStack.getMaxDamage() - offhandStack.getDamageValue() > 10) {
         count += offhandStack.getCount();
      }

      for (ItemStack stack : mc.player.getInventory().items) {
         if (!stack.isEmpty()
            && (stack.getItem() == Items.DIAMOND_PICKAXE || stack.getItem() == Items.NETHERITE_PICKAXE)
            && stack.getMaxDamage() - stack.getDamageValue() > 10) {
            count += stack.getCount();
         }
      }

      return count;
   }

   boolean hasNearbyMonsters(double radius) {
      return !Objects.requireNonNull(mc.level)
         .getEntitiesOfClass(Monster.class, Objects.requireNonNull(mc.player).getBoundingBox().inflate(radius))
         .isEmpty();
   }

   int findChorusFruitSlot() {
      return this.findItemSlot(Items.CHORUS_FRUIT);
   }

   BlockPos findTntPlacementPosition() {
      BlockPos playerPosition = mc.player.blockPosition();
      boolean requireSafeSupport = BritvaClient.getInstance().getModules().getXrayBaritone().isFlightNavigationSelected();
      List<BlockPos> candidates = MiningHumanBehaviorController.TIMING_SPREAD_ENABLED ? new ArrayList<>() : null;

      for (int offsetX = -3; offsetX <= 3; offsetX++) {
         for (int offsetZ = -3; offsetZ <= 3; offsetZ++) {
            for (int offsetY = -2; offsetY <= 3; offsetY++) {
               if (offsetX != 0 || offsetY > 0 || offsetZ != 0) {
                  BlockPos position = playerPosition.offset(
                     offsetX, offsetY, offsetZ
                  );
                  if (!this.isBasaltDeltas(position) && (!requireSafeSupport || !this.hasAdjacentFluid(position))) {
                     if (requireSafeSupport) {
                        BlockPos supportPosition = position.below();
                        if (mc.level.getBlockState(supportPosition).getCollisionShape(mc.level, supportPosition).isEmpty()
                           || !mc.level.getEntitiesOfClass(LivingEntity.class, new AABB(position)).isEmpty()) {
                           continue;
                        }
                     }

                     if (mc.player.distanceToSqr(Vec3.atCenterOf(position)) <= MAX_PLACEMENT_DISTANCE_SQUARED) {
                        if (candidates == null) {
                           return position;
                        }

                        candidates.add(position);
                     }
                  }
               }
            }
         }
      }

      return candidates != null && !candidates.isEmpty()
         ? this.chooseWeightedPlacementPosition(playerPosition, candidates)
         : null;
   }

   boolean needsPickaxeUpgrade() {
      int pickaxeHotbarSlot = 1;
      ItemStack currentStack = mc.player.getInventory().getItem(1);
      Item currentItem = currentStack.getItem();
      int currentDurability;
      if (!currentStack.isEmpty()
         && (currentItem == Items.DIAMOND_PICKAXE || currentItem == Items.NETHERITE_PICKAXE)) {
         currentDurability = currentStack.getMaxDamage() - currentStack.getDamageValue();
         if (currentDurability > 10) {
            return false;
         }
      } else {
         currentDurability = -1;
      }

      for (int slot = 0; slot < 36; slot++) {
         if (slot != 1) {
            ItemStack stack = mc.player.getInventory().getItem(slot);
            if (!stack.isEmpty()) {
               Item item = stack.getItem();
               if (item == Items.DIAMOND_PICKAXE || item == Items.NETHERITE_PICKAXE) {
                  int durability = stack.getMaxDamage() - stack.getDamageValue();
                  if (durability > currentDurability && durability > 10) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private XrayMiningEnvironment.ScanResult scanNetherrackVolume(Level level, BlockPos center, int size) {
      int halfSize = size / 2;
      int netherrackCount = 0;
      int totalBlocks = 0;

      for (int cellX = 0; cellX < 2; cellX++) {
         for (int cellY = 0; cellY < 2; cellY++) {
            for (int cellZ = 0; cellZ < 2; cellZ++) {
               int y = center.getY() - halfSize + cellY * 10;
               if (y >= level.getMinY() && y < level.getMaxY()) {
                  long[] sample = this.sampleNetherrackCell(
                     level,
                     center.getX() - halfSize + cellX * 10,
                     y,
                     center.getZ() - halfSize + cellZ * 10
                  );
                  netherrackCount += (int)sample[0];
                  totalBlocks += (int)sample[1];
               }
            }
         }
      }

      float percentage = totalBlocks > 0 ? netherrackCount * SAMPLE_PERCENT_SCALE / totalBlocks : 0.0F;
      return new XrayMiningEnvironment.ScanResult(netherrackCount, totalBlocks, percentage);
   }

   public void swapToHotbar(int inventorySlot, int hotbarSlot) {
      if (inventorySlot != hotbarSlot) {
         if (mc.player.containerMenu != null && mc.player.containerMenu.containerId != 0) {
            mc.player.closeContainer();
         } else {
            if (inventorySlot == 40) {
               int offhandStorageSlot = this.findEmptyMainInventorySlot();
               if (offhandStorageSlot == -1) {
                  offhandStorageSlot = 9;
               }

               mc.gameMode.handleInventoryMouseClick(0, 45, 0, ClickType.PICKUP, mc.player);
               mc.gameMode
                  .handleInventoryMouseClick(
                     0, offhandStorageSlot < 9 ? offhandStorageSlot + 36 : offhandStorageSlot, 0, ClickType.PICKUP, mc.player
                  );
               mc.gameMode.handleInventoryMouseClick(0, 45, 0, ClickType.PICKUP, mc.player);
               inventorySlot = offhandStorageSlot;
            }

            int containerSlot = inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
            mc.gameMode.handleInventoryMouseClick(0, containerSlot, hotbarSlot, ClickType.SWAP, mc.player);
         }
      }
   }

   private static int totalMiningScanCells() {
      int horizontalCells = 31;
      int verticalCells = 9;
      return horizontalCells * horizontalCells * verticalCells;
   }

   public int findFoodSlot() {
      for (int slot = 0; slot < 36; slot++) {
         ItemStack stack = mc.player.getInventory().getItem(slot);
         if (stack.getItem() != Items.CHORUS_FRUIT) {
            FoodProperties food = stack.get(DataComponents.FOOD);
            if (food != null && food.nutrition() > 0) {
               return slot;
            }
         }
      }

      ItemStack offhandStack = mc.player.getOffhandItem();
      if (offhandStack.getItem() != Items.CHORUS_FRUIT) {
         FoodProperties offhandFood = offhandStack.get(DataComponents.FOOD);
         if (!offhandStack.isEmpty() && offhandFood != null && offhandFood.nutrition() > 0) {
            return 40;
         }
      }

      return -1;
   }

   public void resetScan() {
      this.scanActive = false;
      this.waitingForScanPermit = false;
      this.netherrackSamplesByCell.clear();
      this.bestMiningPosition = null;
      BotSessionManager.getInstance().clearCurrentBotTemporaryViewDistance();
   }

   boolean hasProtectionForLavaAbove(BlockPos position) {
      BlockPos abovePosition = position.above();
      return mc.level.getBlockState(abovePosition).getBlock() == Blocks.LAVA ? mc.player.hasEffect(MobEffects.FIRE_RESISTANCE) : true;
   }

   boolean isBasaltDeltas(BlockPos position) {
      if (mc.level == null) {
         return false;
      }

      try {
         Holder<Biome> biome = mc.level.getBiome(position);
         return biome.unwrapKey()
            .map(ResourceKey::location)
            .map(biomeId -> biomeId.toString().equals(BASALT_DELTAS_ID))
            .orElse(false);
      } catch (Exception biomeFailure) {
         return false;
      }
   }

   private static int getScanCellsPerTick() {
      BotSessionManager sessions = BotSessionManager.getInstance();
      boolean fastScan = sessions.isControlledSessionLite();
      double secondsPerScan = sessions.isContextSwapped() && !fastScan ? BOT_SCAN_SECONDS : PRIMARY_SCAN_SECONDS;
      int cellsPerTick = (int)Math.ceil(totalMiningScanCells() / (secondsPerScan * TICKS_PER_SECOND));
      return Math.max(8, Math.min(cellsPerTick, 200));
   }

   boolean isSafeRetreatPosition(BlockPos position) {
      return mc.level == null
         ? false
         : mc.level.getBlockState(position).getBlock() != Blocks.LAVA
            && mc.level.getBlockState(position).getBlock() != Blocks.BEDROCK
            && mc.level.getBlockState(position.above()).getBlock() != Blocks.LAVA
            && mc.level.getBlockState(position.above()).getBlock() != Blocks.BEDROCK;
   }

   void selectSafeRetreatPoint() {
      if (BritvaClient.getInstance().getModules().getXrayBaritone().tntPosition != null) {
         if (MiningHumanBehaviorController.TIMING_SPREAD_ENABLED && mc.player != null) {
            BlockPos weightedPosition = this.findWeightedRetreatPosition(BritvaClient.getInstance().getModules().getXrayBaritone().tntPosition);
            if (weightedPosition != null) {
               BritvaClient.getInstance().getModules().getXrayBaritone().retreatPoint = weightedPosition;
               return;
            }
         }

         Direction[] directions = new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

         for (Direction direction : directions) {
            BlockPos retreatPosition = BritvaClient.getInstance().getModules().getXrayBaritone().tntPosition.relative(direction, 8);
            if (this.isSafeRetreatPosition(retreatPosition)) {
               BritvaClient.getInstance().getModules().getXrayBaritone().retreatPoint = retreatPosition;
               return;
            }
         }

         BlockPos elevatedPosition = BritvaClient.getInstance()
            .getModules()
            .getXrayBaritone()
            .tntPosition
            .relative(Direction.UP, 3)
            .relative(Direction.NORTH, 5);
         if (this.isSafeRetreatPosition(elevatedPosition)) {
            BritvaClient.getInstance().getModules().getXrayBaritone().retreatPoint = elevatedPosition;
         } else {
            BritvaClient.getInstance().getModules().getXrayBaritone().retreatPoint = BritvaClient.getInstance()
               .getModules()
               .getXrayBaritone()
               .tntPosition
               .relative(Direction.NORTH, 10);
         }
      }
   }

   boolean hasBasaltDeltasAround(BlockPos position) {
      int[] offsets = new int[]{-50, 0, 50};

      for (int offsetX : offsets) {
         for (int offsetZ : offsets) {
            if (offsetX != 0 || offsetZ != 0) {
               BlockPos samplePosition = position.offset(offsetX, 0, offsetZ);
               if (this.isBasaltDeltasCached(samplePosition)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   int findItemSlot(Item... items) {
      for (int slot = 0; slot < 36; slot++) {
         ItemStack stack = mc.player.getInventory().getItem(slot);
         if (!stack.isEmpty()) {
            for (Item item : items) {
               if (stack.getItem() == item) {
                  return slot;
               }
            }
         }
      }

      ItemStack offhandStack = mc.player.getOffhandItem();
      if (!offhandStack.isEmpty()) {
         for (Item offhandItem : items) {
            if (offhandStack.getItem() == offhandItem) {
               return 40;
            }
         }
      }

      return -1;
   }

   private BlockPos findWeightedRetreatPosition(BlockPos tntPosition) {
      Random random = ThreadLocalRandom.current();
      double playerOffsetX = mc.player.getX() - (tntPosition.getX() + RETREAT_CENTER_X_OFFSET);
      double playerOffsetZ = mc.player.getZ() - (tntPosition.getZ() + RETREAT_CENTER_Z_OFFSET);
      double playerDistance = Math.sqrt(
         playerOffsetX * playerOffsetX + playerOffsetZ * playerOffsetZ
      );
      int[][] directions = new int[][]{{0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}};
      BlockPos[] candidates = new BlockPos[directions.length];
      double[] weights = new double[directions.length];
      double totalWeight = 0.0;

      for (int index = 0; index < directions.length; index++) {
         double directionX = directions[index][0];
         double directionZ = directions[index][1];
         double directionLength = Math.sqrt(
            directionX * directionX + directionZ * directionZ
         );
         double distance = MIN_RETREAT_DISTANCE + random.nextDouble() * RETREAT_DISTANCE_VARIATION;
         BlockPos position = tntPosition.offset(
            (int)Math.round(directionX / directionLength * distance),
            0,
            (int)Math.round(directionZ / directionLength * distance)
         );
         if (this.isSafeRetreatPosition(position)) {
            double alignment = playerDistance < MIN_RETREAT_DIRECTION_DISTANCE
               ? 0.0
               : (directionX * playerOffsetX + directionZ * playerOffsetZ)
                  / (directionLength * playerDistance);
            candidates[index] = position;
            weights[index] = BASE_RETREAT_WEIGHT + Math.max(0.0, alignment) * RETREAT_ALIGNMENT_WEIGHT;
            totalWeight += weights[index];
         }
      }

      if (totalWeight <= 0.0) {
         return null;
      }

      double remainingWeight = random.nextDouble() * totalWeight;
      BlockPos fallbackPosition = null;

      for (int candidateIndex = 0; candidateIndex < directions.length; candidateIndex++) {
         if (candidates[candidateIndex] != null) {
            fallbackPosition = candidates[candidateIndex];
            remainingWeight -= weights[candidateIndex];
            if (remainingWeight <= 0.0) {
               return candidates[candidateIndex];
            }
         }
      }

      return fallbackPosition;
   }

   boolean moveOffhandToInventory() {
      if (mc.player.containerMenu != null && mc.player.containerMenu.containerId != 0) {
         mc.player.closeContainer();
         return true;
      }

      int slot = this.findEmptyMainInventorySlot();
      if (slot == -1) {
         return false;
      }

      mc.gameMode.handleInventoryMouseClick(0, slot, 40, ClickType.SWAP, mc.player);
      return true;
   }

   private boolean hasAdjacentFluid(BlockPos position) {
      if (!mc.level.getFluidState(position).isEmpty()) {
         return true;
      }

      for (Direction direction : Direction.values()) {
         if (!mc.level.getFluidState(position.relative(direction)).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   BlockPos findNearestDebris() {
      BlockPos nearestPosition = null;
      double nearestDistanceSquared = INITIAL_NEAREST_DISTANCE_SQUARED;

      for (BlockPos position : BritvaClient.getInstance().getModules().getXrayBaritone().debrisTargets) {
         double distanceSquared = mc.player.distanceToSqr(Vec3.atCenterOf(position));
         if (distanceSquared < nearestDistanceSquared) {
            nearestDistanceSquared = distanceSquared;
            nearestPosition = position;
         }
      }

      return nearestPosition;
   }

   private int findEmptyMainInventorySlot() {
      for (int slot = 9; slot < 36; slot++) {
         if (mc.player.getInventory().getItem(slot).isEmpty()) {
            return slot;
         }
      }

      return -1;
   }

   private static long packScanCell(int x, int y, int z) {
      return (long)(x & CELL_X_MASK) << 42 | (long)(y & CELL_Y_MASK) << 22 | z & CELL_Z_MASK;
   }

   boolean hasBasaltDeltasInRadius(BlockPos center, int radius) {
      if (mc.level == null) {
         return false;
      }

      for (int offsetX = -radius; offsetX <= radius; offsetX += 10) {
         for (int offsetZ = -radius; offsetZ <= radius; offsetZ += 10) {
            BlockPos position = center.offset(offsetX, 0, offsetZ);
            if (this.isBasaltDeltas(position)) {
               return true;
            }
         }
      }

      return false;
   }

   boolean needsInventoryOrganization() {
      if (BritvaClient.getInstance().getModules().getXrayBaritone().rearrangingInventory) {
         return false;
      }

      ItemStack offhandStack = mc.player.getOffhandItem();
      if (!offhandStack.isEmpty()) {
         Item offhandItem = offhandStack.getItem();
         if (offhandItem == Items.DIAMOND_PICKAXE
            || offhandItem == Items.NETHERITE_PICKAXE
            || offhandItem == Items.FLINT_AND_STEEL
            || offhandItem == Items.TNT
            || BritvaClient.getInstance().getModules().getXrayBaritone().isFoodItem(offhandItem)
            || BritvaClient.getInstance().getModules().getXrayBaritone().isFireResistancePotion(offhandStack)) {
            return true;
         }
      }

      int pickaxeSlot = this.findItemSlot(Items.DIAMOND_PICKAXE, Items.NETHERITE_PICKAXE);
      if (pickaxeSlot > 8) {
         return true;
      }

      if (this.needsPickaxeUpgrade()) {
         return true;
      }

      int foodSlot = this.findFoodSlot();
      if (foodSlot > 8) {
         return true;
      }

      int potionSlot = this.findFireResistancePotionSlot();
      if (potionSlot > 8) {
         return true;
      }

      int flintSlot = this.findItemSlot(Items.FLINT_AND_STEEL);
      if (flintSlot > 8) {
         return true;
      }

      int tntSlot = this.findItemSlot(Items.TNT);
      if (tntSlot > 8) {
         return true;
      }

      int chorusSlot = this.findChorusFruitSlot();
      return chorusSlot > 8;
   }

   public BlockPos searchMiningArea() {
      if (mc.player != null && mc.level != null) {
         BlockPos origin = mc.player.blockPosition();
         Level level = mc.level;
         int scanRadius = 150;
         int scanVolumeSize = 20;
         int cellSize = 10;
         int cellBudget = getScanCellsPerTick();
         if (!this.scanActive) {
            BotSessionManager.getInstance().setCurrentBotTemporaryViewDistance(8);
            if (!BotSessionManager.getInstance().areCurrentBotChunksReady()) {
               this.waitingForScanPermit = true;
               return null;
            }

            this.waitingForScanPermit = false;
         }

         if (!this.scanActive) {
            this.scanActive = true;
            this.scanOrigin = origin;
            this.scanX = Math.floorDiv(origin.getX() - 150, 10) * 10;
            this.scanZ = Math.floorDiv(origin.getZ() - 150, 10) * 10;
            this.scanY = Math.floorDiv(30, 10) * 10;
            this.netherrackSamplesByCell.clear();
            this.bestMiningPosition = null;
            this.bestMiningScore = INITIAL_MINING_SCORE;
            this.bestNetherrackPercentage = 0.0F;
         }

         origin = this.scanOrigin;
         int processedCells = 0;
         float densityThreshold = INITIAL_DENSITY_THRESHOLD;
         float distancePenalty = INITIAL_DISTANCE_PENALTY;
         BlockPos bestPosition = this.bestMiningPosition;
         float bestScore = this.bestMiningScore;
         float bestPercentage = this.bestNetherrackPercentage;

         for (int x = this.scanX;
            x <= origin.getX() + 150;
            this.scanZ = origin.getZ() - 150
         ) {
            this.scanX = x;

            for (int z = this.scanZ; z <= origin.getZ() + 150; this.scanY = 30) {
               this.scanZ = z;

               for (int y = this.scanY; y <= 115; y += 10) {
                  this.scanY = y;
                  if (processedCells >= cellBudget) {
                     this.bestMiningPosition = bestPosition;
                     this.bestMiningScore = bestScore;
                     this.bestNetherrackPercentage = bestPercentage;
                     this.scanY = y;
                     return null;
                  }

                  processedCells++;
                  if (Math.abs(x) <= 1450 && Math.abs(z) <= 1450) {
                     BlockPos candidate = new BlockPos(
                        x, y, z
                     );
                     if (level.getChunkSource().hasChunk(x >> 4, z >> 4)
                        && !this.isNearPreviousMiningArea(candidate)
                        && !this.hasBasaltDeltasInRadius(candidate, 20)) {
                        XrayMiningEnvironment.ScanResult scan = this.scanNetherrackVolume(level, candidate, 20);
                        float percentage = scan.percentage();
                        if (!(percentage <= 0.0F)) {
                           float score = percentage;
                           if (percentage >= DENSITY_BONUS_THRESHOLD) {
                              score += DENSITY_BONUS;
                           }

                           double distance = Math.sqrt(
                              (double)(x - origin.getX())
                                    * (x - origin.getX())
                                 + (double)(z - origin.getZ())
                                    * (z - origin.getZ())
                           );
                           score -= (float)(distance * DISTANCE_SCORE_PENALTY);
                           if (score > bestScore) {
                              bestScore = score;
                              bestPosition = candidate;
                              bestPercentage = percentage;
                           }
                        }
                     }
                  }
               }

               z += 10;
            }

            x += 10;
         }

         this.scanActive = false;
         this.bestMiningPosition = null;
         BotSessionManager.getInstance().clearCurrentBotTemporaryViewDistance();
         if (bestPosition != null) {
            List<BlockPos> previousAreas = BritvaClient.getInstance().getModules().getXrayBaritone().visitedWorkPoints;
            previousAreas.add(bestPosition);

            while (previousAreas.size() > 64) {
               previousAreas.remove(0);
            }
         }

         this.expireBasaltCache();
         return bestPosition;
      } else {
         this.scanActive = false;
         return null;
      }
   }

   private long[] sampleNetherrackCell(Level level, int startX, int startY, int startZ) {
      long cellKey = packScanCell(
         Math.floorDiv(startX, 10), Math.floorDiv(startY, 10), Math.floorDiv(startZ, 10)
      );
      long[] cachedSample = this.netherrackSamplesByCell.get(cellKey);
      if (cachedSample != null) {
         return cachedSample;
      }

      int netherrackCount = 0;
      int totalBlocks = 0;
      BlockPos.MutableBlockPos position = new BlockPos.MutableBlockPos();

      for (int x = startX;
         x < startX + 10;
         x += 2
      ) {
         for (int y = startY;
            y < startY + 10;
            y += 2
         ) {
            for (int z = startZ;
               z < startZ + 10;
               z += 2
            ) {
               position.set(x, y, z);
               if (level.getBlockState(position).getBlock() == Blocks.NETHERRACK) {
                  netherrackCount++;
               }

               totalBlocks++;
            }
         }
      }

      long[] sample = new long[]{netherrackCount, totalBlocks};
      this.netherrackSamplesByCell.put(cellKey, sample);
      return sample;
   }

   boolean isNearPreviousMiningArea(BlockPos position) {
      for (BlockPos previousPosition : BritvaClient.getInstance().getModules().getXrayBaritone().visitedWorkPoints) {
         if (previousPosition.distManhattan(position) < 40) {
            return true;
         }
      }

      return false;
   }

   void lookAtBlock(BlockPos position) {
      if (position != null) {
         Vec3 eyePosition = mc.player.position().add(0.0, mc.player.getEyeHeight(), 0.0);
         Vec3 blockCenter = new Vec3(
            position.getX() + LOOK_CENTER_X_OFFSET, position.getY() + LOOK_CENTER_Y_OFFSET, position.getZ() + LOOK_CENTER_Z_OFFSET
         );
         Vec3 direction = blockCenter.subtract(eyePosition).normalize();
         float yaw = (float)Math.toDegrees(Math.atan2(-direction.x, direction.z));
         float pitch = (float)(-Math.toDegrees(Math.asin(direction.y)));
         mc.player.setYRot(yaw);
         mc.player.setXRot(pitch);
      }
   }

   int findFireResistancePotionSlot() {
      for (int slot = 0; slot < 36; slot++) {
         ItemStack stack = mc.player.getInventory().getItem(slot);
         if (!stack.isEmpty() && stack.getItem() == Items.POTION) {
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            if (contents != null) {
               for (MobEffectInstance effect : contents.getAllEffects()) {
                  if (effect.getEffect().is(MobEffects.FIRE_RESISTANCE)) {
                     return slot;
                  }
               }
            }
         }
      }

      ItemStack offhandStack = mc.player.getOffhandItem();
      if (!offhandStack.isEmpty() && offhandStack.getItem() == Items.POTION) {
         PotionContents offhandContents = offhandStack.get(DataComponents.POTION_CONTENTS);
         if (offhandContents != null) {
            for (MobEffectInstance offhandEffect : offhandContents.getAllEffects()) {
               if (offhandEffect.getEffect().is(MobEffects.FIRE_RESISTANCE)) {
                  return 40;
               }
            }
         }
      }

      return -1;
   }

   private boolean isBasaltDeltasCached(BlockPos position) {
      return this.basaltChecksByPosition.computeIfAbsent(position, this::isBasaltDeltas);
   }

   public boolean isScanPending() {
      return this.scanActive || this.waitingForScanPermit;
   }

   boolean isFireResistancePotionSlot(int slot) {
      ItemStack stack = mc.player.getInventory().getItem(slot);
      if (!stack.isEmpty() && stack.getItem() == Items.POTION) {
         PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
         if (contents != null) {
            for (MobEffectInstance effect : contents.getAllEffects()) {
               if (effect.getEffect().is(MobEffects.FIRE_RESISTANCE)) {
                  return true;
               }
            }
         }

         String displayName = stack.getHoverName().getString().toLowerCase();
         return displayName.contains(RUSSIAN_FIRE_RESISTANCE_FRAGMENT) || displayName.contains(FIRE_RESISTANCE_FRAGMENT);
      } else {
         return false;
      }
   }

   float getMiningAreaScore(BlockPos center) {
      int netherrackCount = 0;
      int airCount = 0;
      int lavaCount = 0;
      int totalBlocks = 0;
      int radius = 10;

      for (int offsetX = -radius; offsetX <= radius; offsetX++) {
         for (int offsetY = -radius;
            offsetY <= radius;
            offsetY++
         ) {
            for (int offsetZ = -radius;
               offsetZ <= radius;
               offsetZ++
            ) {
               BlockPos position = center.offset(
                  offsetX, offsetY, offsetZ
               );
               BlockState state = Objects.requireNonNull(mc.level).getBlockState(position);
               if (state.getBlock() == Blocks.NETHERRACK) {
                  netherrackCount++;
               } else if (state.getBlock() == Blocks.AIR) {
                  airCount++;
               } else if (state.getBlock() == Blocks.LAVA) {
                  lavaCount++;
               }

               totalBlocks++;
            }
         }
      }

      float netherrackScore = netherrackCount * NETHERRACK_SCORE_SCALE / totalBlocks;
      float airPenalty = airCount * AIR_SCORE_PENALTY / totalBlocks;
      float lavaPenalty = lavaCount * LAVA_SCORE_PENALTY / totalBlocks;
      return Math.max(0.0F, netherrackScore - airPenalty - lavaPenalty);
   }

   private BlockPos chooseWeightedPlacementPosition(BlockPos origin, List<BlockPos> candidates) {
      Random random = ThreadLocalRandom.current();
      float yaw = MiningHumanBehaviorController.getEffectiveRotation(mc.player).getYaw();
      double forwardX = -Math.sin(Math.toRadians(yaw));
      double forwardZ = Math.cos(Math.toRadians(yaw));
      double[] weights = new double[candidates.size()];
      double totalWeight = 0.0;

      for (int index = 0; index < candidates.size(); index++) {
         BlockPos candidate = candidates.get(index);
         double offsetX = candidate.getX() - origin.getX();
         double offsetZ = candidate.getZ() - origin.getZ();
         double horizontalDistance = Math.sqrt(
            offsetX * offsetX + offsetZ * offsetZ
         );
         double alignment = horizontalDistance < MIN_PLACEMENT_DIRECTION_DISTANCE
            ? VERTICAL_PLACEMENT_ALIGNMENT
            : (offsetX * forwardX + offsetZ * forwardZ)
               / horizontalDistance;
         int offsetY = candidate.getY() - origin.getY();
         double weight = (BASE_PLACEMENT_WEIGHT + Math.max(0.0, alignment))
            * (offsetY == -1 ? LOWER_PLACEMENT_WEIGHT : (offsetY == 0 ? 1.0 : HIGHER_PLACEMENT_WEIGHT));
         if (offsetY <= -1) {
            BlockPos abovePosition = candidate.above();
            weight *= mc.level
                  .getBlockState(abovePosition)
                  .getCollisionShape(mc.level, abovePosition)
                  .isEmpty()
               ? OPEN_HEADROOM_WEIGHT
               : BLOCKED_HEADROOM_WEIGHT;
         }

         weights[index] = weight;
         totalWeight += weight;
      }

      double remainingWeight = random.nextDouble() * totalWeight;

      for (int candidateIndex = 0; candidateIndex < candidates.size(); candidateIndex++) {
         remainingWeight -= weights[candidateIndex];
         if (remainingWeight <= 0.0) {
            return candidates.get(candidateIndex);
         }
      }

      return candidates.get(candidates.size() - 1);
   }

   boolean hasChorusFruit() {
      return this.findItemSlot(Items.CHORUS_FRUIT) != -1;
   }

   private boolean isChorusLandingPosition(BlockPos position) {
      if (mc.level == null) {
         return false;
      } else {
         BlockState feetState = mc.level.getBlockState(position);
         BlockState headState = mc.level.getBlockState(position.above());
         BlockState supportState = mc.level.getBlockState(position.below());
         if (feetState.isAir() && headState.isAir()) {
            Block supportBlock = supportState.getBlock();
            return supportBlock != Blocks.LAVA && supportBlock != Blocks.AIR
               ? !supportState.getCollisionShape(mc.level, position.below()).isEmpty()
               : false;
         } else {
            return false;
         }
      }
   }

   boolean hasChorusLandingPosition() {
      if (mc.level != null && mc.player != null) {
         BlockPos playerPosition = mc.player.blockPosition();

         for (int offsetX = -8; offsetX <= 8; offsetX++) {
            for (int offsetZ = -8; offsetZ <= 8; offsetZ++) {
               for (int offsetY = -8; offsetY <= 8; offsetY++) {
                  if (this.isChorusLandingPosition(playerPosition.offset(offsetX, offsetY, offsetZ))) {
                     return true;
                  }
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private void expireBasaltCache() {
      if (++this.completedScans > 100) {
         this.basaltChecksByPosition.clear();
         this.completedScans = 0;
      }
   }

   private record ScanResult(int netherrackCount, int totalBlocks, float percentage) {
   }
}
