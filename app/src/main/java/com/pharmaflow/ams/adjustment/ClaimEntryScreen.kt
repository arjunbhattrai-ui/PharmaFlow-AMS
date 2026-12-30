package com.pharmaflow.ams.adjustment

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pharmaflow.ams.R
import com.pharmaflow.ams.data.entity.AdjustmentEntity
import com.pharmaflow.ams.data.entity.AdjustmentProductEntity
import com.pharmaflow.ams.ui.components.AppScreen
import com.pharmaflow.ams.ui.components.DetailRow
import com.pharmaflow.ams.ui.components.FormField
import com.pharmaflow.ams.ui.components.Section
import com.pharmaflow.ams.ui.components.UpcomingSection
import com.pharmaflow.ams.viewmodel.AdjustmentViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Lets the product list survive screen rotation
private val productListSaver = listSaver<SnapshotStateList<AdjustmentProduct>, Any>(
    save = { list ->
        list.flatMap {
            listOf(it.productName, it.salesQty, it.adjustmentPercent, it.adjustmentQty)
        }
    },
    restore = { saved ->
        saved.chunked(4).map {
            AdjustmentProduct(it[0] as String, it[1] as Int, it[2] as Double, it[3] as Int)
        }.toMutableStateList()
    }
)

@Composable
fun ClaimEntryScreen(
    viewModel: AdjustmentViewModel,
    adjustmentDate: String,
    territory: String,
    stockist: String,
    onBack: () -> Unit
) {

    var chemist by rememberSaveable { mutableStateOf("") }
    var invoiceNo by rememberSaveable { mutableStateOf("") }
    var invoiceDay by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }

    var product by rememberSaveable { mutableStateOf("") }
    var salesQty by rememberSaveable { mutableStateOf("") }
    var adjustmentPercent by rememberSaveable { mutableStateOf("") }

    val addedProducts = rememberSaveable(saver = productListSaver) {
        mutableStateListOf<AdjustmentProduct>()
    }
    var editingIndex by rememberSaveable { mutableStateOf(-1) }
    var deleteIndex by rememberSaveable { mutableStateOf(-1) }

    // Filled in after the first save, so saving again updates the same claim
    var savedId by rememberSaveable { mutableStateOf(0) }
    var savedNo by rememberSaveable { mutableStateOf("") }

    // Errors for empty fields appear only after the matching button is pressed
    var showClaimErrors by rememberSaveable { mutableStateOf(false) }
    var showProductErrors by rememberSaveable { mutableStateOf(false) }

    val sales = parseSalesQty(salesQty)
    val percent = parseAdjustmentPercent(adjustmentPercent)
    val invoiceDate = LocalDate.ofEpochDay(invoiceDay)

    val chemistFocus = remember { FocusRequester() }
    val productFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showMessage(text: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(text)
        }
    }

    fun resetProductForm() {
        product = ""
        salesQty = ""
        adjustmentPercent = ""
        editingIndex = -1
        showProductErrors = false
    }

    fun addOrUpdateProduct() {
        if (product.isBlank() || sales == null || percent == null) {
            showProductErrors = true
            return
        }

        val item = AdjustmentProduct(
            productName = product.trim(),
            salesQty = sales,
            adjustmentPercent = percent,
            adjustmentQty = calculateAdjustmentQty(sales, percent)
        )

        if (editingIndex == -1) addedProducts.add(item) else addedProducts[editingIndex] = item

        resetProductForm()
        focusManager.clearFocus()
    }

    fun saveDraft() {
        val productNotAdded =
            product.isNotBlank() || salesQty.isNotBlank() || adjustmentPercent.isNotBlank()

        when {
            chemist.isBlank() -> {
                showClaimErrors = true
                chemistFocus.requestFocus()
                showMessage("Enter the chemist")
            }

            productNotAdded -> {
                productFocus.requestFocus()
                showMessage(
                    if (editingIndex == -1) "Add this product first, or clear its fields"
                    else "Update this product first, or cancel the edit"
                )
            }

            addedProducts.isEmpty() -> {
                productFocus.requestFocus()
                showMessage("Add at least one product")
            }

            else -> viewModel.saveDraft(
                adjustment = AdjustmentEntity(
                    id = savedId,
                    adjustmentNo = savedNo,
                    adjustmentDate = adjustmentDate,
                    hqName = territory,
                    hqCode = territory,
                    stockist = stockist,
                    chemist = chemist.trim(),
                    invoiceNo = invoiceNo.trim(),
                    invoiceDay = invoiceDate.dayOfMonth,
                    invoiceMonth = invoiceDate.monthValue,
                    invoiceYear = invoiceDate.year,
                    invoiceImage = "",
                    status = "DRAFT"
                ),
                products = addedProducts.map { item ->
                    AdjustmentProductEntity(
                        adjustmentNo = savedNo,
                        productName = item.productName,
                        salesQty = item.salesQty,
                        adjustmentPercent = item.adjustmentPercent,
                        adjustmentQty = item.adjustmentQty
                    )
                }
            )
        }
    }

    LaunchedEffect(viewModel.saveResult) {
        val result = viewModel.saveResult ?: return@LaunchedEffect
        val saved = result.saved
        if (saved != null) {
            savedId = saved.id
            savedNo = saved.adjustmentNo
            showMessage("Draft saved as ${saved.adjustmentNo}")
        } else {
            showMessage("Could not save the draft. Please try again.")
        }
        viewModel.saveResultShown()
    }

    // Stay until a running save has been recorded here, or the next claim would pick up its number
    fun leave() {
        if (!viewModel.saving && viewModel.saveResult == null) onBack()
    }

    BackHandler { leave() }

    AppScreen(
        title = "Claim entry",
        onBack = { leave() },
        snackbarHostState = snackbar,
        bottomBar = {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${addedProducts.sumOf { it.adjustmentQty.toLong() }}",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Total adj. qty",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = { saveDraft() },
                enabled = !viewModel.saving
            ) {
                Text(if (viewModel.saving) "Saving…" else "Save draft")
            }
        }
    ) {

        Section {
            DetailRow("Adjustment no.", savedNo.ifBlank { "Given when saved" })
            DetailRow("Territory", territory)
            DetailRow("Stockist", stockist)
        }

        Section(title = "Invoice") {

            FormField(
                value = chemist,
                onValueChange = { chemist = it },
                label = "Chemist",
                error = if (showClaimErrors && chemist.isBlank()) "Enter the chemist" else null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.focusRequester(chemistFocus)
            )

            FormField(
                value = invoiceNo,
                onValueChange = { invoiceNo = it },
                label = "Invoice no. (optional)",
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Done
                )
            )

            InvoiceDateButton(
                date = invoiceDate,
                onDateChange = { invoiceDay = it.toEpochDay() }
            )
        }

        Section(title = if (editingIndex == -1) "Add a product" else "Edit product") {

            FormField(
                value = product,
                onValueChange = { product = it },
                label = "Product name",
                error = if (showProductErrors && product.isBlank()) "Enter the product" else null,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.focusRequester(productFocus)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

                FormField(
                    value = salesQty,
                    onValueChange = { salesQty = it },
                    label = "Sales qty",
                    error = when {
                        sales != null -> null
                        salesQty.isNotBlank() -> "Whole number above 0"
                        showProductErrors -> "Enter the quantity"
                        else -> null
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.weight(1f)
                )

                FormField(
                    value = adjustmentPercent,
                    onValueChange = { adjustmentPercent = it },
                    label = "Adj. %",
                    error = when {
                        percent != null -> null
                        adjustmentPercent.isNotBlank() -> "Above 0, up to 100"
                        showProductErrors -> "Enter the %"
                        else -> null
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            DetailRow(
                label = "Adjustment qty",
                value = if (sales != null && percent != null)
                    calculateAdjustmentQty(sales, percent).toString()
                else
                    "–"
            )

            FilledTonalButton(
                onClick = { addOrUpdateProduct() },
                modifier = Modifier.fillMaxWidth()
            ) {
                if (editingIndex == -1) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                }
                Text(if (editingIndex == -1) "Add product" else "Update product")
            }

            if (editingIndex != -1) {
                TextButton(
                    onClick = { resetProductForm() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel edit")
                }
            }
        }

        Section(
            title = if (addedProducts.isEmpty()) "Products" else "Products (${addedProducts.size})"
        ) {

            if (addedProducts.isEmpty()) {
                Text(
                    text = "Products you add will be listed here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            addedProducts.forEachIndexed { index, item ->

                if (index > 0) HorizontalDivider()

                ProductRow(
                    item = item,
                    onEdit = {
                        product = item.productName
                        salesQty = item.salesQty.toString()
                        adjustmentPercent = formatPercent(item.adjustmentPercent)
                        editingIndex = index
                        showProductErrors = false
                        productFocus.requestFocus()
                    },
                    onDelete = { deleteIndex = index }
                )
            }
        }

        UpcomingSection(
            R.drawable.ic_add_a_photo to "Attach invoice photo",
            R.drawable.ic_send to "Submit claim"
        )
    }

    val productToDelete = addedProducts.getOrNull(deleteIndex)

    if (productToDelete != null) {

        AlertDialog(
            onDismissRequest = { deleteIndex = -1 },
            title = { Text("Delete product?") },
            text = { Text("${productToDelete.productName} will be removed from this claim.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        addedProducts.removeAt(deleteIndex)

                        if (editingIndex == deleteIndex) {
                            resetProductForm()
                        } else if (editingIndex > deleteIndex) {
                            // The product being edited moved up one place
                            editingIndex--
                        }

                        deleteIndex = -1
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteIndex = -1 }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProductRow(
    item: AdjustmentProduct,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column {

        // On its own line so long medicine names are not broken up
        Text(
            text = item.productName,
            style = MaterialTheme.typography.titleSmall
        )

        Row(verticalAlignment = Alignment.CenterVertically) {

            Text(
                text = "${item.salesQty} sold at ${formatPercent(item.adjustmentPercent)}%",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )

            Column(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .semantics(mergeDescendants = true) {},
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = item.adjustmentQty.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.End
                )
                Text(
                    text = "adj. qty",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onEdit) {
                Icon(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = "Edit ${item.productName}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = "Delete ${item.productName}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InvoiceDateButton(
    date: LocalDate,
    onDateChange: (LocalDate) -> Unit
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }

    OutlinedButton(
        onClick = { showPicker = true },
        shape = MaterialTheme.shapes.extraSmall,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Invoice date",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = date.format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_calendar_today),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (showPicker) {

        // The picker works in UTC milliseconds
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.toEpochDay() * MILLIS_PER_DAY
        )

        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let {
                            onDateChange(LocalDate.ofEpochDay(Math.floorDiv(it, MILLIS_PER_DAY)))
                        }
                        showPicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

private const val MILLIS_PER_DAY = 86_400_000L
