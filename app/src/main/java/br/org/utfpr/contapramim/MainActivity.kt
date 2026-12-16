package br.org.utfpr.contapramim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import br.org.utfpr.contapramim.data.db.DatabaseHandler
import br.org.utfpr.contapramim.ui.navigation.ContaPraMimNavHost
import br.org.utfpr.contapramim.ui.theme.ContaPraMimTheme
import br.org.utfpr.contapramim.ui.viewmodel.ContaPraMimViewModel
import br.org.utfpr.contapramim.ui.viewmodel.ContaPraMimViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ContaPraMimTheme {
                val context = LocalContext.current
                val viewModel: ContaPraMimViewModel = viewModel(
                    factory = ContaPraMimViewModelFactory(
                        dataSource = DatabaseHandler.getInstance(context)
                    )
                )
                ContaPraMimNavHost(viewModel = viewModel)
            }
        }
    }
}
