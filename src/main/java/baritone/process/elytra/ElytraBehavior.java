package baritone.process.elytra;

import baritone.Baritone;
import baritone.api.Settings;
import baritone.api.behavior.look.IAimProcessor;
import baritone.api.behavior.look.ITickableAimProcessor;
import baritone.api.event.events.BlockChangeEvent;
import baritone.api.event.events.ChunkEvent;
import baritone.api.event.events.PacketEvent;
import baritone.api.event.events.RenderEvent;
import baritone.api.event.events.TickEvent;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Helper;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.Pair;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.SettingsUtil;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.MovementHelper;
import baritone.process.ElytraProcess;
import baritone.utils.BaritoneMath;
import baritone.utils.BlockStateInterface;
import baritone.utils.IRenderer;
import baritone.utils.PathRenderer;
import baritone.utils.accessor.IFireworkRocketEntity;
import com.mojang.blaze3d.vertex.BufferBuilder;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatIterator;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class ElytraBehavior implements Helper {
   private final Baritone baritone;
   private final IPlayerContext ctx;
   private final List<Pair<Vec3, Vec3>> clearLines;
   private final List<Pair<Vec3, Vec3>> blockedLines;
   private List<Vec3> simulationLine;
   private BlockPos aimPos;
   private List<BetterBlockPos> visiblePath;
   public final NetherPathfinderContext context;
   public final ElytraBehavior.PathManager pathManager;
   private final ElytraProcess process;
   private int remainingFireworkTicks;
   private int remainingSetBackTicks;
   public boolean landingMode;
   private int minimumBoostTicks;
   private boolean deployedFireworkLastTick;
   private final int[] nextTickBoostCounter;
   private BlockStateInterface bsi;
   private final BlockStateOctreeInterface boi;
   public final BetterBlockPos destination;
   private final boolean appendDestination;
   private final ExecutorService solverExecutor;
   private Future<ElytraBehavior.Solution> solver;
   private ElytraBehavior.Solution pendingSolution;
   private boolean solveNextTick;
   private long timeLastCacheCull = 0L;
   private int invTickCountdown = 0;
   private final Queue<Runnable> invTransactionQueue = new LinkedList<>();

   public void onReceivePacket(PacketEvent arg0_m23ea300808c3c026) {
      if (arg0_m23ea300808c3c026.getPacket() instanceof ClientboundPlayerPositionPacket) {
         this.ctx.minecraft().execute(() -> this.remainingSetBackTicks = Baritone.settings().elytraFireworkSetbackUseDelay.value);
      }
   }

   public void pathTo() {
      if (!Baritone.settings().elytraAutoJump.value || this.ctx.player().isFallFlying()) {
         this.pathManager.pathToDestination();
      }
   }

   private int findGoodElytra() {
      NonNullList<ItemStack> local1_1_ma064e97ceb3a1988 = this.ctx.player().getInventory().items;

      for (int local2_2_ma064e97ceb3a1988 = 0; local2_2_ma064e97ceb3a1988 < local1_1_ma064e97ceb3a1988.size(); local2_2_ma064e97ceb3a1988++) {
         ItemStack local3_3_ma064e97ceb3a1988 = local1_1_ma064e97ceb3a1988.get(local2_2_ma064e97ceb3a1988);
         if (local3_3_ma064e97ceb3a1988.getItem() == Items.ELYTRA
            && local3_3_ma064e97ceb3a1988.getMaxDamage() - local3_3_ma064e97ceb3a1988.getDamageValue() > Baritone.settings().elytraMinimumDurability.value) {
            return local2_2_ma064e97ceb3a1988;
         }
      }

      return -1;
   }

   public void tick() {
      if (!this.pathManager.getPath().isEmpty()) {
         this.trySwapElytra();
         if (this.ctx.player().horizontalCollision) {
            this.logVerbose("hbonk");
         }

         if (this.ctx.player().verticalCollision) {
            this.logVerbose("vbonk");
         }

         ElytraBehavior.SolverContext local1_4_m0b369e7ddadeff3a = new ElytraBehavior.SolverContext(false);
         this.solveNextTick = true;
         ElytraBehavior.Solution local2_8_m0b369e7ddadeff3a;
         if (this.pendingSolution != null && this.pendingSolution.context.equals(local1_4_m0b369e7ddadeff3a)) {
            local2_8_m0b369e7ddadeff3a = this.pendingSolution;
         } else {
            local2_8_m0b369e7ddadeff3a = this.solveAngles(local1_4_m0b369e7ddadeff3a);
         }

         if (this.deployedFireworkLastTick) {
            this.nextTickBoostCounter[local1_4_m0b369e7ddadeff3a.boost.isBoosted() ? 1 : 0]++;
            this.deployedFireworkLastTick = false;
         }

         boolean local3_12_m0b369e7ddadeff3a = this.ctx.player().isInLava();
         if (local3_12_m0b369e7ddadeff3a) {
            this.baritone.getInputOverrideHandler().setInputForceState(Input.JUMP, true);
         }

         if (local2_8_m0b369e7ddadeff3a == null) {
            this.logVerbose("no solution");
         } else {
            this.baritone.getLookBehavior().updateTarget(local2_8_m0b369e7ddadeff3a.rotation, false);
            if (!local2_8_m0b369e7ddadeff3a.solvedPitch) {
               this.logVerbose("no pitch solution, probably gonna crash in a few ticks LOL!!!");
            } else {
               this.aimPos = new BetterBlockPos(
                  local2_8_m0b369e7ddadeff3a.goingTo.x, local2_8_m0b369e7ddadeff3a.goingTo.y, local2_8_m0b369e7ddadeff3a.goingTo.z
               );
               this.tickUseFireworks(
                  local2_8_m0b369e7ddadeff3a.context.start,
                  local2_8_m0b369e7ddadeff3a.goingTo,
                  local2_8_m0b369e7ddadeff3a.context.boost.isBoosted(),
                  local2_8_m0b369e7ddadeff3a.forceUseFirework || local3_12_m0b369e7ddadeff3a
               );
            }
         }
      }
   }

   public void onTick() {
      synchronized (this.context.cullingLock) {
         this.onTick0();
      }

      long local1_6_m93463975e3535201 = System.currentTimeMillis();
      if ((local1_6_m93463975e3535201 - this.timeLastCacheCull) / 1000L > Baritone.settings().elytraTimeBetweenCacheCullSecs.value) {
         this.context
            .queueCacheCulling(
               this.ctx.player().chunkPosition().x, this.ctx.player().chunkPosition().z, Baritone.settings().elytraCacheCullDistance.value, this.boi
            );
         this.timeLastCacheCull = local1_6_m93463975e3535201;
      }
   }

   public void onPostTick(TickEvent arg0_m706612fbfc7f8a87) {
      if (arg0_m706612fbfc7f8a87.getType() == TickEvent.Type.IN && this.solveNextTick) {
         this.pathManager.updatePlayerNear();
         ElytraBehavior.SolverContext local2_1_m706612fbfc7f8a87 = new ElytraBehavior.SolverContext(true);
         this.solver = this.solverExecutor.submit(() -> this.solveAngles(local2_1_m706612fbfc7f8a87));
         this.solveNextTick = false;
      }
   }

   private boolean isHitboxClear(ElytraBehavior.SolverContext arg0_m4d2b2cc5c4b5693b, Vec3 arg1_m4d2b2cc5c4b5693b, Double arg2_m4d2b2cc5c4b5693b) {
      Vec3 local4_1_m4d2b2cc5c4b5693b = arg0_m4d2b2cc5c4b5693b.start;
      boolean local5_2_m4d2b2cc5c4b5693b = arg0_m4d2b2cc5c4b5693b.ignoreLava;
      if (!this.clearView(local4_1_m4d2b2cc5c4b5693b, arg1_m4d2b2cc5c4b5693b, local5_2_m4d2b2cc5c4b5693b)) {
         return false;
      }

      if (arg2_m4d2b2cc5c4b5693b == null) {
         return true;
      }

      AABB local6_5_m4d2b2cc5c4b5693b = arg0_m4d2b2cc5c4b5693b.boundingBox.inflate(arg2_m4d2b2cc5c4b5693b);
      double local7_6_m4d2b2cc5c4b5693b = arg1_m4d2b2cc5c4b5693b.x - local4_1_m4d2b2cc5c4b5693b.x;
      double local9_7_m4d2b2cc5c4b5693b = arg1_m4d2b2cc5c4b5693b.y - local4_1_m4d2b2cc5c4b5693b.y;
      double local11_8_m4d2b2cc5c4b5693b = arg1_m4d2b2cc5c4b5693b.z - local4_1_m4d2b2cc5c4b5693b.z;
      double[] local13_9_m4d2b2cc5c4b5693b = new double[]{
         local6_5_m4d2b2cc5c4b5693b.minX,
         local6_5_m4d2b2cc5c4b5693b.minY,
         local6_5_m4d2b2cc5c4b5693b.minZ,
         local6_5_m4d2b2cc5c4b5693b.minX,
         local6_5_m4d2b2cc5c4b5693b.minY,
         local6_5_m4d2b2cc5c4b5693b.maxZ,
         local6_5_m4d2b2cc5c4b5693b.minX,
         local6_5_m4d2b2cc5c4b5693b.maxY,
         local6_5_m4d2b2cc5c4b5693b.minZ,
         local6_5_m4d2b2cc5c4b5693b.minX,
         local6_5_m4d2b2cc5c4b5693b.maxY,
         local6_5_m4d2b2cc5c4b5693b.maxZ,
         local6_5_m4d2b2cc5c4b5693b.maxX,
         local6_5_m4d2b2cc5c4b5693b.minY,
         local6_5_m4d2b2cc5c4b5693b.minZ,
         local6_5_m4d2b2cc5c4b5693b.maxX,
         local6_5_m4d2b2cc5c4b5693b.minY,
         local6_5_m4d2b2cc5c4b5693b.maxZ,
         local6_5_m4d2b2cc5c4b5693b.maxX,
         local6_5_m4d2b2cc5c4b5693b.maxY,
         local6_5_m4d2b2cc5c4b5693b.minZ,
         local6_5_m4d2b2cc5c4b5693b.maxX,
         local6_5_m4d2b2cc5c4b5693b.maxY,
         local6_5_m4d2b2cc5c4b5693b.maxZ
      };
      double[] local14_10_m4d2b2cc5c4b5693b = new double[]{
         local6_5_m4d2b2cc5c4b5693b.minX + local7_6_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.minY + local9_7_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.minZ + local11_8_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.minX + local7_6_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.minY + local9_7_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.maxZ + local11_8_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.minX + local7_6_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.maxY + local9_7_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.minZ + local11_8_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.minX + local7_6_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.maxY + local9_7_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.maxZ + local11_8_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.maxX + local7_6_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.minY + local9_7_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.minZ + local11_8_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.maxX + local7_6_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.minY + local9_7_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.maxZ + local11_8_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.maxX + local7_6_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.maxY + local9_7_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.minZ + local11_8_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.maxX + local7_6_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.maxY + local9_7_m4d2b2cc5c4b5693b,
         local6_5_m4d2b2cc5c4b5693b.maxZ + local11_8_m4d2b2cc5c4b5693b
      };
      if (Baritone.settings().elytraRenderHitboxRaytraces.value) {
         boolean local15_11_m4d2b2cc5c4b5693b = true;

         for (int local16_12_m4d2b2cc5c4b5693b = 0; local16_12_m4d2b2cc5c4b5693b < 8; local16_12_m4d2b2cc5c4b5693b++) {
            Vec3 local17_13_m4d2b2cc5c4b5693b = new Vec3(
               local13_9_m4d2b2cc5c4b5693b[local16_12_m4d2b2cc5c4b5693b * 3],
               local13_9_m4d2b2cc5c4b5693b[local16_12_m4d2b2cc5c4b5693b * 3 + 1],
               local13_9_m4d2b2cc5c4b5693b[local16_12_m4d2b2cc5c4b5693b * 3 + 2]
            );
            Vec3 local18_14_m4d2b2cc5c4b5693b = new Vec3(
               local14_10_m4d2b2cc5c4b5693b[local16_12_m4d2b2cc5c4b5693b * 3],
               local14_10_m4d2b2cc5c4b5693b[local16_12_m4d2b2cc5c4b5693b * 3 + 1],
               local14_10_m4d2b2cc5c4b5693b[local16_12_m4d2b2cc5c4b5693b * 3 + 2]
            );
            if (!this.clearView(local17_13_m4d2b2cc5c4b5693b, local18_14_m4d2b2cc5c4b5693b, false)) {
               local15_11_m4d2b2cc5c4b5693b = false;
            }
         }

         return local15_11_m4d2b2cc5c4b5693b;
      } else {
         return this.context.raytrace(8, local13_9_m4d2b2cc5c4b5693b, local14_10_m4d2b2cc5c4b5693b, 0);
      }
   }

   private static boolean isBoostingFireworks(ItemStack arg0_m20653ffd4a36521b) {
      return getFireworkBoost(arg0_m20653ffd4a36521b).isPresent();
   }

   private Pair<Float, Boolean> solvePitch(ElytraBehavior.SolverContext arg0_m445614be43cdcf66, Vec3 arg1_m445614be43cdcf66, int arg2_m445614be43cdcf66) {
      boolean local4_3_m445614be43cdcf66 = arg2_m445614be43cdcf66 == 2;
      float local5_4_m445614be43cdcf66 = RotationUtils.calcRotationFromVec3d(arg0_m445614be43cdcf66.start, arg1_m445614be43cdcf66, this.ctx.playerRotations())
         .getPitch();
      FloatArrayList local6_5_m445614be43cdcf66 = pitchesToSolveFor(local5_4_m445614be43cdcf66, local4_3_m445614be43cdcf66);
      ElytraBehavior.IntTriFunction<ElytraBehavior.PitchResult> local7_6_m445614be43cdcf66 = (arg4_m297907f8b12b5626, arg5_m297907f8b12b5626, arg6_m297907f8b12b5626) -> this.solvePitch(
         arg0_m445614be43cdcf66,
         arg1_m445614be43cdcf66,
         arg2_m445614be43cdcf66,
         local6_5_m445614be43cdcf66.iterator(),
         arg4_m297907f8b12b5626,
         arg5_m297907f8b12b5626,
         arg6_m297907f8b12b5626
      );
      List<ElytraBehavior.IntTriple> local8_7_m445614be43cdcf66 = new ArrayList<>();
      if (arg0_m445614be43cdcf66.boost.isBoosted()) {
         int local9_8_m445614be43cdcf66 = arg0_m445614be43cdcf66.boost.getGuaranteedBoostTicks();
         if (local9_8_m445614be43cdcf66 == 0) {
            int local10_9_m445614be43cdcf66 = Math.max(4, 10 - arg0_m445614be43cdcf66.boost.getMaximumBoostTicks());
            local8_7_m445614be43cdcf66.add(new ElytraBehavior.IntTriple(local10_9_m445614be43cdcf66, 1, 0));
         } else if (local9_8_m445614be43cdcf66 <= 5) {
            local8_7_m445614be43cdcf66.add(new ElytraBehavior.IntTriple(local9_8_m445614be43cdcf66 + 5, local9_8_m445614be43cdcf66, 0));
         } else {
            local8_7_m445614be43cdcf66.add(new ElytraBehavior.IntTriple(local9_8_m445614be43cdcf66 + 1, local9_8_m445614be43cdcf66, 0));
         }
      }

      int local9_17_m445614be43cdcf66 = local4_3_m445614be43cdcf66
         ? 3
         : (
            arg0_m445614be43cdcf66.boost.isBoosted()
               ? Math.max(5, arg0_m445614be43cdcf66.boost.getGuaranteedBoostTicks())
               : Baritone.settings().elytraSimulationTicks.value
         );
      local8_7_m445614be43cdcf66.add(
         new ElytraBehavior.IntTriple(local9_17_m445614be43cdcf66, arg0_m445614be43cdcf66.boost.isBoosted() ? local9_17_m445614be43cdcf66 : 0, 0)
      );
      Optional<ElytraBehavior.PitchResult> local10_21_m445614be43cdcf66 = local8_7_m445614be43cdcf66.stream()
         .map(
            arg1_m0f977f23b75b80e2 -> local7_6_m445614be43cdcf66.apply(
               arg1_m0f977f23b75b80e2.first, arg1_m0f977f23b75b80e2.second, arg1_m0f977f23b75b80e2.third
            )
         )
         .filter(Objects::nonNull)
         .findFirst();
      if (local10_21_m445614be43cdcf66.isPresent()) {
         return new Pair<>(local10_21_m445614be43cdcf66.get().pitch, false);
      }

      if (local4_3_m445614be43cdcf66) {
         List<ElytraBehavior.IntTriple> local11_23_m445614be43cdcf66 = new ArrayList<>();
         local11_23_m445614be43cdcf66.add(new ElytraBehavior.IntTriple(local9_17_m445614be43cdcf66, 10, 3));
         local11_23_m445614be43cdcf66.add(new ElytraBehavior.IntTriple(local9_17_m445614be43cdcf66, 10, 2));
         local11_23_m445614be43cdcf66.add(new ElytraBehavior.IntTriple(local9_17_m445614be43cdcf66, 10, 1));
         Optional<ElytraBehavior.PitchResult> local12_24_m445614be43cdcf66 = local11_23_m445614be43cdcf66.stream()
            .map(
               arg1_me256a9b507f1c058 -> local7_6_m445614be43cdcf66.apply(
                  arg1_me256a9b507f1c058.first, arg1_me256a9b507f1c058.second, arg1_me256a9b507f1c058.third
               )
            )
            .filter(Objects::nonNull)
            .findFirst();
         if (local12_24_m445614be43cdcf66.isPresent()) {
            return new Pair<>(local12_24_m445614be43cdcf66.get().pitch, true);
         }
      }

      return null;
   }

   public void onRenderPass(RenderEvent arg0_md83ed51ad43fdb5c) {
      Settings local2_1_md83ed51ad43fdb5c = Baritone.settings();
      if (this.visiblePath != null) {
         PathRenderer.drawPath(arg0_md83ed51ad43fdb5c.getModelViewStack(), this.visiblePath, 0, Color.RED, false, 0, 0, 0.0);
      }

      if (this.aimPos != null) {
         PathRenderer.drawGoal(
            arg0_md83ed51ad43fdb5c.getModelViewStack(), this.ctx, new GoalBlock(this.aimPos), arg0_md83ed51ad43fdb5c.getPartialTicks(), Color.GREEN
         );
      }

      if (!this.clearLines.isEmpty() && local2_1_md83ed51ad43fdb5c.elytraRenderRaytraces.value) {
         BufferBuilder local3_4_md83ed51ad43fdb5c = IRenderer.startLines(
            Color.GREEN, local2_1_md83ed51ad43fdb5c.pathRenderLineWidthPixels.value, local2_1_md83ed51ad43fdb5c.renderPathIgnoreDepth.value
         );

         for (Pair<Vec3, Vec3> local5_6_md83ed51ad43fdb5c : this.clearLines) {
            IRenderer.emitLine(
               local3_4_md83ed51ad43fdb5c, arg0_md83ed51ad43fdb5c.getModelViewStack(), local5_6_md83ed51ad43fdb5c.first(), local5_6_md83ed51ad43fdb5c.second()
            );
         }

         IRenderer.endLines(local3_4_md83ed51ad43fdb5c, local2_1_md83ed51ad43fdb5c.renderPathIgnoreDepth.value);
      }

      if (!this.blockedLines.isEmpty() && Baritone.settings().elytraRenderRaytraces.value) {
         BufferBuilder local3_10_md83ed51ad43fdb5c = IRenderer.startLines(
            Color.BLUE, local2_1_md83ed51ad43fdb5c.pathRenderLineWidthPixels.value, local2_1_md83ed51ad43fdb5c.renderPathIgnoreDepth.value
         );

         for (Pair<Vec3, Vec3> local5_12_md83ed51ad43fdb5c : this.blockedLines) {
            IRenderer.emitLine(
               local3_10_md83ed51ad43fdb5c,
               arg0_md83ed51ad43fdb5c.getModelViewStack(),
               local5_12_md83ed51ad43fdb5c.first(),
               local5_12_md83ed51ad43fdb5c.second()
            );
         }

         IRenderer.endLines(local3_10_md83ed51ad43fdb5c, local2_1_md83ed51ad43fdb5c.renderPathIgnoreDepth.value);
      }

      if (this.simulationLine != null && Baritone.settings().elytraRenderSimulation.value) {
         BufferBuilder local3_16_md83ed51ad43fdb5c = IRenderer.startLines(
            new Color(3591388), local2_1_md83ed51ad43fdb5c.pathRenderLineWidthPixels.value, local2_1_md83ed51ad43fdb5c.renderPathIgnoreDepth.value
         );
         Vec3 local4_17_md83ed51ad43fdb5c = this.ctx.player().getPosition(arg0_md83ed51ad43fdb5c.getPartialTicks());

         for (int local5_18_md83ed51ad43fdb5c = 0; local5_18_md83ed51ad43fdb5c < this.simulationLine.size() - 1; local5_18_md83ed51ad43fdb5c++) {
            Vec3 local6_19_md83ed51ad43fdb5c = this.simulationLine.get(local5_18_md83ed51ad43fdb5c).add(local4_17_md83ed51ad43fdb5c);
            Vec3 local7_20_md83ed51ad43fdb5c = this.simulationLine.get(local5_18_md83ed51ad43fdb5c + 1).add(local4_17_md83ed51ad43fdb5c);
            IRenderer.emitLine(
               local3_16_md83ed51ad43fdb5c, arg0_md83ed51ad43fdb5c.getModelViewStack(), local6_19_md83ed51ad43fdb5c, local7_20_md83ed51ad43fdb5c
            );
         }

         IRenderer.endLines(local3_16_md83ed51ad43fdb5c, local2_1_md83ed51ad43fdb5c.renderPathIgnoreDepth.value);
      }
   }

   public void destroy() {
      if (this.solver != null) {
         this.solver.cancel(true);
      }

      this.solverExecutor.shutdown();

      try {
         while (!this.solverExecutor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS)) {
         }
      } catch (InterruptedException local1_5_m4d7dc33181ecc7dd) {
         local1_5_m4d7dc33181ecc7dd.printStackTrace();
      }

      this.context.destroy();
   }

   private ElytraBehavior.Solution solveAngles(ElytraBehavior.SolverContext arg0_m6d1677c6e5e73684) {
      NetherPath local2_1_m6d1677c6e5e73684 = arg0_m6d1677c6e5e73684.path;
      int local3_4_m6d1677c6e5e73684 = this.landingMode ? local2_1_m6d1677c6e5e73684.size() - 1 : arg0_m6d1677c6e5e73684.playerNear;
      Vec3 local4_5_m6d1677c6e5e73684 = arg0_m6d1677c6e5e73684.start;
      ElytraBehavior.Solution local5_6_m6d1677c6e5e73684 = null;

      for (int local6_7_m6d1677c6e5e73684 = 0; local6_7_m6d1677c6e5e73684 < 3; local6_7_m6d1677c6e5e73684++) {
         int[] local7_10_m6d1677c6e5e73684 = arg0_m6d1677c6e5e73684.boost.isBoosted() ? new int[]{20, 10, 5, 0} : new int[]{0};
         int local8_13_m6d1677c6e5e73684 = local6_7_m6d1677c6e5e73684 == 0 ? 2 : 3;
         int local9_14_m6d1677c6e5e73684 = local3_4_m6d1677c6e5e73684;

         for (int local10_15_m6d1677c6e5e73684 = Math.min(local3_4_m6d1677c6e5e73684 + 20, local2_1_m6d1677c6e5e73684.size() - 1);
            local10_15_m6d1677c6e5e73684 >= local9_14_m6d1677c6e5e73684;
            local10_15_m6d1677c6e5e73684--
         ) {
            List<Pair<Vec3, Integer>> local11_16_m6d1677c6e5e73684 = new ArrayList<>();

            for (int local15_18_m6d1677c6e5e73684 : local7_10_m6d1677c6e5e73684) {
               if (local6_7_m6d1677c6e5e73684 != 0 && local10_15_m6d1677c6e5e73684 != local9_14_m6d1677c6e5e73684) {
                  if (local6_7_m6d1677c6e5e73684 == 1) {
                     double[] local16_21_m6d1677c6e5e73684 = new double[]{1.0, 0.75, 0.5, 0.25};

                     for (double local20_23_m6d1677c6e5e73684 : local16_21_m6d1677c6e5e73684) {
                        Vec3 local22_26_m6d1677c6e5e73684 = local20_23_m6d1677c6e5e73684 == 1.0
                           ? local2_1_m6d1677c6e5e73684.getVec(local10_15_m6d1677c6e5e73684)
                           : local2_1_m6d1677c6e5e73684.getVec(local10_15_m6d1677c6e5e73684)
                              .scale(local20_23_m6d1677c6e5e73684)
                              .add(local2_1_m6d1677c6e5e73684.getVec(local10_15_m6d1677c6e5e73684 - 1).scale(1.0 - local20_23_m6d1677c6e5e73684));
                        local11_16_m6d1677c6e5e73684.add(new Pair<>(local22_26_m6d1677c6e5e73684, local15_18_m6d1677c6e5e73684));
                     }
                  } else {
                     Vec3 local16_30_m6d1677c6e5e73684 = local2_1_m6d1677c6e5e73684.getVec(local10_15_m6d1677c6e5e73684)
                        .subtract(local2_1_m6d1677c6e5e73684.getVec(local10_15_m6d1677c6e5e73684 - 1));
                     int local17_31_m6d1677c6e5e73684 = BaritoneMath.fastFloor(local16_30_m6d1677c6e5e73684.length());
                     Vec3 local18_32_m6d1677c6e5e73684 = local16_30_m6d1677c6e5e73684.normalize();
                     Vec3 local19_33_m6d1677c6e5e73684 = local2_1_m6d1677c6e5e73684.getVec(local10_15_m6d1677c6e5e73684);

                     for (int local20_34_m6d1677c6e5e73684 = 0; local20_34_m6d1677c6e5e73684 < local17_31_m6d1677c6e5e73684; local20_34_m6d1677c6e5e73684++) {
                        local11_16_m6d1677c6e5e73684.add(new Pair<>(local19_33_m6d1677c6e5e73684, local15_18_m6d1677c6e5e73684));
                        local19_33_m6d1677c6e5e73684 = local19_33_m6d1677c6e5e73684.subtract(local18_32_m6d1677c6e5e73684);
                     }
                  }
               } else {
                  local11_16_m6d1677c6e5e73684.add(new Pair<>(local2_1_m6d1677c6e5e73684.getVec(local10_15_m6d1677c6e5e73684), local15_18_m6d1677c6e5e73684));
               }
            }

            for (Pair<Vec3, Integer> local13_38_m6d1677c6e5e73684 : local11_16_m6d1677c6e5e73684) {
               Integer local14_39_m6d1677c6e5e73684 = local13_38_m6d1677c6e5e73684.second();
               Vec3 local15_40_m6d1677c6e5e73684 = local13_38_m6d1677c6e5e73684.first().add(0.0, local14_39_m6d1677c6e5e73684.intValue(), 0.0);
               if (this.landingMode) {
                  local15_40_m6d1677c6e5e73684 = local15_40_m6d1677c6e5e73684.add(0.5, 0.5, 0.5);
               }

               if (local14_39_m6d1677c6e5e73684 == 0
                  || local10_15_m6d1677c6e5e73684 + local8_13_m6d1677c6e5e73684 < local2_1_m6d1677c6e5e73684.size()
                     && (
                        local4_5_m6d1677c6e5e73684.distanceTo(local15_40_m6d1677c6e5e73684) < 40.0
                           ? this.clearView(
                                 local15_40_m6d1677c6e5e73684,
                                 local2_1_m6d1677c6e5e73684.getVec(local10_15_m6d1677c6e5e73684 + local8_13_m6d1677c6e5e73684)
                                    .add(0.0, local14_39_m6d1677c6e5e73684.intValue(), 0.0),
                                 false
                              )
                              && this.clearView(
                                 local15_40_m6d1677c6e5e73684,
                                 local2_1_m6d1677c6e5e73684.getVec(local10_15_m6d1677c6e5e73684 + local8_13_m6d1677c6e5e73684),
                                 false
                              )
                           : this.clearView(local15_40_m6d1677c6e5e73684, local2_1_m6d1677c6e5e73684.getVec(local10_15_m6d1677c6e5e73684), false)
                     )) {
                  double local16_45_m6d1677c6e5e73684 = Baritone.settings().elytraMinimumAvoidance.value;
                  Double local18_50_m6d1677c6e5e73684 = local6_7_m6d1677c6e5e73684 == 2
                     ? null
                     : local6_7_m6d1677c6e5e73684 == 0 ? 2.0 * local16_45_m6d1677c6e5e73684 : local16_45_m6d1677c6e5e73684;
                  if (this.isHitboxClear(arg0_m6d1677c6e5e73684, local15_40_m6d1677c6e5e73684, local18_50_m6d1677c6e5e73684)) {
                     float local19_51_m6d1677c6e5e73684 = RotationUtils.calcRotationFromVec3d(
                           local4_5_m6d1677c6e5e73684, local15_40_m6d1677c6e5e73684, this.ctx.playerRotations()
                        )
                        .getYaw();
                     Pair<Float, Boolean> local20_52_m6d1677c6e5e73684 = this.solvePitch(
                        arg0_m6d1677c6e5e73684, local15_40_m6d1677c6e5e73684, local6_7_m6d1677c6e5e73684
                     );
                     if (local20_52_m6d1677c6e5e73684 != null) {
                        return new ElytraBehavior.Solution(
                           arg0_m6d1677c6e5e73684,
                           new Rotation(local19_51_m6d1677c6e5e73684, local20_52_m6d1677c6e5e73684.first()),
                           local15_40_m6d1677c6e5e73684,
                           true,
                           local20_52_m6d1677c6e5e73684.second()
                        );
                     }

                     local5_6_m6d1677c6e5e73684 = new ElytraBehavior.Solution(
                        arg0_m6d1677c6e5e73684, new Rotation(local19_51_m6d1677c6e5e73684, this.ctx.playerRotations().getPitch()), null, false, false
                     );
                  }
               }
            }
         }
      }

      return local5_6_m6d1677c6e5e73684;
   }

   private static OptionalInt getFireworkBoost(ItemStack arg0_me187a0b8c16f19f0) {
      Fireworks local1_1_me187a0b8c16f19f0 = arg0_me187a0b8c16f19f0.get(DataComponents.FIREWORKS);
      return local1_1_me187a0b8c16f19f0 != null && local1_1_me187a0b8c16f19f0.explosions().isEmpty()
         ? OptionalInt.of(local1_1_me187a0b8c16f19f0.flightDuration())
         : OptionalInt.empty();
   }

   public void onChunkEvent(ChunkEvent arg0_m8f38c4bf32525ffe) {
      if (arg0_m8f38c4bf32525ffe.isPostPopulate() && this.context != null) {
         LevelChunk local2_1_m8f38c4bf32525ffe = this.ctx.world().getChunk(arg0_m8f38c4bf32525ffe.getX(), arg0_m8f38c4bf32525ffe.getZ());
         this.context.queueForPacking(local2_1_m8f38c4bf32525ffe);
      }
   }

   private static FloatArrayList pitchesToSolveFor(float arg0_m30472b1d8dc01cf0, boolean arg1_m30472b1d8dc01cf0) {
      float local2_3_m30472b1d8dc01cf0 = arg1_m30472b1d8dc01cf0
         ? -90.0F
         : Math.max(arg0_m30472b1d8dc01cf0 - Baritone.settings().elytraPitchRange.value.intValue(), -89.0F);
      float local3_6_m30472b1d8dc01cf0 = arg1_m30472b1d8dc01cf0
         ? 90.0F
         : Math.min(arg0_m30472b1d8dc01cf0 + Baritone.settings().elytraPitchRange.value.intValue(), 89.0F);
      FloatArrayList local4_7_m30472b1d8dc01cf0 = new FloatArrayList(BaritoneMath.fastCeil(local3_6_m30472b1d8dc01cf0 - local2_3_m30472b1d8dc01cf0) + 1);

      for (float local5_8_m30472b1d8dc01cf0 = arg0_m30472b1d8dc01cf0; local5_8_m30472b1d8dc01cf0 <= local3_6_m30472b1d8dc01cf0; local5_8_m30472b1d8dc01cf0++) {
         local4_7_m30472b1d8dc01cf0.add(local5_8_m30472b1d8dc01cf0);
      }

      for (float local5_10_m30472b1d8dc01cf0 = arg0_m30472b1d8dc01cf0 - 1.0F;
         local5_10_m30472b1d8dc01cf0 >= local2_3_m30472b1d8dc01cf0;
         local5_10_m30472b1d8dc01cf0--
      ) {
         local4_7_m30472b1d8dc01cf0.add(local5_10_m30472b1d8dc01cf0);
      }

      return local4_7_m30472b1d8dc01cf0;
   }

   private boolean passable(int arg0_m3065e45fd28c5c1a, int arg1_m3065e45fd28c5c1a, int arg2_m3065e45fd28c5c1a, boolean arg3_m3065e45fd28c5c1a) {
      if (!arg3_m3065e45fd28c5c1a) {
         return !this.boi.get0(arg0_m3065e45fd28c5c1a, arg1_m3065e45fd28c5c1a, arg2_m3065e45fd28c5c1a);
      }

      BlockState local5_1_m3065e45fd28c5c1a = this.bsi.get0(arg0_m3065e45fd28c5c1a, arg1_m3065e45fd28c5c1a, arg2_m3065e45fd28c5c1a);
      return local5_1_m3065e45fd28c5c1a.getBlock() instanceof AirBlock || MovementHelper.isLava(local5_1_m3065e45fd28c5c1a);
   }

   public void onBlockChange(BlockChangeEvent arg0_mcc4ac1613b8267d9) {
      this.context.queueBlockUpdate(arg0_mcc4ac1613b8267d9);
   }

   public boolean clearView(Vec3 arg0_m0397394298b99b03, Vec3 arg1_m0397394298b99b03, boolean arg2_m0397394298b99b03) {
      boolean local4_4_m0397394298b99b03;
      if (!arg2_m0397394298b99b03) {
         local4_4_m0397394298b99b03 = arg0_m0397394298b99b03.equals(arg1_m0397394298b99b03)
            || this.context.raytrace(arg0_m0397394298b99b03, arg1_m0397394298b99b03);
      } else {
         local4_4_m0397394298b99b03 = this.ctx
               .world()
               .clip(new ClipContext(arg0_m0397394298b99b03, arg1_m0397394298b99b03, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.ctx.player()))
               .getType()
            == HitResult.Type.MISS;
      }

      if (Baritone.settings().elytraRenderRaytraces.value) {
         (local4_4_m0397394298b99b03 ? this.clearLines : this.blockedLines).add(new Pair<>(arg0_m0397394298b99b03, arg1_m0397394298b99b03));
      }

      return local4_4_m0397394298b99b03;
   }

   private static Vec3 step(Vec3 arg0_m63679e042665e724, Vec3 arg1_m63679e042665e724, float arg2_m63679e042665e724) {
      double local3_1_m63679e042665e724 = arg0_m63679e042665e724.x;
      double local5_2_m63679e042665e724 = arg0_m63679e042665e724.y;
      double local7_3_m63679e042665e724 = arg0_m63679e042665e724.z;
      float local9_4_m63679e042665e724 = arg2_m63679e042665e724 * (float) (Math.PI / 180.0);
      double local10_5_m63679e042665e724 = Math.sqrt(arg1_m63679e042665e724.x * arg1_m63679e042665e724.x + arg1_m63679e042665e724.z * arg1_m63679e042665e724.z);
      double local12_6_m63679e042665e724 = Math.sqrt(
         local3_1_m63679e042665e724 * local3_1_m63679e042665e724 + local7_3_m63679e042665e724 * local7_3_m63679e042665e724
      );
      double local14_7_m63679e042665e724 = arg1_m63679e042665e724.length();
      float local16_8_m63679e042665e724 = Mth.cos(local9_4_m63679e042665e724);
      local16_8_m63679e042665e724 = (float)(
         (double)local16_8_m63679e042665e724 * local16_8_m63679e042665e724 * Math.min(1.0, local14_7_m63679e042665e724 / 0.4)
      );
      local5_2_m63679e042665e724 += -0.08 + local16_8_m63679e042665e724 * 0.06;
      if (local5_2_m63679e042665e724 < 0.0 && local10_5_m63679e042665e724 > 0.0) {
         double local17_9_m63679e042665e724 = local5_2_m63679e042665e724 * -0.1 * local16_8_m63679e042665e724;
         local5_2_m63679e042665e724 += local17_9_m63679e042665e724;
         local3_1_m63679e042665e724 += arg1_m63679e042665e724.x * local17_9_m63679e042665e724 / local10_5_m63679e042665e724;
         local7_3_m63679e042665e724 += arg1_m63679e042665e724.z * local17_9_m63679e042665e724 / local10_5_m63679e042665e724;
      }

      if (local9_4_m63679e042665e724 < 0.0F) {
         double local17_11_m63679e042665e724 = local12_6_m63679e042665e724 * -Mth.sin(local9_4_m63679e042665e724) * 0.04;
         local5_2_m63679e042665e724 += local17_11_m63679e042665e724 * 3.2;
         local3_1_m63679e042665e724 -= arg1_m63679e042665e724.x * local17_11_m63679e042665e724 / local10_5_m63679e042665e724;
         local7_3_m63679e042665e724 -= arg1_m63679e042665e724.z * local17_11_m63679e042665e724 / local10_5_m63679e042665e724;
      }

      if (local10_5_m63679e042665e724 > 0.0) {
         local3_1_m63679e042665e724 += (arg1_m63679e042665e724.x / local10_5_m63679e042665e724 * local12_6_m63679e042665e724 - local3_1_m63679e042665e724)
            * 0.1;
         local7_3_m63679e042665e724 += (arg1_m63679e042665e724.z / local10_5_m63679e042665e724 * local12_6_m63679e042665e724 - local7_3_m63679e042665e724)
            * 0.1;
      }

      local3_1_m63679e042665e724 *= 0.99F;
      local5_2_m63679e042665e724 *= 0.98F;
      local7_3_m63679e042665e724 *= 0.99F;
      return new Vec3(local3_1_m63679e042665e724, local5_2_m63679e042665e724, local7_3_m63679e042665e724);
   }

   public ElytraBehavior(Baritone arg0_ma7c369f66c199f07, ElytraProcess arg1_ma7c369f66c199f07, BlockPos arg2_ma7c369f66c199f07, boolean arg3_ma7c369f66c199f07) {
      this.baritone = arg0_ma7c369f66c199f07;
      this.ctx = arg0_ma7c369f66c199f07.getPlayerContext();
      this.clearLines = new CopyOnWriteArrayList<>();
      this.blockedLines = new CopyOnWriteArrayList<>();
      this.pathManager = new ElytraBehavior.PathManager();
      this.process = arg1_ma7c369f66c199f07;
      this.destination = new BetterBlockPos(arg2_ma7c369f66c199f07);
      this.appendDestination = arg3_ma7c369f66c199f07;
      this.solverExecutor = Executors.newSingleThreadExecutor();
      this.nextTickBoostCounter = new int[2];
      this.context = new NetherPathfinderContext(Baritone.settings().elytraNetherSeed.value);
      this.boi = new BlockStateOctreeInterface(this.context);
   }

   private void trySwapElytra() {
      if (Baritone.settings().elytraAutoSwap.value && this.invTransactionQueue.isEmpty()) {
         ItemStack local1_3_mc22629449d4f06d3 = this.ctx.player().getItemBySlot(EquipmentSlot.CHEST);
         if (local1_3_mc22629449d4f06d3.getItem() == Items.ELYTRA
            && local1_3_mc22629449d4f06d3.getMaxDamage() - local1_3_mc22629449d4f06d3.getDamageValue() <= Baritone.settings().elytraMinimumDurability.value) {
            int local2_6_mc22629449d4f06d3 = this.findGoodElytra();
            if (local2_6_mc22629449d4f06d3 != -1) {
               int local3_7_mc22629449d4f06d3 = 6;
               int local4_10_mc22629449d4f06d3 = local2_6_mc22629449d4f06d3 < 9 ? local2_6_mc22629449d4f06d3 + 36 : local2_6_mc22629449d4f06d3;
               this.queueWindowClick(this.ctx.player().inventoryMenu.containerId, local4_10_mc22629449d4f06d3, 0, ClickType.PICKUP);
               this.queueWindowClick(this.ctx.player().inventoryMenu.containerId, 6, 0, ClickType.PICKUP);
               this.queueWindowClick(this.ctx.player().inventoryMenu.containerId, local4_10_mc22629449d4f06d3, 0, ClickType.PICKUP);
            }
         }
      }
   }

   private void onTick0() {
      this.pendingSolution = null;
      if (this.solver != null) {
         try {
            this.pendingSolution = this.solver.get();
         } catch (Exception var5) {
         } finally {
            this.solver = null;
         }
      }

      this.tickInventoryTransactions();
      if (this.remainingFireworkTicks > 0) {
         this.remainingFireworkTicks--;
      }

      if (this.remainingSetBackTicks > 0) {
         this.remainingSetBackTicks--;
      }

      if (!this.getAttachedFirework().isPresent()) {
         this.minimumBoostTicks = 0;
      }

      this.clearLines.clear();
      this.blockedLines.clear();
      this.visiblePath = null;
      this.simulationLine = null;
      this.aimPos = null;
      List<BetterBlockPos> local1_9_mb3411adfc888b223 = this.pathManager.getPath();
      if (!local1_9_mb3411adfc888b223.isEmpty()) {
         if (this.destination == null) {
            this.pathManager.clear();
         } else {
            this.bsi = new BlockStateInterface(this.ctx);
            this.pathManager.tick();
            int local2_12_mb3411adfc888b223 = this.pathManager.getNear();
            this.visiblePath = local1_9_mb3411adfc888b223.subList(
               Math.max(local2_12_mb3411adfc888b223 - 30, 0), Math.min(local2_12_mb3411adfc888b223 + 100, local1_9_mb3411adfc888b223.size())
            );
         }
      }
   }

   void logVerbose(String arg0_m8b5d88f6b9de5a23) {
      if (Baritone.settings().elytraChatSpam.value) {
         this.logDebug(arg0_m8b5d88f6b9de5a23);
      }
   }

   private Optional<FireworkRocketEntity> getAttachedFirework() {
      return this.ctx
         .entitiesStream()
         .filter(arg0_m5165d57817601e3f -> arg0_m5165d57817601e3f instanceof FireworkRocketEntity)
         .filter(arg0_mff42a671fbe2e8c4 -> Objects.equals(((IFireworkRocketEntity)arg0_mff42a671fbe2e8c4).getBoostedEntity(), this.ctx.player()))
         .map(arg0_m30bf68028ba28ce0 -> (FireworkRocketEntity)arg0_m30bf68028ba28ce0)
         .findFirst();
   }

   public static boolean isFireworks(ItemStack arg0_mbdc82deddc8b1f40) {
      if (arg0_mbdc82deddc8b1f40.getItem() != Items.FIREWORK_ROCKET) {
         return false;
      }

      Fireworks local1_2_mbdc82deddc8b1f40 = arg0_mbdc82deddc8b1f40.get(DataComponents.FIREWORKS);
      return local1_2_mbdc82deddc8b1f40 != null && local1_2_mbdc82deddc8b1f40.explosions().isEmpty();
   }

   private void tickUseFireworks(Vec3 arg0_m214a263a908da78f, Vec3 arg1_m214a263a908da78f, boolean arg2_m214a263a908da78f, boolean arg3_m214a263a908da78f) {
      if (this.remainingSetBackTicks > 0) {
         this.logDebug("waiting for elytraFireworkSetbackUseDelay: " + this.remainingSetBackTicks);
      } else if (!this.landingMode) {
         boolean local5_6_m214a263a908da78f = !Baritone.settings().elytraConserveFireworks.value
            || this.ctx.player().position().y < arg1_m214a263a908da78f.y + 5.0;
         double local6_9_m214a263a908da78f = new Vec3(
               this.ctx.player().getDeltaMovement().x,
               this.ctx.player().position().y < arg1_m214a263a908da78f.y
                  ? Math.max(0.0, this.ctx.player().getDeltaMovement().y)
                  : this.ctx.player().getDeltaMovement().y,
               this.ctx.player().getDeltaMovement().z
            )
            .lengthSqr();
         double local8_10_m214a263a908da78f = Baritone.settings().elytraFireworkSpeed.value;
         if (this.remainingFireworkTicks <= 0
            && (
               arg3_m214a263a908da78f
                  || !arg2_m214a263a908da78f
                     && local5_6_m214a263a908da78f
                     && (
                        this.ctx.player().position().y < arg1_m214a263a908da78f.y - 5.0
                           || arg0_m214a263a908da78f.distanceTo(
                                 new Vec3(arg1_m214a263a908da78f.x + 0.5, this.ctx.player().position().y, arg1_m214a263a908da78f.z + 0.5)
                              )
                              > 5.0
                     )
                     && local6_9_m214a263a908da78f < local8_10_m214a263a908da78f * local8_10_m214a263a908da78f
            )) {
            if (!this.baritone.getInventoryBehavior().throwaway(true, ElytraBehavior::isBoostingFireworks)
               && !this.baritone.getInventoryBehavior().throwaway(true, ElytraBehavior::isFireworks)) {
               this.logDirect("no fireworks");
               return;
            }

            this.logVerbose("attempting to use firework" + (arg3_m214a263a908da78f ? " (forced)" : ""));
            this.ctx.playerController().processRightClick(this.ctx.player(), this.ctx.world(), InteractionHand.MAIN_HAND);
            this.minimumBoostTicks = 10 * (1 + getFireworkBoost(this.ctx.player().getItemInHand(InteractionHand.MAIN_HAND)).orElse(0));
            this.remainingFireworkTicks = 10;
            this.deployedFireworkLastTick = true;
         }
      }
   }

   private void tickInventoryTransactions() {
      if (this.invTickCountdown <= 0) {
         Runnable local1_1_md11a4002803776f4 = this.invTransactionQueue.poll();
         if (local1_1_md11a4002803776f4 != null) {
            local1_1_md11a4002803776f4.run();
            this.invTickCountdown = Baritone.settings().ticksBetweenInventoryMoves.value;
         }
      }

      if (this.invTickCountdown > 0) {
         this.invTickCountdown--;
      }
   }

   private void queueWindowClick(int arg0_medb38f5127ee3daa, int arg1_medb38f5127ee3daa, int arg2_medb38f5127ee3daa, ClickType arg3_medb38f5127ee3daa) {
      this.invTransactionQueue
         .add(
            () -> this.ctx
               .playerController()
               .windowClick(arg0_medb38f5127ee3daa, arg1_medb38f5127ee3daa, arg2_medb38f5127ee3daa, arg3_medb38f5127ee3daa, this.ctx.player())
         );
   }

   private ElytraBehavior.PitchResult solvePitch(
      ElytraBehavior.SolverContext arg0_mfd0498146880b98a,
      Vec3 arg1_mfd0498146880b98a,
      int arg2_mfd0498146880b98a,
      FloatIterator arg3_mfd0498146880b98a,
      int arg4_mfd0498146880b98a,
      int arg5_mfd0498146880b98a,
      int arg6_mfd0498146880b98a
   ) {
      Vec3 local8_1_mfd0498146880b98a = arg1_mfd0498146880b98a.subtract(arg0_mfd0498146880b98a.start);
      Vec3 local9_2_mfd0498146880b98a = local8_1_mfd0498146880b98a.normalize();
      Deque<ElytraBehavior.PitchResult> local10_3_mfd0498146880b98a = new ArrayDeque<>();

      while (arg3_mfd0498146880b98a.hasNext()) {
         float local11_4_mfd0498146880b98a = arg3_mfd0498146880b98a.nextFloat();
         List<Vec3> local12_5_mfd0498146880b98a = this.simulate(
            arg0_mfd0498146880b98a,
            local8_1_mfd0498146880b98a,
            local11_4_mfd0498146880b98a,
            arg4_mfd0498146880b98a,
            arg5_mfd0498146880b98a,
            arg6_mfd0498146880b98a
         );
         if (local12_5_mfd0498146880b98a != null) {
            Vec3 local13_7_mfd0498146880b98a = local12_5_mfd0498146880b98a.get(local12_5_mfd0498146880b98a.size() - 1);
            double local14_8_mfd0498146880b98a = local9_2_mfd0498146880b98a.dot(local13_7_mfd0498146880b98a.normalize());
            if (this.landingMode) {
               local14_8_mfd0498146880b98a = -local8_1_mfd0498146880b98a.subtract(local13_7_mfd0498146880b98a).length();
            }

            ElytraBehavior.PitchResult local16_10_mfd0498146880b98a = local10_3_mfd0498146880b98a.peek();
            if (local16_10_mfd0498146880b98a == null || local14_8_mfd0498146880b98a > local16_10_mfd0498146880b98a.dot) {
               local10_3_mfd0498146880b98a.push(
                  new ElytraBehavior.PitchResult(local11_4_mfd0498146880b98a, local14_8_mfd0498146880b98a, local12_5_mfd0498146880b98a)
               );
            }
         }
      }

      java.util.Iterator<baritone.process.elytra.ElytraBehavior.PitchResult> var17 = local10_3_mfd0498146880b98a.iterator();

      ElytraBehavior.PitchResult local12_15_mfd0498146880b98a;
      label40:
      while (true) {
         if (!var17.hasNext()) {
            return null;
         }

         local12_15_mfd0498146880b98a = (ElytraBehavior.PitchResult)var17.next();
         if (arg2_mfd0498146880b98a < 2) {
            int local13_16_mfd0498146880b98a = local12_15_mfd0498146880b98a.steps.size() - 1;

            while (true) {
               if (local13_16_mfd0498146880b98a < 1) {
                  break label40;
               }

               if (!this.clearView(
                  arg0_mfd0498146880b98a.start.add(local12_15_mfd0498146880b98a.steps.get(local13_16_mfd0498146880b98a)),
                  arg1_mfd0498146880b98a,
                  arg0_mfd0498146880b98a.ignoreLava
               )) {
                  break;
               }

               local13_16_mfd0498146880b98a--;
            }
         } else {
            if (!this.clearView(
               arg0_mfd0498146880b98a.start.add(local12_15_mfd0498146880b98a.steps.get(local12_15_mfd0498146880b98a.steps.size() - 1)),
               arg1_mfd0498146880b98a,
               arg0_mfd0498146880b98a.ignoreLava
            )) {
               continue;
            }
            break;
         }
      }

      this.simulationLine = local12_15_mfd0498146880b98a.steps;
      return local12_15_mfd0498146880b98a;
   }

   public void repackChunks() {
      ChunkSource local1_1_mc4f4849e0a6dd7c5 = this.ctx.world().getChunkSource();
      BetterBlockPos local2_2_mc4f4849e0a6dd7c5 = this.ctx.playerFeet();
      int local3_3_mc4f4849e0a6dd7c5 = local2_2_mc4f4849e0a6dd7c5.getX() >> 4;
      int local4_4_mc4f4849e0a6dd7c5 = local2_2_mc4f4849e0a6dd7c5.getZ() >> 4;
      int local5_5_mc4f4849e0a6dd7c5 = local3_3_mc4f4849e0a6dd7c5 - 40;
      int local6_6_mc4f4849e0a6dd7c5 = local4_4_mc4f4849e0a6dd7c5 - 40;
      int local7_7_mc4f4849e0a6dd7c5 = local3_3_mc4f4849e0a6dd7c5 + 40;
      int local8_8_mc4f4849e0a6dd7c5 = local4_4_mc4f4849e0a6dd7c5 + 40;

      for (int local9_9_mc4f4849e0a6dd7c5 = local5_5_mc4f4849e0a6dd7c5; local9_9_mc4f4849e0a6dd7c5 <= local7_7_mc4f4849e0a6dd7c5; local9_9_mc4f4849e0a6dd7c5++) {
         for (int local10_10_mc4f4849e0a6dd7c5 = local6_6_mc4f4849e0a6dd7c5;
            local10_10_mc4f4849e0a6dd7c5 <= local8_8_mc4f4849e0a6dd7c5;
            local10_10_mc4f4849e0a6dd7c5++
         ) {
            LevelChunk local11_11_mc4f4849e0a6dd7c5 = local1_1_mc4f4849e0a6dd7c5.getChunk(local9_9_mc4f4849e0a6dd7c5, local10_10_mc4f4849e0a6dd7c5, false);
            if (local11_11_mc4f4849e0a6dd7c5 != null && !local11_11_mc4f4849e0a6dd7c5.isEmpty()) {
               this.context.queueForPacking(local11_11_mc4f4849e0a6dd7c5);
            }
         }
      }
   }

   private List<Vec3> simulate(
      ElytraBehavior.SolverContext arg0_m12957bc67e4230d8,
      Vec3 arg1_m12957bc67e4230d8,
      float arg2_m12957bc67e4230d8,
      int arg3_m12957bc67e4230d8,
      int arg4_m12957bc67e4230d8,
      int arg5_m12957bc67e4230d8
   ) {
      ITickableAimProcessor local7_1_m12957bc67e4230d8 = arg0_m12957bc67e4230d8.aimProcessor.fork();
      Vec3 local8_2_m12957bc67e4230d8 = arg1_m12957bc67e4230d8;
      Vec3 local9_3_m12957bc67e4230d8 = arg0_m12957bc67e4230d8.motion;
      AABB local10_4_m12957bc67e4230d8 = arg0_m12957bc67e4230d8.boundingBox;
      List<Vec3> local11_5_m12957bc67e4230d8 = new ArrayList<>(arg3_m12957bc67e4230d8 + 1);
      local11_5_m12957bc67e4230d8.add(Vec3.ZERO);
      int local12_6_m12957bc67e4230d8 = arg4_m12957bc67e4230d8;

      for (int local13_7_m12957bc67e4230d8 = 0; local13_7_m12957bc67e4230d8 < arg3_m12957bc67e4230d8; local13_7_m12957bc67e4230d8++) {
         double local14_8_m12957bc67e4230d8 = local10_4_m12957bc67e4230d8.minX + (local10_4_m12957bc67e4230d8.maxX - local10_4_m12957bc67e4230d8.minX) * 0.5;
         double local16_9_m12957bc67e4230d8 = local10_4_m12957bc67e4230d8.minZ + (local10_4_m12957bc67e4230d8.maxZ - local10_4_m12957bc67e4230d8.minZ) * 0.5;
         if (local8_2_m12957bc67e4230d8.lengthSqr() < 1.0) {
            break;
         }

         Rotation local18_11_m12957bc67e4230d8 = local7_1_m12957bc67e4230d8.nextRotation(
            RotationUtils.calcRotationFromVec3d(Vec3.ZERO, local8_2_m12957bc67e4230d8, this.ctx.playerRotations()).withPitch(arg2_m12957bc67e4230d8)
         );
         Vec3 local19_12_m12957bc67e4230d8 = RotationUtils.calcLookDirectionFromRotation(local18_11_m12957bc67e4230d8);
         local9_3_m12957bc67e4230d8 = step(local9_3_m12957bc67e4230d8, local19_12_m12957bc67e4230d8, local18_11_m12957bc67e4230d8.getPitch());
         local8_2_m12957bc67e4230d8 = local8_2_m12957bc67e4230d8.subtract(local9_3_m12957bc67e4230d8);
         AABB local20_13_m12957bc67e4230d8 = local10_4_m12957bc67e4230d8.inflate(
               local9_3_m12957bc67e4230d8.x, local9_3_m12957bc67e4230d8.y, local9_3_m12957bc67e4230d8.z
            )
            .inflate(0.01);
         int local21_14_m12957bc67e4230d8 = BaritoneMath.fastFloor(local20_13_m12957bc67e4230d8.minX);
         int local22_15_m12957bc67e4230d8 = BaritoneMath.fastCeil(local20_13_m12957bc67e4230d8.maxX);
         int local23_16_m12957bc67e4230d8 = BaritoneMath.fastFloor(local20_13_m12957bc67e4230d8.minY);
         int local24_17_m12957bc67e4230d8 = BaritoneMath.fastCeil(local20_13_m12957bc67e4230d8.maxY);
         int local25_18_m12957bc67e4230d8 = BaritoneMath.fastFloor(local20_13_m12957bc67e4230d8.minZ);
         int local26_19_m12957bc67e4230d8 = BaritoneMath.fastCeil(local20_13_m12957bc67e4230d8.maxZ);

         for (int local27_20_m12957bc67e4230d8 = local21_14_m12957bc67e4230d8;
            local27_20_m12957bc67e4230d8 < local22_15_m12957bc67e4230d8;
            local27_20_m12957bc67e4230d8++
         ) {
            for (int local28_21_m12957bc67e4230d8 = local23_16_m12957bc67e4230d8;
               local28_21_m12957bc67e4230d8 < local24_17_m12957bc67e4230d8;
               local28_21_m12957bc67e4230d8++
            ) {
               for (int local29_22_m12957bc67e4230d8 = local25_18_m12957bc67e4230d8;
                  local29_22_m12957bc67e4230d8 < local26_19_m12957bc67e4230d8;
                  local29_22_m12957bc67e4230d8++
               ) {
                  if (!this.passable(
                     local27_20_m12957bc67e4230d8, local28_21_m12957bc67e4230d8, local29_22_m12957bc67e4230d8, arg0_m12957bc67e4230d8.ignoreLava
                  )) {
                     return null;
                  }
               }
            }
         }

         local10_4_m12957bc67e4230d8 = local10_4_m12957bc67e4230d8.move(local9_3_m12957bc67e4230d8);
         local11_5_m12957bc67e4230d8.add(local11_5_m12957bc67e4230d8.get(local11_5_m12957bc67e4230d8.size() - 1).add(local9_3_m12957bc67e4230d8));
         if (local13_7_m12957bc67e4230d8 >= arg5_m12957bc67e4230d8 && local12_6_m12957bc67e4230d8-- > 0) {
            local9_3_m12957bc67e4230d8 = local9_3_m12957bc67e4230d8.add(
               local19_12_m12957bc67e4230d8.x * 0.1 + (local19_12_m12957bc67e4230d8.x * 1.5 - local9_3_m12957bc67e4230d8.x) * 0.5,
               local19_12_m12957bc67e4230d8.y * 0.1 + (local19_12_m12957bc67e4230d8.y * 1.5 - local9_3_m12957bc67e4230d8.y) * 0.5,
               local19_12_m12957bc67e4230d8.z * 0.1 + (local19_12_m12957bc67e4230d8.z * 1.5 - local9_3_m12957bc67e4230d8.z) * 0.5
            );
         }
      }

      return local11_5_m12957bc67e4230d8;
   }

   private static final class FireworkBoost {
      private final Integer fireworkTicksExisted;
      private final int minimumBoostTicks;
      private final int maximumBoostTicks;

      public FireworkBoost(Integer arg0_m41e066df0a45e84f, int arg1_m41e066df0a45e84f) {
         this.fireworkTicksExisted = arg0_m41e066df0a45e84f;
         this.minimumBoostTicks = arg1_m41e066df0a45e84f;
         this.maximumBoostTicks = arg1_m41e066df0a45e84f + 11;
      }

      @Override
      public boolean equals(Object arg0_m39aeefbadb8b14a4) {
         if (this == arg0_m39aeefbadb8b14a4) {
            return true;
         } else if (arg0_m39aeefbadb8b14a4 != null && arg0_m39aeefbadb8b14a4.getClass() == ElytraBehavior.FireworkBoost.class) {
            ElytraBehavior.FireworkBoost local2_4_m39aeefbadb8b14a4 = (ElytraBehavior.FireworkBoost)arg0_m39aeefbadb8b14a4;
            return !this.isBoosted() && !local2_4_m39aeefbadb8b14a4.isBoosted()
               ? true
               : Objects.equals(this.fireworkTicksExisted, local2_4_m39aeefbadb8b14a4.fireworkTicksExisted)
                  && this.minimumBoostTicks == local2_4_m39aeefbadb8b14a4.minimumBoostTicks
                  && this.maximumBoostTicks == local2_4_m39aeefbadb8b14a4.maximumBoostTicks;
         } else {
            return false;
         }
      }

      public int getGuaranteedBoostTicks() {
         return this.isBoosted() ? Math.max(0, this.minimumBoostTicks - this.fireworkTicksExisted) : 0;
      }

      public int getMaximumBoostTicks() {
         return this.isBoosted() ? Math.max(0, this.maximumBoostTicks - this.fireworkTicksExisted) : 0;
      }

      public boolean isBoosted() {
         return this.fireworkTicksExisted != null;
      }
   }

   @FunctionalInterface
   private interface IntTriFunction<T> {
      T apply(int var1, int var2, int var3);
   }

   private static final class IntTriple {
      public final int first;
      public final int second;
      public final int third;

      public IntTriple(int arg0_mb311dd30bac19d3d, int arg1_mb311dd30bac19d3d, int arg2_mb311dd30bac19d3d) {
         this.first = arg0_mb311dd30bac19d3d;
         this.second = arg1_mb311dd30bac19d3d;
         this.third = arg2_mb311dd30bac19d3d;
      }
   }

   public final class PathManager {
      public NetherPath path;
      private boolean completePath;
      private boolean recalculating;
      private int maxPlayerNear;
      private int ticksNearUnchanged;
      private int playerNear;

      public CompletableFuture<Void> pathToDestination() {
         return this.pathToDestination(ElytraBehavior.this.ctx.playerFeet());
      }

      public NetherPath getPath() {
         return this.path;
      }

      public void pathNextSegment(int arg0_m100ea043bf9a8731) {
         if (!this.recalculating) {
            this.recalculating = true;
            List<BetterBlockPos> local2_2_m100ea043bf9a8731 = this.path.subList(0, arg0_m100ea043bf9a8731 + 1);
            long local3_3_m100ea043bf9a8731 = System.nanoTime();
            BetterBlockPos local5_4_m100ea043bf9a8731 = this.path.get(arg0_m100ea043bf9a8731);
            this.path0(
                  local5_4_m100ea043bf9a8731,
                  ElytraBehavior.this.destination,
                  arg1_mbd6f56b2ba23b15a -> arg1_mbd6f56b2ba23b15a.prepend(local2_2_m100ea043bf9a8731.stream())
               )
               .thenRun(
                  () -> {
                     int local4_1_m98110be35c408ead = this.path.size() - local2_2_m100ea043bf9a8731.size() - 1;
                     double local5_2_m98110be35c408ead = this.path.get(0).distanceTo(this.path.get(local4_1_m98110be35c408ead));
                     if (this.completePath) {
                        ElytraBehavior.this.logVerbose(
                           String.format(
                              "Computed path (%.1f blocks in %.4f seconds)",
                              local5_2_m98110be35c408ead,
                              (System.nanoTime() - local3_3_m100ea043bf9a8731) / 1.0E9
                           )
                        );
                     } else {
                        ElytraBehavior.this.logVerbose(
                           String.format(
                              "Computed segment (Next %.1f blocks in %.4f seconds)",
                              local5_2_m98110be35c408ead,
                              (System.nanoTime() - local3_3_m100ea043bf9a8731) / 1.0E9
                           )
                        );
                     }
                  }
               )
               .whenComplete(
                  (arg1_me297bfb7fca45911, arg2_me297bfb7fca45911) -> {
                     this.recalculating = false;
                     if (arg2_me297bfb7fca45911 != null) {
                        Throwable local4_1_me297bfb7fca45911 = arg2_me297bfb7fca45911.getCause();
                        if (local4_1_me297bfb7fca45911 instanceof PathCalculationException) {
                           ElytraBehavior.this.logDirect("Failed to compute next segment");
                           if (ElytraBehavior.this.ctx.player().distanceToSqr(local5_4_m100ea043bf9a8731.getCenter()) < 256.0) {
                              ElytraBehavior.this.logVerbose(
                                 "Player is near the segment start, therefore repeating this calculation is pointless. Marking as complete"
                              );
                              this.completePath = true;
                           }
                        } else {
                           ElytraBehavior.this.logUnhandledException(local4_1_me297bfb7fca45911);
                        }
                     }
                  }
               );
         }
      }

      public void clear() {
         this.path = NetherPath.emptyPath();
         this.completePath = true;
         this.recalculating = false;
         this.playerNear = 0;
         this.ticksNearUnchanged = 0;
         this.maxPlayerNear = 0;
      }

      private void attemptNextSegment() {
         if (!this.recalculating) {
            int local1_2_m9379c2cdfd44c064 = this.path.size() - 1;
            if (!this.completePath && ElytraBehavior.this.ctx.world().isLoaded(this.path.get(local1_2_m9379c2cdfd44c064))) {
               this.pathNextSegment(local1_2_m9379c2cdfd44c064);
            }
         }
      }

      private void pathfindAroundObstacles() {
         if (!this.recalculating) {
            int local1_2_m5cd569322a78c26d = this.playerNear;
            int local2_3_m5cd569322a78c26d = this.playerNear;

            while (
               local2_3_m5cd569322a78c26d < this.path.size() && ElytraBehavior.this.context.hasChunk(new ChunkPos(this.path.get(local2_3_m5cd569322a78c26d)))
            ) {
               local2_3_m5cd569322a78c26d++;
            }

            if (local1_2_m5cd569322a78c26d < local2_3_m5cd569322a78c26d) {
               BetterBlockPos local3_6_m5cd569322a78c26d = this.path.get(local1_2_m5cd569322a78c26d);
               if (ElytraBehavior.this.passable(local3_6_m5cd569322a78c26d.x, local3_6_m5cd569322a78c26d.y, local3_6_m5cd569322a78c26d.z, false)) {
                  if (ElytraBehavior.this.process.state != ElytraProcess.State.LANDING && this.ticksNearUnchanged > 100) {
                     this.pathRecalcSegment(OptionalInt.of(local2_3_m5cd569322a78c26d - 1))
                        .thenRun(() -> ElytraBehavior.this.logVerbose("Recalculating segment, no progress in last 100 ticks"));
                     this.ticksNearUnchanged = 0;
                  } else {
                     boolean local4_9_m5cd569322a78c26d = false;

                     for (int local5_10_m5cd569322a78c26d = local1_2_m5cd569322a78c26d;
                        local5_10_m5cd569322a78c26d < local2_3_m5cd569322a78c26d - 1;
                        local5_10_m5cd569322a78c26d++
                     ) {
                        if (ElytraBehavior.this.clearView(ElytraBehavior.this.ctx.playerFeetAsVec(), this.path.getVec(local5_10_m5cd569322a78c26d), false)
                           || ElytraBehavior.this.clearView(ElytraBehavior.this.ctx.playerHead(), this.path.getVec(local5_10_m5cd569322a78c26d), false)) {
                           local4_9_m5cd569322a78c26d = true;
                        }

                        if (!ElytraBehavior.this.clearView(
                           this.path.getVec(local5_10_m5cd569322a78c26d), this.path.getVec(local5_10_m5cd569322a78c26d + 1), false
                        )) {
                           OptionalInt local6_13_m5cd569322a78c26d;
                           if (this.path.get(local2_3_m5cd569322a78c26d - 1).distanceSq(ElytraBehavior.this.destination)
                              < ElytraBehavior.this.ctx.playerFeet().distanceSq(ElytraBehavior.this.destination)) {
                              local6_13_m5cd569322a78c26d = OptionalInt.of(local2_3_m5cd569322a78c26d - 1);
                           } else {
                              local6_13_m5cd569322a78c26d = OptionalInt.empty();
                           }

                           BetterBlockPos local7_16_m5cd569322a78c26d = this.path.get(local5_10_m5cd569322a78c26d);
                           double local8_17_m5cd569322a78c26d = ElytraBehavior.this.ctx
                              .playerFeet()
                              .distanceTo(this.path.get(local6_13_m5cd569322a78c26d.orElse(this.path.size() - 1)));
                           long local10_18_m5cd569322a78c26d = System.nanoTime();
                           this.pathRecalcSegment(local6_13_m5cd569322a78c26d)
                              .thenRun(
                                 () -> ElytraBehavior.this.logVerbose(
                                    String.format(
                                       "Recalculated segment around path blockage near %s %s %s (next %.1f blocks in %.4f seconds)",
                                       SettingsUtil.maybeCensor(local7_16_m5cd569322a78c26d.x),
                                       SettingsUtil.maybeCensor(local7_16_m5cd569322a78c26d.y),
                                       SettingsUtil.maybeCensor(local7_16_m5cd569322a78c26d.z),
                                       local8_17_m5cd569322a78c26d,
                                       (System.nanoTime() - local10_18_m5cd569322a78c26d) / 1.0E9
                                    )
                                 )
                              );
                           return;
                        }
                     }

                     if (!local4_9_m5cd569322a78c26d
                        && local1_2_m5cd569322a78c26d < local2_3_m5cd569322a78c26d - 2
                        && ElytraBehavior.this.process.state != ElytraProcess.State.GET_TO_JUMP) {
                        this.pathRecalcSegment(OptionalInt.of(local2_3_m5cd569322a78c26d - 1))
                           .thenRun(() -> ElytraBehavior.this.logVerbose("Recalculated segment since no path points were visible"));
                     }
                  }
               }
            }
         }
      }

      public void updatePlayerNear() {
         if (!this.path.isEmpty()) {
            int local1_2_m7a11eacace5753c9 = this.playerNear;
            BetterBlockPos local2_3_m7a11eacace5753c9 = ElytraBehavior.this.ctx.playerFeet();

            for (int local3_4_m7a11eacace5753c9 = local1_2_m7a11eacace5753c9;
               local3_4_m7a11eacace5753c9 >= Math.max(local1_2_m7a11eacace5753c9 - 1000, 0);
               local3_4_m7a11eacace5753c9 -= 10
            ) {
               if (this.path.get(local3_4_m7a11eacace5753c9).distanceSq(local2_3_m7a11eacace5753c9)
                  < this.path.get(local1_2_m7a11eacace5753c9).distanceSq(local2_3_m7a11eacace5753c9)) {
                  local1_2_m7a11eacace5753c9 = local3_4_m7a11eacace5753c9;
               }
            }

            for (int local3_7_m7a11eacace5753c9 = local1_2_m7a11eacace5753c9;
               local3_7_m7a11eacace5753c9 < Math.min(local1_2_m7a11eacace5753c9 + 1000, this.path.size());
               local3_7_m7a11eacace5753c9 += 10
            ) {
               if (this.path.get(local3_7_m7a11eacace5753c9).distanceSq(local2_3_m7a11eacace5753c9)
                  < this.path.get(local1_2_m7a11eacace5753c9).distanceSq(local2_3_m7a11eacace5753c9)) {
                  local1_2_m7a11eacace5753c9 = local3_7_m7a11eacace5753c9;
               }
            }

            for (int local3_10_m7a11eacace5753c9 = local1_2_m7a11eacace5753c9;
               local3_10_m7a11eacace5753c9 >= Math.max(local1_2_m7a11eacace5753c9 - 50, 0);
               local3_10_m7a11eacace5753c9--
            ) {
               if (this.path.get(local3_10_m7a11eacace5753c9).distanceSq(local2_3_m7a11eacace5753c9)
                  < this.path.get(local1_2_m7a11eacace5753c9).distanceSq(local2_3_m7a11eacace5753c9)) {
                  local1_2_m7a11eacace5753c9 = local3_10_m7a11eacace5753c9;
               }
            }

            for (int local3_13_m7a11eacace5753c9 = local1_2_m7a11eacace5753c9;
               local3_13_m7a11eacace5753c9 < Math.min(local1_2_m7a11eacace5753c9 + 50, this.path.size());
               local3_13_m7a11eacace5753c9++
            ) {
               if (this.path.get(local3_13_m7a11eacace5753c9).distanceSq(local2_3_m7a11eacace5753c9)
                  < this.path.get(local1_2_m7a11eacace5753c9).distanceSq(local2_3_m7a11eacace5753c9)) {
                  local1_2_m7a11eacace5753c9 = local3_13_m7a11eacace5753c9;
               }
            }

            this.playerNear = local1_2_m7a11eacace5753c9;
         }
      }

      public CompletableFuture<Void> pathToDestination(BlockPos arg0_m52603e0c467e1716) {
         long local2_1_m52603e0c467e1716 = System.nanoTime();
         return this.path0(arg0_m52603e0c467e1716, ElytraBehavior.this.destination, UnaryOperator.identity())
            .thenRun(
               () -> {
                  double local3_1_mab5a220e3dd964eb = this.path.get(0).distanceTo(this.path.get(this.path.size() - 1));
                  if (this.completePath) {
                     ElytraBehavior.this.logVerbose(
                        String.format(
                           "Computed path (%.1f blocks in %.4f seconds)", local3_1_mab5a220e3dd964eb, (System.nanoTime() - local2_1_m52603e0c467e1716) / 1.0E9
                        )
                     );
                  } else {
                     ElytraBehavior.this.logVerbose(
                        String.format(
                           "Computed segment (Next %.1f blocks in %.4f seconds)",
                           local3_1_mab5a220e3dd964eb,
                           (System.nanoTime() - local2_1_m52603e0c467e1716) / 1.0E9
                        )
                     );
                  }
               }
            )
            .whenComplete((arg0_mf6010cb79212c5ac, arg1_mf6010cb79212c5ac) -> {
               this.recalculating = false;
               if (arg1_mf6010cb79212c5ac != null) {
                  Throwable local3_1_mf6010cb79212c5ac = arg1_mf6010cb79212c5ac.getCause();
                  if (local3_1_mf6010cb79212c5ac instanceof PathCalculationException) {
                     ElytraBehavior.this.logDirect("Failed to compute path to destination");
                  } else {
                     ElytraBehavior.this.logUnhandledException(local3_1_mf6010cb79212c5ac);
                  }
               }
            });
      }

      private CompletableFuture<Void> path0(
         BlockPos arg0_m7911b6e90462ce33, BlockPos arg1_m7911b6e90462ce33, UnaryOperator<UnpackedSegment> arg2_m7911b6e90462ce33
      ) {
         return ElytraBehavior.this.context
            .pathFindAsync(arg0_m7911b6e90462ce33, arg1_m7911b6e90462ce33)
            .thenApply(UnpackedSegment::from)
            .thenApply(arg2_m7911b6e90462ce33)
            .thenAcceptAsync(this::setPath, ElytraBehavior.this.ctx.minecraft()::execute);
      }

      private void setPath(UnpackedSegment arg0_m0d8ebcab4f100463) {
         List<BetterBlockPos> local2_1_m0d8ebcab4f100463 = arg0_m0d8ebcab4f100463.collect();
         if (ElytraBehavior.this.appendDestination) {
            BlockPos local3_2_m0d8ebcab4f100463 = ElytraBehavior.this.destination;
            BlockPos local4_5_m0d8ebcab4f100463 = !local2_1_m0d8ebcab4f100463.isEmpty()
               ? local2_1_m0d8ebcab4f100463.get(local2_1_m0d8ebcab4f100463.size() - 1)
               : null;
            if (local4_5_m0d8ebcab4f100463 != null
               && ElytraBehavior.this.clearView(Vec3.atLowerCornerOf(local3_2_m0d8ebcab4f100463), Vec3.atLowerCornerOf(local4_5_m0d8ebcab4f100463), false)) {
               local2_1_m0d8ebcab4f100463.add(new BetterBlockPos(local3_2_m0d8ebcab4f100463));
            } else {
               ElytraBehavior.this.logDirect("unable to land at " + ElytraBehavior.this.destination);
               ElytraBehavior.this.process.landingSpotIsBad(new BetterBlockPos(ElytraBehavior.this.destination));
            }
         }

         this.path = new NetherPath(local2_1_m0d8ebcab4f100463);
         this.completePath = arg0_m0d8ebcab4f100463.isFinished();
         this.playerNear = 0;
         this.ticksNearUnchanged = 0;
         this.maxPlayerNear = 0;
      }

      public PathManager() {
         this.clear();
      }

      public CompletableFuture<Void> pathRecalcSegment(OptionalInt arg0_mf6ec1cb02f746aa0) {
         if (this.recalculating) {
            throw new IllegalStateException("already recalculating");
         }

         this.recalculating = true;
         List<BetterBlockPos> local2_4_mf6ec1cb02f746aa0 = arg0_mf6ec1cb02f746aa0.isPresent()
            ? this.path.subList(arg0_mf6ec1cb02f746aa0.getAsInt() + 1, this.path.size())
            : Collections.emptyList();
         boolean local3_5_mf6ec1cb02f746aa0 = this.completePath;
         return this.path0(
               ElytraBehavior.this.ctx.playerFeet(),
               arg0_mf6ec1cb02f746aa0.isPresent() ? this.path.get(arg0_mf6ec1cb02f746aa0.getAsInt()) : ElytraBehavior.this.destination,
               arg3_m341237412a68388d -> arg3_m341237412a68388d.append(
                  local2_4_mf6ec1cb02f746aa0.stream(), local3_5_mf6ec1cb02f746aa0 || arg3_m341237412a68388d.isFinished() && !arg0_mf6ec1cb02f746aa0.isPresent()
               )
            )
            .whenComplete((arg0_md7b00243e0be898d, arg1_md7b00243e0be898d) -> {
               this.recalculating = false;
               if (arg1_md7b00243e0be898d != null) {
                  Throwable local3_1_md7b00243e0be898d = arg1_md7b00243e0be898d.getCause();
                  if (local3_1_md7b00243e0be898d instanceof PathCalculationException) {
                     ElytraBehavior.this.logDirect("Failed to recompute segment");
                  } else {
                     ElytraBehavior.this.logUnhandledException(local3_1_md7b00243e0be898d);
                  }
               }
            });
      }

      public int getNear() {
         return this.playerNear;
      }

      public void tick() {
         this.updatePlayerNear();
         int local1_1_m76b8f9fefb5ec175 = this.maxPlayerNear;
         this.maxPlayerNear = Math.max(this.maxPlayerNear, this.playerNear);
         if (this.maxPlayerNear == local1_1_m76b8f9fefb5ec175 && ElytraBehavior.this.ctx.player().isFallFlying()) {
            this.ticksNearUnchanged++;
         } else {
            this.ticksNearUnchanged = 0;
         }

         this.pathfindAroundObstacles();
         this.attemptNextSegment();
      }

      public boolean isComplete() {
         return this.completePath;
      }
   }

   private static final class PitchResult {
      public final float pitch;
      public final double dot;
      public final List<Vec3> steps;

      public PitchResult(float arg0_mda4b1f57b7a10676, double arg1_mda4b1f57b7a10676, List<Vec3> arg2_mda4b1f57b7a10676) {
         this.pitch = arg0_mda4b1f57b7a10676;
         this.dot = arg1_mda4b1f57b7a10676;
         this.steps = arg2_mda4b1f57b7a10676;
      }
   }

   private static final class Solution {
      public final ElytraBehavior.SolverContext context;
      public final Rotation rotation;
      public final Vec3 goingTo;
      public final boolean solvedPitch;
      public final boolean forceUseFirework;

      public Solution(
         ElytraBehavior.SolverContext arg0_m3d55d285d636aaaa,
         Rotation arg1_m3d55d285d636aaaa,
         Vec3 arg2_m3d55d285d636aaaa,
         boolean arg3_m3d55d285d636aaaa,
         boolean arg4_m3d55d285d636aaaa
      ) {
         this.context = arg0_m3d55d285d636aaaa;
         this.rotation = arg1_m3d55d285d636aaaa;
         this.goingTo = arg2_m3d55d285d636aaaa;
         this.solvedPitch = arg3_m3d55d285d636aaaa;
         this.forceUseFirework = arg4_m3d55d285d636aaaa;
      }
   }

   private final class SolverContext {
      public final NetherPath path = ElytraBehavior.this.pathManager.getPath();
      public final int playerNear = ElytraBehavior.this.pathManager.getNear();
      public final Vec3 start = ElytraBehavior.this.ctx.playerFeetAsVec();
      public final Vec3 motion = ElytraBehavior.this.ctx.playerMotion();
      public final AABB boundingBox = ElytraBehavior.this.ctx.player().getBoundingBox();
      public final boolean ignoreLava = ElytraBehavior.this.ctx.player().isInLava();
      public final ElytraBehavior.FireworkBoost boost;
      public final IAimProcessor aimProcessor;

      public SolverContext(boolean arg1_m9379c716a1dffaac) {
         Integer local3_4_m9379c716a1dffaac;
         if (arg1_m9379c716a1dffaac && ElytraBehavior.this.deployedFireworkLastTick) {
            int[] local4_1_m9379c716a1dffaac = ElytraBehavior.this.nextTickBoostCounter;
            local3_4_m9379c716a1dffaac = local4_1_m9379c716a1dffaac[1] > local4_1_m9379c716a1dffaac[0] ? 0 : null;
         } else {
            local3_4_m9379c716a1dffaac = ElytraBehavior.this.getAttachedFirework().map(arg0_m5a68f36166b62cc8 -> arg0_m5a68f36166b62cc8.tickCount).orElse(null);
         }

         this.boost = new ElytraBehavior.FireworkBoost(local3_4_m9379c716a1dffaac, ElytraBehavior.this.minimumBoostTicks);
         ITickableAimProcessor local4_7_m9379c716a1dffaac = ElytraBehavior.this.baritone.getLookBehavior().getAimProcessor().fork();
         if (arg1_m9379c716a1dffaac) {
            local4_7_m9379c716a1dffaac.advance(1);
         }

         this.aimProcessor = local4_7_m9379c716a1dffaac;
      }

      @Override
      public boolean equals(Object arg0_m2d0780b80eb45706) {
         if (this == arg0_m2d0780b80eb45706) {
            return true;
         } else if (arg0_m2d0780b80eb45706 != null && arg0_m2d0780b80eb45706.getClass() == ElytraBehavior.SolverContext.class) {
            ElytraBehavior.SolverContext local2_4_m2d0780b80eb45706 = (ElytraBehavior.SolverContext)arg0_m2d0780b80eb45706;
            return this.path == local2_4_m2d0780b80eb45706.path
               && this.playerNear == local2_4_m2d0780b80eb45706.playerNear
               && Objects.equals(this.start, local2_4_m2d0780b80eb45706.start)
               && Objects.equals(this.motion, local2_4_m2d0780b80eb45706.motion)
               && Objects.equals(this.boundingBox, local2_4_m2d0780b80eb45706.boundingBox)
               && this.ignoreLava == local2_4_m2d0780b80eb45706.ignoreLava
               && Objects.equals(this.boost, local2_4_m2d0780b80eb45706.boost);
         } else {
            return false;
         }
      }
   }
}
