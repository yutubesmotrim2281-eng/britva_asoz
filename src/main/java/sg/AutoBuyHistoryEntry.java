package sg;

import britva.client.util.animation.Animation;
import britva.client.util.animation.Easing;
import lombok.Generated;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class AutoBuyHistoryEntry {
   private final ItemStack displayStack;
   private final Item item;
   private String displayName;
   private final int count;
   private final int price;
   private final long createdAtMillis;
   private final Animation hoverAnimation;
   private final Animation visibilityAnimation;
   private final Animation rowOffsetAnimation;
   private final Animation statusTransitionAnimation;
   private sg.PurchaseStatus status;
   private sg.PurchaseStatus previousStatus;
   private boolean removalRequested;
   private boolean rowOffsetInitialized;
   private static final String NAME_OPEN_BRACKET = "[";
   private static final String NAME_CLOSE_BRACKET = "]";
   private static final String STACK_COUNT_SUFFIX_PATTERN = "\\s*x\\d+$";

   @Generated
   public int getPrice() {
      return this.price;
   }

   public sg.PurchaseStatus getPurchaseStatus() {
      return this.status;
   }

   public boolean isError() {
      return this.status == sg.PurchaseStatus.Error;
   }

   @Generated
   public Item getItem() {
      return this.item;
   }

   public void updateDisplayName(String displayName) {
      if (displayName != null) {
         String normalizedName = this.normalizeDisplayName(displayName);
         if (!normalizedName.isEmpty()) {
            this.displayName = normalizedName;
         }
      }
   }

   @Generated
   public Animation getRowOffsetAnimation() {
      return this.rowOffsetAnimation;
   }

   private String normalizeDisplayName(String displayName) {
      String normalizedName = displayName.trim();
      if (normalizedName.startsWith(NAME_OPEN_BRACKET) && normalizedName.endsWith(NAME_CLOSE_BRACKET) && normalizedName.length() > 2) {
         normalizedName = normalizedName.substring(1, normalizedName.length() - 1).trim();
      }

      return normalizedName.replaceAll(STACK_COUNT_SUFFIX_PATTERN, "").trim();
   }

   public AutoBuyHistoryEntry(
      ItemStack displayStack,
      Item item,
      String displayName,
      int count,
      int price,
      long createdAtMillis,
      sg.PurchaseStatus status
   ) {
      this.displayStack = displayStack;
      this.item = item;
      this.displayName = displayName;
      this.count = count;
      this.price = price;
      this.createdAtMillis = createdAtMillis;
      int hoverDurationMillis = 180;
      int visibilityDurationMillis = 250;
      int rowOffsetDurationMillis = 220;
      int statusTransitionDurationMillis = 220;
      this.hoverAnimation = new Animation(Easing.SINE_IN_OUT, hoverDurationMillis);
      this.visibilityAnimation = new Animation(Easing.SINE_IN_OUT, visibilityDurationMillis);
      this.rowOffsetAnimation = new Animation(Easing.SINE_IN_OUT, rowOffsetDurationMillis);
      this.statusTransitionAnimation = new Animation(Easing.SINE_IN_OUT, statusTransitionDurationMillis);
      this.status = status;
      this.previousStatus = status;
      this.hoverAnimation.snapTo(0.0F);
      this.visibilityAnimation.snapTo(0.0F);
      this.rowOffsetAnimation.snapTo(0.0F);
      this.statusTransitionAnimation.snapTo(1.0F);
   }

   public void markSuccess() {
      this.setStatus(sg.PurchaseStatus.Success);
   }

   public float getVisibilityProgress() {
      this.visibilityAnimation.animateTo(this.removalRequested ? 0.0F : 1.0F);
      return this.visibilityAnimation.getValue();
   }

   public void markError() {
      this.setStatus(sg.PurchaseStatus.Error);
   }

   @Generated
   public ItemStack getDisplayStack() {
      return this.displayStack;
   }

   public float animateRowOffset(float targetOffset, float rowStep) {
      if (!this.rowOffsetInitialized) {
         this.rowOffsetAnimation.snapTo(targetOffset - rowStep);
         this.rowOffsetInitialized = true;
      }

      this.rowOffsetAnimation.animateTo(targetOffset);
      return this.rowOffsetAnimation.getValue();
   }

   private void setStatus(sg.PurchaseStatus status) {
      if (this.status != status) {
         this.previousStatus = this.status;
         this.status = status;
         this.statusTransitionAnimation.snapTo(0.0F);
      }
   }

   @Generated
   public Animation getStatusTransitionAnimation() {
      return this.statusTransitionAnimation;
   }

   @Generated
   public sg.PurchaseStatus getPreviousStatus() {
      return this.previousStatus;
   }

   public float initializeRowOffset(float initialOffset) {
      if (!this.rowOffsetInitialized) {
         this.rowOffsetAnimation.snapTo(initialOffset);
         this.rowOffsetInitialized = true;
      }

      return this.rowOffsetAnimation.getValue();
   }

   @Generated
   public sg.PurchaseStatus getStatus() {
      return this.status;
   }

   @Generated
   public int getCount() {
      return this.count;
   }

   @Generated
   public Animation getVisibilityAnimation() {
      return this.visibilityAnimation;
   }

   public void requestRemoval() {
      this.removalRequested = true;
   }

   public boolean isWaiting() {
      return this.status == sg.PurchaseStatus.Wait;
   }

   @Generated
   public String getDisplayName() {
      return this.displayName;
   }

   public sg.PurchaseStatus getPreviousPurchaseStatus() {
      return this.previousStatus;
   }

   @Generated
   public Animation getHoverAnimation() {
      return this.hoverAnimation;
   }

   @Generated
   public long getCreatedAtMillis() {
      return this.createdAtMillis;
   }

   public boolean isSuccess() {
      return this.status == sg.PurchaseStatus.Success;
   }

   @Generated
   public boolean isRemovalRequested() {
      return this.removalRequested;
   }

   public float getStatusTransitionProgress() {
      this.statusTransitionAnimation.animateTo(1.0F);
      return this.statusTransitionAnimation.getValue();
   }

   @Generated
   public boolean isRowOffsetInitialized() {
      return this.rowOffsetInitialized;
   }
}
