package com.example.datamahasiswa

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.datamahasiswa.data.SupabaseRepository
import com.example.datamahasiswa.model.Student
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val repository = SupabaseRepository()

    override fun onDestroy() {
        super.onDestroy()
        repository.close()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                var isLoggedIn by remember { mutableStateOf(false) }
                var showDetail by remember { mutableStateOf(false) }
                var students by remember { mutableStateOf<List<Student>>(emptyList()) }
                var editStudent by remember { mutableStateOf<Student?>(null) }
                var message by remember { mutableStateOf<String?>(null) }
                val scope = rememberCoroutineScope()

                Surface(modifier = Modifier.fillMaxSize()) {
                    when {
                        !isLoggedIn -> {
                            LoginScreen(repository = repository, onLoginSuccess = {
                                isLoggedIn = true
                                message = null
                            })
                        }
                        showDetail -> {
                            LaunchedEffect(Unit) {
                                students = try {
                                    repository.fetchStudents()
                                } catch (e: Exception) {
                                    Log.e("ERROR", "Fetch gagal: ${e.message}")
                                    emptyList()
                                }
                            }

                            StudentDetailScreen(
                                students = students,
                                onBack = {
                                    showDetail = false
                                    message = null
                                },
                                onEdit = { student ->
                                    editStudent = student
                                    showDetail = false
                                },
                                onDelete = { id ->
                                    scope.launch {
                                        val success = repository.deleteStudent(id)
                                        message = if (success) "Data berhasil dihapus" else "Gagal menghapus data"
                                        if (success) {
                                            students = repository.fetchStudents()
                                        }
                                    }
                                },
                                message = message
                            )
                        }
                        else -> {
                            StudentFormScreen(
                                repository = repository,
                                editStudent = editStudent,
                                onStudentSaved = { success ->
                                    scope.launch {
                                        if (success) {
                                            editStudent = null
                                            students = repository.fetchStudents()
                                            showDetail = true
                                            message = "Data berhasil ${if (editStudent == null) "disimpan" else "diupdate"}"
                                        } else {
                                            message = "Gagal ${if (editStudent == null) "menyimpan" else "mengupdate"} data"
                                        }
                                    }
                                },
                                onShowDetail = {
                                    scope.launch {
                                        students = repository.fetchStudents()
                                        showDetail = true
                                        message = null
                                    }
                                },
                                message = message
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun LoginScreen(
        repository: SupabaseRepository,
        onLoginSuccess: () -> Unit
    ) {
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var errorMessage by remember { mutableStateOf<String?>(null) }
        var loading by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Login", style = MaterialTheme.typography.headlineSmall)

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(onClick = {
                scope.launch {
                    loading = true
                    val success = repository.login(email, password)
                    loading = false
                    if (success) {
                        onLoginSuccess()
                    } else {
                        errorMessage = "Login gagal, cek email & password"
                    }
                }
            }) {
                Text("Login")
            }

            if (loading) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(8.dp)) }
        }
    }

    @Composable
    fun StudentFormScreen(
        repository: SupabaseRepository,
        editStudent: Student? = null,
        onStudentSaved: (Boolean) -> Unit,
        onShowDetail: () -> Unit,
        message: String? = null
    ) {
        val coroutineScope = rememberCoroutineScope()
        var nim by remember { mutableStateOf(editStudent?.nim ?: "") }
        var name by remember { mutableStateOf(editStudent?.name ?: "") }
        var tempat by remember { mutableStateOf(editStudent?.tempatLahir ?: "") }
        var tanggal by remember { mutableStateOf(editStudent?.tanggalLahir ?: "") }
        var fakultas by remember { mutableStateOf(editStudent?.fakultas ?: "") }
        var jurusan by remember { mutableStateOf(editStudent?.jurusan ?: "") }
        var ipk by remember { mutableStateOf(editStudent?.ipk?.toString() ?: "") }
        var loading by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                if (editStudent == null) "Input Data Mahasiswa" else "Edit Data Mahasiswa",
                style = MaterialTheme.typography.headlineSmall
            )

            Card(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    fun Modifier.inputField() = this.fillMaxWidth().padding(vertical = 4.dp)

                    OutlinedTextField(nim, { nim = it }, label = { Text("NIM") }, modifier = Modifier.inputField(), enabled = editStudent == null)
                    OutlinedTextField(name, { name = it }, label = { Text("Nama") }, modifier = Modifier.inputField())
                    OutlinedTextField(tempat, { tempat = it }, label = { Text("Tempat Lahir") }, modifier = Modifier.inputField())
                    OutlinedTextField(tanggal, { tanggal = it }, label = { Text("Tanggal Lahir (YYYY-MM-DD)") }, modifier = Modifier.inputField(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(fakultas, { fakultas = it }, label = { Text("Fakultas") }, modifier = Modifier.inputField())
                    OutlinedTextField(jurusan, { jurusan = it }, label = { Text("Jurusan") }, modifier = Modifier.inputField())
                    OutlinedTextField(ipk, { ipk = it }, label = { Text("IPK") }, modifier = Modifier.inputField(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))

                    Spacer(modifier = Modifier.height(8.dp))

                    Row {
                        Button(onClick = {
                            coroutineScope.launch {
                                if (nim.isBlank() || name.isBlank() || ipk.isBlank()) return@launch
                                loading = true

                                val student = Student(
                                    id = editStudent?.id,
                                    nim = nim,
                                    name = name,
                                    tempatLahir = tempat.ifBlank { null },
                                    tanggalLahir = tanggal.ifBlank { null },
                                    fakultas = fakultas.ifBlank { null },
                                    jurusan = jurusan.ifBlank { null },
                                    ipk = ipk.toDoubleOrNull()
                                )

                                val success = if (editStudent == null)
                                    repository.addStudent(student)
                                else
                                    repository.updateStudent(editStudent.id!!, student)

                                loading = false
                                onStudentSaved(success)
                            }
                        }) {
                            Text(if (editStudent == null) "Simpan" else "Update")
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(onClick = onShowDetail) {
                            Text("Tampil")
                        }
                    }

                    if (loading) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    message?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(8.dp)) }
                }
            }
        }
    }

    @Composable
    fun StudentDetailScreen(
        students: List<Student>,
        onBack: () -> Unit,
        onEdit: (Student) -> Unit,
        onDelete: (Int) -> Unit,
        message: String? = null
    ) {
        val scope = rememberCoroutineScope()
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Button(onClick = onBack) { Text("← Kembali") }
            Spacer(modifier = Modifier.height(12.dp))
            Text("Daftar Mahasiswa", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 8.dp))

            message?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(8.dp)) }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(students) { student ->
                    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(8.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("NIM: ${student.nim}")
                            Text("Nama: ${student.name}")
                            Text("Tempat Lahir: ${student.tempatLahir ?: "-"}")
                            Text("Tanggal Lahir: ${student.tanggalLahir ?: "-"}")
                            Text("Fakultas: ${student.fakultas ?: "-"}")
                            Text("Jurusan: ${student.jurusan ?: "-"}")
                            Text("IPK: ${student.ipk ?: "-"}")

                            Spacer(modifier = Modifier.height(8.dp))
                            Row {
                                Button(onClick = { onEdit(student) }) { Text("Edit") }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(onClick = { scope.launch { onDelete(student.id!!) } }) { Text("Hapus") }
                            }
                        }
                    }
                }
            }
        }
    }
}
