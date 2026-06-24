package com.tasklist.api

import io.javalin.json.JsonMapper
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import java.io.InputStream
import java.lang.reflect.Type
import java.nio.charset.StandardCharsets

class KotlinxJsonMapper(
    private val json: Json = Json { ignoreUnknownKeys = true },
) : JsonMapper {

    @Suppress("UNCHECKED_CAST")
    override fun toJsonString(obj: Any, type: Type): String {
        if (obj is String) return obj

        val ser = try {
            serializer(type) as KSerializer<Any>
        } catch (_: Exception) {
            if (obj is List<*>) {
                val elementSer = if (obj.isEmpty()) serializer(String::class.java)
                else serializer(obj.first()!!::class.java)
                ListSerializer(elementSer) as KSerializer<Any>
            } else {
                serializer(obj.javaClass) as KSerializer<Any>
            }
        }
        return json.encodeToString(ser, obj)
    }

    override fun toJsonStream(obj: Any, type: Type): InputStream =
        toJsonString(obj, type).byteInputStream(StandardCharsets.UTF_8)

    @Suppress("UNCHECKED_CAST")
    override fun <T : Any> fromJsonString(json: String, targetType: Type): T {
        val serializer = serializer(targetType) as KSerializer<T>
        return this.json.decodeFromString(serializer, json)
    }

    override fun <T : Any> fromJsonStream(jsonStream: InputStream, targetType: Type): T {
        val jsonString = jsonStream.readBytes().toString(StandardCharsets.UTF_8)
        return fromJsonString(jsonString, targetType)
    }
}
