package com.example.dsy1105_007d_2026.view

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.DateRange

@Composable
fun DrawerMenu(
    username: String,
    navController: NavController,
    perfil: String = ""
)
{//Inicio drawer
    Column(modifier= Modifier.fillMaxSize())
    {//iniccio columna

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(MaterialTheme.colorScheme.primary)
        )// Fin Box
        {// inicio contenido
            Text(
                text="Categorias  Usuario: $username",
                style= MaterialTheme.typography.headlineSmall,
                color=MaterialTheme.colorScheme.onPrimary,
                modifier= Modifier
                    .align(Alignment.BottomStart)
            )//fin texto

        }// fin contenido

        //Items


        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {

            if (perfil == "ejecutivo" || perfil == "admin") {
                item {
                    NavigationDrawerItem(
                        label = { Text("Registrar oportunidad") },
                        selected = false,
                        onClick = {
                            navController.navigate("oportunidad")
                        },
                        icon = {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Registrar"
                            )
                        }
                    )
                }

                item {
                    NavigationDrawerItem(
                        label = { Text("Gestiones y propuestas") },
                        selected = false,
                        onClick = {
                            navController.navigate("gestiones")
                        },
                        icon = {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Gestiones"
                            )
                        }
                    )
                }
            }// fin ejecutivo
            if (perfil == "supervisor" || perfil == "admin" || perfil == "coordinador") {
                item {
                    NavigationDrawerItem(
                        label = { Text("Lista Oportunidades") },
                        selected = false,
                        onClick = {
                            navController.navigate("lista")
                        },
                        icon = {
                            Icon(
                                Icons.Default.Fastfood,
                                contentDescription = "Lista"
                            )
                        }
                    )
                }

                if (perfil != "coordinador") {
                    item {
                        NavigationDrawerItem(
                            label = { Text("Supervisión") },
                            selected = false,
                            onClick = {
                                navController.navigate("supervision")
                            },
                            icon = {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Supervisión"
                                )
                            }
                        )
                    }
                }
            }// fin supervisor

            item {
                NavigationDrawerItem(
                    label = { Text("Gestion Actividades") },
                    selected = false,
                    onClick = {
                        navController.navigate("activacion")
                    },
                    icon = {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Gestion"
                        )
                    }
                )
            }// lo ven todos

            item {
                NavigationDrawerItem(
                    label = { Text("Mi perfil") },
                    selected = false,
                    onClick = { navController.navigate("perfil") },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") }
                )
            } // cosas de perfil

            //Feiados
            item {
                NavigationDrawerItem(
                    label = { Text("Feriados de Chile") },
                    selected = false,
                    onClick = { navController.navigate("feriados") },
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Feriados") }
                )
            }
        }






    }//Fin Lazy


}//fin Inicio drawer

@Preview(showBackground = true)
@Composable

fun DrawerMenuPreview(){
    val navController= rememberNavController()
    DrawerMenu(username = "Usuario Prueba",navController=navController )
}