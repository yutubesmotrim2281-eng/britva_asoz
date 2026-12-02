package net.minecraft.client.renderer;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ViewArea {
   protected final LevelRenderer levelRenderer;
   protected final Level level;
   protected int sectionGridSizeY;
   protected int sectionGridSizeX;
   protected int sectionGridSizeZ;
   private int viewDistance;
   private SectionPos cameraSectionPos;
   public SectionRenderDispatcher.RenderSection[] sections;

   public LevelHeightAccessor getLevelHeightAccessor() {
      return this.level;
   }

   protected void setViewDistance(int arg0_m740790d678766fd4) {
      int local2_1_m740790d678766fd4 = arg0_m740790d678766fd4 * 2 + 1;
      this.sectionGridSizeX = local2_1_m740790d678766fd4;
      this.sectionGridSizeY = this.level.getSectionsCount();
      this.sectionGridSizeZ = local2_1_m740790d678766fd4;
      this.viewDistance = arg0_m740790d678766fd4;
   }

   private boolean containsSection(int arg0_m65f2c612a1ca49d5, int arg1_m65f2c612a1ca49d5, int arg2_m65f2c612a1ca49d5) {
      if (arg1_m65f2c612a1ca49d5 >= this.level.getMinSectionY() && arg1_m65f2c612a1ca49d5 <= this.level.getMaxSectionY()) {
         return arg0_m65f2c612a1ca49d5 >= this.cameraSectionPos.x() - this.viewDistance
               && arg0_m65f2c612a1ca49d5 <= this.cameraSectionPos.x() + this.viewDistance
            ? arg2_m65f2c612a1ca49d5 >= this.cameraSectionPos.z() - this.viewDistance
               && arg2_m65f2c612a1ca49d5 <= this.cameraSectionPos.z() + this.viewDistance
            : false;
      } else {
         return false;
      }
   }

   public ViewArea(
      SectionRenderDispatcher arg0_m388afb40cca7aa69, Level arg1_m388afb40cca7aa69, int arg2_m388afb40cca7aa69, LevelRenderer arg3_m388afb40cca7aa69
   ) {
      this.levelRenderer = arg3_m388afb40cca7aa69;
      this.level = arg1_m388afb40cca7aa69;
      this.setViewDistance(arg2_m388afb40cca7aa69);
      this.createSections(arg0_m388afb40cca7aa69);
      this.cameraSectionPos = SectionPos.of(this.viewDistance + 1, 0, this.viewDistance + 1);
   }

   public void britvaMarkAllDirty() {
      for (SectionRenderDispatcher.RenderSection local4_2_m8088a0d41f0f51bc : this.sections) {
         if (local4_2_m8088a0d41f0f51bc != null) {
            local4_2_m8088a0d41f0f51bc.setDirty(false);
         }
      }
   }

   public void repositionCamera(SectionPos arg0_m70021fae6460f863) {
      for (int local2_1_m70021fae6460f863 = 0; local2_1_m70021fae6460f863 < this.sectionGridSizeX; local2_1_m70021fae6460f863++) {
         int local3_2_m70021fae6460f863 = arg0_m70021fae6460f863.x() - this.viewDistance;
         int local4_3_m70021fae6460f863 = local3_2_m70021fae6460f863
            + Math.floorMod(local2_1_m70021fae6460f863 - local3_2_m70021fae6460f863, this.sectionGridSizeX);

         for (int local5_4_m70021fae6460f863 = 0; local5_4_m70021fae6460f863 < this.sectionGridSizeZ; local5_4_m70021fae6460f863++) {
            int local6_5_m70021fae6460f863 = arg0_m70021fae6460f863.z() - this.viewDistance;
            int local7_6_m70021fae6460f863 = local6_5_m70021fae6460f863
               + Math.floorMod(local5_4_m70021fae6460f863 - local6_5_m70021fae6460f863, this.sectionGridSizeZ);

            for (int local8_7_m70021fae6460f863 = 0; local8_7_m70021fae6460f863 < this.sectionGridSizeY; local8_7_m70021fae6460f863++) {
               int local9_8_m70021fae6460f863 = this.level.getMinSectionY() + local8_7_m70021fae6460f863;
               SectionRenderDispatcher.RenderSection local10_9_m70021fae6460f863 = this.sections[this.getSectionIndex(
                  local2_1_m70021fae6460f863, local8_7_m70021fae6460f863, local5_4_m70021fae6460f863
               )];
               long local11_10_m70021fae6460f863 = local10_9_m70021fae6460f863.getSectionNode();
               if (local11_10_m70021fae6460f863 != SectionPos.asLong(local4_3_m70021fae6460f863, local9_8_m70021fae6460f863, local7_6_m70021fae6460f863)) {
                  local10_9_m70021fae6460f863.setSectionNode(
                     SectionPos.asLong(local4_3_m70021fae6460f863, local9_8_m70021fae6460f863, local7_6_m70021fae6460f863)
                  );
               }
            }
         }
      }

      this.cameraSectionPos = arg0_m70021fae6460f863;
      this.levelRenderer.getSectionOcclusionGraph().invalidate();
   }

   private int getSectionIndex(int arg0_mbde274bfbef03828, int arg1_mbde274bfbef03828, int arg2_mbde274bfbef03828) {
      return (arg2_mbde274bfbef03828 * this.sectionGridSizeY + arg1_mbde274bfbef03828) * this.sectionGridSizeX + arg0_mbde274bfbef03828;
   }

   protected void createSections(SectionRenderDispatcher arg0_m3976fc07670a48b6) {
      if (!Minecraft.getInstance().isSameThread()) {
         throw new IllegalStateException("createSections called from wrong thread: " + Thread.currentThread().getName());
      }

      int local2_2_m3976fc07670a48b6 = this.sectionGridSizeX * this.sectionGridSizeY * this.sectionGridSizeZ;
      this.sections = new SectionRenderDispatcher.RenderSection[local2_2_m3976fc07670a48b6];

      for (int local3_3_m3976fc07670a48b6 = 0; local3_3_m3976fc07670a48b6 < this.sectionGridSizeX; local3_3_m3976fc07670a48b6++) {
         for (int local4_4_m3976fc07670a48b6 = 0; local4_4_m3976fc07670a48b6 < this.sectionGridSizeY; local4_4_m3976fc07670a48b6++) {
            for (int local5_5_m3976fc07670a48b6 = 0; local5_5_m3976fc07670a48b6 < this.sectionGridSizeZ; local5_5_m3976fc07670a48b6++) {
               int local6_6_m3976fc07670a48b6 = this.getSectionIndex(local3_3_m3976fc07670a48b6, local4_4_m3976fc07670a48b6, local5_5_m3976fc07670a48b6);
               this.sections[local6_6_m3976fc07670a48b6] = arg0_m3976fc07670a48b6.new RenderSection(
                  local6_6_m3976fc07670a48b6,
                  SectionPos.asLong(local3_3_m3976fc07670a48b6, local4_4_m3976fc07670a48b6 + this.level.getMinSectionY(), local5_5_m3976fc07670a48b6)
               );
            }
         }
      }
   }

   @Nullable
   protected SectionRenderDispatcher.RenderSection getRenderSectionAt(BlockPos arg0_m3bc6880bd0028dc3) {
      return this.getRenderSection(SectionPos.asLong(arg0_m3bc6880bd0028dc3));
   }

   public void releaseAllBuffers() {
      for (SectionRenderDispatcher.RenderSection local4_2_m9af41b61e05cdded : this.sections) {
         local4_2_m9af41b61e05cdded.releaseBuffers();
      }
   }

   public int getViewDistance() {
      return this.viewDistance;
   }

   @Nullable
   private SectionRenderDispatcher.RenderSection getRenderSection(int arg0_m8a387b0c4ad1752f, int arg1_m8a387b0c4ad1752f, int arg2_m8a387b0c4ad1752f) {
      if (!this.containsSection(arg0_m8a387b0c4ad1752f, arg1_m8a387b0c4ad1752f, arg2_m8a387b0c4ad1752f)) {
         return null;
      }

      int local4_2_m8a387b0c4ad1752f = arg1_m8a387b0c4ad1752f - this.level.getMinSectionY();
      int local5_3_m8a387b0c4ad1752f = Math.floorMod(arg0_m8a387b0c4ad1752f, this.sectionGridSizeX);
      int local6_4_m8a387b0c4ad1752f = Math.floorMod(arg2_m8a387b0c4ad1752f, this.sectionGridSizeZ);
      return this.sections[this.getSectionIndex(local5_3_m8a387b0c4ad1752f, local4_2_m8a387b0c4ad1752f, local6_4_m8a387b0c4ad1752f)];
   }

   public SectionPos getCameraSectionPos() {
      return this.cameraSectionPos;
   }

   public void setDirty(int arg0_m4bf1695a098ae18c, int arg1_m4bf1695a098ae18c, int arg2_m4bf1695a098ae18c, boolean arg3_m4bf1695a098ae18c) {
      SectionRenderDispatcher.RenderSection local5_1_m4bf1695a098ae18c = this.getRenderSection(
         arg0_m4bf1695a098ae18c, arg1_m4bf1695a098ae18c, arg2_m4bf1695a098ae18c
      );
      if (local5_1_m4bf1695a098ae18c != null) {
         local5_1_m4bf1695a098ae18c.setDirty(arg3_m4bf1695a098ae18c);
      }
   }

   @Nullable
   protected SectionRenderDispatcher.RenderSection getRenderSection(long arg0_md1ba3e9acd7cbf0c) {
      int local3_1_md1ba3e9acd7cbf0c = SectionPos.x(arg0_md1ba3e9acd7cbf0c);
      int local4_2_md1ba3e9acd7cbf0c = SectionPos.y(arg0_md1ba3e9acd7cbf0c);
      int local5_3_md1ba3e9acd7cbf0c = SectionPos.z(arg0_md1ba3e9acd7cbf0c);
      return this.getRenderSection(local3_1_md1ba3e9acd7cbf0c, local4_2_md1ba3e9acd7cbf0c, local5_3_md1ba3e9acd7cbf0c);
   }
}
