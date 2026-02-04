package com.example.datamahasiswa.data

import com.example.datamahasiswa.model.Student
import io.github.jan.supabase.gotrue.GoTrueClient
import io.github.jan.supabase.postgrest.PostgrestClient
import io.github.jan.supabase.postgrest.response.PostgrestResponse

class SupabaseRepository {

    private val supabaseUrl = "YOUR_SUPABASE_URL"
    private val supabaseKey = "YOUR_SUPABASE_ANON_KEY"

    val client = PostgrestClient(supabaseUrl, supabaseKey)
    val auth = GoTrueClient(supabaseUrl, supabaseKey)

    // ---------- LOGIN ----------
    suspend fun login(email: String, password: String): Boolean {
        return try {
            val session = auth.signIn(email = email, password = password)
            session.user != null
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ---------- FETCH STUDENTS ----------
    suspend fun fetchStudents(): List<Student> {
        return try {
            val response: PostgrestResponse<Student> = client.from("students").select().execute()
            if (response.error != null) {
                throw Exception(response.error.message)
            }
            response.data ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // ---------- ADD STUDENT ----------
    suspend fun addStudent(student: Student): Boolean {
        return try {
            val response: PostgrestResponse<Student> = client.from("students").insert(student).execute()
            response.error == null
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ---------- UPDATE STUDENT ----------
    suspend fun updateStudent(id: Int, student: Student): Boolean {
        return try {
            val response: PostgrestResponse<Student> = client.from("students")
                .update(student)
                .eq("id", id)
                .execute()
            response.error == null
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    // ---------- DELETE STUDENT ----------
    suspend fun deleteStudent(id: Int): Boolean {
        return try {
            val response: PostgrestResponse<Student> = client.from("students")
                .delete()
                .eq("id", id)
                .execute()
            response.error == null
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun close() {
        // Tutup koneksi jika perlu
    }
}
