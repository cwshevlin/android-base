package studio.jellyontoast.androidbase.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import studio.jellyontoast.androidbase.feature.posts.ui.PostDetailScreen
import studio.jellyontoast.androidbase.feature.posts.ui.PostListScreen

object Routes {
    const val POST_LIST = "posts"
    const val POST_DETAIL = "posts/{postId}"

    fun postDetail(postId: Long) = "posts/$postId"
}

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.POST_LIST) {
        composable(Routes.POST_LIST) {
            PostListScreen(
                onPostClick = { postId -> navController.navigate(Routes.postDetail(postId)) },
            )
        }
        composable(
            route = Routes.POST_DETAIL,
            arguments = listOf(navArgument("postId") { type = NavType.LongType }),
        ) {
            PostDetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
