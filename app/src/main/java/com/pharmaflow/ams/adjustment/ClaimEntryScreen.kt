package com.pharmaflow.ams.adjustment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Calendar
import com.pharmaflow.ams.viewmodel.AdjustmentViewModel
import com.pharmaflow.ams.data.entity.AdjustmentEntity
import com.pharmaflow.ams.data.entity.AdjustmentProductEntity
@Composable
fun ClaimEntryScreen(
    viewModel: AdjustmentViewModel,
    adjustmentNo: String,
    adjustmentDate: String,
    territory: String,
    stockist: String
) {

    var chemist by remember { mutableStateOf("") }
    var invoiceNo by remember { mutableStateOf("") }
    var product by remember { mutableStateOf("") }
    var salesQty by remember { mutableStateOf("") }
    var adjustmentPercent by remember { mutableStateOf("") }

    val addedProducts = remember {
        mutableStateListOf<AdjustmentProduct>()
    }
    var editingIndex by remember {
        mutableStateOf(-1)
    }
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    var deleteIndex by remember {
        mutableStateOf(-1)
    }
    var invoiceAttached by remember {
        mutableStateOf(false)
    }
    val calendar = Calendar.getInstance()

    var invoiceDay by remember {
        mutableStateOf(calendar.get(Calendar.DAY_OF_MONTH).toString())
    }

    var invoiceMonth by remember {
        mutableStateOf((calendar.get(Calendar.MONTH) + 1).toString())
    }

    var invoiceYear by remember {
        mutableStateOf(calendar.get(Calendar.YEAR).toString())
    }

    fun adjustmentQty(): Int {

        val sales = salesQty.toIntOrNull() ?: 0
        val percent = adjustmentPercent.toDoubleOrNull() ?: 0.0

        return ((sales * percent) / 100).toInt()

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
                onValueChange = { invoiceDay = it },
                label = { Text("Day") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            OutlinedTextField(
                value = invoiceMonth,
                onValueChange = { invoiceMonth = it },
                label = { Text("Month") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            OutlinedTextField(
                value = invoiceYear,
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
                onValueChange = { salesQty = it },
                label = { Text("Sales") },
                modifier = Modifier.weight(1.3f),
                singleLine = true
            )

            OutlinedTextField(
                value = adjustmentPercent,
                onValueChange = { adjustmentPercent = it },
                label = { Text("Adj %") },
                modifier = Modifier.weight(0.9f),
                singleLine = true
            )

            OutlinedTextField(
                value = adjustmentQty().toString(),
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

                if (
                    product.isNotBlank() &&
                    salesQty.isNotBlank() &&
                    adjustmentPercent.isNotBlank()
                ) {

                    val item = AdjustmentProduct(
                        productName = product,
                        salesQty = salesQty.toInt(),
                        adjustmentPercent = adjustmentPercent.toDouble(),
                        adjustmentQty = adjustmentQty()
                    )

                    if (editingIndex == -1) {

                        addedProducts.add(item)

                    } else {

                        addedProducts[editingIndex] = item
                        editingIndex = -1

                    }

                    product = ""
                    salesQty = ""
                    adjustmentPercent = ""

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
            onClick = {

                val adjustment = AdjustmentEntity(
                    adjustmentNo = adjustmentNo,
                    adjustmentDate = adjustmentDate,
                    hqName = territory,
                    hqCode = territory,
                    stockist = stockist,
                    chemist = chemist,
                    invoiceNo = invoiceNo,
                    invoiceDay = invoiceDay.toIntOrNull() ?: 0,
                    invoiceMonth = invoiceMonth.toIntOrNull() ?: 0,
                    invoiceYear = invoiceYear.toIntOrNull() ?: 0,
                    invoiceImage = if (invoiceAttached) "Attached" else "",
                    status = "DRAFT"
                )

                val products = addedProducts.map { item ->

                    AdjustmentProductEntity(
                        adjustmentNo = adjustmentNo,
                        productName = item.productName,
                        salesQty = item.salesQty,
                        adjustmentPercent = item.adjustmentPercent,
                        adjustmentQty = item.adjustmentQty
                    )
                }

                viewModel.saveAdjustment(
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