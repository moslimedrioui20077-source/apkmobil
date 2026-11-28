package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.domain.ConversionUnit
import com.example.domain.UnitCategory
import com.example.ui.strings.AppLanguage
import com.example.ui.strings.LocalizedStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.CalculatorUiState
import com.example.ui.viewmodel.ConverterUiState
import com.example.ui.viewmodel.ToolsSubTab

@Composable
fun CalculatorConverterScreen(
    strings: LocalizedStrings,
    language: AppLanguage,
    subTab: ToolsSubTab,
    calcState: CalculatorUiState,
    converterState: ConverterUiState,
    onSelectSubTab: (ToolsSubTab) -> Unit,
    onCalcKey: (String) -> Unit,
    onApplyHistory: (String) -> Unit,
    onSelectConverterCategory: (UnitCategory) -> Unit,
    onUpdateConverterInput: (String) -> Unit,
    onSelectFromUnit: (String) -> Unit,
    onSelectToUnit: (String) -> Unit,
    onSwapUnits: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            SegmentedButton(
                selected = subTab == ToolsSubTab.CALCULATOR,
                onClick = { onSelectSubTab(ToolsSubTab.CALCULATOR) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("subtab_calculator")
            ) {
                Text(strings.calculatorTab)
            }
            SegmentedButton(
                selected = subTab == ToolsSubTab.CONVERTER,
                onClick = { onSelectSubTab(ToolsSubTab.CONVERTER) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("subtab_converter")
            ) {
                Text(strings.converterTab)
            }
        }

        when (subTab) {
            ToolsSubTab.CALCULATOR -> CalculatorPane(
                strings = strings,
                state = calcState,
                onKey = onCalcKey,
                onApplyHistory = onApplyHistory,
                modifier = Modifier.weight(1f)
            )
            ToolsSubTab.CONVERTER -> ConverterPane(
                strings = strings,
                language = language,
                state = converterState,
                onSelectCategory = onSelectConverterCategory,
                onUpdateInput = onUpdateConverterInput,
                onSelectFromUnit = onSelectFromUnit,
                onSelectToUnit = onSelectToUnit,
                onSwapUnits = onSwapUnits,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CalculatorPane(
    strings: LocalizedStrings,
    state: CalculatorUiState,
    onKey: (String) -> Unit,
    onApplyHistory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(state.resultPreview))
                            Toast.makeText(context, strings.copiedMessage, Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("calc_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = strings.copyResult,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = state.expression.ifEmpty { "0" },
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = state.resultPreview,
                        style = MaterialTheme.typography.displayLarge,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calc_result_text")
                    )
                }
            }
        }

        if (state.recentHistory.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.recentCalculations,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                state.recentHistory.forEach { item ->
                    AssistChip(
                        onClick = { onApplyHistory(item) },
                        label = {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(item, fontFamily = JetBrainsMonoFontFamily)
                            }
                        }
                    )
                }
            }
        }

        val rows = remember {
            listOf(
                listOf("C", "±", "%", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "⌫", "=")
            )
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rows.forEach { rowKeys ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowKeys.forEach { key ->
                            val isEquals = key == "="
                            val isOperator = key in listOf("÷", "×", "-", "+")
                            val isAction = key in listOf("C", "±", "%", "⌫")
                            val bg = when {
                                isEquals -> MaterialTheme.colorScheme.primary
                                isOperator -> MaterialTheme.colorScheme.secondaryContainer
                                isAction -> MaterialTheme.colorScheme.surfaceVariant
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val fg = when {
                                isEquals -> MaterialTheme.colorScheme.onPrimary
                                isOperator -> MaterialTheme.colorScheme.onSecondaryContainer
                                isAction -> MaterialTheme.colorScheme.onSurfaceVariant
                                else -> MaterialTheme.colorScheme.onSurface
                            }

                            Surface(
                                color = bg,
                                contentColor = fg,
                                shape = RoundedCornerShape(18.dp),
                                tonalElevation = 2.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onKey(key) }
                                    .minimumInteractiveComponentSize()
                                    .testTag("calc_key_$key")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConverterPane(
    strings: LocalizedStrings,
    language: AppLanguage,
    state: ConverterUiState,
    onSelectCategory: (UnitCategory) -> Unit,
    onUpdateInput: (String) -> Unit,
    onSelectFromUnit: (String) -> Unit,
    onSelectToUnit: (String) -> Unit,
    onSwapUnits: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val cats = listOf(
                    UnitCategory.LENGTH to strings.catLength,
                    UnitCategory.WEIGHT to strings.catWeight,
                    UnitCategory.TEMPERATURE to strings.catTemp,
                    UnitCategory.DATA to strings.catData
                )
                cats.forEach { (cat, label) ->
                    FilterChip(
                        selected = state.category == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(label) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("converter_cat_${cat.name.lowercase()}")
                    )
                }
            }
        }

        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = state.inputText,
                        onValueChange = onUpdateInput,
                        label = { Text(strings.converterValueLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("converter_input_field")
                    )

                    UnitSelectorRow(
                        label = strings.converterFrom,
                        selected = state.fromUnit,
                        units = state.units,
                        language = language,
                        onSelect = onSelectFromUnit,
                        testTag = "converter_from_dropdown"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        OutlinedButton(
                            onClick = onSwapUnits,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("converter_swap_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapVert,
                                contentDescription = strings.converterSwap,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.converterSwap)
                        }
                    }

                    UnitSelectorRow(
                        label = strings.converterTo,
                        selected = state.toUnit,
                        units = state.units,
                        language = language,
                        onSelect = onSelectToUnit,
                        testTag = "converter_to_dropdown"
                    )
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.toUnit.label(language),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = "${state.convertedOutput} ${state.toUnit.symbol}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.testTag("converter_output_text")
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(state.convertedOutput))
                            Toast.makeText(context, strings.copiedMessage, Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("converter_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = strings.copyResult,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitSelectorRow(
    label: String,
    selected: ConversionUnit,
    units: List<ConversionUnit>,
    language: AppLanguage,
    onSelect: (String) -> Unit,
    testTag: String
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = selected.label(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            units.forEach { unit ->
                DropdownMenuItem(
                    text = { Text(unit.label(language)) },
                    onClick = {
                        onSelect(unit.id)
                        expanded = false
                    }
                )
            }
        }
    }
}
