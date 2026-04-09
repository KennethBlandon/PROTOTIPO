package ni.edu.uam.prototipopoo2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ni.edu.uam.prototipopoo2.ui.theme.PrototipoPOO2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PrototipoPOO2Theme {
                StoreScreen()
            }
        }
    }
}

private data class GamePack(
    val id: Int,
    val name: String,
    val priceUsd: Int,
    val coins: Int,
    val bonus: String
)

@Composable
fun StoreScreen() {
    val packs = listOf(
        GamePack(1, "Pack Inicial", 10, 1000, "+ 50 gemas"),
        GamePack(2, "Pack Pro", 20, 2300, "+ 150 gemas"),
        GamePack(3, "Pack Legendario", 30, 3800, "+ 300 gemas")
    )

    var selectedPackId by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedNav by rememberSaveable { mutableStateOf("home") }
    val selectedPack = packs.firstOrNull { it.id == selectedPackId }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedNav == "store",
                    onClick = { selectedNav = "store" },
                    icon = { Icon(imageVector = Icons.Filled.Store, contentDescription = "Tienda") },
                    label = { Text("Tienda") }
                )
                NavigationBarItem(
                    selected = selectedNav == "home",
                    onClick = { selectedNav = "home" },
                    icon = { Icon(imageVector = Icons.Filled.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio") }
                )
                NavigationBarItem(
                    selected = selectedNav == "settings",
                    onClick = { selectedNav = "settings" },
                    icon = { Icon(imageVector = Icons.Filled.Settings, contentDescription = "Configuracion") },
                    label = { Text("Configuracion") }
                )
            }
        }
    ) { innerPadding ->
        when (selectedNav) {
            "store" -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Tienda del juego",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Selecciona un pack para recargar tu cuenta.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                items(packs) { pack ->
                    PackCard(
                        pack = pack,
                        isSelected = selectedPackId == pack.id,
                        onSelect = { selectedPackId = pack.id }
                    )
                }

                item {
                    PurchaseSummary(selectedPack = selectedPack)
                }

                item {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val currentPack = selectedPack
                            scope.launch {
                                if (currentPack == null) {
                                    snackbarHostState.showSnackbar("Debes seleccionar un pack primero")
                                } else {
                                    snackbarHostState.showSnackbar(
                                        "Compra simulada: ${currentPack.name} por $${currentPack.priceUsd}"
                                    )
                                }
                            }
                        }
                    ) {
                        Text("Comprar ahora")
                    }
                }
            }

            "settings" -> SettingsScreen(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            )
            else -> HomeScreen(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            )
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Inicio",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Bienvenido al juego. Desde aqui puedes entrar a la tienda o revisar la configuracion.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun SettingsScreen(modifier: Modifier = Modifier) {
    var graphicsQuality by rememberSaveable { mutableStateOf("Alta") }
    var selectedLanguage by rememberSaveable { mutableStateOf("Español") }
    var musicVolume by rememberSaveable { mutableStateOf(75f) }
    var soundVolume by rememberSaveable { mutableStateOf(80f) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Configuracion",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Ajusta la experiencia del juego segun tus preferencias.",
            style = MaterialTheme.typography.bodyMedium
        )

        SettingCard(
            title = "Cambio de graficos",
            subtitle = "Calidad actual: $graphicsQuality",
            trailingContent = {
                QualityBar(
                    selectedQuality = graphicsQuality,
                    onQualitySelected = { graphicsQuality = it }
                )
            }
        )

        SettingCard(
            title = "Cambio de lenguaje",
            subtitle = "Idioma actual: $selectedLanguage",
            trailingContent = {
                LanguageBar(
                    selectedLanguage = selectedLanguage,
                    onLanguageSelected = { selectedLanguage = it }
                )
            }
        )

        SettingCard(
            title = "Cambiar musica",
            subtitle = "Volumen actual: ${musicVolume.toInt()}%",
            trailingContent = {
                VolumeControl(
                    volume = musicVolume,
                    onVolumeChange = { musicVolume = it }
                )
            }
        )

        SettingCard(
            title = "Efectos de sonido",
            subtitle = "Volumen actual: ${soundVolume.toInt()}%",
            trailingContent = {
                VolumeControl(
                    volume = soundVolume,
                    onVolumeChange = { soundVolume = it }
                )
            }
        )
    }
}

@Composable
private fun QualityBar(
    selectedQuality: String,
    onQualitySelected: (String) -> Unit
) {
    val options = listOf("Baja", "Media", "Alta", "Ultra")
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { option ->
            val isSelected = selectedQuality == option
            if (isSelected) {
                Button(onClick = { onQualitySelected(option) }) {
                    Text(option)
                }
            } else {
                OutlinedButton(onClick = { onQualitySelected(option) }) {
                    Text(option)
                }
            }
        }
    }
}

@Composable
private fun LanguageBar(
    selectedLanguage: String,
    onLanguageSelected: (String) -> Unit
) {
    val options = listOf("Español", "Ingles", "Frances")
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { option ->
            val isSelected = selectedLanguage == option
            if (isSelected) {
                Button(onClick = { onLanguageSelected(option) }) {
                    Text(option)
                }
            } else {
                OutlinedButton(onClick = { onLanguageSelected(option) }) {
                    Text(option)
                }
            }
        }
    }
}

@Composable
private fun VolumeControl(
    volume: Float,
    onVolumeChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Slider(
            value = volume,
            onValueChange = onVolumeChange,
            valueRange = 0f..100f
        )
        Text(
            text = "${volume.toInt()}%",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SettingCard(
    title: String,
    subtitle: String,
    trailingContent: @Composable () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            trailingContent()
        }
    }
}

@Composable
private fun PackCard(
    pack: GamePack,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val border = if (isSelected) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else {
        null
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        border = border,
        onClick = onSelect
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = pack.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "$${pack.priceUsd}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "Monedas: ${pack.coins}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Bonus: ${pack.bonus}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun PurchaseSummary(selectedPack: GamePack?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Resumen de compra",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (selectedPack == null) {
                Text(
                    text = "No has seleccionado ningun pack.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Text("Producto: ${selectedPack.name}")
                Text("Precio: $${selectedPack.priceUsd}")
                Text("Contenido: ${selectedPack.coins} monedas y ${selectedPack.bonus}")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StoreScreenPreview() {
    PrototipoPOO2Theme {
        StoreScreen()
    }
}