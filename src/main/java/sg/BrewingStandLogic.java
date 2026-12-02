package sg;

import britva.client.render.ColorUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import net.minecraft.client.renderer.CoreShaders;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class BrewingStandLogic {
   private static final sg.BrewingStandLogic.StandPhase[] WAITING_PHASES = new sg.BrewingStandLogic.StandPhase[]{
      sg.BrewingStandLogic.StandPhase.WWBottleReady,
      sg.BrewingStandLogic.StandPhase.WaitSecond,
      sg.BrewingStandLogic.StandPhase.WaitThird,
      sg.BrewingStandLogic.StandPhase.WaitFourth
   };
   private static final sg.BrewingStandLogic.StandPhase[] RUNNING_PHASES = new sg.BrewingStandLogic.StandPhase[]{
      sg.BrewingStandLogic.StandPhase.FirstRun, sg.BrewingStandLogic.StandPhase.SecondRun, sg.BrewingStandLogic.StandPhase.ThirdRun, sg.BrewingStandLogic.StandPhase.FourthRun
   };
   private static final int н2 = 400;
   private static final int STAND_OUTLINE_COLOR = ColorUtils.argb(253, 73, 50, 200);
   private static final int BREW_PROGRESS_COLOR = ColorUtils.argb(60, 215, 90, 95);
   private static final int SELECTED_STAND_COLOR = ColorUtils.argb(255, 220, 70, 95);
   private static final double INITIAL_CHEST_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double INITIAL_CRAFTING_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final double INITIAL_WATER_DISTANCE_SQUARED = Double.MAX_VALUE;
   private static final long BREW_DURATION_MILLIS = 20000L;
   private static final double OUTLINE_WIDTH = 1.5;
   private static final double SELECTED_BOX_MIN_X_OFFSET = 0.25;
   private static final double SELECTED_BOX_MIN_Y_OFFSET = 0.25;
   private static final double SELECTED_BOX_MIN_Z_OFFSET = 0.25;
   private static final double SELECTED_BOX_MAX_X_OFFSET = 0.75;
   private static final double SELECTED_BOX_MAX_Y_OFFSET = 0.75;
   private static final double SELECTED_BOX_MAX_Z_OFFSET = 0.75;
   private static final double PROGRESS_BOX_MAX_RADIUS = 0.5;
   private static final double PROGRESS_BOX_CENTER_X_OFFSET = 0.5;
   private static final double PROGRESS_BOX_CENTER_Y_OFFSET = 0.5;
   private static final double PROGRESS_BOX_CENTER_Z_OFFSET = 0.5;

   public static void renderStand(
      Vec3 cameraPosition,
      BlockPos standPosition,
      sg.BrewingStandLogic.BrewView view,
      sg.BrewingStandLogic.BrewView selectedView
   ) {
      renderOutline(new AABB(standPosition), cameraPosition, STAND_OUTLINE_COLOR);
      if (isBrewing(view)) {
         renderFilledBox(brewProgressBounds(standPosition, view), cameraPosition, BREW_PROGRESS_COLOR);
      }

      if (selectedView != null && standPosition.equals(selectedView.position)) {
         renderFilledBox(selectedStandBounds(standPosition), cameraPosition, SELECTED_STAND_COLOR);
      }
   }

   public static boolean hasIncompatibleIngredient(sg.BrewingStandLogic.BrewView view, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      if (view != null && !view.ingredient.isEmpty() && view.brewingTicks <= 0) {
         int stage = recipe.ingredientStage(view.ingredient.getItem());
         return stage < 0 || !bottlesMatchStage(view, stage);
      } else {
         return false;
      }
   }

   private static sg.BrewingStandLogic.BrewView createView(
      BlockPos position,
      sg.BrewingSupplyPlanner.PotionRecipe recipe,
      int brewingTicks,
      int fuel,
      ItemStack ingredient,
      ItemStack fuelItem,
      IntFunction<ItemStack> bottleAt,
      Map<BlockPos, sg.BrewingStandLogic.StandPhase> phases
   ) {
      sg.BrewingStandLogic.BrewView view = new sg.BrewingStandLogic.BrewView();
      view.position = position;
      view.brewingTicks = brewingTicks;
      view.fuel = fuel;
      view.ingredient = ingredient;
      view.fuelItem = fuelItem;

      for (int bottleSlot = 0; bottleSlot < 3; bottleSlot++) {
         ItemStack bottle = bottleAt.apply(bottleSlot).copy();
         view.bottles[bottleSlot] = bottle;
         countBottle(view, bottle, recipe);
      }

      sg.BrewingStandLogic.StandPhase previousPhase = phases.getOrDefault(position, sg.BrewingStandLogic.StandPhase.Empty);
      view.phase = resolvePhase(view, previousPhase, recipe);
      phases.put(position, view.phase);
      return view;
   }

   public static sg.BrewingStandLogic.BrewView readView(
      BlockPos position,
      BrewingStandBlockEntity stand,
      sg.BrewingSupplyPlanner.PotionRecipe recipe,
      Map<BlockPos, sg.BrewingStandLogic.StandPhase> phases
   ) {
      return createView(
         position,
         recipe,
         stand.brewTime,
         stand.fuel,
         stand.getItem(3).copy(),
         stand.getItem(4).copy(),
         stand::getItem,
         phases
      );
   }

   public static int firstEmptyBottleSlot(BrewingStandMenu menu) {
      for (int bottleSlot = 0; bottleSlot < 3; bottleSlot++) {
         if (menu.getSlot(bottleSlot).getItem().isEmpty()) {
            return bottleSlot;
         }
      }

      return -1;
   }

   public static boolean canFillEmptyBottles(
      sg.BrewingSupplyPlanner.InventoryState inventory,
      List<sg.BrewingStandLogic.BrewView> views,
      Predicate<BlockPos> canReach
   ) {
      return inventory.emptyBottles > 0 && hasFillableStand(views, canReach);
   }

   private static void renderOutline(AABB bounds, Vec3 cameraPosition, int color) {
      float[] rgba = ColorUtils.toRgba(color);
      double minX = bounds.minX - cameraPosition.x;
      double minY = bounds.minY - cameraPosition.y;
      double minZ = bounds.minZ - cameraPosition.z;
      double maxX = bounds.maxX - cameraPosition.x;
      double maxY = bounds.maxY - cameraPosition.y;
      double maxZ = bounds.maxZ - cameraPosition.z;
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableDepthTest();
      RenderSystem.disableCull();
      RenderSystem.setShader(CoreShaders.POSITION_COLOR);
      BufferBuilder buffer = sg.WorldLineQuads.begin();
      sg.WorldLineQuads.appendBoxOutline(
         buffer,
         minX,
         minY,
         minZ,
         maxX,
         maxY,
         maxZ,
         sg.WorldLineQuads.screenWidthScale(OUTLINE_WIDTH),
         rgba
      );
      com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(buffer.buildOrThrow());
      RenderSystem.enableCull();
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   public static boolean needsFuel(sg.BrewingStandLogic.BrewView view) {
      return view != null && view.fuel <= 0 && view.fuelItem.isEmpty();
   }

   private static boolean isBrewing(sg.BrewingStandLogic.BrewView view) {
      return view != null && view.brewingTicks > 0;
   }

   public static sg.BrewingStandLogic.BrewView copyView(sg.BrewingStandLogic.BrewView source) {
      if (source == null) {
         return null;
      }

      sg.BrewingStandLogic.BrewView copy = new sg.BrewingStandLogic.BrewView();
      copy.position = source.position == null ? null : source.position.immutable();
      copy.phase = source.phase;
      copy.ingredient = source.ingredient.copy();
      copy.fuelItem = source.fuelItem.copy();
      copy.brewingTicks = source.brewingTicks;
      copy.fuel = source.fuel;
      copy.occupiedBottleSlots = source.occupiedBottleSlots;
      copy.emptyBottleSlots = source.emptyBottleSlots;
      copy.waterBottleCount = source.waterBottleCount;
      copy.waterBottleSlots = source.waterBottleSlots;
      copy.stageZeroPotionCount = source.stageZeroPotionCount;
      copy.stageZeroPotionSlots = source.stageZeroPotionSlots;
      copy.stageOnePotionCount = source.stageOnePotionCount;
      copy.stageOnePotionSlots = source.stageOnePotionSlots;
      copy.stageTwoPotionCount = source.stageTwoPotionCount;
      copy.stageTwoPotionSlots = source.stageTwoPotionSlots;
      copy.finalPotionCount = source.finalPotionCount;
      copy.finalPotionSlots = source.finalPotionSlots;
      copy.unrecognizedItemCount = source.unrecognizedItemCount;
      copy.unrecognizedItemSlots = source.unrecognizedItemSlots;

      for (int bottleSlot = 0; bottleSlot < copy.bottles.length; bottleSlot++) {
         copy.bottles[bottleSlot] = source.bottles[bottleSlot].copy();
      }

      return copy;
   }

   public static sg.BrewingStandLogic.StandPhase runningPhase(int stage) {
      return RUNNING_PHASES[stage];
   }

   public static sg.BrewingStandLogic.EnvState scanEnvironment(
      Level level, Player player, boolean scanSupplyBlocks, boolean scanWater, int radius
   ) {
      sg.BrewingStandLogic.EnvState environment = new sg.BrewingStandLogic.EnvState();
      BlockPos origin = player.blockPosition();
      double nearestChestDistanceSquared = INITIAL_CHEST_DISTANCE_SQUARED;
      double nearestCraftingDistanceSquared = INITIAL_CRAFTING_DISTANCE_SQUARED;
      double nearestWaterDistanceSquared = INITIAL_WATER_DISTANCE_SQUARED;
      BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

      for (int offsetX = -radius; offsetX <= radius; offsetX++) {
         for (int offsetY = -radius; offsetY <= radius; offsetY++) {
            for (int offsetZ = -radius;
               offsetZ <= radius;
               offsetZ++
            ) {
               cursor.set(
                  origin.getX() + offsetX,
                  origin.getY() + offsetY,
                  origin.getZ() + offsetZ
               );
               Block block = level.getBlockState(cursor).getBlock();
               double distanceSquared = player.distanceToSqr(Vec3.atCenterOf(cursor));
               if (block == Blocks.BREWING_STAND) {
                  environment.brewingStands.add(cursor.immutable());
               } else if (scanSupplyBlocks
                  && (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST)
                  && distanceSquared < nearestChestDistanceSquared) {
                  environment.nearestChest = cursor.immutable();
                  nearestChestDistanceSquared = distanceSquared;
               } else if (scanSupplyBlocks
                  && block == Blocks.CRAFTING_TABLE
                  && distanceSquared < nearestCraftingDistanceSquared) {
                  environment.nearestCraftingTable = cursor.immutable();
                  nearestCraftingDistanceSquared = distanceSquared;
               } else if (scanWater
                  && isWaterSource(level, cursor)
                  && distanceSquared < nearestWaterDistanceSquared) {
                  environment.nearestWater = cursor.immutable();
                  nearestWaterDistanceSquared = distanceSquared;
               }
            }
         }
      }

      environment.brewingStands
         .sort(Comparator.comparingDouble(position -> player.distanceToSqr(Vec3.atCenterOf(position))));
      return environment;
   }

   public static boolean hasIngredientOrActiveBrew(sg.BrewingStandLogic.BrewView view) {
      return view != null && (view.brewingTicks > 0 || !view.ingredient.isEmpty());
   }

   private static boolean isWithinDistanceSquared(Player player, BlockPos position, double maxDistanceSquared) {
      return position != null && player.distanceToSqr(Vec3.atCenterOf(position)) < maxDistanceSquared;
   }

   public static boolean isBlockedOrHasIncompatibleIngredient(sg.BrewingStandLogic.BrewView view, sg.BrewingSupplyPlanner.PotionRecipe recipe) {
      return isBlocked(view) || hasIncompatibleIngredient(view, recipe);
   }

   public static boolean isRunningPhase(sg.BrewingStandLogic.StandPhase phase) {
      return phase == sg.BrewingStandLogic.StandPhase.FirstRun
         || phase == sg.BrewingStandLogic.StandPhase.SecondRun
         || phase == sg.BrewingStandLogic.StandPhase.ThirdRun
         || phase == sg.BrewingStandLogic.StandPhase.FourthRun;
   }

   public static List<sg.BrewingStandLogic.BrewView> readViews(
      Level level,
      Player player,
      List<BlockPos> positions,
      Map<BlockPos, sg.BrewingStandLogic.StandPhase> phases,
      sg.BrewingSupplyPlanner.PotionRecipe recipe,
      double maxDistanceSquared
   ) {
      List<sg.BrewingStandLogic.BrewView> views = new ArrayList<>(positions.size());

      for (BlockPos position : positions) {
         if (isWithinDistanceSquared(player, position, maxDistanceSquared)
            && level.getBlockEntity(position) instanceof BrewingStandBlockEntity stand) {
            views.add(readView(position, stand, recipe, phases));
         }
      }

      return views;
   }

   private static boolean hasFillableStand(List<sg.BrewingStandLogic.BrewView> views, Predicate<BlockPos> canReach) {
      for (sg.BrewingStandLogic.BrewView view : views) {
         if (canFillWithWater(view)
            && view.phase != sg.BrewingStandLogic.StandPhase.Ready
            && view.phase != sg.BrewingStandLogic.StandPhase.Blocked
            && view.emptyBottleSlots > 0
            && canReach.test(view.position)) {
            return true;
         }
      }

      return false;
   }

   private static AABB selectedStandBounds(BlockPos position) {
      return new AABB(
         position.getX() + SELECTED_BOX_MIN_X_OFFSET,
         position.getY() + SELECTED_BOX_MIN_Y_OFFSET,
         position.getZ() + SELECTED_BOX_MIN_Z_OFFSET,
         position.getX() + SELECTED_BOX_MAX_X_OFFSET,
         position.getY() + SELECTED_BOX_MAX_Y_OFFSET,
         position.getZ() + SELECTED_BOX_MAX_Z_OFFSET
      );
   }

   public static boolean hasAvailableAction(
      sg.BrewingStandLogic.BrewView view,
      sg.BrewingSupplyPlanner.InventoryState inventory,
      sg.BrewingSupplyPlanner.PotionRecipe recipe
   ) {
      if (view.phase != sg.BrewingStandLogic.StandPhase.Ready
         && !isBlockedOrHasIncompatibleIngredient(view, recipe)
         && !canRefuelIngredient(view, inventory, recipe)
         && !canInsertWaterBottles(view, inventory)) {
         for (int stage = 0; stage < recipe.stageCount(); stage++) {
            if (canStartStage(view, inventory, recipe, stage)) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   public static long brewDurationMillis() {
      return BREW_DURATION_MILLIS;
   }

   public static boolean hasRequiredBlazePowder(
      sg.BrewingStandLogic.BrewView view,
      sg.BrewingSupplyPlanner.InventoryState inventory,
      sg.BrewingSupplyPlanner.PotionRecipe recipe,
      int stage
   ) {
      int ingredientPowderRequired = recipe.ingredientAt(stage) == Items.BLAZE_POWDER ? 1 : 0;
      return inventory.blazePowder >= ingredientPowderRequired + (needsFuel(view) ? 1 : 0);
   }

   public static boolean hasFuel(BrewingStandMenu menu) {
      return menu.getFuel() > 0 || !menu.getSlot(4).getItem().isEmpty();
   }

   public static int nextRequiredStage(sg.BrewingStandLogic.StandPhase phase) {
      return switch (phase) {
         case Empty, Filling, WWBottleReady -> 0;
         default -> -1;
         case FirstRun, WaitSecond -> 1;
         case SecondRun, WaitThird -> 2;
         case ThirdRun, WaitFourth -> 3;
      };
   }

   private static void appendBoxFaces(
      BufferBuilder buffer,
      double minX,
      double minY,
      double minZ,
      double maxX,
      double maxY,
      double maxZ,
      float[] rgba
   ) {
      float red = rgba[0];
      float green = rgba[1];
      float blue = rgba[2];
      float alpha = rgba[3];
      appendQuad(
         buffer,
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
         maxZ,
         red,
         green,
         blue,
         alpha
      );
      appendQuad(
         buffer,
         minX,
         maxY,
         minZ,
         maxX,
         maxY,
         minZ,
         maxX,
         maxY,
         maxZ,
         minX,
         maxY,
         maxZ,
         red,
         green,
         blue,
         alpha
      );
      appendQuad(
         buffer,
         minX,
         minY,
         minZ,
         maxX,
         minY,
         minZ,
         maxX,
         maxY,
         minZ,
         minX,
         maxY,
         minZ,
         red,
         green,
         blue,
         alpha
      );
      appendQuad(
         buffer,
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
         maxZ,
         red,
         green,
         blue,
         alpha
      );
      appendQuad(
         buffer,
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
         minZ,
         red,
         green,
         blue,
         alpha
      );
      appendQuad(
         buffer,
         maxX,
         minY,
         minZ,
         maxX,
         minY,
         maxZ,
         maxX,
         maxY,
         maxZ,
         maxX,
         maxY,
         minZ,
         red,
         green,
         blue,
         alpha
      );
   }

   private static AABB brewProgressBounds(BlockPos position, sg.BrewingStandLogic.BrewView view) {
      double progress = Mth.clamp((double)(400 - view.brewingTicks) / Math.max(1, 399), 0.0, 1.0);
      double radius = progress * PROGRESS_BOX_MAX_RADIUS;
      double centerX = position.getX() + PROGRESS_BOX_CENTER_X_OFFSET;
      double centerY = position.getY() + PROGRESS_BOX_CENTER_Y_OFFSET;
      double centerZ = position.getZ() + PROGRESS_BOX_CENTER_Z_OFFSET;
      return new AABB(
         centerX - radius,
         centerY - radius,
         centerZ - radius,
         centerX + radius,
         centerY + radius,
         centerZ + radius
      );
   }

   public static sg.BrewingStandLogic.BrewView readCurrentView(
      Level level,
      Player player,
      BlockPos position,
      Map<BlockPos, sg.BrewingStandLogic.StandPhase> phases,
      sg.BrewingSupplyPlanner.PotionRecipe recipe,
      BlockPos openStandPosition,
      AbstractContainerMenu menu
   ) {
      if (level == null || player == null || position == null) {
         return null;
      } else if (Objects.equals(position, openStandPosition)
         && menu instanceof BrewingStandMenu standMenu) {
         return readView(position, standMenu, recipe, phases);
      } else {
         return level.getBlockEntity(position) instanceof BrewingStandBlockEntity stand
            ? readView(position, stand, recipe, phases)
            : null;
      }
   }

   private static boolean hasStageIngredient(
      sg.BrewingSupplyPlanner.InventoryState inventory, sg.BrewingSupplyPlanner.PotionRecipe recipe, int stage
   ) {
      return recipe.ingredientAt(stage) == Items.BLAZE_POWDER || inventory.ingredientCount(stage) > 0;
   }

   public static boolean canRefuelIngredient(
      sg.BrewingStandLogic.BrewView view,
      sg.BrewingSupplyPlanner.InventoryState inventory,
      sg.BrewingSupplyPlanner.PotionRecipe recipe
   ) {
      return view != null
            && view.brewingTicks <= 0
            && !view.ingredient.isEmpty()
            && needsFuel(view)
         ? inventory.blazePowder > 0 && sg.BrewingSupplyPlanner.isRecipeIngredient(view.ingredient.getItem(), recipe)
         : false;
   }

   public static sg.BrewingStandLogic.StandPhase nextWaitingPhase(sg.BrewingStandLogic.StandPhase phase, int stageCount) {
      int stage = stageIndex(phase);
      if (stage < 0) {
         return phase;
      }

      int nextStage = stage + 1;
      return nextStage >= Math.max(1, stageCount) ? sg.BrewingStandLogic.StandPhase.Ready : waitingPhase(nextStage);
   }

   public static sg.BrewingStandLogic.StandPhase resolvePhase(
      sg.BrewingStandLogic.BrewView view,
      sg.BrewingStandLogic.StandPhase previousPhase,
      sg.BrewingSupplyPlanner.PotionRecipe recipe
   ) {
      if (view.unrecognizedItemSlots > 0 || hasMixedPotionStages(view)) {
         return sg.BrewingStandLogic.StandPhase.Blocked;
      } else if (view.occupiedBottleSlots == 0 && view.brewingTicks == 0 && view.ingredient.isEmpty()) {
         return sg.BrewingStandLogic.StandPhase.Empty;
      } else if (view.finalPotionSlots > 0) {
         return view.finalPotionSlots == view.occupiedBottleSlots ? sg.BrewingStandLogic.StandPhase.Ready : sg.BrewingStandLogic.StandPhase.Blocked;
      } else if (!view.ingredient.isEmpty()) {
         int ingredientStage = recipe.ingredientStage(view.ingredient.getItem());
         return ingredientStage >= 0 ? runningPhase(ingredientStage) : sg.BrewingStandLogic.StandPhase.Blocked;
      } else if (view.brewingTicks > 0) {
         int previousStage = stageIndex(previousPhase);
         return runningPhase(Math.max(previousStage, 0));
      } else if (view.occupiedBottleSlots > 0 && view.emptyBottleSlots > 0) {
         return canFillWithWater(view) ? sg.BrewingStandLogic.StandPhase.Filling : sg.BrewingStandLogic.StandPhase.Blocked;
      } else if (view.occupiedBottleSlots == 3 && view.waterBottleSlots == 3) {
         return waitingPhase(0);
      } else if (view.occupiedBottleSlots == 3 && view.stageZeroPotionSlots == 3) {
         return waitingPhase(1);
      } else if (view.occupiedBottleSlots == 3 && view.stageOnePotionSlots == 3) {
         return waitingPhase(2);
      } else {
         return recipe.stageCount() > 3 && view.occupiedBottleSlots == 3 && view.stageTwoPotionSlots == 3
            ? waitingPhase(3)
            : sg.BrewingStandLogic.StandPhase.Blocked;
      }
   }

   public static boolean isBlocked(sg.BrewingStandLogic.BrewView view) {
      return view == null
         ? false
         : view.unrecognizedItemSlots > 0
            || hasMixedPotionStages(view)
            || view.finalPotionSlots > 0 && view.finalPotionSlots != view.occupiedBottleSlots
            || view.occupiedBottleSlots > 0 && view.emptyBottleSlots > 0 && !canFillWithWater(view);
   }

   private static boolean bottlesMatchStage(sg.BrewingStandLogic.BrewView view, int stage) {
      if (view != null && stage >= 0) {
         return switch (stage) {
            case 0 -> view.waterBottleSlots > 0 && view.waterBottleSlots == view.occupiedBottleSlots;
            case 1 -> view.stageZeroPotionSlots > 0 && view.stageZeroPotionSlots == view.occupiedBottleSlots;
            case 2 -> view.stageOnePotionSlots > 0 && view.stageOnePotionSlots == view.occupiedBottleSlots;
            case 3 -> view.stageTwoPotionSlots > 0 && view.stageTwoPotionSlots == view.occupiedBottleSlots;
            default -> false;
         };
      } else {
         return false;
      }
   }

   public static boolean canStartStage(
      sg.BrewingStandLogic.BrewView view,
      sg.BrewingSupplyPlanner.InventoryState inventory,
      sg.BrewingSupplyPlanner.PotionRecipe recipe,
      int stage
   ) {
      return view.phase == waitingPhase(stage)
         && hasStageIngredient(inventory, recipe, stage)
         && hasRequiredBlazePowder(view, inventory, recipe, stage);
   }

   public static boolean canInsertWaterBottles(sg.BrewingStandLogic.BrewView view, sg.BrewingSupplyPlanner.InventoryState inventory) {
      return inventory.waterBottles > 0
         && view.phase != sg.BrewingStandLogic.StandPhase.Ready
         && view.phase != sg.BrewingStandLogic.StandPhase.Blocked
         && view.emptyBottleSlots > 0
         && canFillWithWater(view);
   }

   public static boolean hasActionableOrBrewingStand(
      List<sg.BrewingStandLogic.BrewView> views,
      sg.BrewingSupplyPlanner.InventoryState inventory,
      sg.BrewingSupplyPlanner.PotionRecipe recipe
   ) {
      for (sg.BrewingStandLogic.BrewView view : views) {
         if (view != null
            && (hasAvailableAction(view, inventory, recipe) || view.brewingTicks > 0)) {
            return true;
         }
      }

      return false;
   }

   private static void renderFilledBox(AABB bounds, Vec3 cameraPosition, int color) {
      float[] rgba = ColorUtils.toRgba(color);
      double minX = bounds.minX - cameraPosition.x;
      double minY = bounds.minY - cameraPosition.y;
      double minZ = bounds.minZ - cameraPosition.z;
      double maxX = bounds.maxX - cameraPosition.x;
      double maxY = bounds.maxY - cameraPosition.y;
      double maxZ = bounds.maxZ - cameraPosition.z;
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableDepthTest();
      RenderSystem.disableCull();
      RenderSystem.setShader(CoreShaders.POSITION_COLOR);
      Tesselator tesselator = Tesselator.getInstance();
      BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
      appendBoxFaces(
         buffer,
         minX,
         minY,
         minZ,
         maxX,
         maxY,
         maxZ,
         rgba
      );
      com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(buffer.buildOrThrow());
      RenderSystem.enableCull();
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
   }

   public static int stageIndex(sg.BrewingStandLogic.StandPhase phase) {
      for (int stage = 0; stage < WAITING_PHASES.length; stage++) {
         if (phase == WAITING_PHASES[stage] || phase == RUNNING_PHASES[stage]) {
            return stage;
         }
      }

      return -1;
   }

   public static boolean hasContentsOrActiveBrew(sg.BrewingStandLogic.BrewView view) {
      return view != null && (view.occupiedBottleSlots > 0 || !view.ingredient.isEmpty() || view.brewingTicks > 0);
   }

   private static void appendQuad(
      BufferBuilder buffer,
      double x0,
      double y0,
      double z0,
      double x1,
      double y1,
      double z1,
      double x2,
      double y2,
      double z2,
      double x3,
      double y3,
      double z3,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      buffer.addVertex((float)x0, (float)y0, (float)z0)
         .setColor(red, green, blue, alpha);
      buffer.addVertex((float)x1, (float)y1, (float)z1)
         .setColor(red, green, blue, alpha);
      buffer.addVertex((float)x2, (float)y2, (float)z2)
         .setColor(red, green, blue, alpha);
      buffer.addVertex((float)x3, (float)y3, (float)z3)
         .setColor(red, green, blue, alpha);
   }

   public static boolean canFillWithWater(sg.BrewingStandLogic.BrewView view) {
      return view.occupiedBottleSlots == 0 || view.waterBottleSlots == view.occupiedBottleSlots;
   }

   public static sg.BrewingStandLogic.BrewView readView(
      BlockPos position,
      BrewingStandMenu menu,
      sg.BrewingSupplyPlanner.PotionRecipe recipe,
      Map<BlockPos, sg.BrewingStandLogic.StandPhase> phases
   ) {
      return createView(
         position,
         recipe,
         menu.getBrewingTicks(),
         menu.getFuel(),
         menu.getSlot(3).getItem().copy(),
         menu.getSlot(4).getItem().copy(),
         bottleSlot -> menu.getSlot(bottleSlot).getItem(),
         phases
      );
   }

   public static boolean hasMixedPotionStages(sg.BrewingStandLogic.BrewView view) {
      int presentStageCount = (view.waterBottleSlots > 0 ? 1 : 0)
         + (view.stageZeroPotionSlots > 0 ? 1 : 0)
         + (view.stageOnePotionSlots > 0 ? 1 : 0)
         + (view.stageTwoPotionSlots > 0 ? 1 : 0)
         + (view.finalPotionSlots > 0 ? 1 : 0);
      return presentStageCount > 1;
   }

   private static boolean isWaterSource(Level level, BlockPos position) {
      return level.getBlockState(position).getBlock() == Blocks.WATER
         || level.getFluidState(position).is(FluidTags.WATER);
   }

   public static void predictStageCompletion(
      sg.BrewingStandLogic.BrewView view,
      sg.BrewingStandLogic.StandPhase completedPhase,
      sg.BrewingSupplyPlanner.PotionRecipe recipe
   ) {
      if (view != null) {
         int stage = stageIndex(completedPhase);
         if (stage == 0) {
            view.stageZeroPotionCount = view.stageZeroPotionCount + view.waterBottleCount;
            view.stageZeroPotionSlots = view.stageZeroPotionSlots + view.waterBottleSlots;
            view.waterBottleCount = 0;
            view.waterBottleSlots = 0;
         } else if (stage == 1) {
            view.stageOnePotionCount = view.stageOnePotionCount + view.stageZeroPotionCount;
            view.stageOnePotionSlots = view.stageOnePotionSlots + view.stageZeroPotionSlots;
            view.stageZeroPotionCount = 0;
            view.stageZeroPotionSlots = 0;
         } else if (stage == 2) {
            if (recipe != null && recipe.stageCount() > 3) {
               view.stageTwoPotionCount = view.stageTwoPotionCount + view.stageOnePotionCount;
               view.stageTwoPotionSlots = view.stageTwoPotionSlots + view.stageOnePotionSlots;
            } else {
               view.finalPotionCount = view.finalPotionCount + view.stageOnePotionCount;
               view.finalPotionSlots = view.finalPotionSlots + view.stageOnePotionSlots;
            }

            view.stageOnePotionCount = 0;
            view.stageOnePotionSlots = 0;
         } else if (stage == 3) {
            view.finalPotionCount = view.finalPotionCount + view.stageTwoPotionCount;
            view.finalPotionSlots = view.finalPotionSlots + view.stageTwoPotionSlots;
            view.stageTwoPotionCount = 0;
            view.stageTwoPotionSlots = 0;
         }

         view.brewingTicks = 0;
         view.ingredient = ItemStack.EMPTY;
         view.phase = nextWaitingPhase(completedPhase, recipe == null ? 3 : recipe.stageCount());
      }
   }

   private static void countBottle(
      sg.BrewingStandLogic.BrewView view, ItemStack bottle, sg.BrewingSupplyPlanner.PotionRecipe recipe
   ) {
      if (bottle.isEmpty()) {
         view.emptyBottleSlots++;
      } else {
         view.occupiedBottleSlots++;
         if (sg.BrewingSupplyPlanner.isWaterBottle(bottle)) {
            view.waterBottleCount = view.waterBottleCount + bottle.getCount();
            view.waterBottleSlots++;
         } else if (sg.BrewingSupplyPlanner.matchesFinalPotion(bottle, recipe)) {
            view.finalPotionCount = view.finalPotionCount + bottle.getCount();
            view.finalPotionSlots++;
         } else if (sg.BrewingSupplyPlanner.matchesStageZeroPotion(bottle, recipe)) {
            view.stageZeroPotionCount = view.stageZeroPotionCount + bottle.getCount();
            view.stageZeroPotionSlots++;
         } else if (sg.BrewingSupplyPlanner.matchesStageOnePotion(bottle, recipe)) {
            view.stageOnePotionCount = view.stageOnePotionCount + bottle.getCount();
            view.stageOnePotionSlots++;
         } else if (recipe.stageCount() > 3 && sg.BrewingSupplyPlanner.matchesStageTwoPotion(bottle, recipe)) {
            view.stageTwoPotionCount = view.stageTwoPotionCount + bottle.getCount();
            view.stageTwoPotionSlots++;
         } else {
            view.unrecognizedItemCount = view.unrecognizedItemCount + bottle.getCount();
            view.unrecognizedItemSlots++;
         }
      }
   }

   public static sg.BrewingStandLogic.StandPhase waitingPhase(int stage) {
      return WAITING_PHASES[stage];
   }

   public static class BrewView {
      public BlockPos position;
      public final ItemStack[] bottles = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
      public sg.BrewingStandLogic.StandPhase phase = sg.BrewingStandLogic.StandPhase.Empty;
      public ItemStack ingredient = ItemStack.EMPTY;
      public ItemStack fuelItem = ItemStack.EMPTY;
      public int brewingTicks;
      public int fuel;
      public int occupiedBottleSlots;
      public int emptyBottleSlots;
      public int waterBottleCount;
      public int waterBottleSlots;
      public int stageZeroPotionCount;
      public int stageZeroPotionSlots;
      public int stageOnePotionCount;
      public int stageOnePotionSlots;
      public int stageTwoPotionCount;
      public int stageTwoPotionSlots;
      public int finalPotionCount;
      public int finalPotionSlots;
      public int unrecognizedItemCount;
      public int unrecognizedItemSlots;
   }

   public static class EnvState {
      public final List<BlockPos> brewingStands = new ArrayList<>();
      public BlockPos nearestChest;
      public BlockPos nearestCraftingTable;
      public BlockPos nearestWater;
   }

   public enum StandPhase {
      Empty,
      Filling,
      Blocked,
      WWBottleReady,
      FirstRun,
      WaitSecond,
      SecondRun,
      WaitThird,
      ThirdRun,
      WaitFourth,
      FourthRun,
      Ready;
   }
}
