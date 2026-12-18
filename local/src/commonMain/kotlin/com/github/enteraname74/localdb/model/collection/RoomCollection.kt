package com.github.enteraname74.localdb.model.collection

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.github.enteraname74.localdb.model.cover.RoomCover
import com.github.enteraname74.localdb.model.cover.toRoomCover
import com.github.enteraname74.soulsearching.domain.model.Collection
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Entity
data class RoomCollection(
    @PrimaryKey
    val collectionId: Uuid,
    val remoteId: Uuid?,
    val name: String,
    @Embedded("cover_") val cover: RoomCover?,
    val addedDate: Instant,
    val userUpdatedAt: Instant,
    val nbPlayed: Int,
    val isInQuickAccess: Boolean,
    val lastUpdatedMillis: Long?,
)

internal fun RoomCollection.toCollection(): Collection =
    Collection(
        collectionId = collectionId,
        remoteId = remoteId,
        name = name,
        cover = cover?.toCover(null),
        addedDate = addedDate,
        nbPlayed = nbPlayed,
        isInQuickAccess = isInQuickAccess,
        lastUpdatedMillis = lastUpdatedMillis,
        userUpdatedAt = userUpdatedAt,
    )

internal fun Collection.toRoomCollection(): RoomCollection = RoomCollection(
    collectionId = collectionId,
    remoteId = remoteId,
    name = name,
    addedDate = addedDate,
    nbPlayed = nbPlayed,
    isInQuickAccess = isInQuickAccess,
    lastUpdatedMillis = lastUpdatedMillis,
    cover = cover?.toRoomCover(),
    userUpdatedAt = userUpdatedAt,
)
