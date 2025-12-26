package com.example.notetakingapp

import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.notetakingapp.database.NoteDatabase
import com.example.notetakingapp.databinding.ActivityMainBinding
import com.example.notetakingapp.repository.NoteRepository
import com.example.notetakingapp.util.LocaleHelper
import com.example.notetakingapp.viewmodel.NoteViewModel
import com.example.notetakingapp.viewmodel.NoteViewModelFactory
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.NavController

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    lateinit var notesViewModel: NoteViewModel
    private lateinit var navController: NavController

    // FIX: apply persisted locale to base context so resources load in selected language
    override fun attachBaseContext(newBase: Context) {
        val lang = LocaleHelper.getPersistedLanguage(newBase)
        val context: ContextWrapper = if (lang != null) {
            LocaleHelper.setLocale(newBase, lang)
        } else {
            ContextWrapper(newBase)
        }
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // FIX: set the toolbar as the Activity's supportActionBar so fragment menus show up
        setSupportActionBar(binding.toolbar)
        // initial title (will be updated by NavController listener)
        supportActionBar?.title = getString(R.string.app_name)

        // set up navController for up-navigation and toolbar integration
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.fragmentContainerView) as NavHostFragment
        navController = navHostFragment.navController
        setupActionBarWithNavController(navController)

        // FIX: ensure toolbar title always reflects nav destination label (fallback if automatic title isn't applied)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            // destination.label may be a resource reference or raw text; set as title
            supportActionBar?.title = destination.label
        }

        setUpViewModel()

    }
    private fun setUpViewModel() {
    val noteRepository= NoteRepository(NoteDatabase(this))
        val viewModelProviderFactory= NoteViewModelFactory(application,noteRepository)
        notesViewModel= ViewModelProvider(this,viewModelProviderFactory)
            .get(NoteViewModel::class.java)
    }

    // handle up navigation using navController
    override fun onSupportNavigateUp(): Boolean {
        return ::navController.isInitialized && navController.navigateUp() || super.onSupportNavigateUp()
    }
}
