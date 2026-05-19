package org.acme.players.framework.input.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.acme.players.domain.Player;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = SoccerPlayerDto.class, name = "SOCCER"),
        @JsonSubTypes.Type(value = BasketballPlayerDto.class, name = "BASKETBALL"),
        @JsonSubTypes.Type(value = TennisPlayerDto.class, name = "TENNIS"),
        @JsonSubTypes.Type(value = GolfPlayerDto.class, name = "GOLF")
})
public sealed interface PlayerDto
        permits SoccerPlayerDto, BasketballPlayerDto, TennisPlayerDto, GolfPlayerDto {

    String id();

    String name();

    Player toDomain();
}
