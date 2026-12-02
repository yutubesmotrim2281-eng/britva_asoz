package net.minecraft.world.entity.npc;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public class VillagerData {
   public static final int MIN_VILLAGER_LEVEL = 1;
   public static final int MAX_VILLAGER_LEVEL = 5;
   private static final int[] NEXT_LEVEL_XP_THRESHOLDS = new int[]{0, 10, 70, 150, 250};
   public static final Codec<VillagerData> CODEC = RecordCodecBuilder.create(
      arg0_m80772f0d8a13b433 -> arg0_m80772f0d8a13b433.group(
            BuiltInRegistries.VILLAGER_TYPE
               .byNameCodec()
               .fieldOf("type")
               .orElseGet(() -> VillagerType.PLAINS)
               .forGetter(arg0_m4b2a308c110b3118 -> arg0_m4b2a308c110b3118.type),
            BuiltInRegistries.VILLAGER_PROFESSION
               .byNameCodec()
               .fieldOf("profession")
               .orElseGet(() -> VillagerProfession.NONE)
               .forGetter(arg0_m17f9d8d600360b14 -> arg0_m17f9d8d600360b14.profession),
            Codec.INT.fieldOf("level").orElse(1).forGetter(arg0_mfeee54f30b42d798 -> arg0_mfeee54f30b42d798.level)
         )
         .apply(arg0_m80772f0d8a13b433, VillagerData::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, VillagerData> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.registry(Registries.VILLAGER_TYPE),
      arg0_m7705f0fb0159ebd9 -> arg0_m7705f0fb0159ebd9.type,
      ByteBufCodecs.registry(Registries.VILLAGER_PROFESSION),
      arg0_mea44f59f4fcf7036 -> arg0_mea44f59f4fcf7036.profession,
      ByteBufCodecs.VAR_INT,
      arg0_mbab3a4fd0594fd45 -> arg0_mbab3a4fd0594fd45.level,
      VillagerData::new
   );
   private final VillagerType type;
   private final VillagerProfession profession;
   private final int level;

   public VillagerData setProfession(VillagerProfession arg0_ma694c2cc83f0e196) {
      return new VillagerData(this.type, arg0_ma694c2cc83f0e196, this.level);
   }

   public VillagerData setType(VillagerType arg0_m4342bfa8ddd02e0d) {
      return new VillagerData(arg0_m4342bfa8ddd02e0d, this.profession, this.level);
   }

   public static int getMaxXpPerLevel(int arg0_m98433b2f8224f945) {
      return canLevelUp(arg0_m98433b2f8224f945) ? NEXT_LEVEL_XP_THRESHOLDS[arg0_m98433b2f8224f945] : 0;
   }

   public VillagerData setLevel(int arg0_m72a0cae6c19c519e) {
      return new VillagerData(this.type, this.profession, arg0_m72a0cae6c19c519e);
   }

   public VillagerType getType() {
      return this.type;
   }

   public int getLevel() {
      return this.level;
   }

   public static boolean canLevelUp(int arg0_mc7ed8d8064049d1a) {
      return arg0_mc7ed8d8064049d1a >= 1 && arg0_mc7ed8d8064049d1a < 5;
   }

   public VillagerProfession getProfession() {
      return this.profession;
   }

   public VillagerData(VillagerType arg0_md9e2edefce62b532, VillagerProfession arg1_md9e2edefce62b532, int arg2_md9e2edefce62b532) {
      this.type = arg0_md9e2edefce62b532;
      this.profession = arg1_md9e2edefce62b532;
      this.level = Math.max(1, arg2_md9e2edefce62b532);
   }

   public static int getMinXpPerLevel(int arg0_m2648b6fa7265b490) {
      return canLevelUp(arg0_m2648b6fa7265b490) ? NEXT_LEVEL_XP_THRESHOLDS[arg0_m2648b6fa7265b490 - 1] : 0;
   }
}
