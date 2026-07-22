package com.example.rotiseria.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rotiseria.data.model.MenuItemEntity
import com.example.rotiseria.data.repository.RotiseriaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MenuViewModel(private val repository: RotiseriaRepository) : ViewModel() {

    private val _selectedCategory = MutableStateFlow("Todos")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val categories = listOf(
        "Todos",
        "Pollos y Parrilla",
        "Empanadas y Pizzas",
        "Platos Principales",
        "Guarniciones",
        "Bebidas",
        "Promos"
    )

    val menuItems: StateFlow<List<MenuItemEntity>> = combine(
        repository.allMenuItems,
        _selectedCategory,
        _searchQuery
    ) { items, category, query ->
        items.filter { item ->
            val matchesCategory = (category == "Todos" || item.category.equals(category, ignoreCase = true))
            val matchesQuery = query.isBlank() || item.name.contains(query, ignoreCase = true) || item.description.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun toggleAvailability(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.updateMenuItem(item.copy(isAvailable = !item.isAvailable))
        }
    }

    fun toggleSpecial(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.updateMenuItem(item.copy(isSpecial = !item.isSpecial))
        }
    }

    fun saveMenuItem(
        id: Int = 0,
        name: String,
        description: String,
        price: Double,
        category: String,
        isAvailable: Boolean,
        isSpecial: Boolean,
        estimatedMinutes: Int
    ) {
        viewModelScope.launch {
            val item = MenuItemEntity(
                id = id,
                name = name.trim(),
                description = description.trim(),
                price = price,
                category = category,
                isAvailable = isAvailable,
                isSpecial = isSpecial,
                estimatedMinutes = estimatedMinutes
            )
            if (id == 0) {
                repository.insertMenuItem(item)
            } else {
                repository.updateMenuItem(item)
            }
        }
    }

    fun deleteMenuItem(id: Int) {
        viewModelScope.launch {
            repository.deleteMenuItem(id)
        }
    }
}

class MenuViewModelFactory(private val repository: RotiseriaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MenuViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MenuViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
