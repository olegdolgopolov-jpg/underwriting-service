package com.huspy.template.web.config

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import java.time.OffsetDateTime
import java.time.ZoneOffset
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.junit.jupiter.SpringExtension

@ExtendWith(SpringExtension::class)
@ContextConfiguration(classes = [ObjectMapperConfig::class])
class ObjectMapperConfigTest {
    @Autowired
    lateinit var objectMapper: ObjectMapper

    private data class Person(
        val id: Long,
        val name: String,
        val nicknames: List<String> = emptyList(),
    )

    private data class WithTime(
        val ts: OffsetDateTime,
    )

    private data class WithNullable(
        val id: Int,
        val optional: String?,
    )

    private data class WithUlid(
        val id: String,
    )

    @Test
    fun `should serialize and deserialize Kotlin data class`() {
        // given
        val original = Person(1L, "Alice")
        // when
        val json = objectMapper.writeValueAsString(original)
        val restored = objectMapper.readValue(json, Person::class.java)
        // then
        Assertions.assertThat(restored).isEqualTo(original)
    }

    @Test
    fun `should serialize OffsetDateTime as ISO-8601 and round-trip`() {
        // given
        val ts = OffsetDateTime.of(2025, 9, 15, 12, 34, 56, 789_000_000, ZoneOffset.UTC)
        val original = WithTime(ts)
        // when
        val json = objectMapper.writeValueAsString(original)
        // then
        // Basic shape check for ISO-8601 (not numeric timestamps)
        Assertions
            .assertThat(json)
            .contains("T")
            .contains("Z")
            .contains("2025-09-15T12:34:56.789")
        // then
        val restored = objectMapper.readValue(json, WithTime::class.java)
        // Compare by instant to be offset-agnostic
        Assertions.assertThat(restored.ts.toInstant()).isEqualTo(ts.toInstant())
    }

    @Test
    fun `should serialize and deserialize Map with nested structures`() {
        // given
        val original: Map<String, Any?> =
            linkedMapOf(
                "name" to "document",
                "count" to 3,
                "nullable" to null,
                "tags" to listOf("a", "b", "c"),
                "meta" to mapOf("k1" to "v1", "k2" to 2),
            )

        // when
        val json = objectMapper.writeValueAsString(original)
        val restored: Map<String, Any?> =
            objectMapper.readValue(
                json,
                object : TypeReference<Map<String, Any?>>() {},
            )

        // then
        Assertions.assertThat(restored).isEqualTo(original)
    }

    @Test
    fun `should handle null values consistently on round-trip`() {
        // given
        val original = WithNullable(id = 42, optional = null)

        // when
        val json = objectMapper.writeValueAsString(original)
        val restored = objectMapper.readValue(json, WithNullable::class.java)

        // then
        // Regardless of whether nulls are included or excluded in JSON,
        // the round-trip should preserve the null semantic.
        Assertions.assertThat(restored).isEqualTo(original)
    }

    @Test
    fun `should serialize and deserialize ULID as lossless string`() {
        // given
        // Canonical ULID sample from specification format (26 Crockford Base32 chars)
        val ulid = "01ARZ3NDEKTSV4RRFFQ69G5FAV"
        val original = WithUlid(id = ulid)

        // when
        val json = objectMapper.writeValueAsString(original)
        val restored = objectMapper.readValue(json, WithUlid::class.java)

        // then
        Assertions.assertThat(json).contains(ulid)
        Assertions.assertThat(restored).isEqualTo(original)
    }
}
