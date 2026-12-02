package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.Sets;
import com.mojang.datafixers.kinds.OptionalBox.Mu;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import org.apache.commons.lang3.mutable.MutableInt;
import org.apache.commons.lang3.mutable.MutableObject;

public class InteractWithDoor {
   private static final int COOLDOWN_BEFORE_RERUNNING_IN_SAME_NODE = 20;
   private static final double SKIP_CLOSING_DOOR_IF_FURTHER_AWAY_THAN = 3.0;
   private static final double MAX_DISTANCE_TO_HOLD_DOOR_OPEN_FOR_OTHER_MOBS = 2.0;

   private static Optional<Set<GlobalPos>> rememberDoorToClose(
      MemoryAccessor<Mu, Set<GlobalPos>> arg0_m35c2c5927ec2ba8d,
      Optional<Set<GlobalPos>> arg1_m35c2c5927ec2ba8d,
      ServerLevel arg2_m35c2c5927ec2ba8d,
      BlockPos arg3_m35c2c5927ec2ba8d
   ) {
      GlobalPos local4_1_m35c2c5927ec2ba8d = GlobalPos.of(arg2_m35c2c5927ec2ba8d.dimension(), arg3_m35c2c5927ec2ba8d);
      return Optional.of(arg1_m35c2c5927ec2ba8d.<Set<GlobalPos>>map(arg1_m9a2434df587aa967 -> {
         arg1_m9a2434df587aa967.add(local4_1_m35c2c5927ec2ba8d);
         return arg1_m9a2434df587aa967;
      }).orElseGet(() -> {
         Set<GlobalPos> local2_1_m76b7d2ba3259c0a1 = Sets.newHashSet(local4_1_m35c2c5927ec2ba8d);
         arg0_m35c2c5927ec2ba8d.set(local2_1_m76b7d2ba3259c0a1);
         return local2_1_m76b7d2ba3259c0a1;
      }));
   }

   private static boolean areOtherMobsComingThroughDoor(
      LivingEntity arg0_m3cf3f55da64f7dec, BlockPos arg1_m3cf3f55da64f7dec, Optional<List<LivingEntity>> arg2_m3cf3f55da64f7dec
   ) {
      return arg2_m3cf3f55da64f7dec.isEmpty()
         ? false
         : arg2_m3cf3f55da64f7dec.get()
            .stream()
            .filter(arg1_me1801403bb7643d8 -> arg1_me1801403bb7643d8.getType() == arg0_m3cf3f55da64f7dec.getType())
            .filter(arg1_m6f023a8006fbdcf9 -> arg1_m3cf3f55da64f7dec.closerToCenterThan(arg1_m6f023a8006fbdcf9.position(), 2.0))
            .anyMatch(arg1_me29d4f3548357ad1 -> isMobComingThroughDoor(arg1_me29d4f3548357ad1.getBrain(), arg1_m3cf3f55da64f7dec));
   }

   public static BehaviorControl<LivingEntity> create() {
      MutableObject<Node> local0_0_m1029326756077bfa = new MutableObject<>(null);
      MutableInt local1_1_m1029326756077bfa = new MutableInt(0);
      return BehaviorBuilder.create(
         arg2_m4ff9accaf6d3d4e6 -> arg2_m4ff9accaf6d3d4e6.group(
               arg2_m4ff9accaf6d3d4e6.present(MemoryModuleType.PATH),
               arg2_m4ff9accaf6d3d4e6.registered(MemoryModuleType.DOORS_TO_CLOSE),
               arg2_m4ff9accaf6d3d4e6.registered(MemoryModuleType.NEAREST_LIVING_ENTITIES)
            )
            .apply(
               arg2_m4ff9accaf6d3d4e6,
               (arg3_m6a60128649f84369, arg4_m6a60128649f84369, arg5_m6a60128649f84369) -> (arg6_mee8cc9ff034b00f6, arg7_mee8cc9ff034b00f6, arg8_mee8cc9ff034b00f6) -> {
                  Path local10_1_mee8cc9ff034b00f6 = arg2_m4ff9accaf6d3d4e6.get(arg3_m6a60128649f84369);
                  Optional<Set<GlobalPos>> local11_2_mee8cc9ff034b00f6 = arg2_m4ff9accaf6d3d4e6.tryGet(arg4_m6a60128649f84369);
                  if (!local10_1_mee8cc9ff034b00f6.notStarted() && !local10_1_mee8cc9ff034b00f6.isDone()) {
                     if (Objects.equals(local0_0_m1029326756077bfa.getValue(), local10_1_mee8cc9ff034b00f6.getNextNode())) {
                        local1_1_m1029326756077bfa.setValue(20);
                     } else if (local1_1_m1029326756077bfa.decrementAndGet() > 0) {
                        return false;
                     }

                     local0_0_m1029326756077bfa.setValue(local10_1_mee8cc9ff034b00f6.getNextNode());
                     Node local12_5_mee8cc9ff034b00f6 = local10_1_mee8cc9ff034b00f6.getPreviousNode();
                     Node local13_6_mee8cc9ff034b00f6 = local10_1_mee8cc9ff034b00f6.getNextNode();
                     BlockPos local14_7_mee8cc9ff034b00f6 = local12_5_mee8cc9ff034b00f6.asBlockPos();
                     BlockState local15_8_mee8cc9ff034b00f6 = arg6_mee8cc9ff034b00f6.getBlockState(local14_7_mee8cc9ff034b00f6);
                     if (local15_8_mee8cc9ff034b00f6.is(
                        BlockTags.MOB_INTERACTABLE_DOORS, arg0_mc7af24543467ae51 -> arg0_mc7af24543467ae51.getBlock() instanceof DoorBlock
                     )) {
                        DoorBlock local16_9_mee8cc9ff034b00f6 = (DoorBlock)local15_8_mee8cc9ff034b00f6.getBlock();
                        if (!local16_9_mee8cc9ff034b00f6.isOpen(local15_8_mee8cc9ff034b00f6)) {
                           local16_9_mee8cc9ff034b00f6.setOpen(
                              arg7_mee8cc9ff034b00f6, arg6_mee8cc9ff034b00f6, local15_8_mee8cc9ff034b00f6, local14_7_mee8cc9ff034b00f6, true
                           );
                        }

                        local11_2_mee8cc9ff034b00f6 = rememberDoorToClose(
                           arg4_m6a60128649f84369, local11_2_mee8cc9ff034b00f6, arg6_mee8cc9ff034b00f6, local14_7_mee8cc9ff034b00f6
                        );
                     }

                     BlockPos local16_12_mee8cc9ff034b00f6 = local13_6_mee8cc9ff034b00f6.asBlockPos();
                     BlockState local17_13_mee8cc9ff034b00f6 = arg6_mee8cc9ff034b00f6.getBlockState(local16_12_mee8cc9ff034b00f6);
                     if (local17_13_mee8cc9ff034b00f6.is(
                        BlockTags.MOB_INTERACTABLE_DOORS, arg0_me563d86b57ff14f6 -> arg0_me563d86b57ff14f6.getBlock() instanceof DoorBlock
                     )) {
                        DoorBlock local18_14_mee8cc9ff034b00f6 = (DoorBlock)local17_13_mee8cc9ff034b00f6.getBlock();
                        if (!local18_14_mee8cc9ff034b00f6.isOpen(local17_13_mee8cc9ff034b00f6)) {
                           local18_14_mee8cc9ff034b00f6.setOpen(
                              arg7_mee8cc9ff034b00f6, arg6_mee8cc9ff034b00f6, local17_13_mee8cc9ff034b00f6, local16_12_mee8cc9ff034b00f6, true
                           );
                           local11_2_mee8cc9ff034b00f6 = rememberDoorToClose(
                              arg4_m6a60128649f84369, local11_2_mee8cc9ff034b00f6, arg6_mee8cc9ff034b00f6, local16_12_mee8cc9ff034b00f6
                           );
                        }
                     }

                     local11_2_mee8cc9ff034b00f6.ifPresent(
                        arg6_m7dd2543a79cb4128 -> closeDoorsThatIHaveOpenedOrPassedThrough(
                           arg6_mee8cc9ff034b00f6,
                           arg7_mee8cc9ff034b00f6,
                           local12_5_mee8cc9ff034b00f6,
                           local13_6_mee8cc9ff034b00f6,
                           (Set<GlobalPos>)arg6_m7dd2543a79cb4128,
                           arg2_m4ff9accaf6d3d4e6.tryGet(arg5_m6a60128649f84369)
                        )
                     );
                     return true;
                  } else {
                     return false;
                  }
               }
            )
      );
   }

   private static boolean isDoorTooFarAway(ServerLevel arg0_m60807c876e054cf6, LivingEntity arg1_m60807c876e054cf6, GlobalPos arg2_m60807c876e054cf6) {
      return arg2_m60807c876e054cf6.dimension() != arg0_m60807c876e054cf6.dimension()
         || !arg2_m60807c876e054cf6.pos().closerToCenterThan(arg1_m60807c876e054cf6.position(), 3.0);
   }

   public static void closeDoorsThatIHaveOpenedOrPassedThrough(
      ServerLevel arg0_m39645336ae038426,
      LivingEntity arg1_m39645336ae038426,
      @Nullable Node arg2_m39645336ae038426,
      @Nullable Node arg3_m39645336ae038426,
      Set<GlobalPos> arg4_m39645336ae038426,
      Optional<List<LivingEntity>> arg5_m39645336ae038426
   ) {
      Iterator<GlobalPos> local6_1_m39645336ae038426 = arg4_m39645336ae038426.iterator();

      while (local6_1_m39645336ae038426.hasNext()) {
         GlobalPos local7_2_m39645336ae038426 = local6_1_m39645336ae038426.next();
         BlockPos local8_3_m39645336ae038426 = local7_2_m39645336ae038426.pos();
         if ((arg2_m39645336ae038426 == null || !arg2_m39645336ae038426.asBlockPos().equals(local8_3_m39645336ae038426))
            && (arg3_m39645336ae038426 == null || !arg3_m39645336ae038426.asBlockPos().equals(local8_3_m39645336ae038426))) {
            if (isDoorTooFarAway(arg0_m39645336ae038426, arg1_m39645336ae038426, local7_2_m39645336ae038426)) {
               local6_1_m39645336ae038426.remove();
            } else {
               BlockState local9_7_m39645336ae038426 = arg0_m39645336ae038426.getBlockState(local8_3_m39645336ae038426);
               if (!local9_7_m39645336ae038426.is(
                  BlockTags.MOB_INTERACTABLE_DOORS, arg0_mf59942afccbb9e0b -> arg0_mf59942afccbb9e0b.getBlock() instanceof DoorBlock
               )) {
                  local6_1_m39645336ae038426.remove();
               } else {
                  DoorBlock local10_9_m39645336ae038426 = (DoorBlock)local9_7_m39645336ae038426.getBlock();
                  if (!local10_9_m39645336ae038426.isOpen(local9_7_m39645336ae038426)) {
                     local6_1_m39645336ae038426.remove();
                  } else if (areOtherMobsComingThroughDoor(arg1_m39645336ae038426, local8_3_m39645336ae038426, arg5_m39645336ae038426)) {
                     local6_1_m39645336ae038426.remove();
                  } else {
                     local10_9_m39645336ae038426.setOpen(
                        arg1_m39645336ae038426, arg0_m39645336ae038426, local9_7_m39645336ae038426, local8_3_m39645336ae038426, false
                     );
                     local6_1_m39645336ae038426.remove();
                  }
               }
            }
         }
      }
   }

   private static boolean isMobComingThroughDoor(Brain<?> arg0_m0f902a2275924cfb, BlockPos arg1_m0f902a2275924cfb) {
      if (!arg0_m0f902a2275924cfb.hasMemoryValue(MemoryModuleType.PATH)) {
         return false;
      }

      Path local2_2_m0f902a2275924cfb = arg0_m0f902a2275924cfb.getMemory(MemoryModuleType.PATH).get();
      if (local2_2_m0f902a2275924cfb.isDone()) {
         return false;
      }

      Node local3_4_m0f902a2275924cfb = local2_2_m0f902a2275924cfb.getPreviousNode();
      if (local3_4_m0f902a2275924cfb == null) {
         return false;
      }

      Node local4_6_m0f902a2275924cfb = local2_2_m0f902a2275924cfb.getNextNode();
      return arg1_m0f902a2275924cfb.equals(local3_4_m0f902a2275924cfb.asBlockPos()) || arg1_m0f902a2275924cfb.equals(local4_6_m0f902a2275924cfb.asBlockPos());
   }
}
