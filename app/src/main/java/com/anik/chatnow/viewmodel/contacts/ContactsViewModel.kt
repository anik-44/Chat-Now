package com.anik.chatnow.viewmodel.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.anik.chatnow.data.repository.ContactsRepository
import com.anik.chatnow.data.repository.UserRepository
import com.google.firebase.firestore.ListenerRegistration
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val contactsRepository: ContactsRepository,
    private val userRepository: UserRepository,
) :
    ViewModel() {
    val users = contactsRepository.getAllUsers().cachedIn(viewModelScope)

    private var presenceListener: ListenerRegistration? = null

    fun trackPresence() {
        presenceListener = contactsRepository.observeAllUsersStatus { uid, onlineStatus, lastSeen ->
            viewModelScope.launch {
                contactsRepository.updateUserEntity(uid, onlineStatus, lastSeen)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        presenceListener?.remove()
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.setOnlineStatus(false)
        }
    }
}