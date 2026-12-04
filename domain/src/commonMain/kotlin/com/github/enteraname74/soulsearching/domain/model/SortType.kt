package com.github.enteraname74.soulsearching.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface SortType {
    val value: Int

    @Serializable
    sealed interface Generic : Music, Collection, Playlist, Album, Artist {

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
        @SerialName("ModifiedDate")
        data object ModifiedDate : Generic {
            override val value: Int = 3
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
                NbPlayed,
                ModifiedDate,
            )
        }
    }

    @Serializable
    @SerialName("AlbumName")
    data object AlbumName : Music {
        override val value: Int = 4
    }

    @Serializable
    @SerialName("ArtistName")
    data object ArtistName : Music, Album {
        override val value: Int = 5
    }

    @Serializable
    @SerialName("TotalMusic")
    data object TotalMusic : Playlist, Collection, Artist {
        override val value: Int = 6
    }

    @Serializable
    sealed interface Music : SortType {
        companion object {
            val ALL: List<Music> = listOf(
                Generic.Name,
                AlbumName,
                ArtistName,
                Generic.AddedDate,
                Generic.ModifiedDate,
                Generic.NbPlayed,
            )
        }
    }

    @Serializable
    sealed interface Playlist : SortType {

        companion object {
            val ALL: List<Playlist> = listOf(
                Generic.Name,
                Generic.AddedDate,
                Generic.ModifiedDate,
                Generic.NbPlayed,
                TotalMusic,
            )
        }
    }

    @Serializable
    sealed interface Collection : SortType {

        companion object {
            val ALL: List<Collection> = listOf(
                Generic.Name,
                Generic.AddedDate,
                Generic.ModifiedDate,
                Generic.NbPlayed,
                TotalMusic,
            )
        }
    }

    @Serializable
    sealed interface Artist : SortType {

        companion object {
            val ALL: List<Artist> = listOf(
                Generic.Name,
                Generic.AddedDate,
                Generic.ModifiedDate,
                Generic.NbPlayed,
                TotalMusic,
            )
        }
    }

    @Serializable
    sealed interface Album : SortType {

        companion object {
            val ALL: List<Album> = listOf(
                Generic.Name,
                ArtistName,
                Generic.AddedDate,
                Generic.ModifiedDate,
                Generic.NbPlayed
            )
        }
    }

    companion object {
        val DEFAULT: Generic = Generic.Name

        private val ALL: List<SortType> = listOf(
            Generic.Name,
            Generic.AddedDate,
            Generic.ModifiedDate,
            Generic.NbPlayed,
            AlbumName,
            ArtistName,
            TotalMusic,
        )

        fun from(value: Int): SortType? =
            ALL.find { it.value == value }
    }
}