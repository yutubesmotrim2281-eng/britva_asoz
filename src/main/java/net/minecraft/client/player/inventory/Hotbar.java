package net.minecraft.client.player.inventory;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;

@OnlyIn(Dist.CLIENT)
public class Hotbar {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int SIZE = Inventory.getSelectionSize();
   public static final Codec<Hotbar> CODEC = Codec.PASSTHROUGH
      .listOf()
      .validate(arg0_m68fe898c685156d2 -> Util.fixedSize(arg0_m68fe898c685156d2, SIZE))
      .xmap(Hotbar::new, arg0_m94ec35057bcfcb88 -> arg0_m94ec35057bcfcb88.items);
   private static final DynamicOps<Tag> DEFAULT_OPS = NbtOps.INSTANCE;
   private static final Dynamic<?> EMPTY_STACK = new Dynamic<>(DEFAULT_OPS, ItemStack.OPTIONAL_CODEC.encodeStart(DEFAULT_OPS, ItemStack.EMPTY).getOrThrow());
   private List<Dynamic<?>> items;

   public void storeFrom(Inventory arg0_m807aa5c2db41f6db, RegistryAccess arg1_m807aa5c2db41f6db) {
      RegistryOps<Tag> local3_1_m807aa5c2db41f6db = arg1_m807aa5c2db41f6db.createSerializationContext(DEFAULT_OPS);
      Builder<Dynamic<?>> local4_2_m807aa5c2db41f6db = ImmutableList.builderWithExpectedSize(SIZE);

      for (int local5_3_m807aa5c2db41f6db = 0; local5_3_m807aa5c2db41f6db < SIZE; local5_3_m807aa5c2db41f6db++) {
         ItemStack local6_4_m807aa5c2db41f6db = arg0_m807aa5c2db41f6db.getItem(local5_3_m807aa5c2db41f6db);
         Optional<Dynamic<?>> local7_5_m807aa5c2db41f6db = ItemStack.OPTIONAL_CODEC
            .encodeStart(local3_1_m807aa5c2db41f6db, local6_4_m807aa5c2db41f6db)
            .resultOrPartial(arg0_m8b5d6dae059613c1 -> LOGGER.warn("Could not encode hotbar item: {}", arg0_m8b5d6dae059613c1))
            .map(arg0_m84d55d9a775a503f -> new Dynamic<>(DEFAULT_OPS, arg0_m84d55d9a775a503f));
         local4_2_m807aa5c2db41f6db.add(local7_5_m807aa5c2db41f6db.orElse(EMPTY_STACK));
      }

      this.items = local4_2_m807aa5c2db41f6db.build();
   }

   public List<ItemStack> load(HolderLookup.Provider arg0_mc6508cf340ff28fc) {
      return this.items
         .stream()
         .map(
            arg1_ma1d72f47cd4001e7 -> ItemStack.OPTIONAL_CODEC
               .parse(RegistryOps.injectRegistryContext((Dynamic<?>)arg1_ma1d72f47cd4001e7, arg0_mc6508cf340ff28fc))
               .resultOrPartial(arg0_m864d5a3d94f4c329 -> LOGGER.warn("Could not parse hotbar item: {}", arg0_m864d5a3d94f4c329))
               .orElse(ItemStack.EMPTY)
         )
         .toList();
   }

   public Hotbar() {
      this(Collections.nCopies(SIZE, EMPTY_STACK));
   }

   public boolean isEmpty() {
      for (Dynamic<?> local2_2_ma7e0704472aaf9b6 : this.items) {
         if (!isEmpty(local2_2_ma7e0704472aaf9b6)) {
            return false;
         }
      }

      return true;
   }

   private static boolean isEmpty(Dynamic<?> arg0_mb05a8386f91e4ee8) {
      return EMPTY_STACK.equals(arg0_mb05a8386f91e4ee8);
   }

   private Hotbar(List<Dynamic<?>> arg0_m5241907dbe85d83a) {
      this.items = arg0_m5241907dbe85d83a;
   }
}
