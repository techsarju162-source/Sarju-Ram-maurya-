package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.data.local.ProductEntity
import java.io.File

object WhatsAppShareHelper {

    fun shareProductOnWhatsApp(
        context: Context,
        product: ProductEntity,
        resellerMarginInr: Int = 0
    ): String {
        val finalCustomerPrice = product.sellingPrice + resellerMarginInr.coerceAtLeast(0)
        val imageLinkLine = when {
            product.imageUri.startsWith("http://") || product.imageUri.startsWith("https://") ->
                "Image Link: ${product.imageUri}"
            else ->
                "Image Ref: https://mvshealthcare.in/catalog/${product.id}"
        }

        val message = buildString {
            appendLine("*${product.title}*")
            appendLine("Category: ${product.category}")
            appendLine()
            appendLine("Special Price: *${formatInr(finalCustomerPrice)}* (MRP ${formatInr(product.mrp)} • ${product.discountPercent}% OFF)")
            if (resellerMarginInr > 0) {
                appendLine("(Includes wholesale reseller offer)")
            }
            if (product.freeDelivery) {
                appendLine("FREE Home Delivery Available")
            }
            if (product.verifiedMedical) {
                appendLine("Verified Medical Grade Quality • Rated ${product.rating}★")
            }
            appendLine()
            appendLine(product.description.take(160).trim())
            appendLine()
            appendLine(imageLinkLine)
            append("Reply to order now via MVS Healthcare!")
        }

        val sharedImageUri = resolveShareableImageUri(context, product)

        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, message)
            if (sharedImageUri != null) {
                type = "image/*"
                putExtra(Intent.EXTRA_STREAM, sharedImageUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                type = "text/plain"
            }
        }

        val whatsappIntent = Intent(baseIntent).apply {
            setPackage("com.whatsapp")
        }

        val started = runCatching {
            if (whatsappIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(whatsappIntent)
            } else {
                val chooser = Intent.createChooser(baseIntent, "Share product via WhatsApp or Apps")
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooser)
            }
        }.isSuccess

        return if (started) {
            if (resellerMarginInr > 0) {
                "Sharing with +${formatInr(resellerMarginInr)} margin (${formatInr(finalCustomerPrice)})"
            } else {
                "Opening WhatsApp share sheet..."
            }
        } else {
            "Unable to open share sheet on this device"
        }
    }

    private fun resolveShareableImageUri(context: Context, product: ProductEntity): Uri? {
        return runCatching {
            val cacheDir = File(context.cacheDir, "shared_images").apply { mkdirs() }
            val outFile = File(cacheDir, "${product.id}_share.png")

            val drawableName = resolveProductDrawableName(product.imageUri)
            if (drawableName != null) {
                val resId = context.resources.getIdentifier(drawableName, "drawable", context.packageName)
                if (resId != 0) {
                    val drawable = ContextCompat.getDrawable(context, resId) ?: return null
                    val bitmap = Bitmap.createBitmap(480, 480, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bitmap)
                    drawable.setBounds(0, 0, canvas.width, canvas.height)
                    drawable.draw(canvas)
                    outFile.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 95, it) }
                    return FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        outFile
                    )
                }
            } else if (product.imageUri.startsWith("file://")) {
                val sourceFile = File(Uri.parse(product.imageUri).path ?: return null)
                if (sourceFile.exists()) {
                    sourceFile.copyTo(outFile, overwrite = true)
                    return FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        outFile
                    )
                }
            }
            null
        }.getOrNull()
    }
}
