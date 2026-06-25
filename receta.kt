 import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// 1. Modelo de Datos
data class Recipe(
    val id: String,
    val title: String,
    val description: String,
    val ingredients: List<String>,
    val instructions: String
)

// 2. Arquitectura: ViewModel con StateFlow
class RecipeViewModel : ViewModel() {
    // Simulamos una base de datos interna con StateFlow
    private val _recipes = MutableStateFlow(
        listOf(
            Recipe("1", "Chilaquiles Verdes", "Un clásico desayuno mexicano crujiente y picante.", listOf("Totopos de maíz", "Salsa verde de tomate", "Crema", "Queso fresco", "Cebolla"), "Freír los totopos, bañar en salsa verde caliente, decorar con crema, queso y cebolla al gusto."),
            Recipe("2", "Tacos al Pastor", "Tacos tradicionales con carne de cerdo adobada.", listOf("Carne de cerdo", "Achiote", "Piña", "Cilantro", "Cebolla", "Tortillas"), "Marinar la carne, cocinar al trompo o sartén, servir en tortillas con piña, cilantro y cebolla."),
            Recipe("3", "Pozole Rojo", "Sopa tradicional a base de granos de maíz y carne.", listOf("Maíz cacahuazintle", "Carne de cerdo o pollo", "Chile guajillo", "Rábanos", "Lechuga"), "Cocer el maíz y la carne, sazonar con el caldo de chiles, servir con lechuga, rábanos y orégano."),
            Recipe("4", "Enchiladas Potosinas", "Deliciosas enchiladas con masa de chile rojo.", listOf("Masa de maíz con chile", "Queso fresco", "Chile serrano", "Cebolla"), "Hacer las tortillas con la masa sazonada, rellenar de queso con chile, doblar y freír ligeramente."),
            Recipe("5", "Mole Poblano", "Platillo complejo con una salsa de chiles y chocolate.", listOf("Pollo", "Chiles secos varios", "Chocolate de tablilla", "Ajonjolí", "Especias"), "Preparar la pasta de mole combinando los chiles y especias, disolver en caldo, añadir chocolate y servir sobre el pollo."),
            Recipe("6", "Caldo de Gallina", "Un caldo reconfortante y lleno de sabor tradicional.", listOf("Piezas de gallina", "Garbanzos", "Arroz", "Cebolla", "Cilantro"), "Cocer la gallina a fuego lento con cebolla, agregar los garbanzos y el arroz hasta que todo esté suave."),
            Recipe("7", "Gorditas de Chicharrón", "Gorditas de maíz rellenas con chicharrón prensado.", listOf("Masa de maíz", "Chicharrón prensado", "Cilantro", "Cebolla", "Salsa"), "Formar la gordita rellenándola con el chicharrón, cocinar en comal y abrir para poner verduras y salsa."),
            Recipe("8", "Flan Napolitano", "Postre cremoso horneado a baño María.", listOf("Leche condensada", "Leche evaporada", "Huevos", "Esencia de vainilla", "Azúcar para el caramelo"), "Hacer el caramelo en el molde, licuar los ingredientes, vaciar al molde y hornear a baño María."),
            Recipe("9", "Guacamole Especial", "El acompañamiento perfecto para cualquier comida.", listOf("Aguacates maduros", "Tomate", "Cebolla", "Chile serrano", "Cilantro", "Limón"), "Machacar los aguacates, incorporar los vegetales picados finamente, sazonar con sal y jugo de limón."),
            Recipe("10", "Sopa Azteca", "Sopa de tira de tortilla en caldo de tomate.", listOf("Tortillas en tiras fritas", "Caldo de tomate", "Aguacate", "Queso", "Chicharrón"), "Servir las tiras de tortilla crujientes, bañar con el caldo de tomate caliente y decorar con aguacate y queso.")
        )
    )
    val recipes: StateFlow<List<Recipe>> = _recipes.asStateFlow()

    // Lógica de selección para buscar la receta específica por ID
    fun getRecipeById(id: String?): Recipe? {
        return _recipes.value.find { it.id == id }
    }
}

// 3. Configuración del NavHost (Navegación general)
@Composable
fun RecipeAppNavigation(viewModel: RecipeViewModel = RecipeViewModel()) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "Home"
    ) {
        // Pantalla A: Lista de Recetas
        composable("Home") {
            RecipeListScreen(
                viewModel = viewModel,
                onRecipeClick = { recipeId ->
                    // Navegamos pasando el ID como argumento en la ruta
                    navController.navigate("Detail/$recipeId")
                }
            )
        }

        // Pantalla B: Detalle de la Receta (Acepta el argumento recipeId)
        composable(
            route = "Detail/{recipeId}",
            arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString("recipeId")
            RecipeDetailScreen(
                recipeId = recipeId,
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}

// 4. Pantalla: Lista de Recetas (Home)
@OptIn(Material3Api::class)
@Composable
fun RecipeListScreen(viewModel: RecipeViewModel, onRecipeClick: (String) -> Unit) {
    // Recolectamos el estado del flujo de manera segura para Compose
    val recipes by viewModel.recipes.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recetario del Chef") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(recipes) { recipe ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onRecipeClick(recipe.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = recipe.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = recipe.description,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

// 5. Pantalla: Detalle de Receta (Detail)
@OptIn(Material3Api::class)
@Composable
fun RecipeDetailScreen(recipeId: String?, viewModel: RecipeViewModel, onBackClick: () -> Unit) {
    // Buscamos la receta usando la lógica del ViewModel
    val recipe = viewModel.getRecipeById(recipeId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recipe?.title ?: "Detalle de Receta") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            )
        }
    ) { paddingValues ->
        if (recipe != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Ingredientes:",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                recipe.ingredients.forEach { ingredient ->
                    Text(
                        text = "• $ingredient",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Instrucciones de Preparación:",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = recipe.instructions,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Error: No se encontró la receta seleccionada.")
            }
        }
    }
}
