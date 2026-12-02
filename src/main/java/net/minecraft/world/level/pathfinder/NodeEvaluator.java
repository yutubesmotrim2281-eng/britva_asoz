package net.minecraft.world.level.pathfinder;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

public abstract class NodeEvaluator {
   protected PathfindingContext currentContext;
   protected Mob mob;
   protected final Int2ObjectMap<Node> nodes = new Int2ObjectOpenHashMap<>();
   protected int entityWidth;
   protected int entityHeight;
   protected int entityDepth;
   protected boolean canPassDoors = true;
   protected boolean canOpenDoors;
   protected boolean canFloat;
   protected boolean canWalkOverFences;

   public void setCanWalkOverFences(boolean arg0_m09b69c47aa9aee98) {
      this.canWalkOverFences = arg0_m09b69c47aa9aee98;
   }

   public void prepare(PathNavigationRegion arg0_m00c9b6c91f51a2d3, Mob arg1_m00c9b6c91f51a2d3) {
      this.currentContext = new PathfindingContext(arg0_m00c9b6c91f51a2d3, arg1_m00c9b6c91f51a2d3);
      this.mob = arg1_m00c9b6c91f51a2d3;
      this.nodes.clear();
      this.entityWidth = Mth.floor(arg1_m00c9b6c91f51a2d3.getBbWidth() + 1.0F);
      this.entityHeight = Mth.floor(arg1_m00c9b6c91f51a2d3.getBbHeight() + 1.0F);
      this.entityDepth = Mth.floor(arg1_m00c9b6c91f51a2d3.getBbWidth() + 1.0F);
   }

   public void setCanPassDoors(boolean arg0_m57e60078e2ad0f52) {
      this.canPassDoors = arg0_m57e60078e2ad0f52;
   }

   public static boolean isBurningBlock(BlockState arg0_mc8ecd81fb57745cf) {
      return arg0_mc8ecd81fb57745cf.is(BlockTags.FIRE)
         || arg0_mc8ecd81fb57745cf.is(Blocks.LAVA)
         || arg0_mc8ecd81fb57745cf.is(Blocks.MAGMA_BLOCK)
         || CampfireBlock.isLitCampfire(arg0_mc8ecd81fb57745cf)
         || arg0_mc8ecd81fb57745cf.is(Blocks.LAVA_CAULDRON);
   }

   public boolean canOpenDoors() {
      return this.canOpenDoors;
   }

   public void done() {
      this.currentContext = null;
      this.mob = null;
   }

   public boolean canPassDoors() {
      return this.canPassDoors;
   }

   public PathType getPathType(Mob arg0_m3981fc00c540ea9a, BlockPos arg1_m3981fc00c540ea9a) {
      return this.getPathType(
         new PathfindingContext(arg0_m3981fc00c540ea9a.level(), arg0_m3981fc00c540ea9a),
         arg1_m3981fc00c540ea9a.getX(),
         arg1_m3981fc00c540ea9a.getY(),
         arg1_m3981fc00c540ea9a.getZ()
      );
   }

   public boolean canFloat() {
      return this.canFloat;
   }

   public abstract int getNeighbors(Node[] var1, Node var2);

   public abstract Target getTarget(double var1, double var3, double var5);

   public abstract Node getStart();

   protected Node getNode(BlockPos arg0_mc5b2c3a82759a65c) {
      return this.getNode(arg0_mc5b2c3a82759a65c.getX(), arg0_mc5b2c3a82759a65c.getY(), arg0_mc5b2c3a82759a65c.getZ());
   }

   public boolean canWalkOverFences() {
      return this.canWalkOverFences;
   }

   public abstract PathType getPathType(PathfindingContext var1, int var2, int var3, int var4);

   protected Target getTargetNodeAt(double arg0_mc56b677309721f74, double arg1_mc56b677309721f74, double arg2_mc56b677309721f74) {
      return new Target(this.getNode(Mth.floor(arg0_mc56b677309721f74), Mth.floor(arg1_mc56b677309721f74), Mth.floor(arg2_mc56b677309721f74)));
   }

   public void setCanFloat(boolean arg0_mf518bfebc16f4710) {
      this.canFloat = arg0_mf518bfebc16f4710;
   }

   public abstract PathType getPathTypeOfMob(PathfindingContext var1, int var2, int var3, int var4, Mob var5);

   public void setCanOpenDoors(boolean arg0_m2cb6fac6fb4c2eea) {
      this.canOpenDoors = arg0_m2cb6fac6fb4c2eea;
   }

   protected Node getNode(int arg0_md23bfc7327546913, int arg1_md23bfc7327546913, int arg2_md23bfc7327546913) {
      return this.nodes
         .computeIfAbsent(
            Node.createHash(arg0_md23bfc7327546913, arg1_md23bfc7327546913, arg2_md23bfc7327546913),
            arg3_mef8584a644d504e1 -> new Node(arg0_md23bfc7327546913, arg1_md23bfc7327546913, arg2_md23bfc7327546913)
         );
   }
}
