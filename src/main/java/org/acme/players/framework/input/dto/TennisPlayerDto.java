package org.acme.players.framework.input.dto;

import org.acme.players.domain.TennisPlayer;
import org.acme.players.domain.valueobjects.AtpRanking;
import org.acme.players.domain.valueobjects.GrandSlamTitles;
import org.acme.players.domain.valueobjects.PlayerId;
import org.acme.players.domain.valueobjects.PlayerName;

public record TennisPlayerDto(String id, String name, int ranking, int grandSlams)
        implements PlayerDto {

    @Override
    public TennisPlayer toDomain() {
        return new TennisPlayer(
                new PlayerId(id),
                new PlayerName(name),
                new AtpRanking(ranking),
                new GrandSlamTitles(grandSlams));
    }
}
