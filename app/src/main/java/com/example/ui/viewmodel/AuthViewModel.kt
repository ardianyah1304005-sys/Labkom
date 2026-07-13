package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiClient
import com.example.data.preferences.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

sealed interface AuthUiState {
    object Idle : AuthUiState
    object Loading : AuthUiState
    data class Success(val message: String) : AuthUiState
    data class Error(val errorMsg: String) : AuthUiState
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesManager = PreferencesManager(application)

    val tokenState: StateFlow<String?> = preferencesManager.authTokenFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val userEmailState: StateFlow<String?> = preferencesManager.userEmailFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val userNameState: StateFlow<String?> = preferencesManager.userNameFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _registerState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val registerState: StateFlow<AuthUiState> = _registerState.asStateFlow()

    private val _loginState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val loginState: StateFlow<AuthUiState> = _loginState.asStateFlow()

    fun resetStates() {
        _registerState.value = AuthUiState.Idle
        _loginState.value = AuthUiState.Idle
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _registerState.value = AuthUiState.Loading
            try {
                val mediaType = "application/json; charset=utf-8".toMediaType()
                val jsonObject = JSONObject().apply {
                    put("name", name)
                    put("email", email)
                    put("password", password)
                    put("password_confirmation", password)
                    put("passworconfirmation", password) // Safe fallback for exam paper typo
                }
                val requestBody = jsonObject.toString().toRequestBody(mediaType)

                val response = ApiClient.apiService.register(requestBody)
                val rawBody = response.body()?.string() ?: response.errorBody()?.string() ?: ""

                if (response.isSuccessful) {
                    var msg = "Pendaftaran Berhasil!"
                    try {
                        val parsed = JSONObject(rawBody)
                        if (parsed.has("message")) msg = parsed.getString("message")
                    } catch (e: Exception) {
                        // ignore
                    }
                    _registerState.value = AuthUiState.Success(msg)
                } else {
                    var errorMsg = "Pendaftaran Gagal (${response.code()})"
                    try {
                        val parsed = JSONObject(rawBody)
                        if (parsed.has("message")) {
                            errorMsg = parsed.getString("message")
                        } else if (parsed.has("errors")) {
                            val errors = parsed.getJSONObject("errors")
                            val keys = errors.keys()
                            val sb = StringBuilder()
                            while (keys.hasNext()) {
                                val key = keys.next()
                                val arr = errors.optJSONArray(key)
                                if (arr != null) {
                                    for (i in 0 until arr.length()) {
                                        sb.append(arr.getString(i)).append("\n")
                                    }
                                } else {
                                    sb.append(errors.optString(key)).append("\n")
                                }
                            }
                            if (sb.isNotEmpty()) errorMsg = sb.toString().trim()
                        }
                    } catch (e: Exception) {
                        // ignore
                    }
                    _registerState.value = AuthUiState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _registerState.value = AuthUiState.Error(e.localizedMessage ?: "Koneksi Bermasalah")
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = AuthUiState.Loading
            try {
                val mediaType = "application/json; charset=utf-8".toMediaType()
                val jsonObject = JSONObject().apply {
                    put("email", email)
                    put("password", password)
                }
                val requestBody = jsonObject.toString().toRequestBody(mediaType)

                // Try primary endpoint (/auth/login)
                var response = ApiClient.apiService.login(requestBody)
                
                // Fallback to (/login) if /auth/login returns 404
                if (response.code() == 404) {
                    response = ApiClient.apiService.loginBackup(requestBody)
                }

                val rawBody = response.body()?.string() ?: response.errorBody()?.string() ?: ""

                if (response.isSuccessful) {
                    val token = extractToken(rawBody)
                    if (token != null) {
                        preferencesManager.saveAuthToken(token)
                        
                        // Try to extract user details
                        var userName = "User"
                        try {
                            val parsed = JSONObject(rawBody)
                            if (parsed.has("user")) {
                                val userObj = parsed.getJSONObject("user")
                                if (userObj.has("name")) userName = userObj.getString("name")
                            } else if (parsed.has("data")) {
                                val dataObj = parsed.optJSONObject("data")
                                if (dataObj != null && dataObj.has("name")) {
                                    userName = dataObj.getString("name")
                                }
                            }
                        } catch (e: Exception) {
                            // ignore
                        }
                        preferencesManager.saveUserData(email, userName)
                        _loginState.value = AuthUiState.Success("Login Berhasil!")
                    } else {
                        _loginState.value = AuthUiState.Error("Token tidak ditemukan dalam respon server.")
                    }
                } else {
                    var errorMsg = "Login Gagal (${response.code()})"
                    try {
                        val parsed = JSONObject(rawBody)
                        if (parsed.has("message")) {
                            errorMsg = parsed.getString("message")
                        } else if (parsed.has("error")) {
                            errorMsg = parsed.getString("error")
                        }
                    } catch (e: Exception) {
                        // ignore
                    }
                    _loginState.value = AuthUiState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _loginState.value = AuthUiState.Error(e.localizedMessage ?: "Koneksi Bermasalah")
            }
        }
    }

    private fun extractToken(rawBody: String): String? {
        try {
            val jsonObject = JSONObject(rawBody)
            if (jsonObject.has("token")) return jsonObject.getString("token")
            if (jsonObject.has("access_token")) return jsonObject.getString("access_token")
            
            if (jsonObject.has("data")) {
                val dataObj = jsonObject.optJSONObject("data")
                if (dataObj != null) {
                    if (dataObj.has("token")) return dataObj.getString("token")
                    if (dataObj.has("access_token")) return dataObj.getString("access_token")
                }
                val dataStr = jsonObject.optString("data", "")
                if (dataStr.length > 20) return dataStr
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }

    fun logout() {
        viewModelScope.launch {
            preferencesManager.clearSession()
            resetStates()
        }
    }
}
