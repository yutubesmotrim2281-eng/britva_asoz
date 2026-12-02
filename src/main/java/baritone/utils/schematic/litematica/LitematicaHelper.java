package baritone.utils.schematic.litematica;

import baritone.api.schematic.CompositeSchematic;
import baritone.api.schematic.IStaticSchematic;
import baritone.utils.schematic.StaticSchematic;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import sg.LitematicaWorldHandler;
import sg.LitematicaSchematicPlacement;
import sg.LitematicaApiMarker;
import sg.LitematicaDataManager;
import sg.LitematicaSubRegionPlacement;

public final class LitematicaHelper {
   private static sg.LitematicaSchematicPlacement getPlacement(int arg0_m73d8c8556e58ab88) {
      return sg.LitematicaDataManager.getPlacementManager().getAllPlacements().get(arg0_m73d8c8556e58ab88);
   }

   public static boolean isLitematicaPresent() {
      try {
         Class.forName(sg.LitematicaApiMarker.class.getName());
         return true;
      } catch (ClassNotFoundException | NoClassDefFoundError local0_3_m7e90386d8b009717) {
         return false;
      }
   }

   public static boolean hasLoadedSchematic(int arg0_m9bcaf82db7a3a47f) {
      return 0 <= arg0_m9bcaf82db7a3a47f && arg0_m9bcaf82db7a3a47f < sg.LitematicaDataManager.getPlacementManager().getAllPlacements().size();
   }

   public static Tuple<IStaticSchematic, Vec3i> getSchematic(int arg0_m283228d368ca2502) {
      sg.LitematicaSchematicPlacement local1_1_m283228d368ca2502 = getPlacement(arg0_m283228d368ca2502);
      int local2_2_m283228d368ca2502 = Integer.MAX_VALUE;
      int local3_3_m283228d368ca2502 = Integer.MAX_VALUE;
      int local4_4_m283228d368ca2502 = Integer.MAX_VALUE;
      HashMap<Vec3i, StaticSchematic> local5_5_m283228d368ca2502 = new HashMap<>();
      Level local6_6_m283228d368ca2502 = sg.LitematicaWorldHandler.getSchematicWorld();

      for (Entry<String, sg.LitematicaSubRegionPlacement> local8_8_m283228d368ca2502 : local1_1_m283228d368ca2502.getEnabledSubRegionPlacements().entrySet()) {
         sg.LitematicaSubRegionPlacement local9_9_m283228d368ca2502 = local8_8_m283228d368ca2502.getValue();
         Vec3i local10_10_m283228d368ca2502 = transform(
            local9_9_m283228d368ca2502.getPosition(), local1_1_m283228d368ca2502.getMirror(), local1_1_m283228d368ca2502.getRotation()
         );
         Vec3i local11_11_m283228d368ca2502 = local1_1_m283228d368ca2502.getSchematic().getSubRegionSize(local8_8_m283228d368ca2502.getKey());
         local11_11_m283228d368ca2502 = transform(
            local11_11_m283228d368ca2502, local1_1_m283228d368ca2502.getMirror(), local1_1_m283228d368ca2502.getRotation()
         );
         local11_11_m283228d368ca2502 = transform(
            local11_11_m283228d368ca2502, local9_9_m283228d368ca2502.getMirror(), local9_9_m283228d368ca2502.getRotation()
         );
         int local12_12_m283228d368ca2502 = Math.min(local11_11_m283228d368ca2502.getX() + 1, 0);
         int local13_13_m283228d368ca2502 = Math.min(local11_11_m283228d368ca2502.getY() + 1, 0);
         int local14_14_m283228d368ca2502 = Math.min(local11_11_m283228d368ca2502.getZ() + 1, 0);
         local2_2_m283228d368ca2502 = Math.min(local2_2_m283228d368ca2502, local10_10_m283228d368ca2502.getX() + local12_12_m283228d368ca2502);
         local3_3_m283228d368ca2502 = Math.min(local3_3_m283228d368ca2502, local10_10_m283228d368ca2502.getY() + local13_13_m283228d368ca2502);
         local4_4_m283228d368ca2502 = Math.min(local4_4_m283228d368ca2502, local10_10_m283228d368ca2502.getZ() + local14_14_m283228d368ca2502);
         BlockPos local15_15_m283228d368ca2502 = local1_1_m283228d368ca2502.getOrigin()
            .offset(local10_10_m283228d368ca2502)
            .offset(local12_12_m283228d368ca2502, local13_13_m283228d368ca2502, local14_14_m283228d368ca2502);
         BlockState[][][] local16_16_m283228d368ca2502 = new BlockState[Math.abs(local11_11_m283228d368ca2502.getX())][Math.abs(
            local11_11_m283228d368ca2502.getZ()
         )][Math.abs(local11_11_m283228d368ca2502.getY())];

         for (int local17_17_m283228d368ca2502 = 0; local17_17_m283228d368ca2502 < local16_16_m283228d368ca2502.length; local17_17_m283228d368ca2502++) {
            for (int local18_18_m283228d368ca2502 = 0;
               local18_18_m283228d368ca2502 < local16_16_m283228d368ca2502[local17_17_m283228d368ca2502].length;
               local18_18_m283228d368ca2502++
            ) {
               for (int local19_19_m283228d368ca2502 = 0;
                  local19_19_m283228d368ca2502 < local16_16_m283228d368ca2502[local17_17_m283228d368ca2502][local18_18_m283228d368ca2502].length;
                  local19_19_m283228d368ca2502++
               ) {
                  local16_16_m283228d368ca2502[local17_17_m283228d368ca2502][local18_18_m283228d368ca2502][local19_19_m283228d368ca2502] = local6_6_m283228d368ca2502.getBlockState(
                     local15_15_m283228d368ca2502.offset(local17_17_m283228d368ca2502, local19_19_m283228d368ca2502, local18_18_m283228d368ca2502)
                  );
               }
            }
         }

         StaticSchematic local17_23_m283228d368ca2502 = new StaticSchematic(local16_16_m283228d368ca2502);
         local5_5_m283228d368ca2502.put(
            local10_10_m283228d368ca2502.offset(local12_12_m283228d368ca2502, local13_13_m283228d368ca2502, local14_14_m283228d368ca2502),
            local17_23_m283228d368ca2502
         );
      }

      LitematicaHelper.LitematicaPlacementSchematic local7_26_m283228d368ca2502 = new LitematicaHelper.LitematicaPlacementSchematic(
         local1_1_m283228d368ca2502.getName()
      );

      for (Entry<Vec3i, StaticSchematic> local9_28_m283228d368ca2502 : local5_5_m283228d368ca2502.entrySet()) {
         Vec3i local10_29_m283228d368ca2502 = local9_28_m283228d368ca2502.getKey()
            .offset(-local2_2_m283228d368ca2502, -local3_3_m283228d368ca2502, -local4_4_m283228d368ca2502);
         local7_26_m283228d368ca2502.put(
            local9_28_m283228d368ca2502.getValue(),
            local10_29_m283228d368ca2502.getX(),
            local10_29_m283228d368ca2502.getY(),
            local10_29_m283228d368ca2502.getZ()
         );
      }

      return new Tuple<>(
         local7_26_m283228d368ca2502, local1_1_m283228d368ca2502.getOrigin().offset(local2_2_m283228d368ca2502, local3_3_m283228d368ca2502, local4_4_m283228d368ca2502)
      );
   }

   private static Vec3i transform(Vec3i arg0_m785eb84e5c89db6b, Mirror arg1_m785eb84e5c89db6b, Rotation arg2_m785eb84e5c89db6b) {
      int local3_1_m785eb84e5c89db6b = arg0_m785eb84e5c89db6b.getX();
      int local4_2_m785eb84e5c89db6b = arg0_m785eb84e5c89db6b.getZ();
      if (arg1_m785eb84e5c89db6b == Mirror.LEFT_RIGHT) {
         local4_2_m785eb84e5c89db6b = -local4_2_m785eb84e5c89db6b;
      } else if (arg1_m785eb84e5c89db6b == Mirror.FRONT_BACK) {
         local3_1_m785eb84e5c89db6b = -local3_1_m785eb84e5c89db6b;
      }

      switch (arg2_m785eb84e5c89db6b) {
         case CLOCKWISE_90:
            return new Vec3i(-local4_2_m785eb84e5c89db6b, arg0_m785eb84e5c89db6b.getY(), local3_1_m785eb84e5c89db6b);
         case CLOCKWISE_180:
            return new Vec3i(-local3_1_m785eb84e5c89db6b, arg0_m785eb84e5c89db6b.getY(), -local4_2_m785eb84e5c89db6b);
         case COUNTERCLOCKWISE_90:
            return new Vec3i(local4_2_m785eb84e5c89db6b, arg0_m785eb84e5c89db6b.getY(), -local3_1_m785eb84e5c89db6b);
         default:
            return new Vec3i(local3_1_m785eb84e5c89db6b, arg0_m785eb84e5c89db6b.getY(), local4_2_m785eb84e5c89db6b);
      }
   }

   private static class LitematicaPlacementSchematic extends CompositeSchematic implements IStaticSchematic {
      private final String name;

      public LitematicaPlacementSchematic(String arg0_m3f88bb63824976a6) {
         super(0, 0, 0);
         this.name = arg0_m3f88bb63824976a6;
      }

      @Override
      public BlockState getDirect(int arg0_m0ceef5c16ecba0a5, int arg1_m0ceef5c16ecba0a5, int arg2_m0ceef5c16ecba0a5) {
         return this.inSchematic(arg0_m0ceef5c16ecba0a5, arg1_m0ceef5c16ecba0a5, arg2_m0ceef5c16ecba0a5, null)
            ? this.desiredState(arg0_m0ceef5c16ecba0a5, arg1_m0ceef5c16ecba0a5, arg2_m0ceef5c16ecba0a5, null, Collections.emptyList())
            : null;
      }

      @Override
      public String toString() {
         return this.name;
      }
   }
}
