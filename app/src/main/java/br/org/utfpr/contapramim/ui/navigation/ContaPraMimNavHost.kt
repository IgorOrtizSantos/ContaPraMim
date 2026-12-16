package br.org.utfpr.contapramim.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import br.org.utfpr.contapramim.ui.screens.CadastroPessoasScreen
import br.org.utfpr.contapramim.ui.screens.LancarDespesasScreen
import br.org.utfpr.contapramim.ui.screens.MenuPrincipalScreen
import br.org.utfpr.contapramim.ui.screens.RatearContaScreen
import br.org.utfpr.contapramim.ui.viewmodel.ContaPraMimViewModel

@Composable
fun ContaPraMimNavHost(
    viewModel: ContaPraMimViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.MENU,
        modifier = modifier,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -fullWidth / 3 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(200))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> -fullWidth / 3 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(200))
        }
    ) {
        composable(AppRoutes.MENU) {
            MenuPrincipalScreen(
                onCadastroPessoasClick = {
                    viewModel.recarregarDados()
                    navController.navigate(AppRoutes.CADASTRO_PESSOAS)
                },
                onLancarDespesasClick = {
                    viewModel.recarregarDados()
                    navController.navigate(AppRoutes.LANCAR_DESPESAS)
                },
                onRatearContaClick = {
                    viewModel.recarregarDados()
                    navController.navigate(AppRoutes.RATEAR_CONTA)
                },
                quantidadePessoas = viewModel.pessoasParaRatear.size,
                quantidadeDespesas = viewModel.despesas.size
            )
        }

        composable(AppRoutes.CADASTRO_PESSOAS) {
            CadastroPessoasScreen(
                viewModel = viewModel,
                onVoltarClick = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.LANCAR_DESPESAS) {
            LancarDespesasScreen(
                viewModel = viewModel,
                onVoltarClick = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.RATEAR_CONTA) {
            RatearContaScreen(
                viewModel = viewModel,
                onVoltarClick = { navController.popBackStack() }
            )
        }
    }
}
