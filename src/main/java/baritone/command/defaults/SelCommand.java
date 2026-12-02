package baritone.command.defaults;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.ForAxis;
import baritone.api.command.datatypes.ForBlockOptionalMeta;
import baritone.api.command.datatypes.ForDirection;
import baritone.api.command.datatypes.RelativeBlockPos;
import baritone.api.command.exception.CommandException;
import baritone.api.command.exception.CommandInvalidStateException;
import baritone.api.command.exception.CommandInvalidTypeException;
import baritone.api.command.helpers.TabCompleteHelper;
import baritone.api.event.events.RenderEvent;
import baritone.api.event.listener.AbstractGameEventListener;
import baritone.api.schematic.CompositeSchematic;
import baritone.api.schematic.FillSchematic;
import baritone.api.schematic.ISchematic;
import baritone.api.schematic.MaskSchematic;
import baritone.api.schematic.ReplaceSchematic;
import baritone.api.schematic.ShellSchematic;
import baritone.api.schematic.WallsSchematic;
import baritone.api.schematic.mask.shape.CylinderMask;
import baritone.api.schematic.mask.shape.SphereMask;
import baritone.api.selection.ISelection;
import baritone.api.selection.ISelectionManager;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.BlockOptionalMeta;
import baritone.api.utils.BlockOptionalMetaLookup;
import baritone.utils.BlockStateInterface;
import baritone.utils.IRenderer;
import baritone.utils.schematic.StaticSchematic;
import com.mojang.blaze3d.vertex.BufferBuilder;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class SelCommand extends Command {
   private ISelectionManager manager = this.baritone.getSelectionManager();
   private BetterBlockPos pos1 = null;
   private ISchematic clipboard = null;
   private Vec3i clipboardOffset = null;

   public SelCommand(IBaritone arg0_m99e25b70fca85287) {
      super(arg0_m99e25b70fca85287, "sel", "selection", "s");
      arg0_m99e25b70fca85287.getGameEventHandler()
         .registerEventListener(
            new AbstractGameEventListener() {
               @Override
               public void onRenderPass(RenderEvent arg0_m92c867efc6c339c4) {
                  if (Baritone.settings().renderSelectionCorners.value && SelCommand.this.pos1 != null) {
                     Color local2_3_m92c867efc6c339c4 = Baritone.settings().colorSelectionPos1.value;
                     float local3_4_m92c867efc6c339c4 = Baritone.settings().selectionOpacity.value;
                     float local4_5_m92c867efc6c339c4 = Baritone.settings().selectionLineWidth.value;
                     boolean local5_6_m92c867efc6c339c4 = Baritone.settings().renderSelectionIgnoreDepth.value;
                     BufferBuilder local6_7_m92c867efc6c339c4 = IRenderer.startLines(
                        local2_3_m92c867efc6c339c4, local3_4_m92c867efc6c339c4, local4_5_m92c867efc6c339c4, local5_6_m92c867efc6c339c4
                     );
                     IRenderer.emitAABB(local6_7_m92c867efc6c339c4, arg0_m92c867efc6c339c4.getModelViewStack(), new AABB(SelCommand.this.pos1));
                     IRenderer.endLines(local6_7_m92c867efc6c339c4, local5_6_m92c867efc6c339c4);
                  }
               }
            }
         );
   }

   @Override
   public void execute(String arg0_mb8966f7d35a00c75, IArgConsumer arg1_mb8966f7d35a00c75) throws CommandException {
      SelCommand.Action local3_1_mb8966f7d35a00c75 = SelCommand.Action.getByName(arg1_mb8966f7d35a00c75.getString());
      if (local3_1_mb8966f7d35a00c75 == null) {
         throw new CommandInvalidTypeException(arg1_mb8966f7d35a00c75.consumed(), "an action");
      }

      if (local3_1_mb8966f7d35a00c75 != SelCommand.Action.POS1 && local3_1_mb8966f7d35a00c75 != SelCommand.Action.POS2) {
         if (local3_1_mb8966f7d35a00c75 == SelCommand.Action.CLEAR) {
            arg1_mb8966f7d35a00c75.requireMax(0);
            this.pos1 = null;
            this.logDirect(String.format("Removed %d selections", this.manager.removeAllSelections().length));
         } else if (local3_1_mb8966f7d35a00c75 == SelCommand.Action.UNDO) {
            arg1_mb8966f7d35a00c75.requireMax(0);
            if (this.pos1 != null) {
               this.pos1 = null;
               this.logDirect("Undid pos1");
            } else {
               ISelection[] local4_14_mb8966f7d35a00c75 = this.manager.getSelections();
               if (local4_14_mb8966f7d35a00c75.length < 1) {
                  throw new CommandInvalidStateException("Nothing to undo!");
               }

               this.pos1 = this.manager.removeSelection(local4_14_mb8966f7d35a00c75[local4_14_mb8966f7d35a00c75.length - 1]).pos1();
               this.logDirect("Undid pos2");
            }
         } else if (local3_1_mb8966f7d35a00c75.isFillAction()) {
            BlockOptionalMeta local4_20_mb8966f7d35a00c75 = local3_1_mb8966f7d35a00c75 == SelCommand.Action.CLEARAREA
               ? new BlockOptionalMeta(Blocks.AIR)
               : arg1_mb8966f7d35a00c75.getDatatypeFor(ForBlockOptionalMeta.INSTANCE);
            Direction.Axis local6_34_mb8966f7d35a00c75;
            BlockOptionalMetaLookup local5_33_mb8966f7d35a00c75;
            if (local3_1_mb8966f7d35a00c75 != SelCommand.Action.REPLACE) {
               if (local3_1_mb8966f7d35a00c75 != SelCommand.Action.CYLINDER && local3_1_mb8966f7d35a00c75 != SelCommand.Action.HCYLINDER) {
                  arg1_mb8966f7d35a00c75.requireMax(0);
                  local5_33_mb8966f7d35a00c75 = null;
                  local6_34_mb8966f7d35a00c75 = null;
               } else {
                  arg1_mb8966f7d35a00c75.requireMax(1);
                  local6_34_mb8966f7d35a00c75 = arg1_mb8966f7d35a00c75.hasAny() ? arg1_mb8966f7d35a00c75.getDatatypeFor(ForAxis.INSTANCE) : Direction.Axis.Y;
                  local5_33_mb8966f7d35a00c75 = null;
               }
            } else {
               arg1_mb8966f7d35a00c75.requireMin(1);
               List<BlockOptionalMeta> local7_21_mb8966f7d35a00c75 = new ArrayList<>();
               local7_21_mb8966f7d35a00c75.add(local4_20_mb8966f7d35a00c75);

               while (arg1_mb8966f7d35a00c75.has(2)) {
                  local7_21_mb8966f7d35a00c75.add(arg1_mb8966f7d35a00c75.getDatatypeFor(ForBlockOptionalMeta.INSTANCE));
               }

               local4_20_mb8966f7d35a00c75 = arg1_mb8966f7d35a00c75.getDatatypeFor(ForBlockOptionalMeta.INSTANCE);
               local5_33_mb8966f7d35a00c75 = new BlockOptionalMetaLookup(local7_21_mb8966f7d35a00c75.toArray(new BlockOptionalMeta[0]));
               local6_34_mb8966f7d35a00c75 = null;
            }

            ISelection[] local7_35_mb8966f7d35a00c75 = this.manager.getSelections();
            if (local7_35_mb8966f7d35a00c75.length == 0) {
               throw new CommandInvalidStateException("No selections");
            }

            BetterBlockPos local8_37_mb8966f7d35a00c75 = local7_35_mb8966f7d35a00c75[0].min();
            CompositeSchematic local9_38_mb8966f7d35a00c75 = new CompositeSchematic(0, 0, 0);

            for (ISelection local13_40_mb8966f7d35a00c75 : local7_35_mb8966f7d35a00c75) {
               BetterBlockPos local14_41_mb8966f7d35a00c75 = local13_40_mb8966f7d35a00c75.min();
               local8_37_mb8966f7d35a00c75 = new BetterBlockPos(
                  Math.min(local8_37_mb8966f7d35a00c75.x, local14_41_mb8966f7d35a00c75.x),
                  Math.min(local8_37_mb8966f7d35a00c75.y, local14_41_mb8966f7d35a00c75.y),
                  Math.min(local8_37_mb8966f7d35a00c75.z, local14_41_mb8966f7d35a00c75.z)
               );
            }

            for (ISelection local13_45_mb8966f7d35a00c75 : local7_35_mb8966f7d35a00c75) {
               Vec3i local14_46_mb8966f7d35a00c75 = local13_45_mb8966f7d35a00c75.size();
               BetterBlockPos local15_47_mb8966f7d35a00c75 = local13_45_mb8966f7d35a00c75.min();
               UnaryOperator<ISchematic> local16_48_mb8966f7d35a00c75 = arg3_m2c7fcd0080804c36 -> {
                  int local4_1_m2c7fcd0080804c36 = arg3_m2c7fcd0080804c36.widthX();
                  int local5_2_m2c7fcd0080804c36 = arg3_m2c7fcd0080804c36.heightY();
                  int local6_3_m2c7fcd0080804c36 = arg3_m2c7fcd0080804c36.lengthZ();
                  switch (local3_1_mb8966f7d35a00c75) {
                     case WALLS:
                        return new WallsSchematic(arg3_m2c7fcd0080804c36);
                     case SHELL:
                        return new ShellSchematic(arg3_m2c7fcd0080804c36);
                     case SPHERE:
                        return MaskSchematic.create(
                           arg3_m2c7fcd0080804c36,
                           new SphereMask(local4_1_m2c7fcd0080804c36, local5_2_m2c7fcd0080804c36, local6_3_m2c7fcd0080804c36, true).compute()
                        );
                     case HSPHERE:
                        return MaskSchematic.create(
                           arg3_m2c7fcd0080804c36,
                           new SphereMask(local4_1_m2c7fcd0080804c36, local5_2_m2c7fcd0080804c36, local6_3_m2c7fcd0080804c36, false).compute()
                        );
                     case CYLINDER:
                        return MaskSchematic.create(
                           arg3_m2c7fcd0080804c36,
                           new CylinderMask(
                                 local4_1_m2c7fcd0080804c36, local5_2_m2c7fcd0080804c36, local6_3_m2c7fcd0080804c36, true, local6_34_mb8966f7d35a00c75
                              )
                              .compute()
                        );
                     case HCYLINDER:
                        return MaskSchematic.create(
                           arg3_m2c7fcd0080804c36,
                           new CylinderMask(
                                 local4_1_m2c7fcd0080804c36, local5_2_m2c7fcd0080804c36, local6_3_m2c7fcd0080804c36, false, local6_34_mb8966f7d35a00c75
                              )
                              .compute()
                        );
                     case CLEARAREA:
                     default:
                        return arg3_m2c7fcd0080804c36;
                     case REPLACE:
                        return new ReplaceSchematic(arg3_m2c7fcd0080804c36, local5_33_mb8966f7d35a00c75);
                  }
               };
               ISchematic local17_49_mb8966f7d35a00c75 = local16_48_mb8966f7d35a00c75.apply(
                  new FillSchematic(
                     local14_46_mb8966f7d35a00c75.getX(), local14_46_mb8966f7d35a00c75.getY(), local14_46_mb8966f7d35a00c75.getZ(), local4_20_mb8966f7d35a00c75
                  )
               );
               local9_38_mb8966f7d35a00c75.put(
                  local17_49_mb8966f7d35a00c75,
                  local15_47_mb8966f7d35a00c75.x - local8_37_mb8966f7d35a00c75.x,
                  local15_47_mb8966f7d35a00c75.y - local8_37_mb8966f7d35a00c75.y,
                  local15_47_mb8966f7d35a00c75.z - local8_37_mb8966f7d35a00c75.z
               );
            }

            this.baritone.getBuilderProcess().build("Fill", local9_38_mb8966f7d35a00c75, local8_37_mb8966f7d35a00c75);
            this.logDirect("Filling now");
         } else if (local3_1_mb8966f7d35a00c75 == SelCommand.Action.COPY) {
            BetterBlockPos local4_54_mb8966f7d35a00c75 = this.ctx.viewerPos();
            BetterBlockPos local5_57_mb8966f7d35a00c75 = arg1_mb8966f7d35a00c75.hasAny()
               ? arg1_mb8966f7d35a00c75.getDatatypePost(RelativeBlockPos.INSTANCE, local4_54_mb8966f7d35a00c75)
               : local4_54_mb8966f7d35a00c75;
            arg1_mb8966f7d35a00c75.requireMax(0);
            ISelection[] local6_58_mb8966f7d35a00c75 = this.manager.getSelections();
            if (local6_58_mb8966f7d35a00c75.length < 1) {
               throw new CommandInvalidStateException("No selections");
            }

            BlockStateInterface local7_60_mb8966f7d35a00c75 = new BlockStateInterface(this.ctx);
            BetterBlockPos local8_61_mb8966f7d35a00c75 = local6_58_mb8966f7d35a00c75[0].min();
            CompositeSchematic local9_62_mb8966f7d35a00c75 = new CompositeSchematic(0, 0, 0);

            for (ISelection local13_64_mb8966f7d35a00c75 : local6_58_mb8966f7d35a00c75) {
               BetterBlockPos local14_65_mb8966f7d35a00c75 = local13_64_mb8966f7d35a00c75.min();
               local8_61_mb8966f7d35a00c75 = new BetterBlockPos(
                  Math.min(local8_61_mb8966f7d35a00c75.x, local14_65_mb8966f7d35a00c75.x),
                  Math.min(local8_61_mb8966f7d35a00c75.y, local14_65_mb8966f7d35a00c75.y),
                  Math.min(local8_61_mb8966f7d35a00c75.z, local14_65_mb8966f7d35a00c75.z)
               );
            }

            for (ISelection local13_69_mb8966f7d35a00c75 : local6_58_mb8966f7d35a00c75) {
               Vec3i local14_70_mb8966f7d35a00c75 = local13_69_mb8966f7d35a00c75.size();
               BetterBlockPos local15_71_mb8966f7d35a00c75 = local13_69_mb8966f7d35a00c75.min();
               BlockState[][][] local16_72_mb8966f7d35a00c75 = new BlockState[local14_70_mb8966f7d35a00c75.getX()][local14_70_mb8966f7d35a00c75.getZ()][local14_70_mb8966f7d35a00c75.getY()];

               for (int local17_73_mb8966f7d35a00c75 = 0; local17_73_mb8966f7d35a00c75 < local14_70_mb8966f7d35a00c75.getX(); local17_73_mb8966f7d35a00c75++) {
                  for (int local18_74_mb8966f7d35a00c75 = 0; local18_74_mb8966f7d35a00c75 < local14_70_mb8966f7d35a00c75.getY(); local18_74_mb8966f7d35a00c75++) {
                     for (int local19_75_mb8966f7d35a00c75 = 0;
                        local19_75_mb8966f7d35a00c75 < local14_70_mb8966f7d35a00c75.getZ();
                        local19_75_mb8966f7d35a00c75++
                     ) {
                        local16_72_mb8966f7d35a00c75[local17_73_mb8966f7d35a00c75][local19_75_mb8966f7d35a00c75][local18_74_mb8966f7d35a00c75] = local7_60_mb8966f7d35a00c75.get0(
                           local15_71_mb8966f7d35a00c75.x + local17_73_mb8966f7d35a00c75,
                           local15_71_mb8966f7d35a00c75.y + local18_74_mb8966f7d35a00c75,
                           local15_71_mb8966f7d35a00c75.z + local19_75_mb8966f7d35a00c75
                        );
                     }
                  }
               }

               ISchematic local17_79_mb8966f7d35a00c75 = new StaticSchematic(local16_72_mb8966f7d35a00c75);
               local9_62_mb8966f7d35a00c75.put(
                  local17_79_mb8966f7d35a00c75,
                  local15_71_mb8966f7d35a00c75.x - local8_61_mb8966f7d35a00c75.x,
                  local15_71_mb8966f7d35a00c75.y - local8_61_mb8966f7d35a00c75.y,
                  local15_71_mb8966f7d35a00c75.z - local8_61_mb8966f7d35a00c75.z
               );
            }

            this.clipboard = local9_62_mb8966f7d35a00c75;
            this.clipboardOffset = local8_61_mb8966f7d35a00c75.subtract(local5_57_mb8966f7d35a00c75);
            this.logDirect("Selection copied");
         } else if (local3_1_mb8966f7d35a00c75 == SelCommand.Action.PASTE) {
            BetterBlockPos local4_84_mb8966f7d35a00c75 = this.ctx.viewerPos();
            BetterBlockPos local5_87_mb8966f7d35a00c75 = arg1_mb8966f7d35a00c75.hasAny()
               ? arg1_mb8966f7d35a00c75.getDatatypePost(RelativeBlockPos.INSTANCE, local4_84_mb8966f7d35a00c75)
               : local4_84_mb8966f7d35a00c75;
            arg1_mb8966f7d35a00c75.requireMax(0);
            if (this.clipboard == null) {
               throw new CommandInvalidStateException("You need to copy a selection first");
            }

            this.baritone.getBuilderProcess().build("Fill", this.clipboard, local5_87_mb8966f7d35a00c75.offset(this.clipboardOffset));
            this.logDirect("Building now");
         } else if (local3_1_mb8966f7d35a00c75 == SelCommand.Action.EXPAND
            || local3_1_mb8966f7d35a00c75 == SelCommand.Action.CONTRACT
            || local3_1_mb8966f7d35a00c75 == SelCommand.Action.SHIFT) {
            arg1_mb8966f7d35a00c75.requireExactly(3);
            SelCommand.TransformTarget local4_92_mb8966f7d35a00c75 = SelCommand.TransformTarget.getByName(arg1_mb8966f7d35a00c75.getString());
            if (local4_92_mb8966f7d35a00c75 == null) {
               throw new CommandInvalidStateException("Invalid transform type");
            }

            Direction local5_94_mb8966f7d35a00c75 = arg1_mb8966f7d35a00c75.getDatatypeFor(ForDirection.INSTANCE);
            int local6_95_mb8966f7d35a00c75 = arg1_mb8966f7d35a00c75.getAs(Integer.class);
            ISelection[] local7_96_mb8966f7d35a00c75 = this.manager.getSelections();
            if (local7_96_mb8966f7d35a00c75.length < 1) {
               throw new CommandInvalidStateException("No selections found");
            }

            local7_96_mb8966f7d35a00c75 = local4_92_mb8966f7d35a00c75.transform(local7_96_mb8966f7d35a00c75);

            for (ISelection local11_99_mb8966f7d35a00c75 : local7_96_mb8966f7d35a00c75) {
               if (local3_1_mb8966f7d35a00c75 == SelCommand.Action.EXPAND) {
                  this.manager.expand(local11_99_mb8966f7d35a00c75, local5_94_mb8966f7d35a00c75, local6_95_mb8966f7d35a00c75);
               } else if (local3_1_mb8966f7d35a00c75 == SelCommand.Action.CONTRACT) {
                  this.manager.contract(local11_99_mb8966f7d35a00c75, local5_94_mb8966f7d35a00c75, local6_95_mb8966f7d35a00c75);
               } else {
                  this.manager.shift(local11_99_mb8966f7d35a00c75, local5_94_mb8966f7d35a00c75, local6_95_mb8966f7d35a00c75);
               }
            }

            this.logDirect(String.format("Transformed %d selections", local7_96_mb8966f7d35a00c75.length));
         }
      } else {
         if (local3_1_mb8966f7d35a00c75 == SelCommand.Action.POS2 && this.pos1 == null) {
            throw new CommandInvalidStateException("Set pos1 first before using pos2");
         }

         BetterBlockPos local4_5_mb8966f7d35a00c75 = this.ctx.viewerPos();
         BetterBlockPos local5_8_mb8966f7d35a00c75 = arg1_mb8966f7d35a00c75.hasAny()
            ? arg1_mb8966f7d35a00c75.getDatatypePost(RelativeBlockPos.INSTANCE, local4_5_mb8966f7d35a00c75)
            : local4_5_mb8966f7d35a00c75;
         arg1_mb8966f7d35a00c75.requireMax(0);
         if (local3_1_mb8966f7d35a00c75 == SelCommand.Action.POS1) {
            this.pos1 = local5_8_mb8966f7d35a00c75;
            this.logDirect("Position 1 has been set");
         } else {
            this.manager.addSelection(this.pos1, local5_8_mb8966f7d35a00c75);
            this.pos1 = null;
            this.logDirect("Selection added");
         }
      }
   }

   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The sel command allows you to manipulate Baritone's selections, similarly to WorldEdit.",
         "",
         "Using these selections, you can clear areas, fill them with blocks, or something else.",
         "",
         "The expand/contract/shift commands use a kind of selector to choose which selections to target. Supported ones are a/all, n/newest, and o/oldest.",
         "",
         "Usage:",
         "> sel pos1/p1/1 - Set position 1 to your current position.",
         "> sel pos1/p1/1 <x> <y> <z> - Set position 1 to a relative position.",
         "> sel pos2/p2/2 - Set position 2 to your current position.",
         "> sel pos2/p2/2 <x> <y> <z> - Set position 2 to a relative position.",
         "",
         "> sel clear/c - Clear the selection.",
         "> sel undo/u - Undo the last action (setting positions, creating selections, etc.)",
         "> sel set/fill/s/f [block] - Completely fill all selections with a block.",
         "> sel walls/w [block] - Fill in the walls of the selection with a specified block.",
         "> sel shell/shl [block] - The same as walls, but fills in a ceiling and floor too.",
         "> sel sphere/sph [block] - Fills the selection with a sphere bounded by the sides.",
         "> sel hsphere/hsph [block] - The same as sphere, but hollow.",
         "> sel cylinder/cyl [block] <axis> - Fills the selection with a cylinder bounded by the sides, oriented about the given axis. (default=y)",
         "> sel hcylinder/hcyl [block] <axis> - The same as cylinder, but hollow.",
         "> sel cleararea/ca - Basically 'set air'.",
         "> sel replace/r <blocks...> <with> - Replaces blocks with another block.",
         "> sel copy/cp <x> <y> <z> - Copy the selected area relative to the specified or your position.",
         "> sel paste/p <x> <y> <z> - Build the copied area relative to the specified or your position.",
         "",
         "> sel expand <target> <direction> <blocks> - Expand the targets.",
         "> sel contract <target> <direction> <blocks> - Contract the targets.",
         "> sel shift <target> <direction> <blocks> - Shift the targets (does not resize)."
      );
   }

   @Override
   public Stream<String> tabComplete(String arg0_m292a55d5553975f0, IArgConsumer arg1_m292a55d5553975f0) throws CommandException {
      if (arg1_m292a55d5553975f0.hasExactlyOne()) {
         return new TabCompleteHelper().append(SelCommand.Action.getAllNames()).filterPrefix(arg1_m292a55d5553975f0.getString()).sortAlphabetically().stream();
      }

      SelCommand.Action local3_2_m292a55d5553975f0 = SelCommand.Action.getByName(arg1_m292a55d5553975f0.getString());
      if (local3_2_m292a55d5553975f0 != null) {
         if (local3_2_m292a55d5553975f0 != SelCommand.Action.POS1 && local3_2_m292a55d5553975f0 != SelCommand.Action.POS2) {
            if (local3_2_m292a55d5553975f0.isFillAction()) {
               if (arg1_m292a55d5553975f0.hasExactlyOne() || local3_2_m292a55d5553975f0 == SelCommand.Action.REPLACE) {
                  while (arg1_m292a55d5553975f0.has(2)) {
                     arg1_m292a55d5553975f0.get();
                  }

                  return arg1_m292a55d5553975f0.tabCompleteDatatype(ForBlockOptionalMeta.INSTANCE);
               }

               if (arg1_m292a55d5553975f0.hasExactly(2)
                  && (local3_2_m292a55d5553975f0 == SelCommand.Action.CYLINDER || local3_2_m292a55d5553975f0 == SelCommand.Action.HCYLINDER)) {
                  arg1_m292a55d5553975f0.get();
                  return arg1_m292a55d5553975f0.tabCompleteDatatype(ForAxis.INSTANCE);
               }
            } else if (local3_2_m292a55d5553975f0 == SelCommand.Action.EXPAND
               || local3_2_m292a55d5553975f0 == SelCommand.Action.CONTRACT
               || local3_2_m292a55d5553975f0 == SelCommand.Action.SHIFT) {
               if (arg1_m292a55d5553975f0.hasExactlyOne()) {
                  return new TabCompleteHelper()
                     .append(SelCommand.TransformTarget.getAllNames())
                     .filterPrefix(arg1_m292a55d5553975f0.getString())
                     .sortAlphabetically()
                     .stream();
               }

               SelCommand.TransformTarget local4_12_m292a55d5553975f0 = SelCommand.TransformTarget.getByName(arg1_m292a55d5553975f0.getString());
               if (local4_12_m292a55d5553975f0 != null && arg1_m292a55d5553975f0.hasExactlyOne()) {
                  return arg1_m292a55d5553975f0.tabCompleteDatatype(ForDirection.INSTANCE);
               }
            }
         } else if (arg1_m292a55d5553975f0.hasAtMost(3)) {
            return arg1_m292a55d5553975f0.tabCompleteDatatype(RelativeBlockPos.INSTANCE);
         }
      }

      return Stream.empty();
   }

   @Override
   public String getShortDesc() {
      return "WorldEdit-like commands";
   }

   enum Action {
      POS1("pos1", "p1", "1"),
      POS2("pos2", "p2", "2"),
      CLEAR("clear", "c"),
      UNDO("undo", "u"),
      SET("set", "fill", "s", "f"),
      WALLS("walls", "w"),
      SHELL("shell", "shl"),
      SPHERE("sphere", "sph"),
      HSPHERE("hsphere", "hsph"),
      CYLINDER("cylinder", "cyl"),
      HCYLINDER("hcylinder", "hcyl"),
      CLEARAREA("cleararea", "ca"),
      REPLACE("replace", "r"),
      EXPAND("expand", "ex"),
      COPY("copy", "cp"),
      PASTE("paste", "p"),
      CONTRACT("contract", "ct"),
      SHIFT("shift", "sh");

      private final String[] names;

      Action(String... arg2_m3a3fe97dedfdbd1c) {
         this.names = arg2_m3a3fe97dedfdbd1c;
      }

      public static SelCommand.Action getByName(String arg0_m9f75a4defc33eb99) {
         for (SelCommand.Action local4_2_m9f75a4defc33eb99 : values()) {
            for (String local8_4_m9f75a4defc33eb99 : local4_2_m9f75a4defc33eb99.names) {
               if (local8_4_m9f75a4defc33eb99.equalsIgnoreCase(arg0_m9f75a4defc33eb99)) {
                  return local4_2_m9f75a4defc33eb99;
               }
            }
         }

         return null;
      }

      public static String[] getAllNames() {
         Set<String> local0_0_mf4ff45e2e728f2e5 = new HashSet<>();

         for (SelCommand.Action local4_2_mf4ff45e2e728f2e5 : values()) {
            local0_0_mf4ff45e2e728f2e5.addAll(Arrays.asList(local4_2_mf4ff45e2e728f2e5.names));
         }

         return local0_0_mf4ff45e2e728f2e5.toArray(new String[0]);
      }

      public final boolean isFillAction() {
         return this == SET
            || this == WALLS
            || this == SHELL
            || this == SPHERE
            || this == HSPHERE
            || this == CYLINDER
            || this == HCYLINDER
            || this == CLEARAREA
            || this == REPLACE;
      }
   }

   enum TransformTarget {
      ALL(arg0_mbb12d5017253407e -> arg0_mbb12d5017253407e, "all", "a"),
      NEWEST(arg0_meeb8b2ed9448074d -> new ISelection[]{arg0_meeb8b2ed9448074d[arg0_meeb8b2ed9448074d.length - 1]}, "newest", "n"),
      OLDEST(arg0_mc987bbf46ba46213 -> new ISelection[]{arg0_mc987bbf46ba46213[0]}, "oldest", "o");

      private final Function<ISelection[], ISelection[]> transform;
      private final String[] names;

      TransformTarget(Function<ISelection[], ISelection[]> arg2_m13a0f8b534ec4512, String... arg3_m13a0f8b534ec4512) {
         this.transform = arg2_m13a0f8b534ec4512;
         this.names = arg3_m13a0f8b534ec4512;
      }

      public ISelection[] transform(ISelection[] arg0_me86de6ff8b56703a) {
         return this.transform.apply(arg0_me86de6ff8b56703a);
      }

      public static SelCommand.TransformTarget getByName(String arg0_m2f706537149852a0) {
         for (SelCommand.TransformTarget local4_2_m2f706537149852a0 : values()) {
            for (String local8_4_m2f706537149852a0 : local4_2_m2f706537149852a0.names) {
               if (local8_4_m2f706537149852a0.equalsIgnoreCase(arg0_m2f706537149852a0)) {
                  return local4_2_m2f706537149852a0;
               }
            }
         }

         return null;
      }

      public static String[] getAllNames() {
         Set<String> local0_0_m4e8502093f08a4fa = new HashSet<>();

         for (SelCommand.TransformTarget local4_2_m4e8502093f08a4fa : values()) {
            local0_0_m4e8502093f08a4fa.addAll(Arrays.asList(local4_2_m4e8502093f08a4fa.names));
         }

         return local0_0_m4e8502093f08a4fa.toArray(new String[0]);
      }
   }
}
