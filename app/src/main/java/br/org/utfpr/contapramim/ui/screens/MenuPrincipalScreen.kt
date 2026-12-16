package br.org.utfpr.contapramim.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.org.utfpr.contapramim.R
import br.org.utfpr.contapramim.ui.theme.AzulejoPalette
import br.org.utfpr.contapramim.ui.theme.ContaPraMimTheme

@Composable
fun MenuPrincipalScreen(
    onCadastroPessoasClick: () -> Unit,
    onLancarDespesasClick: () -> Unit,
    onRatearContaClick: () -> Unit,
    quantidadePessoas: Int = 0,
    quantidadeDespesas: Int = 0,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                Color(0xFF0A4737)
                            )
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.menu_titulo),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = stringResource(R.string.menu_subtitulo),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.86f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatusChip(
                            icone = Icons.Filled.Groups,
                            texto = stringResource(R.string.menu_badge_pessoas, quantidadePessoas)
                        )
                        StatusChip(
                            icone = Icons.Filled.RestaurantMenu,
                            texto = stringResource(R.string.menu_badge_despesas, quantidadeDespesas)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ModernMenuCard(
                    titulo = stringResource(R.string.menu_cadastro_pessoas),
                    descricao = stringResource(R.string.menu_cadastro_desc),
                    icone = Icons.Filled.PersonAdd,
                    corIconeFundo = MaterialTheme.colorScheme.primaryContainer,
                    corIcone = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onCadastroPessoasClick
                )

                ModernMenuCard(
                    titulo = stringResource(R.string.menu_lancar_despesas),
                    descricao = stringResource(R.string.menu_lancar_desc),
                    icone = Icons.Filled.RestaurantMenu,
                    corIconeFundo = AzulejoPalette.AzulSuave,
                    corIcone = AzulejoPalette.AzulCobalto,
                    onClick = onLancarDespesasClick
                )

                ModernMenuCard(
                    titulo = stringResource(R.string.menu_ratear_conta),
                    descricao = stringResource(R.string.menu_ratear_desc),
                    icone = Icons.Filled.PointOfSale,
                    corIconeFundo = MaterialTheme.colorScheme.secondaryContainer,
                    corIcone = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onRatearContaClick
                )
            }
        }
    }
}

@Composable
private fun StatusChip(
    icone: ImageVector,
    texto: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.16f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icone,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = texto,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White
            )
        }
    }
}

@Composable
private fun ModernMenuCard(
    titulo: String,
    descricao: String,
    icone: ImageVector,
    corIconeFundo: Color,
    corIcone: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(corIconeFundo),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icone,
                    contentDescription = null,
                    tint = corIcone,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = descricao,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Preview(showBackground = true, name = "Menu Principal - Claro")
@Composable
private fun MenuPrincipalPreviewClaro() {
    ContaPraMimTheme(darkTheme = false) {
        MenuPrincipalScreen(
            onCadastroPessoasClick = {},
            onLancarDespesasClick = {},
            onRatearContaClick = {},
            quantidadePessoas = 3,
            quantidadeDespesas = 4
        )
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Menu Principal - Escuro"
)
@Composable
private fun MenuPrincipalPreviewEscuro() {
    ContaPraMimTheme(darkTheme = true) {
        MenuPrincipalScreen(
            onCadastroPessoasClick = {},
            onLancarDespesasClick = {},
            onRatearContaClick = {},
            quantidadePessoas = 3,
            quantidadeDespesas = 4
        )
    }
}
