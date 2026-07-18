package com.example.bibliotecaapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.bibliotecaapp.model.Book
import com.example.bibliotecaapp.viewmodel.BookViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookFormScreen(
    navController: NavController,
    viewModel: BookViewModel,
    bookId: Int? = null,
    initialTitle: String = "",
    initialAuthor: String = "",
    initialYear: String = ""
) {
    val isEditMode = bookId != null

    var title by remember { mutableStateOf(initialTitle) }
    var author by remember { mutableStateOf(initialAuthor) }
    var year by remember { mutableStateOf(initialYear) }
    
    var titleError by remember { mutableStateOf(false) }
    var authorError by remember { mutableStateOf(false) }
    var yearError by remember { mutableStateOf(false) }

    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Editar Libro" else "Nuevo Libro") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { 
                    title = it
                    titleError = it.isBlank()
                },
                label = { Text("Título") },
                isError = titleError,
                supportingText = { if (titleError) Text("El título es obligatorio") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = author,
                onValueChange = { 
                    author = it
                    authorError = it.isBlank()
                },
                label = { Text("Autor") },
                isError = authorError,
                supportingText = { if (authorError) Text("El autor es obligatorio") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = year,
                onValueChange = { 
                    year = it
                    yearError = it.isBlank() || it.toIntOrNull() == null
                },
                label = { Text("Año") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = yearError,
                supportingText = { if (yearError) Text("Ingrese un año válido") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val isTitleValid = title.isNotBlank()
                    val isAuthorValid = author.isNotBlank()
                    val isYearValid = year.isNotBlank() && year.toIntOrNull() != null

                    titleError = !isTitleValid
                    authorError = !isAuthorValid
                    yearError = !isYearValid

                    if (isTitleValid && isAuthorValid && isYearValid) {
                        val book = Book(
                            id = bookId ?: 0,
                            title = title,
                            author = author,
                            year = year.toInt()
                        )
                        if (isEditMode) {
                            viewModel.updateBook(book.id, book) {
                                navController.navigateUp()
                            }
                        } else {
                            viewModel.addBook(book) {
                                navController.navigateUp()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Guardar")
                }
            }
        }
    }
}
