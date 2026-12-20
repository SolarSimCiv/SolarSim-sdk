package net.notaglitch.solarsim.api.event;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a public method accepting a single {@link Event} subclass parameter as an event handler.
 * Note: Because mods run inside a strict bytecode sandbox without reflection, the mod loader
 * supports explicit registration via {@link EventBus#subscribe(Class, EventPriority, java.util.function.Consumer)}
 * and compile-time/loader-side listener invocation.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface SubscribeEvent {
    EventPriority priority() default EventPriority.NORMAL;
    boolean ignoreCancelled() default false;
}
