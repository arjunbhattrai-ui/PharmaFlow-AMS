package com.pharmaflow.ams.adjustment

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Calendar
import com.pharmaflow.ams.viewmodel.AdjustmentViewModel
import com.pharmaflow.ams.data.entity.AdjustmentEntity
import com.pharmaflow.ams.data.entity.AdjustmentProductEntity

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
    var product by rememberSaveable { mutableStateOf("") }
    var salesQty by rememberSaveable { mutableStateOf("") }
    var adjustmentPercent by rememberSaveable { mutableStateOf("") }

    val addedProducts = rememberSaveable(saver = productListSaver) {
        mutableStateListOf<AdjustmentProduct>()
    }
    var editingIndex by rememberSaveable {
        mutableStateOf(-1)
    }
    var showDeleteDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var deleteIndex by rememberSaveable {
        mutableStateOf(-1)
    }
    var invoiceAttached by rememberSaveable {
        mutableStateOf(false)
    }
    val calendar = Calendar.getInstance()

    var invoiceDay by rememberSaveable {
        mutableStateOf(calendar.get(Calendar.DAY_OF_MONTH).toString())
    }

    var invoiceMonth by rememberSaveable {
        mutableStateOf((calendar.get(Calendar.MONTH) + 1).toString())
    }

    var invoiceYear by rememberSaveable {
        mutableStateOf(calendar.get(Calendar.YEAR).toString())
    }

    // Filled in after the first save, so saving again updates the same claim
    var savedId by rememberSaveable { mutableStateOf(0) }
    var savedNo by rememberSaveable { mutableStateOf("") }

    val sales = parseSalesQty(salesQty)
    val percent = parseAdjustmentPercent(adjustmentPercent)
    val adjustmentQty =
        if (sales != null && percent != null) calculateAdjustmentQty(sales, percent) else 0

    val context = LocalContext.current
    fun showMessage(text: String) =
        Toast.makeText(context, text, Toast.LENGTH_LONG).show()

    fun clearProductFields() {
        product = ""
        salesQty = ""
        adjustmentPercent = ""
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
    BackHandler {
        if (!viewModel.saving && viewModel.saveResult == null) onBack()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = 12.dp
            )
    ) {

        Text(
            text = "Claim Entry",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = chemist,
            onValueChange = { chemist = it },
            label = { Text("Chemist") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Invoice Date",
            style = MaterialTheme.typography.titleSmall
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            OutlinedTextField(
                value = invoiceDay,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                onValueChange = { invoiceDay = it },
                label = { Text("Day") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            OutlinedTextField(
                value = invoiceMonth,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                onValueChange = { invoiceMonth = it },
                label = { Text("Month") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            OutlinedTextField(
                value = invoiceYear,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                onValueChange = { invoiceYear = it },
                label = { Text("Year") },
                modifier = Modifier.weight(1.3f),
                singleLine = true
            )

        }

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = invoiceNo,
            onValueChange = { invoiceNo = it },
            label = { Text("Invoice No.") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Product",
            style = MaterialTheme.typography.titleSmall
        )

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedTextField(
            value = product,
            onValueChange = { product = it },
            label = { Text("Select Product") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            OutlinedTextField(
                value = salesQty,
                isError = salesQty.isNotBlank() && sales == null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                onValueChange = { salesQty = it },
                label = { Text("Sales") },
                modifier = Modifier.weight(1.3f),
                singleLine = true
            )

            OutlinedTextField(
                value = adjustmentPercent,
                isError = adjustmentPercent.isNotBlank() && percent == null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                onValueChange = { adjustmentPercent = it },
                label = { Text("Adj %") },
                modifier = Modifier.weight(0.9f),
                singleLine = true
            )

            OutlinedTextField(
                value = adjustmentQty.toString(),
                onValueChange = {},
                enabled = false,
                label = { Text("Adj Qty") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {

                if (product.isBlank()) {
                    showMessage("Enter a product.")
                } else if (sales == null) {
                    showMessage("Sales must be a whole number above 0.")
                } else if (percent == null) {
                    showMessage("Adj % must be above 0 and not more than 100.")
                } else {

                    val item = AdjustmentProduct(
                        productName = product.trim(),
                        salesQty = sales,
                        adjustmentPercent = percent,
                        adjustmentQty = adjustmentQty
                    )

                    if (editingIndex == -1) {

                        addedProducts.add(item)

                    } else {

                        addedProducts[editingIndex] = item
                        editingIndex = -1

                    }

                    clearProductFields()

                }

            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                if (editingIndex == -1)
                    "+ Add Product"
                else
                    "✔ Update Product"
            )

        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
                text = "Added Products",
        style = MaterialTheme.typography.titleSmall
        )

        Spacer(modifier = Modifier.height(6.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(12.dp)
            ) {

                if (addedProducts.isEmpty()) {

                    Text("No products added yet.")

                } else {

                    addedProducts.forEachIndexed { index, item ->

                        Text(
                            text = "${index + 1}. ${item.productName}"
                        )

                        Text(
                            text = "Sales Qty : ${item.salesQty}"
                        )

                        Text(
                            text = "Adj % : ${item.adjustmentPercent}"
                        )

                        Text(
                            text = "Adj Qty : ${item.adjustmentQty}"
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            OutlinedButton(
                                onClick = {

                                    product = item.productName
                                    salesQty = item.salesQty.toString()
                                    adjustmentPercent = item.adjustmentPercent.toString()

                                    editingIndex = index

                                }
                            ) {

                                Text("✏ Edit")

                            }

                            Button(
                                onClick = {

                                    deleteIndex = index
                                    showDeleteDialog = true

                                }
                            ) {

                                Text("🗑 Delete")

                            }

                        }
                        if (index != addedProducts.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }

                }

            }

        }

        Spacer(modifier = Modifier.height(10.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Summary",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Adjustment No. : ${savedNo.ifBlank { "Given when saved" }}"
        )

        Text(
            text = "Total Products : ${addedProducts.size}"
        )

        Text(
            text = if (invoiceAttached)
                "Invoice Attached : Yes ✓"
            else
                "Invoice Attached : No ✗"
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("📷 Upload Invoice")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            enabled = !viewModel.saving,
            onClick = {

                val problem = when {
                    chemist.isBlank() -> "Enter the chemist."
                    !isValidDate(invoiceDay, invoiceMonth, invoiceYear) ->
                        "Enter a valid invoice date."
                    addedProducts.isEmpty() -> "Add at least one product."
                    else -> null
                }

                if (problem != null) {
                    showMessage(problem)
                    return@Button
                }

                val adjustment = AdjustmentEntity(
                    id = savedId,
                    adjustmentNo = savedNo,
                    adjustmentDate = adjustmentDate,
                    hqName = territory,
                    hqCode = territory,
                    stockist = stockist,
                    chemist = chemist.trim(),
                    invoiceNo = invoiceNo.trim(),
                    invoiceDay = invoiceDay.trim().toInt(),
                    invoiceMonth = invoiceMonth.trim().toInt(),
                    invoiceYear = invoiceYear.trim().toInt(),
                    invoiceImage = if (invoiceAttached) "Attached" else "",
                    status = "DRAFT"
                )

                val products = addedProducts.map { item ->

                    AdjustmentProductEntity(
                        adjustmentNo = savedNo,
                        productName = item.productName,
                        salesQty = item.salesQty,
                        adjustmentPercent = item.adjustmentPercent,
                        adjustmentQty = item.adjustmentQty
                    )
                }

                viewModel.saveDraft(
                    adjustment = adjustment,
                    products = products
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Draft")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit")
        }

        Spacer(modifier = Modifier.height(8.dp))

    }
    if (showDeleteDialog) {

        AlertDialog(

            onDismissRequest = {
                showDeleteDialog = false
            },

            title = {
                Text("Delete Product")
            },

            text = {
                Text("Are you sure you want to delete this product?")
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        if (deleteIndex >= 0) {

                            addedProducts.removeAt(deleteIndex)

                            if (editingIndex == deleteIndex) {
                                editingIndex = -1
                                clearProductFields()
                            } else if (editingIndex > deleteIndex) {
                                // The product being edited moved up one place
                                editingIndex--
                            }

                        }

                        showDeleteDialog = false

                    }

                ) {

                    Text("Delete")

                }

            },

            dismissButton = {

                TextButton(

                    onClick = {

                        showDeleteDialog = false

                    }

                ) {

                    Text("Cancel")

                }

            }

        )

    }
}