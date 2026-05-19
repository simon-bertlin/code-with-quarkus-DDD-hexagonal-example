package org.acme.players.framework.input;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.acme.players.domain.exceptions.PlayerEligibilityException;
import org.acme.players.framework.input.dto.EligibilityErrorDto;

@Provider
public class PlayerEligibilityExceptionMapper
        implements ExceptionMapper<PlayerEligibilityException> {

    @Override
    public Response toResponse(PlayerEligibilityException e) {
        EligibilityErrorDto body = new EligibilityErrorDto(
                e.code(),
                e.playerId().value(),
                e.getMessage());

        return Response.status(422)
                .entity(body)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
