package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class TeleportCommand {
   private static final SimpleCommandExceptionType INVALID_POSITION = new SimpleCommandExceptionType(
      Component.translatable("commands.teleport.invalidPosition")
   );

   private static void performTeleport(
      CommandSourceStack arg0_m01e7799963e5432a,
      Entity arg1_m01e7799963e5432a,
      ServerLevel arg2_m01e7799963e5432a,
      double arg3_m01e7799963e5432a,
      double arg4_m01e7799963e5432a,
      double arg5_m01e7799963e5432a,
      Set<Relative> arg6_m01e7799963e5432a,
      float arg7_m01e7799963e5432a,
      float arg8_m01e7799963e5432a,
      @Nullable LookAt arg9_m01e7799963e5432a
   ) throws CommandSyntaxException {
      BlockPos local13_1_m01e7799963e5432a = BlockPos.containing(arg3_m01e7799963e5432a, arg4_m01e7799963e5432a, arg5_m01e7799963e5432a);
      if (!Level.isInSpawnableBounds(local13_1_m01e7799963e5432a)) {
         throw INVALID_POSITION.create();
      }

      double local14_5_m01e7799963e5432a = arg6_m01e7799963e5432a.contains(Relative.X)
         ? arg3_m01e7799963e5432a - arg1_m01e7799963e5432a.getX()
         : arg3_m01e7799963e5432a;
      double local16_8_m01e7799963e5432a = arg6_m01e7799963e5432a.contains(Relative.Y)
         ? arg4_m01e7799963e5432a - arg1_m01e7799963e5432a.getY()
         : arg4_m01e7799963e5432a;
      double local18_11_m01e7799963e5432a = arg6_m01e7799963e5432a.contains(Relative.Z)
         ? arg5_m01e7799963e5432a - arg1_m01e7799963e5432a.getZ()
         : arg5_m01e7799963e5432a;
      float local20_14_m01e7799963e5432a = arg6_m01e7799963e5432a.contains(Relative.Y_ROT)
         ? arg7_m01e7799963e5432a - arg1_m01e7799963e5432a.getYRot()
         : arg7_m01e7799963e5432a;
      float local21_17_m01e7799963e5432a = arg6_m01e7799963e5432a.contains(Relative.X_ROT)
         ? arg8_m01e7799963e5432a - arg1_m01e7799963e5432a.getXRot()
         : arg8_m01e7799963e5432a;
      float local22_18_m01e7799963e5432a = Mth.wrapDegrees(local20_14_m01e7799963e5432a);
      float local23_19_m01e7799963e5432a = Mth.wrapDegrees(local21_17_m01e7799963e5432a);
      if (arg1_m01e7799963e5432a.teleportTo(
         arg2_m01e7799963e5432a,
         local14_5_m01e7799963e5432a,
         local16_8_m01e7799963e5432a,
         local18_11_m01e7799963e5432a,
         arg6_m01e7799963e5432a,
         local22_18_m01e7799963e5432a,
         local23_19_m01e7799963e5432a,
         true
      )) {
         if (arg9_m01e7799963e5432a != null) {
            arg9_m01e7799963e5432a.perform(arg0_m01e7799963e5432a, arg1_m01e7799963e5432a);
         }

         if (!(arg1_m01e7799963e5432a instanceof LivingEntity local24_21_m01e7799963e5432a && local24_21_m01e7799963e5432a.isFallFlying())) {
            arg1_m01e7799963e5432a.setDeltaMovement(arg1_m01e7799963e5432a.getDeltaMovement().multiply(1.0, 0.0, 1.0));
            arg1_m01e7799963e5432a.setOnGround(true);
         }

         if (arg1_m01e7799963e5432a instanceof PathfinderMob local24_24_m01e7799963e5432a) {
            local24_24_m01e7799963e5432a.getNavigation().stop();
         }
      }
   }

   private static int teleportToEntity(
      CommandSourceStack arg0_m18b61878b17daaae, Collection<? extends Entity> arg1_m18b61878b17daaae, Entity arg2_m18b61878b17daaae
   ) throws CommandSyntaxException {
      for (Entity local4_2_m18b61878b17daaae : arg1_m18b61878b17daaae) {
         performTeleport(
            arg0_m18b61878b17daaae,
            local4_2_m18b61878b17daaae,
            (ServerLevel)arg2_m18b61878b17daaae.level(),
            arg2_m18b61878b17daaae.getX(),
            arg2_m18b61878b17daaae.getY(),
            arg2_m18b61878b17daaae.getZ(),
            EnumSet.noneOf(Relative.class),
            arg2_m18b61878b17daaae.getYRot(),
            arg2_m18b61878b17daaae.getXRot(),
            null
         );
      }

      if (arg1_m18b61878b17daaae.size() == 1) {
         arg0_m18b61878b17daaae.sendSuccess(
            () -> Component.translatable(
               "commands.teleport.success.entity.single", arg1_m18b61878b17daaae.iterator().next().getDisplayName(), arg2_m18b61878b17daaae.getDisplayName()
            ),
            true
         );
      } else {
         arg0_m18b61878b17daaae.sendSuccess(
            () -> Component.translatable("commands.teleport.success.entity.multiple", arg1_m18b61878b17daaae.size(), arg2_m18b61878b17daaae.getDisplayName()),
            true
         );
      }

      return arg1_m18b61878b17daaae.size();
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_mb2dc44ab32ee1f9f) {
      LiteralCommandNode<CommandSourceStack> local1_1_mb2dc44ab32ee1f9f = arg0_mb2dc44ab32ee1f9f.register(
         Commands.literal("teleport")
            .requires(arg0_m41ea3dfcca398ee2 -> arg0_m41ea3dfcca398ee2.hasPermission(2))
            .then(
               Commands.argument("location", Vec3Argument.vec3())
                  .executes(
                     arg0_mb7b0512d20eba840 -> teleportToPos(
                        arg0_mb7b0512d20eba840.getSource(),
                        Collections.singleton(arg0_mb7b0512d20eba840.getSource().getEntityOrException()),
                        arg0_mb7b0512d20eba840.getSource().getLevel(),
                        Vec3Argument.getCoordinates(arg0_mb7b0512d20eba840, "location"),
                        null,
                        null
                     )
                  )
            )
            .then(
               Commands.argument("destination", EntityArgument.entity())
                  .executes(
                     arg0_m66c08c8c87dfbaa3 -> teleportToEntity(
                        arg0_m66c08c8c87dfbaa3.getSource(),
                        Collections.singleton(arg0_m66c08c8c87dfbaa3.getSource().getEntityOrException()),
                        EntityArgument.getEntity(arg0_m66c08c8c87dfbaa3, "destination")
                     )
                  )
            )
            .then(
               Commands.argument("targets", EntityArgument.entities())
                  .then(
                     Commands.argument("location", Vec3Argument.vec3())
                        .executes(
                           arg0_m95c2a68b9f64c0ca -> teleportToPos(
                              arg0_m95c2a68b9f64c0ca.getSource(),
                              EntityArgument.getEntities(arg0_m95c2a68b9f64c0ca, "targets"),
                              arg0_m95c2a68b9f64c0ca.getSource().getLevel(),
                              Vec3Argument.getCoordinates(arg0_m95c2a68b9f64c0ca, "location"),
                              null,
                              null
                           )
                        )
                        .then(
                           Commands.argument("rotation", RotationArgument.rotation())
                              .executes(
                                 arg0_m5640c0814f1c31cc -> teleportToPos(
                                    arg0_m5640c0814f1c31cc.getSource(),
                                    EntityArgument.getEntities(arg0_m5640c0814f1c31cc, "targets"),
                                    arg0_m5640c0814f1c31cc.getSource().getLevel(),
                                    Vec3Argument.getCoordinates(arg0_m5640c0814f1c31cc, "location"),
                                    RotationArgument.getRotation(arg0_m5640c0814f1c31cc, "rotation"),
                                    null
                                 )
                              )
                        )
                        .then(
                           Commands.literal("facing")
                              .then(
                                 Commands.literal("entity")
                                    .then(
                                       Commands.argument("facingEntity", EntityArgument.entity())
                                          .executes(
                                             arg0_m03777f5f72a4f3a7 -> teleportToPos(
                                                arg0_m03777f5f72a4f3a7.getSource(),
                                                EntityArgument.getEntities(arg0_m03777f5f72a4f3a7, "targets"),
                                                arg0_m03777f5f72a4f3a7.getSource().getLevel(),
                                                Vec3Argument.getCoordinates(arg0_m03777f5f72a4f3a7, "location"),
                                                null,
                                                new LookAt.LookAtEntity(
                                                   EntityArgument.getEntity(arg0_m03777f5f72a4f3a7, "facingEntity"), EntityAnchorArgument.Anchor.FEET
                                                )
                                             )
                                          )
                                          .then(
                                             Commands.argument("facingAnchor", EntityAnchorArgument.anchor())
                                                .executes(
                                                   arg0_m1f450ce57e413e5b -> teleportToPos(
                                                      arg0_m1f450ce57e413e5b.getSource(),
                                                      EntityArgument.getEntities(arg0_m1f450ce57e413e5b, "targets"),
                                                      arg0_m1f450ce57e413e5b.getSource().getLevel(),
                                                      Vec3Argument.getCoordinates(arg0_m1f450ce57e413e5b, "location"),
                                                      null,
                                                      new LookAt.LookAtEntity(
                                                         EntityArgument.getEntity(arg0_m1f450ce57e413e5b, "facingEntity"),
                                                         EntityAnchorArgument.getAnchor(arg0_m1f450ce57e413e5b, "facingAnchor")
                                                      )
                                                   )
                                                )
                                          )
                                    )
                              )
                              .then(
                                 Commands.argument("facingLocation", Vec3Argument.vec3())
                                    .executes(
                                       arg0_m3bf254ce8d4a1ab5 -> teleportToPos(
                                          arg0_m3bf254ce8d4a1ab5.getSource(),
                                          EntityArgument.getEntities(arg0_m3bf254ce8d4a1ab5, "targets"),
                                          arg0_m3bf254ce8d4a1ab5.getSource().getLevel(),
                                          Vec3Argument.getCoordinates(arg0_m3bf254ce8d4a1ab5, "location"),
                                          null,
                                          new LookAt.LookAtPosition(Vec3Argument.getVec3(arg0_m3bf254ce8d4a1ab5, "facingLocation"))
                                       )
                                    )
                              )
                        )
                  )
                  .then(
                     Commands.argument("destination", EntityArgument.entity())
                        .executes(
                           arg0_m86f709d3e5fdaacc -> teleportToEntity(
                              arg0_m86f709d3e5fdaacc.getSource(),
                              EntityArgument.getEntities(arg0_m86f709d3e5fdaacc, "targets"),
                              EntityArgument.getEntity(arg0_m86f709d3e5fdaacc, "destination")
                           )
                        )
                  )
            )
      );
      arg0_mb2dc44ab32ee1f9f.register(
         Commands.literal("tp").requires(arg0_m0d866f2045e59f9a -> arg0_m0d866f2045e59f9a.hasPermission(2)).redirect(local1_1_mb2dc44ab32ee1f9f)
      );
   }

   private static String formatDouble(double arg0_m8950e109c5bdefdb) {
      return String.format(Locale.ROOT, "%f", arg0_m8950e109c5bdefdb);
   }

   private static Set<Relative> getRelatives(Coordinates arg0_m24f53c6affd607fb, @Nullable Coordinates arg1_m24f53c6affd607fb, boolean arg2_m24f53c6affd607fb) {
      Set<Relative> local3_1_m24f53c6affd607fb = EnumSet.noneOf(Relative.class);
      if (arg0_m24f53c6affd607fb.isXRelative()) {
         local3_1_m24f53c6affd607fb.add(Relative.DELTA_X);
         if (arg2_m24f53c6affd607fb) {
            local3_1_m24f53c6affd607fb.add(Relative.X);
         }
      }

      if (arg0_m24f53c6affd607fb.isYRelative()) {
         local3_1_m24f53c6affd607fb.add(Relative.DELTA_Y);
         if (arg2_m24f53c6affd607fb) {
            local3_1_m24f53c6affd607fb.add(Relative.Y);
         }
      }

      if (arg0_m24f53c6affd607fb.isZRelative()) {
         local3_1_m24f53c6affd607fb.add(Relative.DELTA_Z);
         if (arg2_m24f53c6affd607fb) {
            local3_1_m24f53c6affd607fb.add(Relative.Z);
         }
      }

      if (arg1_m24f53c6affd607fb == null || arg1_m24f53c6affd607fb.isXRelative()) {
         local3_1_m24f53c6affd607fb.add(Relative.X_ROT);
      }

      if (arg1_m24f53c6affd607fb == null || arg1_m24f53c6affd607fb.isYRelative()) {
         local3_1_m24f53c6affd607fb.add(Relative.Y_ROT);
      }

      return local3_1_m24f53c6affd607fb;
   }

   private static int teleportToPos(
      CommandSourceStack arg0_m8d25c336040e13ca,
      Collection<? extends Entity> arg1_m8d25c336040e13ca,
      ServerLevel arg2_m8d25c336040e13ca,
      Coordinates arg3_m8d25c336040e13ca,
      @Nullable Coordinates arg4_m8d25c336040e13ca,
      @Nullable LookAt arg5_m8d25c336040e13ca
   ) throws CommandSyntaxException {
      Vec3 local6_1_m8d25c336040e13ca = arg3_m8d25c336040e13ca.getPosition(arg0_m8d25c336040e13ca);
      Vec2 local7_4_m8d25c336040e13ca = arg4_m8d25c336040e13ca == null ? null : arg4_m8d25c336040e13ca.getRotation(arg0_m8d25c336040e13ca);

      for (Entity local9_6_m8d25c336040e13ca : arg1_m8d25c336040e13ca) {
         Set<Relative> local10_9_m8d25c336040e13ca = getRelatives(
            arg3_m8d25c336040e13ca, arg4_m8d25c336040e13ca, local9_6_m8d25c336040e13ca.level().dimension() == arg2_m8d25c336040e13ca.dimension()
         );
         if (local7_4_m8d25c336040e13ca == null) {
            performTeleport(
               arg0_m8d25c336040e13ca,
               local9_6_m8d25c336040e13ca,
               arg2_m8d25c336040e13ca,
               local6_1_m8d25c336040e13ca.x,
               local6_1_m8d25c336040e13ca.y,
               local6_1_m8d25c336040e13ca.z,
               local10_9_m8d25c336040e13ca,
               local9_6_m8d25c336040e13ca.getYRot(),
               local9_6_m8d25c336040e13ca.getXRot(),
               arg5_m8d25c336040e13ca
            );
         } else {
            performTeleport(
               arg0_m8d25c336040e13ca,
               local9_6_m8d25c336040e13ca,
               arg2_m8d25c336040e13ca,
               local6_1_m8d25c336040e13ca.x,
               local6_1_m8d25c336040e13ca.y,
               local6_1_m8d25c336040e13ca.z,
               local10_9_m8d25c336040e13ca,
               local7_4_m8d25c336040e13ca.y,
               local7_4_m8d25c336040e13ca.x,
               arg5_m8d25c336040e13ca
            );
         }
      }

      if (arg1_m8d25c336040e13ca.size() == 1) {
         arg0_m8d25c336040e13ca.sendSuccess(
            () -> Component.translatable(
               "commands.teleport.success.location.single",
               arg1_m8d25c336040e13ca.iterator().next().getDisplayName(),
               formatDouble(local6_1_m8d25c336040e13ca.x),
               formatDouble(local6_1_m8d25c336040e13ca.y),
               formatDouble(local6_1_m8d25c336040e13ca.z)
            ),
            true
         );
      } else {
         arg0_m8d25c336040e13ca.sendSuccess(
            () -> Component.translatable(
               "commands.teleport.success.location.multiple",
               arg1_m8d25c336040e13ca.size(),
               formatDouble(local6_1_m8d25c336040e13ca.x),
               formatDouble(local6_1_m8d25c336040e13ca.y),
               formatDouble(local6_1_m8d25c336040e13ca.z)
            ),
            true
         );
      }

      return arg1_m8d25c336040e13ca.size();
   }
}
