package com.deeptutor.android.feature.persona

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun PersonaScreen(options: List<String> = defaultPersonaOptions()) {
    Column {
        Text("导师人格")

        LazyColumn {
            items(options) { option ->
                Text(option)
            }
        }
    }
}

private fun defaultPersonaOptions(): List<String> = listOf(
    "耐心导师",
    "苏格拉底教练",
    "严谨讲解者",
)
