package net.azarquiel.signstraficosh

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun MainScreen(viewModel: MainViewModel) {
    Scaffold(
        topBar = { CustomTopBar() },
        content = { padding ->
            CustomContent(padding, viewModel)
        }
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTopBar() {
    TopAppBar(
        title = { Text(text = "Title") },
        colors = topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.background
        )
    )
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomContent(padding: PaddingValues, viewModel: MainViewModel) {
    val signAzar by viewModel.signAzar.observeAsState()
    val intentos: Int by viewModel.intentos.observeAsState(0)
    val aciertos: Int by viewModel.aciertos.observeAsState(0)
    val color: Color by viewModel.color.observeAsState(Color.White)

    AlertDialogWinner(viewModel)

    Column(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxSize()
            .padding(padding),
    )
    {
        Row(
            modifier = Modifier
                .padding(1.dp)
                .fillMaxWidth()
                .weight(1F),
            horizontalArrangement = Arrangement.SpaceBetween,

            ) {
            Text(
                text = "Aciertos: $aciertos",
                fontSize = 24.sp,
            )
            Text(
                text = "Intentos: $intentos/10",
                fontSize = 24.sp,
            )
        }
        Row(
            modifier = Modifier
                .padding(1.dp)
                .fillMaxWidth()
                .weight(4F)
                .background(color),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (signAzar != null) signAzar!!.name else "",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(10.dp)
            )
        }
        Column(
            modifier = Modifier
                .padding(1.dp)
                .fillMaxWidth()
                .weight(4F),
            verticalArrangement = Arrangement.Top
        ) {
            FlowRow (
                modifier = Modifier
                    .padding(1.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            )
            {
                for (i in 0 until 4) {
                    Senial(i, viewModel)
                }
            }
        }
    }
}

@Composable
fun Senial(i: Int, viewModel: MainViewModel) {
    val jugadaIds = viewModel.jugadaIds.observeAsState()
    Image(
        painter = painterResource(jugadaIds.value!![i]),
        contentDescription = "Sign",
        modifier = Modifier
            .size(150.dp)
            .padding(10.dp)
            .clickable {
                viewModel.onClick(i)
            },
    )
}

@Composable
fun AlertDialogWinner(viewModel: MainViewModel) {
    // acceso al conexto o (context as Activity) a la activity
    val context = LocalContext.current
    val openDialog = viewModel.openDialog.observeAsState(false)
    val msg = viewModel.msg.observeAsState("")
    MaterialTheme {
        if (openDialog.value) {
            AlertDialog(
                title = { Text(text = "GAME OVER") },
                text = { Text(msg.value) },
                onDismissRequest = {  // Si pulsamos fuera
                    viewModel.isOpenDialog(true)
                },
                confirmButton = {
                    Button(
                        onClick = { (context as Activity).finish() })
                    { Text("Exit") }
                },
                dismissButton = {
                    Button(
                        onClick = { viewModel.newGame() })
                    { Text("New Game") }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    MainScreen(MainViewModel(MainActivity()))
}

