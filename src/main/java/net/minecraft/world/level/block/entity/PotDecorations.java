package net.minecraft.world.level.block.entity;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public record PotDecorations(Optional<Item> back, Optional<Item> left, Optional<Item> right, Optional<Item> front) {
   public static final PotDecorations EMPTY = new PotDecorations(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
   public static final Codec<PotDecorations> CODEC = BuiltInRegistries.ITEM
      .byNameCodec()
      .sizeLimitedListOf(4)
      .xmap(PotDecorations::new, PotDecorations::ordered);
   public static final StreamCodec<RegistryFriendlyByteBuf, PotDecorations> STREAM_CODEC = ByteBufCodecs.registry(Registries.ITEM)
      .apply(ByteBufCodecs.list(4))
      .map(PotDecorations::new, PotDecorations::ordered);

   public CompoundTag save(CompoundTag arg0_m861b4dd10de5a024) {
      if (this.equals(EMPTY)) {
         return arg0_m861b4dd10de5a024;
      }

      arg0_m861b4dd10de5a024.put("sherds", CODEC.encodeStart(NbtOps.INSTANCE, this).getOrThrow());
      return arg0_m861b4dd10de5a024;
   }

   public PotDecorations(Item arg0_mfb49b2ad23bf02a6, Item arg1_mfb49b2ad23bf02a6, Item arg2_mfb49b2ad23bf02a6, Item arg3_mfb49b2ad23bf02a6) {
      this(List.of(arg0_mfb49b2ad23bf02a6, arg1_mfb49b2ad23bf02a6, arg2_mfb49b2ad23bf02a6, arg3_mfb49b2ad23bf02a6));
   }

   private static Optional<Item> getItem(List<Item> arg0_mc74c8c65387aea37, int arg1_mc74c8c65387aea37) {
      if (arg1_mc74c8c65387aea37 >= arg0_mc74c8c65387aea37.size()) {
         return Optional.empty();
      }

      Item local2_2_mc74c8c65387aea37 = arg0_mc74c8c65387aea37.get(arg1_mc74c8c65387aea37);
      return local2_2_mc74c8c65387aea37 == Items.BRICK ? Optional.empty() : Optional.of(local2_2_mc74c8c65387aea37);
   }

   public static PotDecorations load(@Nullable CompoundTag arg0_ma40a7746f8022d39) {
      return arg0_ma40a7746f8022d39 != null && arg0_ma40a7746f8022d39.contains("sherds")
         ? CODEC.parse(NbtOps.INSTANCE, arg0_ma40a7746f8022d39.get("sherds")).result().orElse(EMPTY)
         : EMPTY;
   }

   private PotDecorations(List<Item> arg0_m421c57e1ae83192d) {
      this(getItem(arg0_m421c57e1ae83192d, 0), getItem(arg0_m421c57e1ae83192d, 1), getItem(arg0_m421c57e1ae83192d, 2), getItem(arg0_m421c57e1ae83192d, 3));
   }

   public List<Item> ordered() {
      return Stream.of(this.back, this.left, this.right, this.front).map(arg0_m44dbbc610abf3026 -> arg0_m44dbbc610abf3026.orElse(Items.BRICK)).toList();
   }
}
