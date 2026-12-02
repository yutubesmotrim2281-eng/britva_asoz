package net.minecraft.world.effect;

public class InstantenousMobEffect extends MobEffect {
   @Override
   public boolean isInstantenous() {
      return true;
   }

   public InstantenousMobEffect(MobEffectCategory arg0_mf78bb1a1b18aad2a, int arg1_mf78bb1a1b18aad2a) {
      super(arg0_mf78bb1a1b18aad2a, arg1_mf78bb1a1b18aad2a);
   }

   @Override
   public boolean shouldApplyEffectTickThisTick(int arg0_m21f342ed92a225aa, int arg1_m21f342ed92a225aa) {
      return arg0_m21f342ed92a225aa >= 1;
   }
}
