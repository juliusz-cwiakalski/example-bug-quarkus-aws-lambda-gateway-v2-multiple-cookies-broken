package com.cwiakalski.example.bug;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;

@Path("/ping")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@ApplicationScoped
public class PingController {

    @GET
    @Path("/{message}")
    public Response submitPing(@PathParam("message") String message) {
        NewCookie cookie1 = buildCookie("cookie1", "value1");
        NewCookie cookie2 = buildCookie("cookie2", "value2");
        Response response =
                Response.ok(new PingResponse("ok", "Hello " + message))
                        .cookie(cookie1, cookie2)
                        .build();
        return response;
    }

    private static NewCookie buildCookie(String name, String value) {
        return new NewCookie.Builder(name)
                .value(value)
                .path("/")
                .maxAge(3600)
                .secure(true)
                .httpOnly(true)
                .sameSite(NewCookie.SameSite.LAX).build();
    }

}
