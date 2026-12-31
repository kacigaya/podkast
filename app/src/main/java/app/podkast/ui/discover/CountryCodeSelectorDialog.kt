package app.podkast.ui.discover

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kit.theme.Space
import app.kit.ui.RadioRow
import app.kit.ui.SearchField
import app.podkast.R
import app.podkast.ui.component.layout.OverPage
import app.podkast.ui.component.layout.painter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CountryCodeSelectorDialog(
    value: String,
    onValueChange: (value: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    val vm: CountryCodeSelectorViewModel = viewModel()
    val countries by vm.filteredCountries.collectAsState()
    val query by vm.searchQuery.collectAsState()

    OverPage {
        ModalBottomSheet(
            sheetState = sheetState,
            onDismissRequest = {
                onDismiss()
            }
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SearchField(
                    modifier = Modifier.padding(horizontal = Space.S16),
                    query = query,
                    onQueryChange = vm::onQueryChange,
                    label = stringResource(R.string.common_search),
                    icon = Icons.Rounded.Search.painter(),
                    clearLabel = stringResource(R.string.common_action_clear),
                    clearIcon = Icons.Rounded.Close.painter()
                )

                LazyColumn(
                    modifier = Modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(
                        count = countries.size,
                        key = { countries[it].countryCode }
                    ) {
                        val country = countries[it]

                        RadioRow(
                            title = "${country.emojiFlag} ${country.displayName}",
                            summary = country.countryCode,
                            selected = value == country.countryCode,
                            onSelect = { onValueChange(country.countryCode) },
                            index = it,
                            count = countries.size
                        )
                    }
                }
            }
        }
    }
}

data class Country(
    val countryCode: String,
    val displayName: String,
    val emojiFlag: String
)

internal class CountryCodeSelectorViewModel : ViewModel() {
    private val allCountries = Locale.getISOCountries().map { code ->
        val locale = Locale("", code)

        Country(
            countryCode = code,
            displayName = locale.displayCountry,
            emojiFlag = codeToEmoji(code)
        )
    }.filter { it.displayName.isNotEmpty() }
        .sortedBy { it.displayName }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val filteredCountries = searchQuery.map { query ->
        if(query.isBlank()) allCountries
        else {
            allCountries.filter {
                it.displayName.contains(query, ignoreCase = true) ||
                        it.countryCode.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), allCountries)

    fun onQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    private fun codeToEmoji(code: String): String {
        val first = Character.codePointAt(code, 0) - 0x41 + 0x1F1E6
        val second = Character.codePointAt(code, 1) - 0x41 + 0x1F1E6
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }
}
