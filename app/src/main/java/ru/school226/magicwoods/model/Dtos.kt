package ru.school226.magicwoods.model

import org.json.JSONObject

data class TreeDto(var id: Long, var x: Int, var y: Int) {
    companion object {
        fun parse(json: JSONObject) = TreeDto(
            id = json.getLong("id"),
            x = json.getInt("x"),
            y = json.getInt("y")
        )
    }
}
