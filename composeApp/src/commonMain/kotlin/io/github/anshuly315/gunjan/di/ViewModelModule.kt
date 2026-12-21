package io.github.anshuly315.gunjan.di

import io.github.anshuly315.gunjan.viewModel.AlbumViewModel
import io.github.anshuly315.gunjan.utils.VersionManager
import io.github.anshuly315.gunjan.viewModel.AnalyticsViewModel
import io.github.anshuly315.gunjan.viewModel.ListenTogetherSettingsViewModel
import io.github.anshuly315.gunjan.viewModel.ListenTogetherViewModel
import io.github.anshuly315.gunjan.viewModel.ArtistViewModel
import io.github.anshuly315.gunjan.viewModel.BrowseViewModel
import io.github.anshuly315.gunjan.viewModel.BrowserLoginViewModel
import io.github.anshuly315.gunjan.viewModel.CommentsViewModel
import io.github.anshuly315.gunjan.viewModel.HomeViewModel
import io.github.anshuly315.gunjan.viewModel.ImportViewModel
import io.github.anshuly315.gunjan.viewModel.LibraryDynamicPlaylistViewModel
import io.github.anshuly315.gunjan.viewModel.LibrarySidebarViewModel
import io.github.anshuly315.gunjan.viewModel.LibraryViewModel
import io.github.anshuly315.gunjan.viewModel.LocalPlaylistViewModel
import io.github.anshuly315.gunjan.viewModel.LibrarySyncHostViewModel
import io.github.anshuly315.gunjan.viewModel.LibrarySyncPhoneViewModel
import io.github.anshuly315.gunjan.viewModel.LogInViewModel
import io.github.anshuly315.gunjan.viewModel.LoginSyncHostViewModel
import io.github.anshuly315.gunjan.viewModel.LoginSyncSenderViewModel
import io.github.anshuly315.gunjan.viewModel.MoodViewModel
import io.github.anshuly315.gunjan.viewModel.MoreAlbumsViewModel
import io.github.anshuly315.gunjan.viewModel.NotificationViewModel
import io.github.anshuly315.gunjan.viewModel.NowPlayingBottomSheetViewModel
import io.github.anshuly315.gunjan.viewModel.PlaylistViewModel
import io.github.anshuly315.gunjan.viewModel.PodcastViewModel
import io.github.anshuly315.gunjan.viewModel.SearchViewModel
import io.github.anshuly315.gunjan.viewModel.AutoEqViewModel
import io.github.anshuly315.gunjan.viewModel.SettingsViewModel
import io.github.anshuly315.gunjan.viewModel.SharedViewModel
import io.github.anshuly315.gunjan.viewModel.SongSelectionViewModel
import io.github.anshuly315.gunjan.viewModel.TasteViewModel
import io.github.anshuly315.gunjan.viewModel.WrappedViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule =
    module {
        single {
            SharedViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        single {
            SearchViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            SongSelectionViewModel(
                get(),
                get(),
            )
        }
        // Only one of these resolves on a given platform: Desktop binds the host repository, Android the
        // sender. Koin resolves dependencies when a ViewModel is created, not when it is declared.
        viewModel { LoginSyncHostViewModel(get()) }
        viewModel { LoginSyncSenderViewModel(get(), get()) }
        viewModel { LibrarySyncHostViewModel(get()) }
        viewModel { LibrarySyncPhoneViewModel(get()) }
        viewModel { BrowserLoginViewModel(get()) }
        viewModel { CommentsViewModel(get(), get()) }
        viewModel {
            NowPlayingBottomSheetViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LibraryViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LibraryDynamicPlaylistViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            ImportViewModel(
                get(),
            )
        }
        viewModel {
            AlbumViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            HomeViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            AutoEqViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            SettingsViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            ArtistViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            PlaylistViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LogInViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            PodcastViewModel(
                get(),
            )
        }
        viewModel {
            MoreAlbumsViewModel(
                get(),
            )
        }
        viewModel {
            BrowseViewModel(
                get(),
            )
        }
        viewModel {
            LibrarySidebarViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            LocalPlaylistViewModel(
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            NotificationViewModel(
                get(),
            )
        }
        viewModel {
            MoodViewModel(
                get(),
                get(),
            )
        }
        viewModel {
            AnalyticsViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            WrappedViewModel(
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            TasteViewModel(
                get(),
                get(),
                get(),
                get(),
                get(),
                get(),
            )
        }
        viewModel {
            ListenTogetherSettingsViewModel(get())
        }
        viewModel {
            ListenTogetherViewModel(
                repository = get(),
                dataStore = get(),
                bridge = get(),
            )
        }

    }
