package com.example.online

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class OnlineGameViewModel(
    val repository: OnlineGameRepository,
    val currentUserId: String,
    val displayName: String
) : ViewModel() {

    private fun <T> Flow<T>.toUiState(tag: String): StateFlow<OnlineUiState<T>> =
        map<T, OnlineUiState<T>> { OnlineUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(tag, "Online stream error", root)
                emit(OnlineUiState.Error(root.message ?: "Failed to sync online data"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = OnlineUiState.Loading
            )

    val publicServers: StateFlow<OnlineUiState<List<McServer>>> =
        repository.observePublicServers().toUiState("OnlineServers")

    val publishedRobligGames: StateFlow<OnlineUiState<List<RobligGame>>> =
        repository.observePublishedRobligGames().toUiState("RobligGames")

    val myRobligGames: StateFlow<OnlineUiState<List<RobligGame>>> =
        repository.observeMyRobligGames().toUiState("MyRobligGames")
}
