package com.example.bibliotecaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibliotecaapp.model.Book
import com.example.bibliotecaapp.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.net.ConnectException

class BookViewModel(private val repository: BookRepository) : ViewModel() {

    private val _books = MutableStateFlow<List<Book>>(emptyList())
    val books: StateFlow<List<Book>> = _books

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        getBooks()
    }

    fun getBooks() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _books.value = repository.getBooks()
            } catch (e: ConnectException) {
                _errorMessage.value = "Error: El servidor Flask no responde o no hay conexión."
            } catch (e: Exception) {
                _errorMessage.value = "Error al obtener libros: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addBook(book: Book, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                repository.addBook(book)
                getBooks() // Recargar lista
                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = "Error al agregar libro: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateBook(id: Int, book: Book, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                repository.updateBook(id, book)
                getBooks()
                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = "Error al actualizar libro: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteBook(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                repository.deleteBook(id)
                getBooks()
            } catch (e: Exception) {
                _errorMessage.value = "Error al eliminar libro: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
