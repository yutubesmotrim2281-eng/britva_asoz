package britva.client.event.impl;

import britva.client.event.CancellableEvent;
import lombok.Generated;

public class MouseScrollEvent extends CancellableEvent {
   private static final MouseScrollEvent INSTANCE = new MouseScrollEvent();
   private double scrollAmount;
   private double horizontalScroll;
   private double verticalScroll;

   @Generated
   public MouseScrollEvent() {
   }

   @Generated
   public static MouseScrollEvent getInstance() {
      return INSTANCE;
   }

   @Generated
   public double getHorizontalScroll() {
      return this.horizontalScroll;
   }

   @Generated
   public MouseScrollEvent(double scrollAmount, double horizontalScroll, double verticalScroll) {
      this.scrollAmount = scrollAmount;
      this.horizontalScroll = horizontalScroll;
      this.verticalScroll = verticalScroll;
   }

   @Generated
   public void setVerticalScroll(double verticalScroll) {
      this.verticalScroll = verticalScroll;
   }

   @Generated
   public double getVerticalScroll() {
      return this.verticalScroll;
   }

   @Generated
   public double getScrollAmount() {
      return this.scrollAmount;
   }

   @Generated
   public void setScrollAmount(double scrollAmount) {
      this.scrollAmount = scrollAmount;
   }

   @Generated
   public void setHorizontalScroll(double horizontalScroll) {
      this.horizontalScroll = horizontalScroll;
   }

   public void setScroll(double scrollAmount, double horizontalScroll, double verticalScroll) {
      this.scrollAmount = scrollAmount;
      this.horizontalScroll = horizontalScroll;
      this.verticalScroll = verticalScroll;
   }
}
