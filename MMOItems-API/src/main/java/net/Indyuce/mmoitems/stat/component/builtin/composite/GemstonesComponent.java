package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.GemSockets;
import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;

public class GemstonesComponent extends ObjectComponent {
    private ArrayComponent<GemstoneComponent> gemstones;
    private ArrayComponent<StringComponent> sockets;

    private static final String SOCKETS = "EmptySlots";
    private static final String GEMSTONES = "Gemstones";

    //region API

    public void setGemstones(@Nullable List<GemstoneComponent> gemstones) {
        this.gemstones = new ArrayComponent<>(gemstones);
    }

    public void setSockets(@Nullable List<StringComponent> sockets) {
        this.sockets = new ArrayComponent<>(sockets);
    }

    @NotNull
    public List<GemstoneComponent> getGemstones() {
        if (gemstones == null) gemstones = new ArrayComponent<>();
        return gemstones.asList();
    }

    @NotNull
    public List<StringComponent> getSockets() {
        if (sockets == null) sockets = new ArrayComponent<>();
        return sockets.asList();
    }

    public void addGemstone(@NotNull GemstoneComponent component) {
        getGemstones().add(component);
    }

    public boolean applyGemstone(String gem, GemstoneComponent gemstone) {
        final String matchingSocket = findEmptySocket(gem, true);
        if (matchingSocket == null) return false;

        getGemstones().add(gemstone);
        return true;
    }

    /**
     * Get the first empty gem socket that matches this color.
     *
     * @return <code>null</code> if none matched.
     */
    @Nullable
    public String findEmptySocket(@NotNull String gem, boolean remove) {
        for (StringComponent slot : getSockets())
            if (gem.isEmpty() || slot.getValue().equals(GemSockets.getUncoloredGemSlot()) || slot.getValue().equals(gem)) {
                if (remove) getSockets().remove(slot);
                return slot.getValue();
            }
        return null;
    }

    /**
     * Removes such gem from this GemSocketsData, if it exists and
     * registers again an empty gem socket if required
     *
     * @param gemId  The unique ID of the gem to remove
     * @param socket The socket color to replace the gem with, <code>null</code> for no socket.
     * @return Whether a gem was removed from the data.
     */
    public boolean removeGem(@NotNull UUID gemId, @Nullable String socket) {
        List<GemstoneComponent> gemstones = getGemstones();
        for (GemstoneComponent data : gemstones)
            if (data.getUniqueId().equals(gemId)) {

                // Add socket again
                if (socket != null) getSockets().add(new StringComponent(socket));

                // Remove gemstone
                gemstones.remove(data);

                return true;
            }

        return false;
    }

    //endregion

    //region

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            case SOCKETS:
                sockets = (ArrayComponent<StringComponent>) component;
                return;
            case GEMSTONES:
                gemstones = (ArrayComponent<GemstoneComponent>) component;
                return;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case SOCKETS:
                return sockets;
            case GEMSTONES:
                return gemstones;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        if (sockets != null) action.accept(SOCKETS, sockets);
        if (gemstones != null) action.accept(GEMSTONES, gemstones);
    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of(SOCKETS, GEMSTONES);
    }

    @Override
    public StatComponent clone() {
        GemstonesComponent clone = new GemstonesComponent();

        clone.gemstones = StatComponent.clone(gemstones);
        clone.sockets = StatComponent.clone(sockets);

        return clone;
    }

    //endregion
}
