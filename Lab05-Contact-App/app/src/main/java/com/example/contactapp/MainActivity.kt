package com.example.contactapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.contactapp.data.database.ContactDatabase
import com.example.contactapp.data.repository.ContactRepository
import com.example.contactapp.ui.AppNavigation
import com.example.contactapp.ui.theme.ContactAppTheme
import com.example.contactapp.viewmodel.ContactViewModel
import com.example.contactapp.viewmodel.ContactViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: ContactViewModel by viewModels {
        val database = ContactDatabase.getDatabase(applicationContext)
        val repository = ContactRepository(database.contactDao())
        ContactViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedDarkMode = prefs.getBoolean(KEY_DARK_MODE, false)

        setContent {
            var darkTheme by rememberSaveable { mutableStateOf(savedDarkMode) }

            ContactAppTheme(darkTheme = darkTheme) {
                AppNavigation(
                    viewModel = viewModel,
                    darkTheme = darkTheme,
                    onToggleDarkTheme = {
                        darkTheme = !darkTheme
                        prefs.edit().putBoolean(KEY_DARK_MODE, darkTheme).apply()
                    }
                )
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "contact_app_prefs"
        private const val KEY_DARK_MODE = "dark_mode"
    }
}
