package com.sahyadrisiri.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sahyadrisiri.app.ui.map.HealthMapScreen
import com.sahyadrisiri.app.ui.report.ReportScreen
import com.sahyadrisiri.app.ui.trend.StreamTrendScreen
import com.sahyadrisiri.app.ui.wiki.WikiScreen

object Routes {
    const val MAP = "map"
    const val REPORT = "report?streamId={streamId}&streamName={streamName}&lat={lat}&lng={lng}"
    const val WIKI = "wiki"
    const val TREND = "trend/{streamId}/{streamName}"

    fun reportRoute(streamId: String, streamName: String, lat: Double, lng: Double): String =
        "report?streamId=$streamId&streamName=${java.net.URLEncoder.encode(streamName, "UTF-8")}&lat=$lat&lng=$lng"

    fun trendRoute(streamId: String, streamName: String): String =
        "trend/$streamId/${java.net.URLEncoder.encode(streamName, "UTF-8")}"
}

@Composable
fun SahyadriNavGraph() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.MAP) {
        composable(Routes.MAP) {
            MainTabScreen(
                onReportClick = { streamId, streamName, lat, lng ->
                    if (streamId.isNotEmpty()) {
                        navController.navigate(Routes.reportRoute(streamId, streamName, lat, lng))
                    } else {
                        navController.navigate("report?streamId=&streamName=&lat=0.0&lng=0.0")
                    }
                },
                onWikiClick = { navController.navigate(Routes.WIKI) },
                onTrendClick = { streamId, streamName ->
                    navController.navigate(Routes.trendRoute(streamId, streamName))
                }
            )
        }
        composable(
            route = Routes.REPORT,
            arguments = listOf(
                navArgument("streamId") { type = NavType.StringType; nullable = true; defaultValue = "" },
                navArgument("streamName") { type = NavType.StringType; nullable = true; defaultValue = "" },
                navArgument("lat") { type = NavType.StringType; nullable = true; defaultValue = "0.0" },
                navArgument("lng") { type = NavType.StringType; nullable = true; defaultValue = "0.0" }
            )
        ) {
            ReportScreen(onSubmitSuccess = { navController.popBackStack() })
        }
        composable(Routes.WIKI) {
            WikiScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.TREND,
            arguments = listOf(
                navArgument("streamId") { type = NavType.StringType },
                navArgument("streamName") { type = NavType.StringType; defaultValue = "" }
            )
        ) {
            StreamTrendScreen(onBack = { navController.popBackStack() })
        }
    }
}
