package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class WorldCoordinates implements Coordinates {
   private final WorldCoordinate x;
   private final WorldCoordinate y;
   private final WorldCoordinate z;

   @Override
   public boolean equals(Object arg0_m0ea1e6607a10af94) {
      if (this == arg0_m0ea1e6607a10af94) {
         return true;
      }

      if (arg0_m0ea1e6607a10af94 instanceof WorldCoordinates local2_2_m0ea1e6607a10af94) {
         if (!this.x.equals(local2_2_m0ea1e6607a10af94.x)) {
            return false;
         } else {
            return !this.y.equals(local2_2_m0ea1e6607a10af94.y) ? false : this.z.equals(local2_2_m0ea1e6607a10af94.z);
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean isYRelative() {
      return this.y.isRelative();
   }

   public WorldCoordinates(WorldCoordinate arg0_mc68a75b8bf795afe, WorldCoordinate arg1_mc68a75b8bf795afe, WorldCoordinate arg2_mc68a75b8bf795afe) {
      this.x = arg0_mc68a75b8bf795afe;
      this.y = arg1_mc68a75b8bf795afe;
      this.z = arg2_mc68a75b8bf795afe;
   }

   public static WorldCoordinates parseDouble(StringReader arg0_ma016d27eba68b19a, boolean arg1_ma016d27eba68b19a) throws CommandSyntaxException {
      int local2_1_ma016d27eba68b19a = arg0_ma016d27eba68b19a.getCursor();
      WorldCoordinate local3_2_ma016d27eba68b19a = WorldCoordinate.parseDouble(arg0_ma016d27eba68b19a, arg1_ma016d27eba68b19a);
      if (arg0_ma016d27eba68b19a.canRead() && arg0_ma016d27eba68b19a.peek() == ' ') {
         arg0_ma016d27eba68b19a.skip();
         WorldCoordinate local4_3_ma016d27eba68b19a = WorldCoordinate.parseDouble(arg0_ma016d27eba68b19a, false);
         if (arg0_ma016d27eba68b19a.canRead() && arg0_ma016d27eba68b19a.peek() == ' ') {
            arg0_ma016d27eba68b19a.skip();
            WorldCoordinate local5_4_ma016d27eba68b19a = WorldCoordinate.parseDouble(arg0_ma016d27eba68b19a, arg1_ma016d27eba68b19a);
            return new WorldCoordinates(local3_2_ma016d27eba68b19a, local4_3_ma016d27eba68b19a, local5_4_ma016d27eba68b19a);
         } else {
            arg0_ma016d27eba68b19a.setCursor(local2_1_ma016d27eba68b19a);
            throw Vec3Argument.ERROR_NOT_COMPLETE.createWithContext(arg0_ma016d27eba68b19a);
         }
      } else {
         arg0_ma016d27eba68b19a.setCursor(local2_1_ma016d27eba68b19a);
         throw Vec3Argument.ERROR_NOT_COMPLETE.createWithContext(arg0_ma016d27eba68b19a);
      }
   }

   public static WorldCoordinates absolute(double arg0_m08cac668f16f9eab, double arg1_m08cac668f16f9eab, double arg2_m08cac668f16f9eab) {
      return new WorldCoordinates(
         new WorldCoordinate(false, arg0_m08cac668f16f9eab),
         new WorldCoordinate(false, arg1_m08cac668f16f9eab),
         new WorldCoordinate(false, arg2_m08cac668f16f9eab)
      );
   }

   @Override
   public Vec3 getPosition(CommandSourceStack arg0_m0cd23709ad2a093f) {
      Vec3 local2_1_m0cd23709ad2a093f = arg0_m0cd23709ad2a093f.getPosition();
      return new Vec3(this.x.get(local2_1_m0cd23709ad2a093f.x), this.y.get(local2_1_m0cd23709ad2a093f.y), this.z.get(local2_1_m0cd23709ad2a093f.z));
   }

   public static WorldCoordinates absolute(Vec2 arg0_m5194c56e7038f515) {
      return new WorldCoordinates(
         new WorldCoordinate(false, arg0_m5194c56e7038f515.x), new WorldCoordinate(false, arg0_m5194c56e7038f515.y), new WorldCoordinate(true, 0.0)
      );
   }

   @Override
   public boolean isZRelative() {
      return this.z.isRelative();
   }

   public static WorldCoordinates parseInt(StringReader arg0_m748b608e3ca78c47) throws CommandSyntaxException {
      int local1_1_m748b608e3ca78c47 = arg0_m748b608e3ca78c47.getCursor();
      WorldCoordinate local2_2_m748b608e3ca78c47 = WorldCoordinate.parseInt(arg0_m748b608e3ca78c47);
      if (arg0_m748b608e3ca78c47.canRead() && arg0_m748b608e3ca78c47.peek() == ' ') {
         arg0_m748b608e3ca78c47.skip();
         WorldCoordinate local3_3_m748b608e3ca78c47 = WorldCoordinate.parseInt(arg0_m748b608e3ca78c47);
         if (arg0_m748b608e3ca78c47.canRead() && arg0_m748b608e3ca78c47.peek() == ' ') {
            arg0_m748b608e3ca78c47.skip();
            WorldCoordinate local4_4_m748b608e3ca78c47 = WorldCoordinate.parseInt(arg0_m748b608e3ca78c47);
            return new WorldCoordinates(local2_2_m748b608e3ca78c47, local3_3_m748b608e3ca78c47, local4_4_m748b608e3ca78c47);
         } else {
            arg0_m748b608e3ca78c47.setCursor(local1_1_m748b608e3ca78c47);
            throw Vec3Argument.ERROR_NOT_COMPLETE.createWithContext(arg0_m748b608e3ca78c47);
         }
      } else {
         arg0_m748b608e3ca78c47.setCursor(local1_1_m748b608e3ca78c47);
         throw Vec3Argument.ERROR_NOT_COMPLETE.createWithContext(arg0_m748b608e3ca78c47);
      }
   }

   @Override
   public int hashCode() {
      int local1_1_m5d6f5efe28f58b89 = this.x.hashCode();
      local1_1_m5d6f5efe28f58b89 = 31 * local1_1_m5d6f5efe28f58b89 + this.y.hashCode();
      return 31 * local1_1_m5d6f5efe28f58b89 + this.z.hashCode();
   }

   @Override
   public boolean isXRelative() {
      return this.x.isRelative();
   }

   @Override
   public Vec2 getRotation(CommandSourceStack arg0_m1628545dd12a535c) {
      Vec2 local2_1_m1628545dd12a535c = arg0_m1628545dd12a535c.getRotation();
      return new Vec2((float)this.x.get(local2_1_m1628545dd12a535c.x), (float)this.y.get(local2_1_m1628545dd12a535c.y));
   }
}
