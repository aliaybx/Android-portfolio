package com.cinemamanager.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.cinemamanager.ui.rooms.AddEditRoomScreen
import com.cinemamanager.ui.rooms.RoomListScreen
import com.cinemamanager.ui.screenings.AddEditScreeningScreen
import com.cinemamanager.ui.screenings.ScreeningListScreen
import com.cinemamanager.ui.seating.SeatsScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Routes.ROOMS) {
        composable(Routes.ROOMS) {
            RoomListScreen(
                onAddRoom = { navController.navigate(Routes.addRoom()) },
                onEditRoom = { roomId -> navController.navigate(Routes.addRoom(roomId)) },
                onScreenings = { navController.navigate(Routes.SCREENINGS) }
            )
        }
        composable(
            route = Routes.ADD_ROOM,
            arguments = listOf(navArgument("roomId") {
                type = NavType.LongType
                defaultValue = -1L
            })
        ) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getLong("roomId") ?: -1L
            AddEditRoomScreen(
                roomId = if (roomId == -1L) null else roomId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SCREENINGS) {
            ScreeningListScreen(
                onAddScreening = { navController.navigate(Routes.addScreening()) },
                onEditScreening = { screeningId -> navController.navigate(Routes.addScreening(screeningId)) },
                onSeats = { screeningId -> navController.navigate(Routes.seats(screeningId)) },
                onRooms = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.ADD_SCREENING,
            arguments = listOf(navArgument("screeningId") {
                type = NavType.LongType
                defaultValue = -1L
            })
        ) { backStackEntry ->
            val screeningId = backStackEntry.arguments?.getLong("screeningId") ?: -1L
            AddEditScreeningScreen(
                screeningId = if (screeningId == -1L) null else screeningId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.SEATS,
            arguments = listOf(navArgument("screeningId") { type = NavType.LongType })
        ) { backStackEntry ->
            val screeningId = backStackEntry.arguments?.getLong("screeningId") ?: return@composable
            SeatsScreen(
                screeningId = screeningId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
