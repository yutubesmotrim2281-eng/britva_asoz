package net.minecraft.world.level.chunk;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.IdMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap;

public class HashMapPalette<T> implements Palette<T> {
   private final IdMap<T> registry;
   private final CrudeIncrementalIntIdentityHashBiMap<T> values;
   private final PaletteResize<T> resizeHandler;
   private final int bits;

   public List<T> getEntries() {
      ArrayList<T> local1_1_me2d60a474892834f = new ArrayList<>();
      this.values.iterator().forEachRemaining(local1_1_me2d60a474892834f::add);
      return local1_1_me2d60a474892834f;
   }

   private HashMapPalette(
      IdMap<T> arg0_m5b5251bd2a0b9433,
      int arg1_m5b5251bd2a0b9433,
      PaletteResize<T> arg2_m5b5251bd2a0b9433,
      CrudeIncrementalIntIdentityHashBiMap<T> arg3_m5b5251bd2a0b9433
   ) {
      this.registry = arg0_m5b5251bd2a0b9433;
      this.bits = arg1_m5b5251bd2a0b9433;
      this.resizeHandler = arg2_m5b5251bd2a0b9433;
      this.values = arg3_m5b5251bd2a0b9433;
   }

   @Override
   public Palette<T> copy(PaletteResize<T> arg0_m4303792ad8d9f911) {
      return new HashMapPalette<>(this.registry, this.bits, arg0_m4303792ad8d9f911, this.values.copy());
   }

   @Override
   public T valueFor(int arg0_ma5bc0a940fa66c26) {
      T local2_1_ma5bc0a940fa66c26 = this.values.byId(arg0_ma5bc0a940fa66c26);
      if (local2_1_ma5bc0a940fa66c26 == null) {
         throw new MissingPaletteEntryException(arg0_ma5bc0a940fa66c26);
      } else {
         return local2_1_ma5bc0a940fa66c26;
      }
   }

   public HashMapPalette(IdMap<T> arg0_m235dd2faf700e152, int arg1_m235dd2faf700e152, PaletteResize<T> arg2_m235dd2faf700e152) {
      this(arg0_m235dd2faf700e152, arg1_m235dd2faf700e152, arg2_m235dd2faf700e152, CrudeIncrementalIntIdentityHashBiMap.create(1 << arg1_m235dd2faf700e152));
   }

   @Override
   public void read(FriendlyByteBuf arg0_md80a12d941ff3573) {
      this.values.clear();
      int local2_1_md80a12d941ff3573 = arg0_md80a12d941ff3573.readVarInt();

      for (int local3_2_md80a12d941ff3573 = 0; local3_2_md80a12d941ff3573 < local2_1_md80a12d941ff3573; local3_2_md80a12d941ff3573++) {
         this.values.add(this.registry.byIdOrThrow(arg0_md80a12d941ff3573.readVarInt()));
      }
   }

   @Override
   public int getSerializedSize() {
      int local1_1_mc4a39b10edad42ea = VarInt.getByteSize(this.getSize());

      for (int local2_2_mc4a39b10edad42ea = 0; local2_2_mc4a39b10edad42ea < this.getSize(); local2_2_mc4a39b10edad42ea++) {
         local1_1_mc4a39b10edad42ea += VarInt.getByteSize(this.registry.getId(this.values.byId(local2_2_mc4a39b10edad42ea)));
      }

      return local1_1_mc4a39b10edad42ea;
   }

   @Override
   public void write(FriendlyByteBuf arg0_m6b7bd9e2eccb314f) {
      int local2_1_m6b7bd9e2eccb314f = this.getSize();
      arg0_m6b7bd9e2eccb314f.writeVarInt(local2_1_m6b7bd9e2eccb314f);

      for (int local3_2_m6b7bd9e2eccb314f = 0; local3_2_m6b7bd9e2eccb314f < local2_1_m6b7bd9e2eccb314f; local3_2_m6b7bd9e2eccb314f++) {
         arg0_m6b7bd9e2eccb314f.writeVarInt(this.registry.getId(this.values.byId(local3_2_m6b7bd9e2eccb314f)));
      }
   }

   public static <A> Palette<A> create(
      int arg0_m42cc0c3aef6cc083, IdMap<A> arg1_m42cc0c3aef6cc083, PaletteResize<A> arg2_m42cc0c3aef6cc083, List<A> arg3_m42cc0c3aef6cc083
   ) {
      return new HashMapPalette<>(arg1_m42cc0c3aef6cc083, arg0_m42cc0c3aef6cc083, arg2_m42cc0c3aef6cc083, arg3_m42cc0c3aef6cc083);
   }

   public HashMapPalette(IdMap<T> arg0_m74026a80a5304d62, int arg1_m74026a80a5304d62, PaletteResize<T> arg2_m74026a80a5304d62, List<T> arg3_m74026a80a5304d62) {
      this(arg0_m74026a80a5304d62, arg1_m74026a80a5304d62, arg2_m74026a80a5304d62);
      arg3_m74026a80a5304d62.forEach(this.values::add);
   }

   @Override
   public boolean maybeHas(Predicate<T> arg0_me88c44de05faffa5) {
      for (int local2_1_me88c44de05faffa5 = 0; local2_1_me88c44de05faffa5 < this.getSize(); local2_1_me88c44de05faffa5++) {
         if (arg0_me88c44de05faffa5.test(this.values.byId(local2_1_me88c44de05faffa5))) {
            return true;
         }
      }

      return false;
   }

   @Override
   public int idFor(T arg0_mebf4a69ae59d8804) {
      int local2_1_mebf4a69ae59d8804 = this.values.getId(arg0_mebf4a69ae59d8804);
      if (local2_1_mebf4a69ae59d8804 == -1) {
         local2_1_mebf4a69ae59d8804 = this.values.add(arg0_mebf4a69ae59d8804);
         if (local2_1_mebf4a69ae59d8804 >= 1 << this.bits) {
            local2_1_mebf4a69ae59d8804 = this.resizeHandler.onResize(this.bits + 1, arg0_mebf4a69ae59d8804);
         }
      }

      return local2_1_mebf4a69ae59d8804;
   }

   @Override
   public int getSize() {
      return this.values.size();
   }
}
