package baritone.process;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.event.events.BlockChangeEvent;
import baritone.api.event.events.ChunkEvent;
import baritone.api.event.events.PacketEvent;
import baritone.api.event.events.RenderEvent;
import baritone.api.event.events.TickEvent;
import baritone.api.event.events.WorldEvent;
import baritone.api.event.events.type.EventState;
import baritone.api.event.listener.AbstractGameEventListener;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.pathing.goals.GoalYLevel;
import baritone.api.pathing.movement.IMovement;
import baritone.api.pathing.path.IPathExecutor;
import baritone.api.process.IBaritoneProcess;
import baritone.api.process.IElytraProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.movements.MovementFall;
import baritone.process.elytra.ElytraBehavior;
import baritone.process.elytra.NetherPathfinderContext;
import baritone.process.elytra.NullElytraProcess;
import baritone.utils.BaritoneProcessHelper;
import baritone.utils.PathingCommandContext;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Comparator;
import java.util.HashSet;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ElytraProcess extends BaritoneProcessHelper implements IElytraProcess, IBaritoneProcess, AbstractGameEventListener {
   public ElytraProcess.State state;
   private boolean goingToLandingSpot;
   private BetterBlockPos landingSpot;
   private boolean reachedGoal;
   private Goal goal;
   private ElytraBehavior behavior;
   private boolean predictingTerrain;
   private static final String AUTO_JUMP_FAILURE_MSG = "Failed to compute a walking path to a spot to jump off from. Consider starting from a higher location, near an overhang. Or, you can disable elytraAutoJump and just manually begin gliding.";
   private static final int LANDING_COLUMN_HEIGHT = 15;
   private Set<BetterBlockPos> badLandingSpots = new HashSet<>();

   @Override
   public void repackChunks() {
      if (this.behavior != null) {
         this.behavior.repackChunks();
      }
   }

   private boolean isColumnAir(BlockPos arg0_mff27780dca40e184, int arg1_mff27780dca40e184) {
      BlockPos.MutableBlockPos local3_1_mff27780dca40e184 = new BlockPos.MutableBlockPos(
         arg0_mff27780dca40e184.getX(), arg0_mff27780dca40e184.getY(), arg0_mff27780dca40e184.getZ()
      );
      int local4_2_mff27780dca40e184 = local3_1_mff27780dca40e184.getY() + arg1_mff27780dca40e184;

      for (int local5_3_mff27780dca40e184 = local3_1_mff27780dca40e184.getY() + 1;
         local5_3_mff27780dca40e184 <= local4_2_mff27780dca40e184;
         local5_3_mff27780dca40e184++
      ) {
         local3_1_mff27780dca40e184.set(local3_1_mff27780dca40e184.getX(), local5_3_mff27780dca40e184, local3_1_mff27780dca40e184.getZ());
         if (!(this.ctx.world().getBlockState(local3_1_mff27780dca40e184).getBlock() instanceof AirBlock)) {
            return false;
         }
      }

      return true;
   }

   public static IElytraProcess create(Baritone arg0_m3fc594fa7b9218f1) {
      return NetherPathfinderContext.isSupported() ? new ElytraProcess(arg0_m3fc594fa7b9218f1) : new NullElytraProcess(arg0_m3fc594fa7b9218f1);
   }

   @Override
   public void pathTo(BlockPos arg0_mf09a6060bee6f3bd) {
      this.pathTo0(arg0_mf09a6060bee6f3bd, false);
   }

   private boolean hasAirBubble(BlockPos arg0_mc3e01fc964452778) {
      int local2_1_mc3e01fc964452778 = 4;
      BlockPos.MutableBlockPos local3_2_mc3e01fc964452778 = new BlockPos.MutableBlockPos();

      for (int local4_3_mc3e01fc964452778 = -4; local4_3_mc3e01fc964452778 <= 4; local4_3_mc3e01fc964452778++) {
         for (int local5_4_mc3e01fc964452778 = -4; local5_4_mc3e01fc964452778 <= 4; local5_4_mc3e01fc964452778++) {
            for (int local6_5_mc3e01fc964452778 = -4; local6_5_mc3e01fc964452778 <= 4; local6_5_mc3e01fc964452778++) {
               local3_2_mc3e01fc964452778.set(
                  arg0_mc3e01fc964452778.getX() + local4_3_mc3e01fc964452778,
                  arg0_mc3e01fc964452778.getY() + local5_4_mc3e01fc964452778,
                  arg0_mc3e01fc964452778.getZ() + local6_5_mc3e01fc964452778
               );
               if (!(this.ctx.world().getBlockState(local3_2_mc3e01fc964452778).getBlock() instanceof AirBlock)) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   private boolean isSafeBlock(BlockPos arg0_mfb43430a9bd75812) {
      return this.isSafeBlock(this.ctx.world().getBlockState(arg0_mfb43430a9bd75812).getBlock());
   }

   private boolean shouldLandForSafety() {
      ItemStack local1_1_m040089943bdf63a7 = this.ctx.player().getItemBySlot(EquipmentSlot.CHEST);
      if (local1_1_m040089943bdf63a7.getItem() == Items.ELYTRA
         && local1_1_m040089943bdf63a7.getMaxDamage() - local1_1_m040089943bdf63a7.getDamageValue() >= Baritone.settings().elytraMinimumDurability.value) {
         NonNullList<ItemStack> local2_4_m040089943bdf63a7 = this.ctx.player().getInventory().items;
         int local3_5_m040089943bdf63a7 = 0;

         for (int local4_6_m040089943bdf63a7 = 0; local4_6_m040089943bdf63a7 < 36; local4_6_m040089943bdf63a7++) {
            if (ElytraBehavior.isFireworks(local2_4_m040089943bdf63a7.get(local4_6_m040089943bdf63a7))) {
               local3_5_m040089943bdf63a7 += local2_4_m040089943bdf63a7.get(local4_6_m040089943bdf63a7).getCount();
            }
         }

         return local3_5_m040089943bdf63a7 <= Baritone.settings().elytraMinFireworksBeforeLanding.value;
      } else {
         return true;
      }
   }

   @Override
   public BlockPos currentDestination() {
      return this.behavior != null ? this.behavior.destination : null;
   }

   private BetterBlockPos checkLandingSpot(BlockPos arg0_m4b7b9af8ab876184, LongOpenHashSet arg1_m4b7b9af8ab876184) {
      BlockPos.MutableBlockPos local3_1_m4b7b9af8ab876184 = new BlockPos.MutableBlockPos(
         arg0_m4b7b9af8ab876184.getX(), arg0_m4b7b9af8ab876184.getY(), arg0_m4b7b9af8ab876184.getZ()
      );

      while (local3_1_m4b7b9af8ab876184.getY() >= 0) {
         if (arg1_m4b7b9af8ab876184.contains(local3_1_m4b7b9af8ab876184.asLong())) {
            return null;
         }

         arg1_m4b7b9af8ab876184.add(local3_1_m4b7b9af8ab876184.asLong());
         Block local4_3_m4b7b9af8ab876184 = this.ctx.world().getBlockState(local3_1_m4b7b9af8ab876184).getBlock();
         if (this.isSafeBlock(local4_3_m4b7b9af8ab876184)) {
            if (!this.isAtEdge(local3_1_m4b7b9af8ab876184)) {
               return new BetterBlockPos(local3_1_m4b7b9af8ab876184);
            }

            return null;
         }

         if (local4_3_m4b7b9af8ab876184 != Blocks.AIR) {
            return null;
         }

         local3_1_m4b7b9af8ab876184.set(local3_1_m4b7b9af8ab876184.getX(), local3_1_m4b7b9af8ab876184.getY() - 1, local3_1_m4b7b9af8ab876184.getZ());
      }

      return null;
   }

   @Override
   public double priority() {
      return 0.0;
   }

   private void pathTo0(BlockPos arg0_mf256274b4cbb5afd, boolean arg1_mf256274b4cbb5afd) {
      if (this.ctx.player() != null && this.ctx.player().level().dimension() == Level.NETHER) {
         this.onLostControl();
         this.predictingTerrain = Baritone.settings().elytraPredictTerrain.value;
         this.behavior = new ElytraBehavior(this.baritone, this, arg0_mf256274b4cbb5afd, arg1_mf256274b4cbb5afd);
         if (this.ctx.world() != null) {
            this.behavior.repackChunks();
         }

         this.behavior.pathTo();
      }
   }

   @Override
   public boolean isSafeToCancel() {
      return !this.isActive() || this.state != ElytraProcess.State.FLYING && this.state != ElytraProcess.State.START_FLYING;
   }

   private boolean isAtEdge(BlockPos arg0_m3a72c575db98684f) {
      return !this.isSafeBlock(arg0_m3a72c575db98684f.north())
         || !this.isSafeBlock(arg0_m3a72c575db98684f.south())
         || !this.isSafeBlock(arg0_m3a72c575db98684f.east())
         || !this.isSafeBlock(arg0_m3a72c575db98684f.west())
         || !this.isSafeBlock(arg0_m3a72c575db98684f.north().west())
         || !this.isSafeBlock(arg0_m3a72c575db98684f.north().east())
         || !this.isSafeBlock(arg0_m3a72c575db98684f.south().west())
         || !this.isSafeBlock(arg0_m3a72c575db98684f.south().east());
   }

   private ElytraProcess(Baritone arg0_me98d9d4b5a3020e6) {
      super(arg0_me98d9d4b5a3020e6);
      arg0_me98d9d4b5a3020e6.getGameEventHandler().registerEventListener(this);
   }

   private BetterBlockPos findSafeLandingSpot(BetterBlockPos arg0_me2ba40f55c0acf21) {
      Queue<BetterBlockPos> local2_1_me2ba40f55c0acf21 = new PriorityQueue<>(
         Comparator.<BetterBlockPos>comparingInt(
               arg1_mde4435417cf464ca -> (arg1_mde4435417cf464ca.x - arg0_me2ba40f55c0acf21.x) * (arg1_mde4435417cf464ca.x - arg0_me2ba40f55c0acf21.x)
                  + (arg1_mde4435417cf464ca.z - arg0_me2ba40f55c0acf21.z) * (arg1_mde4435417cf464ca.z - arg0_me2ba40f55c0acf21.z)
            )
            .thenComparingInt(arg0_m6509c75797222738 -> -arg0_m6509c75797222738.y)
      );
      Set<BetterBlockPos> local3_2_me2ba40f55c0acf21 = new HashSet<>();
      LongOpenHashSet local4_3_me2ba40f55c0acf21 = new LongOpenHashSet();
      local2_1_me2ba40f55c0acf21.add(arg0_me2ba40f55c0acf21);

      while (!local2_1_me2ba40f55c0acf21.isEmpty()) {
         BetterBlockPos local5_5_me2ba40f55c0acf21 = local2_1_me2ba40f55c0acf21.poll();
         if (this.ctx.world().isLoaded(local5_5_me2ba40f55c0acf21)
            && isInBounds(local5_5_me2ba40f55c0acf21)
            && this.ctx.world().getBlockState(local5_5_me2ba40f55c0acf21).getBlock() == Blocks.AIR) {
            BetterBlockPos local6_6_me2ba40f55c0acf21 = this.checkLandingSpot(local5_5_me2ba40f55c0acf21, local4_3_me2ba40f55c0acf21);
            if (local6_6_me2ba40f55c0acf21 != null
               && this.isColumnAir(local6_6_me2ba40f55c0acf21, 15)
               && this.hasAirBubble(local6_6_me2ba40f55c0acf21.above(15))
               && !this.badLandingSpots.contains(local6_6_me2ba40f55c0acf21.above(15))) {
               return local6_6_me2ba40f55c0acf21.above(15);
            }

            if (local3_2_me2ba40f55c0acf21.add(local5_5_me2ba40f55c0acf21.north())) {
               local2_1_me2ba40f55c0acf21.add(local5_5_me2ba40f55c0acf21.north());
            }

            if (local3_2_me2ba40f55c0acf21.add(local5_5_me2ba40f55c0acf21.east())) {
               local2_1_me2ba40f55c0acf21.add(local5_5_me2ba40f55c0acf21.east());
            }

            if (local3_2_me2ba40f55c0acf21.add(local5_5_me2ba40f55c0acf21.south())) {
               local2_1_me2ba40f55c0acf21.add(local5_5_me2ba40f55c0acf21.south());
            }

            if (local3_2_me2ba40f55c0acf21.add(local5_5_me2ba40f55c0acf21.west())) {
               local2_1_me2ba40f55c0acf21.add(local5_5_me2ba40f55c0acf21.west());
            }

            if (local3_2_me2ba40f55c0acf21.add(local5_5_me2ba40f55c0acf21.above())) {
               local2_1_me2ba40f55c0acf21.add(local5_5_me2ba40f55c0acf21.above());
            }

            if (local3_2_me2ba40f55c0acf21.add(local5_5_me2ba40f55c0acf21.below())) {
               local2_1_me2ba40f55c0acf21.add(local5_5_me2ba40f55c0acf21.below());
            }
         }
      }

      return null;
   }

   @Override
   public void onPostTick(TickEvent arg0_md6a27288486041d0) {
      IBaritoneProcess local2_1_md6a27288486041d0 = this.baritone.getPathingControlManager().mostRecentInControl().orElse(null);
      if (this.behavior != null && local2_1_md6a27288486041d0 == this) {
         this.behavior.onPostTick(arg0_md6a27288486041d0);
      }
   }

   public void landingSpotIsBad(BetterBlockPos arg0_m390583583e887fd7) {
      this.badLandingSpots.add(arg0_m390583583e887fd7);
      this.goingToLandingSpot = false;
      this.landingSpot = null;
      this.state = ElytraProcess.State.FLYING;
   }

   @Override
   public void onWorldEvent(WorldEvent arg0_m73138203a2b7cde0) {
      if (arg0_m73138203a2b7cde0.getWorld() != null && arg0_m73138203a2b7cde0.getState() == EventState.POST) {
         this.destroyBehaviorAsync();
      }
   }

   @Override
   public void pathTo(Goal arg0_mb39376761aedc26d) {
      int local2_2_mb39376761aedc26d;
      int local3_3_mb39376761aedc26d;
      int local4_4_mb39376761aedc26d;
      if (arg0_mb39376761aedc26d instanceof GoalXZ local5_1_mb39376761aedc26d) {
         local2_2_mb39376761aedc26d = local5_1_mb39376761aedc26d.getX();
         local3_3_mb39376761aedc26d = 64;
         local4_4_mb39376761aedc26d = local5_1_mb39376761aedc26d.getZ();
      } else {
         if (!(arg0_mb39376761aedc26d instanceof GoalBlock local5_6_mb39376761aedc26d)) {
            throw new IllegalArgumentException("The goal must be a GoalXZ or GoalBlock");
         }

         local2_2_mb39376761aedc26d = local5_6_mb39376761aedc26d.x;
         local3_3_mb39376761aedc26d = local5_6_mb39376761aedc26d.y;
         local4_4_mb39376761aedc26d = local5_6_mb39376761aedc26d.z;
      }

      if (local3_3_mb39376761aedc26d > 0 && local3_3_mb39376761aedc26d < 128) {
         this.pathTo(new BlockPos(local2_2_mb39376761aedc26d, local3_3_mb39376761aedc26d, local4_4_mb39376761aedc26d));
      } else {
         throw new IllegalArgumentException("The y of the goal is not between 0 and 128");
      }
   }

   @Override
   public void resetState() {
      BlockPos local1_1_m7e6a86f1c9d2ad49 = this.currentDestination();
      this.onLostControl();
      if (local1_1_m7e6a86f1c9d2ad49 != null) {
         this.pathTo(local1_1_m7e6a86f1c9d2ad49);
         this.repackChunks();
      }
   }

   @Override
   public void onChunkEvent(ChunkEvent arg0_m23c201aca2b77611) {
      if (this.behavior != null) {
         this.behavior.onChunkEvent(arg0_m23c201aca2b77611);
      }
   }

   @Override
   public String displayName0() {
      return "Elytra - " + this.state.description;
   }

   @Override
   public void onBlockChange(BlockChangeEvent arg0_m40a7c761ea65e7c1) {
      if (this.behavior != null) {
         this.behavior.onBlockChange(arg0_m40a7c761ea65e7c1);
      }
   }

   @Override
   public void onRenderPass(RenderEvent arg0_m631627cdab8b8b92) {
      if (this.behavior != null) {
         this.behavior.onRenderPass(arg0_m631627cdab8b8b92);
      }
   }

   private boolean isSafeBlock(Block arg0_m47e324a466835966) {
      return arg0_m47e324a466835966 == Blocks.NETHERRACK
         || arg0_m47e324a466835966 == Blocks.GRAVEL
         || arg0_m47e324a466835966 == Blocks.NETHER_BRICKS && Baritone.settings().elytraAllowLandOnNetherFortress.value;
   }

   @Override
   public boolean isLoaded() {
      return true;
   }

   private static boolean isInBounds(BlockPos arg0_m8143052443944865) {
      return arg0_m8143052443944865.getY() >= 0 && arg0_m8143052443944865.getY() < 128;
   }

   @Override
   public boolean isActive() {
      return this.behavior != null;
   }

   @Override
   public void onLostControl() {
      this.state = ElytraProcess.State.START_FLYING;
      this.goingToLandingSpot = false;
      this.landingSpot = null;
      this.reachedGoal = false;
      this.goal = null;
      this.destroyBehaviorAsync();
   }

   @Override
   public void onReceivePacket(PacketEvent arg0_ma06e2b304f653ecc) {
      if (this.behavior != null) {
         this.behavior.onReceivePacket(arg0_ma06e2b304f653ecc);
      }
   }

   @Override
   public PathingCommand onTick(boolean arg0_m52657ba191772f15, boolean arg1_m52657ba191772f15) {
      long local3_1_m52657ba191772f15 = Baritone.settings().elytraNetherSeed.value;
      if (local3_1_m52657ba191772f15 != this.behavior.context.getSeed()) {
         this.logDirect("Nether seed changed, recalculating path");
         this.resetState();
      }

      if (this.predictingTerrain != Baritone.settings().elytraPredictTerrain.value) {
         this.logDirect("elytraPredictTerrain setting changed, recalculating path");
         this.predictingTerrain = Baritone.settings().elytraPredictTerrain.value;
         this.resetState();
      }

      this.behavior.onTick();
      if (arg0_m52657ba191772f15) {
         this.onLostControl();
         this.logDirect(
            "Failed to compute a walking path to a spot to jump off from. Consider starting from a higher location, near an overhang. Or, you can disable elytraAutoJump and just manually begin gliding."
         );
         return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
      }

      boolean local5_5_m52657ba191772f15 = false;
      if (this.ctx.player().isFallFlying() && this.shouldLandForSafety()) {
         if (Baritone.settings().elytraAllowEmergencyLand.value) {
            this.logDirect("Emergency landing - almost out of elytra durability or fireworks");
            local5_5_m52657ba191772f15 = true;
         } else {
            this.logDirect("almost out of elytra durability or fireworks, but I'm going to continue since elytraAllowEmergencyLand is false");
         }
      }

      if (this.ctx.player().isFallFlying()
         && this.state != ElytraProcess.State.LANDING
         && (this.behavior.pathManager.isComplete() || local5_5_m52657ba191772f15)) {
         BetterBlockPos local6_9_m52657ba191772f15 = this.behavior.pathManager.path.getLast();
         if (local6_9_m52657ba191772f15 != null
            && (this.ctx.player().position().distanceToSqr(local6_9_m52657ba191772f15.getCenter()) < 2304.0 || local5_5_m52657ba191772f15)
            && (!this.goingToLandingSpot || local5_5_m52657ba191772f15 && this.landingSpot == null)) {
            this.logDirect("Path complete, picking a nearby safe landing spot...");
            BetterBlockPos local7_12_m52657ba191772f15 = this.findSafeLandingSpot(this.ctx.playerFeet());
            if (local7_12_m52657ba191772f15 != null) {
               this.pathTo0(local7_12_m52657ba191772f15, true);
               this.landingSpot = local7_12_m52657ba191772f15;
            }

            this.goingToLandingSpot = true;
         }

         if (local6_9_m52657ba191772f15 != null && this.ctx.player().position().distanceToSqr(local6_9_m52657ba191772f15.getCenter()) < 1.0) {
            if (Baritone.settings().notificationOnPathComplete.value && !this.reachedGoal) {
               this.logNotification("Pathing complete", false);
            }

            if (Baritone.settings().disconnectOnArrival.value && !this.reachedGoal) {
               this.onLostControl();
               this.ctx.world().disconnect();
               return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
            }

            this.reachedGoal = true;
            if (this.goingToLandingSpot) {
               this.state = ElytraProcess.State.LANDING;
               this.logDirect("Above the landing spot, landing...");
            }
         }
      }

      if (this.state == ElytraProcess.State.LANDING) {
         BetterBlockPos local6_20_m52657ba191772f15 = this.landingSpot != null ? this.landingSpot : this.behavior.pathManager.path.getLast();
         if (this.ctx.player().isFallFlying() && local6_20_m52657ba191772f15 != null) {
            Vec3 local7_21_m52657ba191772f15 = this.ctx.player().position();
            Vec3 local8_22_m52657ba191772f15 = new Vec3(local6_20_m52657ba191772f15.x + 0.5, local7_21_m52657ba191772f15.y, local6_20_m52657ba191772f15.z + 0.5);
            Rotation local9_23_m52657ba191772f15 = RotationUtils.calcRotationFromVec3d(
               local7_21_m52657ba191772f15, local8_22_m52657ba191772f15, this.ctx.playerRotations()
            );
            this.baritone.getLookBehavior().updateTarget(new Rotation(local9_23_m52657ba191772f15.getYaw(), 0.0F), false);
            if (this.ctx.player().position().y < local6_20_m52657ba191772f15.y - 15) {
               this.logDirect("bad landing spot, trying again...");
               this.landingSpotIsBad(local6_20_m52657ba191772f15);
            }
         }
      }

      if (this.ctx.player().isFallFlying()) {
         this.behavior.landingMode = this.state == ElytraProcess.State.LANDING;
         this.goal = null;
         this.baritone.getInputOverrideHandler().clearAllKeys();
         this.behavior.tick();
         return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
      }

      if (this.state == ElytraProcess.State.LANDING) {
         if (this.ctx.playerMotion().multiply(1.0, 0.0, 1.0).length() > 0.001) {
            this.logDirect("Landed, but still moving, waiting for velocity to die down... ");
            this.baritone.getInputOverrideHandler().setInputForceState(Input.SNEAK, true);
            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
         } else {
            this.logDirect("Done :)");
            this.baritone.getInputOverrideHandler().clearAllKeys();
            this.onLostControl();
            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
         }
      } else {
         if (this.state == ElytraProcess.State.FLYING || this.state == ElytraProcess.State.START_FLYING) {
            this.state = this.ctx.player().onGround() && Baritone.settings().elytraAutoJump.value
               ? ElytraProcess.State.LOCATE_JUMP
               : ElytraProcess.State.START_FLYING;
         }

         if (this.state == ElytraProcess.State.LOCATE_JUMP) {
            if (this.shouldLandForSafety()) {
               this.logDirect("Not taking off, because elytra durability or fireworks are so low that I would immediately emergency land anyway.");
               this.onLostControl();
               return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
            }

            if (this.goal == null) {
               this.goal = new GoalYLevel(31);
            }

            IPathExecutor local6_36_m52657ba191772f15 = this.baritone.getPathingBehavior().getCurrent();
            if (local6_36_m52657ba191772f15 != null && local6_36_m52657ba191772f15.getPath().getGoal() == this.goal) {
               IMovement local7_37_m52657ba191772f15 = local6_36_m52657ba191772f15.getPath()
                  .movements()
                  .stream()
                  .filter(arg0_m3a6a34d32eb7801c -> arg0_m3a6a34d32eb7801c instanceof MovementFall)
                  .findFirst()
                  .orElse(null);
               if (local7_37_m52657ba191772f15 == null) {
                  this.onLostControl();
                  this.logDirect(
                     "Failed to compute a walking path to a spot to jump off from. Consider starting from a higher location, near an overhang. Or, you can disable elytraAutoJump and just manually begin gliding."
                  );
                  return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
               }

               BetterBlockPos local8_38_m52657ba191772f15 = new BetterBlockPos(
                  (local7_37_m52657ba191772f15.getSrc().x + local7_37_m52657ba191772f15.getDest().x) / 2,
                  (local7_37_m52657ba191772f15.getSrc().y + local7_37_m52657ba191772f15.getDest().y) / 2,
                  (local7_37_m52657ba191772f15.getSrc().z + local7_37_m52657ba191772f15.getDest().z) / 2
               );
               this.behavior.pathManager.pathToDestination(local8_38_m52657ba191772f15).whenComplete((arg0_m2f777ae08df7ff0a, arg1_m2f777ae08df7ff0a) -> {
                  if (arg1_m2f777ae08df7ff0a == null) {
                     this.state = ElytraProcess.State.GET_TO_JUMP;
                  } else {
                     this.onLostControl();
                  }
               });
               this.state = ElytraProcess.State.PAUSE;
            }

            return new PathingCommandContext(this.goal, PathingCommandType.SET_GOAL_AND_PAUSE, new ElytraProcess.WalkOffCalculationContext(this.baritone));
         } else {
            if (this.state == ElytraProcess.State.PAUSE) {
               return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            }

            if (this.state == ElytraProcess.State.GET_TO_JUMP) {
               IPathExecutor local6_44_m52657ba191772f15 = this.baritone.getPathingBehavior().getCurrent();
               boolean local7_47_m52657ba191772f15 = this.ctx.player().getDeltaMovement().y < -0.377
                  && !arg1_m52657ba191772f15
                  && local6_44_m52657ba191772f15 != null
                  && local6_44_m52657ba191772f15.getPath().movements().get(local6_44_m52657ba191772f15.getPosition()) instanceof MovementFall;
               if (!local7_47_m52657ba191772f15) {
                  return new PathingCommand(null, PathingCommandType.SET_GOAL_AND_PATH);
               }

               this.state = ElytraProcess.State.START_FLYING;
            }

            if (this.state == ElytraProcess.State.START_FLYING) {
               if (!arg1_m52657ba191772f15) {
                  this.baritone.getPathingBehavior().secretInternalSegmentCancel();
               }

               this.baritone.getInputOverrideHandler().clearAllKeys();
               if (this.ctx.player().getDeltaMovement().y < -0.377) {
                  this.baritone.getInputOverrideHandler().setInputForceState(Input.JUMP, true);
               }
            }

            return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
         }
      }
   }

   private void destroyBehaviorAsync() {
      ElytraBehavior local1_1_m23550a9a09be696e = this.behavior;
      if (local1_1_m23550a9a09be696e != null) {
         this.behavior = null;
         Baritone.getExecutor().execute(local1_1_m23550a9a09be696e::destroy);
      }
   }

   public enum State {
      LOCATE_JUMP("Finding spot to jump off"),
      PAUSE("Waiting for elytra path"),
      GET_TO_JUMP("Walking to takeoff"),
      START_FLYING("Begin flying"),
      FLYING("Flying"),
      LANDING("Landing");

      public final String description;

      State(String arg2_ma654770c8d283bdb) {
         this.description = arg2_ma654770c8d283bdb;
      }
   }

   public static final class WalkOffCalculationContext extends CalculationContext {
      @Override
      public double placeBucketCost() {
         return 1000000.0;
      }

      public WalkOffCalculationContext(IBaritone arg0_mfe6501eb781e90d6) {
         super(arg0_mfe6501eb781e90d6, true);
         this.allowFallIntoLava = true;
         this.minFallHeight = 8;
         this.maxFallHeightNoWater = 10000;
      }

      @Override
      public double breakCostMultiplierAt(int arg0_mc96b20532ec32b34, int arg1_mc96b20532ec32b34, int arg2_mc96b20532ec32b34, BlockState arg3_mc96b20532ec32b34) {
         return 1000000.0;
      }

      @Override
      public double costOfPlacingAt(int arg0_mf2b0dca5fa474b66, int arg1_mf2b0dca5fa474b66, int arg2_mf2b0dca5fa474b66, BlockState arg3_mf2b0dca5fa474b66) {
         return 1000000.0;
      }
   }
}
