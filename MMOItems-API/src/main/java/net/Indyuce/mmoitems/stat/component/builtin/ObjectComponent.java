package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import net.Indyuce.mmoitems.stat.component.type.builtin.ObjectComponentType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

/**
 * Allows both implementations of abstract objects for user-end
 * fully customizable stat components, and builtin hard-coded
 * implementations of components like abilities, elements for
 * performance.
 * <p>
 * Components for built-in stats like abilities or elements
 * have specific implementations for performance to avoid the
 * abstraction overhead.
 */
public abstract class ObjectComponent extends StatComponent {

    public abstract void set(@NotNull String key, @Nullable StatComponent component);

    @Nullable
    public abstract StatComponent get(@NotNull String key);

    /**
     * Only triggers on non-null and non-empty components inside the object.
     *
     * @param action Action to perform on every subcomponent
     */
    public abstract void forEachComponent(@NotNull BiConsumer<String, StatComponent> action);

    @Override
    public boolean isEmpty() {
        // By principle, objects are never empty. Can be overriden if needed
        return false;
    }

    public void mergeWith(ObjectComponentType.MergeMethod mergeMethod, ObjectComponentType componentType, ObjectComponent extra) {
        switch (mergeMethod) {
            case MERGE_EACH:
                extra.forEachComponent((key, rhs) -> {
                    StatComponent lhs = get(key);
                    if (lhs == null) set(key, rhs); // Replace if LHS has no value
                    else ((ComponentType) componentType.getChildType(key)).mergeComponents(lhs, rhs); // Merge both
                });
                return;

            case REPLACE_EACH:
                extra.forEachComponent(this::set);
                return;

            case REPLACE:
                forEachComponent((key, val) -> set(key, null)); // Clear LHS
                extra.forEachComponent(this::set); // Set RHS
                return;

            default:
                throw new RuntimeException("Merge method not implemented");
        }
    }
}
