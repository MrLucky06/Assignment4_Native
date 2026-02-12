package com.example.native_assignment4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.compose.NavHost
import androidx.navigation.navArgument


open class Person(val id: Int, val name: String, val role: String)
class Student(id: Int, name: String, val year: Int) : Person(id, name, "Student")
class Lecturer(id: Int, name: String, val department: String) : Person(id, name, "Lecturer")
class Staff(id: Int, name: String, val position: String) : Person(id, name, "Staff")

open class Facility(val name: String)
class Building(name: String) : Facility(name)
class Room(name: String) : Facility(name)
class Laboratory(name: String) : Facility(name)

/* ===================== STATE ===================== */

class PermissionState {
    private val permissions = mutableStateMapOf<Int, MutableState<List<Facility>>>()

    fun getAccess(personId: Int): List<Facility> =
        permissions[personId]?.value ?: emptyList()

    fun hasAccess(personId: Int, facility: Facility): Boolean =
        getAccess(personId).any { it.name == facility.name }

    fun assign(personId: Int, facility: Facility) {
        val updated = getAccess(personId) + facility
        permissions[personId] = mutableStateOf(updated.distinct())
    }

    fun revoke(personId: Int, facility: Facility) {
        val updated = getAccess(personId).filterNot { it.name == facility.name }
        permissions[personId] = mutableStateOf(updated)
    }
}



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SmartCampusApp() }
    }
}


@Composable
fun SmartCampusApp() {

    val people = listOf(
        Student(1, "Ali", 2),
        Lecturer(2, "Dr. Sara", "Physics"),
        Staff(3, "John", "Security")
    )

    val facilities = listOf(
        Building("Science Building"),
        Room("Lecture Hall 1"),
        Laboratory("Chemistry Lab")
    )

    val permissionState = remember { PermissionState() }
    val navController = rememberNavController()

    NavHost(navController, startDestination = "main") {

        composable("main") {
            MainScreen(navController, people)
        }

        composable(
            "details/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            val id = it.arguments!!.getInt("id")
            val person = people.first { p -> p.id == id }
            DetailsScreen(navController, person, permissionState)
        }

        composable("facilities") {
            FacilitiesScreen(navController, facilities)
        }

        composable(
            "assign/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            val id = it.arguments!!.getInt("id")
            AssignAccessScreen(navController, id, facilities, permissionState)
        }
    }
}

@Composable
fun MainScreen(navController: NavHostController, people: List<Person>) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("People") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("facilities") }) {
                Text("🏢")
            }
        }
    ) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            items(people) { person ->
                Text(
                    "${person.name} (${person.role})",
                    Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate("details/${person.id}") }
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun DetailsScreen(
    navController: NavHostController,
    person: Person,
    permissionState: PermissionState
) {
    val access = permissionState.getAccess(person.id)

    Scaffold(topBar = { TopAppBar(title = { Text(person.name) }) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Text("Role: ${person.role}", Modifier.padding(16.dp))
            Text("Access permissions:", Modifier.padding(16.dp))

            LazyColumn(Modifier.weight(1f)) {
                items(access) { f ->
                    Text(f.name, Modifier.padding(8.dp))
                }
            }

            Button(
                onClick = { navController.navigate("assign/${person.id}") },
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Assign / Revoke Access")
            }
        }
    }
}

@Composable
fun FacilitiesScreen(
    navController: NavHostController,
    facilities: List<Facility>
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Facilities") }) }) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            items(facilities) { f ->
                Text(f.name, Modifier.padding(16.dp))
            }
        }
    }
}

@Composable
fun AssignAccessScreen(
    navController: NavHostController,
    personId: Int,
    facilities: List<Facility>,
    permissionState: PermissionState
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Manage Access") }) }) { padding ->
        Column(Modifier.padding(padding)) {
            facilities.forEach { f ->
                val hasAccess = permissionState.hasAccess(personId, f)

                Row(
                    Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(f.name)
                    Switch(
                        checked = hasAccess,
                        onCheckedChange = {
                            if (it) permissionState.assign(personId, f)
                            else permissionState.revoke(personId, f)
                        }
                    )
                }
            }

            Button(
                onClick = { navController.popBackStack() },
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Done")
            }
        }
    }
}
