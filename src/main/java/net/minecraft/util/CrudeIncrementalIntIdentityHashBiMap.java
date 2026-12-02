package net.minecraft.util;

import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import java.util.Arrays;
import java.util.Iterator;
import javax.annotation.Nullable;
import net.minecraft.core.IdMap;

public class CrudeIncrementalIntIdentityHashBiMap<K> implements IdMap<K> {
   private static final int NOT_FOUND = -1;
   private static final Object EMPTY_SLOT = null;
   private static final float LOADFACTOR = 0.8F;
   private K[] keys;
   private int[] values;
   private K[] byId;
   private int nextId;
   private int size;

   @Override
   public int size() {
      return this.size;
   }

   public void addMapping(K arg0_m410d20da44c8e53a, int arg1_m410d20da44c8e53a) {
      int local3_1_m410d20da44c8e53a = Math.max(arg1_m410d20da44c8e53a, this.size + 1);
      if (local3_1_m410d20da44c8e53a >= this.keys.length * 0.8F) {
         int local4_2_m410d20da44c8e53a = this.keys.length << 1;

         while (local4_2_m410d20da44c8e53a < arg1_m410d20da44c8e53a) {
            local4_2_m410d20da44c8e53a <<= 1;
         }

         this.grow(local4_2_m410d20da44c8e53a);
      }

      int local4_5_m410d20da44c8e53a = this.findEmpty(this.hash(arg0_m410d20da44c8e53a));
      this.keys[local4_5_m410d20da44c8e53a] = arg0_m410d20da44c8e53a;
      this.values[local4_5_m410d20da44c8e53a] = arg1_m410d20da44c8e53a;
      this.byId[arg1_m410d20da44c8e53a] = arg0_m410d20da44c8e53a;
      this.size++;
      if (arg1_m410d20da44c8e53a == this.nextId) {
         this.nextId++;
      }
   }

   private CrudeIncrementalIntIdentityHashBiMap(
      K[] arg0_m7f7450211462620e, int[] arg1_m7f7450211462620e, K[] arg2_m7f7450211462620e, int arg3_m7f7450211462620e, int arg4_m7f7450211462620e
   ) {
      this.keys = arg0_m7f7450211462620e;
      this.values = arg1_m7f7450211462620e;
      this.byId = arg2_m7f7450211462620e;
      this.nextId = arg3_m7f7450211462620e;
      this.size = arg4_m7f7450211462620e;
   }

   private void grow(int arg0_m5234abbbcfb374d8) {
      K[] local2_1_m5234abbbcfb374d8 = this.keys;
      int[] local3_2_m5234abbbcfb374d8 = this.values;
      CrudeIncrementalIntIdentityHashBiMap<K> local4_3_m5234abbbcfb374d8 = new CrudeIncrementalIntIdentityHashBiMap<>(arg0_m5234abbbcfb374d8);

      for (int local5_4_m5234abbbcfb374d8 = 0; local5_4_m5234abbbcfb374d8 < local2_1_m5234abbbcfb374d8.length; local5_4_m5234abbbcfb374d8++) {
         if (local2_1_m5234abbbcfb374d8[local5_4_m5234abbbcfb374d8] != null) {
            local4_3_m5234abbbcfb374d8.addMapping(
               local2_1_m5234abbbcfb374d8[local5_4_m5234abbbcfb374d8], local3_2_m5234abbbcfb374d8[local5_4_m5234abbbcfb374d8]
            );
         }
      }

      this.keys = local4_3_m5234abbbcfb374d8.keys;
      this.values = local4_3_m5234abbbcfb374d8.values;
      this.byId = local4_3_m5234abbbcfb374d8.byId;
      this.nextId = local4_3_m5234abbbcfb374d8.nextId;
      this.size = local4_3_m5234abbbcfb374d8.size;
   }

   private CrudeIncrementalIntIdentityHashBiMap(int arg0_mf08ebcb72194b32a) {
      this.keys = (K[])(new Object[arg0_mf08ebcb72194b32a]);
      this.values = new int[arg0_mf08ebcb72194b32a];
      this.byId = (K[])(new Object[arg0_mf08ebcb72194b32a]);
   }

   private int hash(@Nullable K arg0_m93c4c2c133ff2aa4) {
      return (Mth.murmurHash3Mixer(System.identityHashCode(arg0_m93c4c2c133ff2aa4)) & 2147483647) % this.keys.length;
   }

   @Override
   public int getId(@Nullable K arg0_m1e9cb6922d034d7f) {
      return this.getValue(this.indexOf(arg0_m1e9cb6922d034d7f, this.hash(arg0_m1e9cb6922d034d7f)));
   }

   @Override
   public Iterator<K> iterator() {
      return Iterators.filter(Iterators.forArray(this.byId), Predicates.notNull());
   }

   public static <A> CrudeIncrementalIntIdentityHashBiMap<A> create(int arg0_m836dec808f9ae7f2) {
      return new CrudeIncrementalIntIdentityHashBiMap((int)(arg0_m836dec808f9ae7f2 / 0.8F));
   }

   private int nextId() {
      while (this.nextId < this.byId.length && this.byId[this.nextId] != null) {
         this.nextId++;
      }

      return this.nextId;
   }

   public CrudeIncrementalIntIdentityHashBiMap<K> copy() {
      return new CrudeIncrementalIntIdentityHashBiMap<>(
         (K[])((Object[])this.keys.clone()), (int[])this.values.clone(), (K[])((Object[])this.byId.clone()), this.nextId, this.size
      );
   }

   private int indexOf(@Nullable K arg0_mb724ce3082aaf40d, int arg1_mb724ce3082aaf40d) {
      for (int local3_1_mb724ce3082aaf40d = arg1_mb724ce3082aaf40d; local3_1_mb724ce3082aaf40d < this.keys.length; local3_1_mb724ce3082aaf40d++) {
         if (this.keys[local3_1_mb724ce3082aaf40d] == arg0_mb724ce3082aaf40d) {
            return local3_1_mb724ce3082aaf40d;
         }

         if (this.keys[local3_1_mb724ce3082aaf40d] == EMPTY_SLOT) {
            return -1;
         }
      }

      for (int local3_5_mb724ce3082aaf40d = 0; local3_5_mb724ce3082aaf40d < arg1_mb724ce3082aaf40d; local3_5_mb724ce3082aaf40d++) {
         if (this.keys[local3_5_mb724ce3082aaf40d] == arg0_mb724ce3082aaf40d) {
            return local3_5_mb724ce3082aaf40d;
         }

         if (this.keys[local3_5_mb724ce3082aaf40d] == EMPTY_SLOT) {
            return -1;
         }
      }

      return -1;
   }

   public boolean contains(int arg0_meeffdb040ab03463) {
      return this.byId(arg0_meeffdb040ab03463) != null;
   }

   public int add(K arg0_mf98e5e14f76fae53) {
      int local2_1_mf98e5e14f76fae53 = this.nextId();
      this.addMapping(arg0_mf98e5e14f76fae53, local2_1_mf98e5e14f76fae53);
      return local2_1_mf98e5e14f76fae53;
   }

   private int getValue(int arg0_mb4131c51cf8937a1) {
      return arg0_mb4131c51cf8937a1 == -1 ? -1 : this.values[arg0_mb4131c51cf8937a1];
   }

   public void clear() {
      Arrays.fill(this.keys, null);
      Arrays.fill(this.byId, null);
      this.nextId = 0;
      this.size = 0;
   }

   public boolean contains(K arg0_m5b4be2848e3fdd1e) {
      return this.getId(arg0_m5b4be2848e3fdd1e) != -1;
   }

   @Nullable
   @Override
   public K byId(int arg0_m1e2435a37940908f) {
      return arg0_m1e2435a37940908f >= 0 && arg0_m1e2435a37940908f < this.byId.length ? this.byId[arg0_m1e2435a37940908f] : null;
   }

   private int findEmpty(int arg0_mf7476694934660b2) {
      for (int local2_1_mf7476694934660b2 = arg0_mf7476694934660b2; local2_1_mf7476694934660b2 < this.keys.length; local2_1_mf7476694934660b2++) {
         if (this.keys[local2_1_mf7476694934660b2] == EMPTY_SLOT) {
            return local2_1_mf7476694934660b2;
         }
      }

      for (int local2_4_mf7476694934660b2 = 0; local2_4_mf7476694934660b2 < arg0_mf7476694934660b2; local2_4_mf7476694934660b2++) {
         if (this.keys[local2_4_mf7476694934660b2] == EMPTY_SLOT) {
            return local2_4_mf7476694934660b2;
         }
      }

      throw new RuntimeException("Overflowed :(");
   }
}
