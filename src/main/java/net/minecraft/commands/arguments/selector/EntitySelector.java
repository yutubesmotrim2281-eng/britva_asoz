package net.minecraft.commands.arguments.selector;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EntitySelector {
   public static final int INFINITE = Integer.MAX_VALUE;
   public static final BiConsumer<Vec3, List<? extends Entity>> ORDER_ARBITRARY = (arg0_mabba3d8ed136a845, arg1_mabba3d8ed136a845) -> {};
   private static final EntityTypeTest<Entity, ?> ANY_TYPE = new EntityTypeTest<Entity, Entity>() {
      public Entity tryCast(Entity var1) {
         return var1;
      }

      @Override
      public Class<? extends Entity> getBaseClass() {
         return Entity.class;
      }
   };
   private final int maxResults;
   private final boolean includesEntities;
   private final boolean worldLimited;
   private final List<Predicate<Entity>> contextFreePredicates;
   private final MinMaxBounds.Doubles range;
   private final Function<Vec3, Vec3> position;
   @Nullable
   private final AABB aabb;
   private final BiConsumer<Vec3, List<? extends Entity>> order;
   private final boolean currentEntity;
   @Nullable
   private final String playerName;
   @Nullable
   private final UUID entityUUID;
   private final EntityTypeTest<Entity, ?> type;
   private final boolean usesSelector;

   public boolean isWorldLimited() {
      return this.worldLimited;
   }

   public List<? extends Entity> findEntities(CommandSourceStack arg0_m148e7da391df505a) throws CommandSyntaxException {
      this.checkPermissions(arg0_m148e7da391df505a);
      if (!this.includesEntities) {
         return this.findPlayers(arg0_m148e7da391df505a);
      }

      if (this.playerName != null) {
         ServerPlayer local2_2_m148e7da391df505a = arg0_m148e7da391df505a.getServer().getPlayerList().getPlayerByName(this.playerName);
         return local2_2_m148e7da391df505a == null ? List.of() : List.of(local2_2_m148e7da391df505a);
      }

      if (this.entityUUID != null) {
         for (ServerLevel local3_7_m148e7da391df505a : arg0_m148e7da391df505a.getServer().getAllLevels()) {
            Entity local4_8_m148e7da391df505a = local3_7_m148e7da391df505a.getEntity(this.entityUUID);
            if (local4_8_m148e7da391df505a != null) {
               if (local4_8_m148e7da391df505a.getType().isEnabled(arg0_m148e7da391df505a.enabledFeatures())) {
                  return List.of(local4_8_m148e7da391df505a);
               }
               break;
            }
         }

         return List.of();
      } else {
         Vec3 local2_12_m148e7da391df505a = this.position.apply(arg0_m148e7da391df505a.getPosition());
         AABB local3_13_m148e7da391df505a = this.getAbsoluteAabb(local2_12_m148e7da391df505a);
         if (this.currentEntity) {
            Predicate<Entity> local4_14_m148e7da391df505a = this.getPredicate(local2_12_m148e7da391df505a, local3_13_m148e7da391df505a, null);
            return arg0_m148e7da391df505a.getEntity() != null && local4_14_m148e7da391df505a.test(arg0_m148e7da391df505a.getEntity())
               ? List.of(arg0_m148e7da391df505a.getEntity())
               : List.of();
         }

         Predicate<Entity> local4_18_m148e7da391df505a = this.getPredicate(
            local2_12_m148e7da391df505a, local3_13_m148e7da391df505a, arg0_m148e7da391df505a.enabledFeatures()
         );
         List<Entity> local5_19_m148e7da391df505a = new ObjectArrayList<>();
         if (this.isWorldLimited()) {
            this.addEntities(local5_19_m148e7da391df505a, arg0_m148e7da391df505a.getLevel(), local3_13_m148e7da391df505a, local4_18_m148e7da391df505a);
         } else {
            for (ServerLevel local7_22_m148e7da391df505a : arg0_m148e7da391df505a.getServer().getAllLevels()) {
               this.addEntities(local5_19_m148e7da391df505a, local7_22_m148e7da391df505a, local3_13_m148e7da391df505a, local4_18_m148e7da391df505a);
            }
         }

         return this.sortAndLimit(local2_12_m148e7da391df505a, local5_19_m148e7da391df505a);
      }
   }

   public EntitySelector(
      int arg0_md0c995cdbccf78f8,
      boolean arg1_md0c995cdbccf78f8,
      boolean arg2_md0c995cdbccf78f8,
      List<Predicate<Entity>> arg3_md0c995cdbccf78f8,
      MinMaxBounds.Doubles arg4_md0c995cdbccf78f8,
      Function<Vec3, Vec3> arg5_md0c995cdbccf78f8,
      @Nullable AABB arg6_md0c995cdbccf78f8,
      BiConsumer<Vec3, List<? extends Entity>> arg7_md0c995cdbccf78f8,
      boolean arg8_md0c995cdbccf78f8,
      @Nullable String arg9_md0c995cdbccf78f8,
      @Nullable UUID arg10_md0c995cdbccf78f8,
      @Nullable EntityType<?> arg11_md0c995cdbccf78f8,
      boolean arg12_md0c995cdbccf78f8
   ) {
      this.maxResults = arg0_md0c995cdbccf78f8;
      this.includesEntities = arg1_md0c995cdbccf78f8;
      this.worldLimited = arg2_md0c995cdbccf78f8;
      this.contextFreePredicates = arg3_md0c995cdbccf78f8;
      this.range = arg4_md0c995cdbccf78f8;
      this.position = arg5_md0c995cdbccf78f8;
      this.aabb = arg6_md0c995cdbccf78f8;
      this.order = arg7_md0c995cdbccf78f8;
      this.currentEntity = arg8_md0c995cdbccf78f8;
      this.playerName = arg9_md0c995cdbccf78f8;
      this.entityUUID = arg10_md0c995cdbccf78f8;
      this.type = arg11_md0c995cdbccf78f8 == null ? ANY_TYPE : arg11_md0c995cdbccf78f8;
      this.usesSelector = arg12_md0c995cdbccf78f8;
   }

   public List<ServerPlayer> findPlayers(CommandSourceStack arg0_m21bf27cfd6591112) throws CommandSyntaxException {
      this.checkPermissions(arg0_m21bf27cfd6591112);
      if (this.playerName != null) {
         ServerPlayer local2_1_m21bf27cfd6591112 = arg0_m21bf27cfd6591112.getServer().getPlayerList().getPlayerByName(this.playerName);
         return local2_1_m21bf27cfd6591112 == null ? List.of() : List.of(local2_1_m21bf27cfd6591112);
      }

      if (this.entityUUID != null) {
         ServerPlayer local2_5_m21bf27cfd6591112 = arg0_m21bf27cfd6591112.getServer().getPlayerList().getPlayer(this.entityUUID);
         return local2_5_m21bf27cfd6591112 == null ? List.of() : List.of(local2_5_m21bf27cfd6591112);
      }

      Vec3 local2_9_m21bf27cfd6591112 = this.position.apply(arg0_m21bf27cfd6591112.getPosition());
      AABB local3_10_m21bf27cfd6591112 = this.getAbsoluteAabb(local2_9_m21bf27cfd6591112);
      Predicate<Entity> local4_11_m21bf27cfd6591112 = this.getPredicate(local2_9_m21bf27cfd6591112, local3_10_m21bf27cfd6591112, null);
      if (this.currentEntity) {
         return arg0_m21bf27cfd6591112.getEntity() instanceof ServerPlayer local5_12_m21bf27cfd6591112
               && local4_11_m21bf27cfd6591112.test(local5_12_m21bf27cfd6591112)
            ? List.of(local5_12_m21bf27cfd6591112)
            : List.of();
      }

      int local5_15_m21bf27cfd6591112 = this.getResultLimit();
      List<ServerPlayer> local6_16_m21bf27cfd6591112;
      if (this.isWorldLimited()) {
         local6_16_m21bf27cfd6591112 = arg0_m21bf27cfd6591112.getLevel().getPlayers(local4_11_m21bf27cfd6591112, local5_15_m21bf27cfd6591112);
      } else {
         local6_16_m21bf27cfd6591112 = new ObjectArrayList<>();

         for (ServerPlayer local8_20_m21bf27cfd6591112 : arg0_m21bf27cfd6591112.getServer().getPlayerList().getPlayers()) {
            if (local4_11_m21bf27cfd6591112.test(local8_20_m21bf27cfd6591112)) {
               local6_16_m21bf27cfd6591112.add(local8_20_m21bf27cfd6591112);
               if (local6_16_m21bf27cfd6591112.size() >= local5_15_m21bf27cfd6591112) {
                  return local6_16_m21bf27cfd6591112;
               }
            }
         }
      }

      return this.sortAndLimit(local2_9_m21bf27cfd6591112, local6_16_m21bf27cfd6591112);
   }

   public boolean isSelfSelector() {
      return this.currentEntity;
   }

   public int getMaxResults() {
      return this.maxResults;
   }

   public static Component joinNames(List<? extends Entity> arg0_m4e25e4064d66d0a5) {
      return ComponentUtils.formatList(arg0_m4e25e4064d66d0a5, Entity::getDisplayName);
   }

   private Predicate<Entity> getPredicate(Vec3 arg0_m1d1feda077bff6c2, @Nullable AABB arg1_m1d1feda077bff6c2, @Nullable FeatureFlagSet arg2_m1d1feda077bff6c2) {
      boolean local4_3_m1d1feda077bff6c2 = arg2_m1d1feda077bff6c2 != null;
      boolean local5_6_m1d1feda077bff6c2 = arg1_m1d1feda077bff6c2 != null;
      boolean local6_9_m1d1feda077bff6c2 = !this.range.isAny();
      int local7_16_m1d1feda077bff6c2 = (local4_3_m1d1feda077bff6c2 ? 1 : 0) + (local5_6_m1d1feda077bff6c2 ? 1 : 0) + (local6_9_m1d1feda077bff6c2 ? 1 : 0);
      List<Predicate<Entity>> local8_17_m1d1feda077bff6c2;
      if (local7_16_m1d1feda077bff6c2 == 0) {
         local8_17_m1d1feda077bff6c2 = this.contextFreePredicates;
      } else {
         List<Predicate<Entity>> local9_19_m1d1feda077bff6c2 = new ObjectArrayList<>(this.contextFreePredicates.size() + local7_16_m1d1feda077bff6c2);
         local9_19_m1d1feda077bff6c2.addAll(this.contextFreePredicates);
         if (local4_3_m1d1feda077bff6c2) {
            local9_19_m1d1feda077bff6c2.add(arg1_m28f44cd6de37cecc -> arg1_m28f44cd6de37cecc.getType().isEnabled(arg2_m1d1feda077bff6c2));
         }

         if (local5_6_m1d1feda077bff6c2) {
            local9_19_m1d1feda077bff6c2.add(arg1_m644419c9f8eeef80 -> arg1_m1d1feda077bff6c2.intersects(arg1_m644419c9f8eeef80.getBoundingBox()));
         }

         if (local6_9_m1d1feda077bff6c2) {
            local9_19_m1d1feda077bff6c2.add(arg1_md952e4ee39f48c23 -> this.range.matchesSqr(arg1_md952e4ee39f48c23.distanceToSqr(arg0_m1d1feda077bff6c2)));
         }

         local8_17_m1d1feda077bff6c2 = local9_19_m1d1feda077bff6c2;
      }

      return Util.allOf(local8_17_m1d1feda077bff6c2);
   }

   private <T extends Entity> List<T> sortAndLimit(Vec3 arg0_m29abb3ea27acb93a, List<T> arg1_m29abb3ea27acb93a) {
      if (arg1_m29abb3ea27acb93a.size() > 1) {
         this.order.accept(arg0_m29abb3ea27acb93a, arg1_m29abb3ea27acb93a);
      }

      return arg1_m29abb3ea27acb93a.subList(0, Math.min(this.maxResults, arg1_m29abb3ea27acb93a.size()));
   }

   public boolean usesSelector() {
      return this.usesSelector;
   }

   private int getResultLimit() {
      return this.order == ORDER_ARBITRARY ? this.maxResults : Integer.MAX_VALUE;
   }

   @Nullable
   private AABB getAbsoluteAabb(Vec3 arg0_m0955e3e3a76e38a3) {
      return this.aabb != null ? this.aabb.move(arg0_m0955e3e3a76e38a3) : null;
   }

   public ServerPlayer findSinglePlayer(CommandSourceStack arg0_med245c412d4f20b3) throws CommandSyntaxException {
      this.checkPermissions(arg0_med245c412d4f20b3);
      List<ServerPlayer> local2_1_med245c412d4f20b3 = this.findPlayers(arg0_med245c412d4f20b3);
      if (local2_1_med245c412d4f20b3.size() != 1) {
         throw EntityArgument.NO_PLAYERS_FOUND.create();
      } else {
         return local2_1_med245c412d4f20b3.get(0);
      }
   }

   private void addEntities(
      List<Entity> arg0_m1886650bc0ffccbb, ServerLevel arg1_m1886650bc0ffccbb, @Nullable AABB arg2_m1886650bc0ffccbb, Predicate<Entity> arg3_m1886650bc0ffccbb
   ) {
      int local5_1_m1886650bc0ffccbb = this.getResultLimit();
      if (arg0_m1886650bc0ffccbb.size() < local5_1_m1886650bc0ffccbb) {
         if (arg2_m1886650bc0ffccbb != null) {
            arg1_m1886650bc0ffccbb.getEntities(this.type, arg2_m1886650bc0ffccbb, arg3_m1886650bc0ffccbb, arg0_m1886650bc0ffccbb, local5_1_m1886650bc0ffccbb);
         } else {
            arg1_m1886650bc0ffccbb.getEntities(this.type, arg3_m1886650bc0ffccbb, arg0_m1886650bc0ffccbb, local5_1_m1886650bc0ffccbb);
         }
      }
   }

   public boolean includesEntities() {
      return this.includesEntities;
   }

   private void checkPermissions(CommandSourceStack arg0_m0d52258976fd72fb) throws CommandSyntaxException {
      if (this.usesSelector && !arg0_m0d52258976fd72fb.hasPermission(2)) {
         throw EntityArgument.ERROR_SELECTORS_NOT_ALLOWED.create();
      }
   }

   public Entity findSingleEntity(CommandSourceStack arg0_m49ec71f88f948658) throws CommandSyntaxException {
      this.checkPermissions(arg0_m49ec71f88f948658);
      List<? extends Entity> local2_1_m49ec71f88f948658 = this.findEntities(arg0_m49ec71f88f948658);
      if (local2_1_m49ec71f88f948658.isEmpty()) {
         throw EntityArgument.NO_ENTITIES_FOUND.create();
      } else if (local2_1_m49ec71f88f948658.size() > 1) {
         throw EntityArgument.ERROR_NOT_SINGLE_ENTITY.create();
      } else {
         return local2_1_m49ec71f88f948658.get(0);
      }
   }
}
