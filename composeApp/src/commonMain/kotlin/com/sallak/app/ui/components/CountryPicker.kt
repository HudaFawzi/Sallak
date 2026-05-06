package com.sallak.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sallak.app.data.model.Country
import com.sallak.app.ui.theme.SallakTheme
import com.sallak.app.utils.LANGUAGE
import com.sallak.app.utils.isArabic
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.find_your_country
import sallak.composeapp.generated.resources.ic_clear
import sallak.composeapp.generated.resources.ic_search_24dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountryPickerBottomSheet(
    showBottomSheet: Boolean,
    countryList: List<Country>,
    onConfirmClick: (Country) -> Unit,
    onDismissClick: () -> Unit,
    languageCode: String,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState()
    val coroutineScope = rememberCoroutineScope()
    if (showBottomSheet) ModalBottomSheet(
        modifier = modifier.fillMaxWidth(),
        sheetState = sheetState,
        onDismissRequest = onDismissClick
    ) {
        Column(modifier = modifier) {
            CountryList(
                countryList = countryList, onCountrySelected = {
                    onConfirmClick(it)
                    coroutineScope.launch {
                        sheetState.hide()
                    }
                    onDismissClick()
                }, languageCode = languageCode, modifier = Modifier.fillMaxWidth().weight(1f)
            )
        }
    }
}

@Composable
fun SearchTextField(
    text: String,
    onTextChanged: (String) -> Unit,
    onSearchAction: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = text,
        onValueChange = onTextChanged,
        placeholder = { Text(text = stringResource(Res.string.find_your_country)) },
        leadingIcon = {
            Image(
                painter = painterResource(Res.drawable.ic_search_24dp),
                contentDescription = "Search Icon"
            )
        },
        trailingIcon = {
            if (text.isNotEmpty()) {
                Image(
                    painter = painterResource(Res.drawable.ic_clear),
                    contentDescription = "Clear Icon",
                    modifier = Modifier.clickable {
                        onTextChanged("")
                    })
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text, imeAction = ImeAction.Search
        ),
        keyboardActions = KeyboardActions(onSearch = { onSearchAction() }),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun CountryList(
    countryList: List<Country>,
    onCountrySelected: (Country) -> Unit,
    languageCode: String,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier, contentPadding = PaddingValues(top = 16.dp)) {
        items(countryList) { country ->
            CountryElement(
                country = country,
                languageCode = languageCode,
                modifier = Modifier.fillMaxWidth().clickable { onCountrySelected(country) }
                    .padding(horizontal = 24.dp))
        }
    }
}

@Composable
fun CountryElement(country: Country, languageCode: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TextWithIcon(text = {
            Text(
                text = if (languageCode.isArabic()) country.nameArabic else country.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }, leadingIcon = {
            Text(
                text = country.flag
            )
        }, trailingIcon = {
            Text(
                text = "(${country.dialCode})",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }, modifier = Modifier.fillMaxWidth(), iconPadding = 8.dp, expandableText = true)
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview
@Composable
fun CountryPickerBottomSheetPreview() {
    SallakTheme {
        Surface {
            val country = Country(
                name = "Oman",
                nameArabic = "سلطنة عُمَان",
                flag = "🇴🇲",
                code = "OM",
                dialCode = "+968"
            )
            CountryPickerBottomSheet(
                showBottomSheet = true,
                countryList = listOf(country, country),
                onConfirmClick = {},
                onDismissClick = {},
                languageCode = LANGUAGE.ENGLISH.lang,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Preview
@Composable
fun CountryListPreview() {
    SallakTheme {
        Surface {
            val country = Country(
                name = "Oman",
                nameArabic = "سلطنة عُمَان",
                flag = "🇴🇲",
                code = "OM",
                dialCode = "+968"
            )
            CountryList(
                countryList = listOf(country, country),
                onCountrySelected = {},
                languageCode = LANGUAGE.ENGLISH.lang,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Preview
@Composable
fun CountryElementPreview() {
    SallakTheme {
        Surface {
            val country = Country(
                name = "Oman",
                nameArabic = "سلطنة عُمَان",
                flag = "🇴🇲",
                code = "OM",
                dialCode = "+968"
            )
            CountryElement(
                country = country,
                languageCode = LANGUAGE.ENGLISH.lang,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
        }
    }
}