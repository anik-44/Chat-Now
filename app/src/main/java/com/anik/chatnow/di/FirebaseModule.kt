package com.anik.chatnow.di

import com.anik.chatnow.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.storage.Storage
import io.ktor.util.reflect.instanceOf
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun providesFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    @Provides
    @Singleton
    fun providesFireStore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideSupabaseClient(): SupabaseClient {
        return createSupabaseClient(
            supabaseUrl = BuildConfig.supabase_url,
            supabaseKey = BuildConfig.supabase_anon_key
        ) {
            install(Storage)
        }
    }

    @Provides
    @Singleton
    fun FirebaseDatabase(): FirebaseDatabase {
        return FirebaseDatabase.getInstance("https://fir-chat-e860c-default-rtdb.asia-southeast1.firebasedatabase.app")
    }

}