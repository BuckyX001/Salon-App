package com.saloon.app.ui.screens.manage

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.saloon.app.ui.screens.products.ProductsContent
import com.saloon.app.ui.screens.services.ServicesContent
import com.saloon.app.ui.theme.SaloonBlue

@Composable
fun ManageScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Services", "Products")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = SaloonBlue
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    selectedContentColor = SaloonBlue,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = {
                        Text(
                            title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> ServicesContent()
            1 -> ProductsContent()
        }
    }
}
