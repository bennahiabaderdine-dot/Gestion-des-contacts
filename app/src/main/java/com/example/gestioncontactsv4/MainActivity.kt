package com.example.gestioncontactsv4
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import com.google.android.material.appbar.MaterialToolbar
import com.example.gestioncontactsv4.ui.ListeContactsFragment
import com.example.gestioncontactsv4.ui.ParametresFragment
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val toolbar=findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        supportFragmentManager.addOnBackStackChangedListener {
            val showBack=supportFragmentManager.backStackEntryCount > 0
            supportActionBar?.setDisplayHomeAsUpEnabled(showBack)
            supportActionBar?.setDisplayShowHomeEnabled(showBack)
        }
        if (savedInstanceState==null) {
            supportFragmentManager.commit {
                replace(
                    R.id.fragment_container,
                    ListeContactsFragment()
                )
            }
        }
    }
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home-> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            R.id.menu_parametres-> {
                supportFragmentManager.commit {
                    replace(R.id.fragment_container,
                        ParametresFragment())
                    addToBackStack(null)
                }
                true
            }
            else->super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack()
            true
        } else {
            super.onSupportNavigateUp()
        }
    }
}
