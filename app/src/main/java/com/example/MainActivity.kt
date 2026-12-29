package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.backup.BackupPrefs
import com.example.data.local.CategoryPrefs
import com.example.data.local.HisabatiDatabase
import com.example.data.repository.HisabatiRepository
import com.example.ui.HisabatiApp
import com.example.ui.theme.HisabatiTheme
import com.example.ui.viewmodel.HisabatiViewModel
import com.example.ui.viewmodel.HisabatiViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        val database = HisabatiDatabase.getInstance(applicationContext)
        val repository = HisabatiRepository(database)
        val backupPrefs = BackupPrefs(applicationContext)
        val categoryPrefs = CategoryPrefs(applicationContext)
        val factory = HisabatiViewModelFactory(repository, backupPrefs, categoryPrefs)
        val viewModel = ViewModelProvider(this, factory)[HisabatiViewModel::class.java]

        setContent {
            HisabatiTheme {
                HisabatiApp(viewModel = viewModel)
            }
        }
    }
}
