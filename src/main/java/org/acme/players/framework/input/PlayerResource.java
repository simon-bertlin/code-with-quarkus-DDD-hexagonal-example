package org.acme.players.framework.input;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Locale;
import org.acme.players.application.ports.CheckPlayerEligibility;
import org.acme.players.application.ports.GetPlayerSummary;
import org.acme.players.application.ports.ListPlayers;
import org.acme.players.application.ports.RegisterPlayer;
import org.acme.players.application.views.PlayerSummary;
import org.acme.players.domain.valueobjects.PlayerId;
import org.acme.players.framework.input.dto.EligibilityResponseDto;
import org.acme.players.framework.input.dto.PlayerDto;
import org.acme.players.framework.input.dto.PlayerDtoMapper;

@Path("/players")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PlayerResource {

    @Inject
    GetPlayerSummary getPlayerSummary;

    @Inject
    ListPlayers listPlayers;

    @Inject
    RegisterPlayer registerPlayer;

    @Inject
    CheckPlayerEligibility checkPlayerEligibility;

    @GET
    public List<PlayerDto> list() {
        return listPlayers.execute().stream()
                .map(PlayerDtoMapper::toDto)
                .toList();
    }

    @GET
    @Path("/{id}/summary")
    @Produces(MediaType.TEXT_PLAIN)
    public String summary(@PathParam("id") String id) {
        PlayerSummary v = getPlayerSummary.execute(new PlayerId(id));
        return String.format(Locale.ROOT, "%s — %s, %s",
                v.playerName(), v.sport(), v.headlineStat());
    }

    @GET
    @Path("/{id}/sport")
    @Produces(MediaType.TEXT_PLAIN)
    public String sport(@PathParam("id") String id) {
        return getPlayerSummary.execute(new PlayerId(id)).sport();
    }

    @GET
    @Path("/{id}/headline-stat")
    @Produces(MediaType.TEXT_PLAIN)
    public String headlineStat(@PathParam("id") String id) {
        return getPlayerSummary.execute(new PlayerId(id)).headlineStat();
    }

    @POST
    public Response create(PlayerDto dto) {
        registerPlayer.execute(dto.toDomain());
        return Response.status(Response.Status.CREATED).entity(dto).build();
    }

    @GET
    @Path("/{id}/eligibility")
    public EligibilityResponseDto eligibility(@PathParam("id") String id) {
        checkPlayerEligibility.execute(new PlayerId(id));
        return new EligibilityResponseDto(id, "ELIGIBLE");
    }
}
