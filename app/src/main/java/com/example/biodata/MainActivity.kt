package com.example.biodata

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.auth.api.signin.*
import com.google.android.gms.common.api.ApiException
import com.google.firebase.database.*
import java.io.InputStream

class MainActivity : ComponentActivity() {
    private lateinit var database: DatabaseReference
    private lateinit var googleSignInClient: GoogleSignInClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        database = FirebaseDatabase.getInstance().getReference("biodata_mahasiswa")

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                val user = remember { mutableStateOf(GoogleSignIn.getLastSignedInAccount(this)) }
                val navController = rememberNavController()

                if (user.value == null) {
                    GoogleLoginScreen(googleSignInClient) { account ->
                        user.value = account
                    }
                } else {
                    NavGraph(navController, database, this, googleSignInClient, user.value!!)
                }
            }
        }
    }
}

// ===== Google Login Screen =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleLoginScreen(googleSignInClient: GoogleSignInClient, onSignIn: (GoogleSignInAccount) -> Unit) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            if (account != null) onSignIn(account)
        } catch (e: ApiException) {
            e.printStackTrace()
        }
    }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Login Aplikasi Biodata", fontWeight = FontWeight.Bold) }) },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Silakan login dengan akun Google", fontSize = 18.sp)
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { launcher.launch(googleSignInClient.signInIntent) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign in with Google", color = Color.White)
                }
            }
        }
    )
}

// ===== Navigation Graph =====
@Composable
fun NavGraph(
    navController: NavHostController,
    database: DatabaseReference,
    activity: Activity,
    googleSignInClient: GoogleSignInClient,
    account: GoogleSignInAccount
) {
    NavHost(navController = navController, startDestination = "form") {
        composable("form") {
            BiodataFormScreen(database, activity, googleSignInClient, account, navController)
        }
        composable("list") {
            BiodataListScreen(database, activity, navController)
        }
    }
}

// ===== Biodata Form Screen =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiodataFormScreen(
    database: DatabaseReference,
    activity: Activity,
    googleSignInClient: GoogleSignInClient,
    account: GoogleSignInAccount,
    navController: NavHostController
) {
    var nim by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var tempatLahir by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var fakultas by remember { mutableStateOf("") }
    var jurusan by remember { mutableStateOf("") }
    var ipk by remember { mutableStateOf("") }
    var imageBase64 by remember { mutableStateOf("") }
    var editId by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val uri = result.data!!.data
            uri?.let {
                val inputStream: InputStream? = activity.contentResolver.openInputStream(it)
                inputStream?.use { stream ->
                    val bytes = stream.readBytes()
                    imageBase64 = Base64.encodeToString(bytes, Base64.DEFAULT)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("📋 Biodata Mahasiswa - ${account.displayName}", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = {
                        googleSignInClient.signOut()
                        activity.recreate()
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.Red)
                    }
                }
            )
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .background(Color(0xFFF9F9F9))
            ) {
                OutlinedTextField(value = nim, onValueChange = { nim = it }, label = { Text("NIM") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = tempatLahir, onValueChange = { tempatLahir = it }, label = { Text("Tempat Lahir") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = tanggalLahir, onValueChange = { tanggalLahir = it }, label = { Text("Tanggal Lahir") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = fakultas, onValueChange = { fakultas = it }, label = { Text("Fakultas") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = jurusan, onValueChange = { jurusan = it }, label = { Text("Jurusan") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ipk, onValueChange = { ipk = it }, label = { Text("IPK") }, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(8.dp))

                if (imageBase64.isNotEmpty()) {
                    val bytes = Base64.decode(imageBase64, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Preview Gambar",
                        modifier = Modifier.size(100.dp).clip(CircleShape).align(Alignment.CenterHorizontally),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Button(onClick = {
                        val intent = Intent(Intent.ACTION_GET_CONTENT)
                        intent.type = "image/*"
                        imagePickerLauncher.launch(intent)
                    }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))) {
                        Text("Pilih Gambar")
                    }

                    Button(onClick = {
                        val id = editId ?: database.push().key!!
                        val newData = DataMahasiswa(id, nim, nama, tempatLahir, tanggalLahir, fakultas, jurusan, ipk, imageBase64)
                        database.child(id).setValue(newData)
                            .addOnSuccessListener { Toast.makeText(activity, "✅ Data berhasil disimpan", Toast.LENGTH_SHORT).show() }
                            .addOnFailureListener { Toast.makeText(activity, "❌ Gagal menyimpan data", Toast.LENGTH_SHORT).show() }

                        nim = ""; nama = ""; tempatLahir = ""; tanggalLahir = ""; fakultas = ""; jurusan = ""; ipk = ""; imageBase64 = ""
                        editId = null
                    }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))) {
                        Text(if (editId == null) "Simpan" else "Update")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(onClick = { navController.navigate("list") }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))) {
                    Text("Tampilkan Data", color = Color.White)
                }
            }
        }
    )
}

// ===== Biodata List Screen =====
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiodataListScreen(database: DatabaseReference, activity: Activity, navController: NavHostController) {
    var biodataList by remember { mutableStateOf(listOf<DataMahasiswa>()) }

    LaunchedEffect(Unit) {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val newList = mutableListOf<DataMahasiswa>()
                for (child in snapshot.children) {
                    val data = child.getValue(DataMahasiswa::class.java)
                    if (data != null) newList.add(data)
                }
                biodataList = newList
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Daftar Biodata Mahasiswa") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Kembali")
                    }
                }
            )
        },
        content = { padding ->
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(12.dp)) {
                items(biodataList) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (item.imageBase64.isNotEmpty()) {
                                val bytes = Base64.decode(item.imageBase64, Base64.DEFAULT)
                                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                Image(bitmap = bitmap.asImageBitmap(), contentDescription = "Foto",
                                    modifier = Modifier.size(64.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text("NIM: ${item.nim}", fontWeight = FontWeight.Bold)
                                Text("Nama: ${item.nama}")
                                Text("Tempat Lahir: ${item.tempatLahir}")
                                Text("Tanggal Lahir: ${item.tanggalLahir}")
                                Text("Fakultas: ${item.fakultas}")
                                Text("Jurusan: ${item.jurusan}")
                                Text("IPK: ${item.ipk}")
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Button(onClick = {
                                    // TODO: Implement navigasi edit ke form jika ingin edit
                                }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64B5F6)),
                                    modifier = Modifier.padding(bottom = 4.dp)) { Text("Edit") }

                                Button(onClick = {
                                    database.child(item.id).removeValue()
                                        .addOnSuccessListener { Toast.makeText(activity, "🗑️ Data berhasil dihapus", Toast.LENGTH_SHORT).show() }
                                }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))) {
                                    Text("Hapus", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}
