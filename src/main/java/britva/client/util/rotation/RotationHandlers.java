package britva.client.util.rotation;

import britva.client.BritvaClient;
import java.util.HashMap;

public final class RotationHandlers extends HashMap<Class<? extends RotationHandler>, RotationHandler> {
   public void initialize() {
      this.addHandlers(new CameraRotationHandler(), new SteppedRotationHandler(), new SmoothRotationHandler());
      this.values().forEach(handler -> BritvaClient.getInstance().getEventBus().register(handler));
   }

   public <T extends RotationHandler> T findHandler(Class<T> handlerType) {
      return this.values()
         .stream()
         .filter(handler -> handler.getClass() == handlerType)
         .map(handlerType::cast)
         .findFirst()
         .orElse(null);
   }

   public void addHandlers(RotationHandler... handlers) {
      for (RotationHandler handler : handlers) {
         this.put((Class<? extends RotationHandler>)handler.getClass(), handler);
      }
   }

   public void removeHandlers(RotationHandler... handlers) {
      for (RotationHandler handler : handlers) {
         BritvaClient.getInstance().getEventBus().unregister(handler);
         this.remove(handler.getClass());
      }
   }
}
