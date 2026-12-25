package com.example.model

import org.json.JSONArray
import org.json.JSONObject

object GameJsonCodec {

    fun encodeEntities(entities: List<SceneEntity>): String {
        val arr = JSONArray()
        entities.forEach { e ->
            val obj = JSONObject()
                .put("id", e.id)
                .put("kind", e.kind.name)
                .put("x", e.x)
                .put("y", e.y)
                .put("z", e.z)
                .put("speed", e.speed)
                .put("damage", e.damage)
                .put("value", e.value)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decodeEntities(json: String): List<SceneEntity> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val kindName = obj.optString("kind")
                    val kind = EntityKind.entries.firstOrNull { it.name == kindName } ?: continue
                    add(
                        SceneEntity(
                            id = obj.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                            kind = kind,
                            x = obj.optInt("x", 0),
                            y = obj.optInt("y", 0),
                            z = obj.optInt("z", 0),
                            speed = obj.optInt("speed", 1),
                            damage = obj.optInt("damage", 1),
                            value = obj.optInt("value", kind.defaultValue)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeRules(rules: List<LogicRule>): String {
        val arr = JSONArray()
        rules.forEach { r ->
            val obj = JSONObject()
                .put("id", r.id)
                .put("event", r.event.name)
                .put("action", r.action.name)
                .put("param", r.param)
                .put("enabled", r.enabled)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decodeRules(json: String): List<LogicRule> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val event = LogicEvent.entries.firstOrNull { it.name == obj.optString("event") } ?: continue
                    val action = LogicAction.entries.firstOrNull { it.name == obj.optString("action") } ?: continue
                    add(
                        LogicRule(
                            id = obj.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                            event = event,
                            action = action,
                            param = obj.optInt("param", action.defaultParam),
                            enabled = obj.optBoolean("enabled", true)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeUiConfig(ui: UiConfig): String {
        return JSONObject()
            .put("showCoins", ui.showCoins)
            .put("showLives", ui.showLives)
            .put("showScore", ui.showScore)
            .put("showTimer", ui.showTimer)
            .put("showControls", ui.showControls)
            .put("hudTitle", ui.hudTitle)
            .put("startLives", ui.startLives)
            .toString()
    }

    fun decodeUiConfig(json: String): UiConfig {
        if (json.isBlank()) return UiConfig()
        return runCatching {
            val obj = JSONObject(json)
            UiConfig(
                showCoins = obj.optBoolean("showCoins", true),
                showLives = obj.optBoolean("showLives", true),
                showScore = obj.optBoolean("showScore", true),
                showTimer = obj.optBoolean("showTimer", true),
                showControls = obj.optBoolean("showControls", true),
                hudTitle = obj.optString("hudTitle", "¡Recoge todas las ruckias!"),
                startLives = obj.optInt("startLives", 3).coerceIn(1, 9)
            )
        }.getOrDefault(UiConfig())
    }

    fun encodeMarketPayload(entities: List<SceneEntity>, rules: List<LogicRule>): String {
        return JSONObject()
            .put("entities", JSONArray(encodeEntities(entities)))
            .put("rules", JSONArray(encodeRules(rules)))
            .toString()
    }

    fun decodeMarketPayload(json: String): Pair<List<SceneEntity>, List<LogicRule>> {
        if (json.isBlank()) return emptyList<SceneEntity>() to emptyList()
        return runCatching {
            val obj = JSONObject(json)
            val entitiesStr = obj.optJSONArray("entities")?.toString() ?: "[]"
            val rulesStr = obj.optJSONArray("rules")?.toString() ?: "[]"
            decodeEntities(entitiesStr) to decodeRules(rulesStr)
        }.getOrDefault(emptyList<SceneEntity>() to emptyList())
    }
}
