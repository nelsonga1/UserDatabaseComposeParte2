package com.example.userdatabasecompose

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.userdatabasecompose.ui.theme.UserDatabaseComposeTheme

class MainActivity : ComponentActivity() {

    private lateinit var dbHelper: DatabasOpenHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        dbHelper = DatabasOpenHelper(this)

        setContent {
            UserDatabaseComposeTheme {
                UserScreen(dbHelper)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScreen(dbHelper: DatabasOpenHelper) {

    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var lastname by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    var expanded by remember { mutableStateOf(false) }

    var editingUserId by remember { mutableStateOf<Int?>(null) }

    val genderOptions = listOf("Masculino", "Femenino", "Otro")

    val users = remember {
        mutableStateListOf<Map<String, Any>>().apply {
            addAll(dbHelper.getAllUsers())
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Gestión de usuarios")
                }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.Top
        ) {

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = lastname,
                onValueChange = { lastname = it },
                label = { Text("Lastname") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Age") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column {
                OutlinedTextField(
                    value = gender,
                    onValueChange = {},
                    label = { Text("Gender") },
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        expanded = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Seleccionar género")
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = {
                        expanded = false
                    }
                ) {
                    genderOptions.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(option)
                            },
                            onClick = {
                                gender = option
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (
                        name.isBlank() ||
                        lastname.isBlank() ||
                        age.isBlank() ||
                        gender.isBlank() ||
                        phone.isBlank() ||
                        email.isBlank()
                    ) {
                        Toast.makeText(
                            context,
                            "Por favor llena todos los campos",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        val ageNumber = age.toIntOrNull()

                        if (ageNumber == null) {
                            Toast.makeText(
                                context,
                                "La edad debe ser un número",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            if (editingUserId == null) {
                                val inserted = dbHelper.insertUser(
                                    name = name,
                                    lastname = lastname,
                                    age = ageNumber,
                                    gender = gender,
                                    phone = phone,
                                    email = email
                                )

                                if (inserted) {
                                    Toast.makeText(
                                        context,
                                        "Usuario insertado correctamente",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    name = ""
                                    lastname = ""
                                    age = ""
                                    gender = ""
                                    phone = ""
                                    email = ""

                                    users.clear()
                                    users.addAll(dbHelper.getAllUsers())
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Error al insertar usuario",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            } else {
                                val updated = dbHelper.updateUser(
                                    id = editingUserId!!,
                                    name = name,
                                    lastname = lastname,
                                    age = ageNumber,
                                    gender = gender,
                                    phone = phone,
                                    email = email
                                )

                                if (updated) {
                                    Toast.makeText(
                                        context,
                                        "Usuario actualizado correctamente",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    name = ""
                                    lastname = ""
                                    age = ""
                                    gender = ""
                                    phone = ""
                                    email = ""
                                    editingUserId = null

                                    users.clear()
                                    users.addAll(dbHelper.getAllUsers())
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Error al actualizar usuario",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (editingUserId == null) {
                        "Insert User"
                    } else {
                        "Update User"
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Usuarios registrados",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(users) { user ->
                    UserRow(
                        user = user,
                        onEdit = {
                            editingUserId = user["id"] as Int
                            name = user["name"] as String
                            lastname = user["lastname"] as String
                            age = user["age"].toString()
                            gender = user["gender"] as String
                            phone = user["phone"] as String
                            email = user["email"] as String
                        },
                        onDelete = {
                            val deleted = dbHelper.deleteUser(user["id"] as Int)

                            if (deleted) {
                                Toast.makeText(
                                    context,
                                    "Usuario eliminado correctamente",
                                    Toast.LENGTH_SHORT
                                ).show()

                                users.clear()
                                users.addAll(dbHelper.getAllUsers())

                                if (editingUserId == user["id"] as Int) {
                                    name = ""
                                    lastname = ""
                                    age = ""
                                    gender = ""
                                    phone = ""
                                    email = ""
                                    editingUserId = null
                                }
                            } else {
                                Toast.makeText(
                                    context,
                                    "Error al eliminar usuario",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )

                    Divider()
                }
            }
        }
    }
}

@Composable
fun UserRow(
    user: Map<String, Any>,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Text(text = "Name: ${user["name"]}")
        Text(text = "Last Name: ${user["lastname"]}")
        Text(text = "Age: ${user["age"]}")
        Text(text = "Gender: ${user["gender"]}")
        Text(text = "Phone: ${user["phone"]}")
        Text(text = "Email: ${user["email"]}")

        Spacer(modifier = Modifier.height(8.dp))

        Row {
            Button(
                onClick = onEdit
            ) {
                Text(text = "Edit")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onDelete
            ) {
                Text(text = "Delete")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}