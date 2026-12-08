package com.example.swimapp.di

import androidx.room.Room
import com.example.swimapp.SwimExercisesViewModel
import com.example.swimapp.data.AppDatabase
import com.example.swimapp.data.SwimRepositoryImpl
import com.example.swimapp.domain.GeneratePersonalPlanUseCase
import com.example.swimapp.domain.GetExerciseByIdUseCase
import com.example.swimapp.domain.GetExercisesUseCase
import com.example.swimapp.domain.RefreshExercisesUseCase
import com.example.swimapp.domain.SwimRepository
import com.google.firebase.database.FirebaseDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val firebaseModule = module {
    single {
        FirebaseDatabase.getInstance(
            "https://swimapp-1ec7d-default-rtdb.europe-west1.firebasedatabase.app"
        )
    }
}

val dbModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "app.db"
        )
            .fallbackToDestructiveMigration(true)
            .build()
    }
    single { get<AppDatabase>().swimExerciseDao() }
    single { get<AppDatabase>().swimTrackerDao() }
}

val repositoryModule = module {
    factory { GeneratePersonalPlanUseCase() }
    single<SwimRepository> {
        SwimRepositoryImpl(
            dao = get(),
            trackerDao = get(),
            firebaseDatabase = get(),
            planGenerator = get()
        )
    }
    factory { GetExercisesUseCase(repository = get()) }
    factory { GetExerciseByIdUseCase(repository = get()) }
    factory { RefreshExercisesUseCase(repository = get()) }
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