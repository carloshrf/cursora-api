package com.cursora.auth.controller

import io.quarkus.security.Authenticated
import io.quarkus.security.identity.SecurityIdentity
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import org.eclipse.microprofile.jwt.JsonWebToken

@Path("/api/v1/auth")
@Authenticated
@Produces(MediaType.APPLICATION_JSON)
class AuthController(
    private val securityIdentity: SecurityIdentity,
    private val jwt: JsonWebToken
) {

    @GET
    @Path("/me")
    fun me(): Map<String, Any?> {
        return mapOf(
            "userId" to securityIdentity.principal.name,
            "name" to jwt.getClaim<String>("https://cursora.local/name"),
            "nickname" to jwt.getClaim<String>("nickname"),
            "permissions" to securityIdentity.roles.toList().sorted()
        )
    }
}