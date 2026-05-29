package com.azyzyy.noteme

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.azyzyy.noteme.navigation.NoteNavGraph
import com.azyzyy.noteme.ui.theme.NoteMeTheme
import com.azyzyy.noteme.ui.viewmodel.AuthState
import com.azyzyy.noteme.ui.viewmodel.AuthViewModel
import com.azyzyy.noteme.ui.viewmodel.NoteViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var authViewModel: AuthViewModel
    private lateinit var noteViewModel: NoteViewModel

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* user responded, proceed regardless */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Request POST_NOTIFICATIONS permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        noteViewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            noteViewModel.setUser(currentUser.uid, isOnline = true)
        }

        lifecycleScope.launch {
            authViewModel.authState.collect { state ->
                if (state is AuthState.Success) {
                    noteViewModel.setUser(state.user.uid, isOnline = true)
                }
            }
        }

        setContent {
            NoteMeTheme {
                val navController = rememberNavController()
                NoteNavGraph(
                    navController = navController,
                    authViewModel = authViewModel,
                    noteViewModel = noteViewModel,
                    isLoggedIn = currentUser != null
                )
            }
        }
    }
}
