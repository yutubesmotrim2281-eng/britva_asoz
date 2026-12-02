package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SummonCommand {
   private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.summon.failed"));
   private static final SimpleCommandExceptionType ERROR_DUPLICATE_UUID = new SimpleCommandExceptionType(Component.translatable("commands.summon.failed.uuid"));
   private static final SimpleCommandExceptionType INVALID_POSITION = new SimpleCommandExceptionType(Component.translatable("commands.summon.invalidPosition"));

   public static Entity createEntity(
      CommandSourceStack arg0_m42a9dd797e08d347,
      Holder.Reference<EntityType<?>> arg1_m42a9dd797e08d347,
      Vec3 arg2_m42a9dd797e08d347,
      CompoundTag arg3_m42a9dd797e08d347,
      boolean arg4_m42a9dd797e08d347
   ) throws CommandSyntaxException {
      BlockPos local5_1_m42a9dd797e08d347 = BlockPos.containing(arg2_m42a9dd797e08d347);
      if (!Level.isInSpawnableBounds(local5_1_m42a9dd797e08d347)) {
         throw INVALID_POSITION.create();
      }

      CompoundTag local6_3_m42a9dd797e08d347 = arg3_m42a9dd797e08d347.copy();
      local6_3_m42a9dd797e08d347.putString("id", arg1_m42a9dd797e08d347.key().location().toString());
      ServerLevel local7_4_m42a9dd797e08d347 = arg0_m42a9dd797e08d347.getLevel();
      Entity local8_5_m42a9dd797e08d347 = EntityType.loadEntityRecursive(
         local6_3_m42a9dd797e08d347,
         local7_4_m42a9dd797e08d347,
         EntitySpawnReason.COMMAND,
         arg1_m0cd44456c8bccec9 -> {
            arg1_m0cd44456c8bccec9.moveTo(
               arg2_m42a9dd797e08d347.x, arg2_m42a9dd797e08d347.y, arg2_m42a9dd797e08d347.z, arg1_m0cd44456c8bccec9.getYRot(), arg1_m0cd44456c8bccec9.getXRot()
            );
            return arg1_m0cd44456c8bccec9;
         }
      );
      if (local8_5_m42a9dd797e08d347 == null) {
         throw ERROR_FAILED.create();
      }

      if (arg4_m42a9dd797e08d347 && local8_5_m42a9dd797e08d347 instanceof Mob) {
         ((Mob)local8_5_m42a9dd797e08d347)
            .finalizeSpawn(
               arg0_m42a9dd797e08d347.getLevel(),
               arg0_m42a9dd797e08d347.getLevel().getCurrentDifficultyAt(local8_5_m42a9dd797e08d347.blockPosition()),
               EntitySpawnReason.COMMAND,
               null
            );
      }

      if (!local7_4_m42a9dd797e08d347.tryAddFreshEntityWithPassengers(local8_5_m42a9dd797e08d347)) {
         throw ERROR_DUPLICATE_UUID.create();
      } else {
         return local8_5_m42a9dd797e08d347;
      }
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m5c3bb88af69d8336, CommandBuildContext arg1_m5c3bb88af69d8336) {
      arg0_m5c3bb88af69d8336.register(
         Commands.literal("summon")
            .requires(arg0_mc61e7e57183e7812 -> arg0_mc61e7e57183e7812.hasPermission(2))
            .then(
               Commands.argument("entity", ResourceArgument.resource(arg1_m5c3bb88af69d8336, Registries.ENTITY_TYPE))
                  .suggests(SuggestionProviders.SUMMONABLE_ENTITIES)
                  .executes(
                     arg0_mbd44ccb939ae3700 -> spawnEntity(
                        arg0_mbd44ccb939ae3700.getSource(),
                        ResourceArgument.getSummonableEntityType(arg0_mbd44ccb939ae3700, "entity"),
                        arg0_mbd44ccb939ae3700.getSource().getPosition(),
                        new CompoundTag(),
                        true
                     )
                  )
                  .then(
                     Commands.argument("pos", Vec3Argument.vec3())
                        .executes(
                           arg0_mc6ebd11d8b73cb2e -> spawnEntity(
                              arg0_mc6ebd11d8b73cb2e.getSource(),
                              ResourceArgument.getSummonableEntityType(arg0_mc6ebd11d8b73cb2e, "entity"),
                              Vec3Argument.getVec3(arg0_mc6ebd11d8b73cb2e, "pos"),
                              new CompoundTag(),
                              true
                           )
                        )
                        .then(
                           Commands.argument("nbt", CompoundTagArgument.compoundTag())
                              .executes(
                                 arg0_mbcafe56a29e352cc -> spawnEntity(
                                    arg0_mbcafe56a29e352cc.getSource(),
                                    ResourceArgument.getSummonableEntityType(arg0_mbcafe56a29e352cc, "entity"),
                                    Vec3Argument.getVec3(arg0_mbcafe56a29e352cc, "pos"),
                                    CompoundTagArgument.getCompoundTag(arg0_mbcafe56a29e352cc, "nbt"),
                                    false
                                 )
                              )
                        )
                  )
            )
      );
   }

   private static int spawnEntity(
      CommandSourceStack arg0_m8befe246e1521f45,
      Holder.Reference<EntityType<?>> arg1_m8befe246e1521f45,
      Vec3 arg2_m8befe246e1521f45,
      CompoundTag arg3_m8befe246e1521f45,
      boolean arg4_m8befe246e1521f45
   ) throws CommandSyntaxException {
      Entity local5_1_m8befe246e1521f45 = createEntity(
         arg0_m8befe246e1521f45, arg1_m8befe246e1521f45, arg2_m8befe246e1521f45, arg3_m8befe246e1521f45, arg4_m8befe246e1521f45
      );
      arg0_m8befe246e1521f45.sendSuccess(() -> Component.translatable("commands.summon.success", local5_1_m8befe246e1521f45.getDisplayName()), true);
      return 1;
   }
}
