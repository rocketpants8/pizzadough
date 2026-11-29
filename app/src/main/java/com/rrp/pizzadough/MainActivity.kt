package com.rrp.pizzadough

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rrp.pizzadough.calculator.RecipeFileResult
import com.rrp.pizzadough.ui.DoughScreen
import com.rrp.pizzadough.ui.theme.PizzaDoughTheme
import com.rrp.pizzadough.ui.UpdateDialogState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private val incomingRecipes = Channel<Uri>(capacity = Channel.BUFFERED)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            RecipeSharing.uriFrom(intent)?.let { incomingRecipes.trySend(it) }
        }
        val store = RecipeStore(applicationContext)
        setContent {
            PizzaDoughTheme {
                val vm: DoughViewModel = viewModel(factory = DoughViewModel.factory(store))
                val state by vm.uiState.collectAsStateWithLifecycle()
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                var notice by remember { mutableStateOf<String?>(null) }
                var updateCheck by remember { mutableStateOf<UpdateDialogState>(UpdateDialogState.Hidden) }
                var checkGeneration by remember { mutableIntStateOf(0) }

                LaunchedEffect(Unit) {
                    for (uri in incomingRecipes) {
                        val result = withContext(Dispatchers.IO) { RecipeSharing.read(context, uri) }
                        when (result) {
                            is RecipeFileResult.Success -> {
                                vm.importRecipe(result.recipe)
                                notice = "Recipe imported"
                            }
                            is RecipeFileResult.Failure -> notice = result.message
                        }
                    }
                }

                DoughScreen(
                    state = state,
                    onUpdate = vm::update,
                    onReset = vm::resetDefaults,
                    onShare = {
                        if (state.errors.isNotEmpty()) {
                            notice = "Fix the recipe before sharing."
                        } else {
                            RecipeSharing.share(context, state.recipe)
                        }
                    },
                    onCheckForUpdates = {
                        val generation = checkGeneration + 1
                        checkGeneration = generation
                        updateCheck = UpdateDialogState.Checking
                        scope.launch {
                            val outcome = withContext(Dispatchers.IO) {
                                GitHubUpdates.check(BuildConfig.VERSION_NAME)
                            }
                            if (checkGeneration == generation) {
                                updateCheck = UpdateDialogState.Result(
                                    message = outcome.message,
                                    pageUrl = outcome.pageUrl,
                                )
                            }
                        }
                    },
                    notice = notice,
                    onNoticeShown = { notice = null },
                    updateCheck = updateCheck,
                    onDismissUpdateCheck = {
                        checkGeneration += 1
                        updateCheck = UpdateDialogState.Hidden
                    },
                    onOpenRelease = { url ->
                        updateCheck = UpdateDialogState.Hidden
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        } catch (_: ActivityNotFoundException) {
                            notice = "Couldn't open the release page."
                        }
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        RecipeSharing.uriFrom(intent)?.let { incomingRecipes.trySend(it) }
    }
}
