package net.minecraft.server.commands;

import com.google.common.base.Joiner;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.ColumnPosArgument;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public class ForceLoadCommand {
   private static final int MAX_CHUNK_LIMIT = 256;
   private static final Dynamic2CommandExceptionType ERROR_TOO_MANY_CHUNKS = new Dynamic2CommandExceptionType(
      (arg0_me9a4005c4fdbfc78, arg1_me9a4005c4fdbfc78) -> Component.translatableEscape(
         "commands.forceload.toobig", arg0_me9a4005c4fdbfc78, arg1_me9a4005c4fdbfc78
      )
   );
   private static final Dynamic2CommandExceptionType ERROR_NOT_TICKING = new Dynamic2CommandExceptionType(
      (arg0_md4d552249b18d906, arg1_md4d552249b18d906) -> Component.translatableEscape(
         "commands.forceload.query.failure", arg0_md4d552249b18d906, arg1_md4d552249b18d906
      )
   );
   private static final SimpleCommandExceptionType ERROR_ALL_ADDED = new SimpleCommandExceptionType(Component.translatable("commands.forceload.added.failure"));
   private static final SimpleCommandExceptionType ERROR_NONE_REMOVED = new SimpleCommandExceptionType(
      Component.translatable("commands.forceload.removed.failure")
   );

   private static int queryForceLoad(CommandSourceStack arg0_m28f21a85bb4efcbf, ColumnPos arg1_m28f21a85bb4efcbf) throws CommandSyntaxException {
      ChunkPos local2_1_m28f21a85bb4efcbf = arg1_m28f21a85bb4efcbf.toChunkPos();
      ServerLevel local3_2_m28f21a85bb4efcbf = arg0_m28f21a85bb4efcbf.getLevel();
      ResourceKey<Level> local4_3_m28f21a85bb4efcbf = local3_2_m28f21a85bb4efcbf.dimension();
      boolean local5_4_m28f21a85bb4efcbf = local3_2_m28f21a85bb4efcbf.getForcedChunks().contains(local2_1_m28f21a85bb4efcbf.toLong());
      if (local5_4_m28f21a85bb4efcbf) {
         arg0_m28f21a85bb4efcbf.sendSuccess(
            () -> Component.translatable(
               "commands.forceload.query.success",
               Component.translationArg(local2_1_m28f21a85bb4efcbf),
               Component.translationArg(local4_3_m28f21a85bb4efcbf.location())
            ),
            false
         );
         return 1;
      } else {
         throw ERROR_NOT_TICKING.create(local2_1_m28f21a85bb4efcbf, local4_3_m28f21a85bb4efcbf.location());
      }
   }

   private static int changeForceLoad(
      CommandSourceStack arg0_mce023caafd85e24c, ColumnPos arg1_mce023caafd85e24c, ColumnPos arg2_mce023caafd85e24c, boolean arg3_mce023caafd85e24c
   ) throws CommandSyntaxException {
      int local4_1_mce023caafd85e24c = Math.min(arg1_mce023caafd85e24c.x(), arg2_mce023caafd85e24c.x());
      int local5_2_mce023caafd85e24c = Math.min(arg1_mce023caafd85e24c.z(), arg2_mce023caafd85e24c.z());
      int local6_3_mce023caafd85e24c = Math.max(arg1_mce023caafd85e24c.x(), arg2_mce023caafd85e24c.x());
      int local7_4_mce023caafd85e24c = Math.max(arg1_mce023caafd85e24c.z(), arg2_mce023caafd85e24c.z());
      if (local4_1_mce023caafd85e24c >= -30000000
         && local5_2_mce023caafd85e24c >= -30000000
         && local6_3_mce023caafd85e24c < 30000000
         && local7_4_mce023caafd85e24c < 30000000) {
         int local8_5_mce023caafd85e24c = SectionPos.blockToSectionCoord(local4_1_mce023caafd85e24c);
         int local9_6_mce023caafd85e24c = SectionPos.blockToSectionCoord(local5_2_mce023caafd85e24c);
         int local10_7_mce023caafd85e24c = SectionPos.blockToSectionCoord(local6_3_mce023caafd85e24c);
         int local11_8_mce023caafd85e24c = SectionPos.blockToSectionCoord(local7_4_mce023caafd85e24c);
         long local12_9_mce023caafd85e24c = (local10_7_mce023caafd85e24c - local8_5_mce023caafd85e24c + 1L)
            * (local11_8_mce023caafd85e24c - local9_6_mce023caafd85e24c + 1L);
         if (local12_9_mce023caafd85e24c > 256L) {
            throw ERROR_TOO_MANY_CHUNKS.create(256, local12_9_mce023caafd85e24c);
         }

         ServerLevel local14_11_mce023caafd85e24c = arg0_mce023caafd85e24c.getLevel();
         ResourceKey<Level> local15_12_mce023caafd85e24c = local14_11_mce023caafd85e24c.dimension();
         ChunkPos local16_13_mce023caafd85e24c = null;
         int local17_14_mce023caafd85e24c = 0;

         for (int local18_15_mce023caafd85e24c = local8_5_mce023caafd85e24c;
            local18_15_mce023caafd85e24c <= local10_7_mce023caafd85e24c;
            local18_15_mce023caafd85e24c++
         ) {
            for (int local19_16_mce023caafd85e24c = local9_6_mce023caafd85e24c;
               local19_16_mce023caafd85e24c <= local11_8_mce023caafd85e24c;
               local19_16_mce023caafd85e24c++
            ) {
               boolean local20_17_mce023caafd85e24c = local14_11_mce023caafd85e24c.setChunkForced(
                  local18_15_mce023caafd85e24c, local19_16_mce023caafd85e24c, arg3_mce023caafd85e24c
               );
               if (local20_17_mce023caafd85e24c) {
                  local17_14_mce023caafd85e24c++;
                  if (local16_13_mce023caafd85e24c == null) {
                     local16_13_mce023caafd85e24c = new ChunkPos(local18_15_mce023caafd85e24c, local19_16_mce023caafd85e24c);
                  }
               }
            }
         }

         ChunkPos local18_21_mce023caafd85e24c = local16_13_mce023caafd85e24c;
         int local19_22_mce023caafd85e24c = local17_14_mce023caafd85e24c;
         if (local19_22_mce023caafd85e24c == 0) {
            throw (arg3_mce023caafd85e24c ? ERROR_ALL_ADDED : ERROR_NONE_REMOVED).create();
         }

         if (local19_22_mce023caafd85e24c == 1) {
            arg0_mce023caafd85e24c.sendSuccess(
               () -> Component.translatable(
                  "commands.forceload." + (arg3_mce023caafd85e24c ? "added" : "removed") + ".single",
                  Component.translationArg(local18_21_mce023caafd85e24c),
                  Component.translationArg(local15_12_mce023caafd85e24c.location())
               ),
               true
            );
         } else {
            ChunkPos local20_27_mce023caafd85e24c = new ChunkPos(local8_5_mce023caafd85e24c, local9_6_mce023caafd85e24c);
            ChunkPos local21_28_mce023caafd85e24c = new ChunkPos(local10_7_mce023caafd85e24c, local11_8_mce023caafd85e24c);
            arg0_mce023caafd85e24c.sendSuccess(
               () -> Component.translatable(
                  "commands.forceload." + (arg3_mce023caafd85e24c ? "added" : "removed") + ".multiple",
                  local19_22_mce023caafd85e24c,
                  Component.translationArg(local15_12_mce023caafd85e24c.location()),
                  Component.translationArg(local20_27_mce023caafd85e24c),
                  Component.translationArg(local21_28_mce023caafd85e24c)
               ),
               true
            );
         }

         return local19_22_mce023caafd85e24c;
      } else {
         throw BlockPosArgument.ERROR_OUT_OF_WORLD.create();
      }
   }

   private static int listForceLoad(CommandSourceStack arg0_md68950b95f3dd94e) {
      ServerLevel local1_1_md68950b95f3dd94e = arg0_md68950b95f3dd94e.getLevel();
      ResourceKey<Level> local2_2_md68950b95f3dd94e = local1_1_md68950b95f3dd94e.dimension();
      LongSet local3_3_md68950b95f3dd94e = local1_1_md68950b95f3dd94e.getForcedChunks();
      int local4_4_md68950b95f3dd94e = local3_3_md68950b95f3dd94e.size();
      if (local4_4_md68950b95f3dd94e > 0) {
         String local5_5_md68950b95f3dd94e = Joiner.on(", ")
            .join(local3_3_md68950b95f3dd94e.stream().sorted().map(ChunkPos::new).map(ChunkPos::toString).iterator());
         if (local4_4_md68950b95f3dd94e == 1) {
            arg0_md68950b95f3dd94e.sendSuccess(
               () -> Component.translatable(
                  "commands.forceload.list.single", Component.translationArg(local2_2_md68950b95f3dd94e.location()), local5_5_md68950b95f3dd94e
               ),
               false
            );
         } else {
            arg0_md68950b95f3dd94e.sendSuccess(
               () -> Component.translatable(
                  "commands.forceload.list.multiple",
                  local4_4_md68950b95f3dd94e,
                  Component.translationArg(local2_2_md68950b95f3dd94e.location()),
                  local5_5_md68950b95f3dd94e
               ),
               false
            );
         }
      } else {
         arg0_md68950b95f3dd94e.sendFailure(
            Component.translatable("commands.forceload.added.none", Component.translationArg(local2_2_md68950b95f3dd94e.location()))
         );
      }

      return local4_4_md68950b95f3dd94e;
   }

   private static int removeAll(CommandSourceStack arg0_ma264bd53b4b8ff70) {
      ServerLevel local1_1_ma264bd53b4b8ff70 = arg0_ma264bd53b4b8ff70.getLevel();
      ResourceKey<Level> local2_2_ma264bd53b4b8ff70 = local1_1_ma264bd53b4b8ff70.dimension();
      LongSet local3_3_ma264bd53b4b8ff70 = local1_1_ma264bd53b4b8ff70.getForcedChunks();
      local3_3_ma264bd53b4b8ff70.forEach(
         arg1_m40e9fee5f75648aa -> local1_1_ma264bd53b4b8ff70.setChunkForced(
            ChunkPos.getX(arg1_m40e9fee5f75648aa), ChunkPos.getZ(arg1_m40e9fee5f75648aa), false
         )
      );
      arg0_ma264bd53b4b8ff70.sendSuccess(
         () -> Component.translatable("commands.forceload.removed.all", Component.translationArg(local2_2_ma264bd53b4b8ff70.location())), true
      );
      return 0;
   }

   public static void register(CommandDispatcher<CommandSourceStack> arg0_m76c01375b9622daf) {
      arg0_m76c01375b9622daf.register(
         Commands.literal("forceload")
            .requires(arg0_m2939364c6506296f -> arg0_m2939364c6506296f.hasPermission(2))
            .then(
               Commands.literal("add")
                  .then(
                     Commands.argument("from", ColumnPosArgument.columnPos())
                        .executes(
                           arg0_m428d879a406a9bea -> changeForceLoad(
                              arg0_m428d879a406a9bea.getSource(),
                              ColumnPosArgument.getColumnPos(arg0_m428d879a406a9bea, "from"),
                              ColumnPosArgument.getColumnPos(arg0_m428d879a406a9bea, "from"),
                              true
                           )
                        )
                        .then(
                           Commands.argument("to", ColumnPosArgument.columnPos())
                              .executes(
                                 arg0_mb5ad285ee2e5d69c -> changeForceLoad(
                                    arg0_mb5ad285ee2e5d69c.getSource(),
                                    ColumnPosArgument.getColumnPos(arg0_mb5ad285ee2e5d69c, "from"),
                                    ColumnPosArgument.getColumnPos(arg0_mb5ad285ee2e5d69c, "to"),
                                    true
                                 )
                              )
                        )
                  )
            )
            .then(
               Commands.literal("remove")
                  .then(
                     Commands.argument("from", ColumnPosArgument.columnPos())
                        .executes(
                           arg0_md25d899c5565e107 -> changeForceLoad(
                              arg0_md25d899c5565e107.getSource(),
                              ColumnPosArgument.getColumnPos(arg0_md25d899c5565e107, "from"),
                              ColumnPosArgument.getColumnPos(arg0_md25d899c5565e107, "from"),
                              false
                           )
                        )
                        .then(
                           Commands.argument("to", ColumnPosArgument.columnPos())
                              .executes(
                                 arg0_m8397b6f35f63eb46 -> changeForceLoad(
                                    arg0_m8397b6f35f63eb46.getSource(),
                                    ColumnPosArgument.getColumnPos(arg0_m8397b6f35f63eb46, "from"),
                                    ColumnPosArgument.getColumnPos(arg0_m8397b6f35f63eb46, "to"),
                                    false
                                 )
                              )
                        )
                  )
                  .then(Commands.literal("all").executes(arg0_mdfe75491b1e31ebe -> removeAll(arg0_mdfe75491b1e31ebe.getSource())))
            )
            .then(
               Commands.literal("query")
                  .executes(arg0_m4eb24259f2099023 -> listForceLoad(arg0_m4eb24259f2099023.getSource()))
                  .then(
                     Commands.argument("pos", ColumnPosArgument.columnPos())
                        .executes(
                           arg0_m7d27d0f91c5ac754 -> queryForceLoad(
                              arg0_m7d27d0f91c5ac754.getSource(), ColumnPosArgument.getColumnPos(arg0_m7d27d0f91c5ac754, "pos")
                           )
                        )
                  )
            )
      );
   }
}
