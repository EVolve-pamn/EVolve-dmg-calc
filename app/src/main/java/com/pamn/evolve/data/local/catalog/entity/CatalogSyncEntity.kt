package com.pamn.evolve.data.local.catalog.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catalog_sync")
data class CatalogSyncEntity(
    @PrimaryKey val id: Int = 1,
    val syncedAtMillis: Long,
    val dataVersion: Int,
)
