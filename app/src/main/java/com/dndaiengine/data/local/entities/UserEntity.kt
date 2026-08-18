package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val username: String,
    val email: String? = null,
    val createdAt: String = java.time.Instant.now().toString()
)
