package net.minecraft.client.resources.sounds;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SimpleSoundInstance extends AbstractSoundInstance {
   public static SimpleSoundInstance forMusic(SoundEvent arg0_mf450c7530416b8c8) {
      return new SimpleSoundInstance(
         arg0_mf450c7530416b8c8.location(),
         SoundSource.MUSIC,
         1.0F,
         1.0F,
         SoundInstance.createUnseededRandom(),
         false,
         0,
         SoundInstance.Attenuation.NONE,
         0.0,
         0.0,
         0.0,
         true
      );
   }

   public static SimpleSoundInstance forAmbientAddition(SoundEvent arg0_mb99f033c2a92dc21) {
      return forLocalAmbience(arg0_mb99f033c2a92dc21, 1.0F, 1.0F);
   }

   public static SimpleSoundInstance forUI(Holder<SoundEvent> arg0_mad8259e01d546b9c, float arg1_mad8259e01d546b9c) {
      return forUI(arg0_mad8259e01d546b9c.value(), arg1_mad8259e01d546b9c);
   }

   private SimpleSoundInstance(
      SoundEvent arg0_m5abdcb897273c4ff,
      SoundSource arg1_m5abdcb897273c4ff,
      float arg2_m5abdcb897273c4ff,
      float arg3_m5abdcb897273c4ff,
      RandomSource arg4_m5abdcb897273c4ff,
      boolean arg5_m5abdcb897273c4ff,
      int arg6_m5abdcb897273c4ff,
      SoundInstance.Attenuation arg7_m5abdcb897273c4ff,
      double arg8_m5abdcb897273c4ff,
      double arg9_m5abdcb897273c4ff,
      double arg10_m5abdcb897273c4ff
   ) {
      this(
         arg0_m5abdcb897273c4ff.location(),
         arg1_m5abdcb897273c4ff,
         arg2_m5abdcb897273c4ff,
         arg3_m5abdcb897273c4ff,
         arg4_m5abdcb897273c4ff,
         arg5_m5abdcb897273c4ff,
         arg6_m5abdcb897273c4ff,
         arg7_m5abdcb897273c4ff,
         arg8_m5abdcb897273c4ff,
         arg9_m5abdcb897273c4ff,
         arg10_m5abdcb897273c4ff,
         false
      );
   }

   public static SimpleSoundInstance forLocalAmbience(SoundEvent arg0_md641f86834a308cc, float arg1_md641f86834a308cc, float arg2_md641f86834a308cc) {
      return new SimpleSoundInstance(
         arg0_md641f86834a308cc.location(),
         SoundSource.AMBIENT,
         arg2_md641f86834a308cc,
         arg1_md641f86834a308cc,
         SoundInstance.createUnseededRandom(),
         false,
         0,
         SoundInstance.Attenuation.NONE,
         0.0,
         0.0,
         0.0,
         true
      );
   }

   public SimpleSoundInstance(
      SoundEvent arg0_m08617cd6545dce2a,
      SoundSource arg1_m08617cd6545dce2a,
      float arg2_m08617cd6545dce2a,
      float arg3_m08617cd6545dce2a,
      RandomSource arg4_m08617cd6545dce2a,
      double arg5_m08617cd6545dce2a,
      double arg6_m08617cd6545dce2a,
      double arg7_m08617cd6545dce2a
   ) {
      this(
         arg0_m08617cd6545dce2a,
         arg1_m08617cd6545dce2a,
         arg2_m08617cd6545dce2a,
         arg3_m08617cd6545dce2a,
         arg4_m08617cd6545dce2a,
         false,
         0,
         SoundInstance.Attenuation.LINEAR,
         arg5_m08617cd6545dce2a,
         arg6_m08617cd6545dce2a,
         arg7_m08617cd6545dce2a
      );
   }

   public static SimpleSoundInstance forJukeboxSong(SoundEvent arg0_me962dcb4ec3a6bbc, Vec3 arg1_me962dcb4ec3a6bbc) {
      return new SimpleSoundInstance(
         arg0_me962dcb4ec3a6bbc,
         SoundSource.RECORDS,
         4.0F,
         1.0F,
         SoundInstance.createUnseededRandom(),
         false,
         0,
         SoundInstance.Attenuation.LINEAR,
         arg1_me962dcb4ec3a6bbc.x,
         arg1_me962dcb4ec3a6bbc.y,
         arg1_me962dcb4ec3a6bbc.z
      );
   }

   public static SimpleSoundInstance forAmbientMood(
      SoundEvent arg0_m6983964f1dcf5ff3,
      RandomSource arg1_m6983964f1dcf5ff3,
      double arg2_m6983964f1dcf5ff3,
      double arg3_m6983964f1dcf5ff3,
      double arg4_m6983964f1dcf5ff3
   ) {
      return new SimpleSoundInstance(
         arg0_m6983964f1dcf5ff3,
         SoundSource.AMBIENT,
         1.0F,
         1.0F,
         arg1_m6983964f1dcf5ff3,
         false,
         0,
         SoundInstance.Attenuation.LINEAR,
         arg2_m6983964f1dcf5ff3,
         arg3_m6983964f1dcf5ff3,
         arg4_m6983964f1dcf5ff3
      );
   }

   public SimpleSoundInstance(
      SoundEvent arg0_m5be2d875dfbcae48,
      SoundSource arg1_m5be2d875dfbcae48,
      float arg2_m5be2d875dfbcae48,
      float arg3_m5be2d875dfbcae48,
      RandomSource arg4_m5be2d875dfbcae48,
      BlockPos arg5_m5be2d875dfbcae48
   ) {
      this(
         arg0_m5be2d875dfbcae48,
         arg1_m5be2d875dfbcae48,
         arg2_m5be2d875dfbcae48,
         arg3_m5be2d875dfbcae48,
         arg4_m5be2d875dfbcae48,
         arg5_m5be2d875dfbcae48.getX() + 0.5,
         arg5_m5be2d875dfbcae48.getY() + 0.5,
         arg5_m5be2d875dfbcae48.getZ() + 0.5
      );
   }

   public SimpleSoundInstance(
      ResourceLocation arg0_mc69f219088086c36,
      SoundSource arg1_mc69f219088086c36,
      float arg2_mc69f219088086c36,
      float arg3_mc69f219088086c36,
      RandomSource arg4_mc69f219088086c36,
      boolean arg5_mc69f219088086c36,
      int arg6_mc69f219088086c36,
      SoundInstance.Attenuation arg7_mc69f219088086c36,
      double arg8_mc69f219088086c36,
      double arg9_mc69f219088086c36,
      double arg10_mc69f219088086c36,
      boolean arg11_mc69f219088086c36
   ) {
      super(arg0_mc69f219088086c36, arg1_mc69f219088086c36, arg4_mc69f219088086c36);
      this.volume = arg2_mc69f219088086c36;
      this.pitch = arg3_mc69f219088086c36;
      this.x = arg8_mc69f219088086c36;
      this.y = arg9_mc69f219088086c36;
      this.z = arg10_mc69f219088086c36;
      this.looping = arg5_mc69f219088086c36;
      this.delay = arg6_mc69f219088086c36;
      this.attenuation = arg7_mc69f219088086c36;
      this.relative = arg11_mc69f219088086c36;
   }

   public static SimpleSoundInstance forUI(SoundEvent arg0_me40d8b56f6881ff7, float arg1_me40d8b56f6881ff7) {
      return forUI(arg0_me40d8b56f6881ff7, arg1_me40d8b56f6881ff7, 0.25F);
   }

   public static SimpleSoundInstance forUI(SoundEvent arg0_m236b15dbc3578c60, float arg1_m236b15dbc3578c60, float arg2_m236b15dbc3578c60) {
      return new SimpleSoundInstance(
         arg0_m236b15dbc3578c60.location(),
         SoundSource.MASTER,
         arg2_m236b15dbc3578c60,
         arg1_m236b15dbc3578c60,
         SoundInstance.createUnseededRandom(),
         false,
         0,
         SoundInstance.Attenuation.NONE,
         0.0,
         0.0,
         0.0,
         true
      );
   }
}
