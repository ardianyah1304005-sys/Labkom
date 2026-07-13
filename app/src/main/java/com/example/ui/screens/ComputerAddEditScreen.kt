package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.ComputerDetailUiState
import com.example.ui.viewmodel.ComputerViewModel
import com.example.ui.viewmodel.OperationUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComputerAddEditScreen(
    computerViewModel: ComputerViewModel,
    authToken: String,
    computerId: Int?, // Null if adding, Int if editing
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val isEditMode = computerId != null

    // Form states
    var nama by remember { mutableStateOf("") }
    var merek by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("PC") }
    var spesifikasi by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Baik") }

    // Dropdown states
    var jenisExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    val detailState by computerViewModel.detailState.collectAsState()
    val operationState by computerViewModel.operationState.collectAsState()

    // Types & Statuses
    val jenisList = listOf("PC", "Laptop", "Server", "All-in-One")
    val statusList = listOf("Baik", "Rusak", "Sedang Diperbaiki")

    // If edit mode, fetch details once
    LaunchedEffect(computerId, authToken) {
        if (isEditMode && computerId != null) {
            computerViewModel.fetchComputerById(authToken, computerId)
        } else {
            // Reset state to empty if adding
            nama = ""
            merek = ""
            jenis = "PC"
            spesifikasi = ""
            status = "Baik"
        }
    }

    // Prefill form when detail fetched successfully
    LaunchedEffect(detailState) {
        if (isEditMode) {
            when (val state = detailState) {
                is ComputerDetailUiState.Success -> {
                    val comp = state.computer
                    nama = comp.displayName
                    merek = comp.displayMerek
                    jenis = comp.displayJenis
                    spesifikasi = comp.displaySpesifikasi
                    status = comp.displayStatus
                }
                else -> {}
            }
        }
    }

    // Handle operations status
    LaunchedEffect(operationState) {
        when (val state = operationState) {
            is OperationUiState.Success -> {
                Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                computerViewModel.resetOperationState()
                onNavigateBack()
            }
            is OperationUiState.Error -> {
                Toast.makeText(context, state.errorMsg, Toast.LENGTH_LONG).show()
                computerViewModel.resetOperationState()
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Komputer" else "Tambah Komputer Baru") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // If loading details in Edit mode
                if (isEditMode && detailState is ComputerDetailUiState.Loading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    // Form fields

                    // Nama Komputer
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Komputer") },
                        placeholder = { Text("Contoh: PC-LAB-01") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Computer, contentDescription = "Nama Icon") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_nama_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Merek
                    OutlinedTextField(
                        value = merek,
                        onValueChange = { merek = it },
                        label = { Text("Merek / Brand") },
                        placeholder = { Text("Contoh: ASUS, Lenovo, Dell") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Label, contentDescription = "Merek Icon") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_merek_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Jenis Komputer (Dropdown Menu)
                    ExposedDropdownMenuBox(
                        expanded = jenisExpanded,
                        onExpandedChange = { jenisExpanded = !jenisExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = jenis,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Jenis Komputer") },
                            leadingIcon = { Icon(imageVector = Icons.Default.Category, contentDescription = "Jenis Icon") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jenisExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                                .testTag("form_jenis_dropdown"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = jenisExpanded,
                            onDismissRequest = { jenisExpanded = false }
                        ) {
                            jenisList.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        jenis = option
                                        jenisExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Spesifikasi
                    OutlinedTextField(
                        value = spesifikasi,
                        onValueChange = { spesifikasi = it },
                        label = { Text("Spesifikasi Komputer") },
                        placeholder = { Text("Contoh: Intel i7, 16GB RAM, 512GB SSD") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Settings, contentDescription = "Specs Icon") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("form_spesifikasi_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // Status (Dropdown Menu)
                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = { statusExpanded = !statusExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = status,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Status") },
                            leadingIcon = { Icon(imageVector = Icons.Default.Info, contentDescription = "Status Icon") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                                .testTag("form_status_dropdown"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = statusExpanded,
                            onDismissRequest = { statusExpanded = false }
                        ) {
                            statusList.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        status = option
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Submit Button
                    Button(
                        onClick = {
                            if (nama.isBlank() || merek.isBlank() || spesifikasi.isBlank()) {
                                Toast.makeText(context, "Semua kolom form harus diisi!", Toast.LENGTH_SHORT).show()
                            } else {
                                if (isEditMode && computerId != null) {
                                    computerViewModel.updateComputer(
                                        token = authToken,
                                        id = computerId,
                                        nama = nama.trim(),
                                        merek = merek.trim(),
                                        jenis = jenis,
                                        spesifikasi = spesifikasi.trim(),
                                        status = status
                                    )
                                } else {
                                    computerViewModel.addComputer(
                                        token = authToken,
                                        nama = nama.trim(),
                                        merek = merek.trim(),
                                        jenis = jenis,
                                        spesifikasi = spesifikasi.trim(),
                                        status = status
                                    )
                                }
                            }
                        },
                        enabled = operationState !is OperationUiState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("form_submit_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (operationState is OperationUiState.Loading) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Text(
                                text = if (isEditMode) "Simpan Perubahan" else "Tambahkan Komputer",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
