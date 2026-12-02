package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import org.slf4j.Logger;

public interface ListOperation {
   MapCodec<ListOperation> UNLIMITED_CODEC = codec(Integer.MAX_VALUE);

   <T> List<T> apply(List<T> var1, List<T> var2, int var3);

   ListOperation.Type mode();

   default <T> List<T> apply(List<T> arg0_m307cae9ae3d141ca, List<T> arg1_m307cae9ae3d141ca) {
      return this.apply(arg0_m307cae9ae3d141ca, arg1_m307cae9ae3d141ca, Integer.MAX_VALUE);
   }

   static MapCodec<ListOperation> codec(int arg0_mc884160d56d50ea4) {
      return ListOperation.Type.CODEC
         .<ListOperation>dispatchMap("mode", ListOperation::mode, arg0_ma846b67c679aab5d -> arg0_ma846b67c679aab5d.mapCodec)
         .validate(arg1_m28c443fa58b1033c -> {
            if (arg1_m28c443fa58b1033c instanceof ListOperation.ReplaceSection local2_1_m28c443fa58b1033c && local2_1_m28c443fa58b1033c.size().isPresent()) {
               int local3_2_m28c443fa58b1033c = local2_1_m28c443fa58b1033c.size().get();
               if (local3_2_m28c443fa58b1033c > arg0_mc884160d56d50ea4) {
                  return DataResult.error(() -> "Size value too large: " + local3_2_m28c443fa58b1033c + ", max size is " + arg0_mc884160d56d50ea4);
               }
            }

            return DataResult.success(arg1_m28c443fa58b1033c);
         });
   }

   class Append implements ListOperation {
      private static final Logger LOGGER = LogUtils.getLogger();
      public static final ListOperation.Append INSTANCE = new ListOperation.Append();
      public static final MapCodec<ListOperation.Append> MAP_CODEC = MapCodec.unit(() -> INSTANCE);

      @Override
      public <T> List<T> apply(List<T> arg0_mca649124f3ac27bc, List<T> arg1_mca649124f3ac27bc, int arg2_mca649124f3ac27bc) {
         if (arg0_mca649124f3ac27bc.size() + arg1_mca649124f3ac27bc.size() > arg2_mca649124f3ac27bc) {
            LOGGER.error("Contents overflow in section append");
            return arg0_mca649124f3ac27bc;
         } else {
            return Stream.concat(arg0_mca649124f3ac27bc.stream(), arg1_mca649124f3ac27bc.stream()).toList();
         }
      }

      @Override
      public ListOperation.Type mode() {
         return ListOperation.Type.APPEND;
      }

      private Append() {
      }
   }

   record Insert(int offset) implements ListOperation {
      private static final Logger LOGGER = LogUtils.getLogger();
      public static final MapCodec<ListOperation.Insert> MAP_CODEC = RecordCodecBuilder.mapCodec(
         arg0_mb70f135d13ca1c58 -> arg0_mb70f135d13ca1c58.group(
               ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("offset", 0).forGetter(ListOperation.Insert::offset)
            )
            .apply(arg0_mb70f135d13ca1c58, ListOperation.Insert::new)
      );

      @Override
      public <T> List<T> apply(List<T> arg0_m6dfb2169fb2f78d8, List<T> arg1_m6dfb2169fb2f78d8, int arg2_m6dfb2169fb2f78d8) {
         int local4_1_m6dfb2169fb2f78d8 = arg0_m6dfb2169fb2f78d8.size();
         if (this.offset > local4_1_m6dfb2169fb2f78d8) {
            LOGGER.error("Cannot insert when offset is out of bounds");
            return arg0_m6dfb2169fb2f78d8;
         } else if (local4_1_m6dfb2169fb2f78d8 + arg1_m6dfb2169fb2f78d8.size() > arg2_m6dfb2169fb2f78d8) {
            LOGGER.error("Contents overflow in section insertion");
            return arg0_m6dfb2169fb2f78d8;
         } else {
            Builder<T> local5_4_m6dfb2169fb2f78d8 = ImmutableList.builder();
            local5_4_m6dfb2169fb2f78d8.addAll(arg0_m6dfb2169fb2f78d8.subList(0, this.offset));
            local5_4_m6dfb2169fb2f78d8.addAll(arg1_m6dfb2169fb2f78d8);
            local5_4_m6dfb2169fb2f78d8.addAll(arg0_m6dfb2169fb2f78d8.subList(this.offset, local4_1_m6dfb2169fb2f78d8));
            return local5_4_m6dfb2169fb2f78d8.build();
         }
      }

      @Override
      public ListOperation.Type mode() {
         return ListOperation.Type.INSERT;
      }
   }

   class ReplaceAll implements ListOperation {
      public static final ListOperation.ReplaceAll INSTANCE = new ListOperation.ReplaceAll();
      public static final MapCodec<ListOperation.ReplaceAll> MAP_CODEC = MapCodec.unit(() -> INSTANCE);

      private ReplaceAll() {
      }

      @Override
      public <T> List<T> apply(List<T> arg0_m4ece51acfb1118b3, List<T> arg1_m4ece51acfb1118b3, int arg2_m4ece51acfb1118b3) {
         return arg1_m4ece51acfb1118b3;
      }

      @Override
      public ListOperation.Type mode() {
         return ListOperation.Type.REPLACE_ALL;
      }
   }

   record ReplaceSection(int offset, Optional<Integer> size) implements ListOperation {
      private static final Logger LOGGER = LogUtils.getLogger();
      public static final MapCodec<ListOperation.ReplaceSection> MAP_CODEC = RecordCodecBuilder.mapCodec(
         arg0_m7ff8ac9139085a8d -> arg0_m7ff8ac9139085a8d.group(
               ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("offset", 0).forGetter(ListOperation.ReplaceSection::offset),
               ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("size").forGetter(ListOperation.ReplaceSection::size)
            )
            .apply(arg0_m7ff8ac9139085a8d, ListOperation.ReplaceSection::new)
      );

      public ReplaceSection(int arg0_mc4cc558b86c711f0) {
         this(arg0_mc4cc558b86c711f0, Optional.empty());
      }

      @Override
      public <T> List<T> apply(List<T> arg0_m16c46cb8ee03b570, List<T> arg1_m16c46cb8ee03b570, int arg2_m16c46cb8ee03b570) {
         int local4_1_m16c46cb8ee03b570 = arg0_m16c46cb8ee03b570.size();
         if (this.offset > local4_1_m16c46cb8ee03b570) {
            LOGGER.error("Cannot replace when offset is out of bounds");
            return arg0_m16c46cb8ee03b570;
         }

         Builder<T> local5_3_m16c46cb8ee03b570 = ImmutableList.builder();
         local5_3_m16c46cb8ee03b570.addAll(arg0_m16c46cb8ee03b570.subList(0, this.offset));
         local5_3_m16c46cb8ee03b570.addAll(arg1_m16c46cb8ee03b570);
         int local6_4_m16c46cb8ee03b570 = this.offset + this.size.orElse(arg1_m16c46cb8ee03b570.size());
         if (local6_4_m16c46cb8ee03b570 < local4_1_m16c46cb8ee03b570) {
            local5_3_m16c46cb8ee03b570.addAll(arg0_m16c46cb8ee03b570.subList(local6_4_m16c46cb8ee03b570, local4_1_m16c46cb8ee03b570));
         }

         List<T> local7_6_m16c46cb8ee03b570 = local5_3_m16c46cb8ee03b570.build();
         if (local7_6_m16c46cb8ee03b570.size() > arg2_m16c46cb8ee03b570) {
            LOGGER.error("Contents overflow in section replacement");
            return arg0_m16c46cb8ee03b570;
         } else {
            return local7_6_m16c46cb8ee03b570;
         }
      }

      @Override
      public ListOperation.Type mode() {
         return ListOperation.Type.REPLACE_SECTION;
      }
   }

   record StandAlone<T>(List<T> value, ListOperation operation) {
      public List<T> apply(List<T> arg0_md483510f29f7d87b) {
         return this.operation.apply(arg0_md483510f29f7d87b, this.value);
      }

      public static <T> Codec<ListOperation.StandAlone<T>> codec(Codec<T> arg0_md21887945a76b6e8, int arg1_md21887945a76b6e8) {
         return RecordCodecBuilder.create(
            arg2_mcf01104a579d45c8 -> arg2_mcf01104a579d45c8.group(
                  arg0_md21887945a76b6e8.sizeLimitedListOf(arg1_md21887945a76b6e8)
                     .fieldOf("values")
                     .forGetter(arg0_ma4f5ee8b6390596b -> arg0_ma4f5ee8b6390596b.value),
                  ListOperation.codec(arg1_md21887945a76b6e8).forGetter(arg0_m916f35442d9ddca8 -> arg0_m916f35442d9ddca8.operation)
               )
               .apply(arg2_mcf01104a579d45c8, ListOperation.StandAlone::new)
         );
      }
   }

   enum Type implements StringRepresentable {
      REPLACE_ALL("replace_all", ListOperation.ReplaceAll.MAP_CODEC),
      REPLACE_SECTION("replace_section", ListOperation.ReplaceSection.MAP_CODEC),
      INSERT("insert", ListOperation.Insert.MAP_CODEC),
      APPEND("append", ListOperation.Append.MAP_CODEC);

      public static final Codec<ListOperation.Type> CODEC = StringRepresentable.fromEnum(ListOperation.Type::values);
      private final String id;
      final MapCodec<? extends ListOperation> mapCodec;

      Type(String var3, MapCodec<? extends ListOperation> var4) {
         this.id = var3;
         this.mapCodec = var4;
      }

      public MapCodec<? extends ListOperation> mapCodec() {
         return this.mapCodec;
      }

      @Override
      public String getSerializedName() {
         return this.id;
      }
   }
}
