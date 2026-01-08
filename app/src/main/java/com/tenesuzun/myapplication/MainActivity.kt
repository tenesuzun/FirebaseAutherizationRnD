package com.tenesuzun.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.tenesuzun.myapplication.data.login.FacebookLoginHelper
import com.tenesuzun.myapplication.ui.navigation.AppNavGraph
import com.tenesuzun.myapplication.ui.screen.login.LoginScreen
import com.tenesuzun.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    innerPadding.calculateTopPadding() // error vermesin diye

                    AppNavGraph(navController = navController)
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val handled = FacebookLoginHelper.onActivityResult(requestCode, resultCode, data)
        Log.d("FB", "onActivityResult rc=$requestCode res=$resultCode handled=$handled data=$data")
        if (!handled) {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

}