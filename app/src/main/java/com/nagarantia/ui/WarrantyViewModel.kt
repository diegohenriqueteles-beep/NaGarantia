package com.nagarantia.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nagarantia.data.AppDatabase
import com.nagarantia.data.Warranty
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class WarrantyViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).warrantyDao()

    /** Ordenadas pelo vencimento mais próximo. */
    val items = dao.observeAll()
        .map { list -> list.sortedBy { it.expiry } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun add(name: String, photoPath: String?, purchaseEpochDay: Long, months: Int, days: Int = 0) {
        viewModelScope.launch { dao.insert(Warranty(name = name, photoPath = photoPath, purchaseEpochDay = purchaseEpochDay, months = months, days = days)) }
    }

    fun remove(w: Warranty) {
        viewModelScope.launch {
            dao.delete(w.id)
            w.photoPath?.let { File(it).delete() }
        }
    }
}
