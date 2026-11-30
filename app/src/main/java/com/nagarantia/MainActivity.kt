package com.nagarantia

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.nagarantia.ui.theme.NaGarantiaTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nagarantia.notify.ExpiryWorker
import com.nagarantia.ui.AddScreen
import com.nagarantia.ui.ListScreen
import com.nagarantia.ui.WarrantyViewModel

class MainActivity : ComponentActivity() {

    private val askNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        ExpiryWorker.schedule(this)

        setContent {
            NaGarantiaTheme {
                Surface {
                    val vm: WarrantyViewModel = viewModel()
                    var adding by rememberSaveable { mutableStateOf(false) }
                    if (adding) {
                        AddScreen(vm = vm, onDone = { adding = false })
                    } else {
                        ListScreen(vm = vm, onAdd = { adding = true })
                    }
                }
            }
        }
    }
}
