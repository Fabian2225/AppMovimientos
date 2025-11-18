package com.example.appmovimientos

import android.app.DatePickerDialog
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import android.widget.Toast
import com.google.firebase.database.ValueEventListener
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import java.util.Calendar
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import com.example.appmovimientos.AppColors.ExpenseCard
import com.example.appmovimientos.R
import com.example.appmovimientos.ui.theme.AppMovimientosTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.Exclude
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.PropertyName

// Colores personalizados
object AppColors {
    val PrimaryGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF667eea), Color(0xFF764ba2))
    )
    val SecondaryGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF11998e), Color(0xFF38ef7d))
    )
    val ExpenseGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFff758c), Color(0xFFff7eb3))
    )
    val IncomeGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF56ab2f), Color(0xFFa8e6cf))
    )
    val CategoryGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFffecd2), Color(0xFFfcb69f))
    )
    val AccountGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF4facfe), Color(0xFF00f2fe))
    )
    val ExpenseCard = Color(0xFFFFF3E0)
}

// Modelos de datos
data class Expense(
    val id: String = "",
    val amount: String = "",
    val description: String = "",
    val categoryId: String = "",
    val accountId: String = "",
    val date: String = "Hoy",
    val type: String = "Gasto" // Ingreso o Gasto
)

data class Category(
    val id: String = "",
    val name: String = "",
    val type: String = "Gasto", // "Gasto" o "Ingreso"
    val icon: String = "ShoppingCart",
    val color: String = "#FF5722"
)

data class Account(
    val id: String = "",
    val name: String = "",
    val type: String = "", // "Banco", "Efectivo", "Ahorros"
    val bank: String = "", // BCP, Interbank, etc.
    val balance: Double = 0.0  // ✅ CAMBIO: De String a Double
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        // Test de conexión a Firebase
        val database = FirebaseDatabase.getInstance().reference
        val testRef = database.child("test_connection")

        testRef.setValue("¡Conexión exitosa!")
            .addOnSuccessListener {
                Log.d("FirebaseTest", "Dato de prueba escrito correctamente")
                Toast.makeText(this, "Conexión a Firebase OK", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Log.e("FirebaseTest", "Error al escribir dato de prueba", it)
                Toast.makeText(this, "Error de conexión a Firebase: ${it.message}", Toast.LENGTH_LONG).show()
            }

        setContent {
            AppMovimientosTheme {
                MyApp()
            }
        }
    }
}
// Pantallas principales
// ==================== PANTALLA DE LOGIN ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavHostController) {
    val auth = FirebaseAuth.getInstance()

    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var mostrarContrasena by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.PrimaryGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- Logo personalizado ---
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(Color.White.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(80.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
            Text("ECONOTE", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(48.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    OutlinedTextField(
                        value = correo,
                        onValueChange = { correo = it },
                        label = { Text("Correo electrónico") },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = contrasena,
                        onValueChange = { contrasena = it },
                        label = { Text("Contraseña") },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { mostrarContrasena = !mostrarContrasena }) {
                                Icon(
                                    if (mostrarContrasena) Icons.Filled.Lock else Icons.Filled.Lock,
                                    contentDescription = null
                                )
                            }
                        },
                        visualTransformation = if (mostrarContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (correo.isBlank() || contrasena.isBlank()) {
                                errorMessage = "Por favor ingresa correo y contraseña"
                            } else {
                                isLoading = true
                                auth.signInWithEmailAndPassword(correo, contrasena)
                                    .addOnCompleteListener { task ->
                                        isLoading = false
                                        if (task.isSuccessful) {
                                            navController.navigate("main") {
                                                popUpTo("login") { inclusive = true }
                                            }
                                        } else {
                                            errorMessage = task.exception?.message
                                        }
                                    }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Iniciar Sesión", fontSize = 16.sp, color = Color.White)
                        }
                    }

                    errorMessage?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, color = Color.Red, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(onClick = { navController.navigate("registroUsuario") }) {
                        Text("¿No tienes cuenta? Regístrate aquí", color = Color.Gray)
                    }
                }
            }
        }
    }
}
@Composable
fun MyApp() {
    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    // Si el usuario ya está autenticado, ir a "main", si no, ir al login
    val startDestination = if (currentUser != null) "main" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") { LoginScreen(navController) }
        composable("main") { MainScreen(navController) }
        composable("registro") { RegistroScreen(navController) }
        composable("lista") { ListaScreen(navController) }
        composable("registroUsuario") { RegistroUsuarioScreen(navController) }
        composable("categorias") { CategoriasScreen(navController) }
        composable("nuevaCategoria") { NuevaCategoriaScreen(navController) }
        composable("cuentas") { CuentasScreen(navController) }
        composable("nuevaCuenta") { NuevaCuentaScreen(navController) }
        composable("reportes") { ReportesScreen(navController) }
        composable("reporteCategoria") { ReporteCategoriaScreen(navController) }
        composable("reporteMes") { ReporteMesScreen(navController) }
        composable("reporteTotal") { ReporteTotalScreen(navController) }
    }
}


// Componentes reutilizables
@Composable
fun AnimatedButton(
    text: String,
    icon: ImageVector,
    gradient: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )

    Card(
        modifier = modifier
            .scale(scale)
            .clickable {
                isPressed = true
                onClick()
            },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .background(gradient)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = text,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            delay(100)
            isPressed = false
        }
    }
}

@Composable
fun CategoryCard(
    category: Category,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(
                        if (category.type == "Ingreso") AppColors.IncomeGradient else AppColors.ExpenseGradient,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (category.icon) {
                        "Work" -> Icons.Filled.Build
                        "Home" -> Icons.Filled.Home
                        "Food" -> Icons.Filled.Place
                        "Transport" -> Icons.Filled.Face
                        "Health" -> Icons.Filled.Favorite
                        else -> Icons.Filled.Menu
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF2E7D32)
                )
                Text(
                    text = category.type,
                    color = if (category.type == "Ingreso") Color(0xFF4CAF50) else Color(0xFFFF5722),
                    fontSize = 14.sp
                )
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = Color(0xFF2196F3))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = Color(0xFFE57373))
                }
            }
        }
    }
}

@Composable
fun AccountCard(
    account: Account,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(AppColors.AccountGradient, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (account.type) {
                        "Banco" -> Icons.Filled.DateRange
                        "Efectivo" -> Icons.Filled.Check
                        "Ahorros" -> Icons.Filled.Check
                        else -> Icons.Filled.Done
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF2E7D32)
                )
                Text(
                    text = if (account.bank.isNotEmpty()) "${account.type} - ${account.bank}" else account.type,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
                Text(
                    text = "S/. ${String.format("%.2f", account.balance)}",  // ✅ CAMBIO
                    color = Color(0xFF4CAF50),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Editar", tint = Color(0xFF2196F3))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = Color(0xFFE57373))
                }
            }
        }
    }
}

// Pantallas principales
// ==================== PANTALLA DE LOGIN ====================
// ==================== MEJORAS PARA MAINSCREEN ====================
// Reemplaza tu MainScreen actual con esta versión mejorada

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(navController: NavHostController) {
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().reference
    val context = LocalContext.current

    var cuentas by remember { mutableStateOf(listOf<Account>()) }
    var movimientos by remember { mutableStateOf(listOf<Expense>()) }
    var balanceTotal by remember { mutableStateOf(0.0) }
    var gastoTotal by remember { mutableStateOf(0.0) }
    var ingresoTotal by remember { mutableStateOf(0.0) }
    var cuentaSeleccionada by remember { mutableStateOf<Account?>(null) }

    // 🆕 Estados para el dashboard temporal
    var periodoSeleccionado by remember { mutableStateOf("Mes Actual") }
    var expandedPeriodo by remember { mutableStateOf(false) }
    var gastosMensuales by remember { mutableStateOf(mapOf<String, Double>()) }
    var categoriasMasGastadas by remember { mutableStateOf(listOf<Pair<String, Double>>()) }
    var categorias by remember { mutableStateOf(mapOf<String, Category>()) }

    // 🆕 Cargar categorías
    LaunchedEffect(uid) {
        if (uid != null) {
            database.child("users").child(uid).child("categorias")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val mapa = mutableMapOf<String, Category>()
                        for (child in snapshot.children) {
                            val category = child.getValue(Category::class.java)
                            category?.let { mapa[child.key ?: ""] = it.copy(id = child.key ?: "") }
                        }
                        categorias = mapa
                    }
                    override fun onCancelled(error: DatabaseError) {}
                })
        }
    }

    // 📊 Leer cuentas y movimientos con análisis mejorado
    LaunchedEffect(uid) {
        if (uid != null) {
            database.child("users").child(uid).child("cuentas")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val lista = mutableListOf<Account>()
                        var total = 0.0
                        for (child in snapshot.children) {
                            val account = child.getValue(Account::class.java)
                            account?.let {
                                val cuenta = it.copy(id = child.key ?: "")
                                lista.add(cuenta)
                                total += cuenta.balance
                            }
                        }
                        cuentas = lista
                        balanceTotal = total
                    }
                    override fun onCancelled(error: DatabaseError) {}
                })

            database.child("users").child(uid).child("movimientos")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val lista = mutableListOf<Expense>()
                        var gasto = 0.0
                        var ingreso = 0.0
                        val gastosPorMes = mutableMapOf<String, Double>()
                        val gastosPorCategoria = mutableMapOf<String, Double>()

                        for (child in snapshot.children) {
                            val movimiento = child.getValue(Expense::class.java)
                            movimiento?.let {
                                val mov = it.copy(id = child.key ?: "")
                                lista.add(mov)
                                val monto = mov.amount.toDoubleOrNull() ?: 0.0

                                if (mov.type == "Gasto") {
                                    gasto += monto
                                    gastosPorCategoria[mov.categoryId] =
                                        (gastosPorCategoria[mov.categoryId] ?: 0.0) + monto
                                } else {
                                    ingreso += monto
                                }

                                // Agrupar por mes
                                try {
                                    val partes = mov.date.split("/")
                                    if (partes.size == 3 && mov.type == "Gasto") {
                                        val mesAnio = "${partes[1]}/${partes[2]}"
                                        gastosPorMes[mesAnio] = (gastosPorMes[mesAnio] ?: 0.0) + monto
                                    }
                                } catch (e: Exception) {}
                            }
                        }

                        movimientos = lista.sortedByDescending { it.date }
                        gastoTotal = gasto
                        ingresoTotal = ingreso
                        gastosMensuales = gastosPorMes
                        categoriasMasGastadas = gastosPorCategoria.toList()
                            .sortedByDescending { it.second }.take(5)
                    }
                    override fun onCancelled(error: DatabaseError) {}
                })
        }
    }

    // 🆕 Filtrar movimientos según período
    val movimientosFiltrados = remember(movimientos, periodoSeleccionado) {
        val calendar = Calendar.getInstance()
        when (periodoSeleccionado) {
            "Mes Actual" -> {
                val mesActual = calendar.get(Calendar.MONTH) + 1
                val anioActual = calendar.get(Calendar.YEAR)
                movimientos.filter { mov ->
                    try {
                        val partes = mov.date.split("/")
                        partes.size == 3 && partes[1].toInt() == mesActual && partes[2].toInt() == anioActual
                    } catch (e: Exception) { false }
                }
            }
            "Últimos 3 Meses" -> movimientos.take(100)
            "Último Año" -> {
                val anioActual = calendar.get(Calendar.YEAR)
                movimientos.filter { mov ->
                    try {
                        val partes = mov.date.split("/")
                        partes.size == 3 && partes[2].toInt() == anioActual
                    } catch (e: Exception) { false }
                }.take(200)
            }
            else -> movimientos.take(50)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = "Logo",
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ECONOTE", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        auth.signOut()
                        navController.navigate("login") {
                            popUpTo("main") { inclusive = true }
                        }
                    }) {
                        Icon(Icons.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 📊 Card de Balance Total
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(AppColors.PrimaryGradient)
                                .padding(24.dp)
                        ) {
                            Column {
                                Text(
                                    "Balance Total",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 16.sp
                                )
                                Text(
                                    "S/. %.2f".format(balanceTotal),
                                    color = Color.White,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Filled.KeyboardArrowUp,
                                                contentDescription = null,
                                                tint = Color(0xFF4CAF50),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text("Ingresos", color = Color.White, fontSize = 14.sp)
                                        }
                                        Text(
                                            "S/. %.2f".format(ingresoTotal),
                                            color = Color.White,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Filled.ArrowDropDown,
                                                contentDescription = null,
                                                tint = Color(0xFFFF5722),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text("Gastos", color = Color.White, fontSize = 14.sp)
                                        }
                                        Text(
                                            "S/. %.2f".format(gastoTotal),
                                            color = Color.White,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 🆕 Selector de Período
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Período de análisis",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box {
                                OutlinedButton(
                                    onClick = { expandedPeriodo = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Filled.DateRange, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(periodoSeleccionado)
                                    Spacer(modifier = Modifier.weight(1f))
                                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                                }
                                DropdownMenu(
                                    expanded = expandedPeriodo,
                                    onDismissRequest = { expandedPeriodo = false }
                                ) {
                                    listOf("Mes Actual", "Últimos 3 Meses", "Último Año", "Todo").forEach { periodo ->
                                        DropdownMenuItem(
                                            text = { Text(periodo) },
                                            onClick = {
                                                periodoSeleccionado = periodo
                                                expandedPeriodo = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 🆕 Top 5 Categorías con Más Gastos
                if (categoriasMasGastadas.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Top 5 Categorías",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )
                                    TextButton(onClick = { navController.navigate("reporteCategoria") }) {
                                        Text("Ver todo", fontSize = 12.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                categoriasMasGastadas.forEach { (categoriaId, monto) ->
                                    val categoria = categorias[categoriaId]
                                    val porcentaje = if (gastoTotal > 0) (monto / gastoTotal) * 100 else 0.0

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            when (categoria?.icon) {
                                                "Work" -> Icons.Filled.Build
                                                "Home" -> Icons.Filled.Home
                                                "Food" -> Icons.Filled.Place
                                                "Transport" -> Icons.Filled.Face
                                                "Health" -> Icons.Filled.Favorite
                                                else -> Icons.Filled.Menu
                                            },
                                            contentDescription = null,
                                            tint = Color(0xFFFF5722),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                categoria?.name ?: "Sin categoría",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .background(Color(0xFFE0E0E0), RoundedCornerShape(3.dp))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(fraction = (porcentaje / 100).toFloat())
                                                        .height(6.dp)
                                                        .background(
                                                            AppColors.ExpenseGradient,
                                                            RoundedCornerShape(3.dp)
                                                        )
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                "S/. %.0f".format(monto),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFFF5722)
                                            )
                                            Text(
                                                "%.1f%%".format(porcentaje),
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 🆕 Gráfico de Tendencia Mensual
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "Tendencia de Gastos",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                                TextButton(onClick = { navController.navigate("reporteTotal") }) {
                                    Text("Ver detalle", fontSize = 12.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            val ultimos6Meses = gastosMensuales.toList()
                                .sortedByDescending { it.first }
                                .take(6)
                                .reversed()

                            if (ultimos6Meses.isNotEmpty()) {
                                val maxGasto = ultimos6Meses.maxOfOrNull { it.second } ?: 1.0

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    ultimos6Meses.forEach { (mesAnio, monto) ->
                                        val altura = ((monto / maxGasto) * 100).toFloat()
                                        val mes = mesAnio.split("/").firstOrNull() ?: ""
                                        val nombreMes = when(mes) {
                                            "1" -> "Ene"
                                            "2" -> "Feb"
                                            "3" -> "Mar"
                                            "4" -> "Abr"
                                            "5" -> "May"
                                            "6" -> "Jun"
                                            "7" -> "Jul"
                                            "8" -> "Ago"
                                            "9" -> "Sep"
                                            "10" -> "Oct"
                                            "11" -> "Nov"
                                            "12" -> "Dic"
                                            else -> mes
                                        }

                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(32.dp)
                                                    .height((altura * 0.8f).dp)
                                                    .background(
                                                        AppColors.ExpenseGradient,
                                                        RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                                                    )
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                nombreMes,
                                                fontSize = 10.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    "No hay datos suficientes",
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(vertical = 32.dp)
                                )
                            }
                        }
                    }
                }

                // 📱 Botones de Acción Principales
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AnimatedButton(
                                text = "Registrar",
                                icon = Icons.Filled.Add,
                                gradient = AppColors.ExpenseGradient,
                                onClick = { navController.navigate("registro") },
                                modifier = Modifier.weight(1f)
                            )
                            AnimatedButton(
                                text = "Categorías",
                                icon = Icons.Filled.Menu,
                                gradient = AppColors.CategoryGradient,
                                onClick = { navController.navigate("categorias") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        AnimatedButton(
                            text = "Ver Reportes Completos",
                            icon = Icons.Filled.Star,
                            gradient = Brush.linearGradient(
                                colors = listOf(Color(0xFFFF6B6B), Color(0xFFFFE66D))
                            ),
                            onClick = { navController.navigate("reportes") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 💳 Sección de Cuentas
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Mis Cuentas (${cuentas.size})",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = { navController.navigate("cuentas") }) {
                                Text("Administrar")
                            }
                        }

                        if (cuentas.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Filled.MailOutline,
                                            contentDescription = null,
                                            modifier = Modifier.size(48.dp),
                                            tint = Color.Gray
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("No hay cuentas", color = Color.Gray, fontSize = 16.sp)
                                        TextButton(onClick = { navController.navigate("nuevaCuenta") }) {
                                            Text("Crear primera cuenta")
                                        }
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                cuentas.take(3).forEach { cuenta ->
                                    CuentaCardCompacta(
                                        cuenta = cuenta,
                                        onClick = { cuentaSeleccionada = cuenta }
                                    )
                                }
                                if (cuentas.size > 3) {
                                    TextButton(
                                        onClick = { navController.navigate("cuentas") },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Ver todas las cuentas (${cuentas.size})")
                                    }
                                }
                            }
                        }
                    }
                }

                // 📋 Movimientos Recientes
                item {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Movimientos Recientes",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            TextButton(onClick = { navController.navigate("lista") }) {
                                Text("Ver todos")
                            }
                        }

                        if (movimientosFiltrados.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Filled.DateRange,
                                            contentDescription = null,
                                            modifier = Modifier.size(48.dp),
                                            tint = Color.Gray
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("No hay movimientos", color = Color.Gray, fontSize = 16.sp)
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                movimientosFiltrados.take(5).forEach { movimiento ->
                                    MovimientoCardCompacto(
                                        movimiento = movimiento,
                                        cuenta = cuentas.find { it.id == movimiento.accountId }
                                    )
                                }
                                if (movimientosFiltrados.size > 5) {
                                    TextButton(
                                        onClick = { navController.navigate("lista") },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Ver todos los movimientos (${movimientos.size} total)")
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    cuentaSeleccionada?.let { cuenta ->
        MovimientosPorCuentaDialog(
            cuenta = cuenta,
            movimientos = movimientos.filter { it.accountId == cuenta.id },
            onDismiss = { cuentaSeleccionada = null },
            onDeleteMovimiento = { movimiento ->
                if (uid != null) {
                    database.child("users").child(uid).child("movimientos")
                        .child(movimiento.id).removeValue()
                        .addOnSuccessListener {
                            Toast.makeText(context, "Movimiento eliminado", Toast.LENGTH_SHORT).show()
                        }
                }
            }
        )
    }
}

// 🆕 Card de Cuenta Compacta
@Composable
fun CuentaCardCompacta(
    cuenta: Account,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Email,
                contentDescription = null,
                tint = Color(0xFF667eea),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    cuenta.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                if (cuenta.bank.isNotEmpty()) {
                    Text(
                        cuenta.bank,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
            Text(
                "S/. ${String.format("%.2f", cuenta.balance)}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4CAF50)
            )
        }
    }
}

// 🆕 Card de Movimiento Compacto
@Composable
fun MovimientoCardCompacto(
    movimiento: Expense,
    cuenta: Account?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (movimiento.type == "Gasto")
                Color(0xFFFFF8F0) else Color(0xFFF1F8F4)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (movimiento.type == "Gasto")
                    Icons.Filled.ArrowDropDown else Icons.Filled.KeyboardArrowUp,
                contentDescription = null,
                tint = if (movimiento.type == "Gasto")
                    Color(0xFFFF5722) else Color(0xFF4CAF50),
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    movimiento.description,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                Text(
                    "${cuenta?.name ?: "Cuenta"} • ${movimiento.date}",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    maxLines = 1
                )
            }

            Text(
                "${if (movimiento.type == "Gasto") "-" else "+"}S/. ${movimiento.amount}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (movimiento.type == "Gasto")
                    Color(0xFFFF5722) else Color(0xFF4CAF50)
            )
        }
    }
}
// 🔹 Tarjeta de Cuenta Detallada
@Composable
fun CuentaCardDetallada(
    cuenta: Account,
    gastoTotal: Double,
    cantidadMovimientos: Int,
    onClick: () -> Unit
) {
    // Gradiente simple y universal
    val accountGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF8360c3),  // Azul
            Color(0xFF2ebf91)   // Azul claro
        )
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .background(accountGradient)
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            cuenta.name,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (cuenta.bank.isNotEmpty()) {
                            Text(
                                cuenta.bank,
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 14.sp
                            )
                        }
                    }
                    Icon(
                        Icons.Filled.Email,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Saldo disponible",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
                Text(
                    "S/. ${String.format("%.2f", cuenta.balance)}",  // ✅ CAMBIO: Formatear el Double
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "Gastado",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                        Text(
                            "S/. %.2f".format(gastoTotal),
                            color = Color(0xFFFFB74D),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "Movimientos",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                        Text(
                            "$cantidadMovimientos",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
// 🔹 Tarjeta de Movimiento
@Composable
fun MovimientoCard(
    movimiento: Expense,
    cuenta: Account?,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (movimiento.type == "Gasto")
                Color(0xFFFFF3E0) else Color(0xFFE8F5E9)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (movimiento.type == "Gasto")
                            AppColors.ExpenseGradient else AppColors.IncomeGradient,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (movimiento.type == "Gasto")
                        Icons.Filled.ArrowDropDown else Icons.Filled.KeyboardArrowUp,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    movimiento.description,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    cuenta?.name ?: "Cuenta desconocida",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
                Text(
                    movimiento.date,
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${if (movimiento.type == "Gasto") "-" else "+"}S/. ${movimiento.amount}",
                    color = if (movimiento.type == "Gasto")
                        Color(0xFFFF5722) else Color(0xFF4CAF50),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Eliminar",
                        tint = Color(0xFFE57373),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar Movimiento") },
            text = { Text("¿Estás seguro de eliminar este movimiento?") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete()
                    showDeleteDialog = false
                }) {
                    Text("Eliminar", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// 🔹 Diálogo de Movimientos por Cuenta
@Composable
fun MovimientosPorCuentaDialog(
    cuenta: Account,
    movimientos: List<Expense>,
    onDismiss: () -> Unit,
    onDeleteMovimiento: (Expense) -> Unit
) {
    val gastoTotal = movimientos
        .filter { it.type == "Gasto" }
        .sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
    val ingresoTotal = movimientos
        .filter { it.type == "Ingreso" }
        .sumOf { it.amount.toDoubleOrNull() ?: 0.0 }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(cuenta.name, fontWeight = FontWeight.Bold)
                Text(
                    "Saldo: S/. ${String.format("%.2f", cuenta.balance)}",  // ✅ CAMBIO
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
            ) {
                // Resumen
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF5F5F5)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Ingresos", fontSize = 12.sp, color = Color.Gray)
                            Text(
                                "S/. %.2f".format(ingresoTotal),
                                color = Color(0xFF4CAF50),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Gastos", fontSize = 12.sp, color = Color.Gray)
                            Text(
                                "S/. %.2f".format(gastoTotal),
                                color = Color(0xFFFF5722),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Total", fontSize = 12.sp, color = Color.Gray)
                            Text(
                                "${movimientos.size}",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (movimientos.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No hay movimientos", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(movimientos.size) { index ->
                            val mov = movimientos[index]
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (mov.type == "Gasto")
                                        Color(0xFFFFF3E0) else Color(0xFFE8F5E9)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            mov.description,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            mov.date,
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    Text(
                                        "${if (mov.type == "Gasto") "-" else "+"}S/. ${mov.amount}",
                                        color = if (mov.type == "Gasto")
                                            Color(0xFFFF5722) else Color(0xFF4CAF50),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}
// ==================== PANTALLA NUEVA CATEGORÍA ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaCategoriaScreen(navController: NavHostController) {
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().reference
    val context = LocalContext.current

    var nombre by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Gasto") }
    var iconoSeleccionado by remember { mutableStateOf("ShoppingCart") }
    var expandedTipo by remember { mutableStateOf(false) }
    var expandedIcono by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val iconos = mapOf(
        "ShoppingCart" to Icons.Filled.ShoppingCart,
        "Work" to Icons.Filled.Person,
        "Home" to Icons.Filled.Home,
        "Food" to Icons.Filled.Place,
        "Transport" to Icons.Filled.AccountBox,
        "Health" to Icons.Filled.Favorite,
        "Entertainment" to Icons.Filled.Create,
        "Education" to Icons.Filled.Place,
        "Salary" to Icons.Filled.Check,
        "Gift" to Icons.Filled.ShoppingCart
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva Categoría", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        "Crear Nueva Categoría",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre de la categoría") },
                        leadingIcon = { Icon(Icons.Filled.Menu, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Box {
                        OutlinedButton(
                            onClick = { expandedTipo = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                if (tipo == "Ingreso") Icons.Filled.KeyboardArrowUp else Icons.Filled.ArrowDropDown,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tipo)
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = expandedTipo,
                            onDismissRequest = { expandedTipo = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Gasto") },
                                onClick = { tipo = "Gasto"; expandedTipo = false },
                                leadingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Ingreso") },
                                onClick = { tipo = "Ingreso"; expandedTipo = false },
                                leadingIcon = { Icon(Icons.Filled.KeyboardArrowUp, contentDescription = null) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Box {
                        OutlinedButton(
                            onClick = { expandedIcono = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                iconos[iconoSeleccionado] ?: Icons.Filled.Menu,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Seleccionar icono")
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = expandedIcono,
                            onDismissRequest = { expandedIcono = false }
                        ) {
                            iconos.forEach { (key, icon) ->
                                DropdownMenuItem(
                                    text = { Text(key) },
                                    onClick = { iconoSeleccionado = key; expandedIcono = false },
                                    leadingIcon = { Icon(icon, contentDescription = null) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (nombre.isBlank()) {
                                errorMessage = "Por favor ingresa un nombre para la categoría"
                            } else if (uid != null) {
                                val categoryId = database.child("users").child(uid).child("categorias").push().key!!
                                val categoria = Category(
                                    id = categoryId,
                                    name = nombre,
                                    type = tipo,
                                    icon = iconoSeleccionado,
                                    color = if (tipo == "Ingreso") "#4CAF50" else "#FF5722"
                                )

                                database.child("users").child(uid).child("categorias").child(categoryId)
                                    .setValue(categoria)
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "Categoría creada exitosamente", Toast.LENGTH_SHORT).show()
                                        navController.popBackStack()
                                    }
                                    .addOnFailureListener {
                                        errorMessage = "Error al crear la categoría: ${it.message}"
                                    }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = nombre.isNotBlank()
                    ) {
                        Text("Crear Categoría", fontSize = 16.sp)
                    }

                    errorMessage?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, color = Color.Red, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

// ==================== PANTALLA ADMINISTRAR CUENTAS ====================
// ==================== PANTALLA ADMINISTRAR CUENTAS PREMIUM ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CuentasScreen(navController: NavHostController) {
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().reference
    val context = LocalContext.current

    var cuentas by remember { mutableStateOf(listOf<Account>()) }
    var movimientos by remember { mutableStateOf(listOf<Expense>()) }
    var showDeleteDialog by remember { mutableStateOf<Account?>(null) }
    var cuentaSeleccionada by remember { mutableStateOf<Account?>(null) }
    var showEditDialog by remember { mutableStateOf<Account?>(null) }
    var showEditSaldoDialog by remember { mutableStateOf<Account?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // 🔹 Leer las cuentas del usuario desde Firebase
    LaunchedEffect(uid) {
        if (uid != null) {
            database.child("users").child(uid).child("cuentas")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val lista = mutableListOf<Account>()
                        for (child in snapshot.children) {
                            val account = child.getValue(Account::class.java)
                            account?.let { lista.add(it.copy(id = child.key ?: "")) }
                        }
                        cuentas = lista
                        isLoading = false
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Log.e("Firebase", "Error al leer cuentas", error.toException())
                        isLoading = false
                    }
                })

            // 🔹 Leer movimientos
            database.child("users").child(uid).child("movimientos")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val lista = mutableListOf<Expense>()
                        for (child in snapshot.children) {
                            val movimiento = child.getValue(Expense::class.java)
                            movimiento?.let {
                                lista.add(it.copy(id = child.key ?: ""))
                            }
                        }
                        movimientos = lista
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Log.e("Firebase", "Error al leer movimientos", error.toException())
                    }
                })
        }
    }

    val balanceTotal = cuentas.sumOf { it.balance }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mis Cuentas",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF10B981) // Verde esmeralda
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("nuevaCuenta") },
                containerColor = Color(0xFF10B981),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = "Nueva Cuenta",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFECFDF5), // Verde muy claro
                            Color(0xFFD1FAE5)  // Verde menta suave
                        )
                    )
                )
                .padding(padding)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF10B981)
                    )
                }
            } else if (cuentas.isEmpty()) {
                // 🔹 Estado vacío mejorado
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        // Ícono decorativo
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .background(
                                    color = Color(0xFFD1FAE5),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.AccountBox,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = Color(0xFF10B981)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            "No hay cuentas aún",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            "Crea tu primera cuenta bancaria",
                            fontSize = 14.sp,
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "y comienza a gestionar tu dinero",
                            fontSize = 14.sp,
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Botón de acción
                        Button(
                            onClick = { navController.navigate("nuevaCuenta") },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF10B981)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(50.dp)
                        ) {
                            Icon(
                                Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Crear Primera Cuenta",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 🔹 Resumen total MEJORADO
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFF10B981), // Verde esmeralda
                                                Color(0xFF059669), // Verde oscuro
                                                Color(0xFF047857)  // Verde profundo
                                            ),
                                            start = Offset(0f, 0f),
                                            end = Offset(1000f, 1000f)
                                        )
                                    )
                                    .padding(24.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                "Balance Total",
                                                color = Color.White.copy(alpha = 0.9f),
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                "S/. %.2f".format(balanceTotal),
                                                color = Color.White,
                                                fontSize = 38.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }

                                        // Ícono decorativo
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .background(
                                                    color = Color.White.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(14.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Filled.AccountCircle,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Barra de estadísticas
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                color = Color.White.copy(alpha = 0.15f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Filled.AccountCircle,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                "${cuentas.size} cuenta${if (cuentas.size != 1) "s" else ""}",
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Filled.Send,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                "${movimientos.size} movimientos",
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Encabezado de lista
                    item {
                        Text(
                            "Todas las cuentas (${cuentas.size})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF475569),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    // 🔹 Lista de cuentas
                    itemsIndexed(cuentas) { _, account ->
                        val movimientosCuenta = movimientos.filter { it.accountId == account.id }

                        CuentaCardCompacta(
                            cuenta = account,
                            cantidadMovimientos = movimientosCuenta.size,
                            onClick = { cuentaSeleccionada = account },
                            onEdit = { showEditDialog = account },
                            onEditSaldo = { showEditSaldoDialog = account },
                            onDelete = { showDeleteDialog = account }
                        )
                    }

                    // Espacio para el FAB
                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }

    // 🔹 Diálogo de historial de movimientos
    cuentaSeleccionada?.let { cuenta ->
        HistorialCuentaDialog(
            cuenta = cuenta,
            movimientos = movimientos.filter { it.accountId == cuenta.id },
            onDismiss = { cuentaSeleccionada = null },
            onDeleteMovimiento = { movimiento ->
                if (uid != null) {
                    database.child("users").child(uid).child("movimientos")
                        .child(movimiento.id).removeValue()
                        .addOnSuccessListener {
                            Toast.makeText(context, "✓ Movimiento eliminado", Toast.LENGTH_SHORT).show()
                        }
                }
            }
        )
    }

    // 🔹 Diálogo de editar cuenta
    showEditDialog?.let { cuenta ->
        EditarCuentaDialog(
            cuenta = cuenta,
            onDismiss = { showEditDialog = null },
            onSave = { cuentaActualizada ->
                if (uid != null) {
                    database.child("users").child(uid).child("cuentas")
                        .child(cuenta.id)
                        .setValue(cuentaActualizada)
                        .addOnSuccessListener {
                            Toast.makeText(context, "✓ Cuenta actualizada", Toast.LENGTH_SHORT).show()
                            showEditDialog = null
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }
        )
    }

    // 🔹 Diálogo de editar saldo
    showEditSaldoDialog?.let { cuenta ->
        EditarSaldoDialog(
            cuenta = cuenta,
            onDismiss = { showEditSaldoDialog = null },
            onSave = { nuevoSaldo ->
                if (uid != null) {
                    database.child("users").child(uid).child("cuentas")
                        .child(cuenta.id).child("balance")
                        .setValue(nuevoSaldo)
                        .addOnSuccessListener {
                            Toast.makeText(context, "✓ Saldo actualizado", Toast.LENGTH_SHORT).show()
                            showEditSaldoDialog = null
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }
        )
    }

    // 🔹 Diálogo de eliminación MEJORADO
    showDeleteDialog?.let { account ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            icon = {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    "Eliminar Cuenta",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        "¿Estás seguro de eliminar la cuenta '${account.name}'?",
                        color = Color(0xFF1E293B),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "⚠️ Esta acción también eliminará todos los movimientos asociados y no se puede deshacer.",
                        color = Color(0xFFEF4444),
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (uid != null) {
                            val cuentaRef = database.child("users").child(uid).child("cuentas").child(account.id)
                            cuentaRef.removeValue()
                                .addOnSuccessListener {
                                    val movimientosRef = database.child("users").child(uid).child("movimientos")
                                    movimientosRef.get().addOnSuccessListener { snapshot ->
                                        for (child in snapshot.children) {
                                            val movimiento = child.getValue(Expense::class.java)
                                            if (movimiento?.accountId == account.id) {
                                                movimientosRef.child(child.key ?: "").removeValue()
                                            }
                                        }
                                        Toast.makeText(context, "✓ Cuenta eliminada", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .addOnFailureListener {
                                    Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                                }
                        }
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEF4444)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Eliminar", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteDialog = null },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Text("Cancelar", color = Color(0xFF64748B))
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }
}

// 🔹 Tarjeta de cuenta compacta
@Composable
fun CuentaCardCompacta(
    cuenta: Account,
    cantidadMovimientos: Int,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onEditSaldo: () -> Unit,
    onDelete: () -> Unit
) {
    var expandedMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(AppColors.AccountGradient, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (cuenta.type) {
                        "Banco" -> Icons.Filled.DateRange
                        "Efectivo" -> Icons.Filled.Check
                        "Ahorros" -> Icons.Filled.Lock
                        else -> Icons.Filled.Done
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Información
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cuenta.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF2E7D32)
                )
                if (cuenta.bank.isNotEmpty()) {
                    Text(
                        text = cuenta.bank,
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "S/. ${String.format("%.2f", cuenta.balance)}",
                        color = Color(0xFF4CAF50),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• $cantidadMovimientos mov.",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }

            // Menú de opciones
            Box {
                IconButton(onClick = { expandedMenu = true }) {
                    Icon(
                        Icons.Filled.MoreVert,
                        contentDescription = "Opciones",
                        tint = Color.Gray
                    )
                }

                DropdownMenu(
                    expanded = expandedMenu,
                    onDismissRequest = { expandedMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Editar cuenta") },
                        onClick = {
                            expandedMenu = false
                            onEdit()
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = null,
                                tint = Color(0xFF2196F3)
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Actualizar saldo") },
                        onClick = {
                            expandedMenu = false
                            onEditSaldo()
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color(0xFF4CAF50)
                            )
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Eliminar cuenta") },
                        onClick = {
                            expandedMenu = false
                            onDelete()
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = null,
                                tint = Color(0xFFE57373)
                            )
                        }
                    )
                }
            }
        }
    }
}

// 🔹 Diálogo de historial de cuenta
@Composable
fun HistorialCuentaDialog(
    cuenta: Account,
    movimientos: List<Expense>,
    onDismiss: () -> Unit,
    onDeleteMovimiento: (Expense) -> Unit
) {
    val gastoTotal = movimientos
        .filter { it.type == "Gasto" }
        .sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
    val ingresoTotal = movimientos
        .filter { it.type == "Ingreso" }
        .sumOf { it.amount.toDoubleOrNull() ?: 0.0 }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(cuenta.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                if (cuenta.bank.isNotEmpty()) {
                    Text(
                        cuenta.bank,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
                Text(
                    "Saldo: S/. ${String.format("%.2f", cuenta.balance)}",
                    fontSize = 16.sp,
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
            ) {
                // Resumen
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF5F5F5)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Filled.KeyboardArrowUp,
                                contentDescription = null,
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(20.dp)
                            )
                            Text("Ingresos", fontSize = 12.sp, color = Color.Gray)
                            Text(
                                "S/. %.2f".format(ingresoTotal),
                                color = Color(0xFF4CAF50),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Filled.ArrowDropDown,
                                contentDescription = null,
                                tint = Color(0xFFFF5722),
                                modifier = Modifier.size(20.dp)
                            )
                            Text("Gastos", fontSize = 12.sp, color = Color.Gray)
                            Text(
                                "S/. %.2f".format(gastoTotal),
                                color = Color(0xFFFF5722),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Filled.List,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                            Text("Total", fontSize = 12.sp, color = Color.Gray)
                            Text(
                                "${movimientos.size}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (movimientos.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Filled.DateRange,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No hay movimientos", color = Color.Gray)
                        }
                    }
                } else {
                    Text(
                        "Historial de Movimientos",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(movimientos.size) { index ->
                            val mov = movimientos[index]
                            var showDeleteDialog by remember { mutableStateOf(false) }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (mov.type == "Gasto")
                                        Color(0xFFFFF3E0) else Color(0xFFE8F5E9)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            mov.description,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            mov.date,
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    Text(
                                        "${if (mov.type == "Gasto") "-" else "+"}S/. ${mov.amount}",
                                        color = if (mov.type == "Gasto")
                                            Color(0xFFFF5722) else Color(0xFF4CAF50),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    IconButton(
                                        onClick = { showDeleteDialog = true },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Delete,
                                            contentDescription = "Eliminar",
                                            tint = Color(0xFFE57373),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            if (showDeleteDialog) {
                                AlertDialog(
                                    onDismissRequest = { showDeleteDialog = false },
                                    title = { Text("Eliminar Movimiento") },
                                    text = { Text("¿Estás seguro?") },
                                    confirmButton = {
                                        TextButton(onClick = {
                                            onDeleteMovimiento(mov)
                                            showDeleteDialog = false
                                        }) {
                                            Text("Eliminar", color = Color.Red)
                                        }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showDeleteDialog = false }) {
                                            Text("Cancelar")
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

// 🔹 Diálogo para editar cuenta (sin tocar el saldo)
@Composable
fun EditarCuentaDialog(
    cuenta: Account,
    onDismiss: () -> Unit,
    onSave: (Account) -> Unit
) {
    var nombre by remember { mutableStateOf(cuenta.name) }
    var tipo by remember { mutableStateOf(cuenta.type) }
    var banco by remember { mutableStateOf(cuenta.bank) }
    var expandedTipo by remember { mutableStateOf(false) }
    var expandedBanco by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val tiposCuenta = listOf("Banco", "Efectivo", "Ahorros", "Tarjeta de Crédito")
    val bancos = listOf("BCP", "Interbank", "BBVA", "Scotiabank", "Banco de la Nación", "BanBif", "Otro")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Editar Cuenta", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 300.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Saldo actual: S/. ${String.format("%.2f", cuenta.balance)}",
                    fontSize = 14.sp,
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Nombre de la cuenta
                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        errorMessage = null
                    },
                    label = { Text("Nombre de la cuenta") },
                    leadingIcon = { Icon(Icons.Filled.AccountCircle, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    isError = errorMessage != null
                )

                // Tipo de cuenta
                Box {
                    OutlinedButton(
                        onClick = { expandedTipo = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            when (tipo) {
                                "Banco" -> Icons.Filled.DateRange
                                "Efectivo" -> Icons.Filled.Check
                                "Ahorros" -> Icons.Filled.Lock
                                else -> Icons.Filled.Done
                            },
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tipo)
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                    }

                    DropdownMenu(
                        expanded = expandedTipo,
                        onDismissRequest = { expandedTipo = false }
                    ) {
                        tiposCuenta.forEach { tipoItem ->
                            DropdownMenuItem(
                                text = { Text(tipoItem) },
                                onClick = {
                                    tipo = tipoItem
                                    expandedTipo = false
                                    if (tipoItem == "Efectivo") banco = ""
                                },
                                leadingIcon = {
                                    Icon(
                                        when (tipoItem) {
                                            "Banco" -> Icons.Filled.DateRange
                                            "Efectivo" -> Icons.Filled.Check
                                            "Ahorros" -> Icons.Filled.Lock
                                            else -> Icons.Filled.Done
                                        },
                                        contentDescription = null
                                    )
                                }
                            )
                        }
                    }
                }

                // Selección de banco (solo si no es efectivo)
                if (tipo != "Efectivo") {
                    Box {
                        OutlinedButton(
                            onClick = { expandedBanco = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (banco.isEmpty()) "Seleccionar banco" else banco)
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }

                        DropdownMenu(
                            expanded = expandedBanco,
                            onDismissRequest = { expandedBanco = false }
                        ) {
                            bancos.forEach { bancoItem ->
                                DropdownMenuItem(
                                    text = { Text(bancoItem) },
                                    onClick = {
                                        banco = bancoItem
                                        expandedBanco = false
                                    },
                                    leadingIcon = { Icon(Icons.Filled.Info, contentDescription = null) }
                                )
                            }
                        }
                    }
                }

                // Mensaje de error
                errorMessage?.let {
                    Text(it, color = Color.Red, fontSize = 12.sp)
                }

                // Nota informativa
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E0)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Info,
                            contentDescription = null,
                            tint = Color(0xFFFF9800),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "El saldo no se modifica aquí. Usa 'Actualizar saldo' desde el menú.",
                            fontSize = 12.sp,
                            color = Color(0xFFE65100)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        nombre.isBlank() -> errorMessage = "El nombre es obligatorio"
                        tipo != "Efectivo" && banco.isBlank() -> errorMessage = "Selecciona un banco"
                        else -> {
                            val cuentaActualizada = cuenta.copy(
                                name = nombre,
                                type = tipo,
                                bank = if (tipo == "Efectivo") "" else banco
                                // NO modificamos balance aquí
                            )
                            onSave(cuentaActualizada)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Guardar Cambios")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar")
            }
        }
    )
}

// 🔹 Diálogo para editar saldo
@Composable
fun EditarSaldoDialog(
    cuenta: Account,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var nuevoSaldo by remember { mutableStateOf(cuenta.balance.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Actualizar Saldo") },
        text = {
            Column {
                Text(
                    "Cuenta: ${cuenta.name}",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    "Saldo actual: S/. ${String.format("%.2f", cuenta.balance)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = nuevoSaldo,
                    onValueChange = {
                        nuevoSaldo = it
                        errorMessage = null
                    },
                    label = { Text("Nuevo saldo") },
                    leadingIcon = {
                        Icon(Icons.Filled.Check, contentDescription = null)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = errorMessage != null
                )

                errorMessage?.let {
                    Text(
                        it,
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val saldo = nuevoSaldo.toDoubleOrNull()
                    when {
                        nuevoSaldo.isBlank() -> errorMessage = "Ingresa un monto"
                        saldo == null -> errorMessage = "Monto inválido"
                        saldo < 0 -> errorMessage = "El saldo no puede ser negativo"
                        else -> onSave(saldo)
                    }
                }
            ) {
                Text("Actualizar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
// ==================== PANTALLA NUEVA CUENTA ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaCuentaScreen(navController: NavHostController) {
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().reference
    val context = LocalContext.current
    var saldoInicial by remember { mutableStateOf("") }

    var nombre by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Banco") }
    var banco by remember { mutableStateOf("") }
    var expandedTipo by remember { mutableStateOf(false) }
    var expandedBanco by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val tiposCuenta = listOf("Banco", "Efectivo", "Ahorros", "Tarjeta de Crédito")
    val bancos = listOf("BCP", "Interbank", "BBVA", "Scotiabank", "Banco de la Nación", "BanBif", "Otro")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva Cuenta", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        "Crear Nueva Cuenta",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Nombre de la cuenta
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre de la cuenta") },
                        leadingIcon = { Icon(Icons.Filled.KeyboardArrowUp, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Tipo de cuenta
                    Box {
                        OutlinedButton(
                            onClick = { expandedTipo = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                when (tipo) {
                                    "Banco" -> Icons.Filled.AddCircle
                                    "Efectivo" -> Icons.Filled.Check
                                    "Ahorros" -> Icons.Filled.Lock
                                    else -> Icons.Filled.Add
                                },
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tipo)
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }

                        DropdownMenu(
                            expanded = expandedTipo,
                            onDismissRequest = { expandedTipo = false }
                        ) {
                            tiposCuenta.forEach { tipoItem ->
                                DropdownMenuItem(
                                    text = { Text(tipoItem) },
                                    onClick = {
                                        tipo = tipoItem
                                        expandedTipo = false
                                        if (tipoItem == "Efectivo") banco = ""
                                    },
                                    leadingIcon = {
                                        Icon(
                                            when (tipoItem) {
                                                "Banco" -> Icons.Filled.AddCircle
                                                "Efectivo" -> Icons.Filled.Check
                                                "Ahorros" -> Icons.Filled.Lock
                                                else -> Icons.Filled.Add
                                            },
                                            contentDescription = null
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // Selección de banco (solo si no es efectivo)
                    if (tipo != "Efectivo") {
                        Spacer(modifier = Modifier.height(16.dp))

                        Box {
                            OutlinedButton(
                                onClick = { expandedBanco = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Info, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (banco.isEmpty()) "Seleccionar banco" else banco)
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                            }

                            DropdownMenu(
                                expanded = expandedBanco,
                                onDismissRequest = { expandedBanco = false }
                            ) {
                                bancos.forEach { bancoItem ->
                                    DropdownMenuItem(
                                        text = { Text(bancoItem) },
                                        onClick = {
                                            banco = bancoItem
                                            expandedBanco = false
                                        },
                                        leadingIcon = { Icon(Icons.Filled.Info, contentDescription = null) }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Botón para crear cuenta
                    Button(
                        onClick = {
                            when {
                                nombre.isBlank() -> errorMessage = "Por favor ingresa un nombre para la cuenta"
                                tipo != "Efectivo" && banco.isBlank() -> errorMessage = "Por favor selecciona un banco"
                                uid != null -> {
                                    val accountId = database.child("users").child(uid).child("cuentas").push().key!!
                                    val cuenta = Account(
                                        id = accountId,
                                        name = nombre,
                                        type = tipo,
                                        bank = if (tipo == "Efectivo") "" else banco,
                                        balance = saldoInicial.toDoubleOrNull() ?: 0.0  // ✅ Si está vacío, usa 0.0 por defecto
                                    )

                                    database.child("users").child(uid).child("cuentas").child(accountId)
                                        .setValue(cuenta)
                                        .addOnSuccessListener {
                                            Toast.makeText(context, "Cuenta creada exitosamente", Toast.LENGTH_SHORT).show()
                                            navController.popBackStack()
                                        }
                                        .addOnFailureListener {
                                            errorMessage = "Error al crear la cuenta: ${it.message}"
                                        }
                                }
                                else -> errorMessage = "Error de autenticación"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = nombre.isNotBlank() && (tipo == "Efectivo" || banco.isNotBlank())
                    ) {
                        Text("Crear Cuenta", fontSize = 16.sp)
                    }

                    // Mostrar error si ocurre
                    errorMessage?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, color = Color.Red, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.FROYO)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroUsuarioScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val database = FirebaseDatabase.getInstance().reference
    val context = LocalContext.current

    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var mostrarContrasena by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro de Usuario", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    OutlinedTextField(
                        value = nombre, onValueChange = { nombre = it },
                        label = { Text("Nombre completo") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = correo, onValueChange = { correo = it },
                        label = { Text("Correo electrónico") },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = usuario, onValueChange = { usuario = it },
                        label = { Text("Usuario") },
                        leadingIcon = { Icon(Icons.Filled.AccountBox, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = contrasena, onValueChange = { contrasena = it },
                        label = { Text("Contraseña") },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { mostrarContrasena = !mostrarContrasena }) {
                                Icon(
                                    imageVector = if (mostrarContrasena) Icons.Filled.Lock else Icons.Filled.Lock,
                                    contentDescription = null
                                )
                            }
                        },
                        visualTransformation = if (mostrarContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            when {
                                nombre.isBlank() || correo.isBlank() || usuario.isBlank() || contrasena.isBlank() -> {
                                    errorMessage = "Todos los campos son obligatorios."
                                }
                                !android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches() -> {
                                    errorMessage = "El correo no es válido."
                                }
                                contrasena.length < 6 -> {
                                    errorMessage = "La contraseña debe tener al menos 6 caracteres."
                                }
                                else -> {
                                    auth.createUserWithEmailAndPassword(correo, contrasena)
                                        .addOnCompleteListener { task ->
                                            if (task.isSuccessful) {
                                                val uid = auth.currentUser?.uid ?: return@addOnCompleteListener
                                                val userData = mapOf(
                                                    "nombre" to nombre,
                                                    "correo" to correo,
                                                    "usuario" to usuario
                                                )
                                                database.child("users").child(uid).setValue(userData)
                                                Toast.makeText(context, "Usuario registrado", Toast.LENGTH_SHORT).show()
                                                navController.popBackStack()
                                            } else {
                                                errorMessage = task.exception?.message
                                            }
                                        }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Registrar Usuario", fontSize = 16.sp)
                    }

                    errorMessage?.let {
                        Spacer(Modifier.height(12.dp))
                        Text(it, color = Color.Red, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel Principal", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = {
                        // Cierra sesión en Firebase
                        auth.signOut()

                        // Limpia la pila de pantallas y vuelve al login
                        navController.navigate("login") {
                            popUpTo("main") { inclusive = true }
                        }
                    }) {
                        Icon(Icons.Filled.ExitToApp, contentDescription = "Cerrar Sesión")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF5F7FA), Color(0xFFC3CFE2))
                    )
                )
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(AppColors.SecondaryGradient, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.MailOutline,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(60.dp)
                )
            }

            Text(
                "Mi App de Gastos",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = Color(0xFF2E7D32)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Botones principales
            AnimatedButton(
                "Nuevo Movimiento",
                Icons.Filled.Add,
                AppColors.ExpenseGradient,
                { navController.navigate("registro") },
                Modifier.fillMaxWidth()
            )

            AnimatedButton(
                "Ver Movimientos",
                Icons.Filled.List,
                AppColors.PrimaryGradient,
                { navController.navigate("lista") },
                Modifier.fillMaxWidth()
            )

            // Botones de administración
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedButton(
                    "Categorías",
                    Icons.Filled.Menu,
                    AppColors.CategoryGradient,
                    { navController.navigate("categorias") },
                    Modifier.weight(1f)
                )

                AnimatedButton(
                    "Cuentas",
                    Icons.Filled.Menu,
                    AppColors.AccountGradient,
                    { navController.navigate("cuentas") },
                    Modifier.weight(1f)
                )

            }
        }
    }
}


// Pantalla de Categorías
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriasScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().reference
    val context = LocalContext.current

    var categorias by remember { mutableStateOf(listOf<Category>()) }
    var showDeleteDialog by remember { mutableStateOf<Category?>(null) }
    var categoriaAEditar by remember { mutableStateOf<Category?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var filtroSeleccionado by remember { mutableStateOf("Todas") } // "Todas", "Ingreso", "Gasto"

    // Cargar categorías desde Firebase
    LaunchedEffect(uid) {
        if (uid != null) {
            database.child("users").child(uid).child("categorias")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val lista = mutableListOf<Category>()
                        for (child in snapshot.children) {
                            val category = child.getValue(Category::class.java)
                            category?.let { lista.add(it.copy(id = child.key ?: "")) }
                        }
                        categorias = lista
                        isLoading = false
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Log.e("Firebase", "Error al leer categorías", error.toException())
                        isLoading = false
                    }
                })
        }
    }

    // UI principal
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mis Categorías",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF6366F1) // Índigo vibrante
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("nuevaCategoria") },
                containerColor = Color(0xFF6366F1),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = "Nueva Categoría",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF0F4FF), // Azul muy claro
                            Color(0xFFE8EEFF)  // Lavanda suave
                        )
                    )
                )
                .padding(padding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header con estadísticas
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Total de Categorías",
                                    fontSize = 14.sp,
                                    color = Color(0xFF64748B),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    "${categorias.size}",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = TextStyle(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFF6366F1),
                                                Color(0xFF8B5CF6)
                                            )
                                        )
                                    )
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFF6366F1),
                                                Color(0xFF8B5CF6)
                                            )
                                        ),
                                        shape = RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Menu,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Estadísticas por tipo
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Ingresos
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFECFDF5)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "${categorias.count { it.type == "Ingreso" }}",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF10B981)
                                    )
                                    Text(
                                        "Ingresos",
                                        fontSize = 12.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }

                            // Gastos
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFFEF2F2)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "${categorias.count { it.type == "Gasto" }}",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFEF4444)
                                    )
                                    Text(
                                        "Gastos",
                                        fontSize = 12.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }
                        }
                    }
                }

                // 🎨 FILTROS DE CATEGORÍAS
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Botón "Todas"
                    FilterChip(
                        selected = filtroSeleccionado == "Todas",
                        onClick = { filtroSeleccionado = "Todas" },
                        label = {
                            Text(
                                "Todas (${categorias.size})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Menu,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF6366F1),
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White,
                            containerColor = Color.White,
                            labelColor = Color(0xFF64748B),
                            iconColor = Color(0xFF64748B)
                        )
                    )

                    // Botón "Ingresos"
                    FilterChip(
                        selected = filtroSeleccionado == "Ingreso",
                        onClick = { filtroSeleccionado = "Ingreso" },
                        label = {
                            Text(
                                "Ingresos (${categorias.count { it.type == "Ingreso" }})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.KeyboardArrowUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF10B981),
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White,
                            containerColor = Color.White,
                            labelColor = Color(0xFF64748B),
                            iconColor = Color(0xFF64748B)
                        )
                    )

                    // Botón "Gastos"
                    FilterChip(
                        selected = filtroSeleccionado == "Gasto",
                        onClick = { filtroSeleccionado = "Gasto" },
                        label = {
                            Text(
                                "Gastos (${categorias.count { it.type == "Gasto" }})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFEF4444),
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White,
                            containerColor = Color.White,
                            labelColor = Color(0xFF64748B),
                            iconColor = Color(0xFF64748B)
                        )
                    )
                }

                // Contenido principal
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF6366F1)
                        )
                    }
                } else if (categorias.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            // Ícono decorativo
                            Box(
                                modifier = Modifier
                                    .size(120.dp)
                                    .background(
                                        color = Color(0xFFF0F4FF),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Menu,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = Color(0xFF6366F1)
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                "No hay categorías aún",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                "Crea tu primera categoría para organizar",
                                fontSize = 14.sp,
                                color = Color(0xFF64748B),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "mejor tus gastos e ingresos",
                                fontSize = 14.sp,
                                color = Color(0xFF64748B),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(32.dp))

                            // Botón de acción alternativo
                            Button(
                                onClick = { navController.navigate("nuevaCategoria") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF6366F1)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth(0.7f)
                                    .height(50.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Crear Primera Categoría",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                } else {
                    // Lista de categorías con filtro aplicado
                    val categoriasFiltradas = when (filtroSeleccionado) {
                        "Ingreso" -> categorias.filter { it.type == "Ingreso" }
                        "Gasto" -> categorias.filter { it.type == "Gasto" }
                        else -> categorias
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    when (filtroSeleccionado) {
                                        "Ingreso" -> "Categorías de Ingreso (${categoriasFiltradas.size})"
                                        "Gasto" -> "Categorías de Gasto (${categoriasFiltradas.size})"
                                        else -> "Todas las categorías (${categoriasFiltradas.size})"
                                    },
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF475569)
                                )

                                // Indicador de tipo seleccionado
                                if (filtroSeleccionado != "Todas") {
                                    Card(
                                        shape = RoundedCornerShape(8.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = when (filtroSeleccionado) {
                                                "Ingreso" -> Color(0xFFECFDF5)
                                                else -> Color(0xFFFEF2F2)
                                            }
                                        )
                                    ) {
                                        Text(
                                            filtroSeleccionado,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = when (filtroSeleccionado) {
                                                "Ingreso" -> Color(0xFF10B981)
                                                else -> Color(0xFFEF4444)
                                            },
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (categoriasFiltradas.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color.White
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            Icons.Filled.List,
                                            contentDescription = null,
                                            modifier = Modifier.size(48.dp),
                                            tint = Color(0xFF94A3B8)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            "No hay categorías de $filtroSeleccionado",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFF475569)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "Crea una nueva categoría para este tipo",
                                            fontSize = 13.sp,
                                            color = Color(0xFF94A3B8),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(categoriasFiltradas) { _, category ->
                                CategoryCard(
                                    category = category,
                                    onEdit = { categoriaAEditar = category },
                                    onDelete = { showDeleteDialog = category }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo de confirmación para eliminar - MEJORADO
    showDeleteDialog?.let { category ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            icon = {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    "Eliminar Categoría",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "¿Estás seguro de que deseas eliminar la categoría '${category.name}'? Esta acción no se puede deshacer.",
                    color = Color(0xFF64748B)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (uid != null) {
                            database.child("users")
                                .child(uid)
                                .child("categorias")
                                .child(category.id)
                                .removeValue()
                                .addOnSuccessListener {
                                    Toast.makeText(context, "✓ Categoría eliminada", Toast.LENGTH_SHORT).show()
                                }
                        }
                        showDeleteDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEF4444)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Eliminar", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteDialog = null },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Text("Cancelar", color = Color(0xFF64748B))
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }

    // Diálogo de edición
    categoriaAEditar?.let { categoria ->
        EditarCategoriaDialog(
            categoria = categoria,
            onDismiss = { categoriaAEditar = null },
            onSave = { categoriaActualizada ->
                if (uid != null) {
                    database.child("users")
                        .child(uid)
                        .child("categorias")
                        .child(categoria.id)
                        .setValue(categoriaActualizada)
                        .addOnSuccessListener {
                            Toast.makeText(context, "✓ Categoría actualizada", Toast.LENGTH_SHORT).show()
                            categoriaAEditar = null
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Error al actualizar: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }
        )
    }
}

// Diálogo/Modal para editar categoría
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarCategoriaDialog(
    categoria: Category,
    onDismiss: () -> Unit,
    onSave: (Category) -> Unit
) {
    var nombre by remember { mutableStateOf(categoria.name) }
    var tipo by remember { mutableStateOf(categoria.type) }
    var iconoSeleccionado by remember { mutableStateOf(categoria.icon) }
    var expandedTipo by remember { mutableStateOf(false) }
    var expandedIcono by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val iconos = mapOf(
        "ShoppingCart" to Icons.Filled.ShoppingCart,
        "Work" to Icons.Filled.Build,
        "Home" to Icons.Filled.Home,
        "Food" to Icons.Filled.Place,
        "Transport" to Icons.Filled.Face,
        "Health" to Icons.Filled.Favorite,
        "Entertainment" to Icons.Filled.FavoriteBorder,
        "Education" to Icons.Filled.Info,
        "Salary" to Icons.Filled.Done,
        "Gift" to Icons.Filled.MailOutline
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Categoría", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 300.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Campo Nombre
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre de la categoría") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Selector de Tipo
                Box {
                    OutlinedButton(
                        onClick = { expandedTipo = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            if (tipo == "Ingreso") Icons.Filled.KeyboardArrowUp else Icons.Filled.ArrowDropDown,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tipo)
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = expandedTipo,
                        onDismissRequest = { expandedTipo = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Gasto") },
                            onClick = {
                                tipo = "Gasto"
                                expandedTipo = false
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = Color.Red)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Ingreso") },
                            onClick = {
                                tipo = "Ingreso"
                                expandedTipo = false
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.KeyboardArrowUp, contentDescription = null, tint = Color.Green)
                            }
                        )
                    }
                }

                // Selector de Icono
                Box {
                    OutlinedButton(
                        onClick = { expandedIcono = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            iconos[iconoSeleccionado] ?: Icons.Filled.Menu,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(iconoSeleccionado)
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = expandedIcono,
                        onDismissRequest = { expandedIcono = false }
                    ) {
                        iconos.forEach { (key, icon) ->
                            DropdownMenuItem(
                                text = { Text(key) },
                                onClick = {
                                    iconoSeleccionado = key
                                    expandedIcono = false
                                },
                                leadingIcon = { Icon(icon, contentDescription = null) }
                            )
                        }
                    }
                }

                // Mensaje de error
                errorMessage?.let {
                    Text(it, color = Color.Red, fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nombre.isBlank()) {
                        errorMessage = "El nombre es obligatorio"
                    } else {
                        val categoriaActualizada = categoria.copy(
                            name = nombre,
                            type = tipo,
                            icon = iconoSeleccionado,
                            color = if (tipo == "Ingreso") "#4CAF50" else "#FF5722"
                        )
                        onSave(categoriaActualizada)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Guardar Cambios")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaCategoriaScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().reference
    val context = LocalContext.current

    var nombre by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Gasto") }
    var iconoSeleccionado by remember { mutableStateOf("ShoppingCart") }
    var expandedTipo by remember { mutableStateOf(false) }
    var expandedIcono by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val iconos = mapOf(
        "ShoppingCart" to Icons.Filled.ShoppingCart,
        "Work" to Icons.Filled.Build,
        "Home" to Icons.Filled.Home,
        "Food" to Icons.Filled.Place,
        "Transport" to Icons.Filled.Face,
        "Health" to Icons.Filled.Favorite,
        "Entertainment" to Icons.Filled.FavoriteBorder,
        "Education" to Icons.Filled.Info,
        "Salary" to Icons.Filled.Done,
        "Gift" to Icons.Filled.MailOutline
    )


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva Categoría", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        "Crear Nueva Categoría",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre de la categoría") },
                        leadingIcon = { Icon(Icons.Filled.Menu, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Box {
                        OutlinedButton(
                            onClick = { expandedTipo = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                if (tipo == "Ingreso") Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowUp,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tipo)
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = expandedTipo,
                            onDismissRequest = { expandedTipo = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Gasto") },
                                onClick = { tipo = "Gasto"; expandedTipo = false },
                                leadingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Ingreso") },
                                onClick = { tipo = "Ingreso"; expandedTipo = false },
                                leadingIcon = { Icon(Icons.Filled.KeyboardArrowUp, contentDescription = null) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Box {
                        OutlinedButton(
                            onClick = { expandedIcono = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                iconos[iconoSeleccionado] ?: Icons.Filled.Menu,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Seleccionar icono")
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = expandedIcono,
                            onDismissRequest = { expandedIcono = false }
                        ) {
                            iconos.forEach { (key, icon) ->
                                DropdownMenuItem(
                                    text = { Text(key) },
                                    onClick = { iconoSeleccionado = key; expandedIcono = false },
                                    leadingIcon = { Icon(icon, contentDescription = null) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (nombre.isBlank()) {
                                errorMessage = "Por favor ingresa un nombre para la categoría"
                            } else if (uid != null) {
                                val categoryId = database.child("users").child(uid).child("categorias").push().key!!
                                val categoria = Category(
                                    id = categoryId,
                                    name = nombre,
                                    type = tipo,
                                    icon = iconoSeleccionado,
                                    color = if (tipo == "Ingreso") "#4CAF50" else "#FF5722"
                                )

                                database.child("users").child(uid).child("categorias").child(categoryId)
                                    .setValue(categoria)
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "Categoría creada exitosamente", Toast.LENGTH_SHORT).show()
                                        navController.popBackStack()
                                    }
                                    .addOnFailureListener {
                                        errorMessage = "Error al crear la categoría: ${it.message}"
                                    }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = nombre.isNotBlank()
                    ) {
                        Text("Crear Categoría", fontSize = 16.sp)
                    }

                    errorMessage?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, color = Color.Red, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CuentasScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().reference
    val context = LocalContext.current

    var cuentas by remember { mutableStateOf(listOf<Account>()) }
    var showDeleteDialog by remember { mutableStateOf<Account?>(null) }

    LaunchedEffect(uid) {
        if (uid != null) {
            database.child("users").child(uid).child("cuentas")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val lista = mutableListOf<Account>()
                        for (child in snapshot.children) {
                            val account = child.getValue(Account::class.java)
                            account?.let { lista.add(it.copy(id = child.key ?: "")) }
                        }
                        cuentas = lista
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Log.e("Firebase", "Error al leer cuentas", error.toException())
                    }
                })
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Administrar Cuentas", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("nuevaCuenta") },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Nueva Cuenta")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .padding(padding)
        ) {
            if (cuentas.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.AccountBox,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No hay cuentas registradas", fontSize = 18.sp, color = Color.Gray)
                        Text("Presiona + para crear una", fontSize = 14.sp, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(cuentas) { _, account ->
                        AccountCard(
                            account = account,
                            onEdit = { /* TODO: Implementar edición */ },
                            onDelete = { showDeleteDialog = account }
                        )
                    }
                }
            }
        }
    }

    showDeleteDialog?.let { account ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Eliminar Cuenta") },
            text = { Text("¿Estás seguro de que deseas eliminar la cuenta '${account.name}'?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (uid != null) {
                            database.child("users").child(uid).child("cuentas").child(account.id)
                                .removeValue()
                                .addOnSuccessListener {
                                    Toast.makeText(context, "Cuenta eliminada", Toast.LENGTH_SHORT).show()
                                }
                        }
                        showDeleteDialog = null
                    }
                ) {
                    Text("Eliminar", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaCuentaScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().reference
    val context = LocalContext.current

    var nombre by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Banco") }
    var banco by remember { mutableStateOf("") }
    var saldoInicial by remember { mutableStateOf("") }
    var expandedTipo by remember { mutableStateOf(false) }
    var expandedBanco by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val tiposCuenta = listOf("Banco", "Efectivo", "Ahorros", "Tarjeta de Crédito")
    val bancos = listOf("BCP", "Interbank", "BBVA", "Scotiabank", "Banco de la Nación", "BanBif", "Otro")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva Cuenta", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        "Crear Nueva Cuenta",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre de la cuenta") },
                        leadingIcon = { Icon(Icons.Filled.AccountCircle, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Box {
                        OutlinedButton(
                            onClick = { expandedTipo = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                when (tipo) {
                                    "Banco" -> Icons.Filled.Email
                                    "Efectivo" -> Icons.Filled.Done
                                    "Ahorros" -> Icons.Filled.ThumbUp
                                    else -> Icons.Filled.Email
                                },
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tipo)
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = expandedTipo,
                            onDismissRequest = { expandedTipo = false }
                        ) {
                            tiposCuenta.forEach { tipoItem ->
                                DropdownMenuItem(
                                    text = { Text(tipoItem) },
                                    onClick = {
                                        tipo = tipoItem
                                        expandedTipo = false
                                        if (tipoItem == "Efectivo") banco = ""
                                    },
                                    leadingIcon = {
                                        Icon(
                                            when (tipoItem) {
                                                "Banco" -> Icons.Filled.Email
                                                "Efectivo" -> Icons.Filled.Done
                                                "Ahorros" -> Icons.Filled.ThumbUp
                                                else -> Icons.Filled.Email
                                            },
                                            contentDescription = null
                                        )
                                    }
                                )
                            }
                        }
                    }

                    if (tipo != "Efectivo") {
                        Spacer(modifier = Modifier.height(16.dp))

                        Box {
                            OutlinedButton(
                                onClick = { expandedBanco = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.KeyboardArrowUp, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (banco.isEmpty()) "Seleccionar banco" else banco)
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                            }
                            DropdownMenu(
                                expanded = expandedBanco,
                                onDismissRequest = { expandedBanco = false }
                            ) {
                                bancos.forEach { bancoItem ->
                                    DropdownMenuItem(
                                        text = { Text(bancoItem) },
                                        onClick = {
                                            banco = bancoItem
                                            expandedBanco = false
                                        },
                                        leadingIcon = { Icon(Icons.Filled.KeyboardArrowUp, contentDescription = null) }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = saldoInicial,
                        onValueChange = { saldoInicial = it },
                        label = { Text("Saldo inicial (S/.)") },
                        leadingIcon = { Icon(Icons.Filled.Done, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            when {
                                nombre.isBlank() -> errorMessage = "Por favor ingresa un nombre para la cuenta"
                                tipo != "Efectivo" && banco.isBlank() -> errorMessage = "Por favor selecciona un banco"
                                saldoInicial.isBlank() -> errorMessage = "Por favor ingresa el saldo inicial"
                                uid != null -> {
                                    val accountId = database.child("users").child(uid).child("cuentas").push().key!!
                                    val cuenta = Account(
                                        id = accountId,
                                        name = nombre,
                                        type = tipo,
                                        bank = if (tipo == "Efectivo") "" else banco,
                                        balance = saldoInicial.toDoubleOrNull() ?: 0.0
                                    )


                                    database.child("users").child(uid).child("cuentas").child(accountId)
                                        .setValue(cuenta)
                                        .addOnSuccessListener {
                                            Toast.makeText(context, "Cuenta creada exitosamente", Toast.LENGTH_SHORT).show()
                                            navController.popBackStack()
                                        }
                                        .addOnFailureListener {
                                            errorMessage = "Error al crear la cuenta: ${it.message}"
                                        }
                                }
                                else -> errorMessage = "Error de autenticación"
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = nombre.isNotBlank() && saldoInicial.isNotBlank() && (tipo == "Efectivo" || banco.isNotBlank())
                    ) {
                        Text("Crear Cuenta", fontSize = 16.sp)
                    }

                    errorMessage?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, color = Color.Red, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(navController: NavController) {
    var monto by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("Selecciona fecha") }
    var tipo by remember { mutableStateOf("Gasto") }
    var categoriaSeleccionada by remember { mutableStateOf<Category?>(null) }
    var cuentaSeleccionada by remember { mutableStateOf<Account?>(null) }
    var expandedTipo by remember { mutableStateOf(false) }
    var expandedCategoria by remember { mutableStateOf(false) }
    var expandedCuenta by remember { mutableStateOf(false) }
    var showSuccessAnimation by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().reference

    var categorias by remember { mutableStateOf(listOf<Category>()) }
    var cuentas by remember { mutableStateOf(listOf<Account>()) }

    LaunchedEffect(uid) {
        if (uid != null) {
            database.child("users").child(uid).child("categorias")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val lista = mutableListOf<Category>()
                        for (child in snapshot.children) {
                            val category = child.getValue(Category::class.java)
                            category?.let { lista.add(it.copy(id = child.key ?: "")) }
                        }
                        categorias = lista
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })

            database.child("users").child(uid).child("cuentas")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val lista = mutableListOf<Account>()
                        for (child in snapshot.children) {
                            val account = child.getValue(Account::class.java)
                            account?.let { lista.add(it.copy(id = child.key ?: "")) }
                        }
                        cuentas = lista
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })
        }
    }

    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day -> fecha = "$day/${month + 1}/$year" },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuevo Movimiento", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(32.dp)) {
                    Box {
                        OutlinedButton(
                            onClick = { expandedTipo = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                if (tipo == "Ingreso") Icons.Filled.KeyboardArrowUp else Icons.Filled.ArrowDropDown,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(tipo)
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = expandedTipo,
                            onDismissRequest = { expandedTipo = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Gasto") },
                                onClick = {
                                    tipo = "Gasto"
                                    expandedTipo = false
                                    categoriaSeleccionada = null
                                },
                                leadingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Ingreso") },
                                onClick = {
                                    tipo = "Ingreso"
                                    expandedTipo = false
                                    categoriaSeleccionada = null
                                },
                                leadingIcon = { Icon(Icons.Filled.KeyboardArrowUp, contentDescription = null) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = monto,
                        onValueChange = { monto = it },
                        label = { Text("Monto (S/.)") },
                        leadingIcon = { Icon(Icons.Filled.Check, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = { Text("Descripción") },
                        leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    val categoriasFiltradas = categorias.filter { it.type == tipo }
                    if (categoriasFiltradas.isNotEmpty()) {
                        Box {
                            OutlinedButton(
                                onClick = { expandedCategoria = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Menu,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(categoriaSeleccionada?.name ?: "Seleccionar categoría")
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                            }
                            DropdownMenu(
                                expanded = expandedCategoria,
                                onDismissRequest = { expandedCategoria = false }
                            ) {
                                categoriasFiltradas.forEach { categoria ->
                                    DropdownMenuItem(
                                        text = { Text(categoria.name) },
                                        onClick = {
                                            categoriaSeleccionada = categoria
                                            expandedCategoria = false
                                        },
                                        leadingIcon = {
                                            Icon(
                                                when (categoria.icon) {
                                                    "Work" -> Icons.Filled.Build
                                                    "Home" -> Icons.Filled.Home
                                                    "Food" -> Icons.Filled.Place
                                                    "Transport" -> Icons.Filled.Face
                                                    "Health" -> Icons.Filled.Favorite
                                                    else -> Icons.Filled.Menu
                                                },

                                                contentDescription = null
                                            )
                                        }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    };if (cuentas.isNotEmpty()) {
                    Box {
                        OutlinedButton(
                            onClick = { expandedCuenta = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(cuentaSeleccionada?.name ?: "Seleccionar cuenta")
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = expandedCuenta,
                            onDismissRequest = { expandedCuenta = false }
                        ) {
                            cuentas.forEach { cuenta ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(cuenta.name)
                                            Text(
                                                "S/. ${String.format("%.2f", cuenta.balance)}",
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    },
                                    onClick = {
                                        cuentaSeleccionada = cuenta
                                        expandedCuenta = false
                                    },
                                    leadingIcon = {
                                        Icon(
                                            when (cuenta.type) {
                                                "Banco" -> Icons.Filled.DateRange
                                                "Efectivo" -> Icons.Filled.Check
                                                "Ahorros" -> Icons.Filled.Check
                                                else -> Icons.Filled.Done
                                            },
                                            contentDescription = null
                                        )
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }

                    OutlinedButton(
                        onClick = { datePickerDialog.show() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.DateRange, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(fecha)
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = {
                            if (monto.isNotBlank() && descripcion.isNotBlank() && fecha != "Selecciona fecha" &&
                                categoriaSeleccionada != null && cuentaSeleccionada != null && uid != null) {

                                val movId = database.child("users").child(uid).child("movimientos").push().key!!
                                val movimiento = Expense(
                                    id = movId,
                                    amount = monto,
                                    description = descripcion,
                                    categoryId = categoriaSeleccionada!!.id,
                                    accountId = cuentaSeleccionada!!.id,
                                    date = fecha,
                                    type = tipo
                                )

                                database.child("users").child(uid).child("movimientos").child(movId)
                                    .setValue(movimiento)
                                    .addOnSuccessListener {
                                        val montoDouble = monto.toDoubleOrNull() ?: 0.0
                                        val nuevoSaldo = if (tipo == "Gasto") {
                                            cuentaSeleccionada!!.balance - montoDouble  // ✅ CAMBIO
                                        } else {
                                            cuentaSeleccionada!!.balance + montoDouble  // ✅ CAMBIO
                                        }

                                        database.child("users").child(uid).child("cuentas")
                                            .child(cuentaSeleccionada!!.id).child("balance")
                                            .setValue(nuevoSaldo)  // ✅ CAMBIO: Guardar como Double directamente

                                        Toast.makeText(context, "Movimiento guardado", Toast.LENGTH_SHORT).show()
                                        showSuccessAnimation = true
                                    }
                                    .addOnFailureListener {
                                        Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                                    }
                            } else {
                                Toast.makeText(context, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = monto.isNotBlank() && descripcion.isNotBlank() &&
                                categoriaSeleccionada != null && cuentaSeleccionada != null
                    ) {
                        Text("Guardar Movimiento", fontSize = 16.sp)
                    }
                }
            }
        }
    }

    LaunchedEffect(showSuccessAnimation) {
        if (showSuccessAnimation) {
            delay(1500)
            navController.popBackStack()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().reference
    val context = LocalContext.current

    var movimientos by remember { mutableStateOf(listOf<Expense>()) }
    var categorias by remember { mutableStateOf(mapOf<String, Category>()) }
    var cuentas by remember { mutableStateOf(mapOf<String, Account>()) }
    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(uid) {
        if (uid != null) {
            database.child("users").child(uid).child("categorias")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val mapa = mutableMapOf<String, Category>()
                        for (child in snapshot.children) {
                            val category = child.getValue(Category::class.java)
                            category?.let { mapa[child.key ?: ""] = it.copy(id = child.key ?: "") }
                        }
                        categorias = mapa
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })

            database.child("users").child(uid).child("cuentas")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val mapa = mutableMapOf<String, Account>()
                        for (child in snapshot.children) {
                            val account = child.getValue(Account::class.java)
                            account?.let { mapa[child.key ?: ""] = it.copy(id = child.key ?: "") }
                        }
                        cuentas = mapa
                    }

                    override fun onCancelled(error: DatabaseError) {}
                })

            database.child("users").child(uid).child("movimientos")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val lista = mutableListOf<Expense>()
                        for (child in snapshot.children) {
                            val expense = child.getValue(Expense::class.java)
                            expense?.let { lista.add(it.copy(id = child.key ?: "")) }
                        }
                        movimientos = lista.sortedByDescending { it.date }
                        isLoading = false
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Log.e("Firebase", "Error al leer movimientos", error.toException())
                        isLoading = false
                    }
                })
        }
    }

    val totalIngresos = movimientos.filter { it.type == "Ingreso" }
        .sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
    val totalGastos = movimientos.filter { it.type == "Gasto" }
        .sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
    val balance = totalIngresos - totalGastos

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mis Movimientos",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF3B82F6) // Azul vibrante
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFEFF6FF), // Azul muy claro
                            Color(0xFFDBEAFE)  // Azul cielo suave
                        )
                    )
                )
                .padding(padding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // 🎨 Tarjeta de resumen MEJORADA
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF3B82F6), // Azul brillante
                                        Color(0xFF2563EB), // Azul royal
                                        Color(0xFF1E40AF)  // Azul profundo
                                    ),
                                    start = Offset(0f, 0f),
                                    end = Offset(1000f, 1000f)
                                )
                            )
                            .padding(24.dp)
                    ) {
                        // Header con ícono
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Balance Total",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "S/. ${String.format("%.2f", balance)}",
                                    color = Color.White,
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(
                                        color = Color.White.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.AccountCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Estadísticas de ingresos y gastos
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Ingresos
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White.copy(alpha = 0.15f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.KeyboardArrowUp,
                                            contentDescription = null,
                                            tint = Color(0xFF4ADE80),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            "Ingresos",
                                            color = Color.White.copy(alpha = 0.9f),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "S/. ${String.format("%.2f", totalIngresos)}",
                                        color = Color(0xFF4ADE80),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Gastos
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White.copy(alpha = 0.15f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.ArrowDropDown,
                                            contentDescription = null,
                                            tint = Color(0xFFFB7185),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            "Gastos",
                                            color = Color.White.copy(alpha = 0.9f),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        "S/. ${String.format("%.2f", totalGastos)}",
                                        color = Color(0xFFFB7185),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Info adicional
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = Color.White.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.DateRange,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "${movimientos.size} movimientos registrados",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Contenido principal
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF3B82F6)
                        )
                    }
                } else if (movimientos.isEmpty()) {
                    // Estado vacío mejorado
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(120.dp)
                                    .background(
                                        color = Color(0xFFDBEAFE),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.DateRange,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = Color(0xFF3B82F6)
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Text(
                                "No hay movimientos",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                "Registra tu primer ingreso o gasto",
                                fontSize = 14.sp,
                                color = Color(0xFF64748B),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "para comenzar a ver tu historial",
                                fontSize = 14.sp,
                                color = Color(0xFF64748B),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    // Lista de movimientos
                    Column(modifier = Modifier.fillMaxSize()) {
                        Text(
                            "Historial (${movimientos.size})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF475569),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                        )

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            itemsIndexed(movimientos) { _, expense ->
                                ExpenseCard(
                                    expense = expense,
                                    category = categorias[expense.categoryId],
                                    account = cuentas[expense.accountId],
                                    onDelete = { expenseToDelete = expense }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 🎨 Diálogo de confirmación MEJORADO
    expenseToDelete?.let { expense ->
        AlertDialog(
            onDismissRequest = { expenseToDelete = null },
            icon = {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    "Eliminar Movimiento",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        "¿Estás seguro de eliminar este movimiento?",
                        color = Color(0xFF1E293B),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF8FAFC)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Monto:", fontSize = 13.sp, color = Color(0xFF64748B))
                                Text(
                                    "S/. ${expense.amount}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (expense.type == "Ingreso") Color(0xFF10B981) else Color(0xFFEF4444)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Tipo:", fontSize = 13.sp, color = Color(0xFF64748B))
                                Text(expense.type, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "⚠️ El saldo de tu cuenta se ajustará automáticamente.",
                        color = Color(0xFFF59E0B),
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (uid != null) {
                            val cuenta = cuentas[expense.accountId]
                            if (cuenta != null) {
                                val montoDouble = expense.amount.toDoubleOrNull() ?: 0.0
                                val nuevoSaldo = if (expense.type == "Gasto") {
                                    cuenta.balance + montoDouble
                                } else {
                                    cuenta.balance - montoDouble
                                }

                                database.child("users").child(uid).child("cuentas")
                                    .child(cuenta.id).child("balance")
                                    .setValue(nuevoSaldo)
                            }

                            database.child("users").child(uid).child("movimientos")
                                .child(expense.id).removeValue()
                                .addOnSuccessListener {
                                    Toast.makeText(context, "✓ Movimiento eliminado", Toast.LENGTH_SHORT).show()
                                }
                        }
                        expenseToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEF4444)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Eliminar", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { expenseToDelete = null },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Text("Cancelar", color = Color(0xFF64748B))
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }
}

@Composable
fun ExpenseCard(
    expense: Expense,
    category: Category?,
    account: Account?,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 🔹 Definir estilos según tipo
    val (backgroundBrush, amountColor, icon) = when (expense.type) {
        "Ingreso" -> Triple(
            Brush.linearGradient(listOf(Color(0xFF56ab2f), Color(0xFFa8e063))), // verde
            Color(0xFF2E7D32),
            Icons.Filled.ArrowDropDown
        )
        else -> Triple(
            AppColors.ExpenseGradient,
            Color(0xFFD32F2F),
            Icons.Filled.ShoppingCart
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 🔹 Ícono circular
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(backgroundBrush, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 🔹 Info principal
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "S/. ${expense.amount}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = amountColor
                )
                Text(
                    text = expense.description,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
                Text(
                    text = "${expense.date} • ${expense.type}",
                    color = Color(0xFF666666),
                    fontSize = 12.sp
                )

                // 🔹 Mostrar categoría y cuenta si existen
                if (category != null) {
                    Text(
                        text = "Categoría: ${category.name}",
                        color = Color(0xFF444444),
                        fontSize = 12.sp
                    )
                }
                if (account != null) {
                    Text(
                        text = "Cuenta: ${account.name}",
                        color = Color(0xFF444444),
                        fontSize = 12.sp
                    )
                }
            }

            // 🔹 Botón eliminar
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = Color(0xFFE57373))
            }
        }
    }
}
// ==================== PANTALLA MENÚ REPORTES ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportesScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Reportes",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF667eea)
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF8F9FF), // Blanco lavanda
                            Color(0xFFE8EEFF)  // Azul muy claro
                        )
                    )
                )
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header con ícono y texto
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF667eea),
                                        Color(0xFF764ba2)
                                    )
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.MailOutline,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Column {
                        Text(
                            "Reportes Financieros",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            style = TextStyle(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF667eea),
                                        Color(0xFF764ba2)
                                    )
                                )
                            )
                        )
                        Text(
                            "Analiza tus finanzas",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                // Tarjeta decorativa con estadísticas rápidas
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 4.dp
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFFE879F9),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "3 Tipos",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                "de reportes",
                                fontSize = 10.sp,
                                color = Color(0xFF64748B)
                            )
                        }

                        Divider(
                            modifier = Modifier
                                .width(1.dp)
                                .height(50.dp),
                            color = Color(0xFFE2E8F0)
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.KeyboardArrowUp,
                                contentDescription = null,
                                tint = Color(0xFF3B82F6),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Análisis",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                "detallado",
                                fontSize = 10.sp,
                                color = Color(0xFF64748B)
                            )
                        }

                        Divider(
                            modifier = Modifier
                                .width(1.dp)
                                .height(50.dp),
                            color = Color(0xFFE2E8F0)
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.ThumbUp,
                                contentDescription = null,
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Visual",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                "e intuitivo",
                                fontSize = 10.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Selecciona un reporte",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF475569),
                    modifier = Modifier.padding(start = 4.dp)
                )

                // Botón 1 - Gastos por Categoría
                AnimatedButton(
                    "Gastos e ingresos por Categoría",
                    Icons.Filled.CheckCircle,
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFE879F9), // Rosa orquídea
                            Color(0xFFA855F7), // Púrpura brillante
                            Color(0xFF7C3AED)  // Violeta profundo
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(1000f, 1000f)
                    ),
                    { navController.navigate("reporteCategoria") },
                    Modifier.fillMaxWidth()
                )

                // Botón 2 - Movimientos por Mes
                AnimatedButton(
                    "Movimientos por Mes",
                    Icons.Filled.DateRange,
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF60A5FA), // Azul cielo
                            Color(0xFF3B82F6), // Azul royal
                            Color(0xFF2563EB)  // Azul profundo
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(1000f, 1000f)
                    ),
                    { navController.navigate("reporteMes") },
                    Modifier.fillMaxWidth()
                )

                // Botón 3 - Reporte Total Mensual
                AnimatedButton(
                    "Reporte Total Mensual",
                    Icons.Filled.Create,
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFF59E0B), // Ámbar
                            Color(0xFFEF4444), // Rojo coral
                            Color(0xFFEC4899)  // Rosa fucsia
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(1000f, 1000f)
                    ),
                    { navController.navigate("reporteTotal") },
                    Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.weight(1f))

                // Footer decorativo
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Toca cualquier opción para ver tu reporte",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.Normal
                    )
                }
            }
        }
    }
}

// ==================== REPORTE POR CATEGORÍA ====================
// ==================== REPORTE POR CATEGORÍA MEJORADO ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReporteCategoriaScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().reference

    var movimientos by remember { mutableStateOf(listOf<Expense>()) }
    var categorias by remember { mutableStateOf(mapOf<String, Category>()) }
    var tipoSeleccionado by remember { mutableStateOf("Gasto") }

    LaunchedEffect(uid) {
        if (uid != null) {
            database.child("users").child(uid).child("categorias")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val mapa = mutableMapOf<String, Category>()
                        for (child in snapshot.children) {
                            val category = child.getValue(Category::class.java)
                            category?.let { mapa[child.key ?: ""] = it.copy(id = child.key ?: "") }
                        }
                        categorias = mapa
                    }
                    override fun onCancelled(error: DatabaseError) {}
                })

            database.child("users").child(uid).child("movimientos")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val lista = mutableListOf<Expense>()
                        for (child in snapshot.children) {
                            val expense = child.getValue(Expense::class.java)
                            expense?.let { lista.add(it.copy(id = child.key ?: "")) }
                        }
                        movimientos = lista
                    }
                    override fun onCancelled(error: DatabaseError) {}
                })
        }
    }

    val movimientosPorCategoria = movimientos
        .filter { it.type == tipoSeleccionado }
        .groupBy { it.categoryId }
        .mapValues { entry -> entry.value.sumOf { it.amount.toDoubleOrNull() ?: 0.0 } }
        .toList()
        .sortedByDescending { it.second }

    val totalMovimientos = movimientosPorCategoria.sumOf { it.second }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reporte por Categoría", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF667eea)
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF8F9FA), Color(0xFFE3F2FD))
                    )
                )
                .padding(padding)
        ) {
            // Selector de tipo (Gasto/Ingreso)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Botón Gastos
                    Button(
                        onClick = { tipoSeleccionado = "Gasto" },
                        modifier = Modifier.weight(1f).padding(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (tipoSeleccionado == "Gasto")
                                Color(0xFFFF5722) else Color(0xFFE0E0E0)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Filled.ArrowDropDown,
                            contentDescription = null,
                            tint = if (tipoSeleccionado == "Gasto") Color.White else Color.Gray
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Gastos",
                            color = if (tipoSeleccionado == "Gasto") Color.White else Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Botón Ingresos
                    Button(
                        onClick = { tipoSeleccionado = "Ingreso" },
                        modifier = Modifier.weight(1f).padding(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (tipoSeleccionado == "Ingreso")
                                Color(0xFF4CAF50) else Color(0xFFE0E0E0)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Filled.KeyboardArrowUp,
                            contentDescription = null,
                            tint = if (tipoSeleccionado == "Ingreso") Color.White else Color.Gray
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Ingresos",
                            color = if (tipoSeleccionado == "Ingreso") Color.White else Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Card de Total
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            if (tipoSeleccionado == "Gasto")
                                AppColors.ExpenseGradient
                            else
                                AppColors.IncomeGradient
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (tipoSeleccionado == "Gasto")
                                    Icons.Filled.ArrowDropDown
                                else
                                    Icons.Filled.KeyboardArrowUp,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Total ${if (tipoSeleccionado == "Gasto") "Gastado" else "Ingresado"}",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "S/. ${String.format("%.2f", totalMovimientos)}",
                            color = Color.White,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "${movimientosPorCategoria.size} categorías",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (movimientosPorCategoria.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            Icons.Filled.Menu,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = Color.Gray.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "No hay ${if (tipoSeleccionado == "Gasto") "gastos" else "ingresos"}",
                            fontSize = 20.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "registrados por categoría",
                            fontSize = 16.sp,
                            color = Color.Gray.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(movimientosPorCategoria) { index, (categoryId, monto) ->
                        val categoria = categorias[categoryId]
                        val porcentaje = if (totalMovimientos > 0) (monto / totalMovimientos) * 100 else 0.0

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Número de posición
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(
                                                if (tipoSeleccionado == "Gasto")
                                                    Color(0xFFFFEBEE)
                                                else
                                                    Color(0xFFE8F5E9),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "${index + 1}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = if (tipoSeleccionado == "Gasto")
                                                Color(0xFFFF5722)
                                            else
                                                Color(0xFF4CAF50)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    // Ícono de categoría
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .background(
                                                if (tipoSeleccionado == "Gasto")
                                                    AppColors.ExpenseGradient
                                                else
                                                    AppColors.IncomeGradient,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (categoria?.icon) {
                                                "Work" -> Icons.Filled.Build
                                                "Home" -> Icons.Filled.Home
                                                "Food" -> Icons.Filled.Place
                                                "Transport" -> Icons.Filled.Face
                                                "Health" -> Icons.Filled.Favorite
                                                else -> Icons.Filled.Menu
                                            },
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = categoria?.name ?: "Sin categoría",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp,
                                            color = Color(0xFF2E3A59)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        if (tipoSeleccionado == "Gasto")
                                                            Color(0xFFFFEBEE)
                                                        else
                                                            Color(0xFFE8F5E9),
                                                        RoundedCornerShape(6.dp)
                                                    )
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "${String.format("%.1f", porcentaje)}%",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (tipoSeleccionado == "Gasto")
                                                        Color(0xFFFF5722)
                                                    else
                                                        Color(0xFF4CAF50)
                                                )
                                            }
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "S/.",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                        Text(
                                            text = String.format("%.2f", monto),
                                            color = if (tipoSeleccionado == "Gasto")
                                                Color(0xFFFF5722)
                                            else
                                                Color(0xFF4CAF50),
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Barra de progreso
                                Spacer(modifier = Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .background(Color(0xFFF5F5F5), RoundedCornerShape(4.dp))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fraction = (porcentaje / 100).toFloat())
                                            .height(8.dp)
                                            .background(
                                                if (tipoSeleccionado == "Gasto")
                                                    AppColors.ExpenseGradient
                                                else
                                                    AppColors.IncomeGradient,
                                                RoundedCornerShape(4.dp)
                                            )
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

// ==================== REPORTE POR MES ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReporteMesScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().reference

    var movimientos by remember { mutableStateOf(listOf<Expense>()) }
    var mesSeleccionado by remember { mutableStateOf("") }
    var expandedMes by remember { mutableStateOf(false) }

    LaunchedEffect(uid) {
        if (uid != null) {
            database.child("users").child(uid).child("movimientos")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val lista = mutableListOf<Expense>()
                        for (child in snapshot.children) {
                            val expense = child.getValue(Expense::class.java)
                            expense?.let { lista.add(it.copy(id = child.key ?: "")) }
                        }
                        movimientos = lista
                    }
                    override fun onCancelled(error: DatabaseError) {}
                })
        }
    }

    // Obtener mes actual
    val calendar = Calendar.getInstance()
    val mesActual = "${calendar.get(Calendar.MONTH) + 1}/${calendar.get(Calendar.YEAR)}"

    val mesesDisponibles = movimientos
        .mapNotNull { expense ->
            try {
                val partes = expense.date.split("/")
                if (partes.size == 3) {
                    val mes = partes[1].toIntOrNull()
                    val anio = partes[2].toIntOrNull()
                    if (mes != null && anio != null) "$mes/$anio" else null
                } else null
            } catch (e: Exception) {
                null
            }
        }
        .distinct()
        .sortedByDescending { it }

    // Seleccionar mes actual por defecto
    LaunchedEffect(mesesDisponibles) {
        if (mesSeleccionado.isEmpty() && mesesDisponibles.isNotEmpty()) {
            mesSeleccionado = if (mesesDisponibles.contains(mesActual)) {
                mesActual
            } else {
                mesesDisponibles.first()
            }
        }
    }

    val meses = listOf(
        "1" to "Enero", "2" to "Febrero", "3" to "Marzo", "4" to "Abril",
        "5" to "Mayo", "6" to "Junio", "7" to "Julio", "8" to "Agosto",
        "9" to "Septiembre", "10" to "Octubre", "11" to "Noviembre", "12" to "Diciembre"
    )

    fun obtenerNombreMes(mesAnio: String): String {
        val partes = mesAnio.split("/")
        if (partes.size == 2) {
            val mes = partes[0]
            val anio = partes[1]
            val nombreMes = meses.find { it.first == mes }?.second ?: "Mes $mes"
            return "$nombreMes $anio"
        }
        return mesAnio
    }

    val movimientosMes = if (mesSeleccionado.isNotEmpty()) {
        movimientos.filter { expense ->
            try {
                val partes = expense.date.split("/")
                if (partes.size == 3) {
                    val mes = partes[1]
                    val anio = partes[2]
                    "$mes/$anio" == mesSeleccionado
                } else false
            } catch (e: Exception) {
                false
            }
        }.sortedByDescending { it.date }
    } else emptyList()

    val totalIngresos = movimientosMes.filter { it.type == "Ingreso" }
        .sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
    val totalGastos = movimientosMes.filter { it.type == "Gasto" }
        .sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
    val balance = totalIngresos - totalGastos

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Movimientos por Mes", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF667eea)
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF8F9FA), Color(0xFFE3F2FD))
                    )
                )
                .padding(padding)
        ) {
            // Selector de mes mejorado
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(Color.White)
                        .padding(16.dp)
                ) {
                    OutlinedButton(
                        onClick = { expandedMes = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFFF5F5F5)
                        )
                    ) {
                        Icon(
                            Icons.Filled.DateRange,
                            contentDescription = null,
                            tint = Color(0xFF667eea)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Mes seleccionado",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            Text(
                                if (mesSeleccionado.isEmpty()) "Seleccionar mes"
                                else obtenerNombreMes(mesSeleccionado),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E3A59)
                            )
                        }
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = expandedMes,
                        onDismissRequest = { expandedMes = false }
                    ) {
                        mesesDisponibles.forEach { mes ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (mes == mesActual) {
                                            Icon(
                                                Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = Color(0xFFFFB300),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }
                                        Text(
                                            obtenerNombreMes(mes) +
                                                    if (mes == mesActual) " (Actual)" else ""
                                        )
                                    }
                                },
                                onClick = {
                                    mesSeleccionado = mes
                                    expandedMes = false
                                }
                            )
                        }
                    }
                }
            }

            // Card de resumen mejorado
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(AppColors.PrimaryGradient)
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            "Balance del Mes",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "S/. ${String.format("%.2f", balance)}",
                            color = Color.White,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Ingresos
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White.copy(alpha = 0.2f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Filled.KeyboardArrowUp,
                                        contentDescription = null,
                                        tint = Color(0xFF81C784),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Ingresos",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        "S/. ${String.format("%.2f", totalIngresos)}",
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Gastos
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White.copy(alpha = 0.2f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Filled.ArrowDropDown,
                                        contentDescription = null,
                                        tint = Color(0xFFE57373),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Gastos",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        "S/. ${String.format("%.2f", totalGastos)}",
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (movimientosMes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            Icons.Filled.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = Color.Gray.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "No hay movimientos",
                            fontSize = 20.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "en este mes",
                            fontSize = 16.sp,
                            color = Color.Gray.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${movimientosMes.size} movimientos",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E3A59)
                        )
                        Box(
                            modifier = Modifier
                                .background(
                                    Color(0xFF667eea).copy(alpha = 0.1f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                obtenerNombreMes(mesSeleccionado),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF667eea)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(movimientosMes) { _, expense ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(14.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .background(
                                            if (expense.type == "Gasto")
                                                AppColors.ExpenseGradient
                                            else
                                                AppColors.IncomeGradient,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (expense.type == "Gasto")
                                            Icons.Filled.ArrowDropDown
                                        else
                                            Icons.Filled.KeyboardArrowUp,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        expense.description,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color(0xFF2E3A59)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.DateRange,
                                            contentDescription = null,
                                            tint = Color.Gray,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            expense.date,
                                            color = Color.Gray,
                                            fontSize = 13.sp
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "${if (expense.type == "Gasto") "-" else "+"}S/.",
                                        fontSize = 12.sp,
                                        color = if (expense.type == "Gasto")
                                            Color(0xFFFF5722)
                                        else
                                            Color(0xFF4CAF50)
                                    )
                                    Text(
                                        expense.amount,
                                        color = if (expense.type == "Gasto")
                                            Color(0xFFFF5722)
                                        else
                                            Color(0xFF4CAF50),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}


// ==================== REPORTE TOTAL MENSUAL MEJORADO ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReporteTotalScreen(navController: NavController) {
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().reference

    var movimientos by remember { mutableStateOf(listOf<Expense>()) }

    LaunchedEffect(uid) {
        if (uid != null) {
            database.child("users").child(uid).child("movimientos")
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val lista = mutableListOf<Expense>()
                        for (child in snapshot.children) {
                            val expense = child.getValue(Expense::class.java)
                            expense?.let { lista.add(it.copy(id = child.key ?: "")) }
                        }
                        movimientos = lista
                    }
                    override fun onCancelled(error: DatabaseError) {}
                })
        }
    }

    // Obtener mes actual
    val calendar = Calendar.getInstance()
    val mesActual = "${calendar.get(Calendar.MONTH) + 1}/${calendar.get(Calendar.YEAR)}"

    val resumenPorMes = movimientos
        .groupBy { expense ->
            try {
                val partes = expense.date.split("/")
                if (partes.size == 3) "${partes[1]}/${partes[2]}" else "Fecha inválida"
            } catch (e: Exception) {
                "Fecha inválida"
            }
        }
        .mapValues { (_, movs) ->
            val ingresos = movs.filter { it.type == "Ingreso" }.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
            val gastos = movs.filter { it.type == "Gasto" }.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
            Triple(ingresos, gastos, movs.size)
        }
        .toList()
        .sortedByDescending { it.first }

    val meses = listOf(
        "1" to "Enero", "2" to "Febrero", "3" to "Marzo", "4" to "Abril",
        "5" to "Mayo", "6" to "Junio", "7" to "Julio", "8" to "Agosto",
        "9" to "Septiembre", "10" to "Octubre", "11" to "Noviembre", "12" to "Diciembre"
    )

    fun obtenerNombreMes(mesAnio: String): String {
        val partes = mesAnio.split("/")
        if (partes.size == 2) {
            val mes = partes[0]
            val anio = partes[1]
            val nombreMes = meses.find { it.first == mes }?.second ?: "Mes $mes"
            return "$nombreMes $anio"
        }
        return mesAnio
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reporte Total Mensual", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF667eea)
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFF8F9FA), Color(0xFFFFE9EC))
                    )
                )
                .padding(padding)
        ) {
            if (resumenPorMes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = Color.Gray.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "No hay movimientos",
                            fontSize = 20.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "registrados",
                            fontSize = 16.sp,
                            color = Color.Gray.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                // Header con estadísticas generales
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFFF6B6B), Color(0xFFFFE66D))
                                )
                            )
                            .padding(24.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    "Resumen General",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        "Meses con datos",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        "${resumenPorMes.size}",
                                        color = Color.White,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "Total movimientos",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        "${resumenPorMes.sumOf { it.second.third }}",
                                        color = Color.White,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(resumenPorMes) { _, (mesAnio, datos) ->
                        val (ingresos, gastos, cantidad) = datos
                        val balance = ingresos - gastos
                        val esActual = mesAnio == mesActual

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = if (esActual) 8.dp else 4.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        )
                        {
                            Column(
                                modifier = Modifier.padding(20.dp)
                            ) {
                                // Header del mes
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(
                                                    Brush.linearGradient(
                                                        colors = listOf(
                                                            Color(0xFFFF6B6B),
                                                            Color(0xFFFFE66D)
                                                        )
                                                    ),
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Filled.DateRange,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                obtenerNombreMes(mesAnio),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = Color(0xFF2E3A59)
                                            )
                                            if (esActual) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        Icons.Filled.Star,
                                                        contentDescription = null,
                                                        tint = Color(0xFFFFB300),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        "Mes actual",
                                                        fontSize = 12.sp,
                                                        color = Color(0xFFFFB300),
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    "$cantidad movimientos",
                                                    color = Color.Gray,
                                                    fontSize = 13.sp
                                                )
                                            }
                                        }
                                    }

                                    // Balance
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            "Balance",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                        Text(
                                            "S/. ${String.format("%.2f", balance)}",
                                            color = if (balance >= 0) Color(0xFF4CAF50) else Color(0xFFFF5722),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Detalles de ingresos y gastos
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Ingresos
                                    Card(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = Color(0xFFE8F5E9)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    Icons.Filled.KeyboardArrowUp,
                                                    contentDescription = null,
                                                    tint = Color(0xFF4CAF50),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    "Ingresos",
                                                    fontSize = 13.sp,
                                                    color = Color(0xFF2E7D32),
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                "S/. ${String.format("%.2f", ingresos)}",
                                                color = Color(0xFF2E7D32),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    // Gastos
                                    Card(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = Color(0xFFFFEBEE)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    Icons.Filled.ArrowDropDown,
                                                    contentDescription = null,
                                                    tint = Color(0xFFFF5722),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    "Gastos",
                                                    fontSize = 13.sp,
                                                    color = Color(0xFFD32F2F),
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                "S/. ${String.format("%.2f", gastos)}",
                                                color = Color(0xFFD32F2F),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // Barra de proporción
                                Spacer(modifier = Modifier.height(12.dp))
                                val total = ingresos + gastos
                                if (total > 0) {
                                    Column {
                                        Text(
                                            "Proporción",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(10.dp)
                                                .background(Color(0xFFF5F5F5), RoundedCornerShape(5.dp))
                                        ) {
                                            if (ingresos > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .weight((ingresos / total).toFloat())
                                                        .fillMaxHeight()
                                                        .background(
                                                            Color(0xFF4CAF50),
                                                            RoundedCornerShape(topStart = 5.dp, bottomStart = 5.dp)
                                                        )
                                                )
                                            }
                                            if (gastos > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .weight((gastos / total).toFloat())
                                                        .fillMaxHeight()
                                                        .background(
                                                            Color(0xFFFF5722),
                                                            RoundedCornerShape(topEnd = 5.dp, bottomEnd = 5.dp)
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
