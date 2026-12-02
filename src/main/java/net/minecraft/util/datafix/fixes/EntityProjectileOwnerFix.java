package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.OptionalDynamic;
import java.util.Arrays;
import java.util.function.Function;

public class EntityProjectileOwnerFix extends DataFix {
   private Dynamic<?> updateItemPotion(Dynamic<?> arg0_md414886819ceae78) {
      OptionalDynamic<?> local2_1_md414886819ceae78 = arg0_md414886819ceae78.get("Potion");
      return arg0_md414886819ceae78.set("Item", local2_1_md414886819ceae78.orElseEmptyMap()).remove("Potion");
   }

   private Dynamic<?> updateOwnerArrow(Dynamic<?> arg0_m756fab3d841abc62) {
      long local2_1_m756fab3d841abc62 = arg0_m756fab3d841abc62.get("OwnerUUIDMost").asLong(0L);
      long local4_2_m756fab3d841abc62 = arg0_m756fab3d841abc62.get("OwnerUUIDLeast").asLong(0L);
      return this.setUUID(arg0_m756fab3d841abc62, local2_1_m756fab3d841abc62, local4_2_m756fab3d841abc62).remove("OwnerUUIDMost").remove("OwnerUUIDLeast");
   }

   private static int[] createUUIDArray(long arg0_m48b260383ad686be, long arg1_m48b260383ad686be) {
      return new int[]{(int)(arg0_m48b260383ad686be >> 32), (int)arg0_m48b260383ad686be, (int)(arg1_m48b260383ad686be >> 32), (int)arg1_m48b260383ad686be};
   }

   private Dynamic<?> setUUID(Dynamic<?> arg0_mae06f2b08575bed1, long arg1_mae06f2b08575bed1, long arg2_mae06f2b08575bed1) {
      String local6_1_mae06f2b08575bed1 = "OwnerUUID";
      return arg1_mae06f2b08575bed1 != 0L && arg2_mae06f2b08575bed1 != 0L
         ? arg0_mae06f2b08575bed1.set(
            "OwnerUUID", arg0_mae06f2b08575bed1.createIntList(Arrays.stream(createUUIDArray(arg1_mae06f2b08575bed1, arg2_mae06f2b08575bed1)))
         )
         : arg0_mae06f2b08575bed1;
   }

   private Dynamic<?> updateOwnerLlamaSpit(Dynamic<?> arg0_maead2592540ec55d) {
      OptionalDynamic<?> local2_1_maead2592540ec55d = arg0_maead2592540ec55d.get("Owner");
      long local3_2_maead2592540ec55d = local2_1_maead2592540ec55d.get("OwnerUUIDMost").asLong(0L);
      long local5_3_maead2592540ec55d = local2_1_maead2592540ec55d.get("OwnerUUIDLeast").asLong(0L);
      return this.setUUID(arg0_maead2592540ec55d, local3_2_maead2592540ec55d, local5_3_maead2592540ec55d).remove("Owner");
   }

   private Dynamic<?> updateOwnerThrowable(Dynamic<?> arg0_mfdd87d605c0d35e9) {
      String local2_1_mfdd87d605c0d35e9 = "owner";
      OptionalDynamic<?> local3_2_mfdd87d605c0d35e9 = arg0_mfdd87d605c0d35e9.get("owner");
      long local4_3_mfdd87d605c0d35e9 = local3_2_mfdd87d605c0d35e9.get("M").asLong(0L);
      long local6_4_mfdd87d605c0d35e9 = local3_2_mfdd87d605c0d35e9.get("L").asLong(0L);
      return this.setUUID(arg0_mfdd87d605c0d35e9, local4_3_mfdd87d605c0d35e9, local6_4_mfdd87d605c0d35e9).remove("owner");
   }

   private Typed<?> updateProjectiles(Typed<?> arg0_m65fd99a0b981fbf2) {
      arg0_m65fd99a0b981fbf2 = this.updateEntity(arg0_m65fd99a0b981fbf2, "minecraft:egg", this::updateOwnerThrowable);
      arg0_m65fd99a0b981fbf2 = this.updateEntity(arg0_m65fd99a0b981fbf2, "minecraft:ender_pearl", this::updateOwnerThrowable);
      arg0_m65fd99a0b981fbf2 = this.updateEntity(arg0_m65fd99a0b981fbf2, "minecraft:experience_bottle", this::updateOwnerThrowable);
      arg0_m65fd99a0b981fbf2 = this.updateEntity(arg0_m65fd99a0b981fbf2, "minecraft:snowball", this::updateOwnerThrowable);
      arg0_m65fd99a0b981fbf2 = this.updateEntity(arg0_m65fd99a0b981fbf2, "minecraft:potion", this::updateOwnerThrowable);
      arg0_m65fd99a0b981fbf2 = this.updateEntity(arg0_m65fd99a0b981fbf2, "minecraft:potion", this::updateItemPotion);
      arg0_m65fd99a0b981fbf2 = this.updateEntity(arg0_m65fd99a0b981fbf2, "minecraft:llama_spit", this::updateOwnerLlamaSpit);
      arg0_m65fd99a0b981fbf2 = this.updateEntity(arg0_m65fd99a0b981fbf2, "minecraft:arrow", this::updateOwnerArrow);
      arg0_m65fd99a0b981fbf2 = this.updateEntity(arg0_m65fd99a0b981fbf2, "minecraft:spectral_arrow", this::updateOwnerArrow);
      return this.updateEntity(arg0_m65fd99a0b981fbf2, "minecraft:trident", this::updateOwnerArrow);
   }

   public EntityProjectileOwnerFix(Schema arg0_mc2193d4ffe8d4b8b) {
      super(arg0_mc2193d4ffe8d4b8b, false);
   }

   private Typed<?> updateEntity(Typed<?> arg0_m4c20e496f95b50d4, String arg1_m4c20e496f95b50d4, Function<Dynamic<?>, Dynamic<?>> arg2_m4c20e496f95b50d4) {
      Type<?> local4_1_m4c20e496f95b50d4 = this.getInputSchema().getChoiceType(References.ENTITY, arg1_m4c20e496f95b50d4);
      Type<?> local5_2_m4c20e496f95b50d4 = this.getOutputSchema().getChoiceType(References.ENTITY, arg1_m4c20e496f95b50d4);
      return arg0_m4c20e496f95b50d4.updateTyped(
         DSL.namedChoice(arg1_m4c20e496f95b50d4, local4_1_m4c20e496f95b50d4),
         local5_2_m4c20e496f95b50d4,
         arg1_mc90a2c8e395d6dfb -> arg1_mc90a2c8e395d6dfb.update(DSL.remainderFinder(), arg2_m4c20e496f95b50d4)
      );
   }

   @Override
   protected TypeRewriteRule makeRule() {
      Schema local1_1_m7484c1c6159ca595 = this.getInputSchema();
      return this.fixTypeEverywhereTyped("EntityProjectileOwner", local1_1_m7484c1c6159ca595.getType(References.ENTITY), this::updateProjectiles);
   }
}
