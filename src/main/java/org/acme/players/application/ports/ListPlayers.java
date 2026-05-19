package org.acme.players.application.ports;

import java.util.List;
import org.acme.players.domain.Player;

public interface ListPlayers {
    List<Player> execute();
}
