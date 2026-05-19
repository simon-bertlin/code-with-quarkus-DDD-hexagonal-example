package org.acme.players.application.ports;

import org.acme.players.application.views.PlayerSummary;
import org.acme.players.domain.valueobjects.PlayerId;

public interface GetPlayerSummary {
    PlayerSummary execute(PlayerId id);
}
