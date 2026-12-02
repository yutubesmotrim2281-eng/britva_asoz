package baritone.process;

import baritone.Baritone;
import baritone.api.cache.ICachedWorld;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalComposite;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.pathing.goals.GoalYLevel;
import baritone.api.process.IExploreProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.MyChunkPos;
import baritone.cache.CachedWorld;
import baritone.utils.BaritoneProcessHelper;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

public final class ExploreProcess extends BaritoneProcessHelper implements IExploreProcess {
   private BlockPos explorationOrigin;
   private ExploreProcess.IChunkFilter filter;
   private int distanceCompleted;

   private Goal[] closestUncachedChunks(BlockPos arg0_m270c38312839bcce, ExploreProcess.IChunkFilter arg1_m270c38312839bcce) {
      int local3_1_m270c38312839bcce = arg0_m270c38312839bcce.getX() >> 4;
      int local4_2_m270c38312839bcce = arg0_m270c38312839bcce.getZ() >> 4;
      int local5_3_m270c38312839bcce = Math.min(arg1_m270c38312839bcce.countRemain(), Baritone.settings().exploreChunkSetMinimumSize.value);
      List<BlockPos> local6_4_m270c38312839bcce = new ArrayList<>();
      int local7_5_m270c38312839bcce = Baritone.settings().worldExploringChunkOffset.value;
      int local8_6_m270c38312839bcce = this.distanceCompleted;

      while (true) {
         for (int local9_7_m270c38312839bcce = -local8_6_m270c38312839bcce;
            local9_7_m270c38312839bcce <= local8_6_m270c38312839bcce;
            local9_7_m270c38312839bcce++
         ) {
            int local10_8_m270c38312839bcce = local8_6_m270c38312839bcce - Math.abs(local9_7_m270c38312839bcce);
            int local11_9_m270c38312839bcce = 0;

            while (local11_9_m270c38312839bcce < 2) {
               int local12_10_m270c38312839bcce = (local11_9_m270c38312839bcce * 2 - 1) * local10_8_m270c38312839bcce;
               int local13_11_m270c38312839bcce = Math.abs(local9_7_m270c38312839bcce) + Math.abs(local12_10_m270c38312839bcce);
               if (local13_11_m270c38312839bcce != local8_6_m270c38312839bcce) {
                  throw new IllegalStateException(
                     String.format(
                        "Offset %s %s has distance %s, expected %s",
                        local9_7_m270c38312839bcce,
                        local12_10_m270c38312839bcce,
                        local13_11_m270c38312839bcce,
                        local8_6_m270c38312839bcce
                     )
                  );
               }

               switch (arg1_m270c38312839bcce.isAlreadyExplored(
                  local3_1_m270c38312839bcce + local9_7_m270c38312839bcce, local4_2_m270c38312839bcce + local12_10_m270c38312839bcce
               )) {
                  case NOT_EXPLORED:
                  default:
                     int local14_17_m270c38312839bcce = (local3_1_m270c38312839bcce + local9_7_m270c38312839bcce << 4) + 8;
                     int local15_18_m270c38312839bcce = (local4_2_m270c38312839bcce + local12_10_m270c38312839bcce << 4) + 8;
                     int local16_19_m270c38312839bcce = local7_5_m270c38312839bcce << 4;
                     if (local9_7_m270c38312839bcce < 0) {
                        local14_17_m270c38312839bcce -= local16_19_m270c38312839bcce;
                     } else {
                        local14_17_m270c38312839bcce += local16_19_m270c38312839bcce;
                     }

                     if (local12_10_m270c38312839bcce < 0) {
                        local15_18_m270c38312839bcce -= local16_19_m270c38312839bcce;
                     } else {
                        local15_18_m270c38312839bcce += local16_19_m270c38312839bcce;
                     }

                     local6_4_m270c38312839bcce.add(new BlockPos(local14_17_m270c38312839bcce, 0, local15_18_m270c38312839bcce));
                  case EXPLORED:
                     local11_9_m270c38312839bcce++;
                     break;
                  case UNKNOWN:
                     return null;
               }
            }
         }

         if (local8_6_m270c38312839bcce % 10 == 0) {
            local5_3_m270c38312839bcce = Math.min(arg1_m270c38312839bcce.countRemain(), Baritone.settings().exploreChunkSetMinimumSize.value);
         }

         if (local6_4_m270c38312839bcce.size() >= local5_3_m270c38312839bcce) {
            return local6_4_m270c38312839bcce.stream()
               .map(arg0_m54f157add7e89001 -> createGoal(arg0_m54f157add7e89001.getX(), arg0_m54f157add7e89001.getZ()))
               .toArray(Goal[]::new);
         }

         if (local6_4_m270c38312839bcce.isEmpty()) {
            this.distanceCompleted = local8_6_m270c38312839bcce + 1;
         }

         local8_6_m270c38312839bcce++;
      }
   }

   public ExploreProcess.IChunkFilter calcFilter() {
      ExploreProcess.IChunkFilter local1_1_m3e6c679b01e5b841;
      if (this.filter != null) {
         local1_1_m3e6c679b01e5b841 = new ExploreProcess.EitherChunk(this.filter, new ExploreProcess.BaritoneChunkCache());
      } else {
         local1_1_m3e6c679b01e5b841 = new ExploreProcess.BaritoneChunkCache();
      }

      return local1_1_m3e6c679b01e5b841;
   }

   @Override
   public String displayName0() {
      return "Exploring around "
         + this.explorationOrigin
         + ", distance completed "
         + this.distanceCompleted
         + ", currently going to "
         + new GoalComposite(this.closestUncachedChunks(this.explorationOrigin, this.calcFilter()));
   }

   public ExploreProcess(Baritone arg0_m9343d5b8ea6702d1) {
      super(arg0_m9343d5b8ea6702d1);
   }

   @Override
   public void onLostControl() {
      this.explorationOrigin = null;
   }

   @Override
   public PathingCommand onTick(boolean arg0_mad1c3539edc82472, boolean arg1_mad1c3539edc82472) {
      if (arg0_mad1c3539edc82472) {
         this.logDirect("Failed");
         if (Baritone.settings().notificationOnExploreFinished.value) {
            this.logNotification("Exploration failed", true);
         }

         this.onLostControl();
         return null;
      } else {
         ExploreProcess.IChunkFilter local3_3_mad1c3539edc82472 = this.calcFilter();
         if (!Baritone.settings().disableCompletionCheck.value && local3_3_mad1c3539edc82472.countRemain() == 0) {
            this.logDirect("Explored all chunks");
            if (Baritone.settings().notificationOnExploreFinished.value) {
               this.logNotification("Explored all chunks", false);
            }

            this.onLostControl();
            return null;
         } else {
            Goal[] local4_6_mad1c3539edc82472 = this.closestUncachedChunks(this.explorationOrigin, local3_3_mad1c3539edc82472);
            if (local4_6_mad1c3539edc82472 == null) {
               this.logDebug("awaiting region load from disk");
               return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            } else {
               return new PathingCommand(new GoalComposite(local4_6_mad1c3539edc82472), PathingCommandType.FORCE_REVALIDATE_GOAL_AND_PATH);
            }
         }
      }
   }

   private static Goal createGoal(int arg0_mbceb2599668209ac, int arg1_mbceb2599668209ac) {
      return Baritone.settings().exploreMaintainY.value == -1
         ? new GoalXZ(arg0_mbceb2599668209ac, arg1_mbceb2599668209ac)
         : new GoalXZ(arg0_mbceb2599668209ac, arg1_mbceb2599668209ac) {
            @Override
            public double heuristic(int arg0_m9b86f706a5421241, int arg1_m9b86f706a5421241, int arg2_m9b86f706a5421241) {
               return super.heuristic(arg0_m9b86f706a5421241, arg1_m9b86f706a5421241, arg2_m9b86f706a5421241)
                  + GoalYLevel.calculate(Baritone.settings().exploreMaintainY.value, arg1_m9b86f706a5421241);
            }
         };
   }

   @Override
   public void applyJsonFilter(Path arg0_mcde7898518eab81d, boolean arg1_mcde7898518eab81d) throws Exception {
      this.filter = new ExploreProcess.JsonChunkFilter(arg0_mcde7898518eab81d, arg1_mcde7898518eab81d);
   }

   @Override
   public boolean isActive() {
      return this.explorationOrigin != null;
   }

   @Override
   public void explore(int arg0_m2ee0d8d24fd1aa91, int arg1_m2ee0d8d24fd1aa91) {
      this.explorationOrigin = new BlockPos(arg0_m2ee0d8d24fd1aa91, 0, arg1_m2ee0d8d24fd1aa91);
      this.distanceCompleted = 0;
   }

   private class BaritoneChunkCache implements ExploreProcess.IChunkFilter {
      private final ICachedWorld cache = ExploreProcess.this.baritone.getWorldProvider().getCurrentWorld().getCachedWorld();

      @Override
      public ExploreProcess.Status isAlreadyExplored(int arg0_mc2ae20e684906b75, int arg1_mc2ae20e684906b75) {
         int local3_1_mc2ae20e684906b75 = arg0_mc2ae20e684906b75 << 4;
         int local4_2_mc2ae20e684906b75 = arg1_mc2ae20e684906b75 << 4;
         if (this.cache.isCached(local3_1_mc2ae20e684906b75, local4_2_mc2ae20e684906b75)) {
            return ExploreProcess.Status.EXPLORED;
         } else if (!((CachedWorld)this.cache).regionLoaded(local3_1_mc2ae20e684906b75, local4_2_mc2ae20e684906b75)) {
            Baritone.getExecutor().execute(() -> ((CachedWorld)this.cache).tryLoadFromDisk(local3_1_mc2ae20e684906b75 >> 9, local4_2_mc2ae20e684906b75 >> 9));
            return ExploreProcess.Status.UNKNOWN;
         } else {
            return ExploreProcess.Status.NOT_EXPLORED;
         }
      }

      @Override
      public int countRemain() {
         return Integer.MAX_VALUE;
      }
   }

   private class EitherChunk implements ExploreProcess.IChunkFilter {
      private final ExploreProcess.IChunkFilter a;
      private final ExploreProcess.IChunkFilter b;

      @Override
      public int countRemain() {
         return Math.min(this.a.countRemain(), this.b.countRemain());
      }

      @Override
      public ExploreProcess.Status isAlreadyExplored(int arg0_m9fb22338c8b90840, int arg1_m9fb22338c8b90840) {
         return this.a.isAlreadyExplored(arg0_m9fb22338c8b90840, arg1_m9fb22338c8b90840) == ExploreProcess.Status.EXPLORED
            ? ExploreProcess.Status.EXPLORED
            : this.b.isAlreadyExplored(arg0_m9fb22338c8b90840, arg1_m9fb22338c8b90840);
      }

      private EitherChunk(ExploreProcess.IChunkFilter arg1_m658a28a470dc4773, ExploreProcess.IChunkFilter arg2_m658a28a470dc4773) {
         this.a = arg1_m658a28a470dc4773;
         this.b = arg2_m658a28a470dc4773;
      }
   }

   private interface IChunkFilter {
      int countRemain();

      ExploreProcess.Status isAlreadyExplored(int var1, int var2);
   }

   private class JsonChunkFilter implements ExploreProcess.IChunkFilter {
      private final boolean invert;
      private final LongOpenHashSet inFilter;
      private final MyChunkPos[] positions;

      @Override
      public int countRemain() {
         if (!this.invert) {
            return Integer.MAX_VALUE;
         }

         int local1_2_macdfea14e0bb9f9d = 0;
         ExploreProcess.BaritoneChunkCache local2_3_macdfea14e0bb9f9d = ExploreProcess.this.new BaritoneChunkCache();

         for (MyChunkPos local6_5_macdfea14e0bb9f9d : this.positions) {
            if (local2_3_macdfea14e0bb9f9d.isAlreadyExplored(local6_5_macdfea14e0bb9f9d.x, local6_5_macdfea14e0bb9f9d.z) != ExploreProcess.Status.EXPLORED) {
               if (++local1_2_macdfea14e0bb9f9d >= Baritone.settings().exploreChunkSetMinimumSize.value) {
                  return local1_2_macdfea14e0bb9f9d;
               }
            }
         }

         return local1_2_macdfea14e0bb9f9d;
      }

      @Override
      public ExploreProcess.Status isAlreadyExplored(int arg0_mf79288f2d0dcc697, int arg1_mf79288f2d0dcc697) {
         return this.inFilter.contains(ChunkPos.asLong(arg0_mf79288f2d0dcc697, arg1_mf79288f2d0dcc697)) ^ this.invert
            ? ExploreProcess.Status.EXPLORED
            : ExploreProcess.Status.UNKNOWN;
      }

      private JsonChunkFilter(Path arg1_m5fc925f6d9b9b972, boolean arg2_m5fc925f6d9b9b972) throws Exception {
         this.invert = arg2_m5fc925f6d9b9b972;
         Gson local4_1_m5fc925f6d9b9b972 = new GsonBuilder().create();
         this.positions = local4_1_m5fc925f6d9b9b972.fromJson(new InputStreamReader(Files.newInputStream(arg1_m5fc925f6d9b9b972)), MyChunkPos[].class);
         ExploreProcess.this.logDirect("Loaded " + this.positions.length + " positions");
         this.inFilter = new LongOpenHashSet();

         for (MyChunkPos local8_3_m5fc925f6d9b9b972 : this.positions) {
            this.inFilter.add(ChunkPos.asLong(local8_3_m5fc925f6d9b9b972.x, local8_3_m5fc925f6d9b9b972.z));
         }
      }
   }

   private enum Status {
      EXPLORED,
      NOT_EXPLORED,
      UNKNOWN;
   }
}
