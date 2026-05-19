package org.acme.players.framework.input.dto;

import org.acme.players.domain.SoccerPlayer;
import org.acme.players.domain.valueobjects.GoalsScored;
import org.acme.players.domain.valueobjects.PlayerId;
import org.acme.players.domain.valueobjects.PlayerName;
import org.acme.players.domain.valueobjects.Position;

public record SoccerPlayerDto(String id, String name, PositionDto position, int goals)
        implements PlayerDto {

    @Override
    public SoccerPlayer toDomain() {
        return new SoccerPlayer(
                new PlayerId(id),
                new PlayerName(name),
                toDomain(position),
                new GoalsScored(goals));
    }

    static Position toDomain(PositionDto p) {
        return switch (p) {
            case GK -> Position.GK;
            case DEF -> Position.DEF;
            case MID -> Position.MID;
            case FWD -> Position.FWD;
        };
    }

    static PositionDto fromDomain(Position p) {
        return switch (p) {
            case GK -> PositionDto.GK;
            case DEF -> PositionDto.DEF;
            case MID -> PositionDto.MID;
            case FWD -> PositionDto.FWD;
        };
    }
}
