package net.Indyuce.mmoitems.stat.type.extra;

/**
 * Some stats are just options related to the template and not the item
 * directly. Such stats are called item options since they do not provide
 * anything to the holder, and do not store any data inside the item NBT.
 * <p>
 * They can be edited just like a regular stat, but don't need to be loaded
 * from the item when checking its NBT.
 */
@Deprecated
public interface TemplateOption {

}
