package com.github.enteraname74.soulsearching.remote.di

import com.github.enteraname74.soulsearching.remote.datasourceimpl.CloudCompatibilityRemoteDataSourceImpl
import com.github.enteraname74.soulsearching.remote.datasourceimpl.CoverRemoteDataSourceImpl
import com.github.enteraname74.soulsearching.remote.datasourceimpl.CollectionRemoteDataSourceImpl
import com.github.enteraname74.soulsearching.remote.datasourceimpl.ListeningStatisticsRemoteDataSourceImpl
import com.github.enteraname74.soulsearching.remote.datasourceimpl.LyricsRemoteDataSourceImpl
import com.github.enteraname74.soulsearching.remote.datasourceimpl.MusicRemoteDataSourceImpl
import com.github.enteraname74.soulsearching.remote.datasourceimpl.PlayerRemoteDataSourceImpl
import com.github.enteraname74.soulsearching.remote.datasourceimpl.PlaylistRemoteDataSourceImpl
import com.github.enteraname74.soulsearching.remote.datasourceimpl.ReleaseDataSourceImpl
import com.github.enteraname74.soulsearching.remote.datasourceimpl.SettingsRemoteDataSourceImpl
import com.github.enteraname74.soulsearching.remote.datasourceimpl.UserInscriptionCodeRemoteDataSourceImpl
import com.github.enteraname74.soulsearching.remote.datasourceimpl.UserRemoteDataSourceImpl
import com.github.enteraname74.soulsearching.remote.utils.PlayerUserCommunication
import com.github.enteraname74.soulsearching.repository.datasource.CloudCompatibilityRemoteDataSource
import com.github.enteraname74.soulsearching.repository.datasource.ReleaseDataSource
import com.github.enteraname74.soulsearching.repository.datasource.SettingsRemoteDataSource
import com.github.enteraname74.soulsearching.repository.datasource.code.UserInscriptionCodeRemoteDataSource
import com.github.enteraname74.soulsearching.repository.datasource.cover.CoverRemoteDataSource
import com.github.enteraname74.soulsearching.repository.datasource.collection.CollectionRemoteDataSource
import com.github.enteraname74.soulsearching.repository.datasource.listeningstatistics.ListeningStatisticsRemoteDataSource
import com.github.enteraname74.soulsearching.repository.datasource.lyrics.LyricsRemoteDataSource
import com.github.enteraname74.soulsearching.repository.datasource.music.MusicRemoteDataSource
import com.github.enteraname74.soulsearching.repository.datasource.player.PlayerRemoteDataSource
import com.github.enteraname74.soulsearching.repository.datasource.playlist.PlaylistRemoteDataSource
import com.github.enteraname74.soulsearching.repository.datasource.user.UserRemoteDataSource
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val remoteModule: Module = module {
    factory { provideHttpClient() }
    single(named(HttpClientNames.CLOUD)) {
        provideCloudHttpClient(
            userLocalDataSource = get(),
            userRemoteDataSource = get(),
        )
    }
    factory<LyricsRemoteDataSource> {
        LyricsRemoteDataSourceImpl(
            client = provideSimpleClient(),
        )
    }
    factory<ReleaseDataSource> {
        ReleaseDataSourceImpl(
            client = provideSimpleClient(),
        )
    }
    factoryOf(::UserRemoteDataSourceImpl) bind UserRemoteDataSource::class
    factory<CloudCompatibilityRemoteDataSource> {
        CloudCompatibilityRemoteDataSourceImpl(
            client = get(named(HttpClientNames.CLOUD)),
            cloudPreferencesDataSource = get(),
        )
    }
    factory<SettingsRemoteDataSource> {
        SettingsRemoteDataSourceImpl(
            client = get(named(HttpClientNames.CLOUD)),
            cloudPreferencesDataSource = get(),
        )
    }

    factory<PlayerRemoteDataSource> {
        PlayerRemoteDataSourceImpl(
            client = get(named(HttpClientNames.CLOUD)),
            cloudPreferencesDataSource = get(),
            playerUserCommunication = get(),
        )
    }

    factory<MusicRemoteDataSource> {
        MusicRemoteDataSourceImpl(
            client = get(named(HttpClientNames.CLOUD)),
            cloudPreferencesDataSource = get(),
            workDispatcher = get(),
            coverFileManager = get(),
        )
    }

    factory<PlaylistRemoteDataSource> {
        PlaylistRemoteDataSourceImpl(
            client = get(named(HttpClientNames.CLOUD)),
            cloudPreferencesDataSource = get(),
        )
    }

    factory<CollectionRemoteDataSource> {
        CollectionRemoteDataSourceImpl(
            client = get(named(HttpClientNames.CLOUD)),
            cloudPreferencesDataSource = get(),
        )
    }

    factory<CoverRemoteDataSource> {
        CoverRemoteDataSourceImpl(
            client = get(named(HttpClientNames.CLOUD)),
            cloudPreferencesDataSource = get()
        )
    }

    factory<UserInscriptionCodeRemoteDataSource> {
        UserInscriptionCodeRemoteDataSourceImpl(
            client = get(named(HttpClientNames.CLOUD)),
            cloudPreferencesDataSource = get()
        )
    }

    factory<ListeningStatisticsRemoteDataSource> {
        ListeningStatisticsRemoteDataSourceImpl(
            client = get(named(HttpClientNames.CLOUD)),
            cloudPreferencesDataSource = get()
        )
    }

    single {
        PlayerUserCommunication(
            client = get(named(HttpClientNames.CLOUD)),
            cloudPreferencesDataSource = get(),
            workDispatcher = get(),
        )
    }
}
