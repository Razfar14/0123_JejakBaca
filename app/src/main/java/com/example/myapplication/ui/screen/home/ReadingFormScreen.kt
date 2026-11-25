package com.example.myapplication.ui.screen.home


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.model.MediaType
import com.example.myapplication.model.ReadingStatus
import com.example.myapplication.viewmodel.ReadingFormViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReadingFormScreen(
    readingId: String?,
    viewModel: ReadingFormViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(readingId) { viewModel.loadReadingForEdit(readingId) }
    LaunchedEffect(uiState.isSaveSuccess) { if (uiState.isSaveSuccess) onNavigateBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.isEditMode) "Edit Bacaan" else "Tambah Bacaan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (uiState.isLoadingInitialData) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            uiState.generalError?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            OutlinedTextField(
                value = uiState.title,
                onValueChange = viewModel::onTitleChange,
                label = { Text("Judul Bacaan *") },
                singleLine = true,
                isError = uiState.titleError != null,
                supportingText = { Text(uiState.titleError ?: "* Wajib diisi") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Tipe Media", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MediaType.entries.forEach { type ->
                    FilterChip(
                        selected = uiState.mediaType == type,
                        onClick = { viewModel.onMediaTypeChange(type) },
                        label = { Text(type.label) }
                    )
                }
            }

            Text("Status Bacaan (Opsional)", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReadingStatus.entries.forEach { status ->
                    FilterChip(
                        selected = uiState.status == status,
                        onClick = { viewModel.onStatusChange(status) },
                        label = { Text(status.label) }
                    )
                }
            }

            OutlinedTextField(
                value = uiState.currentChapterInput,
                onValueChange = viewModel::onCurrentChapterChange,
                label = { Text("Chapter Saat Ini (Opsional)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = uiState.currentChapterError != null,
                supportingText = uiState.currentChapterError?.let { err -> { Text(err) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.coverUrl,
                onValueChange = viewModel::onCoverUrlChange,
                label = { Text("Cover URL (Opsional)") },
                singleLine = true,
                isError = uiState.coverUrlError != null,
                supportingText = uiState.coverUrlError?.let { err -> { Text(err) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.description,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text("Deskripsi (Opsional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()
            Text("Catatan per Chapter (Opsional)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                OutlinedTextField(
                    value = uiState.noteChapterInput,
                    onValueChange = viewModel::onNoteChapterChange,
                    label = { Text("Ch.") },
                    singleLine = true,
                    isError = uiState.noteInputError != null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(85.dp)
                )
                OutlinedTextField(
                    value = uiState.noteContentInput,
                    onValueChange = viewModel::onNoteContentChange,
                    label = { Text("Catatan chapter") },
                    isError = uiState.noteInputError != null,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalIconButton(onClick = viewModel::addChapterNote, modifier = Modifier.padding(top = 8.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Catatan")
                }
            }

            uiState.noteInputError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            uiState.chapterNotes.forEach { note ->
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Chapter ${note.chapterNumber}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(note.content, style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(onClick = { viewModel.removeChapterNote(note.tempId) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = viewModel::submitForm,
                enabled = !uiState.isSaving,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (uiState.isSaving) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                else Text(if (uiState.isEditMode) "Simpan Perubahan" else "Tambah Bacaan")
            }
        }
    }
}