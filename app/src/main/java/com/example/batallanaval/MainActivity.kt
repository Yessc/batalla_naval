package com.example.batallanaval


import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

public class MainActivity : AppCompatActivity() {
    private val FILAS = 8
    private val COLUMNAS = 8
    private lateinit var board: Array<IntArray>
    private lateinit var tableLayoutBoard: TableLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        tableLayoutBoard = findViewById(R.id.tableLayoutBoard)
        board = Array(FILAS) { IntArray(COLUMNAS) { 0 } }

        setupBoard()
        placeShips()
    }

    // función para crear botones
    private fun setupBoard() {
        val headerRow = TableRow(this)
        headerRow.addView(TextView(this).apply { text = "" })
        for (c in 0 until COLUMNAS) {
            val textView = TextView(this).apply {
                text = (c + 1).toString()
                textAlignment = View.TEXT_ALIGNMENT_CENTER
                setPadding(8, 8, 8, 8)
                setTypeface(null, Typeface.BOLD)
            }
            headerRow.addView(textView)
        }
        tableLayoutBoard.addView(headerRow)
        for (r in 0 until FILAS) {
            val tableRow = TableRow(this)


            val rowHeader = TextView(this).apply {
                text = ('A' + r).toString() // 'A' + 0 = 'A', 'A' + 1 = 'B', etc.
                textAlignment = View.TEXT_ALIGNMENT_CENTER
                setPadding(8, 8, 8, 8)
                setTypeface(null, Typeface.BOLD)
            }
            tableRow.addView(rowHeader)
            for (c in 0 until COLUMNAS) {
                val button = Button(this).apply {
                    // Etiqueta inicial para representar el mar
                    text = "~"
                    tag = "$r,$c"
                    layoutParams = TableRow.LayoutParams(0, TableRow.LayoutParams.WRAP_CONTENT, 1.0f)
                    setOnClickListener { onCellClicked(this) }
                }
                tableRow.addView(button)
            }
            tableLayoutBoard.addView(tableRow)
        }
    }
    // función para colocar barcos

    private fun placeShips() {
        placeSingleShip(4)
        placeSingleShip(3)
    }

    private fun placeSingleShip(length: Int) {
        var placed = false
        while (!placed) {
            val isHorizontal = (0..1).random() == 0
            val startRow = (0 until FILAS).random()
            val startCol = (0 until COLUMNAS).random()

            if (checkPlacement(startRow, startCol, length, isHorizontal)) {
                // Si la colocación es válida, la marcamos en el tablero (1 = barco)
                for (i in 0 until length) {
                    if (isHorizontal) {
                        board[startRow][startCol + i] = 1
                    } else {
                        board[startRow + i][startCol] = 1
                    }
                }
                placed = true
            }
        }
    }

    // función aux para verificar si el barco cabe y no se superpone
    private fun checkPlacement(r: Int, c: Int, length: Int, isHorizontal: Boolean): Boolean {
        if (isHorizontal) {
            if (c + length > COLUMNAS) return false
            for (i in 0 until length) {
                if (board[r][c + i] != 0) return false
            }
        } else {
            if (r + length > FILAS) return false
            for (i in 0 until length) {
                if (board[r + i][c] != 0) return false
            }
        }
        return true
    }


    private fun onCellClicked(button: Button) {
        // 1. Recuperar la posición del botón a partir de su TAG (ej: "3,5")
        val pos = button.tag.toString().split(",")
        val r = pos[0].toInt()
        val c = pos[1].toInt()

        val cellName = ('A' + r).toString() + (c + 1)


        if (board[r][c] == 1) { // 1 = Barco Tocado
            board[r][c] = 2

            showDialog("¡Tocado!", "¡Has impactado un barco en la posición $cellName!")


            button.isEnabled = false
            button.text = "X"

            // verificar si el juego ha terminado
            checkWinCondition()

        } else if (board[r][c] == 0) { // 0 = Agua
            // --- CASO 2: AGUA (Miss) ---

            board[r][c] = -1

            // Requerido: Mostrar un Toast
            Toast.makeText(this, "¡Agua! No has tocado nada en $cellName.", Toast.LENGTH_SHORT).show()


            button.isEnabled = false
            button.text = "agua"
        }

    }

    private fun showDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun checkWinCondition() {
        // Si no queda ningún "1" (barco no tocado) en la matriz, el jugador ha ganado
        val remainingShipParts = board.any { row -> row.contains(1) }

        if (!remainingShipParts) {
            AlertDialog.Builder(this)
                .setTitle("¡VICTORIA!")
                .setMessage("¡Has hundido todos los barcos! Partida terminada.")
                .setCancelable(false)
                .setPositiveButton("Jugar de Nuevo") { _, _ ->
                    recreate()
                }
                .show()
        }
    }
}