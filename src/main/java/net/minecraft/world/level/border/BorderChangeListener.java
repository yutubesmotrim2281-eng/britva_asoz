package net.minecraft.world.level.border;

public interface BorderChangeListener {
   void onBorderCenterSet(WorldBorder var1, double var2, double var4);

   void onBorderSizeLerping(WorldBorder var1, double var2, double var4, long var6);

   void onBorderSetDamageSafeZOne(WorldBorder var1, double var2);

   void onBorderSetWarningTime(WorldBorder var1, int var2);

   void onBorderSetWarningBlocks(WorldBorder var1, int var2);

   void onBorderSizeSet(WorldBorder var1, double var2);

   void onBorderSetDamagePerBlock(WorldBorder var1, double var2);

   class DelegateBorderChangeListener implements BorderChangeListener {
      private final WorldBorder worldBorder;

      public DelegateBorderChangeListener(WorldBorder arg0_mfedccc90eb8a5756) {
         this.worldBorder = arg0_mfedccc90eb8a5756;
      }

      @Override
      public void onBorderSetDamageSafeZOne(WorldBorder arg0_m8673ad7258186469, double arg1_m8673ad7258186469) {
         this.worldBorder.setDamageSafeZone(arg1_m8673ad7258186469);
      }

      @Override
      public void onBorderSizeSet(WorldBorder arg0_mc50b05102c27d229, double arg1_mc50b05102c27d229) {
         this.worldBorder.setSize(arg1_mc50b05102c27d229);
      }

      @Override
      public void onBorderSetDamagePerBlock(WorldBorder arg0_m39cc12386854fe5d, double arg1_m39cc12386854fe5d) {
         this.worldBorder.setDamagePerBlock(arg1_m39cc12386854fe5d);
      }

      @Override
      public void onBorderSizeLerping(
         WorldBorder arg0_mfaf856d789a1b2e9, double arg1_mfaf856d789a1b2e9, double arg2_mfaf856d789a1b2e9, long arg3_mfaf856d789a1b2e9
      ) {
         this.worldBorder.lerpSizeBetween(arg1_mfaf856d789a1b2e9, arg2_mfaf856d789a1b2e9, arg3_mfaf856d789a1b2e9);
      }

      @Override
      public void onBorderSetWarningBlocks(WorldBorder arg0_m489e9771aa158706, int arg1_m489e9771aa158706) {
         this.worldBorder.setWarningBlocks(arg1_m489e9771aa158706);
      }

      @Override
      public void onBorderSetWarningTime(WorldBorder arg0_m8d23fc4d73e9ccbe, int arg1_m8d23fc4d73e9ccbe) {
         this.worldBorder.setWarningTime(arg1_m8d23fc4d73e9ccbe);
      }

      @Override
      public void onBorderCenterSet(WorldBorder arg0_mfeb1c0ff9ecbacf0, double arg1_mfeb1c0ff9ecbacf0, double arg2_mfeb1c0ff9ecbacf0) {
         this.worldBorder.setCenter(arg1_mfeb1c0ff9ecbacf0, arg2_mfeb1c0ff9ecbacf0);
      }
   }
}
