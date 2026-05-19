package com.karunaduvanya.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.karunaduvanya.data.AnimalEntity
import com.karunaduvanya.data.AppDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class WikiViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.animalDao()

    private val _animals = MutableStateFlow<List<AnimalEntity>>(emptyList())
    val animals: StateFlow<List<AnimalEntity>> = _animals

    init {
        // Pre-populate DB if empty (Offline-first approach)
        viewModelScope.launch {
            val initialData = listOf(
                AnimalEntity("elephant", "Asian Elephant", "🐘", "The Asian elephant is the largest land mammal in India.", "Stay calm, do not approach, keep lights off at night."),
                AnimalEntity("tiger", "Bengal Tiger", "🐅", "An apex predator primarily found in dense forests.", "Do not turn your back and run, make yourself look big."),
                AnimalEntity("boar", "Wild Boar", "🐗", "Known for being aggressive if threatened.", "Give them a wide berth, climb to higher ground if charged."),
                AnimalEntity("leopard", "Leopard", "🐆", "Highly adaptable and often found near human settlements.", "Make noise, do not leave livestock unprotected."),
                AnimalEntity("gaur", "Gaur (Indian Bison)", "🐃", "The largest extant bovine, very muscular and strong.", "Do not startle, back away slowly.")
            )
            
            // Insert mock data
            dao.insertAnimals(initialData)

            // Observe data
            dao.getAllAnimals().collectLatest { dbAnimals ->
                _animals.value = dbAnimals
            }
        }
    }
}
