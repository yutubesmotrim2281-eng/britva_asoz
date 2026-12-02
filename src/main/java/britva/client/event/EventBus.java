package britva.client.event;

import britva.client.bot.BotSessionManager;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class EventBus {
   private static final EventBus INSTANCE = new EventBus();
   private final Map<Class<?>, List<EventBus.EventListener>> listeners = new ConcurrentHashMap<>();
   private static final Set<String> reportedFailures = ConcurrentHashMap.newKeySet();

   public void unregister(Object subscriber) {
      this.listeners
         .values()
         .forEach(
            registeredListeners -> registeredListeners.removeIf(registeredListener -> registeredListener.listener == subscriber)
         );
   }

   public static EventBus getInstance() {
      return INSTANCE;
   }

   public void register(Object subscriber) {
      for (Method subscriberMethod : subscriber.getClass().getDeclaredMethods()) {
         if (subscriberMethod.isAnnotationPresent(Subscribe.class)) {
            Class<?>[] parameterTypes = subscriberMethod.getParameterTypes();
            if (parameterTypes.length == 1 && CancellableEvent.class.isAssignableFrom(parameterTypes[0])) {
               subscriberMethod.setAccessible(true);
               Class<?> eventType = parameterTypes[0];
               this.listeners
                  .computeIfAbsent(eventType, registeredEventType -> new CopyOnWriteArrayList<>())
                  .add(new EventBus.EventListener(subscriber, subscriberMethod));
            }
         }
      }
   }

   public <T> void post(T event) {
      List<EventBus.EventListener> eventListeners = this.listeners.get(event.getClass());
      if (eventListeners != null) {
         for (EventBus.EventListener eventListener : eventListeners) {
            if (BotSessionManager.getInstance().shouldDispatchListener(eventListener.listener())) {
               eventListener.call(event);
            }
         }
      }
   }

   private record EventListener(Object listener, Method method) {
      void call(Object event) {
         try {
            this.method.invoke(this.listener, event);
         } catch (InvocationTargetException | IllegalAccessException invocationFailure) {
            Throwable reportedCause = invocationFailure instanceof InvocationTargetException targetFailure
                  && targetFailure.getCause() != null
               ? targetFailure.getCause()
               : invocationFailure;
            String failureKey = this.listener.getClass().getName()
               + "#"
               + this.method.getName()
               + "("
               + event.getClass().getSimpleName()
               + ")";
            if (EventBus.reportedFailures.add(failureKey)) {
               System.out.println("Error: " + failureKey + " -> " + reportedCause);
               reportedCause.printStackTrace();
            }
         }
      }
   }
}
