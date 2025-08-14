package com.anik.chatnow.di

import com.anik.chatnow.data.repository.AuthRepository
import com.anik.chatnow.data.repository.AuthRepositoryImpl
import com.anik.chatnow.data.repository.ChatsRepository
import com.anik.chatnow.data.repository.ChatsRepositoryImpl
import com.anik.chatnow.data.repository.ContactsRepository
import com.anik.chatnow.data.repository.ContactsRepositoryImpl
import com.anik.chatnow.data.repository.UserRepository
import com.anik.chatnow.data.repository.UserRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindsAuthRepository(authRepositoryImpl: AuthRepositoryImpl): AuthRepository


    @Binds
    @Singleton
    abstract fun bindsUserRepository(userRepositoryImpl: UserRepositoryImpl): UserRepository

    @Binds
    @Singleton
    abstract fun bindsContactsRepository(contactsRepositoryImpl: ContactsRepositoryImpl): ContactsRepository

    @Binds
    @Singleton
    abstract fun bindsChatsRepository(chatsRepositoryImpl: ChatsRepositoryImpl): ChatsRepository
}