package com.example.bibliotecaapp.repository

import com.example.bibliotecaapp.model.Book
import com.example.bibliotecaapp.network.ApiService

class BookRepository(private val apiService: ApiService) {
    suspend fun getBooks(): List<Book> = apiService.getBooks()
    
    suspend fun addBook(book: Book): Book = apiService.addBook(book)
    
    suspend fun updateBook(id: Int, book: Book): Book = apiService.updateBook(id, book)
    
    suspend fun deleteBook(id: Int) = apiService.deleteBook(id)
}
