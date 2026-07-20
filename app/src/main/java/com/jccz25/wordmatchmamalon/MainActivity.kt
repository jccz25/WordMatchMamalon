package com.jccz25.wordmatchmamalon

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

// 1. El modelo de datos para cada pareja de palabras
data class WordPair(val id: Int, val english: String, val spanish: String)

class MainActivity : AppCompatActivity() {

    // Componentes de la interfaz
    private lateinit var containerLeft: LinearLayout
    private lateinit var containerRight: LinearLayout
    private lateinit var tvTimer: TextView
    private lateinit var tvHits: TextView
    private lateinit var tvErrors: TextView

    // Variables de la lógica del juego
    private var allWords = mutableListOf<WordPair>() // Aquí meteremos los 50-60 verbos
    private var currentRoundWords = mutableListOf<WordPair>() // Los 10 verbos de la ronda actual

    private var selectedLeftButton: Button? = null
    private var selectedRightButton: Button? = null
    private var selectedLeftWord: WordPair? = null
    private var selectedRightWord: WordPair? = null

    // Contadores del marcador
    private var hits = 0
    private var errors = 0
    private var secondsElapsed = 0
    private var isTimerRunning = false
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var runnable: Runnable

    private var currentUri: android.net.Uri? = null

    private lateinit var btnLoadFile: Button
    // El lanzador nativo para abrir archivos
    private val filePickerLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        // Cuando el usuario elige el archivo, recibimos un "Uri" (la ruta segura)
        uri?.let { readTextFromUri(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Enlazar componentes del XML
        containerLeft = findViewById(R.id.containerLeft)
        containerRight = findViewById(R.id.containerRight)
        tvTimer = findViewById(R.id.tvTimer)
        tvHits = findViewById(R.id.tvHits)
        tvErrors = findViewById(R.id.tvErrors)

        btnLoadFile = findViewById(R.id.btnLoadFile)

        // Al picarle al botón, le decimos a Android: "Quiero abrir un archivo de texto puro"
        btnLoadFile.setOnClickListener {
            filePickerLauncher.launch("text/plain")
        }

        // 1. Cargar la lista completa de verbos
        //loadMockWords()
        currentUri?.let { readTextFromUri(it) }

        // 2. Iniciar el cronómetro
        //startTimer()

        // 3. Iniciar la primera ronda de juego
        //startNextRound()
    }

    // --- Aquí meteremos las funciones en los siguientes pasos ---

    private fun readTextFromUri(uri: android.net.Uri) {
        currentUri = uri // <- línea para recordar el archivo
        allWords.clear()
        try {
            // Android nos da acceso temporal y seguro al archivo seleccionado mediante el contentResolver
            contentResolver.openInputStream(uri)?.use { inputStream ->
                val bufferedReader = inputStream.bufferedReader()
                var index = 0

                bufferedReader.useLines { lines ->
                    lines.forEach { line ->
                        if (line.contains("-")) {
                            val parts = line.split("-")
                            if (parts.size == 2) {
                                val englishWord = parts[0].trim()
                                val spanishWord = parts[1].trim()

                                if (englishWord.isNotEmpty() && spanishWord.isNotEmpty()) {
                                    allWords.add(WordPair(id = index, english = englishWord, spanish = spanishWord))
                                    index++
                                }
                            }
                        }
                    }
                }
            }

            // Si logramos cargar palabras con éxito, arrancamos el juego
            if (allWords.isNotEmpty()) {
                Toast.makeText(this, "¡Se cargaron ${allWords.size} palabras con éxito!", Toast.LENGTH_SHORT).show()
                allWords.shuffle()
                secondsElapsed = 0 // Reiniciar tiempo si venían de otra partida
                startTimer()
                startNextRound()
            } else {
                Toast.makeText(this, "El archivo está vacío o no tiene el formato 'palabra - significado'", Toast.LENGTH_LONG).show()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error al procesar el archivo seleccionado", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startTimer() {
        if (isTimerRunning) return
        isTimerRunning = true

        runnable = object : Runnable {
            override fun run() {
                secondsElapsed++
                val minutes = secondsElapsed / 60
                val seconds = secondsElapsed % 60
                // Formato clásico 00:00
                tvTimer.text = String.format("Tiempo: %02d:%02d", minutes, seconds)
                handler.postDelayed(this, 1000)
            }
        }
        handler.post(runnable)
    }
    private fun startNextRound() {
        // 1. Limpiar las columnas por si había botones viejos
        containerLeft.removeAllViews()
        containerRight.removeAllViews()

        // Resetear selecciones
        selectedLeftButton = null
        selectedRightButton = null
        selectedLeftWord = null
        selectedRightWord = null

        // 2. Si ya no quedan palabras en la lista global, el juego terminó
        if (allWords.isEmpty()) {
            isTimerRunning = false
            handler.removeCallbacks(runnable) // Detiene el cronómetro
            showResultsDialog()
            return
        }

        // 3. Tomar las próximas 10 palabras (o las que queden si son menos de 10)
        val numWordsToTake = if (allWords.size >= 10) 10 else allWords.size
        currentRoundWords = allWords.take(numWordsToTake).toMutableList()

        // Las eliminamos de la lista global para que no se repitan en la siguiente ronda
        allWords = allWords.drop(numWordsToTake).toMutableList()

        // 4. Crear listas separadas para desordenar las columnas
        val leftWordsShuffled = currentRoundWords.shuffled() // Inglés desordenado
        val rightWordsShuffled = currentRoundWords.shuffled() // Español desordenado

        // 5. Crear y meter los botones en la Columna Izquierda (Inglés)
        leftWordsShuffled.forEach { word ->
            val btn = Button(this).apply {
                text = word.english
                tag = word
                textSize = 13f //.spToPx() // Bajamos un pelito a 13sp
                isAllCaps = false // <- EVITA QUE SE PONGAN EN MAYÚSCULAS FORZADAS
                setPadding(4, 0, 4, 0) // Margen interno mínimo para dar espacio al texto
                setOnClickListener { onLeftWordSelected(this, word) }
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ).apply { setMargins(0, 0, 0, 8) }
            containerLeft.addView(btn, params)
        }

        // 6. Crear y meter los botones en la Columna Derecha (Español)
        rightWordsShuffled.forEach { word ->
            val btn = Button(this).apply {
                text = word.spanish
                tag = word
                textSize = 13f //.spToPx() // Bajamos un pelito a 13sp
                isAllCaps = false // <- EVITA QUE SE PONGAN EN MAYÚSCULAS FORZADAS
                setPadding(4, 0, 4, 0)
                setOnClickListener { onRightWordSelected(this, word) }
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ).apply { setMargins(0, 0, 0, 8) }
            containerRight.addView(btn, params)
        }
    }

    private fun onLeftWordSelected(button: Button, word: WordPair) {
        // Si ya estaba seleccionado, lo desmarcamos
        if (selectedLeftButton == button) {
            selectedLeftButton?.setBackgroundColor(0xFF6200EE.toInt()) // Color original (Púrpura por defecto)
            selectedLeftButton = null
            selectedLeftWord = null
            return
        }
        // Pintar de azul el nuevo botón seleccionado
        selectedLeftButton?.setBackgroundColor(0xFF6200EE.toInt())
        selectedLeftButton = button
        selectedLeftWord = word
        selectedLeftButton?.setBackgroundColor(0xFF2196F3.toInt()) // Azul selección

        checkMatch()
    }

    private fun onRightWordSelected(button: Button, word: WordPair) {
        // Si ya estaba seleccionado, lo desmarcamos
        if (selectedRightButton == button) {
            selectedRightButton?.setBackgroundColor(0xFF6200EE.toInt())
            selectedRightButton = null
            selectedRightWord = null
            return
        }
        // Pintar de azul el nuevo botón seleccionado
        selectedRightButton?.setBackgroundColor(0xFF6200EE.toInt())
        selectedRightButton = button
        selectedRightWord = word
        selectedRightButton?.setBackgroundColor(0xFF2196F3.toInt()) // Azul selección

        checkMatch()
    }

    private fun checkMatch() {
        val leftWord = selectedLeftWord ?: return
        val rightWord = selectedRightWord ?: return
        val leftBtn = selectedLeftButton ?: return
        val rightBtn = selectedRightButton ?: return

        // Cargar las animaciones que creamos en los archivos XML
        val animFadeOut = AnimationUtils.loadAnimation(this, R.anim.fade_out)
        val animShake = AnimationUtils.loadAnimation(this, R.anim.shake)

        if (leftWord.id == rightWord.id) {
            // ¡HUBO MATCH! Aumentar aciertos
            hits++
            tvHits.text = "Aciertos: $hits"

            // Pintar de verde temporalmente
            leftBtn.setBackgroundColor(0xFF4CAF50.toInt())
            rightBtn.setBackgroundColor(0xFF4CAF50.toInt())

            // Deshabilitar clics para que no se vuelvan a picar mientras desaparecen
            leftBtn.isEnabled = false
            rightBtn.isEnabled = false

            // Aplicar el efecto fade_out (desvanecer en 1 segundo)
            leftBtn.startAnimation(animFadeOut)
            rightBtn.startAnimation(animFadeOut)

            // Al terminar la animación, los volvemos invisibles en el layout
            handler.postDelayed({
                leftBtn.visibility = View.INVISIBLE
                rightBtn.visibility = View.INVISIBLE

                // Remover los datos de la ronda actual
                currentRoundWords.remove(leftWord)

                // Si la ronda se quedó sin palabras, pasamos a la siguiente lista de 10
                if (currentRoundWords.isEmpty()) {
                    startNextRound()
                }
            }, 1000)

            // Limpiar variables de selección para la siguiente pareja
            selectedLeftButton = null
            selectedRightButton = null
            selectedLeftWord = null
            selectedRightWord = null

        } else {
            // ¡ERROR! No coinciden
            errors++
            tvErrors.text = "Errores: $errors"

            // Pintar de rojo temporalmente
            leftBtn.setBackgroundColor(0xFFF44336.toInt())
            rightBtn.setBackgroundColor(0xFFF44336.toInt())

            // Aplicar la animación de vibración / sacudida lateral (shake)
            leftBtn.startAnimation(animShake)
            rightBtn.startAnimation(animShake)

            // Regresar a su color original después de un breve momento
            handler.postDelayed({
                leftBtn.setBackgroundColor(0xFF6200EE.toInt())
                rightBtn.setBackgroundColor(0xFF6200EE.toInt())
            }, 500)

            // Resetear las selecciones para que el usuario intente de nuevo
            selectedLeftButton = null
            selectedRightButton = null
            selectedLeftWord = null
            selectedRightWord = null
        }
    }

    private fun Float.spToPx(): Float {
        return this * resources.displayMetrics.scaledDensity
    }

    private fun showResultsDialog() {
        // Crear el constructor del diálogo
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        val inflater = layoutInflater
        val dialogView = inflater.inflate(R.layout.dialog_results, null)
        builder.setView(dialogView)

        // Enlazar los campos de texto del cuadro de diálogo
        val tvFinalTime = dialogView.findViewById<TextView>(R.id.tvFinalTime)
        val tvFinalHits = dialogView.findViewById<TextView>(R.id.tvFinalHits)
        val tvFinalErrors = dialogView.findViewById<TextView>(R.id.tvFinalErrors)
        val btnRestart = dialogView.findViewById<Button>(R.id.btnRestart)

        // Asignar los resultados actuales
        val minutes = secondsElapsed / 60
        val seconds = secondsElapsed % 60
        tvFinalTime.text = String.format("Tiempo total: %02d:%02d", minutes, seconds)
        tvFinalHits.text = "Aciertos totales: $hits"
        tvFinalErrors.text = "Errores cometidos: $errors"

        val dialog = builder.create()
        dialog.setCancelable(false) // No se puede cerrar tocando afuera

        // Configurar el botón de reiniciar juego
        btnRestart.setOnClickListener {
            dialog.dismiss()
            // Resetear todas las variables globales
            hits = 0
            errors = 0
            secondsElapsed = 0
            tvHits.text = "Aciertos: 0"
            tvErrors.text = "Errores: 0"
            tvTimer.text = "Tiempo: 00:00"

            // Volver a cargar la lista base y arrancar
            //loadMockWords()
            currentUri?.let { readTextFromUri(it) }
            //readTextFromUri(currentUri!!)
            startTimer()
            startNextRound()
        }

        dialog.show()
    }
}
