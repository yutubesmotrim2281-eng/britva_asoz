package net.minecraft.world.entity;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

public enum EquipmentSlotGroup implements StringRepresentable {
   ANY(0, "any", arg0_m82a41e03a9682e1a -> true),
   MAINHAND(1, "mainhand", EquipmentSlot.MAINHAND),
   OFFHAND(2, "offhand", EquipmentSlot.OFFHAND),
   HAND(3, "hand", arg0_ma9a1066ab113829d -> arg0_ma9a1066ab113829d.getType() == EquipmentSlot.Type.HAND),
   FEET(4, "feet", EquipmentSlot.FEET),
   LEGS(5, "legs", EquipmentSlot.LEGS),
   CHEST(6, "chest", EquipmentSlot.CHEST),
   HEAD(7, "head", EquipmentSlot.HEAD),
   ARMOR(8, "armor", EquipmentSlot::isArmor),
   BODY(9, "body", EquipmentSlot.BODY);

   public static final IntFunction<EquipmentSlotGroup> BY_ID = ByIdMap.continuous(
      arg0_m940ce50bbdb7f04a -> arg0_m940ce50bbdb7f04a.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO
   );
   public static final Codec<EquipmentSlotGroup> CODEC = StringRepresentable.fromEnum(EquipmentSlotGroup::values);
   public static final StreamCodec<ByteBuf, EquipmentSlotGroup> STREAM_CODEC = ByteBufCodecs.idMapper(
      BY_ID, arg0_mfa838858696bff2b -> arg0_mfa838858696bff2b.id
   );
   private final int id;
   private final String key;
   private final Predicate<EquipmentSlot> predicate;

   EquipmentSlotGroup(int arg2_m6388a9624e41bd00, String arg3_m6388a9624e41bd00, Predicate<EquipmentSlot> arg4_m6388a9624e41bd00) {
      this.id = arg2_m6388a9624e41bd00;
      this.key = arg3_m6388a9624e41bd00;
      this.predicate = arg4_m6388a9624e41bd00;
   }

   EquipmentSlotGroup(int arg2_m3c418f343cfc54a3, String arg3_m3c418f343cfc54a3, EquipmentSlot arg4_m3c418f343cfc54a3) {
      this(arg2_m3c418f343cfc54a3, arg3_m3c418f343cfc54a3, arg1_m805ba8697fec1645 -> arg1_m805ba8697fec1645 == arg4_m3c418f343cfc54a3);
   }

   public static EquipmentSlotGroup bySlot(EquipmentSlot arg0_m56a5830ca061d5ef) {
      return switch (arg0_m56a5830ca061d5ef) {
         case MAINHAND -> MAINHAND;
         case OFFHAND -> OFFHAND;
         case FEET -> FEET;
         case LEGS -> LEGS;
         case CHEST -> CHEST;
         case HEAD -> HEAD;
         case BODY -> BODY;
      };
   }

   @Override
   public String getSerializedName() {
      return this.key;
   }

   public boolean test(EquipmentSlot arg0_m186127dff067b7ea) {
      return this.predicate.test(arg0_m186127dff067b7ea);
   }
}
