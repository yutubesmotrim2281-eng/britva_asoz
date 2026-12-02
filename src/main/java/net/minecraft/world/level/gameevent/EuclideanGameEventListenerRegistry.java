package net.minecraft.world.level.gameevent;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public class EuclideanGameEventListenerRegistry implements GameEventListenerRegistry {
   private final List<GameEventListener> listeners = Lists.newArrayList();
   private final Set<GameEventListener> listenersToRemove = Sets.newHashSet();
   private final List<GameEventListener> listenersToAdd = Lists.newArrayList();
   private boolean processing;
   private final ServerLevel level;
   private final int sectionY;
   private final EuclideanGameEventListenerRegistry.OnEmptyAction onEmptyAction;

   private static Optional<Vec3> getPostableListenerPosition(
      ServerLevel arg0_mcb9ed8d72d56d98d, Vec3 arg1_mcb9ed8d72d56d98d, GameEventListener arg2_mcb9ed8d72d56d98d
   ) {
      Optional<Vec3> local3_1_mcb9ed8d72d56d98d = arg2_mcb9ed8d72d56d98d.getListenerSource().getPosition(arg0_mcb9ed8d72d56d98d);
      if (local3_1_mcb9ed8d72d56d98d.isEmpty()) {
         return Optional.empty();
      }

      double local4_3_mcb9ed8d72d56d98d = BlockPos.containing(local3_1_mcb9ed8d72d56d98d.get()).distSqr(BlockPos.containing(arg1_mcb9ed8d72d56d98d));
      int local6_4_mcb9ed8d72d56d98d = arg2_mcb9ed8d72d56d98d.getListenerRadius() * arg2_mcb9ed8d72d56d98d.getListenerRadius();
      return local4_3_mcb9ed8d72d56d98d > local6_4_mcb9ed8d72d56d98d ? Optional.empty() : local3_1_mcb9ed8d72d56d98d;
   }

   @Override
   public void register(GameEventListener arg0_m89d3d5ab9bffb39e) {
      if (this.processing) {
         this.listenersToAdd.add(arg0_m89d3d5ab9bffb39e);
      } else {
         this.listeners.add(arg0_m89d3d5ab9bffb39e);
      }

      DebugPackets.sendGameEventListenerInfo(this.level, arg0_m89d3d5ab9bffb39e);
   }

   @Override
   public boolean isEmpty() {
      return this.listeners.isEmpty();
   }

   @Override
   public void unregister(GameEventListener arg0_m66fb7f1a8c7f8be1) {
      if (this.processing) {
         this.listenersToRemove.add(arg0_m66fb7f1a8c7f8be1);
      } else {
         this.listeners.remove(arg0_m66fb7f1a8c7f8be1);
      }

      if (this.listeners.isEmpty()) {
         this.onEmptyAction.apply(this.sectionY);
      }
   }

   @Override
   public boolean visitInRangeListeners(
      Holder<GameEvent> arg0_md30f20472ae75f30,
      Vec3 arg1_md30f20472ae75f30,
      GameEvent.Context arg2_md30f20472ae75f30,
      GameEventListenerRegistry.ListenerVisitor arg3_md30f20472ae75f30
   ) {
      this.processing = true;
      boolean local5_1_md30f20472ae75f30 = false;

      try {
         Iterator<GameEventListener> local6_2_md30f20472ae75f30 = this.listeners.iterator();

         while (local6_2_md30f20472ae75f30.hasNext()) {
            GameEventListener local7_3_md30f20472ae75f30 = local6_2_md30f20472ae75f30.next();
            if (this.listenersToRemove.remove(local7_3_md30f20472ae75f30)) {
               local6_2_md30f20472ae75f30.remove();
            } else {
               Optional<Vec3> local8_5_md30f20472ae75f30 = getPostableListenerPosition(this.level, arg1_md30f20472ae75f30, local7_3_md30f20472ae75f30);
               if (local8_5_md30f20472ae75f30.isPresent()) {
                  arg3_md30f20472ae75f30.visit(local7_3_md30f20472ae75f30, local8_5_md30f20472ae75f30.get());
                  local5_1_md30f20472ae75f30 = true;
               }
            }
         }
      } finally {
         this.processing = false;
      }

      if (!this.listenersToAdd.isEmpty()) {
         this.listeners.addAll(this.listenersToAdd);
         this.listenersToAdd.clear();
      }

      if (!this.listenersToRemove.isEmpty()) {
         this.listeners.removeAll(this.listenersToRemove);
         this.listenersToRemove.clear();
      }

      return local5_1_md30f20472ae75f30;
   }

   public EuclideanGameEventListenerRegistry(
      ServerLevel arg0_m06d206f278599cb1, int arg1_m06d206f278599cb1, EuclideanGameEventListenerRegistry.OnEmptyAction arg2_m06d206f278599cb1
   ) {
      this.level = arg0_m06d206f278599cb1;
      this.sectionY = arg1_m06d206f278599cb1;
      this.onEmptyAction = arg2_m06d206f278599cb1;
   }

   @FunctionalInterface
   public interface OnEmptyAction {
      void apply(int var1);
   }
}
