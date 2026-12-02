package baritone.pathing.calc;

import baritone.Baritone;
import baritone.api.pathing.calc.IPath;
import baritone.api.pathing.calc.IPathFinder;
import baritone.api.pathing.goals.Goal;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Helper;
import baritone.api.utils.PathCalculationResult;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.path.PathStraightener;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Optional;

public abstract class AbstractNodeCostSearch implements IPathFinder, Helper {
   protected final BetterBlockPos realStart;
   protected final int startX;
   protected final int startY;
   protected final int startZ;
   protected final Goal goal;
   private final CalculationContext context;
   private final Long2ObjectOpenHashMap<PathNode> map;
   protected PathNode startNode;
   protected PathNode mostRecentConsidered;
   protected final PathNode[] bestSoFar;
   private volatile boolean isFinished;
   protected boolean cancelRequested;
   protected static final double[] COEFFICIENTS = new double[]{1.5, 2.0, 2.5, 3.0, 4.0, 5.0, 10.0};
   protected static final double MIN_DIST_PATH = 5.0;
   protected static final double MIN_IMPROVEMENT = 0.01;

   @Override
   public synchronized PathCalculationResult calculate(long arg0_m6c49bb4e17da3ec8, long arg1_m6c49bb4e17da3ec8) {
      if (this.isFinished) {
         throw new IllegalStateException("Path finder cannot be reused!");
      }

      this.cancelRequested = false;

      try {
         IPath local5_3_m6c49bb4e17da3ec8 = this.calculate0(arg0_m6c49bb4e17da3ec8, arg1_m6c49bb4e17da3ec8).map(IPath::postProcess).orElse(null);
         if (this.cancelRequested) {
            return new PathCalculationResult(PathCalculationResult.Type.CANCELLATION);
         }

         if (local5_3_m6c49bb4e17da3ec8 == null) {
            return new PathCalculationResult(PathCalculationResult.Type.FAILURE);
         }

         if (Baritone.settings().humanStraightenPath.value && !this.context.allowFly) {
            long local6_8_m6c49bb4e17da3ec8 = this.context.routeNoiseSeed;
            if (this.context.getBaritone() instanceof Baritone local8_9_m6c49bb4e17da3ec8) {
               local6_8_m6c49bb4e17da3ec8 ^= local8_9_m6c49bb4e17da3ec8.persona().salt();
            }

            local5_3_m6c49bb4e17da3ec8 = PathStraightener.straighten(local5_3_m6c49bb4e17da3ec8, this.context, local6_8_m6c49bb4e17da3ec8);
         }

         int local6_12_m6c49bb4e17da3ec8 = local5_3_m6c49bb4e17da3ec8.length();
         local5_3_m6c49bb4e17da3ec8 = local5_3_m6c49bb4e17da3ec8.cutoffAtLoadedChunks(this.context.bsi);
         if (local5_3_m6c49bb4e17da3ec8.length() < local6_12_m6c49bb4e17da3ec8) {
            Helper.HELPER.logDebug("Cutting off path at edge of loaded chunks");
            Helper.HELPER.logDebug("Length decreased by " + (local6_12_m6c49bb4e17da3ec8 - local5_3_m6c49bb4e17da3ec8.length()));
         } else {
            Helper.HELPER.logDebug("Path ends within loaded chunks");
         }

         local6_12_m6c49bb4e17da3ec8 = local5_3_m6c49bb4e17da3ec8.length();
         local5_3_m6c49bb4e17da3ec8 = local5_3_m6c49bb4e17da3ec8.staticCutoff(this.goal);
         if (local5_3_m6c49bb4e17da3ec8.length() < local6_12_m6c49bb4e17da3ec8) {
            Helper.HELPER.logDebug("Static cutoff " + local6_12_m6c49bb4e17da3ec8 + " to " + local5_3_m6c49bb4e17da3ec8.length());
         }

         return this.goal.isInGoal(local5_3_m6c49bb4e17da3ec8.getDest())
            ? new PathCalculationResult(PathCalculationResult.Type.SUCCESS_TO_GOAL, local5_3_m6c49bb4e17da3ec8)
            : new PathCalculationResult(PathCalculationResult.Type.SUCCESS_SEGMENT, local5_3_m6c49bb4e17da3ec8);
      } catch (Exception local5_20_m6c49bb4e17da3ec8) {
         Helper.HELPER.logDirect("Pathing exception: " + local5_20_m6c49bb4e17da3ec8);
         local5_20_m6c49bb4e17da3ec8.printStackTrace();
         return new PathCalculationResult(PathCalculationResult.Type.EXCEPTION);
      } finally {
         this.isFinished = true;
      }
   }

   protected int mapSize() {
      return this.map.size();
   }

   @Override
   public final Goal getGoal() {
      return this.goal;
   }

   AbstractNodeCostSearch(
      BetterBlockPos arg0_m16170ba3f9945ba4,
      int arg1_m16170ba3f9945ba4,
      int arg2_m16170ba3f9945ba4,
      int arg3_m16170ba3f9945ba4,
      Goal arg4_m16170ba3f9945ba4,
      CalculationContext arg5_m16170ba3f9945ba4
   ) {
      this.bestSoFar = new PathNode[COEFFICIENTS.length];
      this.realStart = arg0_m16170ba3f9945ba4;
      this.startX = arg1_m16170ba3f9945ba4;
      this.startY = arg2_m16170ba3f9945ba4;
      this.startZ = arg3_m16170ba3f9945ba4;
      this.goal = arg4_m16170ba3f9945ba4;
      this.context = arg5_m16170ba3f9945ba4;
      this.map = new Long2ObjectOpenHashMap<>(Baritone.settings().pathingMapDefaultSize.value, Baritone.settings().pathingMapLoadFactor.value.floatValue());
   }

   @Override
   public final boolean isFinished() {
      return this.isFinished;
   }

   protected double getDistFromStartSq(PathNode arg0_m5caaa2fdd57a565a) {
      int local2_1_m5caaa2fdd57a565a = arg0_m5caaa2fdd57a565a.x - this.startX;
      int local3_2_m5caaa2fdd57a565a = arg0_m5caaa2fdd57a565a.y - this.startY;
      int local4_3_m5caaa2fdd57a565a = arg0_m5caaa2fdd57a565a.z - this.startZ;
      return local2_1_m5caaa2fdd57a565a * local2_1_m5caaa2fdd57a565a
         + local3_2_m5caaa2fdd57a565a * local3_2_m5caaa2fdd57a565a
         + local4_3_m5caaa2fdd57a565a * local4_3_m5caaa2fdd57a565a;
   }

   @Override
   public Optional<IPath> bestPathSoFar() {
      return this.bestSoFar(false, 0);
   }

   public void cancel() {
      this.cancelRequested = true;
   }

   protected abstract Optional<IPath> calculate0(long var1, long var3);

   @Override
   public Optional<IPath> pathToMostRecentNodeConsidered() {
      return Optional.ofNullable(this.mostRecentConsidered)
         .map(arg0_m0e3a0964f02e3ea1 -> new Path(this.realStart, this.startNode, arg0_m0e3a0964f02e3ea1, 0, this.goal, this.context));
   }

   protected Optional<IPath> bestSoFar(boolean arg0_madc83278bc179c8f, int arg1_madc83278bc179c8f) {
      if (this.startNode == null) {
         return Optional.empty();
      }

      double local3_2_madc83278bc179c8f = 0.0;

      for (int local5_3_madc83278bc179c8f = 0; local5_3_madc83278bc179c8f < COEFFICIENTS.length; local5_3_madc83278bc179c8f++) {
         if (this.bestSoFar[local5_3_madc83278bc179c8f] != null) {
            double local6_5_madc83278bc179c8f = this.getDistFromStartSq(this.bestSoFar[local5_3_madc83278bc179c8f]);
            if (local6_5_madc83278bc179c8f > local3_2_madc83278bc179c8f) {
               local3_2_madc83278bc179c8f = local6_5_madc83278bc179c8f;
            }

            if (local6_5_madc83278bc179c8f > 25.0) {
               if (arg0_madc83278bc179c8f) {
                  if (COEFFICIENTS[local5_3_madc83278bc179c8f] >= 3.0) {
                     System.out.println("Warning: cost coefficient is greater than three! Probably means that");
                     System.out.println("the path I found is pretty terrible (like sneak-bridging for dozens of blocks)");
                     System.out.println("But I'm going to do it anyway, because yolo");
                  }

                  System.out.println("Path goes for " + Math.sqrt(local6_5_madc83278bc179c8f) + " blocks");
                  this.logDebug("A* cost coefficient " + COEFFICIENTS[local5_3_madc83278bc179c8f]);
               }

               return Optional.of(
                  new Path(this.realStart, this.startNode, this.bestSoFar[local5_3_madc83278bc179c8f], arg1_madc83278bc179c8f, this.goal, this.context)
               );
            }
         }
      }

      if (arg0_madc83278bc179c8f) {
         this.logDebug(
            "Even with a cost coefficient of "
               + COEFFICIENTS[COEFFICIENTS.length - 1]
               + ", I couldn't get more than "
               + Math.sqrt(local3_2_madc83278bc179c8f)
               + " blocks"
         );
         this.logDebug("No path found =(");
         this.logNotification("No path found =(", true);
      }

      return Optional.empty();
   }

   public BetterBlockPos getStart() {
      return new BetterBlockPos(this.startX, this.startY, this.startZ);
   }

   protected PathNode getNodeAtPosition(int arg0_m6b25b0c4189e00f2, int arg1_m6b25b0c4189e00f2, int arg2_m6b25b0c4189e00f2, long arg3_m6b25b0c4189e00f2) {
      PathNode local6_1_m6b25b0c4189e00f2 = this.map.get(arg3_m6b25b0c4189e00f2);
      if (local6_1_m6b25b0c4189e00f2 == null) {
         local6_1_m6b25b0c4189e00f2 = new PathNode(arg0_m6b25b0c4189e00f2, arg1_m6b25b0c4189e00f2, arg2_m6b25b0c4189e00f2, this.goal);
         this.map.put(arg3_m6b25b0c4189e00f2, local6_1_m6b25b0c4189e00f2);
      }

      return local6_1_m6b25b0c4189e00f2;
   }
}
