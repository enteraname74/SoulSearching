package com.github.enteraname74.soulsearching.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// TODO SORT V2: Add custom sorts for Albums, Artists, Playlists,...
@Serializable
sealed interface SortType {
    val value: Int

    @Serializable
    sealed interface Generic : Music {

        @Serializable
        @SerialName("Name")
        data object Name : Generic {
            override val value: Int = 0
        }

        @Serializable
        @SerialName("AddedDate")
        data object AddedDate : Generic {
            override val value: Int = 1
        }

        @Serializable
        @SerialName("NbPlayed")
        data object NbPlayed : Generic {
            override val value: Int = 2
        }

        companion object {
            val ALL: List<Generic> = listOf(
                Name,
                AddedDate,
                NbPlayed
            )
        }
    }

    @Serializable
    sealed interface Music : SortType {

        @Serializable
        @SerialName("ModifiedDate")
        data object ModifiedDate : Music {
            override val value: Int = 3
        }

        companion object {
            val ALL: List<Music> = listOf(
                Generic.Name,
                Generic.AddedDate,
                ModifiedDate,
                Generic.NbPlayed
            )
        }
    }

    companion object {
        val DEFAULT: Generic = Generic.Name

        private val ALL: List<SortType> = listOf(
            Generic.Name,
            Generic.AddedDate,
            Generic.NbPlayed,
            Music.ModifiedDate,
        )

        fun from(value: Int): SortType? =
            ALL.find { it.value == value }
    }
}