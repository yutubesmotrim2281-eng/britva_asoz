package baritone;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.Settings;
import baritone.api.behavior.IBehavior;
import baritone.api.event.listener.IEventBus;
import baritone.api.process.IBaritoneProcess;
import baritone.api.process.IElytraProcess;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.HumanPersona;
import baritone.api.utils.IPlayerContext;
import baritone.behavior.InventoryBehavior;
import baritone.behavior.LookBehavior;
import baritone.behavior.PathingBehavior;
import baritone.behavior.WaypointBehavior;
import baritone.cache.WorldProvider;
import baritone.command.manager.CommandManager;
import baritone.event.GameEventHandler;
import baritone.process.BackfillProcess;
import baritone.process.BuilderProcess;
import baritone.process.CustomGoalProcess;
import baritone.process.ElytraProcess;
import baritone.process.ExploreProcess;
import baritone.process.FarmProcess;
import baritone.process.FollowProcess;
import baritone.process.GetToBlockProcess;
import baritone.process.InventoryPauserProcess;
import baritone.process.MineProcess;
import baritone.selection.SelectionManager;
import baritone.utils.BlockStateInterface;
import baritone.utils.GuiClick;
import baritone.utils.InputOverrideHandler;
import baritone.utils.PathingControlManager;
import baritone.utils.WalkHumanizer;
import baritone.utils.pathing.Avoidance;
import baritone.utils.pathing.BlockedPlacements;
import baritone.utils.player.BaritonePlayerContext;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public class Baritone implements IBaritone {
   private static final ThreadPoolExecutor threadPool = new ThreadPoolExecutor(4, Integer.MAX_VALUE, 60L, TimeUnit.SECONDS, new SynchronousQueue<>());
   private final Minecraft mc;
   private final Path directory;
   private volatile Boolean allowBreakOverride;
   private volatile boolean creativeFlyAllowed;
   private volatile double creativeFlySpeed = 0.545;
   private volatile BlockPos creativeFlyBrake;
   private volatile boolean creativeFlyLavaCareful;
   private volatile BlockPos creativeFlyDigTarget;
   private final Map<Long, Long> creativeFlyStuck = new ConcurrentHashMap<>();
   private static final long CREATIVE_FLY_STUCK_MS = 30000L;
   private volatile boolean creativeFlyMode;
   private volatile double creativeFlyDigDetour = 30.0;
   private volatile boolean creativeFlyDigging;
   private volatile boolean creativeFlyRelaxed;
   private volatile boolean creativeFlyStraight;
   private final GameEventHandler gameEventHandler;
   private final PathingBehavior pathingBehavior;
   private final LookBehavior lookBehavior;
   private final InventoryBehavior inventoryBehavior;
   private final InputOverrideHandler inputOverrideHandler;
   private final FollowProcess followProcess;
   private final MineProcess mineProcess;
   private final GetToBlockProcess getToBlockProcess;
   private final CustomGoalProcess customGoalProcess;
   private final BuilderProcess builderProcess;
   private final ExploreProcess exploreProcess;
   private final FarmProcess farmProcess;
   private final InventoryPauserProcess inventoryPauserProcess;
   private final IElytraProcess elytraProcess;
   private final PathingControlManager pathingControlManager;
   private final SelectionManager selectionManager;
   private final CommandManager commandManager;
   private final IPlayerContext playerContext;
   private final WorldProvider worldProvider;
   private final WalkHumanizer walkHumanizer;
   private final BlockedPlacements blockedPlacements = new BlockedPlacements();
   public BlockStateInterface bsi;
   private volatile List<Avoidance> threatAvoidances = List.of();
   private final ConcurrentHashMap<Long, Long> failedEdges = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<Long, long[]> edgeSkipBacks = new ConcurrentHashMap<>();
   private volatile Supplier<Baritone.TrapCells> trapGuard;
   private volatile long trapGuardAt;
   private volatile double waterAvoidCost;
   private volatile long waterAvoidAt;

   public PathingBehavior getPathingBehavior() {
      return this.pathingBehavior;
   }

   public InputOverrideHandler getInputOverrideHandler() {
      return this.inputOverrideHandler;
   }

   public void setCreativeFlySpeed(double arg0_m2f84cc3630ae2c39) {
      this.creativeFlySpeed = Math.max(0.05, arg0_m2f84cc3630ae2c39);
   }

   public Set<Long> failedEdgesSnapshot() {
      long local1_1_m1cd20d6a899b53c2 = System.currentTimeMillis();
      this.failedEdges.values().removeIf(arg1_m7d52a91ef4d2dc5d -> arg1_m7d52a91ef4d2dc5d < local1_1_m1cd20d6a899b53c2);
      return this.failedEdges.isEmpty() ? Set.of() : new HashSet<>(this.failedEdges.keySet());
   }

   public ExploreProcess getExploreProcess() {
      return this.exploreProcess;
   }

   public BlockPos getCreativeFlyBrake() {
      return this.creativeFlyBrake;
   }

   @Override
   public void openClick() {
      new Thread(() -> {
         try {
            Thread.sleep(100L);
            this.mc.execute(() -> this.mc.setScreen(new GuiClick()));
         } catch (Exception var2) {
         }
      }).start();
   }

   public PathingControlManager getPathingControlManager() {
      return this.pathingControlManager;
   }

   public void setCreativeFlyRelaxed(boolean arg0_m2cffa694b6652815) {
      this.creativeFlyRelaxed = arg0_m2cffa694b6652815;
   }

   public static long edgeKey(
      int arg0_m72f71eed2e626653,
      int arg1_m72f71eed2e626653,
      int arg2_m72f71eed2e626653,
      int arg3_m72f71eed2e626653,
      int arg4_m72f71eed2e626653,
      int arg5_m72f71eed2e626653
   ) {
      return BetterBlockPos.longHash(arg0_m72f71eed2e626653, arg1_m72f71eed2e626653, arg2_m72f71eed2e626653) * -7046029254386353131L
         ^ BetterBlockPos.longHash(arg3_m72f71eed2e626653, arg4_m72f71eed2e626653, arg5_m72f71eed2e626653);
   }

   public double waterAvoidCostNow() {
      return System.currentTimeMillis() - this.waterAvoidAt > 3000L ? 0.0 : this.waterAvoidCost;
   }

   @Override
   public IElytraProcess getElytraProcess() {
      return this.elytraProcess;
   }

   public void setWaterAvoidCost(double arg0_m3458c0ce50499d7e) {
      this.waterAvoidCost = arg0_m3458c0ce50499d7e;
      this.waterAvoidAt = System.currentTimeMillis();
   }

   public void setCreativeFlyDigDetour(double arg0_mda146908d4150a83) {
      this.creativeFlyDigDetour = Math.max(0.0, arg0_mda146908d4150a83);
   }

   public static boolean allowBreak(IBaritone arg0_mdcfa83ee68120713) {
      return arg0_mdcfa83ee68120713 instanceof Baritone local1_1_mdcfa83ee68120713 ? local1_1_mdcfa83ee68120713.isAllowBreak() : settings().allowBreak.value;
   }

   public void failEdge(BetterBlockPos arg0_m589e3e92a06d489f, BetterBlockPos arg1_m589e3e92a06d489f, long arg2_m589e3e92a06d489f) {
      this.failedEdges
         .put(
            edgeKey(
               arg0_m589e3e92a06d489f.x,
               arg0_m589e3e92a06d489f.y,
               arg0_m589e3e92a06d489f.z,
               arg1_m589e3e92a06d489f.x,
               arg1_m589e3e92a06d489f.y,
               arg1_m589e3e92a06d489f.z
            ),
            System.currentTimeMillis() + arg2_m589e3e92a06d489f
         );
   }

   public void setCreativeFlyDigTarget(BlockPos arg0_mc2801b79c9c8af76) {
      this.creativeFlyDigTarget = arg0_mc2801b79c9c8af76;
   }

   public HumanPersona persona() {
      return this.walkHumanizer.persona();
   }

   public boolean isCreativeFlyAllowed() {
      return this.creativeFlyAllowed;
   }

   public boolean isAllowBreak() {
      Boolean local1_1_m858685d726af461d = this.allowBreakOverride;
      return local1_1_m858685d726af461d != null ? local1_1_m858685d726af461d : settings().allowBreak.value;
   }

   public boolean isCreativeFlyDigging() {
      return this.creativeFlyDigging;
   }

   public void markCreativeFlyStuck(BlockPos arg0_m9e4a0420002e7fef) {
      if (arg0_m9e4a0420002e7fef != null) {
         this.creativeFlyStuck.put(arg0_m9e4a0420002e7fef.asLong(), System.currentTimeMillis() + 30000L);
      }
   }

   public InventoryBehavior getInventoryBehavior() {
      return this.inventoryBehavior;
   }

   public FarmProcess getFarmProcess() {
      return this.farmProcess;
   }

   Baritone(Minecraft arg0_md2d822206b661494) {
      this.mc = arg0_md2d822206b661494;
      this.gameEventHandler = new GameEventHandler(this);
      this.directory = arg0_md2d822206b661494.gameDirectory.toPath().resolve("baritone");
      if (!Files.exists(this.directory)) {
         try {
            Files.createDirectories(this.directory);
         } catch (IOException var3) {
         }
      }

      this.playerContext = new BaritonePlayerContext(this, arg0_md2d822206b661494);
      this.walkHumanizer = new WalkHumanizer(this);
      this.lookBehavior = this.registerBehavior(LookBehavior::new);
      this.pathingBehavior = this.registerBehavior(PathingBehavior::new);
      this.inventoryBehavior = this.registerBehavior(InventoryBehavior::new);
      this.inputOverrideHandler = this.registerBehavior(InputOverrideHandler::new);
      this.registerBehavior(WaypointBehavior::new);
      this.pathingControlManager = new PathingControlManager(this);
      this.followProcess = this.registerProcess(FollowProcess::new);
      this.mineProcess = this.registerProcess(MineProcess::new);
      this.customGoalProcess = this.registerProcess(CustomGoalProcess::new);
      this.getToBlockProcess = this.registerProcess(GetToBlockProcess::new);
      this.builderProcess = this.registerProcess(BuilderProcess::new);
      this.exploreProcess = this.registerProcess(ExploreProcess::new);
      this.farmProcess = this.registerProcess(FarmProcess::new);
      this.inventoryPauserProcess = this.registerProcess(InventoryPauserProcess::new);
      this.elytraProcess = this.registerProcess(ElytraProcess::create);
      this.registerProcess(BackfillProcess::new);
      this.worldProvider = new WorldProvider(this);
      this.selectionManager = new SelectionManager(this);
      this.commandManager = new CommandManager(this);
   }

   public void setCreativeFlyAllowed(boolean arg0_m9835ef4349df1628) {
      this.creativeFlyAllowed = arg0_m9835ef4349df1628;
   }

   @Override
   public IPlayerContext getPlayerContext() {
      return this.playerContext;
   }

   public void setThreatAvoidances(List<Avoidance> arg0_m773283cc3b899abd) {
      this.threatAvoidances = arg0_m773283cc3b899abd == null ? List.of() : List.copyOf(arg0_m773283cc3b899abd);
   }

   public BlockedPlacements getBlockedPlacements() {
      return this.blockedPlacements;
   }

   public void setAllowBreak(Boolean arg0_m8c77a0450635d9c6) {
      this.allowBreakOverride = arg0_m8c77a0450635d9c6;
   }

   public int noteSkipBack(BetterBlockPos arg0_mebe2ffb75b9741f1, BetterBlockPos arg1_mebe2ffb75b9741f1) {
      long local3_1_mebe2ffb75b9741f1 = System.currentTimeMillis();
      long[] local5_2_mebe2ffb75b9741f1 = this.edgeSkipBacks
         .compute(
            edgeKey(
               arg0_mebe2ffb75b9741f1.x,
               arg0_mebe2ffb75b9741f1.y,
               arg0_mebe2ffb75b9741f1.z,
               arg1_mebe2ffb75b9741f1.x,
               arg1_mebe2ffb75b9741f1.y,
               arg1_mebe2ffb75b9741f1.z
            ),
            (arg1_m83dab977a95032d2, arg2_m83dab977a95032d2) -> {
               if (arg2_m83dab977a95032d2 != null && local3_1_mebe2ffb75b9741f1 - arg2_m83dab977a95032d2[1] <= 30000L) {
                  if (local3_1_mebe2ffb75b9741f1 - arg2_m83dab977a95032d2[1] >= 500L) {
                     arg2_m83dab977a95032d2[0]++;
                  }

                  arg2_m83dab977a95032d2[1] = local3_1_mebe2ffb75b9741f1;
                  return (long[])arg2_m83dab977a95032d2;
               } else {
                  return new long[]{1L, local3_1_mebe2ffb75b9741f1};
               }
            }
         );
      if (this.edgeSkipBacks.size() > 256) {
         this.edgeSkipBacks.values().removeIf(arg1_m2a99a999c6439180 -> local3_1_mebe2ffb75b9741f1 - arg1_m2a99a999c6439180[1] > 30000L);
      }

      return (int)local5_2_mebe2ffb75b9741f1[0];
   }

   public WorldProvider getWorldProvider() {
      return this.worldProvider;
   }

   public MineProcess getMineProcess() {
      return this.mineProcess;
   }

   public void setCreativeFlyMode(boolean arg0_mf8670bec511982f9) {
      this.creativeFlyMode = arg0_mf8670bec511982f9;
   }

   public Baritone.TrapCells trapCellsNow() {
      Supplier<Baritone.TrapCells> local1_1_m2783604a5422d69c = this.trapGuard;
      return local1_1_m2783604a5422d69c != null && System.currentTimeMillis() - this.trapGuardAt <= 3000L ? local1_1_m2783604a5422d69c.get() : null;
   }

   public void setCreativeFlyStraight(boolean arg0_m202c1545f7967a4e) {
      this.creativeFlyStraight = arg0_m202c1545f7967a4e;
   }

   public void setCreativeFlyDigging(boolean arg0_m89ae69e828981030) {
      this.creativeFlyDigging = arg0_m89ae69e828981030;
   }

   public void registerBehavior(IBehavior arg0_m209f666ea5562b91) {
      this.gameEventHandler.registerEventListener(arg0_m209f666ea5562b91);
   }

   public static Executor getExecutor() {
      return threadPool;
   }

   public BuilderProcess getBuilderProcess() {
      return this.builderProcess;
   }

   public BlockPos getCreativeFlyDigTarget() {
      return this.creativeFlyDigTarget;
   }

   public void setTrapGuard(Supplier<Baritone.TrapCells> arg0_mff6282ad4b643217) {
      this.trapGuard = arg0_mff6282ad4b643217;
      this.trapGuardAt = System.currentTimeMillis();
   }

   public CommandManager getCommandManager() {
      return this.commandManager;
   }

   public WalkHumanizer getWalkHumanizer() {
      return this.walkHumanizer;
   }

   public FollowProcess getFollowProcess() {
      return this.followProcess;
   }

   public boolean isCreativeFlyStraight() {
      return this.creativeFlyStraight;
   }

   public void setCreativeFlyBrake(BlockPos arg0_m2f8a9730c83d99f6) {
      this.creativeFlyBrake = arg0_m2f8a9730c83d99f6;
   }

   public double getCreativeFlySpeed() {
      return this.creativeFlySpeed;
   }

   public static Settings settings() {
      return BaritoneAPI.getSettings();
   }

   public boolean isCreativeFlyLavaCareful() {
      return this.creativeFlyLavaCareful;
   }

   public <T extends IBaritoneProcess> T registerProcess(Function<Baritone, T> arg0_ma22c647ce7f9f49a) {
      T local2_1_ma22c647ce7f9f49a = (T)arg0_ma22c647ce7f9f49a.apply(this);
      this.pathingControlManager.registerProcess(local2_1_ma22c647ce7f9f49a);
      return local2_1_ma22c647ce7f9f49a;
   }

   public Set<Long> creativeFlyStuckSnapshot() {
      long local1_1_me73a64125dcd9ed3 = System.currentTimeMillis();
      this.creativeFlyStuck.values().removeIf(arg1_m84ce78a28c83d759 -> arg1_m84ce78a28c83d759 < local1_1_me73a64125dcd9ed3);
      return this.creativeFlyStuck.isEmpty() ? Collections.emptySet() : new HashSet<>(this.creativeFlyStuck.keySet());
   }

   public boolean isCreativeFlyMode() {
      return this.creativeFlyMode;
   }

   public CustomGoalProcess getCustomGoalProcess() {
      return this.customGoalProcess;
   }

   public boolean isCreativeFlyRelaxed() {
      return this.creativeFlyRelaxed;
   }

   public GetToBlockProcess getGetToBlockProcess() {
      return this.getToBlockProcess;
   }

   public SelectionManager getSelectionManager() {
      return this.selectionManager;
   }

   public void setCreativeFlyLavaCareful(boolean arg0_m9d5d660fdd7d24c3) {
      this.creativeFlyLavaCareful = arg0_m9d5d660fdd7d24c3;
   }

   public <T extends IBehavior> T registerBehavior(Function<Baritone, T> arg0_m2df1abdcc63b8eed) {
      T local2_1_m2df1abdcc63b8eed = (T)arg0_m2df1abdcc63b8eed.apply(this);
      this.registerBehavior(local2_1_m2df1abdcc63b8eed);
      return local2_1_m2df1abdcc63b8eed;
   }

   @Override
   public IEventBus getGameEventHandler() {
      return this.gameEventHandler;
   }

   public Path getDirectory() {
      return this.directory;
   }

   public InventoryPauserProcess getInventoryPauserProcess() {
      return this.inventoryPauserProcess;
   }

   public List<Avoidance> getThreatAvoidances() {
      return this.threatAvoidances;
   }

   public double getCreativeFlyDigDetour() {
      return this.creativeFlyDigDetour;
   }

   public LookBehavior getLookBehavior() {
      return this.lookBehavior;
   }

   public interface TrapCells {
      boolean trapped(int var1, int var2, int var3);
   }
}
