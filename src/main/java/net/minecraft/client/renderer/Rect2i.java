package net.minecraft.client.renderer;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class Rect2i {
   private int xPos;
   private int yPos;
   private int width;
   private int height;

   public void setPosition(int arg0_m4b13a5ebfa2540b3, int arg1_m4b13a5ebfa2540b3) {
      this.xPos = arg0_m4b13a5ebfa2540b3;
      this.yPos = arg1_m4b13a5ebfa2540b3;
   }

   public int getHeight() {
      return this.height;
   }

   public void setY(int arg0_mca58ce2c38bd4e03) {
      this.yPos = arg0_mca58ce2c38bd4e03;
   }

   public void setX(int arg0_m8822c122faf5ba3b) {
      this.xPos = arg0_m8822c122faf5ba3b;
   }

   public int getX() {
      return this.xPos;
   }

   public Rect2i(int arg0_m96b7599d6668d000, int arg1_m96b7599d6668d000, int arg2_m96b7599d6668d000, int arg3_m96b7599d6668d000) {
      this.xPos = arg0_m96b7599d6668d000;
      this.yPos = arg1_m96b7599d6668d000;
      this.width = arg2_m96b7599d6668d000;
      this.height = arg3_m96b7599d6668d000;
   }

   public void setHeight(int arg0_m7d2f6148896a143f) {
      this.height = arg0_m7d2f6148896a143f;
   }

   public boolean contains(int arg0_m0a08433db21a91d1, int arg1_m0a08433db21a91d1) {
      return arg0_m0a08433db21a91d1 >= this.xPos
         && arg0_m0a08433db21a91d1 <= this.xPos + this.width
         && arg1_m0a08433db21a91d1 >= this.yPos
         && arg1_m0a08433db21a91d1 <= this.yPos + this.height;
   }

   public void setWidth(int arg0_m4b4e7aefdc49853c) {
      this.width = arg0_m4b4e7aefdc49853c;
   }

   public int getY() {
      return this.yPos;
   }

   public Rect2i intersect(Rect2i arg0_m51e65086f5e40619) {
      int local2_1_m51e65086f5e40619 = this.xPos;
      int local3_2_m51e65086f5e40619 = this.yPos;
      int local4_3_m51e65086f5e40619 = this.xPos + this.width;
      int local5_4_m51e65086f5e40619 = this.yPos + this.height;
      int local6_5_m51e65086f5e40619 = arg0_m51e65086f5e40619.getX();
      int local7_6_m51e65086f5e40619 = arg0_m51e65086f5e40619.getY();
      int local8_7_m51e65086f5e40619 = local6_5_m51e65086f5e40619 + arg0_m51e65086f5e40619.getWidth();
      int local9_8_m51e65086f5e40619 = local7_6_m51e65086f5e40619 + arg0_m51e65086f5e40619.getHeight();
      this.xPos = Math.max(local2_1_m51e65086f5e40619, local6_5_m51e65086f5e40619);
      this.yPos = Math.max(local3_2_m51e65086f5e40619, local7_6_m51e65086f5e40619);
      this.width = Math.max(0, Math.min(local4_3_m51e65086f5e40619, local8_7_m51e65086f5e40619) - this.xPos);
      this.height = Math.max(0, Math.min(local5_4_m51e65086f5e40619, local9_8_m51e65086f5e40619) - this.yPos);
      return this;
   }

   public int getWidth() {
      return this.width;
   }
}
