package com.cursora

import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType

@Path("/hello")
class Main {

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    fun hello(): String {
        return "tudo top"
    }
}