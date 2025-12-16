//package com.neo.neocall
//
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Modifier
//import androidx.navigation.compose.NavHost
//import androidx.navigation.compose.composable
//import androidx.navigation.compose.rememberNavController
//
//@Composable
//fun AppNavigation() {
//  val navController = rememberNavController()
//
//  NavHost(
//    navController = navController,
//    startDestination = Routes.HOME,
//    modifier = Modifier.fillMaxSize()
//  ) {
//    composable(Routes.HOME) {
//      HomeScreen(
//        onNavigateToVideoCall = { navController.navigate(Routes.VIDEO_CALL) },
//        onNavigateToVoiceCall = { navController.navigate(Routes.VOICE_CALL) },
//        onNavigateToSettingCall = { navController.navigate(Routes.SETTING_CALL) },
//      )
//    }
//    composable(Routes.VIDEO_CALL) {
//      VideoCallScreen(onBack = { navController.popBackStack() })
//    }
//    composable(Routes.VOICE_CALL) {
//      VoiceCallScreen(onBack = { navController.popBackStack() })
//    }
//    composable(Routes.SETTING_CALL) {
//      SettingScreen(onBack = { navController.popBackStack() })
//    }
//  }
//}