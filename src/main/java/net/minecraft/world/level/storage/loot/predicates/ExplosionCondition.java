package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.MapCodec;
import java.util.Set;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public class ExplosionCondition implements LootItemCondition {
   private static final ExplosionCondition INSTANCE = new ExplosionCondition();
   public static final MapCodec<ExplosionCondition> CODEC = MapCodec.unit(INSTANCE);

   private ExplosionCondition() {
   }

   public boolean test(LootContext arg0_mc83c118a165ab8b7) {
      Float local2_1_mc83c118a165ab8b7 = arg0_mc83c118a165ab8b7.getOptionalParameter(LootContextParams.EXPLOSION_RADIUS);
      if (local2_1_mc83c118a165ab8b7 != null) {
         RandomSource local3_2_mc83c118a165ab8b7 = arg0_mc83c118a165ab8b7.getRandom();
         float local4_3_mc83c118a165ab8b7 = 1.0F / local2_1_mc83c118a165ab8b7;
         return local3_2_mc83c118a165ab8b7.nextFloat() <= local4_3_mc83c118a165ab8b7;
      } else {
         return true;
      }
   }

   public static LootItemCondition.Builder survivesExplosion() {
      return () -> INSTANCE;
   }

   @Override
   public LootItemConditionType getType() {
      return LootItemConditions.SURVIVES_EXPLOSION;
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return Set.of(LootContextParams.EXPLOSION_RADIUS);
   }
}
