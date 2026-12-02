package baritone.process;

import baritone.Baritone;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalComposite;
import baritone.api.pathing.goals.GoalNear;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.process.IFollowProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.BetterBlockPos;
import baritone.utils.BaritoneProcessHelper;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public final class FollowProcess extends BaritoneProcessHelper implements IFollowProcess {
   private Predicate<Entity> filter;
   private List<Entity> cache;
   private boolean into;

   private boolean followable(Entity arg0_m2b8b3378f64289aa) {
      if (arg0_m2b8b3378f64289aa == null) {
         return false;
      }

      if (!arg0_m2b8b3378f64289aa.isAlive()) {
         return false;
      }

      if (arg0_m2b8b3378f64289aa.equals(this.ctx.player())) {
         return false;
      }

      int local2_4_m2b8b3378f64289aa = Baritone.settings().followTargetMaxDistance.value;
      return local2_4_m2b8b3378f64289aa != 0
            && arg0_m2b8b3378f64289aa.distanceToSqr(this.ctx.player()) > local2_4_m2b8b3378f64289aa * local2_4_m2b8b3378f64289aa
         ? false
         : this.ctx.entitiesStream().anyMatch(arg0_m2b8b3378f64289aa::equals);
   }

   @Override
   public Predicate<Entity> currentFilter() {
      return this.filter;
   }

   private void scanWorld() {
      this.cache = this.ctx.entitiesStream().filter(this::followable).filter(this.filter).distinct().collect(Collectors.toList());
   }

   public FollowProcess(Baritone arg0_m9dcadd91bd74d86e) {
      super(arg0_m9dcadd91bd74d86e);
   }

   @Override
   public void onLostControl() {
      this.filter = null;
      this.cache = null;
   }

   @Override
   public void follow(Predicate<Entity> arg0_m71a18656f1902a9f) {
      this.filter = arg0_m71a18656f1902a9f;
      this.into = false;
   }

   private Goal towards(Entity arg0_mca2c7dd0595e71fe) {
      BlockPos local2_5_mca2c7dd0595e71fe;
      if (Baritone.settings().followOffsetDistance.value != 0.0 && !this.into) {
         GoalXZ local3_4_mca2c7dd0595e71fe = GoalXZ.fromDirection(
            arg0_mca2c7dd0595e71fe.position(), Baritone.settings().followOffsetDirection.value, Baritone.settings().followOffsetDistance.value
         );
         local2_5_mca2c7dd0595e71fe = new BetterBlockPos(
            local3_4_mca2c7dd0595e71fe.getX(), arg0_mca2c7dd0595e71fe.position().y, local3_4_mca2c7dd0595e71fe.getZ()
         );
      } else {
         local2_5_mca2c7dd0595e71fe = arg0_mca2c7dd0595e71fe.blockPosition();
      }

      return this.into ? new GoalBlock(local2_5_mca2c7dd0595e71fe) : new GoalNear(local2_5_mca2c7dd0595e71fe, Baritone.settings().followRadius.value);
   }

   @Override
   public PathingCommand onTick(boolean arg0_m1a092bbb72eaa5b7, boolean arg1_m1a092bbb72eaa5b7) {
      this.scanWorld();
      Goal local3_1_m1a092bbb72eaa5b7 = new GoalComposite(this.cache.stream().map(this::towards).toArray(Goal[]::new));
      return new PathingCommand(local3_1_m1a092bbb72eaa5b7, PathingCommandType.REVALIDATE_GOAL_AND_PATH);
   }

   @Override
   public List<Entity> following() {
      return this.cache;
   }

   @Override
   public boolean isActive() {
      if (this.filter == null) {
         return false;
      }

      this.scanWorld();
      return !this.cache.isEmpty();
   }

   @Override
   public String displayName0() {
      return "Following " + this.cache;
   }

   @Override
   public void pickup(Predicate<ItemStack> arg0_mfbd44b5aea86415e) {
      this.filter = arg1_m788695574ae78d35 -> arg1_m788695574ae78d35 instanceof ItemEntity
         && arg0_mfbd44b5aea86415e.test(((ItemEntity)arg1_m788695574ae78d35).getItem());
      this.into = true;
   }
}
