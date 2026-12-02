package net.minecraft.client.gui.layouts;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.mojang.math.Divisor;

@OnlyIn(Dist.CLIENT)
public class EqualSpacingLayout extends AbstractLayout {
   private final EqualSpacingLayout.Orientation orientation;
   private final List<EqualSpacingLayout.ChildContainer> children = new ArrayList<>();
   private final LayoutSettings defaultChildLayoutSettings = LayoutSettings.defaults();

   public EqualSpacingLayout(int arg0_m0dc65c3db023544d, int arg1_m0dc65c3db023544d, EqualSpacingLayout.Orientation arg2_m0dc65c3db023544d) {
      this(0, 0, arg0_m0dc65c3db023544d, arg1_m0dc65c3db023544d, arg2_m0dc65c3db023544d);
   }

   public <T extends LayoutElement> T addChild(T arg0_mf3f994ee67d71260, Consumer<LayoutSettings> arg1_mf3f994ee67d71260) {
      return this.addChild(arg0_mf3f994ee67d71260, Util.make(this.newChildLayoutSettings(), arg1_mf3f994ee67d71260));
   }

   public <T extends LayoutElement> T addChild(T arg0_m0e3ff4eb041ee8e5) {
      return this.addChild(arg0_m0e3ff4eb041ee8e5, this.newChildLayoutSettings());
   }

   public <T extends LayoutElement> T addChild(T arg0_m40c24f146fbaa8a3, LayoutSettings arg1_m40c24f146fbaa8a3) {
      this.children.add(new EqualSpacingLayout.ChildContainer(arg0_m40c24f146fbaa8a3, arg1_m40c24f146fbaa8a3));
      return arg0_m40c24f146fbaa8a3;
   }

   public EqualSpacingLayout(
      int arg0_m716a570586f99475,
      int arg1_m716a570586f99475,
      int arg2_m716a570586f99475,
      int arg3_m716a570586f99475,
      EqualSpacingLayout.Orientation arg4_m716a570586f99475
   ) {
      super(arg0_m716a570586f99475, arg1_m716a570586f99475, arg2_m716a570586f99475, arg3_m716a570586f99475);
      this.orientation = arg4_m716a570586f99475;
   }

   public LayoutSettings defaultChildLayoutSetting() {
      return this.defaultChildLayoutSettings;
   }

   public LayoutSettings newChildLayoutSettings() {
      return this.defaultChildLayoutSettings.copy();
   }

   @Override
   public void arrangeElements() {
      super.arrangeElements();
      if (!this.children.isEmpty()) {
         int local1_1_m035446cfb5437edb = 0;
         int local2_2_m035446cfb5437edb = this.orientation.getSecondaryLength(this);

         for (EqualSpacingLayout.ChildContainer local4_4_m035446cfb5437edb : this.children) {
            local1_1_m035446cfb5437edb += this.orientation.getPrimaryLength(local4_4_m035446cfb5437edb);
            local2_2_m035446cfb5437edb = Math.max(local2_2_m035446cfb5437edb, this.orientation.getSecondaryLength(local4_4_m035446cfb5437edb));
         }

         int local3_7_m035446cfb5437edb = this.orientation.getPrimaryLength(this) - local1_1_m035446cfb5437edb;
         int local4_8_m035446cfb5437edb = this.orientation.getPrimaryPosition(this);
         Iterator<EqualSpacingLayout.ChildContainer> local5_9_m035446cfb5437edb = this.children.iterator();
         EqualSpacingLayout.ChildContainer local6_10_m035446cfb5437edb = local5_9_m035446cfb5437edb.next();
         this.orientation.setPrimaryPosition(local6_10_m035446cfb5437edb, local4_8_m035446cfb5437edb);
         local4_8_m035446cfb5437edb += this.orientation.getPrimaryLength(local6_10_m035446cfb5437edb);
         if (this.children.size() >= 2) {
            com.mojang.math.Divisor local7_11_m035446cfb5437edb = new com.mojang.math.Divisor(local3_7_m035446cfb5437edb, this.children.size() - 1);

            while (local7_11_m035446cfb5437edb.hasNext()) {
               local4_8_m035446cfb5437edb += local7_11_m035446cfb5437edb.nextInt();
               EqualSpacingLayout.ChildContainer local8_12_m035446cfb5437edb = local5_9_m035446cfb5437edb.next();
               this.orientation.setPrimaryPosition(local8_12_m035446cfb5437edb, local4_8_m035446cfb5437edb);
               local4_8_m035446cfb5437edb += this.orientation.getPrimaryLength(local8_12_m035446cfb5437edb);
            }
         }

         int local7_15_m035446cfb5437edb = this.orientation.getSecondaryPosition(this);

         for (EqualSpacingLayout.ChildContainer local9_17_m035446cfb5437edb : this.children) {
            this.orientation.setSecondaryPosition(local9_17_m035446cfb5437edb, local7_15_m035446cfb5437edb, local2_2_m035446cfb5437edb);
         }

         switch (this.orientation) {
            case HORIZONTAL:
               this.height = local2_2_m035446cfb5437edb;
               break;
            case VERTICAL:
               this.width = local2_2_m035446cfb5437edb;
         }
      }
   }

   @Override
   public void visitChildren(Consumer<LayoutElement> arg0_m4eca103077409248) {
      this.children.forEach(arg1_m458d524ddfc5ac6f -> arg0_m4eca103077409248.accept(arg1_m458d524ddfc5ac6f.child));
   }

   @OnlyIn(Dist.CLIENT)
   static class ChildContainer extends AbstractLayout.AbstractChildWrapper {
      protected ChildContainer(LayoutElement var1, LayoutSettings var2) {
         super(var1, var2);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public enum Orientation {
      HORIZONTAL,
      VERTICAL;

      int getPrimaryLength(LayoutElement arg0_mda009d415e870bfe) {
         return switch (this) {
            case HORIZONTAL -> arg0_mda009d415e870bfe.getWidth();
            case VERTICAL -> arg0_mda009d415e870bfe.getHeight();
         };
      }

      int getPrimaryLength(EqualSpacingLayout.ChildContainer arg0_m5f8c33f51ff199fb) {
         return switch (this) {
            case HORIZONTAL -> arg0_m5f8c33f51ff199fb.getWidth();
            case VERTICAL -> arg0_m5f8c33f51ff199fb.getHeight();
         };
      }

      int getSecondaryLength(LayoutElement arg0_mbbe5c95a57b0280c) {
         return switch (this) {
            case HORIZONTAL -> arg0_mbbe5c95a57b0280c.getHeight();
            case VERTICAL -> arg0_mbbe5c95a57b0280c.getWidth();
         };
      }

      int getSecondaryLength(EqualSpacingLayout.ChildContainer arg0_m5142a823edc6a2eb) {
         return switch (this) {
            case HORIZONTAL -> arg0_m5142a823edc6a2eb.getHeight();
            case VERTICAL -> arg0_m5142a823edc6a2eb.getWidth();
         };
      }

      void setPrimaryPosition(EqualSpacingLayout.ChildContainer arg0_m8f825e469463f256, int arg1_m8f825e469463f256) {
         switch (this) {
            case HORIZONTAL:
               arg0_m8f825e469463f256.setX(arg1_m8f825e469463f256, arg0_m8f825e469463f256.getWidth());
               break;
            case VERTICAL:
               arg0_m8f825e469463f256.setY(arg1_m8f825e469463f256, arg0_m8f825e469463f256.getHeight());
         }
      }

      void setSecondaryPosition(EqualSpacingLayout.ChildContainer arg0_m9aef709d31fbfd8f, int arg1_m9aef709d31fbfd8f, int arg2_m9aef709d31fbfd8f) {
         switch (this) {
            case HORIZONTAL:
               arg0_m9aef709d31fbfd8f.setY(arg1_m9aef709d31fbfd8f, arg2_m9aef709d31fbfd8f);
               break;
            case VERTICAL:
               arg0_m9aef709d31fbfd8f.setX(arg1_m9aef709d31fbfd8f, arg2_m9aef709d31fbfd8f);
         }
      }

      int getPrimaryPosition(LayoutElement arg0_m7e11b6cd026b1e06) {
         return switch (this) {
            case HORIZONTAL -> arg0_m7e11b6cd026b1e06.getX();
            case VERTICAL -> arg0_m7e11b6cd026b1e06.getY();
         };
      }

      int getSecondaryPosition(LayoutElement arg0_m149f184636758912) {
         return switch (this) {
            case HORIZONTAL -> arg0_m149f184636758912.getY();
            case VERTICAL -> arg0_m149f184636758912.getX();
         };
      }
   }
}
