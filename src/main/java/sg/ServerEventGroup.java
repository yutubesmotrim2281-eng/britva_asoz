package sg;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record ServerEventGroup(sg.ServerEvent lead, int count) {
   public String key() {
      return key(this.lead);
   }

   public static List<sg.ServerEventGroup> group(List<sg.ServerEvent> events) {
      Map<String, List<sg.ServerEvent>> eventsByKey = new LinkedHashMap<>();

      for (sg.ServerEvent event : events) {
         eventsByKey.computeIfAbsent(key(event), groupKey -> new ArrayList<>())
            .add(event);
      }

      List<sg.ServerEventGroup> groups = new ArrayList<>();

      for (List<sg.ServerEvent> groupEvents : eventsByKey.values()) {
         groupEvents.sort(sg.ServerEvent.ORDER);
         groups.add(new sg.ServerEventGroup(groupEvents.get(0), groupEvents.size()));
      }

      groups.sort(Comparator.comparing(sg.ServerEventGroup::lead, sg.ServerEvent.ORDER));
      return groups;
   }

   public boolean many() {
      return this.count > 1;
   }

   private static String key(sg.ServerEvent event) {
      sg.ServerEventKind kind = event.kind();
      String kindKey = kind != null
         ? kind.name()
         : event.type() + ":" + event.id();
      String phaseKey = event.phase() == null ? "" : event.phase().name();
      return event.server() + "|" + kindKey + "|" + phaseKey;
   }
}
