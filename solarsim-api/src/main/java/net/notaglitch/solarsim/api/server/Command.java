package net.notaglitch.solarsim.api.server;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Marks a command handler method or class for IDE gutter icons and metadata documentation. */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface Command {
    String name();
    String description() default "";
    String usage() default "";
    boolean operatorOnly() default false;
}
