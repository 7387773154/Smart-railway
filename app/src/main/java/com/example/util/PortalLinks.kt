package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object PortalLinks {
    const val IRCTC_BOOKING_URL = "https://www.irctc.co.in/nget/train-search"
    const val OFFICIAL_PNR_URL = "https://www.indianrail.gov.in/enquiry/PNR/PnrEnquiry.html"
    const val OFFICIAL_NTES_LIVE_URL = "https://enquiry.indianrail.gov.in/mntes/"
    const val RAIL_MADAD_URL = "https://railmadad.indianrailways.gov.in/"

    fun openExternalUrl(context: Context, url: String, fallbackErrorMessage: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, fallbackErrorMessage, Toast.LENGTH_LONG).show()
        }
    }

    fun shareText(context: Context, title: String, body: String) {
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, body)
            }
            val chooser = Intent.createChooser(sendIntent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: Exception) {
            Toast.makeText(context, title, Toast.LENGTH_SHORT).show()
        }
    }

    const val RAILWAY_HELPLINE_139 = "139"
    const val RPF_HELPLINE_182 = "182"

    fun dialNumber(context: Context, phoneNumber: String, fallbackErrorMessage: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, fallbackErrorMessage, Toast.LENGTH_SHORT).show()
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String, toastMessage: String) {
        val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
    }
}
