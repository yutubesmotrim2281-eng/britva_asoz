package net.minecraft.world.level;

import java.util.Arrays;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Abilities;
import org.jetbrains.annotations.Contract;

public enum GameType implements StringRepresentable {
   SURVIVAL(0, "survival"),
   CREATIVE(1, "creative"),
   ADVENTURE(2, "adventure"),
   SPECTATOR(3, "spectator");

   public static final GameType DEFAULT_MODE = SURVIVAL;
   public static final StringRepresentable.EnumCodec<GameType> CODEC = StringRepresentable.fromEnum(GameType::values);
   private static final IntFunction<GameType> BY_ID = ByIdMap.continuous(GameType::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
   private static final int NOT_SET = -1;
   private final int id;
   private final String name;
   private final Component shortName;
   private final Component longName;

   GameType(int arg2_ma88d903a10c4114e, String arg3_ma88d903a10c4114e) {
      this.id = arg2_ma88d903a10c4114e;
      this.name = arg3_ma88d903a10c4114e;
      this.shortName = Component.translatable("selectWorld.gameMode." + arg3_ma88d903a10c4114e);
      this.longName = Component.translatable("gameMode." + arg3_ma88d903a10c4114e);
   }

   public int getId() {
      return this.id;
   }

   public String getName() {
      return this.name;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }

   public Component getLongDisplayName() {
      return this.longName;
   }

   public Component getShortDisplayName() {
      return this.shortName;
   }

   public void updatePlayerAbilities(Abilities arg0_mf7ec57b357fb40db) {
      if (this == CREATIVE) {
         arg0_mf7ec57b357fb40db.mayfly = true;
         arg0_mf7ec57b357fb40db.instabuild = true;
         arg0_mf7ec57b357fb40db.invulnerable = true;
      } else if (this == SPECTATOR) {
         arg0_mf7ec57b357fb40db.mayfly = true;
         arg0_mf7ec57b357fb40db.instabuild = false;
         arg0_mf7ec57b357fb40db.invulnerable = true;
         arg0_mf7ec57b357fb40db.flying = true;
      } else {
         arg0_mf7ec57b357fb40db.mayfly = false;
         arg0_mf7ec57b357fb40db.instabuild = false;
         arg0_mf7ec57b357fb40db.invulnerable = false;
         arg0_mf7ec57b357fb40db.flying = false;
      }

      arg0_mf7ec57b357fb40db.mayBuild = !this.isBlockPlacingRestricted();
   }

   public boolean isBlockPlacingRestricted() {
      return this == ADVENTURE || this == SPECTATOR;
   }

   public boolean isCreative() {
      return this == CREATIVE;
   }

   public boolean isSurvival() {
      return this == SURVIVAL || this == ADVENTURE;
   }

   public static GameType byId(int arg0_m5f941025e195d846) {
      return BY_ID.apply(arg0_m5f941025e195d846);
   }

   public static GameType byName(String arg0_m538d916c278f0939) {
      return byName(arg0_m538d916c278f0939, SURVIVAL);
   }

   @Nullable
   @Contract("_,!null->!null;_,null->_")
   public static GameType byName(String arg0_meeaaa0d189334bac, @Nullable GameType arg1_meeaaa0d189334bac) {
      GameType local2_1_meeaaa0d189334bac = CODEC.byName(arg0_meeaaa0d189334bac);
      return local2_1_meeaaa0d189334bac != null ? local2_1_meeaaa0d189334bac : arg1_meeaaa0d189334bac;
   }

   public static int getNullableId(@Nullable GameType arg0_m83e022011a8fcbeb) {
      return arg0_m83e022011a8fcbeb != null ? arg0_m83e022011a8fcbeb.id : -1;
   }

   @Nullable
   public static GameType byNullableId(int arg0_m3d44eb1965fba23c) {
      return arg0_m3d44eb1965fba23c == -1 ? null : byId(arg0_m3d44eb1965fba23c);
   }

   public static boolean isValidId(int arg0_m3bfc9b27a4a370b3) {
      return Arrays.stream(values()).anyMatch(arg1_mf5e0485bab16b6e0 -> arg1_mf5e0485bab16b6e0.id == arg0_m3bfc9b27a4a370b3);
   }
}
