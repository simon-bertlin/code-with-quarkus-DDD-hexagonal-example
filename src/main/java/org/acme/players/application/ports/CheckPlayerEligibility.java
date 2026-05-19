package org.acme.players.application.ports;

import org.acme.players.domain.valueobjects.PlayerId;

public interface CheckPlayerEligibility {
    void execute(PlayerId id);
}
 