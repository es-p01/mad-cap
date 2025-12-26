package com.example.madcapstone.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.text.isDigitsOnly
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.madcapstone.R
import com.example.madcapstone.data.AnimeList
import com.example.madcapstone.viewmodel.AnimeListViewmodel


@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AnimeListScreen(
    modifier: Modifier,
    animeListViewModel: AnimeListViewmodel = viewModel()
) {
    val context = LocalContext.current

    val searchQueryState = rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(String()))
    }

    val keyboardController = LocalSoftwareKeyboardController.current

    /*
     * ArrayList to hold the animeList data entered by the user.
     * Database of animeList items is read here !
     */
    val animeListItems: List<AnimeList>? by animeListViewModel.animeListItems.observeAsState()


    val selectedProgressFilter = remember { mutableStateOf<Progress?>(null) }

    val selectedAnimeListItem = remember { mutableStateOf<AnimeList?>(null) }

    val dialogState = remember { mutableStateOf(false) }

    //lambdas for state hoisting
    val onEditAnimeListItem = { animeListItem: AnimeList ->
        selectedAnimeListItem.value = animeListItem
        dialogState.value = true
    }

    val onDeleteAnimeListItem = { animeListItem: AnimeList ->
        animeListViewModel.deleteAnimeListItem(animeListItem)
    }

    val onDeleteAllAnimeListItems = {
        animeListViewModel.deleteAllAnimeListItems()
    }

    val onAddAnimeListItem = { animeListItem: AnimeList ->
        animeListViewModel.insertAnimeListItem(animeListItem)
    }


    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(Color(0xFF121212)),
    ) {
        TextField(
            value = searchQueryState.value,
            onValueChange = { value ->
                searchQueryState.value = value
            },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(fontSize = 18.sp),
            leadingIcon = {
                if (searchQueryState.value != TextFieldValue(String())) {
                    IconButton(
                        onClick = {
                            searchQueryState.value =
                                TextFieldValue(String())
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove search argument",
                            modifier = Modifier
                                .padding(8.dp)
                                .size(24.dp)
                        )
                    }
                }
            },
            trailingIcon = {
                IconButton(onClick = {
                    //based on @ExperimentalComposeUiApi - if this doesn't work in a newer version remove it
                    //no alternative in compose for hiding keyboard at time of writing
                    keyboardController?.hide()
                }) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "",
                        modifier = Modifier
                            .padding(8.dp)
                            .size(24.dp),
                    )
                }
            },
            placeholder = {
                Text(
                    text = stringResource(R.string.search_anime),
                    color = Color.Gray,
                )
            },
            singleLine = true,
            shape = RectangleShape,
            colors = TextFieldDefaults.textFieldColors(
                textColor = Color.White,
                cursorColor = Color.White,
                containerColor = Color(0xFF121212),
                focusedIndicatorColor = Color.White,
                unfocusedIndicatorColor = Color.White,
                disabledIndicatorColor = Color.White,
            )
        )
        FilterCheckboxRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            selectedProgressFilter = selectedProgressFilter.value,
            onFinishedCheckedChange = {
                selectedProgressFilter.value = if (it) Progress.FINISHED else null
            },
            onInProgressCheckedChange = {
                selectedProgressFilter.value = if (it) Progress.IN_PROGRESS else null
            },
            onNotStartedCheckedChange = {
                selectedProgressFilter.value = if (it) Progress.NOT_STARTED else null
            }
        )

        if (dialogState.value) {
            if (selectedAnimeListItem.value != null) {
                // If selected show edit dialog
                EditAnimeListItemDialog(
                    context = context,
                    dialogState,
                    selectedAnimeListItem.value!!,
                    onEditAnimeListItem = { updatedItem ->
                        animeListViewModel.updateAnimeListItem(updatedItem)
                        selectedAnimeListItem.value = null
                    }
                )
            } else {
                // Add dialog only shows if the edit dialog should not show
                AddAnimeListItemDialog(
                    context = context,
                    dialogState,
                    onAddAnimeListItem
                )
            }
        }
        // since the animeListItems are nullable, pass an empty list when that actually is the case
        // ?: = elvis operator(look at it sideways and you see why :)
        AnimeWatchList(
            context = context,
            animeListItems ?: arrayListOf(),
            modifier = Modifier.weight(1f),
            onDeleteAnimeListItem = onDeleteAnimeListItem,
            searchQuery = searchQueryState.value,
            selectedProgressFilter = selectedProgressFilter.value,
            onEditAnimeListItem = onEditAnimeListItem,
        )

        AddDeleteButtons(
            dialogState = dialogState,
            onDeleteAllAnimeListItem = onDeleteAllAnimeListItems
        )
    }

}

@Composable
private fun FilterCheckboxRow(
    modifier: Modifier = Modifier,
    selectedProgressFilter: Progress?,
    onFinishedCheckedChange: (Boolean) -> Unit,
    onInProgressCheckedChange: (Boolean) -> Unit,
    onNotStartedCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        FilterCheckbox(Progress.FINISHED.value, selectedProgressFilter, onFinishedCheckedChange)
        FilterCheckbox(
            Progress.IN_PROGRESS.value,
            selectedProgressFilter,
            onInProgressCheckedChange
        )
        FilterCheckbox(
            Progress.NOT_STARTED.value,
            selectedProgressFilter,
            onNotStartedCheckedChange
        )
    }
}

@Composable
private fun FilterCheckbox(
    text: String,
    selectedProgressFilter: Progress?,
    onCheckedChange: (Boolean) -> Unit
) {
// If the progress status associated with the checkbox matches the currently selected progress filter then check.
    val checked = selectedProgressFilter?.value == text
    Checkbox(
        checked = checked,
        onCheckedChange = {
            onCheckedChange(it)
        },

        )
    Text(
        text = text,
        color = Color.White,
        modifier = Modifier.padding(top = 12.dp)
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAnimeListItemDialog(
    context: Context,
    dialogState: MutableState<Boolean>,
    onAddAnimeListItem: (item: AnimeList) -> Unit,
) {
    // Local state for values within dialog, getter/setter way of declaring state
    val (animeListName, setAnimeListName) = remember { mutableStateOf(String()) }
    val (animeListSeason, setAnimeListSeason) = remember { mutableStateOf("") }
    val (animeListEpisode, setAnimeListEpisode) = remember { mutableStateOf("") }
    val (animeListProgress, setAnimeListProgress) = remember { mutableStateOf(String()) }

    val selectedProgressOption = remember { mutableStateOf("Choose progress...") }
    var expanded by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { dialogState.value = false },
        DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true)
    ) {
        Card(
            elevation = CardDefaults.cardElevation(
                defaultElevation = 8.dp
            ),


            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    style = MaterialTheme.typography.headlineSmall,
                    text = stringResource(id = R.string.add_anime_to_list),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = animeListName,
                    modifier = Modifier.padding(bottom = 16.dp),
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.name)
                        )
                    },
                    onValueChange = {
                        //set the state variable for the item name to the value of the text field
                        //notice the call of the setter
                        setAnimeListName(it)
                    },
                )

                OutlinedTextField(
                    value = animeListSeason,
                    modifier = Modifier.padding(bottom = 16.dp),

                    //enforcing numeric input
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrect = true,
                        keyboardType = KeyboardType.Number,
                    ),
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.season)
                        )
                    },
                    onValueChange = {
                        //set the state variable for the item amount to the value of the text field
                        //notice the call of the setter
                        setAnimeListSeason(it)
                    },
                )
                OutlinedTextField(
                    value = animeListEpisode,
                    //enforcing numeric input
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrect = true,
                        keyboardType = KeyboardType.Number,
                    ),
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.episode)
                        )
                    },
                    onValueChange = {
                        //set the state variable for the item amount to the value of the text field
                        //notice the call of the setter
                        setAnimeListEpisode(it)
                    },
                )


                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    TextField(

                        value = selectedProgressOption.value,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }) {
                        listOf("Finished", "In Progress", "Not Started").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(text = option) },
                                onClick = {
                                    selectedProgressOption.value = option
                                    expanded = false
                                    setAnimeListProgress(option)
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(top = 16.dp),
                        onClick = {
                            //This onClick is only partly state hoisted, in order to maintain an acceptable
                            //complexity for education purposes

                            // validation logic first
                            if (animeListName.isNotEmpty()
                                && animeListSeason.isNotEmpty() && animeListSeason.isDigitsOnly()
                                && animeListEpisode.isNotEmpty() && animeListEpisode.isDigitsOnly()
                            ) {
                                //create an animelistitem model, pass it to the lambda!
                                val animeListItem =
                                    AnimeList(
                                        animeListName,
                                        animeListSeason.toInt(),
                                        animeListEpisode.toInt(),
                                        animeListProgress
                                    )
                                onAddAnimeListItem(animeListItem)

                                // let dialog disappear at the next recomposition
                                dialogState.value = false

                                //empty fields
                                setAnimeListName("")
                                setAnimeListSeason("")
                                setAnimeListEpisode("")
                                setAnimeListProgress("")
                            } else {
                                Toast.makeText(
                                    context,
                                    R.string.empty_fields_err,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    ) {
                        Text(stringResource(R.string.okay))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditAnimeListItemDialog(
    context: Context,
    dialogState: MutableState<Boolean>,
    animeListItem: AnimeList,
    onEditAnimeListItem: (AnimeList) -> Unit,
) {
// Local state for values within dialog, getter/setter way of declaring state
    val (animeListName, setAnimeListName) = remember { mutableStateOf(animeListItem.name) }
    val (animeListSeason, setAnimeListSeason) = remember { mutableStateOf(animeListItem.season.toString()) }
    val (animeListEpisode, setAnimeListEpisode) = remember { mutableStateOf(animeListItem.episode.toString()) }
    val (animeListProgress, setAnimeListProgress) = remember { mutableStateOf(animeListItem.progress) }

    val selectedProgressOption = remember { mutableStateOf("Choose progress...") }
    var expanded by remember { mutableStateOf(false) }
    Dialog(
        onDismissRequest = { dialogState.value = false },
        DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true)
    ) {
        Card(
            elevation = CardDefaults.cardElevation(
                defaultElevation = 8.dp
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    style = MaterialTheme.typography.headlineSmall,
                    text = stringResource(id = R.string.edit_anime_list_item),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = animeListName,
                    modifier = Modifier.padding(bottom = 16.dp),
                    placeholder = { Text(text = stringResource(id = R.string.name)) },
                    onValueChange = {
                        setAnimeListName(it)
                    },
                )

                OutlinedTextField(
                    value = animeListSeason,
                    modifier = Modifier.padding(bottom = 16.dp),

                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrect = true,
                        keyboardType = KeyboardType.Number,
                    ),
                    placeholder = { Text(text = stringResource(id = R.string.season)) },
                    onValueChange = {
                        setAnimeListSeason(it)
                    },
                )

                OutlinedTextField(
                    value = animeListEpisode,
                    modifier = Modifier.padding(bottom = 16.dp),

                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrect = true,
                        keyboardType = KeyboardType.Number,
                    ),
                    placeholder = { Text(text = stringResource(id = R.string.episode)) },
                    onValueChange = {
                        setAnimeListEpisode(it)
                    },
                )

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    modifier = Modifier.padding(bottom = 16.dp),
                ) {
                    TextField(
                        value = selectedProgressOption.value,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }) {
                        listOf("Finished", "In Progress", "Not Started").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(text = option) },
                                onClick = {
                                    selectedProgressOption.value = option
                                    expanded = false
                                    setAnimeListProgress(option)
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(top = 16.dp),
                        onClick = {
                            // Validation logic
                            if (animeListName.isNotEmpty()
                                && animeListSeason.isNotEmpty() && animeListSeason.isDigitsOnly()
                                && animeListEpisode.isNotEmpty() && animeListEpisode.isDigitsOnly()
                            ) {
                                val updatedAnimeListItem = AnimeList(
                                    animeListName,
                                    animeListSeason.toInt(),
                                    animeListEpisode.toInt(),
                                    animeListProgress,
                                    animeListItem.id
                                )
                                onEditAnimeListItem(updatedAnimeListItem)

                                // Close the dialog after updating
                                dialogState.value = false

                                // Clear fields
                                setAnimeListName("")
                                setAnimeListSeason("")
                                setAnimeListEpisode("")
                                setAnimeListProgress("")
                            } else {
                                Toast.makeText(
                                    context,
                                    R.string.empty_fields_err,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    ) {
                        Text(stringResource(R.string.okay))
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimeWatchList(
    context: Context,
    animeListItems: List<AnimeList>,
    modifier: Modifier,
    onDeleteAnimeListItem: (AnimeList) -> Unit,
    searchQuery: TextFieldValue,
    selectedProgressFilter: Progress?,
    onEditAnimeListItem: (AnimeList) -> Unit
) {
    val filteredAnimeList = animeListItems.filter { animeListItem ->
        animeListItem.name.contains(searchQuery.text, ignoreCase = true) &&
                (selectedProgressFilter == null || animeListItem.progress == selectedProgressFilter.value)
    }

    LazyColumn(modifier) {
        items(
            items = filteredAnimeList,
            key = { animeListItem -> animeListItem.id },
            itemContent = { animeListItem ->
                ClickableRow(
                    onClick = { onEditAnimeListItem(animeListItem) },
                    onLongClick = { onDeleteAnimeListItem(animeListItem) }
                ) {
                    Row(
                        modifier = Modifier
                            .padding(start = 16.dp, top = 20.dp, bottom = 20.dp)
                            .fillMaxWidth(),

                        ) {
                        // Progress
                        // Colored circles for progress
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    when (animeListItem.progress) {
                                        Progress.FINISHED.value -> Color(0xff4EAF52)
                                        Progress.IN_PROGRESS.value -> Color(0xffFFBE73)
                                        Progress.NOT_STARTED.value -> Color(0xffe64a19)
                                        else -> Color.Transparent
                                    },
                                    shape = CircleShape
                                )
                        )


                        // Anime name
                        Text(
                            color = Color.White,
                            text = animeListItem.name,
                            modifier = Modifier.padding(start = 8.dp)
                        )


                    }
                }
                Divider(
                    color = Color.White,
                    thickness = 1.dp
                )
            })
    }
}

@Composable
private fun ClickableRow(
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    // PointerInput is used to handle touch events
    Row(
        modifier = Modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { onLongClick() }
                )
            }
    ) {
        content(Modifier.weight(1f))
    }
}

@Composable
private fun AddDeleteButtons(
    dialogState: MutableState<Boolean>,
    onDeleteAllAnimeListItem: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp, top = 16.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        FloatingActionButton(
            onClick = {
                dialogState.value = true
            },
            containerColor = Color(0xff4EAF52)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add item",
                tint = Color.White,
            )
        }

        FloatingActionButton(
            modifier = Modifier.padding(start = 16.dp),
            onClick = {
                onDeleteAllAnimeListItem()
            },
            containerColor = Color(0xffe64a19)
        ) {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = "Delete item",
                tint = Color.White,
            )
        }
    }
}