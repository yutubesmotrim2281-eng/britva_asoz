package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.raid.Raids;
import net.minecraft.world.phys.Vec3;

public class RaidCommand {
   private static int playSound(CommandSourceStack arg0_m5c56f15e45ee496c, @Nullable Component arg1_m5c56f15e45ee496c) {
      if (arg1_m5c56f15e45ee496c != null && arg1_m5c56f15e45ee496c.getString().equals("local")) {
         ServerLevel local2_1_m5c56f15e45ee496c = arg0_m5c56f15e45ee496c.getLevel();
         Vec3 local3_2_m5c56f15e45ee496c = arg0_m5c56f15e45ee496c.getPosition().add(5.0, 0.0, 0.0);
         local2_1_m5c56f15e45ee496c.playSeededSound(
            null,
            local3_2_m5c56f15e45ee496c.x,
            local3_2_m5c56f15e45ee496c.y,
            local3_2_m5c56f15e45ee496c.z,
            SoundEvents.RAID_HORN,
            SoundSource.NEUTRAL,
            2.0F,
            1.0F,
            local2_1_m5c56f15e45ee496c.random.nextLong()
         );
      }

      return 1;
   }

   private static int glow(CommandSourceStack arg0_m5a4bf124fad29ec0) throws CommandSyntaxException {
      Raid local1_1_m5a4bf124fad29ec0 = getRaid(arg0_m5a4bf124fad29ec0.getPlayerOrException());
      if (local1_1_m5a4bf124fad29ec0 != null) {
         for (Raider local3_3_m5a4bf124fad29ec0 : local1_1_m5a4bf124fad29ec0.getAllRaiders()) {
            local3_3_m5a4bf124fad29ec0.addEffect(new MobEffectInstance(MobEffects.GLOWING, 1000, 1));
         }
      }

      return 1;
   }

   @Nullable
   private static Raid getRaid(ServerPlayer arg0_md852781c807b5cf1) {
      return arg0_md852781c807b5cf1.serverLevel().getRaidAt(arg0_md852781c807b5cf1.blockPosition());
   }

   private static int start(CommandSourceStack arg0_mfd6422e3c51ff7d1, int arg1_mfd6422e3c51ff7d1) throws CommandSyntaxException {
      ServerPlayer local2_1_mfd6422e3c51ff7d1 = arg0_mfd6422e3c51ff7d1.getPlayerOrException();
      BlockPos local3_2_mfd6422e3c51ff7d1 = local2_1_mfd6422e3c51ff7d1.blockPosition();
      if (local2_1_mfd6422e3c51ff7d1.serverLevel().isRaided(local3_2_mfd6422e3c51ff7d1)) {
         arg0_mfd6422e3c51ff7d1.sendFailure(Component.literal("Raid already started close by"));
         return -1;
      }

      Raids local4_4_mfd6422e3c51ff7d1 = local2_1_mfd6422e3c51ff7d1.serverLevel().getRaids();
      Raid local5_5_mfd6422e3c51ff7d1 = local4_4_mfd6422e3c51ff7d1.createOrExtendRaid(local2_1_mfd6422e3c51ff7d1, local2_1_mfd6422e3c51ff7d1.blockPosition());
      if (local5_5_mfd6422e3c51ff7d1 != null) {
         local5_5_mfd6422e3c51ff7d1.setRaidOmenLevel(arg1_mfd6422e3c51ff7d1);
         local4_4_mfd6422e3c51ff7d1.setDirty();
         arg0_mfd6422e3c51ff7d1.sendSuccess(() -> Component.literal("Created a raid in your local village"), false);
      } else {
         arg0_mfd6422e3c51ff7d1.sendFailure(Component.literal("Failed to create a raid in your local village"));
      }

      return 1;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m958b7727ce9d3f92, CommandBuildContext arg1_m958b7727ce9d3f92) {
      arg0_m958b7727ce9d3f92.register(
         Commands.literal("raid")
            .requires(arg0_m6b6bada96f28b423 -> arg0_m6b6bada96f28b423.hasPermission(3))
            .then(
               Commands.literal("start")
                  .then(
                     Commands.argument("omenlvl", IntegerArgumentType.integer(0))
                        .executes(
                           arg0_m7d0bf47ced85a7db -> start(
                              arg0_m7d0bf47ced85a7db.getSource(), IntegerArgumentType.getInteger(arg0_m7d0bf47ced85a7db, "omenlvl")
                           )
                        )
                  )
            )
            .then(Commands.literal("stop").executes(arg0_mbc3d2d969c539f5c -> stop(arg0_mbc3d2d969c539f5c.getSource())))
            .then(Commands.literal("check").executes(arg0_m782ed1e2e34cd529 -> check(arg0_m782ed1e2e34cd529.getSource())))
            .then(
               Commands.literal("sound")
                  .then(
                     Commands.argument("type", ComponentArgument.textComponent(arg1_m958b7727ce9d3f92))
                        .executes(
                           arg0_m61ba5ebdc4788fda -> playSound(
                              arg0_m61ba5ebdc4788fda.getSource(), ComponentArgument.getComponent(arg0_m61ba5ebdc4788fda, "type")
                           )
                        )
                  )
            )
            .then(Commands.literal("spawnleader").executes(arg0_ma0f2f01adc7d69fb -> spawnLeader(arg0_ma0f2f01adc7d69fb.getSource())))
            .then(
               Commands.literal("setomen")
                  .then(
                     Commands.argument("level", IntegerArgumentType.integer(0))
                        .executes(
                           arg0_m48f3c6c0fbf60065 -> setRaidOmenLevel(
                              arg0_m48f3c6c0fbf60065.getSource(), IntegerArgumentType.getInteger(arg0_m48f3c6c0fbf60065, "level")
                           )
                        )
                  )
            )
            .then(Commands.literal("glow").executes(arg0_mcbd83c0ffe3ce3c4 -> glow(arg0_mcbd83c0ffe3ce3c4.getSource())))
      );
   }

   private static int check(CommandSourceStack arg0_m929e51a2c04338bc) throws CommandSyntaxException {
      Raid local1_1_m929e51a2c04338bc = getRaid(arg0_m929e51a2c04338bc.getPlayerOrException());
      if (local1_1_m929e51a2c04338bc != null) {
         StringBuilder local2_2_m929e51a2c04338bc = new StringBuilder();
         local2_2_m929e51a2c04338bc.append("Found a started raid! ");
         arg0_m929e51a2c04338bc.sendSuccess(() -> Component.literal(local2_2_m929e51a2c04338bc.toString()), false);
         StringBuilder local3_3_m929e51a2c04338bc = new StringBuilder();
         local3_3_m929e51a2c04338bc.append("Num groups spawned: ");
         local3_3_m929e51a2c04338bc.append(local1_1_m929e51a2c04338bc.getGroupsSpawned());
         local3_3_m929e51a2c04338bc.append(" Raid omen level: ");
         local3_3_m929e51a2c04338bc.append(local1_1_m929e51a2c04338bc.getRaidOmenLevel());
         local3_3_m929e51a2c04338bc.append(" Num mobs: ");
         local3_3_m929e51a2c04338bc.append(local1_1_m929e51a2c04338bc.getTotalRaidersAlive());
         local3_3_m929e51a2c04338bc.append(" Raid health: ");
         local3_3_m929e51a2c04338bc.append(local1_1_m929e51a2c04338bc.getHealthOfLivingRaiders());
         local3_3_m929e51a2c04338bc.append(" / ");
         local3_3_m929e51a2c04338bc.append(local1_1_m929e51a2c04338bc.getTotalHealth());
         arg0_m929e51a2c04338bc.sendSuccess(() -> Component.literal(local3_3_m929e51a2c04338bc.toString()), false);
         return 1;
      } else {
         arg0_m929e51a2c04338bc.sendFailure(Component.literal("Found no started raids"));
         return 0;
      }
   }

   private static int stop(CommandSourceStack arg0_md2dbfeabe6c2a3a5) throws CommandSyntaxException {
      ServerPlayer local1_1_md2dbfeabe6c2a3a5 = arg0_md2dbfeabe6c2a3a5.getPlayerOrException();
      BlockPos local2_2_md2dbfeabe6c2a3a5 = local1_1_md2dbfeabe6c2a3a5.blockPosition();
      Raid local3_3_md2dbfeabe6c2a3a5 = local1_1_md2dbfeabe6c2a3a5.serverLevel().getRaidAt(local2_2_md2dbfeabe6c2a3a5);
      if (local3_3_md2dbfeabe6c2a3a5 != null) {
         local3_3_md2dbfeabe6c2a3a5.stop();
         arg0_md2dbfeabe6c2a3a5.sendSuccess(() -> Component.literal("Stopped raid"), false);
         return 1;
      } else {
         arg0_md2dbfeabe6c2a3a5.sendFailure(Component.literal("No raid here"));
         return -1;
      }
   }

   private static int setRaidOmenLevel(CommandSourceStack arg0_mf434bc64d745b631, int arg1_mf434bc64d745b631) throws CommandSyntaxException {
      Raid local2_1_mf434bc64d745b631 = getRaid(arg0_mf434bc64d745b631.getPlayerOrException());
      if (local2_1_mf434bc64d745b631 != null) {
         int local3_2_mf434bc64d745b631 = local2_1_mf434bc64d745b631.getMaxRaidOmenLevel();
         if (arg1_mf434bc64d745b631 > local3_2_mf434bc64d745b631) {
            arg0_mf434bc64d745b631.sendFailure(Component.literal("Sorry, the max raid omen level you can set is " + local3_2_mf434bc64d745b631));
         } else {
            int local4_4_mf434bc64d745b631 = local2_1_mf434bc64d745b631.getRaidOmenLevel();
            local2_1_mf434bc64d745b631.setRaidOmenLevel(arg1_mf434bc64d745b631);
            arg0_mf434bc64d745b631.sendSuccess(
               () -> Component.literal("Changed village's raid omen level from " + local4_4_mf434bc64d745b631 + " to " + arg1_mf434bc64d745b631), false
            );
         }
      } else {
         arg0_mf434bc64d745b631.sendFailure(Component.literal("No raid found here"));
      }

      return 1;
   }

   private static int spawnLeader(CommandSourceStack arg0_m39ee0f9625d9840d) {
      arg0_m39ee0f9625d9840d.sendSuccess(() -> Component.literal("Spawned a raid captain"), false);
      Raider local1_1_m39ee0f9625d9840d = EntityType.PILLAGER.create(arg0_m39ee0f9625d9840d.getLevel(), EntitySpawnReason.COMMAND);
      if (local1_1_m39ee0f9625d9840d == null) {
         arg0_m39ee0f9625d9840d.sendFailure(Component.literal("Pillager failed to spawn"));
         return 0;
      } else {
         local1_1_m39ee0f9625d9840d.setPatrolLeader(true);
         local1_1_m39ee0f9625d9840d.setItemSlot(
            EquipmentSlot.HEAD, Raid.getOminousBannerInstance(arg0_m39ee0f9625d9840d.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN))
         );
         local1_1_m39ee0f9625d9840d.setPos(
            arg0_m39ee0f9625d9840d.getPosition().x, arg0_m39ee0f9625d9840d.getPosition().y, arg0_m39ee0f9625d9840d.getPosition().z
         );
         local1_1_m39ee0f9625d9840d.finalizeSpawn(
            arg0_m39ee0f9625d9840d.getLevel(),
            arg0_m39ee0f9625d9840d.getLevel().getCurrentDifficultyAt(BlockPos.containing(arg0_m39ee0f9625d9840d.getPosition())),
            EntitySpawnReason.COMMAND,
            null
         );
         arg0_m39ee0f9625d9840d.getLevel().addFreshEntityWithPassengers(local1_1_m39ee0f9625d9840d);
         return 1;
      }
   }
}
