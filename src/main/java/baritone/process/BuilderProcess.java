package baritone.process;

import baritone.Baritone;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalComposite;
import baritone.api.pathing.goals.GoalGetToBlock;
import baritone.api.process.IBuilderProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.schematic.FillSchematic;
import baritone.api.schematic.ISchematic;
import baritone.api.schematic.IStaticSchematic;
import baritone.api.schematic.MaskSchematic;
import baritone.api.schematic.MirroredSchematic;
import baritone.api.schematic.RotatedSchematic;
import baritone.api.schematic.SubstituteSchematic;
import baritone.api.schematic.format.ISchematicFormat;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.RayTraceUtils;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.SettingsUtil;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.utils.BaritoneProcessHelper;
import baritone.utils.BlockStateInterface;
import baritone.utils.PathingCommandContext;
import baritone.utils.schematic.MapArtSchematic;
import baritone.utils.schematic.SchematicSystem;
import baritone.utils.schematic.SelectionSchematic;
import baritone.utils.schematic.litematica.LitematicaHelper;
import baritone.utils.schematic.schematica.SchematicaHelper;
import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Tuple;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BuilderProcess extends BaritoneProcessHelper implements IBuilderProcess {
   private final SmoothAim aim = new SmoothAim();
   private static final Set<Property<?>> ORIENTATION_PROPS = ImmutableSet.of(
      RotatedPillarBlock.AXIS,
      HorizontalDirectionalBlock.FACING,
      StairBlock.FACING,
      StairBlock.HALF,
      StairBlock.SHAPE,
      PipeBlock.NORTH,
      PipeBlock.EAST,
      PipeBlock.SOUTH,
      PipeBlock.WEST,
      PipeBlock.UP,
      TrapDoorBlock.OPEN,
      TrapDoorBlock.HALF
   );
   private HashSet<BetterBlockPos> incorrectPositions;
   private LongOpenHashSet observedCompleted;
   private String name;
   private ISchematic realSchematic;
   private ISchematic schematic;
   private Vec3i origin;
   private int ticks;
   private boolean paused;
   private int layer;
   private int numRepeats;
   private List<BlockState> approxPlaceable;
   public int stopAtHeight = 0;

   private List<BlockState> approxPlaceable(int arg0_m8338171c320bcc82) {
      List<BlockState> local2_1_m8338171c320bcc82 = new ArrayList<>();

      for (int local3_2_m8338171c320bcc82 = 0; local3_2_m8338171c320bcc82 < arg0_m8338171c320bcc82; local3_2_m8338171c320bcc82++) {
         ItemStack local4_3_m8338171c320bcc82 = this.ctx.player().getInventory().items.get(local3_2_m8338171c320bcc82);
         if (!local4_3_m8338171c320bcc82.isEmpty() && local4_3_m8338171c320bcc82.getItem() instanceof BlockItem) {
            BlockState local5_6_m8338171c320bcc82 = ((BlockItem)local4_3_m8338171c320bcc82.getItem())
               .getBlock()
               .getStateForPlacement(
                  new BlockPlaceContext(
                     new UseOnContext(
                        this.ctx.world(),
                        this.ctx.player(),
                        InteractionHand.MAIN_HAND,
                        local4_3_m8338171c320bcc82,
                        new BlockHitResult(
                           new Vec3(this.ctx.player().position().x, this.ctx.player().position().y, this.ctx.player().position().z),
                           Direction.UP,
                           this.ctx.playerFeet(),
                           false
                        )
                     ) {}
                  )
               );
            if (local5_6_m8338171c320bcc82 != null) {
               local2_1_m8338171c320bcc82.add(local5_6_m8338171c320bcc82);
            } else {
               local2_1_m8338171c320bcc82.add(Blocks.AIR.defaultBlockState());
            }
         } else {
            local2_1_m8338171c320bcc82.add(Blocks.AIR.defaultBlockState());
         }
      }

      return local2_1_m8338171c320bcc82;
   }

   private Optional<Tuple<BetterBlockPos, Rotation>> toBreakNearPlayer(BuilderProcess.BuilderCalculationContext arg0_md300ffc997037228) {
      BetterBlockPos local2_1_md300ffc997037228 = this.ctx.playerFeet();
      BetterBlockPos local3_2_md300ffc997037228 = this.baritone.getPathingBehavior().pathStart();

      for (int local4_3_md300ffc997037228 = -5; local4_3_md300ffc997037228 <= 5; local4_3_md300ffc997037228++) {
         for (int local5_6_md300ffc997037228 = Baritone.settings().breakFromAbove.value ? -1 : 0; local5_6_md300ffc997037228 <= 5; local5_6_md300ffc997037228++) {
            for (int local6_7_md300ffc997037228 = -5; local6_7_md300ffc997037228 <= 5; local6_7_md300ffc997037228++) {
               int local7_8_md300ffc997037228 = local2_1_md300ffc997037228.x + local4_3_md300ffc997037228;
               int local8_9_md300ffc997037228 = local2_1_md300ffc997037228.y + local5_6_md300ffc997037228;
               int local9_10_md300ffc997037228 = local2_1_md300ffc997037228.z + local6_7_md300ffc997037228;
               if (local5_6_md300ffc997037228 != -1
                  || local7_8_md300ffc997037228 != local3_2_md300ffc997037228.x
                  || local9_10_md300ffc997037228 != local3_2_md300ffc997037228.z) {
                  BlockState local10_12_md300ffc997037228 = arg0_md300ffc997037228.getSchematic(
                     local7_8_md300ffc997037228,
                     local8_9_md300ffc997037228,
                     local9_10_md300ffc997037228,
                     arg0_md300ffc997037228.bsi.get0(local7_8_md300ffc997037228, local8_9_md300ffc997037228, local9_10_md300ffc997037228)
                  );
                  if (local10_12_md300ffc997037228 != null) {
                     BlockState local11_14_md300ffc997037228 = arg0_md300ffc997037228.bsi
                        .get0(local7_8_md300ffc997037228, local8_9_md300ffc997037228, local9_10_md300ffc997037228);
                     if (!(local11_14_md300ffc997037228.getBlock() instanceof AirBlock)
                        && local11_14_md300ffc997037228.getBlock() != Blocks.WATER
                        && local11_14_md300ffc997037228.getBlock() != Blocks.LAVA
                        && !valid(local11_14_md300ffc997037228, local10_12_md300ffc997037228, false)) {
                        BetterBlockPos local12_15_md300ffc997037228 = new BetterBlockPos(
                           local7_8_md300ffc997037228, local8_9_md300ffc997037228, local9_10_md300ffc997037228
                        );
                        Optional<Rotation> local13_16_md300ffc997037228 = RotationUtils.reachable(
                           this.ctx, local12_15_md300ffc997037228, this.ctx.playerController().getBlockReachDistance()
                        );
                        if (local13_16_md300ffc997037228.isPresent()) {
                           return Optional.of(new Tuple<>(local12_15_md300ffc997037228, local13_16_md300ffc997037228.get()));
                        }
                     }
                  }
               }
            }
         }
      }

      return Optional.empty();
   }

   @Override
   public List<BlockState> getApproxPlaceable() {
      return new ArrayList<>(this.approxPlaceable);
   }

   @Override
   public void onLostControl() {
      this.incorrectPositions = null;
      this.name = null;
      this.schematic = null;
      this.realSchematic = null;
      this.layer = Baritone.settings().startAtLayer.value;
      this.numRepeats = 0;
      this.paused = false;
      this.observedCompleted = null;
   }

   private Optional<BuilderProcess.Placement> searchForPlacables(
      BuilderProcess.BuilderCalculationContext arg0_mf1132aa357f0ef6c, List<BlockState> arg1_mf1132aa357f0ef6c
   ) {
      BetterBlockPos local3_1_mf1132aa357f0ef6c = this.ctx.playerFeet();

      for (int local4_2_mf1132aa357f0ef6c = -5; local4_2_mf1132aa357f0ef6c <= 5; local4_2_mf1132aa357f0ef6c++) {
         for (int local5_3_mf1132aa357f0ef6c = -5; local5_3_mf1132aa357f0ef6c <= 1; local5_3_mf1132aa357f0ef6c++) {
            for (int local6_4_mf1132aa357f0ef6c = -5; local6_4_mf1132aa357f0ef6c <= 5; local6_4_mf1132aa357f0ef6c++) {
               int local7_5_mf1132aa357f0ef6c = local3_1_mf1132aa357f0ef6c.x + local4_2_mf1132aa357f0ef6c;
               int local8_6_mf1132aa357f0ef6c = local3_1_mf1132aa357f0ef6c.y + local5_3_mf1132aa357f0ef6c;
               int local9_7_mf1132aa357f0ef6c = local3_1_mf1132aa357f0ef6c.z + local6_4_mf1132aa357f0ef6c;
               BlockState local10_8_mf1132aa357f0ef6c = arg0_mf1132aa357f0ef6c.getSchematic(
                  local7_5_mf1132aa357f0ef6c,
                  local8_6_mf1132aa357f0ef6c,
                  local9_7_mf1132aa357f0ef6c,
                  arg0_mf1132aa357f0ef6c.bsi.get0(local7_5_mf1132aa357f0ef6c, local8_6_mf1132aa357f0ef6c, local9_7_mf1132aa357f0ef6c)
               );
               if (local10_8_mf1132aa357f0ef6c != null) {
                  BlockState local11_10_mf1132aa357f0ef6c = arg0_mf1132aa357f0ef6c.bsi
                     .get0(local7_5_mf1132aa357f0ef6c, local8_6_mf1132aa357f0ef6c, local9_7_mf1132aa357f0ef6c);
                  if (MovementHelper.isReplaceable(
                        local7_5_mf1132aa357f0ef6c,
                        local8_6_mf1132aa357f0ef6c,
                        local9_7_mf1132aa357f0ef6c,
                        local11_10_mf1132aa357f0ef6c,
                        arg0_mf1132aa357f0ef6c.bsi
                     )
                     && !valid(local11_10_mf1132aa357f0ef6c, local10_8_mf1132aa357f0ef6c, false)
                     && (
                        local5_3_mf1132aa357f0ef6c != 1
                           || !(
                              arg0_mf1132aa357f0ef6c.bsi
                                 .get0(local7_5_mf1132aa357f0ef6c, local8_6_mf1132aa357f0ef6c + 1, local9_7_mf1132aa357f0ef6c)
                                 .getBlock() instanceof AirBlock
                           )
                     )) {
                     arg1_mf1132aa357f0ef6c.add(local10_8_mf1132aa357f0ef6c);
                     Optional<BuilderProcess.Placement> local12_12_mf1132aa357f0ef6c = this.possibleToPlace(
                        local10_8_mf1132aa357f0ef6c,
                        local7_5_mf1132aa357f0ef6c,
                        local8_6_mf1132aa357f0ef6c,
                        local9_7_mf1132aa357f0ef6c,
                        arg0_mf1132aa357f0ef6c.bsi
                     );
                     if (local12_12_mf1132aa357f0ef6c.isPresent()) {
                        return local12_12_mf1132aa357f0ef6c;
                     }
                  }
               }
            }
         }
      }

      return Optional.empty();
   }

   @Override
   public String displayName0() {
      return this.paused ? "Builder Paused" : "Building " + this.name;
   }

   @Override
   public Optional<Integer> getMaxLayer() {
      return Baritone.settings().buildInLayers.value ? Optional.of(this.stopAtHeight) : Optional.empty();
   }

   @Override
   public void clearArea(BlockPos arg0_md1edf4a2e30961d4, BlockPos arg1_md1edf4a2e30961d4) {
      BlockPos local3_1_md1edf4a2e30961d4 = new BlockPos(
         Math.min(arg0_md1edf4a2e30961d4.getX(), arg1_md1edf4a2e30961d4.getX()),
         Math.min(arg0_md1edf4a2e30961d4.getY(), arg1_md1edf4a2e30961d4.getY()),
         Math.min(arg0_md1edf4a2e30961d4.getZ(), arg1_md1edf4a2e30961d4.getZ())
      );
      int local4_2_md1edf4a2e30961d4 = Math.abs(arg0_md1edf4a2e30961d4.getX() - arg1_md1edf4a2e30961d4.getX()) + 1;
      int local5_3_md1edf4a2e30961d4 = Math.abs(arg0_md1edf4a2e30961d4.getY() - arg1_md1edf4a2e30961d4.getY()) + 1;
      int local6_4_md1edf4a2e30961d4 = Math.abs(arg0_md1edf4a2e30961d4.getZ() - arg1_md1edf4a2e30961d4.getZ()) + 1;
      this.build(
         "clear area",
         new FillSchematic(local4_2_md1edf4a2e30961d4, local5_3_md1edf4a2e30961d4, local6_4_md1edf4a2e30961d4, Blocks.AIR.defaultBlockState()),
         local3_1_md1edf4a2e30961d4
      );
   }

   @Override
   public void pause() {
      this.paused = true;
   }

   private static boolean valid(BlockState arg0_m06c158d31ac1484a, BlockState arg1_m06c158d31ac1484a, boolean arg2_m06c158d31ac1484a) {
      if (arg1_m06c158d31ac1484a == null) {
         return true;
      } else if (arg0_m06c158d31ac1484a.getBlock() instanceof LiquidBlock && Baritone.settings().okIfWater.value) {
         return true;
      } else if (arg0_m06c158d31ac1484a.getBlock() instanceof AirBlock && arg1_m06c158d31ac1484a.getBlock() instanceof AirBlock) {
         return true;
      } else if (arg0_m06c158d31ac1484a.getBlock() instanceof AirBlock && Baritone.settings().okIfAir.value.contains(arg1_m06c158d31ac1484a.getBlock())) {
         return true;
      } else if (arg1_m06c158d31ac1484a.getBlock() instanceof AirBlock
         && Baritone.settings().buildIgnoreBlocks.value.contains(arg0_m06c158d31ac1484a.getBlock())) {
         return true;
      } else if (!(arg0_m06c158d31ac1484a.getBlock() instanceof AirBlock) && Baritone.settings().buildIgnoreExisting.value && !arg2_m06c158d31ac1484a) {
         return true;
      } else if (Baritone.settings()
            .buildValidSubstitutes
            .value
            .getOrDefault(arg1_m06c158d31ac1484a.getBlock(), Collections.emptyList())
            .contains(arg0_m06c158d31ac1484a.getBlock())
         && !arg2_m06c158d31ac1484a) {
         return true;
      } else {
         return arg0_m06c158d31ac1484a.equals(arg1_m06c158d31ac1484a) ? true : sameBlockstate(arg0_m06c158d31ac1484a, arg1_m06c158d31ac1484a);
      }
   }

   private void recalcNearby(BuilderProcess.BuilderCalculationContext arg0_m3693738b9990353d) {
      BetterBlockPos local2_1_m3693738b9990353d = this.ctx.playerFeet();
      int local3_2_m3693738b9990353d = Baritone.settings().builderTickScanRadius.value;

      for (int local4_3_m3693738b9990353d = -local3_2_m3693738b9990353d; local4_3_m3693738b9990353d <= local3_2_m3693738b9990353d; local4_3_m3693738b9990353d++) {
         for (int local5_4_m3693738b9990353d = -local3_2_m3693738b9990353d;
            local5_4_m3693738b9990353d <= local3_2_m3693738b9990353d;
            local5_4_m3693738b9990353d++
         ) {
            for (int local6_5_m3693738b9990353d = -local3_2_m3693738b9990353d;
               local6_5_m3693738b9990353d <= local3_2_m3693738b9990353d;
               local6_5_m3693738b9990353d++
            ) {
               int local7_6_m3693738b9990353d = local2_1_m3693738b9990353d.x + local4_3_m3693738b9990353d;
               int local8_7_m3693738b9990353d = local2_1_m3693738b9990353d.y + local5_4_m3693738b9990353d;
               int local9_8_m3693738b9990353d = local2_1_m3693738b9990353d.z + local6_5_m3693738b9990353d;
               BlockState local10_9_m3693738b9990353d = arg0_m3693738b9990353d.getSchematic(
                  local7_6_m3693738b9990353d,
                  local8_7_m3693738b9990353d,
                  local9_8_m3693738b9990353d,
                  arg0_m3693738b9990353d.bsi.get0(local7_6_m3693738b9990353d, local8_7_m3693738b9990353d, local9_8_m3693738b9990353d)
               );
               if (local10_9_m3693738b9990353d != null) {
                  BetterBlockPos local11_10_m3693738b9990353d = new BetterBlockPos(
                     local7_6_m3693738b9990353d, local8_7_m3693738b9990353d, local9_8_m3693738b9990353d
                  );
                  if (valid(
                     arg0_m3693738b9990353d.bsi.get0(local7_6_m3693738b9990353d, local8_7_m3693738b9990353d, local9_8_m3693738b9990353d),
                     local10_9_m3693738b9990353d,
                     false
                  )) {
                     this.incorrectPositions.remove(local11_10_m3693738b9990353d);
                     this.observedCompleted.add(BetterBlockPos.longHash(local11_10_m3693738b9990353d));
                  } else {
                     this.incorrectPositions.add(local11_10_m3693738b9990353d);
                     this.observedCompleted.remove(BetterBlockPos.longHash(local11_10_m3693738b9990353d));
                  }
               }
            }
         }
      }
   }

   public boolean placementPlausible(BlockPos arg0_m66a2a4bfb9bef04b, BlockState arg1_m66a2a4bfb9bef04b) {
      VoxelShape local3_1_m66a2a4bfb9bef04b = arg1_m66a2a4bfb9bef04b.getCollisionShape(this.ctx.world(), arg0_m66a2a4bfb9bef04b);
      return local3_1_m66a2a4bfb9bef04b.isEmpty()
         || this.ctx
            .world()
            .isUnobstructed(null, local3_1_m66a2a4bfb9bef04b.move(arg0_m66a2a4bfb9bef04b.getX(), arg0_m66a2a4bfb9bef04b.getY(), arg0_m66a2a4bfb9bef04b.getZ()));
   }

   public BuilderProcess(Baritone arg0_m15cb20b56b3365d7) {
      super(arg0_m15cb20b56b3365d7);
   }

   private void trim() {
      HashSet<BetterBlockPos> local1_1_m88709d9bfa36ade5 = new HashSet<>(this.incorrectPositions);
      local1_1_m88709d9bfa36ade5.removeIf(arg0_m9b65abbe0d98cd5e -> arg0_m9b65abbe0d98cd5e.distSqr(this.ctx.player().blockPosition()) > 200.0);
      if (!local1_1_m88709d9bfa36ade5.isEmpty()) {
         this.incorrectPositions = local1_1_m88709d9bfa36ade5;
      }
   }

   @Override
   public void build(String arg0_m0df5ac8eda853905, ISchematic arg1_m0df5ac8eda853905, Vec3i arg2_m0df5ac8eda853905) {
      this.name = arg0_m0df5ac8eda853905;
      this.schematic = arg1_m0df5ac8eda853905;
      this.realSchematic = null;
      boolean local4_1_m0df5ac8eda853905 = arg1_m0df5ac8eda853905 instanceof SelectionSchematic;
      if (!Baritone.settings().buildSubstitutes.value.isEmpty()) {
         this.schematic = new SubstituteSchematic(this.schematic, Baritone.settings().buildSubstitutes.value);
      }

      if (Baritone.settings().buildSchematicMirror.value != Mirror.NONE) {
         this.schematic = new MirroredSchematic(this.schematic, Baritone.settings().buildSchematicMirror.value);
      }

      if (Baritone.settings().buildSchematicRotation.value != net.minecraft.world.level.block.Rotation.NONE) {
         this.schematic = new RotatedSchematic(this.schematic, Baritone.settings().buildSchematicRotation.value);
      }

      this.schematic = new MaskSchematic(this.schematic) {
         @Override
         public boolean partOfMask(int arg0_mcbde3c5b970e1c8f, int arg1_mcbde3c5b970e1c8f, int arg2_mcbde3c5b970e1c8f, BlockState arg3_mcbde3c5b970e1c8f) {
            return !Baritone.settings()
               .buildSkipBlocks
               .value
               .contains(
                  this.desiredState(arg0_mcbde3c5b970e1c8f, arg1_mcbde3c5b970e1c8f, arg2_mcbde3c5b970e1c8f, arg3_mcbde3c5b970e1c8f, Collections.emptyList())
                     .getBlock()
               );
         }
      };
      int local5_5_m0df5ac8eda853905 = arg2_m0df5ac8eda853905.getX();
      int local6_6_m0df5ac8eda853905 = arg2_m0df5ac8eda853905.getY();
      int local7_7_m0df5ac8eda853905 = arg2_m0df5ac8eda853905.getZ();
      if (Baritone.settings().schematicOrientationX.value) {
         local5_5_m0df5ac8eda853905 += arg1_m0df5ac8eda853905.widthX();
      }

      if (Baritone.settings().schematicOrientationY.value) {
         local6_6_m0df5ac8eda853905 += arg1_m0df5ac8eda853905.heightY();
      }

      if (Baritone.settings().schematicOrientationZ.value) {
         local7_7_m0df5ac8eda853905 += arg1_m0df5ac8eda853905.lengthZ();
      }

      this.origin = new Vec3i(local5_5_m0df5ac8eda853905, local6_6_m0df5ac8eda853905, local7_7_m0df5ac8eda853905);
      this.paused = false;
      this.layer = Baritone.settings().startAtLayer.value;
      this.stopAtHeight = arg1_m0df5ac8eda853905.heightY();
      if (Baritone.settings().buildOnlySelection.value && local4_1_m0df5ac8eda853905) {
         if (this.baritone.getSelectionManager().getSelections().length == 0) {
            this.logDirect("Poor little kitten forgot to set a selection while BuildOnlySelection is true");
            this.stopAtHeight = 0;
         } else if (Baritone.settings().buildInLayers.value) {
            OptionalInt local8_12_m0df5ac8eda853905 = Stream.of(this.baritone.getSelectionManager().getSelections())
               .mapToInt(arg0_m1d0106d92f890288 -> arg0_m1d0106d92f890288.min().y)
               .min();
            OptionalInt local9_13_m0df5ac8eda853905 = Stream.of(this.baritone.getSelectionManager().getSelections())
               .mapToInt(arg0_meaa2cb11697f34b7 -> arg0_meaa2cb11697f34b7.max().y)
               .max();
            if (local8_12_m0df5ac8eda853905.isPresent() && local9_13_m0df5ac8eda853905.isPresent()) {
               int local10_16_m0df5ac8eda853905 = Baritone.settings().layerOrder.value
                  ? local6_6_m0df5ac8eda853905 + arg1_m0df5ac8eda853905.heightY() - local9_13_m0df5ac8eda853905.getAsInt()
                  : local8_12_m0df5ac8eda853905.getAsInt() - local6_6_m0df5ac8eda853905;
               this.stopAtHeight = (
                     Baritone.settings().layerOrder.value
                        ? local6_6_m0df5ac8eda853905 + arg1_m0df5ac8eda853905.heightY() - local8_12_m0df5ac8eda853905.getAsInt()
                        : local9_13_m0df5ac8eda853905.getAsInt() - local6_6_m0df5ac8eda853905
                  )
                  + 1;
               this.layer = Math.max(this.layer, local10_16_m0df5ac8eda853905 / Baritone.settings().layerHeight.value);
               this.logDebug(String.format("Schematic starts at y=%s with height %s", local6_6_m0df5ac8eda853905, arg1_m0df5ac8eda853905.heightY()));
               this.logDebug(
                  String.format("Selection starts at y=%s and ends at y=%s", local8_12_m0df5ac8eda853905.getAsInt(), local9_13_m0df5ac8eda853905.getAsInt())
               );
               this.logDebug(String.format("Considering relevant height %s - %s", local10_16_m0df5ac8eda853905, this.stopAtHeight));
            }
         }
      }

      this.numRepeats = 0;
      this.observedCompleted = new LongOpenHashSet();
      this.incorrectPositions = null;
   }

   private static boolean sameBlockstate(BlockState arg0_me7131e87c0efb43b, BlockState arg1_me7131e87c0efb43b) {
      if (arg0_me7131e87c0efb43b.getBlock() != arg1_me7131e87c0efb43b.getBlock()) {
         return false;
      }

      boolean local2_2_me7131e87c0efb43b = Baritone.settings().buildIgnoreDirection.value;
      List<String> local3_3_me7131e87c0efb43b = Baritone.settings().buildIgnoreProperties.value;
      if (!local2_2_me7131e87c0efb43b && local3_3_me7131e87c0efb43b.isEmpty()) {
         return arg0_me7131e87c0efb43b.equals(arg1_me7131e87c0efb43b);
      }

      Map<Property<?>, Comparable<?>> local4_5_me7131e87c0efb43b = arg0_me7131e87c0efb43b.getValues();
      Map<Property<?>, Comparable<?>> local5_6_me7131e87c0efb43b = arg1_me7131e87c0efb43b.getValues();

      for (Property<?> local7_8_me7131e87c0efb43b : local4_5_me7131e87c0efb43b.keySet()) {
         if (local4_5_me7131e87c0efb43b.get(local7_8_me7131e87c0efb43b) != local5_6_me7131e87c0efb43b.get(local7_8_me7131e87c0efb43b)
            && (!local2_2_me7131e87c0efb43b || !ORIENTATION_PROPS.contains(local7_8_me7131e87c0efb43b))
            && !local3_3_me7131e87c0efb43b.contains(local7_8_me7131e87c0efb43b.getName())) {
            return false;
         }
      }

      return true;
   }

   private void fullRecalc(BuilderProcess.BuilderCalculationContext arg0_mb57e4d820899aa15) {
      this.incorrectPositions = new HashSet<>();

      for (int local2_1_mb57e4d820899aa15 = 0; local2_1_mb57e4d820899aa15 < this.schematic.heightY(); local2_1_mb57e4d820899aa15++) {
         for (int local3_2_mb57e4d820899aa15 = 0; local3_2_mb57e4d820899aa15 < this.schematic.lengthZ(); local3_2_mb57e4d820899aa15++) {
            for (int local4_3_mb57e4d820899aa15 = 0; local4_3_mb57e4d820899aa15 < this.schematic.widthX(); local4_3_mb57e4d820899aa15++) {
               int local5_4_mb57e4d820899aa15 = local4_3_mb57e4d820899aa15 + this.origin.getX();
               int local6_5_mb57e4d820899aa15 = local2_1_mb57e4d820899aa15 + this.origin.getY();
               int local7_6_mb57e4d820899aa15 = local3_2_mb57e4d820899aa15 + this.origin.getZ();
               BlockState local8_7_mb57e4d820899aa15 = arg0_mb57e4d820899aa15.bsi
                  .get0(local5_4_mb57e4d820899aa15, local6_5_mb57e4d820899aa15, local7_6_mb57e4d820899aa15);
               if (this.schematic.inSchematic(local4_3_mb57e4d820899aa15, local2_1_mb57e4d820899aa15, local3_2_mb57e4d820899aa15, local8_7_mb57e4d820899aa15)) {
                  if (arg0_mb57e4d820899aa15.bsi.worldContainsLoadedChunk(local5_4_mb57e4d820899aa15, local7_6_mb57e4d820899aa15)) {
                     if (valid(
                        arg0_mb57e4d820899aa15.bsi.get0(local5_4_mb57e4d820899aa15, local6_5_mb57e4d820899aa15, local7_6_mb57e4d820899aa15),
                        this.schematic
                           .desiredState(
                              local4_3_mb57e4d820899aa15,
                              local2_1_mb57e4d820899aa15,
                              local3_2_mb57e4d820899aa15,
                              local8_7_mb57e4d820899aa15,
                              this.approxPlaceable
                           ),
                        false
                     )) {
                        this.observedCompleted.add(BetterBlockPos.longHash(local5_4_mb57e4d820899aa15, local6_5_mb57e4d820899aa15, local7_6_mb57e4d820899aa15));
                     } else {
                        this.incorrectPositions.add(new BetterBlockPos(local5_4_mb57e4d820899aa15, local6_5_mb57e4d820899aa15, local7_6_mb57e4d820899aa15));
                        this.observedCompleted
                           .remove(BetterBlockPos.longHash(local5_4_mb57e4d820899aa15, local6_5_mb57e4d820899aa15, local7_6_mb57e4d820899aa15));
                        if (this.incorrectPositions.size() > Baritone.settings().incorrectSize.value) {
                           return;
                        }
                     }
                  } else if (!this.observedCompleted
                     .contains(BetterBlockPos.longHash(local5_4_mb57e4d820899aa15, local6_5_mb57e4d820899aa15, local7_6_mb57e4d820899aa15))) {
                     this.incorrectPositions.add(new BetterBlockPos(local5_4_mb57e4d820899aa15, local6_5_mb57e4d820899aa15, local7_6_mb57e4d820899aa15));
                     if (this.incorrectPositions.size() > Baritone.settings().incorrectSize.value) {
                        return;
                     }
                  }
               }
            }
         }
      }
   }

   private Goal breakGoal(BlockPos arg0_m8fd28350de4e94ce, BuilderProcess.BuilderCalculationContext arg1_m8fd28350de4e94ce) {
      return Baritone.settings().goalBreakFromAbove.value
            && arg1_m8fd28350de4e94ce.bsi.get0(arg0_m8fd28350de4e94ce.above()).getBlock() instanceof AirBlock
            && arg1_m8fd28350de4e94ce.bsi.get0(arg0_m8fd28350de4e94ce.above(2)).getBlock() instanceof AirBlock
         ? new BuilderProcess.JankyGoalComposite(
            new BuilderProcess.GoalBreak(arg0_m8fd28350de4e94ce),
            new GoalGetToBlock(arg0_m8fd28350de4e94ce.above()) {
               @Override
               public boolean isInGoal(int arg0_m1f2e8f194d315c2e, int arg1_m1f2e8f194d315c2e, int arg2_m1f2e8f194d315c2e) {
                  return arg1_m1f2e8f194d315c2e <= this.y
                        && (arg0_m1f2e8f194d315c2e != this.x || arg1_m1f2e8f194d315c2e != this.y || arg2_m1f2e8f194d315c2e != this.z)
                     ? super.isInGoal(arg0_m1f2e8f194d315c2e, arg1_m1f2e8f194d315c2e, arg2_m1f2e8f194d315c2e)
                     : false;
               }
            }
         )
         : new BuilderProcess.GoalBreak(arg0_m8fd28350de4e94ce);
   }

   private static Vec3[] aabbSideMultipliers(Direction arg0_m2feb869f1f1ba3ce) {
      switch (arg0_m2feb869f1f1ba3ce) {
         case UP:
            return new Vec3[]{new Vec3(0.5, 1.0, 0.5), new Vec3(0.1, 1.0, 0.5), new Vec3(0.9, 1.0, 0.5), new Vec3(0.5, 1.0, 0.1), new Vec3(0.5, 1.0, 0.9)};
         case DOWN:
            return new Vec3[]{new Vec3(0.5, 0.0, 0.5), new Vec3(0.1, 0.0, 0.5), new Vec3(0.9, 0.0, 0.5), new Vec3(0.5, 0.0, 0.1), new Vec3(0.5, 0.0, 0.9)};
         case NORTH:
         case SOUTH:
         case EAST:
         case WEST:
            double local1_6_m2feb869f1f1ba3ce = arg0_m2feb869f1f1ba3ce.getStepX() == 0 ? 0.5 : (1 + arg0_m2feb869f1f1ba3ce.getStepX()) / 2.0;
            double local3_9_m2feb869f1f1ba3ce = arg0_m2feb869f1f1ba3ce.getStepZ() == 0 ? 0.5 : (1 + arg0_m2feb869f1f1ba3ce.getStepZ()) / 2.0;
            return new Vec3[]{
               new Vec3(local1_6_m2feb869f1f1ba3ce, 0.25, local3_9_m2feb869f1f1ba3ce), new Vec3(local1_6_m2feb869f1f1ba3ce, 0.75, local3_9_m2feb869f1f1ba3ce)
            };
         default:
            throw new IllegalStateException("Unexpected side " + arg0_m2feb869f1f1ba3ce);
      }
   }

   @Override
   public boolean build(String arg0_me41997971b64c95e, File arg1_me41997971b64c95e, Vec3i arg2_me41997971b64c95e) {
      Optional<ISchematicFormat> local4_1_me41997971b64c95e = SchematicSystem.INSTANCE.getByFile(arg1_me41997971b64c95e);
      if (!local4_1_me41997971b64c95e.isPresent()) {
         return false;
      }

      IStaticSchematic local5_3_me41997971b64c95e;
      try {
         local5_3_me41997971b64c95e = local4_1_me41997971b64c95e.get().parse(new FileInputStream(arg1_me41997971b64c95e));
      } catch (Exception local6_5_me41997971b64c95e) {
         local6_5_me41997971b64c95e.printStackTrace();
         return false;
      }

      ISchematic local6_7_me41997971b64c95e = this.applyMapArtAndSelection(arg2_me41997971b64c95e, local5_3_me41997971b64c95e);
      this.build(arg0_me41997971b64c95e, local6_7_me41997971b64c95e, arg2_me41997971b64c95e);
      return true;
   }

   private Goal placementGoal(BlockPos arg0_m32eb6b64dce31b79, BuilderProcess.BuilderCalculationContext arg1_m32eb6b64dce31b79) {
      if (!(this.ctx.world().getBlockState(arg0_m32eb6b64dce31b79).getBlock() instanceof AirBlock)) {
         return new BuilderProcess.GoalPlace(arg0_m32eb6b64dce31b79);
      }

      boolean local3_4_m32eb6b64dce31b79 = !(this.ctx.world().getBlockState(arg0_m32eb6b64dce31b79.above()).getBlock() instanceof AirBlock);
      BlockState local4_5_m32eb6b64dce31b79 = this.ctx.world().getBlockState(arg0_m32eb6b64dce31b79);

      for (Direction local8_7_m32eb6b64dce31b79 : Movement.HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP) {
         if (MovementHelper.canPlaceAgainst(this.ctx, arg0_m32eb6b64dce31b79.relative(local8_7_m32eb6b64dce31b79))
            && this.placementPlausible(
               arg0_m32eb6b64dce31b79,
               arg1_m32eb6b64dce31b79.getSchematic(
                  arg0_m32eb6b64dce31b79.getX(), arg0_m32eb6b64dce31b79.getY(), arg0_m32eb6b64dce31b79.getZ(), local4_5_m32eb6b64dce31b79
               )
            )) {
            return new BuilderProcess.GoalAdjacent(
               arg0_m32eb6b64dce31b79, arg0_m32eb6b64dce31b79.relative(local8_7_m32eb6b64dce31b79), local3_4_m32eb6b64dce31b79
            );
         }
      }

      return new BuilderProcess.GoalPlace(arg0_m32eb6b64dce31b79);
   }

   private PathingCommand onTick(boolean arg0_m8f902a8e571203fb, boolean arg1_m8f902a8e571203fb, int arg2_m8f902a8e571203fb) {
      if (arg2_m8f902a8e571203fb > 100) {
         return new PathingCommand(null, PathingCommandType.SET_GOAL_AND_PATH);
      }

      this.approxPlaceable = this.approxPlaceable(36);
      if (this.baritone.getInputOverrideHandler().isInputForcedDown(Input.CLICK_LEFT)) {
         this.ticks = 5;
      } else {
         this.ticks--;
      }

      this.baritone.getInputOverrideHandler().clearAllKeys();
      if (this.paused) {
         return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
      }

      if (Baritone.settings().buildInLayers.value) {
         if (this.realSchematic == null) {
            this.realSchematic = this.schematic;
         }

         final ISchematic local4_6_m8f902a8e571203fb = this.realSchematic;
         final int local5_8_m8f902a8e571203fb;
         final int local6_7_m8f902a8e571203fb;
         if (Baritone.settings().layerOrder.value) {
            local6_7_m8f902a8e571203fb = local4_6_m8f902a8e571203fb.heightY() - 1;
            local5_8_m8f902a8e571203fb = local4_6_m8f902a8e571203fb.heightY() - this.layer * Baritone.settings().layerHeight.value;
         } else {
            local6_7_m8f902a8e571203fb = this.layer * Baritone.settings().layerHeight.value - 1;
            local5_8_m8f902a8e571203fb = 0;
         }

         this.schematic = new ISchematic() {
            @Override
            public int heightY() {
               return local4_6_m8f902a8e571203fb.heightY();
            }

            @Override
            public boolean inSchematic(int arg0_m49102f17c252f9aa, int arg1_m49102f17c252f9aa, int arg2_m49102f17c252f9aa, BlockState arg3_m49102f17c252f9aa) {
               return ISchematic.super.inSchematic(arg0_m49102f17c252f9aa, arg1_m49102f17c252f9aa, arg2_m49102f17c252f9aa, arg3_m49102f17c252f9aa)
                  && arg1_m49102f17c252f9aa >= local5_8_m8f902a8e571203fb
                  && arg1_m49102f17c252f9aa <= local6_7_m8f902a8e571203fb
                  && local4_6_m8f902a8e571203fb.inSchematic(arg0_m49102f17c252f9aa, arg1_m49102f17c252f9aa, arg2_m49102f17c252f9aa, arg3_m49102f17c252f9aa);
            }

            @Override
            public void reset() {
               local4_6_m8f902a8e571203fb.reset();
            }

            @Override
            public BlockState desiredState(
               int arg0_mf65eb577ea4059c3,
               int arg1_mf65eb577ea4059c3,
               int arg2_mf65eb577ea4059c3,
               BlockState arg3_mf65eb577ea4059c3,
               List<BlockState> arg4_mf65eb577ea4059c3
            ) {
               return local4_6_m8f902a8e571203fb.desiredState(
                  arg0_mf65eb577ea4059c3, arg1_mf65eb577ea4059c3, arg2_mf65eb577ea4059c3, arg3_mf65eb577ea4059c3, BuilderProcess.this.approxPlaceable
               );
            }

            @Override
            public int widthX() {
               return local4_6_m8f902a8e571203fb.widthX();
            }

            @Override
            public int lengthZ() {
               return local4_6_m8f902a8e571203fb.lengthZ();
            }
         };
      }

      BuilderProcess.BuilderCalculationContext local4_13_m8f902a8e571203fb = new BuilderProcess.BuilderCalculationContext();
      if (!this.recalc(local4_13_m8f902a8e571203fb)) {
         if (Baritone.settings().buildInLayers.value && this.layer * Baritone.settings().layerHeight.value < this.stopAtHeight) {
            this.logDirect("Starting layer " + this.layer);
            this.layer++;
            return this.onTick(arg0_m8f902a8e571203fb, arg1_m8f902a8e571203fb, arg2_m8f902a8e571203fb + 1);
         }

         Vec3i local5_15_m8f902a8e571203fb = Baritone.settings().buildRepeat.value;
         int local6_16_m8f902a8e571203fb = Baritone.settings().buildRepeatCount.value;
         this.numRepeats++;
         if (local5_15_m8f902a8e571203fb.equals(new Vec3i(0, 0, 0)) || local6_16_m8f902a8e571203fb != -1 && this.numRepeats >= local6_16_m8f902a8e571203fb) {
            this.logDirect("Done building");
            if (Baritone.settings().notificationOnBuildFinished.value) {
               this.logNotification("Done building", false);
            }

            this.onLostControl();
            return null;
         } else {
            this.layer = 0;
            this.origin = new BlockPos(this.origin).offset(local5_15_m8f902a8e571203fb);
            if (!Baritone.settings().buildRepeatSneaky.value) {
               this.schematic.reset();
            }

            this.logDirect("Repeating build in vector " + local5_15_m8f902a8e571203fb + ", new origin is " + this.origin);
            return this.onTick(arg0_m8f902a8e571203fb, arg1_m8f902a8e571203fb, arg2_m8f902a8e571203fb + 1);
         }
      } else {
         if (Baritone.settings().distanceTrim.value) {
            this.trim();
         }

         Optional<Tuple<BetterBlockPos, Rotation>> local5_23_m8f902a8e571203fb = this.toBreakNearPlayer(local4_13_m8f902a8e571203fb);
         if (local5_23_m8f902a8e571203fb.isPresent() && arg1_m8f902a8e571203fb && this.ctx.player().onGround()) {
            Rotation local6_24_m8f902a8e571203fb = local5_23_m8f902a8e571203fb.get().getB();
            BetterBlockPos local7_25_m8f902a8e571203fb = local5_23_m8f902a8e571203fb.get().getA();
            this.aim.aim(this.baritone, local6_24_m8f902a8e571203fb, local7_25_m8f902a8e571203fb);
            MovementHelper.switchToBestToolFor(this.ctx, local4_13_m8f902a8e571203fb.get(local7_25_m8f902a8e571203fb));
            if (this.ctx.player().isCrouching()) {
               this.baritone.getInputOverrideHandler().setInputForceState(Input.SNEAK, true);
            }

            if (this.ctx.isLookingAt(local7_25_m8f902a8e571203fb) || this.ctx.playerRotations().isReallyCloseTo(local6_24_m8f902a8e571203fb)) {
               this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_LEFT, true);
            }

            return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
         } else {
            List<BlockState> local6_30_m8f902a8e571203fb = new ArrayList<>();
            Optional<BuilderProcess.Placement> local7_31_m8f902a8e571203fb = this.searchForPlacables(local4_13_m8f902a8e571203fb, local6_30_m8f902a8e571203fb);
            if (local7_31_m8f902a8e571203fb.isPresent() && arg1_m8f902a8e571203fb && this.ctx.player().onGround() && this.ticks <= 0) {
               Rotation local8_32_m8f902a8e571203fb = local7_31_m8f902a8e571203fb.get().rot;
               this.aim.aim(this.baritone, local8_32_m8f902a8e571203fb, local7_31_m8f902a8e571203fb.get().placeAgainst);
               this.ctx.player().getInventory().selected = local7_31_m8f902a8e571203fb.get().hotbarSelection;
               this.baritone.getInputOverrideHandler().setInputForceState(Input.SNEAK, true);
               if (this.ctx.isLookingAt(local7_31_m8f902a8e571203fb.get().placeAgainst)
                     && ((BlockHitResult)this.ctx.objectMouseOver()).getDirection().equals(local7_31_m8f902a8e571203fb.get().side)
                  || this.ctx.playerRotations().isReallyCloseTo(local8_32_m8f902a8e571203fb)) {
                  this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);
               }

               return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
            } else {
               if (Baritone.settings().allowInventory.value) {
                  ArrayList<Integer> local8_37_m8f902a8e571203fb = new ArrayList<>();
                  List<BlockState> local9_38_m8f902a8e571203fb = new ArrayList<>();

                  label155:
                  for (BlockState local11_40_m8f902a8e571203fb : local6_30_m8f902a8e571203fb) {
                     for (int local12_41_m8f902a8e571203fb = 0; local12_41_m8f902a8e571203fb < 9; local12_41_m8f902a8e571203fb++) {
                        if (valid(this.approxPlaceable.get(local12_41_m8f902a8e571203fb), local11_40_m8f902a8e571203fb, true)) {
                           local8_37_m8f902a8e571203fb.add(local12_41_m8f902a8e571203fb);
                           continue label155;
                        }
                     }

                     local9_38_m8f902a8e571203fb.add(local11_40_m8f902a8e571203fb);
                  }

                  label141:
                  for (int local10_46_m8f902a8e571203fb = 9; local10_46_m8f902a8e571203fb < 36; local10_46_m8f902a8e571203fb++) {
                     for (BlockState local12_48_m8f902a8e571203fb : local9_38_m8f902a8e571203fb) {
                        if (valid(this.approxPlaceable.get(local10_46_m8f902a8e571203fb), local12_48_m8f902a8e571203fb, true)) {
                           if (!this.baritone.getInventoryBehavior().attemptToPutOnHotbar(local10_46_m8f902a8e571203fb, local8_37_m8f902a8e571203fb::contains)) {
                              return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
                           }
                           break label141;
                        }
                     }
                  }
               }

               Goal local8_52_m8f902a8e571203fb = this.assemble(local4_13_m8f902a8e571203fb, this.approxPlaceable.subList(0, 9));
               if (local8_52_m8f902a8e571203fb == null) {
                  local8_52_m8f902a8e571203fb = this.assemble(local4_13_m8f902a8e571203fb, this.approxPlaceable, true);
                  if (local8_52_m8f902a8e571203fb == null) {
                     if (Baritone.settings().skipFailedLayers.value
                        && Baritone.settings().buildInLayers.value
                        && this.layer * Baritone.settings().layerHeight.value < this.realSchematic.heightY()) {
                        this.logDirect("Skipping layer that I cannot construct! Layer #" + this.layer);
                        this.layer++;
                        return this.onTick(arg0_m8f902a8e571203fb, arg1_m8f902a8e571203fb, arg2_m8f902a8e571203fb + 1);
                     }

                     this.logDirect("Unable to do it. Pausing. resume to resume, cancel to cancel");
                     this.paused = true;
                     return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
                  }
               }

               return new PathingCommandContext(local8_52_m8f902a8e571203fb, PathingCommandType.FORCE_REVALIDATE_GOAL_AND_PATH, local4_13_m8f902a8e571203fb);
            }
         }
      }
   }

   private static boolean containsBlockState(Collection<BlockState> arg0_m323a5c14b79d9be9, BlockState arg1_m323a5c14b79d9be9) {
      for (BlockState local3_2_m323a5c14b79d9be9 : arg0_m323a5c14b79d9be9) {
         if (sameBlockstate(local3_2_m323a5c14b79d9be9, arg1_m323a5c14b79d9be9)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean isPaused() {
      return this.paused;
   }

   private Goal assemble(
      BuilderProcess.BuilderCalculationContext arg0_mc728e931a44e07f6, List<BlockState> arg1_mc728e931a44e07f6, boolean arg2_mc728e931a44e07f6
   ) {
      List<BetterBlockPos> local4_1_mc728e931a44e07f6 = new ArrayList<>();
      List<BetterBlockPos> local5_2_mc728e931a44e07f6 = new ArrayList<>();
      List<BetterBlockPos> local6_3_mc728e931a44e07f6 = new ArrayList<>();
      List<BetterBlockPos> local7_4_mc728e931a44e07f6 = new ArrayList<>();
      Map<BlockState, Integer> local8_5_mc728e931a44e07f6 = new HashMap<>();
      List<BetterBlockPos> local9_6_mc728e931a44e07f6 = new ArrayList<>();
      this.incorrectPositions
         .forEach(
            arg8_me5c0aac87a18588a -> {
               BlockState local9_1_me5c0aac87a18588a = arg0_mc728e931a44e07f6.bsi.get0(arg8_me5c0aac87a18588a);
               if (local9_1_me5c0aac87a18588a.getBlock() instanceof AirBlock) {
                  BlockState local10_2_me5c0aac87a18588a = arg0_mc728e931a44e07f6.getSchematic(
                     arg8_me5c0aac87a18588a.x, arg8_me5c0aac87a18588a.y, arg8_me5c0aac87a18588a.z, local9_1_me5c0aac87a18588a
                  );
                  if (local10_2_me5c0aac87a18588a == null) {
                     local9_6_mc728e931a44e07f6.add(arg8_me5c0aac87a18588a);
                  } else if (containsBlockState(arg1_mc728e931a44e07f6, local10_2_me5c0aac87a18588a)) {
                     local4_1_mc728e931a44e07f6.add(arg8_me5c0aac87a18588a);
                  } else {
                     local8_5_mc728e931a44e07f6.put(local10_2_me5c0aac87a18588a, 1 + local8_5_mc728e931a44e07f6.getOrDefault(local10_2_me5c0aac87a18588a, 0));
                  }
               } else if (local9_1_me5c0aac87a18588a.getBlock() instanceof LiquidBlock) {
                  if (!MovementHelper.possiblyFlowing(local9_1_me5c0aac87a18588a)) {
                     local6_3_mc728e931a44e07f6.add(arg8_me5c0aac87a18588a);
                  } else {
                     local7_4_mc728e931a44e07f6.add(arg8_me5c0aac87a18588a);
                  }
               } else {
                  local5_2_mc728e931a44e07f6.add(arg8_me5c0aac87a18588a);
               }
            }
         );
      this.incorrectPositions.removeAll(local9_6_mc728e931a44e07f6);
      List<Goal> local10_7_mc728e931a44e07f6 = new ArrayList<>();
      local5_2_mc728e931a44e07f6.forEach(
         arg2_md14a3464d207c959 -> local10_7_mc728e931a44e07f6.add(this.breakGoal(arg2_md14a3464d207c959, arg0_mc728e931a44e07f6))
      );
      List<Goal> local11_8_mc728e931a44e07f6 = new ArrayList<>();
      local4_1_mc728e931a44e07f6.forEach(arg3_m1b6e58958c9c3ac8 -> {
         if (!local4_1_mc728e931a44e07f6.contains(arg3_m1b6e58958c9c3ac8.below()) && !local4_1_mc728e931a44e07f6.contains(arg3_m1b6e58958c9c3ac8.below(2))) {
            local11_8_mc728e931a44e07f6.add(this.placementGoal(arg3_m1b6e58958c9c3ac8, arg0_mc728e931a44e07f6));
         }
      });
      local6_3_mc728e931a44e07f6.forEach(arg1_m56d8d2696110dfbd -> local11_8_mc728e931a44e07f6.add(new GoalBlock(arg1_m56d8d2696110dfbd.above())));
      if (!local11_8_mc728e931a44e07f6.isEmpty()) {
         return new BuilderProcess.JankyGoalComposite(
            new GoalComposite(local11_8_mc728e931a44e07f6.toArray(new Goal[0])), new GoalComposite(local10_7_mc728e931a44e07f6.toArray(new Goal[0]))
         );
      }

      if (local10_7_mc728e931a44e07f6.isEmpty()) {
         if (arg2_mc728e931a44e07f6 && !local8_5_mc728e931a44e07f6.isEmpty()) {
            this.logDirect("Missing materials for at least:");
            this.logDirect(
               local8_5_mc728e931a44e07f6.entrySet()
                  .stream()
                  .map(arg0_mfe5c74953a8b5ec3 -> String.format("%sx %s", arg0_mfe5c74953a8b5ec3.getValue(), arg0_mfe5c74953a8b5ec3.getKey()))
                  .collect(Collectors.joining("\n"))
            );
         }

         if (arg2_mc728e931a44e07f6 && !local7_4_mc728e931a44e07f6.isEmpty()) {
            this.logDirect("Unreplaceable liquids at at least:");
            this.logDirect(
               local7_4_mc728e931a44e07f6.stream()
                  .map(arg0_md5689ecf7585b747 -> String.format("%s %s %s", arg0_md5689ecf7585b747.x, arg0_md5689ecf7585b747.y, arg0_md5689ecf7585b747.z))
                  .collect(Collectors.joining("\n"))
            );
         }

         return null;
      } else {
         return new GoalComposite(local10_7_mc728e931a44e07f6.toArray(new Goal[0]));
      }
   }

   @Override
   public void buildOpenSchematic() {
      if (SchematicaHelper.isSchematicaPresent()) {
         Optional<Tuple<IStaticSchematic, BlockPos>> local1_1_m1dc50ef36f9f1c96 = SchematicaHelper.getOpenSchematic();
         if (local1_1_m1dc50ef36f9f1c96.isPresent()) {
            IStaticSchematic local2_2_m1dc50ef36f9f1c96 = local1_1_m1dc50ef36f9f1c96.get().getA();
            BlockPos local3_3_m1dc50ef36f9f1c96 = local1_1_m1dc50ef36f9f1c96.get().getB();
            ISchematic local4_4_m1dc50ef36f9f1c96 = this.applyMapArtAndSelection(local3_3_m1dc50ef36f9f1c96, local2_2_m1dc50ef36f9f1c96);
            this.build(local2_2_m1dc50ef36f9f1c96.toString(), local4_4_m1dc50ef36f9f1c96, local3_3_m1dc50ef36f9f1c96);
         } else {
            this.logDirect("No schematic currently open");
         }
      } else {
         this.logDirect("Schematica is not present");
      }
   }

   @Override
   public PathingCommand onTick(boolean arg0_m383886cdd25ff9b2, boolean arg1_m383886cdd25ff9b2) {
      return this.onTick(arg0_m383886cdd25ff9b2, arg1_m383886cdd25ff9b2, 0);
   }

   @Override
   public void buildOpenLitematic(int arg0_mdec4eed0718f1bd5) {
      if (LitematicaHelper.isLitematicaPresent()) {
         if (LitematicaHelper.hasLoadedSchematic(arg0_mdec4eed0718f1bd5)) {
            Tuple<IStaticSchematic, Vec3i> local2_1_mdec4eed0718f1bd5 = LitematicaHelper.getSchematic(arg0_mdec4eed0718f1bd5);
            Vec3i local3_2_mdec4eed0718f1bd5 = local2_1_mdec4eed0718f1bd5.getB();
            ISchematic local4_3_mdec4eed0718f1bd5 = this.applyMapArtAndSelection(local3_2_mdec4eed0718f1bd5, local2_1_mdec4eed0718f1bd5.getA());
            this.build(local2_1_mdec4eed0718f1bd5.getA().toString(), local4_3_mdec4eed0718f1bd5, local3_2_mdec4eed0718f1bd5);
         } else {
            this.logDirect(String.format("List of placements has no entry %s", arg0_mdec4eed0718f1bd5 + 1));
         }
      } else {
         this.logDirect("Litematica is not present");
      }
   }

   @Override
   public Optional<Integer> getMinLayer() {
      return Baritone.settings().buildInLayers.value ? Optional.of(this.layer) : Optional.empty();
   }

   private OptionalInt hasAnyItemThatWouldPlace(BlockState arg0_m1fc1249e63330304, HitResult arg1_m1fc1249e63330304, Rotation arg2_m1fc1249e63330304) {
      for (int local4_1_m1fc1249e63330304 = 0; local4_1_m1fc1249e63330304 < 9; local4_1_m1fc1249e63330304++) {
         ItemStack local5_2_m1fc1249e63330304 = this.ctx.player().getInventory().items.get(local4_1_m1fc1249e63330304);
         if (!local5_2_m1fc1249e63330304.isEmpty() && local5_2_m1fc1249e63330304.getItem() instanceof BlockItem) {
            float local6_4_m1fc1249e63330304 = this.ctx.player().getYRot();
            float local7_5_m1fc1249e63330304 = this.ctx.player().getXRot();
            this.ctx.player().setYRot(arg2_m1fc1249e63330304.getYaw());
            this.ctx.player().setXRot(arg2_m1fc1249e63330304.getPitch());
            BlockPlaceContext local8_6_m1fc1249e63330304 = new BlockPlaceContext(
               new UseOnContext(
                  this.ctx.world(), this.ctx.player(), InteractionHand.MAIN_HAND, local5_2_m1fc1249e63330304, (BlockHitResult)arg1_m1fc1249e63330304
               ) {}
            );
            BlockState local9_7_m1fc1249e63330304 = ((BlockItem)local5_2_m1fc1249e63330304.getItem())
               .getBlock()
               .getStateForPlacement(local8_6_m1fc1249e63330304);
            this.ctx.player().setYRot(local6_4_m1fc1249e63330304);
            this.ctx.player().setXRot(local7_5_m1fc1249e63330304);
            if (local9_7_m1fc1249e63330304 != null && local8_6_m1fc1249e63330304.canPlace() && valid(local9_7_m1fc1249e63330304, arg0_m1fc1249e63330304, true)) {
               return OptionalInt.of(local4_1_m1fc1249e63330304);
            }
         }
      }

      return OptionalInt.empty();
   }

   @Override
   public void resume() {
      this.paused = false;
   }

   public BlockState placeAt(int arg0_m4c7ad36b3476c7ae, int arg1_m4c7ad36b3476c7ae, int arg2_m4c7ad36b3476c7ae, BlockState arg3_m4c7ad36b3476c7ae) {
      if (!this.isActive()) {
         return null;
      }

      if (!this.schematic
         .inSchematic(
            arg0_m4c7ad36b3476c7ae - this.origin.getX(),
            arg1_m4c7ad36b3476c7ae - this.origin.getY(),
            arg2_m4c7ad36b3476c7ae - this.origin.getZ(),
            arg3_m4c7ad36b3476c7ae
         )) {
         return null;
      }

      BlockState local5_3_m4c7ad36b3476c7ae = this.schematic
         .desiredState(
            arg0_m4c7ad36b3476c7ae - this.origin.getX(),
            arg1_m4c7ad36b3476c7ae - this.origin.getY(),
            arg2_m4c7ad36b3476c7ae - this.origin.getZ(),
            arg3_m4c7ad36b3476c7ae,
            this.approxPlaceable
         );
      return local5_3_m4c7ad36b3476c7ae.getBlock() instanceof AirBlock ? null : local5_3_m4c7ad36b3476c7ae;
   }

   @Override
   public boolean isActive() {
      return this.schematic != null;
   }

   private boolean recalc(BuilderProcess.BuilderCalculationContext arg0_m7a781a3e62104d9b) {
      if (this.incorrectPositions == null) {
         this.incorrectPositions = new HashSet<>();
         this.fullRecalc(arg0_m7a781a3e62104d9b);
         if (this.incorrectPositions.isEmpty()) {
            return false;
         }
      }

      this.recalcNearby(arg0_m7a781a3e62104d9b);
      if (this.incorrectPositions.isEmpty()) {
         this.fullRecalc(arg0_m7a781a3e62104d9b);
      }

      return !this.incorrectPositions.isEmpty();
   }

   private Goal assemble(BuilderProcess.BuilderCalculationContext arg0_m406251aa05e8fd55, List<BlockState> arg1_m406251aa05e8fd55) {
      return this.assemble(arg0_m406251aa05e8fd55, arg1_m406251aa05e8fd55, false);
   }

   private ISchematic applyMapArtAndSelection(Vec3i arg0_m6e10d25a50c2c69d, IStaticSchematic arg1_m6e10d25a50c2c69d) {
      ISchematic local3_1_m6e10d25a50c2c69d = arg1_m6e10d25a50c2c69d;
      if (Baritone.settings().mapArtMode.value) {
         local3_1_m6e10d25a50c2c69d = new MapArtSchematic(arg1_m6e10d25a50c2c69d);
      }

      if (Baritone.settings().buildOnlySelection.value) {
         local3_1_m6e10d25a50c2c69d = new SelectionSchematic(
            local3_1_m6e10d25a50c2c69d, arg0_m6e10d25a50c2c69d, this.baritone.getSelectionManager().getSelections()
         );
      }

      return local3_1_m6e10d25a50c2c69d;
   }

   private Optional<BuilderProcess.Placement> possibleToPlace(
      BlockState arg0_mad338ae66ee98296,
      int arg1_mad338ae66ee98296,
      int arg2_mad338ae66ee98296,
      int arg3_mad338ae66ee98296,
      BlockStateInterface arg4_mad338ae66ee98296
   ) {
      for (Direction local9_2_mad338ae66ee98296 : Direction.values()) {
         BetterBlockPos local10_3_mad338ae66ee98296 = new BetterBlockPos(arg1_mad338ae66ee98296, arg2_mad338ae66ee98296, arg3_mad338ae66ee98296)
            .relative(local9_2_mad338ae66ee98296);
         BlockState local11_4_mad338ae66ee98296 = arg4_mad338ae66ee98296.get0(local10_3_mad338ae66ee98296);
         if (!MovementHelper.isReplaceable(
               local10_3_mad338ae66ee98296.x, local10_3_mad338ae66ee98296.y, local10_3_mad338ae66ee98296.z, local11_4_mad338ae66ee98296, arg4_mad338ae66ee98296
            )
            && arg0_mad338ae66ee98296.canSurvive(this.ctx.world(), new BetterBlockPos(arg1_mad338ae66ee98296, arg2_mad338ae66ee98296, arg3_mad338ae66ee98296))
            && this.placementPlausible(new BetterBlockPos(arg1_mad338ae66ee98296, arg2_mad338ae66ee98296, arg3_mad338ae66ee98296), arg0_mad338ae66ee98296)) {
            VoxelShape local12_8_mad338ae66ee98296 = local11_4_mad338ae66ee98296.getShape(this.ctx.world(), local10_3_mad338ae66ee98296);
            if (!local12_8_mad338ae66ee98296.isEmpty()) {
               AABB local13_10_mad338ae66ee98296 = local12_8_mad338ae66ee98296.bounds();

               for (Vec3 local17_12_mad338ae66ee98296 : aabbSideMultipliers(local9_2_mad338ae66ee98296)) {
                  double local18_13_mad338ae66ee98296 = local10_3_mad338ae66ee98296.x
                     + local13_10_mad338ae66ee98296.minX * local17_12_mad338ae66ee98296.x
                     + local13_10_mad338ae66ee98296.maxX * (1.0 - local17_12_mad338ae66ee98296.x);
                  double local20_14_mad338ae66ee98296 = local10_3_mad338ae66ee98296.y
                     + local13_10_mad338ae66ee98296.minY * local17_12_mad338ae66ee98296.y
                     + local13_10_mad338ae66ee98296.maxY * (1.0 - local17_12_mad338ae66ee98296.y);
                  double local22_15_mad338ae66ee98296 = local10_3_mad338ae66ee98296.z
                     + local13_10_mad338ae66ee98296.minZ * local17_12_mad338ae66ee98296.z
                     + local13_10_mad338ae66ee98296.maxZ * (1.0 - local17_12_mad338ae66ee98296.z);
                  Rotation local24_16_mad338ae66ee98296 = RotationUtils.calcRotationFromVec3d(
                     RayTraceUtils.inferSneakingEyePosition(this.ctx.player()),
                     new Vec3(local18_13_mad338ae66ee98296, local20_14_mad338ae66ee98296, local22_15_mad338ae66ee98296),
                     this.ctx.playerRotations()
                  );
                  Rotation local25_17_mad338ae66ee98296 = this.baritone.getLookBehavior().getAimProcessor().peekRotation(local24_16_mad338ae66ee98296);
                  HitResult local26_18_mad338ae66ee98296 = RayTraceUtils.rayTraceTowards(
                     this.ctx.player(), local25_17_mad338ae66ee98296, this.ctx.playerController().getBlockReachDistance(), true
                  );
                  if (local26_18_mad338ae66ee98296 != null
                     && local26_18_mad338ae66ee98296.getType() == HitResult.Type.BLOCK
                     && ((BlockHitResult)local26_18_mad338ae66ee98296).getBlockPos().equals(local10_3_mad338ae66ee98296)
                     && ((BlockHitResult)local26_18_mad338ae66ee98296).getDirection() == local9_2_mad338ae66ee98296.getOpposite()) {
                     OptionalInt local27_19_mad338ae66ee98296 = this.hasAnyItemThatWouldPlace(
                        arg0_mad338ae66ee98296, local26_18_mad338ae66ee98296, local25_17_mad338ae66ee98296
                     );
                     if (local27_19_mad338ae66ee98296.isPresent()) {
                        return Optional.of(
                           new BuilderProcess.Placement(
                              local27_19_mad338ae66ee98296.getAsInt(),
                              local10_3_mad338ae66ee98296,
                              local9_2_mad338ae66ee98296.getOpposite(),
                              local24_16_mad338ae66ee98296
                           )
                        );
                     }
                  }
               }
            }
         }
      }

      return Optional.empty();
   }

   public class BuilderCalculationContext extends CalculationContext {
      private final List<BlockState> placeable = BuilderProcess.this.approxPlaceable(9);
      private final ISchematic schematic;
      private final int originX;
      private final int originY;
      private final int originZ;

      @Override
      public double costOfPlacingAt(int arg0_mde7efa3a998f64b0, int arg1_mde7efa3a998f64b0, int arg2_mde7efa3a998f64b0, BlockState arg3_mde7efa3a998f64b0) {
         if (!this.isPossiblyProtected(arg0_mde7efa3a998f64b0, arg1_mde7efa3a998f64b0, arg2_mde7efa3a998f64b0)
            && this.worldBorder.canPlaceAt(arg0_mde7efa3a998f64b0, arg2_mde7efa3a998f64b0)) {
            BlockState local5_3_mde7efa3a998f64b0 = this.getSchematic(
               arg0_mde7efa3a998f64b0, arg1_mde7efa3a998f64b0, arg2_mde7efa3a998f64b0, arg3_mde7efa3a998f64b0
            );
            if (local5_3_mde7efa3a998f64b0 != null) {
               if (local5_3_mde7efa3a998f64b0.getBlock() instanceof AirBlock) {
                  return this.placeBlockCost * Baritone.settings().placeIncorrectBlockPenaltyMultiplier.value;
               } else if (this.placeable.contains(local5_3_mde7efa3a998f64b0)) {
                  return 0.0;
               } else {
                  return !this.hasThrowaway ? 1000000.0 : this.placeBlockCost * 1.5 * Baritone.settings().placeIncorrectBlockPenaltyMultiplier.value;
               }
            } else {
               return this.hasThrowaway ? this.placeBlockCost : 1000000.0;
            }
         } else {
            return 1000000.0;
         }
      }

      private BlockState getSchematic(int arg0_ma536c2702f285604, int arg1_ma536c2702f285604, int arg2_ma536c2702f285604, BlockState arg3_ma536c2702f285604) {
         return this.schematic
               .inSchematic(
                  arg0_ma536c2702f285604 - this.originX, arg1_ma536c2702f285604 - this.originY, arg2_ma536c2702f285604 - this.originZ, arg3_ma536c2702f285604
               )
            ? this.schematic
               .desiredState(
                  arg0_ma536c2702f285604 - this.originX,
                  arg1_ma536c2702f285604 - this.originY,
                  arg2_ma536c2702f285604 - this.originZ,
                  arg3_ma536c2702f285604,
                  BuilderProcess.this.approxPlaceable
               )
            : null;
      }

      @Override
      public double breakCostMultiplierAt(int arg0_m036de43bca6f9974, int arg1_m036de43bca6f9974, int arg2_m036de43bca6f9974, BlockState arg3_m036de43bca6f9974) {
         if ((this.allowBreak || this.allowBreakAnyway.contains(arg3_m036de43bca6f9974.getBlock()))
            && !this.isPossiblyProtected(arg0_m036de43bca6f9974, arg1_m036de43bca6f9974, arg2_m036de43bca6f9974)) {
            BlockState local5_4_m036de43bca6f9974 = this.getSchematic(
               arg0_m036de43bca6f9974, arg1_m036de43bca6f9974, arg2_m036de43bca6f9974, arg3_m036de43bca6f9974
            );
            if (local5_4_m036de43bca6f9974 == null) {
               return 1.0;
            } else if (local5_4_m036de43bca6f9974.getBlock() instanceof AirBlock) {
               return 1.0;
            } else {
               return BuilderProcess.valid(
                     this.bsi.get0(arg0_m036de43bca6f9974, arg1_m036de43bca6f9974, arg2_m036de43bca6f9974), local5_4_m036de43bca6f9974, false
                  )
                  ? Baritone.settings().breakCorrectBlockPenaltyMultiplier.value
                  : 1.0;
            }
         } else {
            return 1000000.0;
         }
      }

      public BuilderCalculationContext() {
         super(BuilderProcess.this.baritone, true);
         this.schematic = BuilderProcess.this.schematic;
         this.originX = BuilderProcess.this.origin.getX();
         this.originY = BuilderProcess.this.origin.getY();
         this.originZ = BuilderProcess.this.origin.getZ();
         this.jumpPenalty += 10.0;
         this.backtrackCostFavoringCoefficient = 1.0;
      }
   }

   public static class GoalAdjacent extends GoalGetToBlock {
      private boolean allowSameLevel;
      private BlockPos no;

      @Override
      public int hashCode() {
         int local1_1_m92d04224dffa6f90 = 806368046;
         local1_1_m92d04224dffa6f90 = local1_1_m92d04224dffa6f90 * 1412661222 + super.hashCode();
         local1_1_m92d04224dffa6f90 = local1_1_m92d04224dffa6f90 * 1730799370 + (int)BetterBlockPos.longHash(this.no.getX(), this.no.getY(), this.no.getZ());
         return local1_1_m92d04224dffa6f90 * 260592149 + (this.allowSameLevel ? -1314802005 : 1565710265);
      }

      @Override
      public double heuristic(int arg0_mb8c6b3505e6619ce, int arg1_mb8c6b3505e6619ce, int arg2_mb8c6b3505e6619ce) {
         return this.y * 100 + super.heuristic(arg0_mb8c6b3505e6619ce, arg1_mb8c6b3505e6619ce, arg2_mb8c6b3505e6619ce);
      }

      @Override
      public boolean isInGoal(int arg0_m5a86263e1c3fd0e2, int arg1_m5a86263e1c3fd0e2, int arg2_m5a86263e1c3fd0e2) {
         if (arg0_m5a86263e1c3fd0e2 == this.x && arg1_m5a86263e1c3fd0e2 == this.y && arg2_m5a86263e1c3fd0e2 == this.z) {
            return false;
         } else if (arg0_m5a86263e1c3fd0e2 == this.no.getX() && arg1_m5a86263e1c3fd0e2 == this.no.getY() && arg2_m5a86263e1c3fd0e2 == this.no.getZ()) {
            return false;
         } else if (!this.allowSameLevel && arg1_m5a86263e1c3fd0e2 == this.y - 1) {
            return false;
         } else {
            return arg1_m5a86263e1c3fd0e2 < this.y - 1 ? false : super.isInGoal(arg0_m5a86263e1c3fd0e2, arg1_m5a86263e1c3fd0e2, arg2_m5a86263e1c3fd0e2);
         }
      }

      public GoalAdjacent(BlockPos arg0_m9bb0543eef694b6d, BlockPos arg1_m9bb0543eef694b6d, boolean arg2_m9bb0543eef694b6d) {
         super(arg0_m9bb0543eef694b6d);
         this.no = arg1_m9bb0543eef694b6d;
         this.allowSameLevel = arg2_m9bb0543eef694b6d;
      }

      @Override
      public boolean equals(Object arg0_mc5a30331f43ab0eb) {
         if (!super.equals(arg0_mc5a30331f43ab0eb)) {
            return false;
         }

         BuilderProcess.GoalAdjacent local2_2_mc5a30331f43ab0eb = (BuilderProcess.GoalAdjacent)arg0_mc5a30331f43ab0eb;
         return this.allowSameLevel == local2_2_mc5a30331f43ab0eb.allowSameLevel && Objects.equals(this.no, local2_2_mc5a30331f43ab0eb.no);
      }

      @Override
      public String toString() {
         return String.format(
            "GoalAdjacent{x=%s,y=%s,z=%s}", SettingsUtil.maybeCensor(this.x), SettingsUtil.maybeCensor(this.y), SettingsUtil.maybeCensor(this.z)
         );
      }
   }

   public static class GoalBreak extends GoalGetToBlock {
      @Override
      public int hashCode() {
         return super.hashCode() * 1636324008;
      }

      @Override
      public String toString() {
         return String.format("GoalBreak{x=%s,y=%s,z=%s}", SettingsUtil.maybeCensor(this.x), SettingsUtil.maybeCensor(this.y), SettingsUtil.maybeCensor(this.z));
      }

      public GoalBreak(BlockPos arg0_m5f86bbbf0efcc82b) {
         super(arg0_m5f86bbbf0efcc82b);
      }

      @Override
      public boolean isInGoal(int arg0_m9939e71426a8c864, int arg1_m9939e71426a8c864, int arg2_m9939e71426a8c864) {
         return arg1_m9939e71426a8c864 > this.y ? false : super.isInGoal(arg0_m9939e71426a8c864, arg1_m9939e71426a8c864, arg2_m9939e71426a8c864);
      }
   }

   public static class GoalPlace extends GoalBlock {
      @Override
      public double heuristic(int arg0_ma3c695e36fc21e71, int arg1_ma3c695e36fc21e71, int arg2_ma3c695e36fc21e71) {
         return this.y * 100 + super.heuristic(arg0_ma3c695e36fc21e71, arg1_ma3c695e36fc21e71, arg2_ma3c695e36fc21e71);
      }

      @Override
      public String toString() {
         return String.format("GoalPlace{x=%s,y=%s,z=%s}", SettingsUtil.maybeCensor(this.x), SettingsUtil.maybeCensor(this.y), SettingsUtil.maybeCensor(this.z));
      }

      @Override
      public int hashCode() {
         return super.hashCode() * 1910811835;
      }

      public GoalPlace(BlockPos arg0_m443d7af1f563d2fb) {
         super(arg0_m443d7af1f563d2fb.above());
      }
   }

   public static class JankyGoalComposite implements Goal {
      private final Goal primary;
      private final Goal fallback;

      @Override
      public String toString() {
         return "JankyComposite Primary: " + this.primary + " Fallback: " + this.fallback;
      }

      public JankyGoalComposite(Goal arg0_m85f335e32e1dd46f, Goal arg1_m85f335e32e1dd46f) {
         this.primary = arg0_m85f335e32e1dd46f;
         this.fallback = arg1_m85f335e32e1dd46f;
      }

      @Override
      public double heuristic(int arg0_m684049925773c7ae, int arg1_m684049925773c7ae, int arg2_m684049925773c7ae) {
         return this.primary.heuristic(arg0_m684049925773c7ae, arg1_m684049925773c7ae, arg2_m684049925773c7ae);
      }

      @Override
      public boolean equals(Object arg0_m6ba61cbc9ab8d2eb) {
         if (this == arg0_m6ba61cbc9ab8d2eb) {
            return true;
         } else if (arg0_m6ba61cbc9ab8d2eb != null && this.getClass() == arg0_m6ba61cbc9ab8d2eb.getClass()) {
            BuilderProcess.JankyGoalComposite local2_4_m6ba61cbc9ab8d2eb = (BuilderProcess.JankyGoalComposite)arg0_m6ba61cbc9ab8d2eb;
            return Objects.equals(this.primary, local2_4_m6ba61cbc9ab8d2eb.primary) && Objects.equals(this.fallback, local2_4_m6ba61cbc9ab8d2eb.fallback);
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         int local1_1_mb3370fbbde1e4acc = -1701079641;
         local1_1_mb3370fbbde1e4acc = local1_1_mb3370fbbde1e4acc * 1196141026 + this.primary.hashCode();
         return local1_1_mb3370fbbde1e4acc * -80327868 + this.fallback.hashCode();
      }

      @Override
      public boolean isInGoal(int arg0_m869d6c14f77b21d9, int arg1_m869d6c14f77b21d9, int arg2_m869d6c14f77b21d9) {
         return this.primary.isInGoal(arg0_m869d6c14f77b21d9, arg1_m869d6c14f77b21d9, arg2_m869d6c14f77b21d9)
            || this.fallback.isInGoal(arg0_m869d6c14f77b21d9, arg1_m869d6c14f77b21d9, arg2_m869d6c14f77b21d9);
      }
   }

   public static class Placement {
      private final int hotbarSelection;
      private final BlockPos placeAgainst;
      private final Direction side;
      private final Rotation rot;

      public Placement(int arg0_m6955dd8b6e98e78e, BlockPos arg1_m6955dd8b6e98e78e, Direction arg2_m6955dd8b6e98e78e, Rotation arg3_m6955dd8b6e98e78e) {
         this.hotbarSelection = arg0_m6955dd8b6e98e78e;
         this.placeAgainst = arg1_m6955dd8b6e98e78e;
         this.side = arg2_m6955dd8b6e98e78e;
         this.rot = arg3_m6955dd8b6e98e78e;
      }
   }
}
