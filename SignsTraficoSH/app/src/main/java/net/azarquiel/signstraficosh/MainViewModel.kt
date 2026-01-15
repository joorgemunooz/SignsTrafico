package net.azarquiel.signstraficosh

import android.content.Context
import android.content.SharedPreferences
import android.media.SoundPool
import android.os.SystemClock
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import net.azarquiel.signstraficosh.model.Sign
import net.azarquiel.signstraficosh.util.Util
import kotlin.random.Random

class MainViewModel(mainActivity: MainActivity) :ViewModel() {
    val mainActivity by lazy { mainActivity }
    // --- SOUNDPOOL VARIABLES ---
    private lateinit var soundPool: SoundPool
    private var aciertoSoundId: Int = 0
    private var falloSoundId: Int = 0
    // -------------------------
    // variables observables desde la vista
    private val _intentos: MutableLiveData<Int> = MutableLiveData(0)
    val intentos: LiveData<Int> = _intentos
    private val _aciertos: MutableLiveData<Int> = MutableLiveData(0)
    val aciertos: LiveData<Int> = _aciertos
    private val _jugadaIds = MutableLiveData<IntArray>(IntArray(4) { 0 })
    val jugadaIds: LiveData<IntArray> = _jugadaIds
    private val _signAzar = MutableLiveData<Sign>(Sign())
    val signAzar: LiveData<Sign> = _signAzar
    private val _color: MutableLiveData<Color> = MutableLiveData(Color.White)
    val color: LiveData<Color> = _color
    // variables observables parq el dialogo
    private val _msg: MutableLiveData<String> = MutableLiveData("")
    val msg: LiveData<String> = _msg
    private val _openDialog = MutableLiveData<Boolean>(false)
    val openDialog: LiveData<Boolean> = _openDialog
    // variables privadas
    private var esperando: Boolean = false
    private var azar: Int = 0
    private var signsSH: SharedPreferences
    // all 400 signs
    private val signsArray = Array(400) { Sign() }
    // despues de barajar signsArray => 4 primeras pasan a jugada
    private val jugada = Array(4) { Sign() }

    init {
        Util.inyecta(mainActivity, "signs.xml")
        signsSH = mainActivity.getSharedPreferences("signs", Context.MODE_PRIVATE)
        getAllSign()
        newIntento()
    }

    fun getAllSign() {
        // get all sign from SharePreferences
        // and save in signsArray
        val allSH = signsSH.all
        var i = 0
        for ((key, value) in allSH) {
            val sign = Sign(key, value.toString())
            Log.d("paco", sign.toString())
            signsArray[i] = sign
            i++
        }
    }

    private fun newIntento() {
        val random = Random(System.currentTimeMillis())
        var id = 0
        // barajamos signsArray
        signsArray.shuffle(random)
        // y nos quedamos con las 4 primeras
        for (i in 0 until 4) {
            jugada[i] = signsArray[i]
            id = mainActivity.resources.getIdentifier("s${jugada[i].id}", "drawable", mainActivity.packageName)
            _jugadaIds.value!![i] = id
        }
        // de las 4 la de indice azar es la buena
        azar = (0 until 4).random(random)
        _signAzar.value = jugada[azar]

        _color.value = Color.White
    }

    @OptIn(DelicateCoroutinesApi::class)
    fun onClick(n: Int) {
        if (esperando) return
        if (n==azar) {
            _aciertos.value = _aciertos.value?.plus(1)
            _color.value = Color.Green
        }
        else {
            _color.value = Color.Red
        }
        _intentos.value = _intentos.value?.plus(1)
        GlobalScope.launch {
            esperando = true
            SystemClock.sleep(1000)
            launch(Main) {
                esperando = false
                if (_intentos.value!! < 10)
                    newIntento()
                else {
                    gameOver()
                }
            }
        }
    }
    private fun gameOver() {
        _msg.value="${_aciertos.value}/10 attempts"
        _openDialog.value = true
    }

    fun isOpenDialog(open: Boolean) {
        _openDialog.value = open
    }

    fun newGame() {
        _openDialog.value = false
        _intentos.value = 0
        _aciertos.value = 0
        newIntento()
    }
}
