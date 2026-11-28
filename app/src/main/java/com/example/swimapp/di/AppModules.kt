package com.example.swimapp.di

import androidx.room.Room
import com.example.swimapp.SwimExercisesViewModel
import com.example.swimapp.data.AppDatabase
import com.example.swimapp.data.SwimApiService
import com.example.swimapp.data.SwimRepositoryImpl
import com.example.swimapp.domain.GetExerciseByIdUseCase
import com.example.swimapp.domain.GetExercisesUseCase
import com.example.swimapp.domain.RefreshExercisesUseCase
import com.example.swimapp.domain.SwimRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val networkModule = module {
    single {
        Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    single<SwimApiService> {
        get<Retrofit>().create(SwimApiService::class.java)
    }
}

val dbModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "app.db"
        ).build()
    }
    single {
        get<AppDatabase>().swimExerciseDao()
    }
}

val repositoryModule = module {
    single<SwimRepository> {
        SwimRepositoryImpl(
            dao = get(),
            apiService = get()
        )
    }
    factory { GetExercisesUseCase(get()) }
    factory { GetExerciseByIdUseCase(get()) }
    factory { RefreshExercisesUseCase(get()) }
}

val viewModelModule = module {
    viewModel {
        SwimExercisesViewModel(
            getExercisesUseCase = get(),
            getExerciseByIdUseCase = get(),
            refreshExercisesUseCase = get()
        )
    }
}