package com.cursora.audit.repository

import com.cursora.audit.domain.AuditEvent
import io.quarkus.redis.datasource.RedisDataSource
import jakarta.enterprise.context.ApplicationScoped
import tools.jackson.databind.ObjectMapper

@ApplicationScoped
class AuditRepository(
    redisDataSource: RedisDataSource,
    private val objectMapper: ObjectMapper
) {

    private val auditList = "cursora:audit"

    private val commands = redisDataSource.list(String::class.java)

    fun save(event: AuditEvent) {
        val json = objectMapper.writeValueAsString(event)

        commands.rpush(auditList, json)
    }

    fun findAll(): List<AuditEvent> {
        return commands
            .lrange(auditList, 0, -1)
            .map { json ->
                objectMapper.readValue(json, AuditEvent::class.java)
            }
            .reversed()
    }
}