package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.rental.*
import java.io.File

class MainActivity : ComponentActivity() {

    private lateinit var rental: Rental
    private val xmlFileName = "vehicles.xml"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Init Rental with 5 garages (Requirement 8.1)
        rental = Rental(5)

        val file = File(filesDir, xmlFileName)
        if (!file.exists()) {
            val initialXml = """
                <vehicles>
                  <car>
                    <name>Honda Civic</name>
                    <fuelType>3</fuelType>
                  </car>
                  <motorboat>
                    <name>Super motorboat</name>
                    <fuelType>0</fuelType>
                  </motorboat>
                  <car>
                    <name>Mercedes CLK</name>
                    <fuelType>5</fuelType>
                  </car>
                  <bicycle>
                    <name>Giant</name>
                  </bicycle>
                  <scooter>
                    <name>Cool scooter</name>
                  </scooter>
                </vehicles>
            """.trimIndent()
            file.writeText(initialXml)
        }

        rental.loadFromXml(file.absolutePath)

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RentalScreen(rental) {
                        rental.saveToXml(file.absolutePath)
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        val file = File(filesDir, xmlFileName)
        rental.saveToXml(file.absolutePath)
    }
}

@Composable
fun RentalScreen(rental: Rental, saveFn: () -> Unit) {
    var vehicles by remember { mutableStateOf(rental.vehicles.toList()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showRemoveDialog by remember { mutableStateOf(false) }
    var showParkDialog by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    
    val occupancies = rental.garages.count { !it.isEmpty }

    fun refresh() {
        // Multi-criteria sorting is applied here (Requirement 10)
        rental.sortVehicles()
        vehicles = rental.vehicles.toList()
        saveFn()
    }

    LaunchedEffect(Unit) { refresh() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Vehicle Rental Manager", style = MaterialTheme.typography.headlineMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        
        // Info Banner
        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("ℹ️ Instructions", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                Text("• Add new vehicles (Combustion or Parkable).", style = MaterialTheme.typography.bodySmall)
                Text("• Park vehicles in empty garages (Max 5 garages).", style = MaterialTheme.typography.bodySmall)
                Text("• List is sorted by: Parked first > Type > Name > Fuel.", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text("🏠 Garages Occupied: ${occupancies}/5", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = { showAddDialog = true }, modifier = Modifier.weight(1f)) { Text("Add") }
            Button(onClick = { showRemoveDialog = true }, modifier = Modifier.weight(1f)) { Text("Remove") }
            Button(onClick = { showParkDialog = true }, modifier = Modifier.weight(1f)) { Text("Park") }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Requirement 9.4: Print all vehicles
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(vehicles) { v ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(v.toString(), modifier = Modifier.padding(16.dp))
                }
            }
        }

        if (showAddDialog) {
            AddVehicleDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { type, name, fuel ->
                    if (name.isBlank()) {
                        message = "Error: Name cannot be empty!"
                        showError = true
                        return@AddVehicleDialog
                    }
                    val v: Vehicle = when (type) {
                        "Car" -> Car(name, fuel)
                        "Motorboat" -> Motorboat(name, fuel)
                        "Bicycle" -> Bicycle(name)
                        else -> Scooter(name)
                    }
                    rental.addVehicle(v)
                    refresh()
                    showAddDialog = false
                }
            )
        }

        if (showRemoveDialog) {
            InputIdDialog(
                title = "Remove Vehicle",
                onDismiss = { showRemoveDialog = false },
                onSubmit = { id ->
                    val ok = rental.removeVehicle(id)
                    if (!ok) {
                        message = "Conflict: Action Failed! Vehicle ID [$id] was not found."
                        showError = true
                    } else {
                        refresh()
                        showRemoveDialog = false
                    }
                }
            )
        }

        if (showParkDialog) {
            ParkDialog(
                onDismiss = { showParkDialog = false },
                onSubmit = { id, garageNum ->
                    val v = rental.getVehicleById(id)
                    var errorMsg = ""
                    if (v == null) {
                        errorMsg = "Vehicle [$id] not found."
                    } else if (v !is Parkable) {
                        errorMsg = "Vehicle [${v.name}] is not a Parkable type!"
                    } else {
                        val g = rental.garages.find { it.number == garageNum }
                        if (g == null) {
                            errorMsg = "Garage number must be between 1 and 5."
                        } else {
                            if (!g.isEmpty() && g.parkedVehicle != v) {
                                val parkedName = (g.parkedVehicle as? Vehicle)?.name ?: "Unknown"
                                errorMsg = "Garage [$garageNum] is already occupied by [$parkedName]."
                            } else if ((v as Parkable).isParked()) {
                                errorMsg = "Vehicle [${v.name}] is already parked in Garage [${(v as Parkable).garage.number}]!"
                            } else {
                                (v as Parkable).park(g)
                            }
                        }
                    }

                    if (errorMsg.isNotEmpty()) {
                        message = "Conflict: $errorMsg"
                        showError = true
                    } else {
                        refresh()
                        showParkDialog = false
                    }
                }
            )
        }
        
        if (showError) {
            AlertDialog(
                onDismissRequest = { showError = false },
                title = { Text("⚠️ Notice", color = MaterialTheme.colorScheme.error) },
                text = { Text(message) },
                confirmButton = {
                    Button(onClick = { showError = false }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                        Text("OK")
                    }
                }
            )
        }
    }
}

@Composable
fun AddVehicleDialog(onDismiss: () -> Unit, onAdd: (String, String, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Car") }
    var fuelStr by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Vehicle") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Type (Car, Motorboat, Bicycle, Scooter)") })
                OutlinedTextField(value = fuelStr, onValueChange = { fuelStr = it }, label = { Text("Fuel Mask (Combustion only)") })
            }
        },
        confirmButton = {
            Button(onClick = { onAdd(type, name, fuelStr.toIntOrNull() ?: 0) }) { Text("Add") }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun InputIdDialog(title: String, onDismiss: () -> Unit, onSubmit: (Int) -> Unit) {
    var idStr by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(value = idStr, onValueChange = { idStr = it }, label = { Text("Vehicle ID") })
        },
        confirmButton = {
            Button(onClick = { onSubmit(idStr.toIntOrNull() ?: -1) }) { Text("Submit") }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ParkDialog(onDismiss: () -> Unit, onSubmit: (Int, Int) -> Unit) {
    var idStr by remember { mutableStateOf("") }
    var gStr by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Park Vehicle") },
        text = {
            Column {
                OutlinedTextField(value = idStr, onValueChange = { idStr = it }, label = { Text("Vehicle ID") })
                OutlinedTextField(value = gStr, onValueChange = { gStr = it }, label = { Text("Garage Number (1-5)") })
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(idStr.toIntOrNull() ?: -1, gStr.toIntOrNull() ?: -1) }) { Text("Park") }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
