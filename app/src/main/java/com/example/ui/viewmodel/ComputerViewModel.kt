package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiClient
import com.example.data.model.Computer
import com.example.data.model.ComputerRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

sealed interface ComputerListUiState {
    object Loading : ComputerListUiState
    data class Success(val computers: List<Computer>) : ComputerListUiState
    data class Error(val errorMsg: String) : ComputerListUiState
}

sealed interface ComputerDetailUiState {
    object Loading : ComputerDetailUiState
    data class Success(val computer: Computer) : ComputerDetailUiState
    data class Error(val errorMsg: String) : ComputerDetailUiState
}

sealed interface OperationUiState {
    object Idle : OperationUiState
    object Loading : OperationUiState
    data class Success(val message: String) : OperationUiState
    data class Error(val errorMsg: String) : OperationUiState
}

class ComputerViewModel(application: Application) : AndroidViewModel(application) {

    private val _computersState = MutableStateFlow<ComputerListUiState>(ComputerListUiState.Loading)
    val computersState: StateFlow<ComputerListUiState> = _computersState.asStateFlow()

    private val _detailState = MutableStateFlow<ComputerDetailUiState>(ComputerDetailUiState.Loading)
    val detailState: StateFlow<ComputerDetailUiState> = _detailState.asStateFlow()

    private val _operationState = MutableStateFlow<OperationUiState>(OperationUiState.Idle)
    val operationState: StateFlow<OperationUiState> = _operationState.asStateFlow()

    fun resetOperationState() {
        _operationState.value = OperationUiState.Idle
    }

    private fun getAuthHeader(token: String): String {
        return if (token.startsWith("Bearer ", ignoreCase = true)) token else "Bearer $token"
    }

    fun fetchComputers(token: String) {
        viewModelScope.launch {
            _computersState.value = ComputerListUiState.Loading
            try {
                val header = getAuthHeader(token)
                val response = ApiClient.apiService.getComputers(header)
                val rawBody = response.body()?.string() ?: response.errorBody()?.string() ?: ""

                if (response.isSuccessful) {
                    val computersList = parseComputersList(rawBody)
                    _computersState.value = ComputerListUiState.Success(computersList)
                } else {
                    _computersState.value = ComputerListUiState.Error("Gagal mengambil data (${response.code()})")
                }
            } catch (e: Exception) {
                _computersState.value = ComputerListUiState.Error(e.localizedMessage ?: "Koneksi Bermasalah")
            }
        }
    }

    fun fetchComputerById(token: String, id: Int) {
        viewModelScope.launch {
            _detailState.value = ComputerDetailUiState.Loading
            try {
                val header = getAuthHeader(token)
                val response = ApiClient.apiService.getComputerById(header, id)
                val rawBody = response.body()?.string() ?: response.errorBody()?.string() ?: ""

                if (response.isSuccessful) {
                    val computer = parseSingleComputer(rawBody)
                    if (computer != null) {
                        _detailState.value = ComputerDetailUiState.Success(computer)
                    } else {
                        _detailState.value = ComputerDetailUiState.Error("Format data komputer tidak valid.")
                    }
                } else {
                    _detailState.value = ComputerDetailUiState.Error("Gagal mengambil detail (${response.code()})")
                }
            } catch (e: Exception) {
                _detailState.value = ComputerDetailUiState.Error(e.localizedMessage ?: "Koneksi Bermasalah")
            }
        }
    }

    fun addComputer(
        token: String,
        nama: String,
        merek: String,
        jenis: String,
        spesifikasi: String,
        status: String
    ) {
        viewModelScope.launch {
            _operationState.value = OperationUiState.Loading
            try {
                val header = getAuthHeader(token)
                val mediaType = "application/json; charset=utf-8".toMediaType()
                
                // Create JSON combining different potential keys for safety
                val jsonObject = JSONObject().apply {
                    put("name", nama)
                    put("nama", nama)
                    put("nama_komputer", nama)
                    put("brand", merek)
                    put("merek", merek)
                    put("merek_komputer", merek)
                    put("type", jenis)
                    put("jenis", jenis)
                    put("jenis_komputer", jenis)
                    put("spec", spesifikasi)
                    put("spesifikasi", spesifikasi)
                    put("status", status)
                }
                val requestBody = jsonObject.toString().toRequestBody(mediaType)

                val response = ApiClient.apiService.addComputer(header, requestBody)
                val rawBody = response.body()?.string() ?: response.errorBody()?.string() ?: ""

                if (response.isSuccessful) {
                    _operationState.value = OperationUiState.Success("Komputer Berhasil Ditambahkan!")
                    fetchComputers(token) // Refresh list
                } else {
                    var errorMsg = "Gagal menambah data (${response.code()})"
                    try {
                        val parsed = JSONObject(rawBody)
                        if (parsed.has("message")) errorMsg = parsed.getString("message")
                    } catch (e: Exception) { /* ignore */ }
                    _operationState.value = OperationUiState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _operationState.value = OperationUiState.Error(e.localizedMessage ?: "Koneksi Bermasalah")
            }
        }
    }

    fun updateComputer(
        token: String,
        id: Int,
        nama: String,
        merek: String,
        jenis: String,
        spesifikasi: String,
        status: String
    ) {
        viewModelScope.launch {
            _operationState.value = OperationUiState.Loading
            try {
                val header = getAuthHeader(token)
                val mediaType = "application/json; charset=utf-8".toMediaType()

                // Create JSON combining different potential keys for safety
                val jsonObject = JSONObject().apply {
                    put("name", nama)
                    put("nama", nama)
                    put("nama_komputer", nama)
                    put("brand", merek)
                    put("merek", merek)
                    put("merek_komputer", merek)
                    put("type", jenis)
                    put("jenis", jenis)
                    put("jenis_komputer", jenis)
                    put("spec", spesifikasi)
                    put("spesifikasi", spesifikasi)
                    put("status", status)
                }
                val requestBody = jsonObject.toString().toRequestBody(mediaType)

                val response = ApiClient.apiService.updateComputer(header, id, requestBody)
                val rawBody = response.body()?.string() ?: response.errorBody()?.string() ?: ""

                if (response.isSuccessful) {
                    _operationState.value = OperationUiState.Success("Data Komputer Berhasil Diperbarui!")
                    fetchComputers(token) // Refresh list
                } else {
                    var errorMsg = "Gagal memperbarui data (${response.code()})"
                    try {
                        val parsed = JSONObject(rawBody)
                        if (parsed.has("message")) errorMsg = parsed.getString("message")
                    } catch (e: Exception) { /* ignore */ }
                    _operationState.value = OperationUiState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _operationState.value = OperationUiState.Error(e.localizedMessage ?: "Koneksi Bermasalah")
            }
        }
    }

    fun deleteComputer(token: String, id: Int) {
        viewModelScope.launch {
            _operationState.value = OperationUiState.Loading
            try {
                val header = getAuthHeader(token)
                val response = ApiClient.apiService.deleteComputer(header, id)
                val rawBody = response.body()?.string() ?: response.errorBody()?.string() ?: ""

                if (response.isSuccessful) {
                    _operationState.value = OperationUiState.Success("Komputer Berhasil Dihapus!")
                    fetchComputers(token) // Refresh list
                } else {
                    var errorMsg = "Gagal menghapus data (${response.code()})"
                    try {
                        val parsed = JSONObject(rawBody)
                        if (parsed.has("message")) errorMsg = parsed.getString("message")
                    } catch (e: Exception) { /* ignore */ }
                    _operationState.value = OperationUiState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _operationState.value = OperationUiState.Error(e.localizedMessage ?: "Koneksi Bermasalah")
            }
        }
    }

    private fun parseComputersList(rawBody: String): List<Computer> {
        val list = mutableListOf<Computer>()
        try {
            val trimmed = rawBody.trim()
            if (trimmed.startsWith("[")) {
                val arr = JSONArray(trimmed)
                for (i in 0 until arr.length()) {
                    list.add(Computer.fromJson(arr.getJSONObject(i)))
                }
            } else if (trimmed.startsWith("{")) {
                val obj = JSONObject(trimmed)
                val dataArray = when {
                    obj.has("data") -> obj.optJSONArray("data")
                    obj.has("computers") -> obj.optJSONArray("computers")
                    obj.has("komputers") -> obj.optJSONArray("komputers")
                    obj.has("komputer") -> obj.optJSONArray("komputer")
                    else -> null
                }
                if (dataArray != null) {
                    for (i in 0 until dataArray.length()) {
                        list.add(Computer.fromJson(dataArray.getJSONObject(i)))
                    }
                } else {
                    // Try to parse a single computer response wrapped in "data" or as root
                    val singleObj = if (obj.has("data")) obj.optJSONObject("data") else obj
                    if (singleObj != null && (singleObj.has("id") || singleObj.has("name") || singleObj.has("nama"))) {
                        list.add(Computer.fromJson(singleObj))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun parseSingleComputer(rawBody: String): Computer? {
        try {
            val trimmed = rawBody.trim()
            if (trimmed.startsWith("{")) {
                val obj = JSONObject(trimmed)
                val targetObj = if (obj.has("data") && !obj.isNull("data")) {
                    obj.optJSONObject("data") ?: obj
                } else {
                    obj
                }
                return Computer.fromJson(targetObj)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }
}
