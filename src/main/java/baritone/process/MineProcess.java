package baritone.process;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalComposite;
import baritone.api.pathing.goals.GoalRunAway;
import baritone.api.pathing.goals.GoalTwoBlocks;
import baritone.api.process.IMineProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.BlockOptionalMeta;
import baritone.api.utils.BlockOptionalMetaLookup;
import baritone.api.utils.BlockUtils;
import baritone.api.utils.RayTraceUtils;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.SettingsUtil;
import baritone.api.utils.VecUtils;
import baritone.api.utils.input.Input;
import baritone.cache.CachedChunk;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.path.PathExecutor;
import baritone.utils.BaritoneProcessHelper;
import baritone.utils.BlockBreakHelper;
import baritone.utils.BlockStateInterface;
import britva.client.BritvaClient;
import britva.client.module.impl.player.MineBaritone;
import britva.client.module.impl.player.XrayBaritone;
import britva.client.module.impl.render.XrayBypass;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import sg.FlightDebugLog;
import sg.ClientTraceLog;
import sg.BotDebugLog;

public final class MineProcess extends BaritoneProcessHelper implements IMineProcess {
   private BlockOptionalMetaLookup filter;
   private List<BlockPos> knownOreLocations;
   private List<BlockPos> blacklist;
   private Map<BlockPos, Long> blacklistUntil;
   private Map<BlockPos, Integer> blacklistCount;
   private static final long BLACKLIST_TEMP_MS = 5000L;
   private Map<BlockPos, Long> anticipatedDrops;
   private BlockPos branchPoint;
   private GoalRunAway branchPointRunaway;
   private int desiredQuantity;
   private int tickCount;
   private BlockPos lastFeet = null;
   private long lastMoveTime = 0L;
   private static final long STUCK_MS = 3000L;
   private BlockPos breakTarget = null;
   private long breakSince = 0L;
   private static final long BREAK_TIMEOUT_MS = 5000L;
   private static final long FROZEN_ABORT_MS = 12000L;
   private long frozenSince = 0L;
   private static final boolean DEBUG = false;
   private long emptyTargetsSince = 0L;
   private long lastResetTime = 0L;
   private static final long EMPTY_MS = 5000L;
   private BlockPos smoothAimBlock = null;
   private int smoothAimTicks = 0;
   private static final double VERTICAL_COST_WEIGHT = 9.0;
   private static final float AIM_JITTER = 0.475F;
   private BlockPos aimJitterFor;
   private float aimJitterA;
   private float aimJitterB;
   private float aimJitterDepth = 0.45F;
   private final Random aimJitterRng = new Random();

   private boolean internalMiningGoal(BlockPos arg0_m300e22da917329ff, CalculationContext arg1_m300e22da917329ff, List<BlockPos> arg2_m300e22da917329ff) {
      if (arg2_m300e22da917329ff.contains(arg0_m300e22da917329ff)) {
         return true;
      }

      BlockState local4_2_m300e22da917329ff = arg1_m300e22da917329ff.bsi.get0(arg0_m300e22da917329ff);
      return Baritone.settings().internalMiningAirException.value && local4_2_m300e22da917329ff.getBlock() instanceof AirBlock
         ? true
         : this.filter.has(local4_2_m300e22da917329ff) && plausibleToBreak(arg1_m300e22da917329ff, arg0_m300e22da917329ff);
   }

   private void rescan(List<BlockPos> arg0_m80c84155e8fe3685, CalculationContext arg1_m80c84155e8fe3685, List<BlockPos> arg2_m80c84155e8fe3685) {
      BlockOptionalMetaLookup local4_1_m80c84155e8fe3685 = this.filterFilter();
      if (local4_1_m80c84155e8fe3685 != null) {
         if (!Baritone.settings().legitMine.value) {
            List<BlockPos> local5_4_m80c84155e8fe3685 = this.droppedItemsScan();
            List<BlockPos> local6_5_m80c84155e8fe3685 = searchWorld(
               arg1_m80c84155e8fe3685,
               local4_1_m80c84155e8fe3685,
               Baritone.settings().mineMaxOreLocationsCount.value,
               arg0_m80c84155e8fe3685,
               this.blacklist,
               local5_4_m80c84155e8fe3685,
               arg2_m80c84155e8fe3685
            );
            local6_5_m80c84155e8fe3685.addAll(local5_4_m80c84155e8fe3685);
            if (local6_5_m80c84155e8fe3685.isEmpty() && !Baritone.settings().exploreForBlocks.value) {
               this.logDirect("No locations for " + local4_1_m80c84155e8fe3685 + " known, cancelling");
               if (Baritone.settings().notificationOnMineFail.value) {
                  this.logNotification("No locations for " + local4_1_m80c84155e8fe3685 + " known, cancelling", true);
               }

               this.cancel();
            } else {
               this.knownOreLocations = local6_5_m80c84155e8fe3685;
            }
         }
      }
   }

   @Override
   public void onLostControl() {
      this.mine(0, (BlockOptionalMetaLookup)null);
   }

   public List<BlockPos> droppedItemsScan() {
      if (!Baritone.settings().mineScanDroppedItems.value) {
         return Collections.emptyList();
      }

      List<BlockPos> local1_2_me54c94ea128a3deb = new ArrayList<>();

      for (Entity local3_4_me54c94ea128a3deb : ((ClientLevel)this.ctx.world()).entitiesForRendering()) {
         if (local3_4_me54c94ea128a3deb instanceof ItemEntity local4_5_me54c94ea128a3deb) {
            if (this.filter.has(local4_5_me54c94ea128a3deb.getItem())) {
               local1_2_me54c94ea128a3deb.add(local3_4_me54c94ea128a3deb.blockPosition());
            } else if (mineBaritoneMode() && isMineBaritoneDrop(local4_5_me54c94ea128a3deb.getItem().getItem())) {
               local1_2_me54c94ea128a3deb.add(local3_4_me54c94ea128a3deb.blockPosition());
            }
         }
      }

      local1_2_me54c94ea128a3deb.addAll(this.anticipatedDrops.keySet());
      return local1_2_me54c94ea128a3deb;
   }

   public static boolean isNextToAir(CalculationContext arg0_m586ce2bccf0d5478, BlockPos arg1_m586ce2bccf0d5478) {
      int local2_1_m586ce2bccf0d5478 = Baritone.settings().allowOnlyExposedOresDistance.value;

      for (int local3_2_m586ce2bccf0d5478 = -local2_1_m586ce2bccf0d5478; local3_2_m586ce2bccf0d5478 <= local2_1_m586ce2bccf0d5478; local3_2_m586ce2bccf0d5478++) {
         for (int local4_3_m586ce2bccf0d5478 = -local2_1_m586ce2bccf0d5478;
            local4_3_m586ce2bccf0d5478 <= local2_1_m586ce2bccf0d5478;
            local4_3_m586ce2bccf0d5478++
         ) {
            for (int local5_4_m586ce2bccf0d5478 = -local2_1_m586ce2bccf0d5478;
               local5_4_m586ce2bccf0d5478 <= local2_1_m586ce2bccf0d5478;
               local5_4_m586ce2bccf0d5478++
            ) {
               if (Math.abs(local3_2_m586ce2bccf0d5478) + Math.abs(local4_3_m586ce2bccf0d5478) + Math.abs(local5_4_m586ce2bccf0d5478)
                     <= local2_1_m586ce2bccf0d5478
                  && MovementHelper.isTransparent(
                     arg0_m586ce2bccf0d5478.getBlock(
                        arg1_m586ce2bccf0d5478.getX() + local3_2_m586ce2bccf0d5478,
                        arg1_m586ce2bccf0d5478.getY() + local4_3_m586ce2bccf0d5478,
                        arg1_m586ce2bccf0d5478.getZ() + local5_4_m586ce2bccf0d5478
                     )
                  )) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   @Override
   public PathingCommand onTick(boolean arg0_mfe0d2cf5c2d6a272, boolean arg1_mfe0d2cf5c2d6a272) {
      if (!BritvaClient.betaAccess && !BritvaClient.getInstance().getModules().get(MineBaritone.class).isEnabled()) {
         mc.schedule(this::cancel);
      }

      if (mineBaritoneMode() && !inMineCube(this.ctx.playerFeet())) {
         this.baritone.getInputOverrideHandler().clearAllKeys();
         this.cancel();
         return null;
      }

      this.cleanExpiredBlacklist();
      if (this.desiredQuantity > 0) {
         int local3_3_mfe0d2cf5c2d6a272 = this.ctx
            .player()
            .getInventory()
            .items
            .stream()
            .filter(arg0_m387825950df472c3 -> this.filter.has(arg0_m387825950df472c3))
            .mapToInt(ItemStack::getCount)
            .sum();
         if (local3_3_mfe0d2cf5c2d6a272 >= this.desiredQuantity) {
            this.logDirect("Have " + local3_3_mfe0d2cf5c2d6a272 + " valid items");
            this.cancel();
            return null;
         }
      }

      if (arg0_mfe0d2cf5c2d6a272) {
         boolean local3_7_mfe0d2cf5c2d6a272 = this.ctx.player() != null && this.ctx.player().isInLava();
         if (!local3_7_mfe0d2cf5c2d6a272) {
            if (mineBaritoneMode() && !this.knownOreLocations.isEmpty()) {
               BlockPos local4_9_mfe0d2cf5c2d6a272 = this.knownOreLocations
                  .stream()
                  .min(Comparator.comparingDouble(this.ctx.playerFeet()::distSqr))
                  .orElse(null);
               if (local4_9_mfe0d2cf5c2d6a272 != null) {
                  this.blacklist.add(local4_9_mfe0d2cf5c2d6a272);
                  this.knownOreLocations.remove(local4_9_mfe0d2cf5c2d6a272);
                  XrayBypass.suppressMinedOre(local4_9_mfe0d2cf5c2d6a272);
                  MineBaritone.blacklistBlock(local4_9_mfe0d2cf5c2d6a272);
                  this.logDirect(
                     "[MB] руда недостижима "
                        + local4_9_mfe0d2cf5c2d6a272.getX()
                        + " "
                        + local4_9_mfe0d2cf5c2d6a272.getY()
                        + " "
                        + local4_9_mfe0d2cf5c2d6a272.getZ()
                        + " -> блеклист"
                  );
               }

               if (this.knownOreLocations.isEmpty()) {
                  this.cancel();
                  return null;
               }
            } else {
               if (this.knownOreLocations.isEmpty() || !Baritone.settings().blacklistClosestOnFailure.value) {
                  this.logDirect("Unable to find any path to " + this.filter + ", canceling mine");
                  this.cancel();
                  return null;
               }

               this.logDirect("Unable to find any path to " + this.filter + ", blacklisting closest...");
               this.knownOreLocations.stream().min(Comparator.comparingDouble(this.ctx.playerFeet()::distSqr)).ifPresent(this.blacklist::add);
               this.knownOreLocations.removeIf(this.blacklist::contains);
               this.blacklist.forEach(XrayBypass::suppressMinedOre);
            }
         }
      }

      this.updateLoucaSystem();
      int local3_15_mfe0d2cf5c2d6a272 = Baritone.settings().mineGoalUpdateInterval.value;
      List<BlockPos> local4_16_mfe0d2cf5c2d6a272 = new ArrayList<>(this.knownOreLocations);
      if (local3_15_mfe0d2cf5c2d6a272 != 0 && this.tickCount++ % local3_15_mfe0d2cf5c2d6a272 == 0) {
         CalculationContext local5_17_mfe0d2cf5c2d6a272 = new CalculationContext(this.baritone, true);
         List<BlockPos> local6_18_mfe0d2cf5c2d6a272 = oresSnapshotOrNull();
         Baritone.getExecutor().execute(() -> this.rescan(local4_16_mfe0d2cf5c2d6a272, local5_17_mfe0d2cf5c2d6a272, local6_18_mfe0d2cf5c2d6a272));
      }

      if (Baritone.settings().legitMine.value && !this.addNearby()) {
         this.cancel();
         return null;
      }

      Optional<BlockPos> local5_21_mfe0d2cf5c2d6a272 = local4_16_mfe0d2cf5c2d6a272.stream()
         .filter(
            arg0_me7034bea01b65d00 -> arg0_me7034bea01b65d00.getX() == this.ctx.playerFeet().getX()
               && arg0_me7034bea01b65d00.getZ() == this.ctx.playerFeet().getZ()
         )
         .filter(
            arg0_mae69b2bc03f02517 -> arg0_mae69b2bc03f02517.getY() >= this.ctx.playerFeet().getY()
               || this.baritone.isCreativeFlyMode() && arg0_mae69b2bc03f02517.getY() == this.ctx.playerFeet().getY() - 1
         )
         .filter(arg0_me9c54615f635ee89 -> !(BlockStateInterface.get(this.ctx, arg0_me9c54615f635ee89).getBlock() instanceof AirBlock))
         .min(Comparator.comparingDouble(this.ctx.playerFeet().above()::distSqr));
      if (local5_21_mfe0d2cf5c2d6a272.isEmpty() && this.baritone.isCreativeFlyMode()) {
         Vec3 local6_22_mfe0d2cf5c2d6a272 = this.ctx.player().getEyePosition();
         local5_21_mfe0d2cf5c2d6a272 = local4_16_mfe0d2cf5c2d6a272.stream()
            .filter(arg0_m3e85c1cdd4b1e343 -> !(BlockStateInterface.get(this.ctx, arg0_m3e85c1cdd4b1e343).getBlock() instanceof AirBlock))
            .filter(
               arg1_mb94704aa7f933a82 -> local6_22_mfe0d2cf5c2d6a272.distanceToSqr(
                     arg1_mb94704aa7f933a82.getX() + 0.5, arg1_mb94704aa7f933a82.getY() + 0.5, arg1_mb94704aa7f933a82.getZ() + 0.5
                  )
                  < 20.25
            )
            .min(
               Comparator.comparingDouble(
                  arg1_m7c63a5374f48f23a -> local6_22_mfe0d2cf5c2d6a272.distanceToSqr(
                     arg1_m7c63a5374f48f23a.getX() + 0.5, arg1_m7c63a5374f48f23a.getY() + 0.5, arg1_m7c63a5374f48f23a.getZ() + 0.5
                  )
               )
            );
         local5_21_mfe0d2cf5c2d6a272.ifPresent(
            arg0_m18ce868908b05362 -> sg.BotDebugLog.logChanged(
               "mine", "рядом", "руда " + arg0_m18ce868908b05362 + " в досягаемости — бью с места, без посадки и пути"
            )
         );
      }

      this.baritone.getInputOverrideHandler().clearAllKeys();
      BlockPos local6_24_mfe0d2cf5c2d6a272 = this.ctx.playerFeet();
      long local7_25_mfe0d2cf5c2d6a272 = System.currentTimeMillis();
      boolean local9_28_mfe0d2cf5c2d6a272 = this.lastFeet != null && this.lastFeet.equals(local6_24_mfe0d2cf5c2d6a272);
      BlockPos local10_31_mfe0d2cf5c2d6a272 = local9_28_mfe0d2cf5c2d6a272 ? this.ctx.getSelectedBlock().orElse(null) : null;
      if (local10_31_mfe0d2cf5c2d6a272 != null && local10_31_mfe0d2cf5c2d6a272.equals(this.breakTarget)) {
         if (local7_25_mfe0d2cf5c2d6a272 - this.breakSince >= 5000L) {
            boolean local11_34_mfe0d2cf5c2d6a272 = local4_16_mfe0d2cf5c2d6a272.contains(local10_31_mfe0d2cf5c2d6a272);
            this.logDirect(
               "Блок "
                  + local10_31_mfe0d2cf5c2d6a272.getX()
                  + " "
                  + local10_31_mfe0d2cf5c2d6a272.getY()
                  + " "
                  + local10_31_mfe0d2cf5c2d6a272.getZ()
                  + " не ломается 5с — бросаю"
            );

            try {
               sg.ClientTraceLog.log(
                  "mine",
                  "не ломается "
                     + local10_31_mfe0d2cf5c2d6a272
                     + " блок="
                     + this.ctx.world().getBlockState(local10_31_mfe0d2cf5c2d6a272).getBlock()
                     + " руда="
                     + local11_34_mfe0d2cf5c2d6a272
                     + " вОбломках="
                     + XrayBypass.getOreBoxes().containsKey(local10_31_mfe0d2cf5c2d6a272)
                     + " ноги="
                     + local6_24_mfe0d2cf5c2d6a272
                     + " вГолове="
                     + (
                        local10_31_mfe0d2cf5c2d6a272.getX() == local6_24_mfe0d2cf5c2d6a272.getX()
                           && local10_31_mfe0d2cf5c2d6a272.getZ() == local6_24_mfe0d2cf5c2d6a272.getZ()
                           && local10_31_mfe0d2cf5c2d6a272.getY() > local6_24_mfe0d2cf5c2d6a272.getY()
                     )
               );
            } catch (Throwable var23) {
            }

            if (local11_34_mfe0d2cf5c2d6a272) {
               this.addToBlacklist(local10_31_mfe0d2cf5c2d6a272);
               this.knownOreLocations.remove(local10_31_mfe0d2cf5c2d6a272);
               local4_16_mfe0d2cf5c2d6a272.remove(local10_31_mfe0d2cf5c2d6a272);
            }

            this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_LEFT, false);
            this.breakTarget = null;
            this.breakSince = local7_25_mfe0d2cf5c2d6a272;
         }
      } else {
         this.breakTarget = local10_31_mfe0d2cf5c2d6a272;
         this.breakSince = local7_25_mfe0d2cf5c2d6a272;
      }

      boolean local11_45_mfe0d2cf5c2d6a272 = this.ctx.getSelectedBlock().isPresent()
         && local4_16_mfe0d2cf5c2d6a272.contains(this.ctx.getSelectedBlock().get())
         && this.ctx.getSelectedBlock().get().getX() == local6_24_mfe0d2cf5c2d6a272.getX()
         && this.ctx.getSelectedBlock().get().getZ() == local6_24_mfe0d2cf5c2d6a272.getZ();
      if (this.lastFeet == null || !this.lastFeet.equals(local6_24_mfe0d2cf5c2d6a272) || local11_45_mfe0d2cf5c2d6a272 || this.externalPause()) {
         this.lastFeet = local6_24_mfe0d2cf5c2d6a272;
         this.lastMoveTime = local7_25_mfe0d2cf5c2d6a272;
      }

      boolean local12_50_mfe0d2cf5c2d6a272 = local7_25_mfe0d2cf5c2d6a272 - this.lastMoveTime >= 3000L && !this.externalPause();
      boolean local13_51_mfe0d2cf5c2d6a272 = this.baritone.getPathingBehavior().isPathing();
      sg.BotDebugLog.logThrottled(
         "mine",
         "срез",
         1000L,
         "срез: ноги="
            + local6_24_mfe0d2cf5c2d6a272
            + " целей="
            + local4_16_mfe0d2cf5c2d6a272.size()
            + " стою="
            + local9_28_mfe0d2cf5c2d6a272
            + " путь="
            + local13_51_mfe0d2cf5c2d6a272
            + " стак="
            + local12_50_mfe0d2cf5c2d6a272
            + " пауза="
            + this.externalPause()
            + " смотрю="
            + this.ctx.getSelectedBlock().orElse(null)
            + " ковыряю="
            + this.breakTarget
            + (this.breakTarget != null ? " уже=" + (local7_25_mfe0d2cf5c2d6a272 - this.breakSince) + "мс" : "")
            + " ближайшая="
            + local4_16_mfe0d2cf5c2d6a272.stream().min(Comparator.comparingDouble(local6_24_mfe0d2cf5c2d6a272::distSqr)).orElse(null)
      );
      if (local9_28_mfe0d2cf5c2d6a272 && !local13_51_mfe0d2cf5c2d6a272 && !this.externalPause()) {
         if (local7_25_mfe0d2cf5c2d6a272 - this.frozenSince >= 12000L) {
            this.frozenSince = local7_25_mfe0d2cf5c2d6a272;
            this.logDirect("Стою на месте 12с без пути — снимаю добычу");

            try {
               sg.ClientTraceLog.log(
                  "mine",
                  "заморозка 12с: ноги="
                     + local6_24_mfe0d2cf5c2d6a272
                     + " цель="
                     + this.breakTarget
                     + " целей="
                     + local4_16_mfe0d2cf5c2d6a272.size()
                     + " смотрю="
                     + this.ctx.getSelectedBlock().orElse(null)
               );
            } catch (Throwable var21) {
            }

            this.baritone.getInputOverrideHandler().clearAllKeys();
            this.baritone.getInputOverrideHandler().getBlockBreakHelper().stopBreakingBlock();
            this.cancel();
            return null;
         }
      } else {
         this.frozenSince = local7_25_mfe0d2cf5c2d6a272;
      }

      if (local4_16_mfe0d2cf5c2d6a272.isEmpty()) {
         if (this.ctx.player() != null && this.ctx.player().isInLava()) {
            this.emptyTargetsSince = 0L;
         } else if (this.emptyTargetsSince == 0L) {
            this.emptyTargetsSince = local7_25_mfe0d2cf5c2d6a272;
         } else if (oresMode() && local7_25_mfe0d2cf5c2d6a272 - this.emptyTargetsSince >= 1000L && local7_25_mfe0d2cf5c2d6a272 - this.lastResetTime >= 1000L) {
            this.lastResetTime = local7_25_mfe0d2cf5c2d6a272;
            this.emptyTargetsSince = 0L;

            try {
               XrayBypass.getOreBoxes().clear();
               BritvaClient.getInstance().getModules().getXrayBaritone().resetCurrentOwnerWorkflow();
            } catch (Throwable local14_66_mfe0d2cf5c2d6a272) {
               local14_66_mfe0d2cf5c2d6a272.printStackTrace();
            }

            this.baritone.getInputOverrideHandler().clearAllKeys();
            this.cancel();
            return null;
         }
      } else {
         this.emptyTargetsSince = 0L;
      }

      if (local5_21_mfe0d2cf5c2d6a272.isPresent() && (this.ctx.player().onGround() || this.baritone.isCreativeFlyMode())) {
         BlockPos local14_71_mfe0d2cf5c2d6a272 = local5_21_mfe0d2cf5c2d6a272.get();
         BlockState local15_72_mfe0d2cf5c2d6a272 = this.baritone.bsi.get0(local14_71_mfe0d2cf5c2d6a272);
         boolean local16_75_mfe0d2cf5c2d6a272 = this.baritone.isCreativeFlyMode() && this.ctx.player().hasEffect(MobEffects.FIRE_RESISTANCE);
         if (local16_75_mfe0d2cf5c2d6a272
            || !MovementHelper.avoidBreaking(
               this.baritone.bsi,
               local14_71_mfe0d2cf5c2d6a272.getX(),
               local14_71_mfe0d2cf5c2d6a272.getY(),
               local14_71_mfe0d2cf5c2d6a272.getZ(),
               local15_72_mfe0d2cf5c2d6a272
            )) {
            Optional<Rotation> local17_77_mfe0d2cf5c2d6a272 = RotationUtils.reachable(this.ctx, local14_71_mfe0d2cf5c2d6a272);
            if (local17_77_mfe0d2cf5c2d6a272.isEmpty() && this.baritone.isCreativeFlyMode() && arg1_mfe0d2cf5c2d6a272) {
               BlockPos local18_78_mfe0d2cf5c2d6a272 = this.softObstacleTowards(local14_71_mfe0d2cf5c2d6a272);
               if (local18_78_mfe0d2cf5c2d6a272 != null) {
                  Optional<Rotation> local19_79_mfe0d2cf5c2d6a272 = RotationUtils.reachable(this.ctx, local18_78_mfe0d2cf5c2d6a272);
                  if (local19_79_mfe0d2cf5c2d6a272.isPresent()) {
                     boolean local20_80_mfe0d2cf5c2d6a272 = this.smoothAimAndReady(local19_79_mfe0d2cf5c2d6a272.get(), local18_78_mfe0d2cf5c2d6a272);
                     sg.BotDebugLog.logChanged(
                        "mine",
                        "трава",
                        "луч на "
                           + local14_71_mfe0d2cf5c2d6a272
                           + " перекрыт "
                           + this.baritone.bsi.get0(local18_78_mfe0d2cf5c2d6a272).getBlock()
                           + " в "
                           + local18_78_mfe0d2cf5c2d6a272
                           + " — выношу, готов="
                           + local20_80_mfe0d2cf5c2d6a272
                     );
                     sg.FlightDebugLog.logRateLimited(
                        "weed",
                        1000L,
                        this.ctx.player().getName().getString(),
                        "копка",
                        "трава "
                           + this.baritone.bsi.get0(local18_78_mfe0d2cf5c2d6a272).getBlock()
                           + " в "
                           + local18_78_mfe0d2cf5c2d6a272
                           + " перекрывает луч на руду — ломаю её"
                     );
                     if (local20_80_mfe0d2cf5c2d6a272) {
                        this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_LEFT, true);
                     }

                     return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
                  }
               }
            }

            if (local17_77_mfe0d2cf5c2d6a272.isPresent() && arg1_mfe0d2cf5c2d6a272) {
               MovementHelper.switchToBestToolFor(this.ctx, this.ctx.world().getBlockState(local14_71_mfe0d2cf5c2d6a272));
               boolean local18_83_mfe0d2cf5c2d6a272 = this.smoothAimAndReady(local17_77_mfe0d2cf5c2d6a272.get(), local14_71_mfe0d2cf5c2d6a272);
               sg.BotDebugLog.logChanged(
                  "mine",
                  "ветка",
                  "ветка=ШАХТА блок="
                     + local14_71_mfe0d2cf5c2d6a272
                     + " ("
                     + local15_72_mfe0d2cf5c2d6a272.getBlock()
                     + ") готов="
                     + local18_83_mfe0d2cf5c2d6a272
               );
               if (local18_83_mfe0d2cf5c2d6a272) {
                  this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_LEFT, true);
               }

               return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            }
         }
      }

      if (local12_50_mfe0d2cf5c2d6a272 && !local4_16_mfe0d2cf5c2d6a272.isEmpty() && arg1_mfe0d2cf5c2d6a272 && this.ctx.player().onGround()) {
         BlockPos local14_86_mfe0d2cf5c2d6a272 = this.pickBlockToUnstuck(local4_16_mfe0d2cf5c2d6a272);
         if (local14_86_mfe0d2cf5c2d6a272 != null) {
            Optional<Rotation> local15_87_mfe0d2cf5c2d6a272 = RotationUtils.reachable(this.ctx, local14_86_mfe0d2cf5c2d6a272);
            if (local15_87_mfe0d2cf5c2d6a272.isPresent()) {
               MovementHelper.switchToBestToolFor(this.ctx, this.baritone.bsi.get0(local14_86_mfe0d2cf5c2d6a272));
               boolean local16_88_mfe0d2cf5c2d6a272 = this.smoothAimAndReady(local15_87_mfe0d2cf5c2d6a272.get(), local14_86_mfe0d2cf5c2d6a272);
               sg.BotDebugLog.logChanged(
                  "mine",
                  "ветка",
                  "ветка=АНТИ-СТАК блок="
                     + local14_86_mfe0d2cf5c2d6a272
                     + " ("
                     + this.baritone.bsi.get0(local14_86_mfe0d2cf5c2d6a272).getBlock()
                     + ") руда="
                     + local4_16_mfe0d2cf5c2d6a272.contains(local14_86_mfe0d2cf5c2d6a272)
                     + " готов="
                     + local16_88_mfe0d2cf5c2d6a272
               );
               if (local16_88_mfe0d2cf5c2d6a272) {
                  this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_LEFT, true);
               }

               return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            }
         } else {
            boolean local15_94_mfe0d2cf5c2d6a272 = this.ctx.player() != null && this.ctx.player().isInLava();
            if (!local15_94_mfe0d2cf5c2d6a272 && !mineBaritoneMode()) {
               BlockPos local16_95_mfe0d2cf5c2d6a272 = this.targetBeingPathedTo(local4_16_mfe0d2cf5c2d6a272);
               if (local16_95_mfe0d2cf5c2d6a272 != null) {
                  this.addToBlacklist(local16_95_mfe0d2cf5c2d6a272);
                  this.knownOreLocations.remove(local16_95_mfe0d2cf5c2d6a272);
                  this.lastMoveTime = local7_25_mfe0d2cf5c2d6a272;
               }
            }
         }
      }

      PathingCommand local14_97_mfe0d2cf5c2d6a272 = this.updateGoal();
      if (local14_97_mfe0d2cf5c2d6a272 == null) {
         this.cancel();
         return null;
      } else {
         return local14_97_mfe0d2cf5c2d6a272;
      }
   }

   private Rotation centerRotation(BlockPos arg0_mbb7adaa33d296faf) {
      try {
         Vec3 local2_1_mbb7adaa33d296faf = this.ctx.player().getEyePosition(1.0F);
         Vec3 local3_2_mbb7adaa33d296faf = VecUtils.getBlockPosCenter(arg0_mbb7adaa33d296faf);
         Vec3 local4_3_mbb7adaa33d296faf = local2_1_mbb7adaa33d296faf.subtract(local3_2_mbb7adaa33d296faf);
         double local5_4_mbb7adaa33d296faf = this.ctx.playerController().getBlockReachDistance();
         List<Direction> local7_5_mbb7adaa33d296faf = new ArrayList<>(List.of(Direction.values()));
         local7_5_mbb7adaa33d296faf.sort(Comparator.comparingDouble(arg1_maf13f5e11dee257e -> -facing(arg1_maf13f5e11dee257e, local4_3_mbb7adaa33d296faf)));

         for (Direction local9_7_mbb7adaa33d296faf : local7_5_mbb7adaa33d296faf) {
            if (facing(local9_7_mbb7adaa33d296faf, local4_3_mbb7adaa33d296faf) <= 0.0) {
               break;
            }

            for (int local10_9_mbb7adaa33d296faf = 0; local10_9_mbb7adaa33d296faf < 2; local10_9_mbb7adaa33d296faf++) {
               Vec3 local11_12_mbb7adaa33d296faf = local10_9_mbb7adaa33d296faf == 0
                  ? this.faceAim(local3_2_mbb7adaa33d296faf, local9_7_mbb7adaa33d296faf, arg0_mbb7adaa33d296faf)
                  : local3_2_mbb7adaa33d296faf.add(
                     local9_7_mbb7adaa33d296faf.getStepX() * 0.45, local9_7_mbb7adaa33d296faf.getStepY() * 0.45, local9_7_mbb7adaa33d296faf.getStepZ() * 0.45
                  );
               Rotation local12_13_mbb7adaa33d296faf = RotationUtils.calcRotationFromVec3d(
                  local2_1_mbb7adaa33d296faf, local11_12_mbb7adaa33d296faf, this.ctx.playerRotations()
               );
               Rotation local13_14_mbb7adaa33d296faf = this.baritone.getLookBehavior().getAimProcessor().peekRotation(local12_13_mbb7adaa33d296faf);
               HitResult local14_15_mbb7adaa33d296faf = RayTraceUtils.rayTraceTowards(
                  this.ctx.player(), local13_14_mbb7adaa33d296faf, local5_4_mbb7adaa33d296faf, false
               );
               if (local14_15_mbb7adaa33d296faf instanceof BlockHitResult local15_16_mbb7adaa33d296faf
                  && local14_15_mbb7adaa33d296faf.getType() == HitResult.Type.BLOCK
                  && local15_16_mbb7adaa33d296faf.getBlockPos().equals(arg0_mbb7adaa33d296faf)) {
                  return local12_13_mbb7adaa33d296faf;
               }
            }
         }
      } catch (Throwable var16) {
      }

      return null;
   }

   private static double facing(Direction arg0_m19da37503ec1b1f7, Vec3 arg1_m19da37503ec1b1f7) {
      return arg0_m19da37503ec1b1f7.getStepX() * arg1_m19da37503ec1b1f7.x
         + arg0_m19da37503ec1b1f7.getStepY() * arg1_m19da37503ec1b1f7.y
         + arg0_m19da37503ec1b1f7.getStepZ() * arg1_m19da37503ec1b1f7.z;
   }

   @Override
   public void mine(int arg0_m238a3a2e6043a3a7, BlockOptionalMetaLookup arg1_m238a3a2e6043a3a7) {
      this.filter = arg1_m238a3a2e6043a3a7;
      if (this.filterFilter() == null) {
         this.filter = null;
      }

      this.desiredQuantity = arg0_m238a3a2e6043a3a7;
      this.knownOreLocations = new ArrayList<>();
      this.blacklist = new ArrayList<>();
      this.blacklistUntil = new HashMap<>();
      this.smoothAimBlock = null;
      this.smoothAimTicks = 0;
      this.breakTarget = null;
      this.breakSince = 0L;
      this.blacklistCount = new HashMap<>();
      this.branchPoint = null;
      this.branchPointRunaway = null;
      this.anticipatedDrops = new HashMap<>();
      if (arg1_m238a3a2e6043a3a7 != null) {
         this.rescan(new ArrayList<>(), new CalculationContext(this.baritone));
      }
   }

   public static List<BlockPos> searchWorld(
      CalculationContext arg0_md960c1ea7ffa71cf,
      BlockOptionalMetaLookup arg1_md960c1ea7ffa71cf,
      int arg2_md960c1ea7ffa71cf,
      List<BlockPos> arg3_md960c1ea7ffa71cf,
      List<BlockPos> arg4_md960c1ea7ffa71cf,
      List<BlockPos> arg5_md960c1ea7ffa71cf
   ) {
      return searchWorld(
         arg0_md960c1ea7ffa71cf,
         arg1_md960c1ea7ffa71cf,
         arg2_md960c1ea7ffa71cf,
         arg3_md960c1ea7ffa71cf,
         arg4_md960c1ea7ffa71cf,
         arg5_md960c1ea7ffa71cf,
         oresSnapshotOrNull()
      );
   }

   private static boolean xrayOwner() {
      try {
         return XrayBaritone.INSTANCE.get().isActiveForCurrentSession();
      } catch (Throwable local0_3_maa85cdfc2b350ed0) {
         return false;
      }
   }

   private boolean addNearby() {
      List<BlockPos> local1_1_m60ae828e68aa8c27 = this.droppedItemsScan();
      this.knownOreLocations.addAll(local1_1_m60ae828e68aa8c27);
      BlockPos local2_2_m60ae828e68aa8c27 = this.ctx.playerFeet();
      BlockStateInterface local3_3_m60ae828e68aa8c27 = new BlockStateInterface(this.ctx);
      BlockOptionalMetaLookup local4_4_m60ae828e68aa8c27 = this.filterFilter();
      if (local4_4_m60ae828e68aa8c27 == null) {
         return false;
      }

      int local5_6_m60ae828e68aa8c27 = 10;
      double local6_7_m60ae828e68aa8c27 = 20.0;

      for (int local8_8_m60ae828e68aa8c27 = local2_2_m60ae828e68aa8c27.getX() - local5_6_m60ae828e68aa8c27;
         local8_8_m60ae828e68aa8c27 <= local2_2_m60ae828e68aa8c27.getX() + local5_6_m60ae828e68aa8c27;
         local8_8_m60ae828e68aa8c27++
      ) {
         for (int local9_9_m60ae828e68aa8c27 = local2_2_m60ae828e68aa8c27.getY() - local5_6_m60ae828e68aa8c27;
            local9_9_m60ae828e68aa8c27 <= local2_2_m60ae828e68aa8c27.getY() + local5_6_m60ae828e68aa8c27;
            local9_9_m60ae828e68aa8c27++
         ) {
            for (int local10_10_m60ae828e68aa8c27 = local2_2_m60ae828e68aa8c27.getZ() - local5_6_m60ae828e68aa8c27;
               local10_10_m60ae828e68aa8c27 <= local2_2_m60ae828e68aa8c27.getZ() + local5_6_m60ae828e68aa8c27;
               local10_10_m60ae828e68aa8c27++
            ) {
               if (local4_4_m60ae828e68aa8c27.has(
                  local3_3_m60ae828e68aa8c27.get0(local8_8_m60ae828e68aa8c27, local9_9_m60ae828e68aa8c27, local10_10_m60ae828e68aa8c27)
               )) {
                  BlockPos local11_11_m60ae828e68aa8c27 = new BlockPos(local8_8_m60ae828e68aa8c27, local9_9_m60ae828e68aa8c27, local10_10_m60ae828e68aa8c27);
                  if ((!oresMode() || XrayBypass.getOreBoxes().containsKey(local11_11_m60ae828e68aa8c27))
                     && (
                        Baritone.settings().legitMineIncludeDiagonals.value
                              && this.knownOreLocations
                                 .stream()
                                 .anyMatch(arg1_m58ffb4dc2ec0f6e4 -> arg1_m58ffb4dc2ec0f6e4.distSqr(local11_11_m60ae828e68aa8c27) <= 2.0)
                           || RotationUtils.reachable(this.ctx, local11_11_m60ae828e68aa8c27, local6_7_m60ae828e68aa8c27).isPresent()
                     )) {
                     this.knownOreLocations.add(local11_11_m60ae828e68aa8c27);
                  }
               }
            }
         }
      }

      this.knownOreLocations = prune(
         new CalculationContext(this.baritone),
         this.knownOreLocations,
         local4_4_m60ae828e68aa8c27,
         Baritone.settings().mineMaxOreLocationsCount.value,
         this.blacklist,
         local1_1_m60ae828e68aa8c27
      );
      return true;
   }

   @Override
   public boolean isActive() {
      return this.filter != null;
   }

   private boolean smoothAimAndReady(Rotation arg0_m916591a8303fbd01, BlockPos arg1_m916591a8303fbd01) {
      if (this.smoothAimBlock == null || !this.smoothAimBlock.equals(arg1_m916591a8303fbd01)) {
         this.smoothAimBlock = arg1_m916591a8303fbd01;
         this.smoothAimTicks = 0;
      }

      this.smoothAimTicks++;
      Rotation local3_3_m916591a8303fbd01 = this.centerRotation(arg1_m916591a8303fbd01);
      if (local3_3_m916591a8303fbd01 != null) {
         arg0_m916591a8303fbd01 = local3_3_m916591a8303fbd01;
      }

      this.baritone.getLookBehavior().updateTarget(arg0_m916591a8303fbd01, true);
      return this.ctx.isLookingAt(arg1_m916591a8303fbd01);
   }

   private static List<BlockPos> oresSnapshotOrNull() {
      try {
         return oresMode() ? new ArrayList<>(XrayBypass.getOreBoxes().keySet()) : null;
      } catch (Throwable local0_4_m19958d2f8895d8f8) {
         return null;
      }
   }

   private void cleanExpiredBlacklist() {
      if (this.blacklistUntil != null && !this.blacklistUntil.isEmpty()) {
         long local1_3_me6eb2ec70b0ed0fa = System.currentTimeMillis();
         Iterator<Entry<BlockPos, Long>> local3_4_me6eb2ec70b0ed0fa = this.blacklistUntil.entrySet().iterator();

         while (local3_4_me6eb2ec70b0ed0fa.hasNext()) {
            Entry<BlockPos, Long> local4_5_me6eb2ec70b0ed0fa = local3_4_me6eb2ec70b0ed0fa.next();
            long local5_6_me6eb2ec70b0ed0fa = local4_5_me6eb2ec70b0ed0fa.getValue();
            if (local5_6_me6eb2ec70b0ed0fa != 0L && local1_3_me6eb2ec70b0ed0fa >= local5_6_me6eb2ec70b0ed0fa) {
               this.blacklist.remove(local4_5_me6eb2ec70b0ed0fa.getKey());
               local3_4_me6eb2ec70b0ed0fa.remove();
            }
         }
      }
   }

   public static List<BlockPos> searchWorld(
      CalculationContext arg0_m118cd5c79f8428f5,
      BlockOptionalMetaLookup arg1_m118cd5c79f8428f5,
      int arg2_m118cd5c79f8428f5,
      List<BlockPos> arg3_m118cd5c79f8428f5,
      List<BlockPos> arg4_m118cd5c79f8428f5,
      List<BlockPos> arg5_m118cd5c79f8428f5,
      List<BlockPos> arg6_m118cd5c79f8428f5
   ) {
      List<BlockPos> local7_1_m118cd5c79f8428f5 = new ArrayList<>();
      if (arg6_m118cd5c79f8428f5 == null && xrayOwner()) {
         arg6_m118cd5c79f8428f5 = new ArrayList<>(XrayBypass.getOreBoxes().keySet());
      }

      if (arg6_m118cd5c79f8428f5 != null) {
         local7_1_m118cd5c79f8428f5.addAll(arg6_m118cd5c79f8428f5);
         local7_1_m118cd5c79f8428f5 = local7_1_m118cd5c79f8428f5.stream()
            .filter(
               arg2_m027bf68ca0ed6278 -> arg1_m118cd5c79f8428f5.has(
                  arg0_m118cd5c79f8428f5.get(arg2_m027bf68ca0ed6278.getX(), arg2_m027bf68ca0ed6278.getY(), arg2_m027bf68ca0ed6278.getZ())
               )
            )
            .collect(Collectors.toList());
      } else {
         List<Block> local8_4_m118cd5c79f8428f5 = new ArrayList<>();

         for (BlockOptionalMeta local10_6_m118cd5c79f8428f5 : arg1_m118cd5c79f8428f5.blocks()) {
            Block local11_7_m118cd5c79f8428f5 = local10_6_m118cd5c79f8428f5.getBlock();
            if (CachedChunk.BLOCKS_TO_KEEP_TRACK_OF.contains(local11_7_m118cd5c79f8428f5)) {
               BetterBlockPos local12_8_m118cd5c79f8428f5 = arg0_m118cd5c79f8428f5.baritone.getPlayerContext().playerFeet();
               local7_1_m118cd5c79f8428f5.addAll(
                  arg0_m118cd5c79f8428f5.worldData
                     .getCachedWorld()
                     .getLocationsOf(
                        BlockUtils.blockToString(local11_7_m118cd5c79f8428f5),
                        Baritone.settings().maxCachedWorldScanCount.value,
                        local12_8_m118cd5c79f8428f5.x,
                        local12_8_m118cd5c79f8428f5.z,
                        2
                     )
               );
            } else {
               local8_4_m118cd5c79f8428f5.add(local11_7_m118cd5c79f8428f5);
            }
         }

         local7_1_m118cd5c79f8428f5 = prune(
            arg0_m118cd5c79f8428f5, local7_1_m118cd5c79f8428f5, arg1_m118cd5c79f8428f5, arg2_m118cd5c79f8428f5, arg4_m118cd5c79f8428f5, arg5_m118cd5c79f8428f5
         );
         if (!local8_4_m118cd5c79f8428f5.isEmpty()
            || Baritone.settings().extendCacheOnThreshold.value && local7_1_m118cd5c79f8428f5.size() < arg2_m118cd5c79f8428f5) {
            local7_1_m118cd5c79f8428f5.addAll(
               BaritoneAPI.getProvider()
                  .getWorldScanner()
                  .scanChunkRadius(arg0_m118cd5c79f8428f5.getBaritone().getPlayerContext(), arg1_m118cd5c79f8428f5, arg2_m118cd5c79f8428f5, 10, 32)
            );
         }
      }

      local7_1_m118cd5c79f8428f5.addAll(arg3_m118cd5c79f8428f5);
      return prune(
         arg0_m118cd5c79f8428f5, local7_1_m118cd5c79f8428f5, arg1_m118cd5c79f8428f5, arg2_m118cd5c79f8428f5, arg4_m118cd5c79f8428f5, arg5_m118cd5c79f8428f5
      );
   }

   private static boolean isMineBaritoneDrop(Item arg0_mb45deddb39a47a0e) {
      try {
         return MineBaritone.isConfiguredOreItem(arg0_mb45deddb39a47a0e);
      } catch (Exception local1_3_mb45deddb39a47a0e) {
         return false;
      }
   }

   private static double weightedDist(CalculationContext arg0_me5f49510de0c6487, BlockPos arg1_me5f49510de0c6487) {
      BlockPos local2_1_me5f49510de0c6487 = arg0_me5f49510de0c6487.getBaritone().getPlayerContext().player().blockPosition();
      double local3_2_me5f49510de0c6487 = arg1_me5f49510de0c6487.getX() - local2_1_me5f49510de0c6487.getX();
      double local5_3_me5f49510de0c6487 = arg1_me5f49510de0c6487.getY() - local2_1_me5f49510de0c6487.getY();
      double local7_4_me5f49510de0c6487 = arg1_me5f49510de0c6487.getZ() - local2_1_me5f49510de0c6487.getZ();
      return local3_2_me5f49510de0c6487 * local3_2_me5f49510de0c6487
         + local7_4_me5f49510de0c6487 * local7_4_me5f49510de0c6487
         + local5_3_me5f49510de0c6487 * local5_3_me5f49510de0c6487 * 9.0;
   }

   private BlockPos targetBeingPathedTo(List<BlockPos> arg0_m3bbf885947b171ca) {
      if (arg0_m3bbf885947b171ca.isEmpty()) {
         return null;
      }

      BlockPos local2_2_m3bbf885947b171ca = null;

      try {
         PathExecutor local3_3_m3bbf885947b171ca = this.baritone.getPathingBehavior().getCurrent();
         if (local3_3_m3bbf885947b171ca != null && local3_3_m3bbf885947b171ca.getPath() != null) {
            local2_2_m3bbf885947b171ca = local3_3_m3bbf885947b171ca.getPath().getDest();
         }
      } catch (Exception var4) {
      }

      if (local2_2_m3bbf885947b171ca != null) {
         BlockPos local3_7_m3bbf885947b171ca = local2_2_m3bbf885947b171ca;
         return arg0_m3bbf885947b171ca.stream().min(Comparator.comparingDouble(local3_7_m3bbf885947b171ca::distSqr)).orElse(null);
      }

      if (this.ctx.getSelectedBlock().isPresent() && arg0_m3bbf885947b171ca.contains(this.ctx.getSelectedBlock().get())) {
         return this.ctx.getSelectedBlock().get();
      }

      BlockPos local3_10_m3bbf885947b171ca = this.ctx.playerFeet();
      return arg0_m3bbf885947b171ca.stream().min(Comparator.comparingDouble(local3_10_m3bbf885947b171ca::distSqr)).orElse(null);
   }

   private static boolean oresMode() {
      try {
         return XrayBaritone.INSTANCE.get().isActiveForCurrentSession() && XrayBypass.INSTANCE.get().isEnabled();
      } catch (Exception local0_4_m9af9af599647e2dc) {
         return false;
      }
   }

   private static boolean inMineCube(BlockPos arg0_m1f3c71336be4aced) {
      return arg0_m1f3c71336be4aced.getX() >= -69
         && arg0_m1f3c71336be4aced.getX() <= -49
         && arg0_m1f3c71336be4aced.getY() >= 69
         && arg0_m1f3c71336be4aced.getY() <= 78
         && arg0_m1f3c71336be4aced.getZ() >= 24
         && arg0_m1f3c71336be4aced.getZ() <= 44;
   }

   @Override
   public void mineByName(int arg0_mdd384a6cd8530e45, String... arg1_mdd384a6cd8530e45) {
      this.mine(arg0_mdd384a6cd8530e45, new BlockOptionalMetaLookup(arg1_mdd384a6cd8530e45));
   }

   private void rescan(List<BlockPos> arg0_mea576d5feab075f3, CalculationContext arg1_mea576d5feab075f3) {
      this.rescan(arg0_mea576d5feab075f3, arg1_mea576d5feab075f3, oresSnapshotOrNull());
   }

   @Override
   public String displayName0() {
      return "Mine " + this.filter;
   }

   public static boolean plausibleToBreak(CalculationContext arg0_m5a3baf073d2eb6a1, BlockPos arg1_m5a3baf073d2eb6a1) {
      BlockState local2_1_m5a3baf073d2eb6a1 = arg0_m5a3baf073d2eb6a1.bsi.get0(arg1_m5a3baf073d2eb6a1);
      if (MovementHelper.getMiningDurationTicks(
            arg0_m5a3baf073d2eb6a1,
            arg1_m5a3baf073d2eb6a1.getX(),
            arg1_m5a3baf073d2eb6a1.getY(),
            arg1_m5a3baf073d2eb6a1.getZ(),
            local2_1_m5a3baf073d2eb6a1,
            true
         )
         >= 1000000.0) {
         return false;
      } else {
         return !mineBaritoneMode()
               && !arg0_m5a3baf073d2eb6a1.flyLavaMining
               && MovementHelper.avoidBreaking(
                  arg0_m5a3baf073d2eb6a1.bsi,
                  arg1_m5a3baf073d2eb6a1.getX(),
                  arg1_m5a3baf073d2eb6a1.getY(),
                  arg1_m5a3baf073d2eb6a1.getZ(),
                  local2_1_m5a3baf073d2eb6a1
               )
            ? false
            : arg0_m5a3baf073d2eb6a1.bsi.get0(arg1_m5a3baf073d2eb6a1.above()).getBlock() != Blocks.BEDROCK
               || arg0_m5a3baf073d2eb6a1.bsi.get0(arg1_m5a3baf073d2eb6a1.below()).getBlock() != Blocks.BEDROCK;
      }
   }

   private void addToBlacklist(BlockPos arg0_mb6aa089637344917) {
      int local2_1_mb6aa089637344917 = this.blacklistCount.getOrDefault(arg0_mb6aa089637344917, 0) + 1;
      this.blacklistCount.put(arg0_mb6aa089637344917, local2_1_mb6aa089637344917);
      if (!this.blacklist.contains(arg0_mb6aa089637344917)) {
         this.blacklist.add(arg0_mb6aa089637344917);
      }

      if (local2_1_mb6aa089637344917 >= 2) {
         this.blacklistUntil.put(arg0_mb6aa089637344917, 0L);
         XrayBypass.suppressMinedOre(arg0_mb6aa089637344917);
      } else {
         this.blacklistUntil.put(arg0_mb6aa089637344917, System.currentTimeMillis() + 5000L);
      }
   }

   private BlockOptionalMetaLookup filterFilter() {
      if (this.filter == null) {
         return null;
      }

      if (!this.baritone.isAllowBreak()) {
         BlockOptionalMetaLookup local1_2_m4c2c9769c1159bc8 = new BlockOptionalMetaLookup(
            this.filter
               .blocks()
               .stream()
               .filter(arg0_me7391eaa781e822c -> Baritone.settings().allowBreakAnyway.value.contains(arg0_me7391eaa781e822c.getBlock()))
               .toArray(BlockOptionalMeta[]::new)
         );
         if (local1_2_m4c2c9769c1159bc8.blocks().isEmpty()) {
            this.logDirect("Unable to mine when allowBreak is false and target block is not in allowBreakAnyway!");
            return null;
         } else {
            return local1_2_m4c2c9769c1159bc8;
         }
      } else {
         return this.filter;
      }
   }

   private static boolean mineBaritoneMode() {
      try {
         return BritvaClient.getInstance().getModules().get(MineBaritone.class).isActiveForCurrentSession();
      } catch (Exception local0_3_m57df043a7024f8c7) {
         return false;
      }
   }

   public MineProcess(Baritone arg0_mb3e485d8b1aa9736) {
      super(arg0_mb3e485d8b1aa9736);
   }

   private Goal coalesce(BlockPos arg0_mb56b0087ddc073d8, List<BlockPos> arg1_mb56b0087ddc073d8, CalculationContext arg2_mb56b0087ddc073d8) {
      if (this.baritone.isCreativeFlyMode()) {
         return new GoalBlock(arg0_mb56b0087ddc073d8.above());
      } else {
         boolean local4_4_mb56b0087ddc073d8 = !(this.baritone.bsi.get0(arg0_mb56b0087ddc073d8.above()).getBlock() instanceof FallingBlock);
         if (!Baritone.settings().forceInternalMining.value) {
            return local4_4_mb56b0087ddc073d8 ? new MineProcess.GoalThreeBlocks(arg0_mb56b0087ddc073d8) : new GoalTwoBlocks(arg0_mb56b0087ddc073d8);
         } else {
            boolean local5_7_mb56b0087ddc073d8 = this.internalMiningGoal(arg0_mb56b0087ddc073d8.above(), arg2_mb56b0087ddc073d8, arg1_mb56b0087ddc073d8);
            boolean local6_8_mb56b0087ddc073d8 = this.internalMiningGoal(arg0_mb56b0087ddc073d8.below(), arg2_mb56b0087ddc073d8, arg1_mb56b0087ddc073d8);
            boolean local7_9_mb56b0087ddc073d8 = this.internalMiningGoal(arg0_mb56b0087ddc073d8.below(2), arg2_mb56b0087ddc073d8, arg1_mb56b0087ddc073d8);
            if (local5_7_mb56b0087ddc073d8 == local6_8_mb56b0087ddc073d8) {
               return local7_9_mb56b0087ddc073d8 && local4_4_mb56b0087ddc073d8
                  ? new MineProcess.GoalThreeBlocks(arg0_mb56b0087ddc073d8)
                  : new GoalTwoBlocks(arg0_mb56b0087ddc073d8);
            } else if (local5_7_mb56b0087ddc073d8) {
               return new GoalBlock(arg0_mb56b0087ddc073d8);
            } else {
               return local7_9_mb56b0087ddc073d8 && local4_4_mb56b0087ddc073d8
                  ? new GoalTwoBlocks(arg0_mb56b0087ddc073d8.below())
                  : new GoalBlock(arg0_mb56b0087ddc073d8.below());
            }
         }
      }
   }

   private static List<BlockPos> prune(
      CalculationContext arg0_m46bf8bce382fac6e,
      List<BlockPos> arg1_m46bf8bce382fac6e,
      BlockOptionalMetaLookup arg2_m46bf8bce382fac6e,
      int arg3_m46bf8bce382fac6e,
      List<BlockPos> arg4_m46bf8bce382fac6e,
      List<BlockPos> arg5_m46bf8bce382fac6e
   ) {
      arg5_m46bf8bce382fac6e.removeIf(
         arg3_m161cb5e6cccb1aca -> {
            for (BlockPos local5_2_m161cb5e6cccb1aca : arg1_m46bf8bce382fac6e) {
               if (local5_2_m161cb5e6cccb1aca.distSqr(arg3_m161cb5e6cccb1aca) <= 9.0
                  && arg2_m46bf8bce382fac6e.has(
                     arg0_m46bf8bce382fac6e.get(local5_2_m161cb5e6cccb1aca.getX(), local5_2_m161cb5e6cccb1aca.getY(), local5_2_m161cb5e6cccb1aca.getZ())
                  )
                  && plausibleToBreak(arg0_m46bf8bce382fac6e, local5_2_m161cb5e6cccb1aca)) {
                  return true;
               }
            }

            return false;
         }
      );
      List<BlockPos> local6_1_m46bf8bce382fac6e = arg1_m46bf8bce382fac6e.stream()
         .distinct()
         .filter(
            arg3_mdc72f6f3e9222a59 -> !arg0_m46bf8bce382fac6e.bsi.worldContainsLoadedChunk(arg3_mdc72f6f3e9222a59.getX(), arg3_mdc72f6f3e9222a59.getZ())
               || arg2_m46bf8bce382fac6e.has(
                  arg0_m46bf8bce382fac6e.get(arg3_mdc72f6f3e9222a59.getX(), arg3_mdc72f6f3e9222a59.getY(), arg3_mdc72f6f3e9222a59.getZ())
               )
               || arg5_m46bf8bce382fac6e.contains(arg3_mdc72f6f3e9222a59)
         )
         .filter(arg1_m095cb6c83f1702e1 -> plausibleToBreak(arg0_m46bf8bce382fac6e, arg1_m095cb6c83f1702e1))
         .filter(arg0_m9856e4d893c68b55 -> !MineBaritone.isOutsideRestrictedMineBounds(arg0_m9856e4d893c68b55.getX(), arg0_m9856e4d893c68b55.getY(), arg0_m9856e4d893c68b55.getZ()))
         .filter(arg1_m2c8edc99abc423e2 -> Baritone.settings().allowOnlyExposedOres.value ? isNextToAir(arg0_m46bf8bce382fac6e, arg1_m2c8edc99abc423e2) : true)
         .filter(
            arg1_ma73b6d4a2e197645 -> arg1_ma73b6d4a2e197645.getY()
               >= Baritone.settings().minYLevelWhileMining.value + arg0_m46bf8bce382fac6e.world.dimensionType().minY()
         )
         .filter(arg0_mb084e6940b79c75b -> arg0_mb084e6940b79c75b.getY() <= Baritone.settings().maxYLevelWhileMining.value)
         .filter(arg1_mcc66c3983638e0eb -> !arg4_m46bf8bce382fac6e.contains(arg1_mcc66c3983638e0eb))
         .filter(arg1_mf58aeeaa7237f8aa -> !mineBaritoneMode() || inMineCube(arg1_mf58aeeaa7237f8aa) || arg5_m46bf8bce382fac6e.contains(arg1_mf58aeeaa7237f8aa))
         .sorted(Comparator.comparingDouble(arg1_mfd3bd1d55afc6697 -> weightedDist(arg0_m46bf8bce382fac6e, arg1_mfd3bd1d55afc6697)))
         .collect(Collectors.toList());
      return local6_1_m46bf8bce382fac6e.size() > arg3_m46bf8bce382fac6e
         ? local6_1_m46bf8bce382fac6e.subList(0, arg3_m46bf8bce382fac6e)
         : local6_1_m46bf8bce382fac6e;
   }

   private BlockPos softObstacleTowards(BlockPos arg0_m7396f69e48aa9018) {
      return MovementHelper.softObstacleTowards(this.ctx, arg0_m7396f69e48aa9018);
   }

   private Vec3 faceAim(Vec3 arg0_m0f02f99a18a10252, Direction arg1_m0f02f99a18a10252, BlockPos arg2_m0f02f99a18a10252) {
      if (!arg2_m0f02f99a18a10252.equals(this.aimJitterFor)) {
         this.aimJitterFor = arg2_m0f02f99a18a10252.immutable();
         this.aimJitterA = (this.aimJitterRng.nextFloat() - 0.5F) * 2.0F;
         this.aimJitterB = (this.aimJitterRng.nextFloat() - 0.5F) * 2.0F;
         this.aimJitterDepth = 0.42F + this.aimJitterRng.nextFloat() * 0.06F;
      }

      double local4_2_m0f02f99a18a10252 = Math.min(0.475F, BlockBreakHelper.safeAimRadius(this.ctx, arg2_m0f02f99a18a10252, arg1_m0f02f99a18a10252));
      double local6_3_m0f02f99a18a10252 = this.aimJitterA * local4_2_m0f02f99a18a10252;
      double local8_4_m0f02f99a18a10252 = this.aimJitterB * local4_2_m0f02f99a18a10252;
      Direction.Axis local10_5_m0f02f99a18a10252 = arg1_m0f02f99a18a10252.getAxis();
      double local11_8_m0f02f99a18a10252 = local10_5_m0f02f99a18a10252 == Direction.Axis.X
         ? arg1_m0f02f99a18a10252.getStepX() * this.aimJitterDepth
         : local6_3_m0f02f99a18a10252;
      double local13_12_m0f02f99a18a10252 = local10_5_m0f02f99a18a10252 == Direction.Axis.Y
         ? arg1_m0f02f99a18a10252.getStepY() * this.aimJitterDepth
         : (local10_5_m0f02f99a18a10252 == Direction.Axis.X ? local6_3_m0f02f99a18a10252 : local8_4_m0f02f99a18a10252);
      double local15_15_m0f02f99a18a10252 = local10_5_m0f02f99a18a10252 == Direction.Axis.Z
         ? arg1_m0f02f99a18a10252.getStepZ() * this.aimJitterDepth
         : local8_4_m0f02f99a18a10252;
      if (local10_5_m0f02f99a18a10252 == Direction.Axis.Y) {
         local11_8_m0f02f99a18a10252 = local6_3_m0f02f99a18a10252;
         local15_15_m0f02f99a18a10252 = local8_4_m0f02f99a18a10252;
      }

      return arg0_m0f02f99a18a10252.add(local11_8_m0f02f99a18a10252, local13_12_m0f02f99a18a10252, local15_15_m0f02f99a18a10252);
   }

   private void updateLoucaSystem() {
      Map<BlockPos, Long> local1_1_m2d353907f4a2e79d = new HashMap<>(this.anticipatedDrops);
      this.ctx.getSelectedBlock().ifPresent(arg1_m148a5d4eae241547 -> {
         if (this.knownOreLocations.contains(arg1_m148a5d4eae241547)) {
            local1_1_m2d353907f4a2e79d.put(arg1_m148a5d4eae241547, System.currentTimeMillis() + Baritone.settings().mineDropLoiterDurationMSThanksLouca.value);
         }
      });

      for (BlockPos local3_3_m2d353907f4a2e79d : this.anticipatedDrops.keySet()) {
         if (local1_1_m2d353907f4a2e79d.get(local3_3_m2d353907f4a2e79d) < System.currentTimeMillis()) {
            local1_1_m2d353907f4a2e79d.remove(local3_3_m2d353907f4a2e79d);
         }
      }

      this.anticipatedDrops = local1_1_m2d353907f4a2e79d;
   }

   private BlockPos pickBlockToUnstuck(List<BlockPos> arg0_mea3f79eaa1f82129) {
      BlockPos local2_1_mea3f79eaa1f82129 = this.ctx.playerFeet();
      BlockPos local3_2_mea3f79eaa1f82129 = arg0_mea3f79eaa1f82129.stream()
         .filter(arg1_m0388641f4b62d15f -> local2_1_mea3f79eaa1f82129.distSqr(arg1_m0388641f4b62d15f) <= 36.0)
         .filter(
            arg0_mc3668260da78a598 -> !MovementHelper.avoidBreaking(
               this.baritone.bsi,
               arg0_mc3668260da78a598.getX(),
               arg0_mc3668260da78a598.getY(),
               arg0_mc3668260da78a598.getZ(),
               this.baritone.bsi.get0(arg0_mc3668260da78a598)
            )
         )
         .filter(arg0_m8d4bafe68a83d7c9 -> RotationUtils.reachable(this.ctx, arg0_m8d4bafe68a83d7c9).isPresent())
         .min(Comparator.comparingDouble(local2_1_mea3f79eaa1f82129::distSqr))
         .orElse(null);
      if (local3_2_mea3f79eaa1f82129 != null) {
         return local3_2_mea3f79eaa1f82129;
      }

      BlockPos local4_4_mea3f79eaa1f82129 = arg0_mea3f79eaa1f82129.stream().min(Comparator.comparingDouble(local2_1_mea3f79eaa1f82129::distSqr)).orElse(null);
      if (local4_4_mea3f79eaa1f82129 == null) {
         return null;
      }

      double local5_6_mea3f79eaa1f82129 = local4_4_mea3f79eaa1f82129.getX() - local2_1_mea3f79eaa1f82129.getX();
      double local7_7_mea3f79eaa1f82129 = local4_4_mea3f79eaa1f82129.getY() - local2_1_mea3f79eaa1f82129.getY();
      double local9_8_mea3f79eaa1f82129 = local4_4_mea3f79eaa1f82129.getZ() - local2_1_mea3f79eaa1f82129.getZ();
      double local11_9_mea3f79eaa1f82129 = Math.sqrt(
         local5_6_mea3f79eaa1f82129 * local5_6_mea3f79eaa1f82129
            + local7_7_mea3f79eaa1f82129 * local7_7_mea3f79eaa1f82129
            + local9_8_mea3f79eaa1f82129 * local9_8_mea3f79eaa1f82129
      );
      if (local11_9_mea3f79eaa1f82129 < 0.001) {
         return null;
      }

      local5_6_mea3f79eaa1f82129 /= local11_9_mea3f79eaa1f82129;
      local7_7_mea3f79eaa1f82129 /= local11_9_mea3f79eaa1f82129;
      local9_8_mea3f79eaa1f82129 /= local11_9_mea3f79eaa1f82129;
      BlockPos local13_11_mea3f79eaa1f82129 = null;
      double local14_12_mea3f79eaa1f82129 = Double.MAX_VALUE;

      for (double local16_13_mea3f79eaa1f82129 = 1.0; local16_13_mea3f79eaa1f82129 <= 5.0; local16_13_mea3f79eaa1f82129++) {
         int local18_14_mea3f79eaa1f82129 = local2_1_mea3f79eaa1f82129.getX() + (int)Math.round(local5_6_mea3f79eaa1f82129 * local16_13_mea3f79eaa1f82129);
         int local19_15_mea3f79eaa1f82129 = local2_1_mea3f79eaa1f82129.getY() + (int)Math.round(local7_7_mea3f79eaa1f82129 * local16_13_mea3f79eaa1f82129);
         int local20_16_mea3f79eaa1f82129 = local2_1_mea3f79eaa1f82129.getZ() + (int)Math.round(local9_8_mea3f79eaa1f82129 * local16_13_mea3f79eaa1f82129);

         for (BlockPos local24_18_mea3f79eaa1f82129 : new BlockPos[]{
            new BlockPos(local18_14_mea3f79eaa1f82129, local19_15_mea3f79eaa1f82129, local20_16_mea3f79eaa1f82129),
            new BlockPos(local18_14_mea3f79eaa1f82129, local19_15_mea3f79eaa1f82129 + 1, local20_16_mea3f79eaa1f82129)
         }) {
            BlockState local25_19_mea3f79eaa1f82129 = this.baritone.bsi.get0(local24_18_mea3f79eaa1f82129);
            if (!(local25_19_mea3f79eaa1f82129.getBlock() instanceof AirBlock)
               && local25_19_mea3f79eaa1f82129.getBlock() != Blocks.LAVA
               && !MovementHelper.avoidBreaking(
                  this.baritone.bsi,
                  local24_18_mea3f79eaa1f82129.getX(),
                  local24_18_mea3f79eaa1f82129.getY(),
                  local24_18_mea3f79eaa1f82129.getZ(),
                  local25_19_mea3f79eaa1f82129
               )
               && !RotationUtils.reachable(this.ctx, local24_18_mea3f79eaa1f82129).isEmpty()) {
               double local26_23_mea3f79eaa1f82129 = local2_1_mea3f79eaa1f82129.distSqr(local24_18_mea3f79eaa1f82129);
               if (local26_23_mea3f79eaa1f82129 < local14_12_mea3f79eaa1f82129) {
                  local14_12_mea3f79eaa1f82129 = local26_23_mea3f79eaa1f82129;
                  local13_11_mea3f79eaa1f82129 = local24_18_mea3f79eaa1f82129;
               }
            }
         }

         if (local13_11_mea3f79eaa1f82129 != null) {
            break;
         }
      }

      return local13_11_mea3f79eaa1f82129;
   }

   private boolean externalPause() {
      try {
         return XrayBaritone.INSTANCE.get().shouldBlockMovementInput();
      } catch (Exception local1_3_m92de2751c0b32fe6) {
         return false;
      }
   }

   private PathingCommand updateGoal() {
      BlockOptionalMetaLookup local1_1_mf69f5536c9f6cbe8 = this.filterFilter();
      if (local1_1_mf69f5536c9f6cbe8 == null) {
         return null;
      }

      boolean local2_3_mf69f5536c9f6cbe8 = Baritone.settings().legitMine.value;
      List<BlockPos> local3_4_mf69f5536c9f6cbe8 = this.knownOreLocations;
      if (!local3_4_mf69f5536c9f6cbe8.isEmpty()) {
         CalculationContext local4_5_mf69f5536c9f6cbe8 = new CalculationContext(this.baritone);
         List<BlockPos> local5_6_mf69f5536c9f6cbe8 = prune(
            local4_5_mf69f5536c9f6cbe8,
            new ArrayList<>(local3_4_mf69f5536c9f6cbe8),
            local1_1_mf69f5536c9f6cbe8,
            Baritone.settings().mineMaxOreLocationsCount.value,
            this.blacklist,
            this.droppedItemsScan()
         );
         List<BlockPos> local6_7_mf69f5536c9f6cbe8 = local5_6_mf69f5536c9f6cbe8;
         if (this.baritone.isCreativeFlyMode() && local5_6_mf69f5536c9f6cbe8.size() > 1) {
            BlockPos local7_8_mf69f5536c9f6cbe8 = this.ctx.playerFeet();
            BlockPos local8_9_mf69f5536c9f6cbe8 = local5_6_mf69f5536c9f6cbe8.stream()
               .min(Comparator.comparingDouble(local7_8_mf69f5536c9f6cbe8::distSqr))
               .orElse(null);
            if (local8_9_mf69f5536c9f6cbe8 != null) {
               local6_7_mf69f5536c9f6cbe8 = Collections.singletonList(local8_9_mf69f5536c9f6cbe8);
            }
         }

         Goal local7_11_mf69f5536c9f6cbe8 = new GoalComposite(
            local6_7_mf69f5536c9f6cbe8.stream()
               .map(arg2_m52a99438d49087d2 -> this.coalesce(arg2_m52a99438d49087d2, local5_6_mf69f5536c9f6cbe8, local4_5_mf69f5536c9f6cbe8))
               .toArray(Goal[]::new)
         );
         this.knownOreLocations = local5_6_mf69f5536c9f6cbe8;
         return new PathingCommand(
            local7_11_mf69f5536c9f6cbe8,
            local2_3_mf69f5536c9f6cbe8 ? PathingCommandType.FORCE_REVALIDATE_GOAL_AND_PATH : PathingCommandType.REVALIDATE_GOAL_AND_PATH
         );
      } else {
         if (!local2_3_mf69f5536c9f6cbe8 && !Baritone.settings().exploreForBlocks.value) {
            return null;
         }

         int local4_17_mf69f5536c9f6cbe8 = Baritone.settings().legitMineYLevel.value;
         if (this.branchPoint == null) {
            this.branchPoint = this.ctx.playerFeet();
         }

         if (this.branchPointRunaway == null) {
            this.branchPointRunaway = new GoalRunAway(1.0, local4_17_mf69f5536c9f6cbe8, this.branchPoint) {
               @Override
               public boolean isInGoal(int arg0_m7f97156eff301b7c, int arg1_m7f97156eff301b7c, int arg2_m7f97156eff301b7c) {
                  return false;
               }

               @Override
               public double heuristic() {
                  return Double.NEGATIVE_INFINITY;
               }
            };
         }

         return new PathingCommand(this.branchPointRunaway, PathingCommandType.REVALIDATE_GOAL_AND_PATH);
      }
   }

   private static class GoalThreeBlocks extends GoalTwoBlocks {
      @Override
      public double heuristic(int arg0_m024ac8fb2d7ed9b4, int arg1_m024ac8fb2d7ed9b4, int arg2_m024ac8fb2d7ed9b4) {
         int local4_1_m024ac8fb2d7ed9b4 = arg0_m024ac8fb2d7ed9b4 - this.x;
         int local5_2_m024ac8fb2d7ed9b4 = arg1_m024ac8fb2d7ed9b4 - this.y;
         int local6_3_m024ac8fb2d7ed9b4 = arg2_m024ac8fb2d7ed9b4 - this.z;
         return GoalBlock.calculate(
            local4_1_m024ac8fb2d7ed9b4,
            local5_2_m024ac8fb2d7ed9b4 < -1 ? local5_2_m024ac8fb2d7ed9b4 + 2 : (local5_2_m024ac8fb2d7ed9b4 == -1 ? 0 : local5_2_m024ac8fb2d7ed9b4),
            local6_3_m024ac8fb2d7ed9b4
         );
      }

      @Override
      public String toString() {
         return String.format(
            "GoalThreeBlocks{x=%s,y=%s,z=%s}", SettingsUtil.maybeCensor(this.x), SettingsUtil.maybeCensor(this.y), SettingsUtil.maybeCensor(this.z)
         );
      }

      @Override
      public boolean equals(Object arg0_ma74e4919507f15f1) {
         return super.equals(arg0_ma74e4919507f15f1);
      }

      @Override
      public boolean isInGoal(int arg0_m5b138d86aa143f10, int arg1_m5b138d86aa143f10, int arg2_m5b138d86aa143f10) {
         return arg0_m5b138d86aa143f10 == this.x
            && (arg1_m5b138d86aa143f10 == this.y || arg1_m5b138d86aa143f10 == this.y - 1 || arg1_m5b138d86aa143f10 == this.y - 2)
            && arg2_m5b138d86aa143f10 == this.z;
      }

      @Override
      public int hashCode() {
         return super.hashCode() * 393857768;
      }

      public GoalThreeBlocks(BlockPos arg0_m6cf0006745d4b4fd) {
         super(arg0_m6cf0006745d4b4fd);
      }
   }
}
