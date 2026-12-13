package com.example.grsgot.ui

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.example.grsgot.R
import com.example.grsgot.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHost.navController

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        // Клик по НЕ выбранной вкладке
        binding.bottomNav.setOnItemSelectedListener { item ->
            navigateToTab(item.itemId)
            true
        }
        binding.bottomNav.setOnItemReselectedListener { item ->
            navigateToTab(item.itemId)
        }
    }

    private fun navigateToTab(destinationId: Int) {
        val currentId = navController.currentDestination?.id
        Log.d("BottomNav", "navigateToTab: current=$currentId, target=$destinationId")

        if (currentId == destinationId) {
            Log.d("BottomNav", "already on this tab, skip")
            return
        }

        val options = NavOptions.Builder()
            .setLaunchSingleTop(true)
            .setPopUpTo(navController.graph.startDestinationId, inclusive = false)
            .build()

        navController.navigate(destinationId, null, options)
    }
}