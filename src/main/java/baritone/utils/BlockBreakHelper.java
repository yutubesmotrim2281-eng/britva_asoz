package baritone.utils;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.Rotation;
import baritone.utils.accessor.IPlayerControllerMP;
import britva.client.bot.BotSessionManager;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import sg.BotDebugLog;

public final class BlockBreakHelper {
   private final IPlayerContext ctx;
   private boolean wasHitting;
   private int breakDelayTimer = 0;
   private BlockPos dbgBlock;
   private long dbgStart;
   private int dbgSwings;
   private long dbgClientTick = -1L;
   private int dbgRunsThisTick;
   private int dbgDoubleRuns;
   private int dbgSkippedTicks;
   private int dbgObservedTicks;
   private int dbgSlotDesync;
   private int dbgDelayBlocked;
   private static final int SLOT_SETTLE_TICKS = 2;
   private int lastSelectedSlot = -1;
   private int slotSettleTicks;
   private static final int GROUND_SETTLE_TICKS = 2;
   private boolean lastOnGround;
   private int groundStableTicks;
   private ResourceKey<Level> lastDimension;
   private int lastLevelIdentity;
   private boolean lastAlive = true;
   private final Map<BlockPos, Long> hopeless = new HashMap<>();
   private static final int HOPELESS_AFTER_ROLLBACKS = 3;
   private static final long HOPELESS_MS = 30000L;
   private float lastProgress;
   private BlockPos lastProgressPos;
   private long lastProgressLogAt;
   private static final int STICKY_BREAK_TICKS = 10;
   private int stickyLeft;
   private BlockPos stickyBlock;
   private static final int MAX_LOCK_TICKS = 20;
   private BlockPos lockedTarget;
   private Direction lockedFace;
   private int lockTicks;
   private long lastBrokenAt;
   private BlockPos lastBrokenPos;
   private static final long ROLLBACK_WINDOW_MS = 1500L;
   private static final int ROLLBACK_BACKOFF_TICKS = 4;
   private BlockPos rollbackPos;
   private int rollbackStreak;
   private static final double EDGE_MARGIN = 0.07;
   private static final int MAX_EDGE_SKIPS = 3;
   private int edgeSkips;
   private static final double EDGE_MARGIN_INSTANT = 0.2;
   private static final int MAX_EDGE_SKIPS_INSTANT = 8;
   private static final double EDGE_MARGIN_OVERHEAD = 0.25;
   private static final double AIM_SAFETY = 0.02;
   private static final float KEEP_BREAK_ABOVE = 0.5F;
   private final Random humanRand = new Random();
   private static final boolean INSTANT_JITTER = "true".equals(System.getProperty("exec.instantBreakJitter"));
   private final Map<BlockPos, BlockBreakHelper.Predicted> predicted = new HashMap<>();
   private static final long PREDICT_CHECK_MS = 2000L;
   private static final long PREDICT_KEEP_MS = 5000L;
   private double wallAnchorX;
   private double wallAnchorZ;
   private double wallPrevX;
   private double wallPrevZ;
   private double wallTravelled;
   private long wallStuckSince;
   private int wallRubberBands;
   private long wallPrevSinceRubber = Long.MAX_VALUE;
   private static final double WALL_MOVE_BLOCKS = 0.6;
   private static final double WALL_TRAVEL_BLOCKS = 1.5;
   private static final long WALL_STUCK_MS = 1500L;
   private static final int WALL_MIN_RUBBER = 3;
   private static final long MAX_SINGLE_BREAK_MS = 10000L;

   private void countRuns() {
      if (sg.BotDebugLog.isEnabled()) {
         long local1_2_m88a32412ed08f489;
         try {
            BotSessionManager.getInstance();
            local1_2_m88a32412ed08f489 = BotSessionManager.getTickCount();
         } catch (Throwable local3_4_m88a32412ed08f489) {
            return;
         }

         if (local1_2_m88a32412ed08f489 == this.dbgClientTick) {
            this.dbgRunsThisTick++;
            if (this.dbgRunsThisTick == 2) {
               this.dbgDoubleRuns++;
            }
         } else {
            if (this.dbgClientTick >= 0L) {
               this.dbgObservedTicks++;
               long local3_8_m88a32412ed08f489 = local1_2_m88a32412ed08f489 - this.dbgClientTick;
               if (local3_8_m88a32412ed08f489 > 1L) {
                  this.dbgSkippedTicks += (int)(local3_8_m88a32412ed08f489 - 1L);
               }
            }

            this.dbgClientTick = local1_2_m88a32412ed08f489;
            this.dbgRunsThisTick = 1;

            try {
               IPlayerControllerMP local3_11_m88a32412ed08f489 = this.ctx.minecraft().gameMode;
               if (local3_11_m88a32412ed08f489.getCarriedIndex() != this.ctx.player().getInventory().selected) {
                  this.dbgSlotDesync++;
               }

               if (local3_11_m88a32412ed08f489.getDestroyDelay() > 0) {
                  this.dbgDelayBlocked++;
               }
            } catch (Throwable var5) {
            }
         }
      }
   }

   BlockBreakHelper(IPlayerContext arg0_m9cbfb531fa98df0f) {
      this.ctx = arg0_m9cbfb531fa98df0f;
   }

   private void notePredictedBreak(
      BlockPos arg0_mc3e2088176be83a4, Block arg1_mc3e2088176be83a4, Direction arg2_mc3e2088176be83a4, double arg3_mc3e2088176be83a4
   ) {
      Rotation local6_1_mc3e2088176be83a4 = this.ctx.playerRotations();
      boolean local7_2_mc3e2088176be83a4 = false;

      try {
         local7_2_mc3e2088176be83a4 = arg1_mc3e2088176be83a4.defaultBlockState()
               .getDestroyProgress(this.ctx.player(), this.ctx.world(), arg0_mc3e2088176be83a4)
            >= 1.0F;
      } catch (Throwable var10) {
      }

      this.predicted
         .put(
            arg0_mc3e2088176be83a4.immutable(),
            new BlockBreakHelper.Predicted(
               System.currentTimeMillis(),
               arg1_mc3e2088176be83a4,
               local6_1_mc3e2088176be83a4 == null ? 0.0F : Mth.wrapDegrees(local6_1_mc3e2088176be83a4.getYaw()),
               local6_1_mc3e2088176be83a4 == null ? 0.0F : local6_1_mc3e2088176be83a4.getPitch(),
               arg2_mc3e2088176be83a4,
               arg3_mc3e2088176be83a4,
               this.ctx.player().onGround(),
               local7_2_mc3e2088176be83a4
            )
         );
      if (this.predicted.size() > 16) {
         long local8_13_mc3e2088176be83a4 = System.currentTimeMillis();
         this.predicted.entrySet().removeIf(arg1_m3672b56fd72d7070 -> local8_13_mc3e2088176be83a4 - arg1_m3672b56fd72d7070.getValue().at() > 2000L);
      }
   }

   private boolean groundNotSettled(BlockPos arg0_mb3829b41aa48c55a) {
      if (this.ctx.player() == null) {
         return false;
      }

      boolean local2_2_mb3829b41aa48c55a = this.ctx.player().onGround();
      if (local2_2_mb3829b41aa48c55a != this.lastOnGround) {
         this.lastOnGround = local2_2_mb3829b41aa48c55a;
         this.groundStableTicks = 0;
      } else if (this.groundStableTicks < 2) {
         this.groundStableTicks++;
      }

      if (!this.wasHitting && this.groundStableTicks < 2) {
         try {
            if (this.ctx.world().getBlockState(arg0_mb3829b41aa48c55a).getDestroyProgress(this.ctx.player(), this.ctx.world(), arg0_mb3829b41aa48c55a) < 1.0F) {
               return false;
            }
         } catch (Throwable local3_10_mb3829b41aa48c55a) {
            return false;
         }

         return Math.abs(this.ctx.player().getDeltaMovement().y) > 0.05;
      } else {
         return false;
      }
   }

   private boolean overhead(BlockHitResult arg0_m1b8ce6b1d985da51) {
      return arg0_m1b8ce6b1d985da51.getDirection() != Direction.DOWN
         ? false
         : arg0_m1b8ce6b1d985da51.getBlockPos().getY() >= Math.floor(this.ctx.player().getEyePosition(1.0F).y);
   }

   private static boolean instantBreak(IPlayerContext arg0_m13bdd7c420ee20ce, BlockPos arg1_m13bdd7c420ee20ce) {
      try {
         return arg0_m13bdd7c420ee20ce.world()
               .getBlockState(arg1_m13bdd7c420ee20ce)
               .getDestroyProgress(arg0_m13bdd7c420ee20ce.player(), arg0_m13bdd7c420ee20ce.world(), arg1_m13bdd7c420ee20ce)
            >= 1.0F;
      } catch (Throwable local2_4_m13bdd7c420ee20ce) {
         return false;
      }
   }

   private boolean isInstantBreak(BlockPos arg0_m9771b256d94a38e7) {
      return instantBreak(this.ctx, arg0_m9771b256d94a38e7);
   }

   private boolean isHopeless(BlockPos arg0_mbf3d5eef114a9cff) {
      Long local2_1_mbf3d5eef114a9cff = this.hopeless.get(arg0_mbf3d5eef114a9cff);
      if (local2_1_mbf3d5eef114a9cff == null) {
         return false;
      } else if (System.currentTimeMillis() > local2_1_mbf3d5eef114a9cff) {
         this.hopeless.remove(arg0_mbf3d5eef114a9cff);
         return false;
      } else {
         return true;
      }
   }

   private String who() {
      try {
         return this.ctx.player().getName().getString() + (BotSessionManager.getInstance().isContextSwapped() ? " [фон]" : " [экран]");
      } catch (Throwable local1_5_m46b6b8d2d6972e2d) {
         return "?";
      }
   }

   public boolean isBreaking() {
      return this.wasHitting;
   }

   public BlockPos lastRollbackPos() {
      return this.rollbackPos;
   }

   private static boolean tooClose(double arg0_m604b07bbcba23ef7, double arg1_m604b07bbcba23ef7) {
      return arg0_m604b07bbcba23ef7 < arg1_m604b07bbcba23ef7 || arg0_m604b07bbcba23ef7 > 1.0 - arg1_m604b07bbcba23ef7;
   }

   public static double safeAimRadius(IPlayerContext arg0_m37525c6985e5b629, BlockPos arg1_m37525c6985e5b629, Direction arg2_m37525c6985e5b629) {
      boolean local5_3_m37525c6985e5b629;
      try {
         local5_3_m37525c6985e5b629 = arg2_m37525c6985e5b629 == Direction.DOWN
            && arg1_m37525c6985e5b629.getY() >= Math.floor(arg0_m37525c6985e5b629.player().getEyePosition(1.0F).y);
      } catch (Throwable local6_5_m37525c6985e5b629) {
         local5_3_m37525c6985e5b629 = arg2_m37525c6985e5b629 == Direction.DOWN;
      }

      double local3_9_m37525c6985e5b629;
      if (local5_3_m37525c6985e5b629) {
         local3_9_m37525c6985e5b629 = 0.25;
      } else if (instantBreak(arg0_m37525c6985e5b629, arg1_m37525c6985e5b629)) {
         local3_9_m37525c6985e5b629 = 0.2;
      } else {
         local3_9_m37525c6985e5b629 = 0.07;
      }

      return Math.max(0.0, 0.5 - local3_9_m37525c6985e5b629 - 0.02);
   }

   private boolean settleAfterSlotChange() {
      if (this.ctx.player() == null) {
         return false;
      }

      int local1_2_m554a09909fb95d91 = this.ctx.player().getInventory().selected;
      if (local1_2_m554a09909fb95d91 != this.lastSelectedSlot) {
         this.lastSelectedSlot = local1_2_m554a09909fb95d91;
         this.slotSettleTicks = 2;
         this.ctx.playerController().syncHeldItem();
         sg.BotDebugLog.log("dig", "смена слота -> " + local1_2_m554a09909fb95d91 + " (" + this.ctx.player().getMainHandItem().getItem() + "), пауза 2 тика");
      }

      if (this.slotSettleTicks > 0) {
         this.slotSettleTicks--;
         if (!this.wasHitting) {
            return true;
         }
      }

      return false;
   }

   private void markHopeless(BlockPos arg0_m0bc0d1b7a6df4665) {
      if (this.hopeless.size() > 32) {
         long local2_1_m0bc0d1b7a6df4665 = System.currentTimeMillis();
         this.hopeless.entrySet().removeIf(arg1_me63975b8cc15872f -> local2_1_m0bc0d1b7a6df4665 > arg1_me63975b8cc15872f.getValue());
      }

      this.hopeless.put(arg0_m0bc0d1b7a6df4665.immutable(), System.currentTimeMillis() + 30000L);
      sg.BotDebugLog.log("dig", "блок " + arg0_m0bc0d1b7a6df4665 + " сервер не отдаёт 3 раз подряд — не трогаю его 30с и перестраиваю путь");
      this.lockedTarget = null;
      this.lockTicks = 0;
      this.wasHitting = false;

      try {
         if (BaritoneAPI.getProvider().getBaritoneForPlayer(this.ctx.player()) instanceof Baritone local3_5_m0bc0d1b7a6df4665) {
            local3_5_m0bc0d1b7a6df4665.getPathingBehavior().softCancelIfSafe();
         }
      } catch (Throwable var4) {
      }
   }

   private float startedProgress() {
      try {
         return this.ctx.minecraft().gameMode.getDestroyProgress();
      } catch (Throwable local1_3_md11656b8d19bf3d7) {
         return 0.0F;
      }
   }

   private void detectInvisibleWall() {
      LocalPlayer local1_1_mc300448007482121 = this.ctx.player();
      if (local1_1_mc300448007482121 != null && this.ctx.world() != null) {
         long local2_4_mc300448007482121 = System.currentTimeMillis();

         long local4_5_mc300448007482121;
         try {
            local4_5_mc300448007482121 = BotSessionManager.getInstance().getCurrentSessionTimeSinceJoinMillis();
         } catch (Throwable local6_7_mc300448007482121) {
            this.wallStuckSince = 0L;
            return;
         }

         if (local4_5_mc300448007482121 < this.wallPrevSinceRubber) {
            this.wallRubberBands++;
         }

         this.wallPrevSinceRubber = local4_5_mc300448007482121;
         double local6_10_mc300448007482121 = local1_1_mc300448007482121.getX() - this.wallPrevX;
         double local8_11_mc300448007482121 = local1_1_mc300448007482121.getZ() - this.wallPrevZ;
         this.wallPrevX = local1_1_mc300448007482121.getX();
         this.wallPrevZ = local1_1_mc300448007482121.getZ();
         double local10_12_mc300448007482121 = Math.sqrt(
            local6_10_mc300448007482121 * local6_10_mc300448007482121 + local8_11_mc300448007482121 * local8_11_mc300448007482121
         );
         if (local10_12_mc300448007482121 < 1.0) {
            this.wallTravelled += local10_12_mc300448007482121;
         }

         double local12_14_mc300448007482121 = local1_1_mc300448007482121.getX() - this.wallAnchorX;
         double local14_15_mc300448007482121 = local1_1_mc300448007482121.getZ() - this.wallAnchorZ;
         if (Math.sqrt(local12_14_mc300448007482121 * local12_14_mc300448007482121 + local14_15_mc300448007482121 * local14_15_mc300448007482121) > 0.6
            || this.wallTravelled > 1.5) {
            this.wallAnchorX = local1_1_mc300448007482121.getX();
            this.wallAnchorZ = local1_1_mc300448007482121.getZ();
            this.wallStuckSince = local2_4_mc300448007482121;
            this.wallRubberBands = 0;
            this.wallTravelled = 0.0;
         } else if (this.wallStuckSince == 0L) {
            this.wallStuckSince = local2_4_mc300448007482121;
         } else if (local2_4_mc300448007482121 - this.wallStuckSince >= 1500L && this.wallRubberBands >= 3) {
            int local16_21_mc300448007482121 = this.wallRubberBands;
            long local17_22_mc300448007482121 = local2_4_mc300448007482121 - this.wallStuckSince;
            this.wallStuckSince = local2_4_mc300448007482121;
            this.wallRubberBands = 0;
            this.wallTravelled = 0.0;
            sg.BotDebugLog.log(
               "dig",
               "НЕВИДИМАЯ СТЕНА: стоим "
                  + local17_22_mc300448007482121
                  + "мс, выкинуло "
                  + local16_21_mc300448007482121
                  + " раз — перестраиваю путь (мир не трогаю, его чинит ванильный ack)"
            );
            this.breakDelayTimer = 0;
            this.lockedTarget = null;
            this.lockTicks = 0;

            try {
               if (BaritoneAPI.getProvider().getBaritoneForPlayer(this.ctx.player()) instanceof Baritone local20_25_mc300448007482121) {
                  local20_25_mc300448007482121.getPathingBehavior().softCancelIfSafe();
               }
            } catch (Throwable var21) {
            }
         }
      } else {
         this.wallStuckSince = 0L;
      }
   }

   private void releaseAfterBreak() {
      this.lockedTarget = null;
      this.lockTicks = 0;
   }

   private void verifyPredictedBreaks() {
      if (!this.predicted.isEmpty() && this.ctx.world() != null) {
         long local1_3_mf522fb2d4ad20f4c = System.currentTimeMillis();
         Iterator<Entry<BlockPos, BlockBreakHelper.Predicted>> local3_4_mf522fb2d4ad20f4c = this.predicted.entrySet().iterator();

         while (local3_4_mf522fb2d4ad20f4c.hasNext()) {
            Entry<BlockPos, BlockBreakHelper.Predicted> local4_5_mf522fb2d4ad20f4c = local3_4_mf522fb2d4ad20f4c.next();
            if (local1_3_mf522fb2d4ad20f4c - local4_5_mf522fb2d4ad20f4c.getValue().at() > 5000L) {
               local3_4_mf522fb2d4ad20f4c.remove();
            } else if (local1_3_mf522fb2d4ad20f4c - local4_5_mf522fb2d4ad20f4c.getValue().at() <= 2000L) {
               BlockState local5_8_mf522fb2d4ad20f4c = this.ctx.world().getBlockState(local4_5_mf522fb2d4ad20f4c.getKey());
               if (!local5_8_mf522fb2d4ad20f4c.isAir() && local5_8_mf522fb2d4ad20f4c.getBlock() == local4_5_mf522fb2d4ad20f4c.getValue().block()) {
                  sg.BotDebugLog.log(
                     "dig",
                     String.format(
                        Locale.ROOT,
                        "сервер вернул блок %s как %s — наш слом НЕ принят (угол %.0f/%.0f, грань %s, мимо центра грани на %.2f, на_земле=%s мгновенный=%s), ломаю заново",
                        local4_5_mf522fb2d4ad20f4c.getKey(),
                        local5_8_mf522fb2d4ad20f4c.getBlock(),
                        local4_5_mf522fb2d4ad20f4c.getValue().yaw(),
                        local4_5_mf522fb2d4ad20f4c.getValue().pitch(),
                        local4_5_mf522fb2d4ad20f4c.getValue().face(),
                        local4_5_mf522fb2d4ad20f4c.getValue().offCenter(),
                        local4_5_mf522fb2d4ad20f4c.getValue().onGround(),
                        local4_5_mf522fb2d4ad20f4c.getValue().instant()
                     )
                  );
                  local3_4_mf522fb2d4ad20f4c.remove();
                  this.breakDelayTimer = 0;
                  this.lockedTarget = null;
                  this.lockTicks = 0;
                  boolean local6_11_mf522fb2d4ad20f4c = this.ctx
                        .player()
                        .getEyePosition(1.0F)
                        .distanceToSqr(Vec3.atCenterOf(local4_5_mf522fb2d4ad20f4c.getKey()))
                     > 16.0;
                  if (local6_11_mf522fb2d4ad20f4c) {
                     try {
                        if (BaritoneAPI.getProvider().getBaritoneForPlayer(this.ctx.player()) instanceof Baritone local8_14_mf522fb2d4ad20f4c) {
                           local8_14_mf522fb2d4ad20f4c.getPathingBehavior().softCancelIfSafe();
                        }
                     } catch (Throwable var9) {
                     }
                  }
               }
            }
         }
      }
   }

   private void traceDigging(boolean arg0_md32c7b69fbbe4d33, boolean arg1_md32c7b69fbbe4d33, HitResult arg2_md32c7b69fbbe4d33) {
      if (sg.BotDebugLog.isEnabled()) {
         long local4_2_md32c7b69fbbe4d33 = System.currentTimeMillis();
         if (arg0_md32c7b69fbbe4d33 && arg1_md32c7b69fbbe4d33) {
            BlockPos local6_3_md32c7b69fbbe4d33 = ((BlockHitResult)arg2_md32c7b69fbbe4d33).getBlockPos();
            if (!local6_3_md32c7b69fbbe4d33.equals(this.dbgBlock)) {
               if (this.dbgBlock != null) {
                  sg.BotDebugLog.log(
                     "dig",
                     "смена цели: "
                        + this.dbgBlock
                        + " -> "
                        + local6_3_md32c7b69fbbe4d33
                        + " (по прошлой "
                        + (local4_2_md32c7b69fbbe4d33 - this.dbgStart)
                        + "мс, взмахов "
                        + this.dbgSwings
                        + ")"
                  );
               }

               this.dbgBlock = local6_3_md32c7b69fbbe4d33;
               this.dbgStart = local4_2_md32c7b69fbbe4d33;
               this.dbgSwings = 0;
               sg.BotDebugLog.log(
                  "dig",
                  this.who()
                     + " старт "
                     + local6_3_md32c7b69fbbe4d33
                     + " блок="
                     + this.ctx.world().getBlockState(local6_3_md32c7b69fbbe4d33).getBlock()
                     + " дист="
                     + String.format(
                        "%.2f",
                        Math.sqrt(
                           this.ctx
                              .player()
                              .distanceToSqr(
                                 local6_3_md32c7b69fbbe4d33.getX() + 0.5, local6_3_md32c7b69fbbe4d33.getY() + 0.5, local6_3_md32c7b69fbbe4d33.getZ() + 0.5
                              )
                        )
                     )
               );
            }

            if (local4_2_md32c7b69fbbe4d33 - this.dbgStart >= 5000L) {
               sg.BotDebugLog.logThrottled(
                  "dig",
                  "долго",
                  5000L,
                  this.who()
                     + " ДОЛБИМ ОДНО И ТО ЖЕ "
                     + this.dbgBlock
                     + " уже "
                     + (local4_2_md32c7b69fbbe4d33 - this.dbgStart)
                     + "мс, взмахов "
                     + this.dbgSwings
                     + ", блок="
                     + this.ctx.world().getBlockState(this.dbgBlock).getBlock()
               );
            }
         } else if (this.dbgBlock != null) {
            long local6_8_md32c7b69fbbe4d33 = Math.max(1L, (local4_2_md32c7b69fbbe4d33 - this.dbgStart) / 50L);
            sg.BotDebugLog.log(
               "dig",
               this.who()
                  + " стоп "
                  + this.dbgBlock
                  + " за "
                  + (local4_2_md32c7b69fbbe4d33 - this.dbgStart)
                  + "мс, взмахов "
                  + this.dbgSwings
                  + " из "
                  + local6_8_md32c7b69fbbe4d33
                  + " тиков (пропущено "
                  + Math.max(0L, local6_8_md32c7b69fbbe4d33 - this.dbgSwings)
                  + "), осталось="
                  + this.ctx.world().getBlockState(this.dbgBlock).getBlock()
                  + this.rhythm()
            );
            this.dbgBlock = null;
            this.dbgSwings = 0;
         }
      }
   }

   public long lastBrokenAt() {
      return this.lastBrokenAt;
   }

   private static double offCenter(BlockHitResult arg0_m40bc68d296dc1157) {
      BlockPos local1_1_m40bc68d296dc1157 = arg0_m40bc68d296dc1157.getBlockPos();
      Vec3 local2_2_m40bc68d296dc1157 = arg0_m40bc68d296dc1157.getLocation();
      double local3_3_m40bc68d296dc1157 = local2_2_m40bc68d296dc1157.x - local1_1_m40bc68d296dc1157.getX();
      double local5_4_m40bc68d296dc1157 = local2_2_m40bc68d296dc1157.y - local1_1_m40bc68d296dc1157.getY();
      double local7_5_m40bc68d296dc1157 = local2_2_m40bc68d296dc1157.z - local1_1_m40bc68d296dc1157.getZ();

      return switch (arg0_m40bc68d296dc1157.getDirection().getAxis()) {
         case X -> Math.max(Math.abs(local5_4_m40bc68d296dc1157 - 0.5), Math.abs(local7_5_m40bc68d296dc1157 - 0.5));
         case Y -> Math.max(Math.abs(local3_3_m40bc68d296dc1157 - 0.5), Math.abs(local7_5_m40bc68d296dc1157 - 0.5));
         case Z -> Math.max(Math.abs(local3_3_m40bc68d296dc1157 - 0.5), Math.abs(local5_4_m40bc68d296dc1157 - 0.5));
      };
   }

   private boolean grazingHit(BlockHitResult arg0_m9bbfcc1cd1738fe1) {
      BlockPos local2_1_m9bbfcc1cd1738fe1 = arg0_m9bbfcc1cd1738fe1.getBlockPos();
      Vec3 local3_2_m9bbfcc1cd1738fe1 = arg0_m9bbfcc1cd1738fe1.getLocation();
      double local4_3_m9bbfcc1cd1738fe1 = local3_2_m9bbfcc1cd1738fe1.x - local2_1_m9bbfcc1cd1738fe1.getX();
      double local6_4_m9bbfcc1cd1738fe1 = local3_2_m9bbfcc1cd1738fe1.y - local2_1_m9bbfcc1cd1738fe1.getY();
      double local8_5_m9bbfcc1cd1738fe1 = local3_2_m9bbfcc1cd1738fe1.z - local2_1_m9bbfcc1cd1738fe1.getZ();
      double local10_9_m9bbfcc1cd1738fe1 = this.overhead(arg0_m9bbfcc1cd1738fe1) ? 0.25 : (this.isInstantBreak(local2_1_m9bbfcc1cd1738fe1) ? 0.2 : 0.07);

      return switch (arg0_m9bbfcc1cd1738fe1.getDirection().getAxis()) {
         case X -> tooClose(local6_4_m9bbfcc1cd1738fe1, local10_9_m9bbfcc1cd1738fe1) || tooClose(local8_5_m9bbfcc1cd1738fe1, local10_9_m9bbfcc1cd1738fe1);
         case Y -> tooClose(local4_3_m9bbfcc1cd1738fe1, local10_9_m9bbfcc1cd1738fe1) || tooClose(local8_5_m9bbfcc1cd1738fe1, local10_9_m9bbfcc1cd1738fe1);
         case Z -> tooClose(local4_3_m9bbfcc1cd1738fe1, local10_9_m9bbfcc1cd1738fe1) || tooClose(local6_4_m9bbfcc1cd1738fe1, local10_9_m9bbfcc1cd1738fe1);
      };
   }

   private String rhythm() {
      if (this.dbgObservedTicks <= 0) {
         return "";
      }

      String local1_2_m4a043d06311e81ec = ", ритм: тиков="
         + this.dbgObservedTicks
         + " двойных="
         + this.dbgDoubleRuns
         + " пропущено="
         + this.dbgSkippedTicks
         + " слот_разошёлся="
         + this.dbgSlotDesync
         + " задержка_глушила="
         + this.dbgDelayBlocked;
      this.dbgObservedTicks = 0;
      this.dbgDoubleRuns = 0;
      this.dbgSkippedTicks = 0;
      this.dbgSlotDesync = 0;
      this.dbgDelayBlocked = 0;
      return local1_2_m4a043d06311e81ec;
   }

   private void humanBreakJitter() {
      int local1_1_mb2ab9c89cc624218 = Math.max(0, Baritone.settings().humanBreakJitterTicks.value);
      if (local1_1_mb2ab9c89cc624218 != 0) {
         this.breakDelayTimer = Math.max(this.breakDelayTimer, this.humanRand.nextInt(local1_1_mb2ab9c89cc624218 + 1));
      }
   }

   private Direction faceTowardsEye(BlockPos arg0_me947cb7907b49418) {
      Vec3 local2_1_me947cb7907b49418 = this.ctx.player().getEyePosition(1.0F).subtract(Vec3.atCenterOf(arg0_me947cb7907b49418));
      Direction local3_2_me947cb7907b49418 = Direction.UP;
      double local4_3_me947cb7907b49418 = -Double.MAX_VALUE;

      for (Direction local9_5_me947cb7907b49418 : Direction.values()) {
         double local10_6_me947cb7907b49418 = local9_5_me947cb7907b49418.getStepX() * local2_1_me947cb7907b49418.x
            + local9_5_me947cb7907b49418.getStepY() * local2_1_me947cb7907b49418.y
            + local9_5_me947cb7907b49418.getStepZ() * local2_1_me947cb7907b49418.z;
         if (local10_6_me947cb7907b49418 > local4_3_me947cb7907b49418) {
            local4_3_me947cb7907b49418 = local10_6_me947cb7907b49418;
            local3_2_me947cb7907b49418 = local9_5_me947cb7907b49418;
         }
      }

      return local3_2_me947cb7907b49418;
   }

   private void resetOnWorldChange() {
      Level local1_1_m71346359e2264435 = this.ctx.world();
      LocalPlayer local2_2_m71346359e2264435 = this.ctx.player();
      if (local1_1_m71346359e2264435 != null && local2_2_m71346359e2264435 != null) {
         int local3_5_m71346359e2264435 = System.identityHashCode(local1_1_m71346359e2264435);
         ResourceKey<Level> local4_6_m71346359e2264435 = local1_1_m71346359e2264435.dimension();
         if (this.lastDimension == null) {
            this.lastDimension = local4_6_m71346359e2264435;
            this.lastLevelIdentity = local3_5_m71346359e2264435;
            this.lastAlive = local2_2_m71346359e2264435.isAlive();
         } else if (local3_5_m71346359e2264435 == this.lastLevelIdentity && local4_6_m71346359e2264435.equals(this.lastDimension)) {
            boolean local5_10_m71346359e2264435 = local2_2_m71346359e2264435.isAlive();
            if (local5_10_m71346359e2264435 && !this.lastAlive) {
               this.forgetBlockState("респавн после смерти");
            }

            this.lastAlive = local5_10_m71346359e2264435;
         } else {
            this.lastLevelIdentity = local3_5_m71346359e2264435;
            this.lastDimension = local4_6_m71346359e2264435;
            this.forgetBlockState("сменился мир");
         }
      }
   }

   public void stopBreakingBlock() {
      if (this.ctx.player() != null && this.wasHitting) {
         float local1_2_me136075ee7ef31f9;
         try {
            local1_2_me136075ee7ef31f9 = this.ctx.minecraft().gameMode.getDestroyProgress();
         } catch (Throwable local2_4_me136075ee7ef31f9) {
            local1_2_me136075ee7ef31f9 = 0.0F;
         }

         if (local1_2_me136075ee7ef31f9 >= 0.5F) {
            sg.BotDebugLog.logThrottled(
               "dig",
               "недобросил",
               1000L,
               String.format(Locale.ROOT, "просят бросить слом на %.0f%% — доламываю, поздно бросать", local1_2_me136075ee7ef31f9 * 100.0F)
            );
            return;
         }

         this.ctx.playerController().setHittingBlock(false);
         this.ctx.playerController().resetBlockRemoving();
         this.wasHitting = false;
      }
   }

   public void tick(boolean arg0_mbbbd50fe2b2ef565) {
      this.countRuns();
      this.resetOnWorldChange();
      this.verifyPredictedBreaks();
      this.detectInvisibleWall();
      if (this.dbgBlock != null
         && this.dbgSwings > 20
         && System.currentTimeMillis() - this.dbgStart > 10000L
         && !this.ctx.world().getBlockState(this.dbgBlock).isAir()) {
         this.markHopeless(this.dbgBlock);
         this.dbgBlock = null;
         this.dbgSwings = 0;
      } else {
         try {
            LocalPlayer local2_2_mbbbd50fe2b2ef565 = this.ctx.player();
            boolean local4_7_mbbbd50fe2b2ef565 = BaritoneAPI.getProvider().getBaritoneForPlayer(this.ctx.player()) instanceof Baritone local5_4_mbbbd50fe2b2ef565
               && local5_4_mbbbd50fe2b2ef565.isCreativeFlyMode();
            if (!this.wasHitting
               && local2_2_mbbbd50fe2b2ef565 != null
               && !local2_2_mbbbd50fe2b2ef565.onGround()
               && !local2_2_mbbbd50fe2b2ef565.isInWater()
               && !local2_2_mbbbd50fe2b2ef565.isInLava()
               && (!local4_7_mbbbd50fe2b2ef565 || !local2_2_mbbbd50fe2b2ef565.getAbilities().flying)
               && local2_2_mbbbd50fe2b2ef565.getDeltaMovement().y < -0.25) {
               return;
            }
         } catch (Throwable var10) {
         }

         HitResult local2_13_mbbbd50fe2b2ef565 = this.ctx.objectMouseOver();
         boolean local3_16_mbbbd50fe2b2ef565 = local2_13_mbbbd50fe2b2ef565 != null && local2_13_mbbbd50fe2b2ef565.getType() == HitResult.Type.BLOCK;
         BlockPos local4_19_mbbbd50fe2b2ef565 = local3_16_mbbbd50fe2b2ef565 ? ((BlockHitResult)local2_13_mbbbd50fe2b2ef565).getBlockPos() : null;
         if (arg0_mbbbd50fe2b2ef565) {
            this.stickyLeft = 10;
            this.stickyBlock = local4_19_mbbbd50fe2b2ef565;
         } else if (this.stickyLeft > 0
            && local4_19_mbbbd50fe2b2ef565 != null
            && local4_19_mbbbd50fe2b2ef565.equals(this.stickyBlock)
            && !this.ctx.world().getBlockState(local4_19_mbbbd50fe2b2ef565).isAir()) {
            this.stickyLeft--;
            arg0_mbbbd50fe2b2ef565 = true;
         } else if (this.wasHitting && this.startedProgress() >= 0.5F) {
            arg0_mbbbd50fe2b2ef565 = true;
         } else {
            this.stickyLeft = 0;
            this.stickyBlock = null;
         }

         if (local4_19_mbbbd50fe2b2ef565 != null && !this.wasHitting && this.isHopeless(local4_19_mbbbd50fe2b2ef565)) {
            sg.BotDebugLog.logThrottled("dig", "безнадёжный", 2000L, "прицел на " + local4_19_mbbbd50fe2b2ef565 + ", но сервер его не отдаёт — пропускаю");
         } else if (local4_19_mbbbd50fe2b2ef565 != null && this.groundNotSettled(local4_19_mbbbd50fe2b2ef565)) {
            sg.BotDebugLog.logThrottled(
               "dig",
               "земля",
               2000L,
               "мгновенный слом сразу после смены «на земле» (" + this.ctx.player().onGround() + ") — жду тик, иначе сервер посчитает скорость впятеро другой"
            );
         } else if (!this.settleAfterSlotChange()) {
            if (this.breakDelayTimer > 0) {
               this.breakDelayTimer--;
            } else {
               this.traceDigging(arg0_mbbbd50fe2b2ef565, local3_16_mbbbd50fe2b2ef565, local2_13_mbbbd50fe2b2ef565);
               if (arg0_mbbbd50fe2b2ef565 && local3_16_mbbbd50fe2b2ef565) {
                  BlockPos local5_28_mbbbd50fe2b2ef565 = ((BlockHitResult)local2_13_mbbbd50fe2b2ef565).getBlockPos();
                  Direction local6_29_mbbbd50fe2b2ef565 = ((BlockHitResult)local2_13_mbbbd50fe2b2ef565).getDirection();
                  if (this.lockTicks > 0
                     && this.lockedTarget != null
                     && !this.lockedTarget.equals(local5_28_mbbbd50fe2b2ef565)
                     && !this.ctx.world().getBlockState(this.lockedTarget).isAir()
                     && this.ctx.player().getEyePosition(1.0F).distanceToSqr(Vec3.atCenterOf(this.lockedTarget)) < 25.0) {
                     this.lockTicks--;
                     sg.BotDebugLog.logThrottled(
                        "dig",
                        "замок",
                        500L,
                        "прицел уехал на "
                           + local5_28_mbbbd50fe2b2ef565
                           + " с "
                           + this.lockedTarget
                           + " — жду возврата наводки (замок "
                           + this.lockTicks
                           + " тиков)"
                     );
                     return;
                  }

                  if (!local5_28_mbbbd50fe2b2ef565.equals(this.lockedTarget)) {
                     this.lockedTarget = local5_28_mbbbd50fe2b2ef565.immutable();
                     this.lockedFace = local6_29_mbbbd50fe2b2ef565;
                     this.lockTicks = 20;
                  } else if (this.lockTicks > 0) {
                     this.lockTicks--;
                  }

                  if (!this.wasHitting && this.grazingHit((BlockHitResult)local2_13_mbbbd50fe2b2ef565)) {
                     this.edgeSkips++;
                     boolean local7_33_mbbbd50fe2b2ef565 = this.overhead((BlockHitResult)local2_13_mbbbd50fe2b2ef565);
                     int local8_37_mbbbd50fe2b2ef565 = local7_33_mbbbd50fe2b2ef565
                        ? Integer.MAX_VALUE
                        : (this.isInstantBreak(local5_28_mbbbd50fe2b2ef565) ? 8 : 3);
                     if (this.edgeSkips <= local8_37_mbbbd50fe2b2ef565) {
                        sg.BotDebugLog.logThrottled(
                           "dig",
                           "край",
                           1000L,
                           "прицел по краю блока "
                              + local5_28_mbbbd50fe2b2ef565
                              + (local7_33_mbbbd50fe2b2ef565 ? " (НАД ГОЛОВОЙ — по краю не бью вообще)" : "")
                              + " — жду доводку в центр"
                        );
                        return;
                     }
                  } else {
                     this.edgeSkips = 0;
                  }

                  if (!this.wasHitting && local5_28_mbbbd50fe2b2ef565.equals(this.lastBrokenPos) && System.currentTimeMillis() - this.lastBrokenAt < 1500L) {
                     this.lastBrokenPos = null;
                     this.lastBrokenAt = 0L;
                     if (local5_28_mbbbd50fe2b2ef565.equals(this.rollbackPos)) {
                        this.rollbackStreak++;
                     } else {
                        this.rollbackPos = local5_28_mbbbd50fe2b2ef565.immutable();
                        this.rollbackStreak = 1;
                     }

                     if (this.rollbackStreak >= 3) {
                        this.markHopeless(local5_28_mbbbd50fe2b2ef565);
                        this.rollbackPos = null;
                        this.rollbackStreak = 0;
                        return;
                     }

                     this.breakDelayTimer = Math.min(4 * this.rollbackStreak, 12);
                     sg.BotDebugLog.log(
                        "dig",
                        "откат сервера: "
                           + local5_28_mbbbd50fe2b2ef565
                           + " восстановлен после нашего слома (подряд "
                           + this.rollbackStreak
                           + "), пауза "
                           + this.breakDelayTimer
                           + " тиков"
                     );
                     return;
                  }

                  Block local7_47_mbbbd50fe2b2ef565 = this.ctx.world().getBlockState(local5_28_mbbbd50fe2b2ef565).getBlock();
                  double local8_48_mbbbd50fe2b2ef565 = offCenter((BlockHitResult)local2_13_mbbbd50fe2b2ef565);
                  this.ctx.playerController().setHittingBlock(this.wasHitting);
                  if (this.ctx.playerController().hasBrokenBlock()) {
                     this.ctx.playerController().syncHeldItem();
                     this.ctx.playerController().clickBlock(local5_28_mbbbd50fe2b2ef565, local6_29_mbbbd50fe2b2ef565);
                     this.ctx.player().swing(InteractionHand.MAIN_HAND);
                     if (this.ctx.world().getBlockState(local5_28_mbbbd50fe2b2ef565).isAir()) {
                        this.lastBrokenAt = System.currentTimeMillis();
                        this.lastBrokenPos = local5_28_mbbbd50fe2b2ef565.immutable();
                        this.notePredictedBreak(
                           local5_28_mbbbd50fe2b2ef565, local7_47_mbbbd50fe2b2ef565, local6_29_mbbbd50fe2b2ef565, local8_48_mbbbd50fe2b2ef565
                        );
                        this.releaseAfterBreak();
                        if (INSTANT_JITTER) {
                           this.humanBreakJitter();
                        }
                     }
                  } else {
                     if (this.ctx.playerController().onPlayerDamageBlock(local5_28_mbbbd50fe2b2ef565, local6_29_mbbbd50fe2b2ef565)) {
                        this.ctx.player().swing(InteractionHand.MAIN_HAND);
                     }

                     if (this.ctx.playerController().hasBrokenBlock()) {
                        this.lastBrokenAt = System.currentTimeMillis();
                        this.lastBrokenPos = local5_28_mbbbd50fe2b2ef565.immutable();
                        this.notePredictedBreak(
                           local5_28_mbbbd50fe2b2ef565, local7_47_mbbbd50fe2b2ef565, local6_29_mbbbd50fe2b2ef565, local8_48_mbbbd50fe2b2ef565
                        );
                        this.humanBreakJitter();
                        this.releaseAfterBreak();
                     }
                  }

                  this.dbgSwings++;
                  this.traceBreakProgress(local5_28_mbbbd50fe2b2ef565);
                  this.wasHitting = !this.ctx.playerController().hasBrokenBlock();
                  this.ctx.playerController().setHittingBlock(false);
               } else if (!this.wasHitting || this.lockedTarget == null || this.lockTicks <= 0 || this.ctx.world().getBlockState(this.lockedTarget).isAir()) {
                  this.wasHitting = false;
               }
            }
         }
      }
   }

   private void traceBreakProgress(BlockPos arg0_ma2e5354856cb5af8) {
      if (sg.BotDebugLog.isEnabled() && arg0_ma2e5354856cb5af8 != null) {
         float local2_3_ma2e5354856cb5af8;
         try {
            local2_3_ma2e5354856cb5af8 = this.ctx.minecraft().gameMode.getDestroyProgress();
         } catch (Throwable local3_5_ma2e5354856cb5af8) {
            return;
         }

         boolean local3_7_ma2e5354856cb5af8 = arg0_ma2e5354856cb5af8.equals(this.lastProgressPos);
         int local4_8_ma2e5354856cb5af8 = -1;

         try {
            local4_8_ma2e5354856cb5af8 = BotSessionManager.getInstance().getDestroyStage(this.ctx.player(), arg0_ma2e5354856cb5af8);
         } catch (Throwable var6) {
         }

         String local5_14_ma2e5354856cb5af8 = local4_8_ma2e5354856cb5af8 < 0 ? "нет данных" : (local4_8_ma2e5354856cb5af8 + 1) * 10 + "%";
         if (local3_7_ma2e5354856cb5af8
            && this.lastProgress >= 0.2F
            && local2_3_ma2e5354856cb5af8 < 0.02F
            && !this.ctx.world().getBlockState(arg0_ma2e5354856cb5af8).isAir()) {
            sg.BotDebugLog.log(
               "dig",
               String.format(
                  Locale.ROOT,
                  "СБРОС УДАРА по %s: было %.0f%% стало 0%% (у сервера %s), блок на месте",
                  arg0_ma2e5354856cb5af8,
                  this.lastProgress * 100.0F,
                  local5_14_ma2e5354856cb5af8
               )
            );
         } else if (local2_3_ma2e5354856cb5af8 > 0.02F && System.currentTimeMillis() - this.lastProgressLogAt >= 300L) {
            this.lastProgressLogAt = System.currentTimeMillis();
            sg.BotDebugLog.log(
               "dig",
               String.format(
                  Locale.ROOT,
                  "копаю %s: клиент %.0f%%, сервер (глазами наблюдателя) %s",
                  arg0_ma2e5354856cb5af8,
                  local2_3_ma2e5354856cb5af8 * 100.0F,
                  local5_14_ma2e5354856cb5af8
               )
            );
         }

         this.lastProgress = local2_3_ma2e5354856cb5af8;
         this.lastProgressPos = arg0_ma2e5354856cb5af8.immutable();
      }
   }

   private void forgetBlockState(String arg0_mec35730aedc59c27) {
      this.predicted.clear();
      this.hopeless.clear();
      this.lockedTarget = null;
      this.lockedFace = null;
      this.lockTicks = 0;
      this.stickyBlock = null;
      this.stickyLeft = 0;
      this.lastBrokenPos = null;
      this.rollbackPos = null;
      this.rollbackStreak = 0;
      this.edgeSkips = 0;
      this.breakDelayTimer = 0;
      this.wasHitting = false;
      this.lastProgressPos = null;
      this.lastProgress = 0.0F;
      this.dbgBlock = null;
      this.wallStuckSince = 0L;
      this.wallRubberBands = 0;
      sg.BotDebugLog.log("dig", "сброс памяти о блоках: " + arg0_mec35730aedc59c27);
   }

   private record Predicted(long at, Block block, float yaw, float pitch, Direction face, double offCenter, boolean onGround, boolean instant) {
   }
}
