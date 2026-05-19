package org.acme.players.domain;

import org.acme.players.domain.valueobjects.PlayerId;
import org.acme.players.domain.valueobjects.PlayerName;

public sealed interface Player
        permits SoccerPlayer, BasketballPlayer, TennisPlayer, GolfPlayer {

    PlayerId id();

    PlayerName name();

    Sport sport();

    /**
     * Throws a type-specific {@link org.acme.players.domain.exceptions.PlayerEligibilityException}
     * subtype when the player fails its own eligibility rule. Each variant owns its rule —
     * callers stay polymorphic and never need to switch on the player type.
     */
    void assertEligibleToCompete();
}
