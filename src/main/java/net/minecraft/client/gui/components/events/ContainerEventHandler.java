package net.minecraft.client.gui.components.events;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Vector2i;

@OnlyIn(Dist.CLIENT)
public interface ContainerEventHandler extends GuiEventListener {
   @Nullable
   @Override
   default ComponentPath nextFocusPath(FocusNavigationEvent arg0_m5184e842636aa59b) {
      GuiEventListener local2_1_m5184e842636aa59b = this.getFocused();
      if (local2_1_m5184e842636aa59b != null) {
         ComponentPath local3_2_m5184e842636aa59b = local2_1_m5184e842636aa59b.nextFocusPath(arg0_m5184e842636aa59b);
         if (local3_2_m5184e842636aa59b != null) {
            return ComponentPath.path(this, local3_2_m5184e842636aa59b);
         }
      }

      if (arg0_m5184e842636aa59b instanceof FocusNavigationEvent.TabNavigation local3_4_m5184e842636aa59b) {
         return this.handleTabNavigation(local3_4_m5184e842636aa59b);
      } else {
         return arg0_m5184e842636aa59b instanceof FocusNavigationEvent.ArrowNavigation local4_6_m5184e842636aa59b
            ? this.handleArrowNavigation(local4_6_m5184e842636aa59b)
            : null;
      }
   }

   boolean isDragging();

   @Override
   default boolean keyReleased(int arg0_m41c289232fc95cdf, int arg1_m41c289232fc95cdf, int arg2_m41c289232fc95cdf) {
      return this.getFocused() != null && this.getFocused().keyReleased(arg0_m41c289232fc95cdf, arg1_m41c289232fc95cdf, arg2_m41c289232fc95cdf);
   }

   @Nullable
   private ComponentPath nextFocusPathVaguelyInDirection(
      ScreenRectangle arg0_mf49704b3aa052da2,
      ScreenDirection arg1_mf49704b3aa052da2,
      @Nullable GuiEventListener arg2_mf49704b3aa052da2,
      FocusNavigationEvent arg3_mf49704b3aa052da2
   ) {
      ScreenAxis local5_1_mf49704b3aa052da2 = arg1_mf49704b3aa052da2.getAxis();
      ScreenAxis local6_2_mf49704b3aa052da2 = local5_1_mf49704b3aa052da2.orthogonal();
      List<Pair<GuiEventListener, Long>> local7_3_mf49704b3aa052da2 = new ArrayList<>();
      ScreenPosition local8_4_mf49704b3aa052da2 = ScreenPosition.of(
         local5_1_mf49704b3aa052da2,
         arg0_mf49704b3aa052da2.getBoundInDirection(arg1_mf49704b3aa052da2),
         arg0_mf49704b3aa052da2.getCenterInAxis(local6_2_mf49704b3aa052da2)
      );

      for (GuiEventListener local10_6_mf49704b3aa052da2 : this.children()) {
         if (local10_6_mf49704b3aa052da2 != arg2_mf49704b3aa052da2) {
            ScreenRectangle local11_7_mf49704b3aa052da2 = local10_6_mf49704b3aa052da2.getRectangle();
            ScreenPosition local12_8_mf49704b3aa052da2 = ScreenPosition.of(
               local5_1_mf49704b3aa052da2,
               local11_7_mf49704b3aa052da2.getBoundInDirection(arg1_mf49704b3aa052da2.getOpposite()),
               local11_7_mf49704b3aa052da2.getCenterInAxis(local6_2_mf49704b3aa052da2)
            );
            if (arg1_mf49704b3aa052da2.isAfter(
               local12_8_mf49704b3aa052da2.getCoordinate(local5_1_mf49704b3aa052da2), local8_4_mf49704b3aa052da2.getCoordinate(local5_1_mf49704b3aa052da2)
            )) {
               long local13_9_mf49704b3aa052da2 = Vector2i.distanceSquared(
                  local8_4_mf49704b3aa052da2.x(), local8_4_mf49704b3aa052da2.y(), local12_8_mf49704b3aa052da2.x(), local12_8_mf49704b3aa052da2.y()
               );
               local7_3_mf49704b3aa052da2.add(Pair.of(local10_6_mf49704b3aa052da2, local13_9_mf49704b3aa052da2));
            }
         }
      }

      local7_3_mf49704b3aa052da2.sort(Comparator.comparingDouble(Pair::getSecond));

      for (Pair<GuiEventListener, Long> local10_13_mf49704b3aa052da2 : local7_3_mf49704b3aa052da2) {
         ComponentPath local11_14_mf49704b3aa052da2 = local10_13_mf49704b3aa052da2.getFirst().nextFocusPath(arg3_mf49704b3aa052da2);
         if (local11_14_mf49704b3aa052da2 != null) {
            return local11_14_mf49704b3aa052da2;
         }
      }

      return null;
   }

   @Nullable
   private ComponentPath handleArrowNavigation(FocusNavigationEvent.ArrowNavigation arg0_mda113e3fdada5b1b) {
      GuiEventListener local2_1_mda113e3fdada5b1b = this.getFocused();
      if (local2_1_mda113e3fdada5b1b == null) {
         ScreenDirection local3_2_mda113e3fdada5b1b = arg0_mda113e3fdada5b1b.direction();
         ScreenRectangle local4_3_mda113e3fdada5b1b = this.getBorderForArrowNavigation(local3_2_mda113e3fdada5b1b.getOpposite());
         return ComponentPath.path(this, this.nextFocusPathInDirection(local4_3_mda113e3fdada5b1b, local3_2_mda113e3fdada5b1b, null, arg0_mda113e3fdada5b1b));
      } else {
         ScreenRectangle local3_5_mda113e3fdada5b1b = local2_1_mda113e3fdada5b1b.getRectangle();
         return ComponentPath.path(
            this,
            this.nextFocusPathInDirection(local3_5_mda113e3fdada5b1b, arg0_mda113e3fdada5b1b.direction(), local2_1_mda113e3fdada5b1b, arg0_mda113e3fdada5b1b)
         );
      }
   }

   @Override
   default boolean mouseClicked(double arg0_m3282556900f8abc5, double arg1_m3282556900f8abc5, int arg2_m3282556900f8abc5) {
      Optional<GuiEventListener> local6_1_m3282556900f8abc5 = this.getChildAt(arg0_m3282556900f8abc5, arg1_m3282556900f8abc5);
      if (local6_1_m3282556900f8abc5.isEmpty()) {
         return false;
      }

      GuiEventListener local7_3_m3282556900f8abc5 = local6_1_m3282556900f8abc5.get();
      if (local7_3_m3282556900f8abc5.mouseClicked(arg0_m3282556900f8abc5, arg1_m3282556900f8abc5, arg2_m3282556900f8abc5)) {
         this.setFocused(local7_3_m3282556900f8abc5);
         if (arg2_m3282556900f8abc5 == 0) {
            this.setDragging(true);
         }
      }

      return true;
   }

   @Nullable
   private ComponentPath nextFocusPathInDirection(
      ScreenRectangle arg0_m11361b2dc1ac888c,
      ScreenDirection arg1_m11361b2dc1ac888c,
      @Nullable GuiEventListener arg2_m11361b2dc1ac888c,
      FocusNavigationEvent arg3_m11361b2dc1ac888c
   ) {
      ScreenAxis local5_1_m11361b2dc1ac888c = arg1_m11361b2dc1ac888c.getAxis();
      ScreenAxis local6_2_m11361b2dc1ac888c = local5_1_m11361b2dc1ac888c.orthogonal();
      ScreenDirection local7_3_m11361b2dc1ac888c = local6_2_m11361b2dc1ac888c.getPositive();
      int local8_4_m11361b2dc1ac888c = arg0_m11361b2dc1ac888c.getBoundInDirection(arg1_m11361b2dc1ac888c.getOpposite());
      List<GuiEventListener> local9_5_m11361b2dc1ac888c = new ArrayList<>();

      for (GuiEventListener local11_7_m11361b2dc1ac888c : this.children()) {
         if (local11_7_m11361b2dc1ac888c != arg2_m11361b2dc1ac888c) {
            ScreenRectangle local12_8_m11361b2dc1ac888c = local11_7_m11361b2dc1ac888c.getRectangle();
            if (local12_8_m11361b2dc1ac888c.overlapsInAxis(arg0_m11361b2dc1ac888c, local6_2_m11361b2dc1ac888c)) {
               int local13_9_m11361b2dc1ac888c = local12_8_m11361b2dc1ac888c.getBoundInDirection(arg1_m11361b2dc1ac888c.getOpposite());
               if (arg1_m11361b2dc1ac888c.isAfter(local13_9_m11361b2dc1ac888c, local8_4_m11361b2dc1ac888c)) {
                  local9_5_m11361b2dc1ac888c.add(local11_7_m11361b2dc1ac888c);
               } else if (local13_9_m11361b2dc1ac888c == local8_4_m11361b2dc1ac888c
                  && arg1_m11361b2dc1ac888c.isAfter(
                     local12_8_m11361b2dc1ac888c.getBoundInDirection(arg1_m11361b2dc1ac888c),
                     arg0_m11361b2dc1ac888c.getBoundInDirection(arg1_m11361b2dc1ac888c)
                  )) {
                  local9_5_m11361b2dc1ac888c.add(local11_7_m11361b2dc1ac888c);
               }
            }
         }
      }

      Comparator<GuiEventListener> local10_13_m11361b2dc1ac888c = Comparator.comparing(
         arg1_m2f9d5827a6dc7f68 -> arg1_m2f9d5827a6dc7f68.getRectangle().getBoundInDirection(arg1_m11361b2dc1ac888c.getOpposite()),
         arg1_m11361b2dc1ac888c.coordinateValueComparator()
      );
      Comparator<GuiEventListener> local11_14_m11361b2dc1ac888c = Comparator.comparing(
         arg1_m39942c374ab5a615 -> arg1_m39942c374ab5a615.getRectangle().getBoundInDirection(local7_3_m11361b2dc1ac888c.getOpposite()),
         local7_3_m11361b2dc1ac888c.coordinateValueComparator()
      );
      local9_5_m11361b2dc1ac888c.sort(local10_13_m11361b2dc1ac888c.thenComparing(local11_14_m11361b2dc1ac888c));

      for (GuiEventListener local13_16_m11361b2dc1ac888c : local9_5_m11361b2dc1ac888c) {
         ComponentPath local14_17_m11361b2dc1ac888c = local13_16_m11361b2dc1ac888c.nextFocusPath(arg3_m11361b2dc1ac888c);
         if (local14_17_m11361b2dc1ac888c != null) {
            return local14_17_m11361b2dc1ac888c;
         }
      }

      return this.nextFocusPathVaguelyInDirection(arg0_m11361b2dc1ac888c, arg1_m11361b2dc1ac888c, arg2_m11361b2dc1ac888c, arg3_m11361b2dc1ac888c);
   }

   void setDragging(boolean var1);

   void setFocused(@Nullable GuiEventListener var1);

   @Override
   default boolean keyPressed(int arg0_m1d63fede75ba5b4f, int arg1_m1d63fede75ba5b4f, int arg2_m1d63fede75ba5b4f) {
      return this.getFocused() != null && this.getFocused().keyPressed(arg0_m1d63fede75ba5b4f, arg1_m1d63fede75ba5b4f, arg2_m1d63fede75ba5b4f);
   }

   List<? extends GuiEventListener> children();

   @Override
   default boolean isFocused() {
      return this.getFocused() != null;
   }

   @Nullable
   private ComponentPath handleTabNavigation(FocusNavigationEvent.TabNavigation arg0_m5e797afe7a603e2c) {
      boolean local2_1_m5e797afe7a603e2c = arg0_m5e797afe7a603e2c.forward();
      GuiEventListener local3_2_m5e797afe7a603e2c = this.getFocused();
      List<? extends GuiEventListener> local4_3_m5e797afe7a603e2c = new ArrayList<>(this.children());
      Collections.sort(local4_3_m5e797afe7a603e2c, Comparator.comparingInt(arg0_m6afb404215da8671 -> arg0_m6afb404215da8671.getTabOrderGroup()));
      int local5_4_m5e797afe7a603e2c = local4_3_m5e797afe7a603e2c.indexOf(local3_2_m5e797afe7a603e2c);
      int local6_7_m5e797afe7a603e2c;
      if (local3_2_m5e797afe7a603e2c != null && local5_4_m5e797afe7a603e2c >= 0) {
         local6_7_m5e797afe7a603e2c = local5_4_m5e797afe7a603e2c + (local2_1_m5e797afe7a603e2c ? 1 : 0);
      } else if (local2_1_m5e797afe7a603e2c) {
         local6_7_m5e797afe7a603e2c = 0;
      } else {
         local6_7_m5e797afe7a603e2c = local4_3_m5e797afe7a603e2c.size();
      }

      ListIterator<? extends GuiEventListener> local7_12_m5e797afe7a603e2c = local4_3_m5e797afe7a603e2c.listIterator(local6_7_m5e797afe7a603e2c);
      BooleanSupplier local8_15_m5e797afe7a603e2c = local2_1_m5e797afe7a603e2c
         ? local7_12_m5e797afe7a603e2c::hasNext
         : local7_12_m5e797afe7a603e2c::hasPrevious;
      Supplier<? extends GuiEventListener> local9_18_m5e797afe7a603e2c = local2_1_m5e797afe7a603e2c
         ? local7_12_m5e797afe7a603e2c::next
         : local7_12_m5e797afe7a603e2c::previous;

      while (local8_15_m5e797afe7a603e2c.getAsBoolean()) {
         GuiEventListener local10_19_m5e797afe7a603e2c = local9_18_m5e797afe7a603e2c.get();
         ComponentPath local11_20_m5e797afe7a603e2c = local10_19_m5e797afe7a603e2c.nextFocusPath(arg0_m5e797afe7a603e2c);
         if (local11_20_m5e797afe7a603e2c != null) {
            return ComponentPath.path(this, local11_20_m5e797afe7a603e2c);
         }
      }

      return null;
   }

   @Override
   default boolean mouseScrolled(double arg0_m1ba58f48f791d5c3, double arg1_m1ba58f48f791d5c3, double arg2_m1ba58f48f791d5c3, double arg3_m1ba58f48f791d5c3) {
      return this.getChildAt(arg0_m1ba58f48f791d5c3, arg1_m1ba58f48f791d5c3)
         .filter(
            arg4_mc98830ce94d13309 -> arg4_mc98830ce94d13309.mouseScrolled(
               arg0_m1ba58f48f791d5c3, arg1_m1ba58f48f791d5c3, arg2_m1ba58f48f791d5c3, arg3_m1ba58f48f791d5c3
            )
         )
         .isPresent();
   }

   @Override
   default boolean mouseDragged(
      double arg0_mb776f88a7c06b5f7, double arg1_mb776f88a7c06b5f7, int arg2_mb776f88a7c06b5f7, double arg3_mb776f88a7c06b5f7, double arg4_mb776f88a7c06b5f7
   ) {
      return this.getFocused() != null && this.isDragging() && arg2_mb776f88a7c06b5f7 == 0
         ? this.getFocused()
            .mouseDragged(arg0_mb776f88a7c06b5f7, arg1_mb776f88a7c06b5f7, arg2_mb776f88a7c06b5f7, arg3_mb776f88a7c06b5f7, arg4_mb776f88a7c06b5f7)
         : false;
   }

   @Override
   default boolean mouseReleased(double arg0_m9cad4c3bede5fd68, double arg1_m9cad4c3bede5fd68, int arg2_m9cad4c3bede5fd68) {
      if (arg2_m9cad4c3bede5fd68 == 0 && this.isDragging()) {
         this.setDragging(false);
         if (this.getFocused() != null) {
            return this.getFocused().mouseReleased(arg0_m9cad4c3bede5fd68, arg1_m9cad4c3bede5fd68, arg2_m9cad4c3bede5fd68);
         }
      }

      return this.getChildAt(arg0_m9cad4c3bede5fd68, arg1_m9cad4c3bede5fd68)
         .filter(arg3_m473d32095c2d898e -> arg3_m473d32095c2d898e.mouseReleased(arg0_m9cad4c3bede5fd68, arg1_m9cad4c3bede5fd68, arg2_m9cad4c3bede5fd68))
         .isPresent();
   }

   default Optional<GuiEventListener> getChildAt(double arg0_m0764059a887f491a, double arg1_m0764059a887f491a) {
      for (GuiEventListener local6_2_m0764059a887f491a : this.children()) {
         if (local6_2_m0764059a887f491a.isMouseOver(arg0_m0764059a887f491a, arg1_m0764059a887f491a)) {
            return Optional.of(local6_2_m0764059a887f491a);
         }
      }

      return Optional.empty();
   }

   @Override
   default boolean charTyped(char arg0_mb1a105757b65b413, int arg1_mb1a105757b65b413) {
      return this.getFocused() != null && this.getFocused().charTyped(arg0_mb1a105757b65b413, arg1_mb1a105757b65b413);
   }

   @Nullable
   GuiEventListener getFocused();

   @Override
   default void setFocused(boolean arg0_mf5fcda33ef8f4fbf) {
   }

   @Nullable
   @Override
   default ComponentPath getCurrentFocusPath() {
      GuiEventListener local1_1_m4fc2a37682cdcd13 = this.getFocused();
      return local1_1_m4fc2a37682cdcd13 != null ? ComponentPath.path(this, local1_1_m4fc2a37682cdcd13.getCurrentFocusPath()) : null;
   }
}
