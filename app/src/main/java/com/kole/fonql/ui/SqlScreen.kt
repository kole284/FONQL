package com.kole.fonql.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedAssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kole.fonql.R
import com.kole.fonql.model.QueryResult

private val AppBackground = Color(0xFF020814)
private val Panel = Color(0xFF071321)
private val PanelElevated = Color(0xFF0A1A2B)
private val EditorBackground = Color(0xFF020B16)
private val Cyan = Color(0xFF20E6FF)
private val ElectricBlue = Color(0xFF247CFF)
private val MutedText = Color(0xFF91A8BC)
private val Border = Color(0xFF17334D)
private val ErrorAccent = Color(0xFFFF7D8F)
private val ErrorSurface = Color(0xFF211019)

@Composable
fun SqlScreen(viewModel: SqlViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val queryText by viewModel.queryText.collectAsState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = AppBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(AppBackground, Color(0xFF041324), AppBackground)
                    )
                )
                .padding(paddingValues)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                FONQLTopBar()
            }

            item {
                QueryCard(
                    queryText = queryText,
                    onQueryTextChange = viewModel::onQueryTextChange,
                    onRunQuery = viewModel::executeQuery,
                    onClear = viewModel::clearQuery
                )
            }

            item {
                StateContent(uiState = uiState)
            }
        }
    }
}

@Composable
private fun FONQLTopBar() {
    Surface(
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF0D3452), Color(0xFF03101F))
                        )
                    )
                    .border(1.dp, Color(0xFF1E5D7D), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "FONQL logo",
                    modifier = Modifier.size(40.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "FONQL",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "SQL vežbaonica",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText
                )
            }
        }
    }
}

@Composable
private fun QueryCard(
    queryText: String,
    onQueryTextChange: (String) -> Unit,
    onRunQuery: () -> Unit,
    onClear: () -> Unit
) {
    PremiumCard {
        Column(
            modifier = Modifier.animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SQL editor",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = "SELECT i WITH upiti",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedText
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TableChip("STUDENT", onQueryTextChange)
                TableChip("NASTAVNIK", onQueryTextChange)
                TableChip("PREDMET", onQueryTextChange)
                TableChip("POLAGANJE", onQueryTextChange)
            }

            SqlEditor(
                value = queryText,
                onValueChange = onQueryTextChange
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onRunQuery,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Cyan,
                        contentColor = Color(0xFF00111D)
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    Text("Pokreni upit", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onClear,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFBFD7EA)
                    ),
                    border = BorderStroke(1.dp, Color(0xFF25506B))
                ) {
                    Text("Obriši", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun TableChip(tableName: String, onQueryTextChange: (String) -> Unit) {
    ElevatedAssistChip(
        onClick = {
            onQueryTextChange("SELECT *\nFROM $tableName;\n")
        },
        label = {
            Text(
                text = tableName,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold
            )
        },
        shape = RoundedCornerShape(12.dp),
        colors = androidx.compose.material3.AssistChipDefaults.elevatedAssistChipColors(
            containerColor = Color(0xFF0B2136),
            labelColor = Color(0xFFCDEFFF)
        ),
        border = androidx.compose.material3.AssistChipDefaults.assistChipBorder(
            enabled = true,
            borderColor = Color(0xFF1A4C68)
        )
    )
}

@Composable
private fun SqlEditor(
    value: String,
    onValueChange: (String) -> Unit
) {
    val selectionColors = TextSelectionColors(
        handleColor = Cyan,
        backgroundColor = ElectricBlue.copy(alpha = 0.35f)
    )

    CompositionLocalProvider(LocalTextSelectionColors provides selectionColors) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(EditorBackground)
                .border(1.dp, Border, RoundedCornerShape(18.dp))
                .padding(16.dp),
            textStyle = TextStyle(
                color = Color(0xFFE3F7FF),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontFamily = FontFamily.Monospace
            ),
            cursorBrush = SolidColor(Cyan),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (value.isBlank()) {
                        Text(
                            text = "SELECT *\nFROM STUDENT\nWHERE indeks IS NOT NULL;",
                            color = Color(0xFF5F7487),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

@Composable
private fun StateContent(uiState: SqlUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AnimatedVisibility(
            visible = uiState is SqlUiState.Idle,
            enter = fadeIn(tween(180)) + slideInVertically { it / 5 },
            exit = fadeOut(tween(120)) + slideOutVertically { -it / 5 }
        ) {
            EmptyStateCard()
        }

        AnimatedVisibility(
            visible = uiState is SqlUiState.Loading,
            enter = fadeIn(tween(180)) + slideInVertically { it / 5 },
            exit = fadeOut(tween(120))
        ) {
            LoadingCard()
        }

        AnimatedVisibility(
            visible = uiState is SqlUiState.Success,
            enter = fadeIn(tween(220)) + slideInVertically { it / 6 },
            exit = fadeOut(tween(120))
        ) {
            val state = uiState as? SqlUiState.Success
            if (state != null) {
                ResultCard(state.result)
            }
        }

        AnimatedVisibility(
            visible = uiState is SqlUiState.Error,
            enter = fadeIn(tween(220)) + slideInVertically { it / 6 },
            exit = fadeOut(tween(120))
        ) {
            val state = uiState as? SqlUiState.Error
            if (state != null) {
                ErrorCard(state.message)
            }
        }
    }
}

@Composable
private fun EmptyStateCard() {
    PremiumCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Spremno za upit",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Unesi SELECT upit ili izaberi tabelu iz brzih akcija.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedText
            )
        }
    }
}

@Composable
private fun LoadingCard() {
    PremiumCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = Cyan,
                strokeWidth = 3.dp
            )
            Column {
                Text(
                    text = "Izvršavam upit",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Backend vraća rezultat...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedText
                )
            }
        }
    }
}

@Composable
private fun ResultCard(result: QueryResult) {
    PremiumCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 220.dp, max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Rezultat",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (result.truncated) {
                            "Broj redova: ${result.rowCount} od prikazanih 500+"
                        } else {
                            "Broj redova: ${result.rowCount}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Cyan
                    )
                }
            }

            if (result.rows.isEmpty()) {
                EmptyResult()
            } else {
                ResultTable(result = result)
            }
        }
    }
}

@Composable
private fun EmptyResult() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF06111F))
            .border(1.dp, Border, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Upit je uspešan, ali nema redova za prikaz.",
            color = MutedText,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ErrorCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ErrorSurface),
        border = CardDefaults.outlinedCardBorder().copy(width = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ErrorAccent.copy(alpha = 0.14f))
                    .border(1.dp, ErrorAccent.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "!",
                    color = ErrorAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Greška u upitu",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFFC7D0)
                )
            }
        }
    }
}

@Composable
private fun ResultTable(result: QueryResult) {
    val horizontalScrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF06111F))
            .border(1.dp, Border, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(horizontalScrollState)
        ) {
            Row(
                modifier = Modifier
                    .background(Color(0xFF0E2A42))
                    .heightIn(min = 44.dp)
            ) {
                result.columnNames.forEach { columnName ->
                    TableCell(text = columnName, isHeader = true)
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(result.rows) { index, row ->
                    Row(
                        modifier = Modifier.background(
                            if (index % 2 == 0) Color(0xFF071726) else Color(0xFF0A1B2B)
                        )
                    ) {
                        row.forEach { cellValue ->
                            TableCell(
                                text = cellValue ?: "NULL",
                                isNull = cellValue == null
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TableCell(
    text: String,
    isHeader: Boolean = false,
    isNull: Boolean = false
) {
    Text(
        text = text,
        modifier = Modifier
            .width(148.dp)
            .heightIn(min = 44.dp)
            .border(0.5.dp, Color(0xFF15334D))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        color = when {
            isHeader -> Color(0xFFEAFBFF)
            isNull -> Color(0xFF6F879C)
            else -> Color(0xFFD8EBF7)
        },
        fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontFamily = FontFamily.Monospace,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun PremiumCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Panel.copy(alpha = 0.96f)),
        border = CardDefaults.outlinedCardBorder().copy(width = 1.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            PanelElevated.copy(alpha = 0.82f),
                            Panel.copy(alpha = 0.94f)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            content()
        }
    }
}
