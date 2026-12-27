package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AcademicYearEntity
import com.example.data.model.InstitutionEntity
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.PaiTopBar
import com.example.ui.theme.StatusAbsent
import com.example.ui.theme.StatusPresent
import com.example.ui.theme.StatusPresentContainer
import com.example.ui.viewmodel.PaiAttendUiState
import com.example.ui.viewmodel.toUserRole
import com.example.utils.FileShareHelper
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: PaiAttendUiState,
    onBack: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onUpdateInstitution: (InstitutionEntity) -> Unit,
    onAddAcademicYear: (name: String, semester: String, setActive: Boolean) -> Unit,
    onActivateAcademicYear: (Long) -> Unit,
    onDeleteAcademicYear: (AcademicYearEntity) -> Unit,
    onCreateUser: (username: String, fullName: String, password: String, role: UserRole, phone: String, linkedStudentId: Long?) -> Unit,
    onDeleteUser: (UserEntity) -> Unit,
    onExportBackup: ((File) -> Unit) -> Unit,
    onRestoreBackup: (Uri) -> Unit
) {
    val context = LocalContext.current
    val canAdmin = state.currentRole.canManageUsers()
    var showAddYear by remember { mutableStateOf(false) }
    var showEditInst by remember { mutableStateOf(false) }
    var showAddUser by remember { mutableStateOf(false) }
    var userToDelete by remember { mutableStateOf<UserEntity?>(null) }
    var yearToDelete by remember { mutableStateOf<AcademicYearEntity?>(null) }

    val restoreLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onRestoreBackup(uri)
        }
    }

    Scaffold(
        topBar = {
            PaiTopBar(title = "Pengaturan", subtitle = "Database lokal, tahun ajaran & akun", onBack = onBack)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Appearance
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Mode Gelap", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Nyaman untuk penggunaan malam hari", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(checked = state.darkModeEnabled, onCheckedChange = onToggleDarkMode)
                    }
                }
            }

            // Institution edit
            if (canAdmin && state.institution != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Profil Lembaga", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(state.institution.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { showEditInst = true }) {
                                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.cd_edit))
                            }
                        }
                    }
                }
            }

            // Academic Years
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Tahun Ajaran", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (canAdmin) {
                                TextButton(onClick = { showAddYear = true }) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text("Tambah")
                                }
                            }
                        }
                        state.academicYears.forEach { year ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${year.name} - Semester ${year.semester}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                                if (year.isActive) {
                                    Surface(shape = RoundedCornerShape(50), color = StatusPresentContainer) {
                                        Text(
                                            "Aktif",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StatusPresent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                } else if (canAdmin) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(onClick = { onActivateAcademicYear(year.id) }) { Text("Aktifkan") }
                                        IconButton(onClick = { yearToDelete = year }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.cd_delete), tint = StatusAbsent, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Backup & Restore Database
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Backup & Restore Database Lokal", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Simpan cadangan seluruh 12 tabel data (siswa, guru, kelas, jadwal, absensi, izin, akun) ke file JSON lokal atau pulihkan dari cadangan sebelumnya.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    onExportBackup { file ->
                                        FileShareHelper.shareFile(context, file, "application/json", "Simpan / Bagikan Backup Database")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Backup Data")
                            }
                            OutlinedButton(
                                onClick = {
                                    restoreLauncher.launch(arrayOf("application/json", "*/*"))
                                },
                                enabled = canAdmin,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(6.dp))
                                Text("Restore Data")
                            }
                        }
                    }
                }
            }

            // User Account Management (Admin only)
            if (canAdmin) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Kelola Akun (${state.users.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                TextButton(onClick = { showAddUser = true }) {
                                    Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(4.dp))
                                    Text("Tambah")
                                }
                            }
                            state.users.forEach { u ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(u.fullName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text("@${u.username} • ${u.toUserRole().shortLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (u.id != state.currentUser?.id) {
                                        IconButton(onClick = { userToDelete = u }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.cd_delete), tint = StatusAbsent, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // About
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("PAI Attend v1.0 (Offline Edition)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Sistem absensi digital pintar berbasis Room Database lokal tanpa ketergantungan server cloud atau internet. Seluruh kata sandi dilindungi hash PBKDF2-HMAC-SHA256.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddYear) {
        var name by remember { mutableStateOf("2027/2028") }
        var semester by remember { mutableStateOf("Ganjil") }
        AlertDialog(
            onDismissRequest = { showAddYear = false },
            title = { Text("Tambah Tahun Ajaran", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Tahun Ajaran (mis. 2027/2028)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Ganjil", "Genap").forEach { sem ->
                            FilterChip(selected = semester == sem, onClick = { semester = sem }, label = { Text(sem) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { onAddAcademicYear(name, semester, true); showAddYear = false }) { Text("Simpan & Aktifkan") }
            },
            dismissButton = { TextButton(onClick = { showAddYear = false }) { Text("Batal") } }
        )
    }

    if (showEditInst && state.institution != null) {
        val inst = state.institution
        var name by remember { mutableStateOf(inst.name) }
        var npsn by remember { mutableStateOf(inst.npsn) }
        var address by remember { mutableStateOf(inst.address) }
        var city by remember { mutableStateOf(inst.city) }
        var phone by remember { mutableStateOf(inst.phone) }
        var headmaster by remember { mutableStateOf(inst.headmasterName) }
        AlertDialog(
            onDismissRequest = { showEditInst = false },
            title = { Text("Edit Profil Lembaga", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Lembaga") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = npsn, onValueChange = { npsn = it }, label = { Text("NPSN") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Alamat") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Kota") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Telepon") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = headmaster, onValueChange = { headmaster = it }, label = { Text("Kepala Sekolah") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateInstitution(inst.copy(name = name, npsn = npsn, address = address, city = city, phone = phone, headmasterName = headmaster))
                    showEditInst = false
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showEditInst = false }) { Text("Batal") } }
        )
    }

    if (showAddUser) {
        var fullName by remember { mutableStateOf("") }
        var username by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var role by remember { mutableStateOf(UserRole.TEACHER) }
        var linkedStudentId by remember { mutableStateOf<Long?>(null) }

        AlertDialog(
            onDismissRequest = { showAddUser = false },
            title = { Text("Tambah Akun Pengguna", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Nama Lengkap *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = password, onValueChange = { password = it },
                        label = { Text("Kata Sandi (min. 6) *") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Telepon") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("Peran / Hak Akses", style = MaterialTheme.typography.labelSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        UserRole.entries.forEach { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.shortLabel) })
                        }
                    }
                    if (role == UserRole.STUDENT || role == UserRole.PARENT) {
                        Text("Hubungkan ke Siswa", style = MaterialTheme.typography.labelSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            state.students.take(8).forEach { s ->
                                FilterChip(
                                    selected = linkedStudentId == s.id,
                                    onClick = { linkedStudentId = s.id },
                                    label = { Text(s.fullName.substringBefore(" ")) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateUser(username, fullName, password, role, phone, linkedStudentId)
                        showAddUser = false
                    },
                    enabled = fullName.isNotBlank() && username.isNotBlank() && password.length >= 6
                ) { Text("Buat Akun") }
            },
            dismissButton = { TextButton(onClick = { showAddUser = false }) { Text("Batal") } }
        )
    }

    userToDelete?.let { u ->
        ConfirmDeleteDialog(
            title = "Hapus Akun?",
            message = "Hapus akun lokal \"${u.username}\" (${u.fullName})?",
            onConfirm = { onDeleteUser(u); userToDelete = null },
            onDismiss = { userToDelete = null }
        )
    }

    yearToDelete?.let { y ->
        ConfirmDeleteDialog(
            title = "Hapus Tahun Ajaran?",
            message = "Hapus tahun ajaran ${y.name} (${y.semester})?",
            onConfirm = { onDeleteAcademicYear(y); yearToDelete = null },
            onDismiss = { yearToDelete = null }
        )
    }
}
