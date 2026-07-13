package com.example.data.model

import org.json.JSONObject

data class Computer(
    val id: Int?,
    val name: String?,
    val nama: String?,
    val nama_komputer: String?,
    val brand: String?,
    val merek: String?,
    val merek_komputer: String?,
    val type: String?,
    val jenis: String?,
    val jenis_komputer: String?,
    val spec: String?,
    val spesifikasi: String?,
    val status: String?,
    val created_at: String?,
    val updated_at: String?
) {
    val displayName: String get() = nama_komputer ?: nama ?: name ?: "Komputer #$id"
    val displayMerek: String get() = merek_komputer ?: merek ?: brand ?: "Default Brand"
    val displayJenis: String get() = jenis_komputer ?: jenis ?: type ?: "PC"
    val displaySpesifikasi: String get() = spesifikasi ?: spec ?: "Standar"
    val displayStatus: String get() = status ?: "Baik"

    companion object {
        fun fromJson(obj: JSONObject): Computer {
            return Computer(
                id = if (obj.has("id")) obj.optInt("id") else null,
                name = if (obj.has("name") && !obj.isNull("name")) obj.optString("name") else null,
                nama = if (obj.has("nama") && !obj.isNull("nama")) obj.optString("nama") else null,
                nama_komputer = if (obj.has("nama_komputer") && !obj.isNull("nama_komputer")) obj.optString("nama_komputer") else null,
                brand = if (obj.has("brand") && !obj.isNull("brand")) obj.optString("brand") else null,
                merek = if (obj.has("merek") && !obj.isNull("merek")) obj.optString("merek") else null,
                merek_komputer = if (obj.has("merek_komputer") && !obj.isNull("merek_komputer")) obj.optString("merek_komputer") else null,
                type = if (obj.has("type") && !obj.isNull("type")) obj.optString("type") else null,
                jenis = if (obj.has("jenis") && !obj.isNull("jenis")) obj.optString("jenis") else null,
                jenis_komputer = if (obj.has("jenis_komputer") && !obj.isNull("jenis_komputer")) obj.optString("jenis_komputer") else null,
                spec = if (obj.has("spec") && !obj.isNull("spec")) obj.optString("spec") else null,
                spesifikasi = if (obj.has("spesifikasi") && !obj.isNull("spesifikasi")) obj.optString("spesifikasi") else null,
                status = if (obj.has("status") && !obj.isNull("status")) obj.optString("status") else null,
                created_at = if (obj.has("created_at") && !obj.isNull("created_at")) obj.optString("created_at") else null,
                updated_at = if (obj.has("updated_at") && !obj.isNull("updated_at")) obj.optString("updated_at") else null
            )
        }
    }
}

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val password_confirmation: String,
    val passworconfirmation: String // Safe backup in case of typo in exam sheet
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class ComputerRequest(
    val name: String,
    val nama: String,
    val nama_komputer: String,
    val brand: String,
    val merek: String,
    val merek_komputer: String,
    val type: String,
    val jenis: String,
    val jenis_komputer: String,
    val spec: String,
    val spesifikasi: String,
    val status: String
) {
    companion object {
        fun createUnified(
            namaInput: String,
            merekInput: String,
            jenisInput: String,
            spesifikasiInput: String,
            statusInput: String
        ): ComputerRequest {
            // Fills out all potential naming conventions so the server receives its preferred keys
            return ComputerRequest(
                name = namaInput,
                nama = namaInput,
                nama_komputer = namaInput,
                brand = merekInput,
                merek = merekInput,
                merek_komputer = merekInput,
                type = jenisInput,
                jenis = jenisInput,
                jenis_komputer = jenisInput,
                spec = spesifikasiInput,
                spesifikasi = spesifikasiInput,
                status = statusInput
            )
        }
    }
}
