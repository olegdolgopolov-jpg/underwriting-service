package com.huspy.template.web.config

import java.time.Instant
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.junit.jupiter.SpringExtension
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.json.JsonMapper

@ExtendWith(SpringExtension::class)
@ActiveProfiles("test")
@ContextConfiguration(classes = [JacksonAutoConfiguration::class])
class ObjectMapperConfigTest {
    @Autowired
    lateinit var jsonMapper: JsonMapper

    private data class Person(
        val id: Long,
        val name: String,
        val nicknames: List<String> = emptyList(),
    )

    private data class WithTime(
        val ts: Instant,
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
        val json = jsonMapper.writeValueAsString(original)
        val restored = jsonMapper.readValue(json, Person::class.java)
        // then
        Assertions.assertThat(restored).isEqualTo(original)
    }

    @Test
    fun `should serialize Instant as ISO-8601 and round-trip`() {
        // given
        val ts = Instant.parse("2025-09-15T12:34:56.789Z")
        val original = WithTime(ts)
        // when
        val json = jsonMapper.writeValueAsString(original)
        // then
        // Basic shape check for ISO-8601 (not numeric timestamps)
        Assertions
            .assertThat(json)
            .contains("T")
            .contains("Z")
            .contains("2025-09-15T12:34:56.789")
        // then
        val restored = jsonMapper.readValue(json, WithTime::class.java)
        // Compare by instant to be offset-agnostic
        Assertions.assertThat(restored.ts).isEqualTo(ts)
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
        val json = jsonMapper.writeValueAsString(original)
        val restored: Map<String, Any?> =
            jsonMapper.readValue(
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
        val json = jsonMapper.writeValueAsString(original)
        val restored = jsonMapper.readValue(json, WithNullable::class.java)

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
        val json = jsonMapper.writeValueAsString(original)
        val restored = jsonMapper.readValue(json, WithUlid::class.java)

        // then
        Assertions.assertThat(json).contains(ulid)
        Assertions.assertThat(restored).isEqualTo(original)
    }
}
