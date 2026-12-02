package baritone.api.command.registry;

import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Set;
import java.util.Spliterators;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class Registry<V> {
   private final Deque<V> _entries = new LinkedList<>();
   private final Set<V> registered = new HashSet<>();
   public final Collection<V> entries = Collections.unmodifiableCollection(this._entries);

   public Iterator<V> descendingIterator() {
      return this._entries.descendingIterator();
   }

   public boolean register(V arg0_m6b13151989af60ef) {
      if (!this.registered(arg0_m6b13151989af60ef)) {
         this._entries.addFirst(arg0_m6b13151989af60ef);
         this.registered.add(arg0_m6b13151989af60ef);
         return true;
      } else {
         return false;
      }
   }

   public boolean registered(V arg0_m6fcf9cdbe021168f) {
      return this.registered.contains(arg0_m6fcf9cdbe021168f);
   }

   public Stream<V> stream() {
      return this._entries.stream();
   }

   public Stream<V> descendingStream() {
      return StreamSupport.stream(Spliterators.spliterator(this.descendingIterator(), this._entries.size(), 16448), false);
   }

   public Iterator<V> iterator() {
      return this._entries.iterator();
   }

   public void unregister(V arg0_m78596ee38c386610) {
      if (this.registered(arg0_m78596ee38c386610)) {
         this._entries.remove(arg0_m78596ee38c386610);
         this.registered.remove(arg0_m78596ee38c386610);
      }
   }
}
