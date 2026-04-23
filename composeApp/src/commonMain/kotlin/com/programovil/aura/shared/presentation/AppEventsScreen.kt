package com.programovil.aura.shared.presentation

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.programovil.aura.shared.data.local.entity.AppEventEntity
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class)
@Composable
fun AppEventsScreen(viewModel: AppEventViewModel) {
    val events by viewModel.events.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("App Lifecycle Logs") })
        }
    ) { padding ->
        LazyColumn(contentPadding = padding) {
            items(events) { event ->
                ListItem(
                    headlineContent = { Text(event.type) },
                    supportingContent = {
                        val date = Instant.fromEpochMilliseconds(event.timestamp)
                            .toLocalDateTime(TimeZone.currentSystemDefault())
                        Text("${date.date} ${date.hour.toString().padStart(2, '0')}:${date.minute.toString().padStart(2, '0')}")
                    },
                    trailingContent = {
                        Text(
                            text = if (event.isSynced) "✅ Synced" else "⏳ Pending",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                )
                HorizontalDivider()
            }
        }
    }
}
