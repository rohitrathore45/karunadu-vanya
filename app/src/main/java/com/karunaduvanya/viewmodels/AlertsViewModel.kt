package com.karunaduvanya.viewmodels

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.lifecycle.AndroidViewModel
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.karunaduvanya.data.AlertModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AlertsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = FirebaseFirestore.getInstance()
    private val appContext = application.applicationContext

    private val _alerts = MutableStateFlow<List<AlertModel>>(emptyList())
    val alerts: StateFlow<List<AlertModel>> = _alerts

    private var isFirstLoad = true

    init {
        createNotificationChannel()
        listenForAlerts()
    }

    private fun listenForAlerts() {
        db.collection("alerts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val alertList = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(AlertModel::class.java)?.copy(id = doc.id)
                    }
                    _alerts.value = alertList

                    // Check for newly added documents and fire a notification
                    if (!isFirstLoad) {
                        for (dc in snapshot.documentChanges) {
                            if (dc.type == DocumentChange.Type.ADDED) {
                                val newAlert = dc.document.toObject(AlertModel::class.java)
                                sendNotification(newAlert)
                            }
                        }
                    } else {
                        isFirstLoad = false
                    }
                }
            }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Wildlife Alerts"
            val descriptionText = "Notifications for wild animal sightings nearby"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("ALERTS_CHANNEL", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun sendNotification(alert: AlertModel) {
        val builder = NotificationCompat.Builder(appContext, "ALERTS_CHANNEL")
            .setSmallIcon(android.R.drawable.ic_dialog_alert) // Built-in android alert icon
            .setContentTitle("Wildlife Alert: ${alert.animal}")
            .setContentText("A ${alert.animal} was reported ${alert.distance}.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val notificationManager: NotificationManager =
            appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // Use a unique ID for each alert so they don't overwrite each other
        notificationManager.notify(alert.timestamp.toInt(), builder.build())
    }
}
