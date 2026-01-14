package he2b.be.letterbox.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import he2b.be.letterbox.R
import androidx.compose.ui.platform.testTag
import he2b.be.letterbox.util.TestTags

/**
 * Home screen - Entry point for book search.
 * Allows users to search for books by query using the OpenLibrary API.
 * Features:
 * - Search text input field
 * - Search button and icon button
 * - Navigation to search results
 */
@Composable
fun HomeScreen(
    navController: NavHostController,
    viewModel: HomeViewModel = viewModel()
) {
    val searchText by viewModel.searchText.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = { viewModel.onSearchTextChange(it) },
            label = { Text(stringResource(R.string.search_label)) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TestTags.HOME_SEARCH_FIELD),
            singleLine = true,
            trailingIcon = {
                IconButton(
                    onClick = {
                        if (searchText.isNotBlank()) {
                            navController.navigate("results/$searchText")
                        }
                    }
                ) {
                    Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search_icon_desc))
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (searchText.isNotBlank()) {
                    navController.navigate("results/$searchText")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.search_action))
        }
    }
}