package org.acme.players.application.ports;

import org.acme.players.domain.Player;

public interface RegisterPlayer {
    void execute(Player player);
}
