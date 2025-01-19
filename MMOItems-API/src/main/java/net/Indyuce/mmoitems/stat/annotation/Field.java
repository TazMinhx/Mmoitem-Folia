package net.Indyuce.mmoitems.stat.annotation;

import org.bukkit.Material;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface Field {

    String id();

    Material icon();

    String name();
}
