package com.example.profilmahasiswa.screens

import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.profilmahasiswa.R
import com.example.profilmahasiswa.ProfileViewModel
import com.example.profilmahasiswa.ui.theme.ProfilMahasiswaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditScreen(
    viewModel: ProfileViewModel,
    onNavigateToView: () -> Unit
) {
    // State management
    var isEditing by remember { mutableStateOf(value = false) }
    
    // Data profil sementara untuk UI sebelum disimpan
    var emailTemp by remember { mutableStateOf(viewModel.email) }
    var teleponTemp by remember { mutableStateOf(viewModel.telepon) }
    var alamatTemp by remember { mutableStateOf(viewModel.alamat) }
    var imageUriTemp by remember { mutableStateOf(viewModel.profileImageUri) }

    // Launcher untuk memilih gambar dari galeri
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { imageUriTemp = it }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Edit Profil Mahasiswa",
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateToView) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    //colorResource(id = R.color.colorOrange)
                    //containerColor = MaterialTheme.colorScheme.primaryContainer,
                    containerColor = colorResource(id = R.color.colorPrimary),
                    //titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    titleContentColor = colorResource(id = R.color.colorPrimaryonContainer)
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Photo Section dengan aksi klik jika sedang editing
            ProfilePhotoSectionStandalone(
                imageUri = imageUriTemp,
                isEditing = isEditing,
                onAddPhotoClick = { launcher.launch("image/*") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Ari Yuka Pradana",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "NIM: 23083000057",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Contact Info Edit Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "📞 Informasi Kontak",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    EditRow(
                        icon = Icons.Default.Email,
                        label = "Email",
                        value = emailTemp,
                        onValueChange = { emailTemp = it },
                        enabled = isEditing
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    EditRow(
                        icon = Icons.Default.Phone,
                        label = "Telepon",
                        value = teleponTemp,
                        onValueChange = { teleponTemp = it },
                        enabled = isEditing
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    EditRow(
                        icon = Icons.Default.LocationOn,
                        label = "Alamat",
                        value = alamatTemp,
                        onValueChange = { alamatTemp = it },
                        enabled = isEditing
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Toggle Edit/Simpan Button
            Button(
                onClick = { 
                    if (isEditing) {
                        // Simpan data ke ViewModel/SharedPreferences
                        viewModel.updateProfile(emailTemp, teleponTemp, alamatTemp, imageUriTemp)
                        isEditing = false
                        onNavigateToView() // Kembali ke layar view setelah simpan
                    } else {
                        isEditing = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isEditing) 
                        colorResource(id = R.color.colorSubmit) // Green for Simpan
                    else 
                        MaterialTheme.colorScheme.primary
                )
            ) {
                Icon(
                    imageVector = if (isEditing) Icons.Default.Save else Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEditing) "Simpan" else "Edit",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ProfilePhotoSectionStandalone(
    imageUri: android.net.Uri?,
    isEditing: Boolean,
    onAddPhotoClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(180.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                )
                .border(5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                .clickable(enabled = isEditing) { onAddPhotoClick() },
            contentAlignment = Alignment.Center
        ) {
            if (imageUri != null) {
                AsyncImage(
                    model = imageUri,
                    contentDescription = "Foto Profil",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Foto Profil",
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            
            // Overlay icon kamera jika sedang editing
            if (isEditing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AddAPhoto,
                        contentDescription = "Tambah Foto",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
        
        // Badge Aktif (hanya muncul jika tidak sedang editing agar tidak menumpuk)
        if (!isEditing) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-10).dp, y = (-10).dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(colorResource(id = R.color.colorSubmit))
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Aktif",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun EditRow(
    icon: ImageVector,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, fontSize = 12.sp) },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = Color.Transparent,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileEditScreenPreview() {
    ProfilMahasiswaTheme {
        // Preview can't easily provide a ViewModel, so we can't show it here 
        // without refactoring to use a State object or interface.
        // For now, let's just comment it or use a placeholder if possible.
        Text("Preview requires ViewModel")
    }
}
