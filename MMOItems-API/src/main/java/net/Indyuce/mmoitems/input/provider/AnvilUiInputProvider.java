package net.Indyuce.mmoitems.input.provider;

import net.Indyuce.mmoitems.gui.Navigator;
import org.apache.commons.lang.NotImplementedException;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public class AnvilUiInputProvider extends PlayerInputProvider {
    public AnvilUiInputProvider(Player player, @Nullable Navigator navigator, Function<String, Boolean> callback) {
        super(player, navigator, callback);
    }

    @Override
    public void whenClosed() {
        throw new NotImplementedException();
    }
}
