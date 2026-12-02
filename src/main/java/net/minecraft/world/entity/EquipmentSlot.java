package net.minecraft.world.entity;

import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.function.IntFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;

public enum EquipmentSlot implements StringRepresentable {
   MAINHAND(EquipmentSlot.Type.HAND, 0, 0, "mainhand"),
   OFFHAND(EquipmentSlot.Type.HAND, 1, 5, "offhand"),
   FEET(EquipmentSlot.Type.HUMANOID_ARMOR, 0, 1, 1, "feet"),
   LEGS(EquipmentSlot.Type.HUMANOID_ARMOR, 1, 1, 2, "legs"),
   CHEST(EquipmentSlot.Type.HUMANOID_ARMOR, 2, 1, 3, "chest"),
   HEAD(EquipmentSlot.Type.HUMANOID_ARMOR, 3, 1, 4, "head"),
   BODY(EquipmentSlot.Type.ANIMAL_ARMOR, 0, 1, 6, "body");

   public static final int NO_COUNT_LIMIT = 0;
   public static final List<EquipmentSlot> VALUES = List.of(values());
   public static final IntFunction<EquipmentSlot> BY_ID = ByIdMap.continuous(
      arg0_m4d8e84fbd3f2dce0 -> arg0_m4d8e84fbd3f2dce0.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO
   );
   public static final StringRepresentable.EnumCodec<EquipmentSlot> CODEC = StringRepresentable.fromEnum(EquipmentSlot::values);
   public static final StreamCodec<ByteBuf, EquipmentSlot> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, arg0_m76df016c993a6cb9 -> arg0_m76df016c993a6cb9.id);
   private final EquipmentSlot.Type type;
   private final int index;
   private final int countLimit;
   private final int id;
   private final String name;

   EquipmentSlot(
      EquipmentSlot.Type arg2_m222c0c75dbb0059a,
      int arg3_m222c0c75dbb0059a,
      int arg4_m222c0c75dbb0059a,
      int arg5_m222c0c75dbb0059a,
      String arg6_m222c0c75dbb0059a
   ) {
      this.type = arg2_m222c0c75dbb0059a;
      this.index = arg3_m222c0c75dbb0059a;
      this.countLimit = arg4_m222c0c75dbb0059a;
      this.id = arg5_m222c0c75dbb0059a;
      this.name = arg6_m222c0c75dbb0059a;
   }

   EquipmentSlot(EquipmentSlot.Type arg2_mcc014527a0715825, int arg3_mcc014527a0715825, int arg4_mcc014527a0715825, String arg5_mcc014527a0715825) {
      this(arg2_mcc014527a0715825, arg3_mcc014527a0715825, 0, arg4_mcc014527a0715825, arg5_mcc014527a0715825);
   }

   public EquipmentSlot.Type getType() {
      return this.type;
   }

   public int getIndex() {
      return this.index;
   }

   public int getIndex(int arg0_medf69073189ba213) {
      return arg0_medf69073189ba213 + this.index;
   }

   public ItemStack limit(ItemStack arg0_m8ee1a4765a29abdd) {
      return this.countLimit > 0 ? arg0_m8ee1a4765a29abdd.split(this.countLimit) : arg0_m8ee1a4765a29abdd;
   }

   public int getId() {
      return this.id;
   }

   public int getFilterBit(int arg0_m73ba1e2a30da864a) {
      return this.id + arg0_m73ba1e2a30da864a;
   }

   public String getName() {
      return this.name;
   }

   public boolean isArmor() {
      return this.type == EquipmentSlot.Type.HUMANOID_ARMOR || this.type == EquipmentSlot.Type.ANIMAL_ARMOR;
   }

   @Override
   public String getSerializedName() {
      return this.name;
   }

   public static EquipmentSlot byName(String arg0_mda210a6cb0dc7440) {
      EquipmentSlot local1_1_mda210a6cb0dc7440 = CODEC.byName(arg0_mda210a6cb0dc7440);
      if (local1_1_mda210a6cb0dc7440 != null) {
         return local1_1_mda210a6cb0dc7440;
      } else {
         throw new IllegalArgumentException("Invalid slot '" + arg0_mda210a6cb0dc7440 + "'");
      }
   }

   public enum Type {
      HAND,
      HUMANOID_ARMOR,
      ANIMAL_ARMOR;
   }
}
