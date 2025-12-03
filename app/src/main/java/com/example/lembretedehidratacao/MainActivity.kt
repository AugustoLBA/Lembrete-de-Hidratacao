package com.example.lembretedehidratacao

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class MainActivity : AppCompatActivity() {

    // Variável que armazena o número de copos bebidos
    private var copos = 0

    // Referência ao campo de texto que mostra os copos
    private lateinit var txtCopos: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Permissão para notificações(Android 13+) ----
        // Aqui verificamos se o usuário permitiu o app enviar notificações.
        // Se não, pedimos a permissão ao sistema.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 100)
            }
        }

        // Criamos o canal de notificação (obrigatório a partir do Android 8)
        criarCanalDeNotificacao()

        // Ligação dos elementos do layout aos objetos do código
        txtCopos = findViewById(R.id.txtCopos)
        val btnAdicionar: Button = findViewById(R.id.btnAdicionar)
        val btnLembrete: Button = findViewById(R.id.btnDefinirLembrete)

        // Restaurar estado (caso o celular gire)
        if (savedInstanceState != null) {
            copos = savedInstanceState.getInt("copos")
            atualizarTexto()
        }

        // Quando o usuário toca no botão "Adicionar copo"
        // aumentamos o contador e atualizamos a tela
        btnAdicionar.setOnClickListener {
            copos++
            atualizarTexto()
        }

        // Abre o popup para configurar o lembrete
        btnLembrete.setOnClickListener {
            abrirPopupLembrete()
        }
    }

    // Atualiza o texto que mostra o número de copos
    private fun atualizarTexto() {
        txtCopos.text = getString(R.string.txt_copos, copos)
    }

    // Salva o estado quando a activity é destruída
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("copos", copos)
    }

    // Esta função abre um popup onde o usuário digita o intervalo em minutos
    // para disparar a notificação.
    private fun abrirPopupLembrete() {

        val input = EditText(this)
        input.hint = "Ex: 1"

        AlertDialog.Builder(this)
            .setTitle("Configurar lembrete") // Título da janela
            .setMessage("Digite o intervalo em minutos:") // Texto explicativo
            .setView(input) // Campo onde o usuário digita
            .setPositiveButton("OK") { _, _ ->

                val minutosStr = input.text.toString()

                // Verifica se o campo está vazio
                if (minutosStr.isEmpty()) {
                    Toast.makeText(this, "Digite um valor válido!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val minutos = minutosStr.toInt()

                // Informamos ao usuário que o lembrete foi configurado
                Toast.makeText(
                    this,
                    "Lembrete configurado para daqui $minutos minuto(s)",
                    Toast.LENGTH_SHORT
                ).show()

                val delay: Long = (minutos * 60 * 1000).toLong() // Converte minutos em milissegundos

                // Aqui programamos a notificação para acontecer no intervalo definido
                Handler(Looper.getMainLooper()).postDelayed({

                    // Criação da notificação
                    val notificacao = NotificationCompat.Builder(this, "canal_hidratacao")
                        .setSmallIcon(R.mipmap.ic_launcher) // Ícone da notificação
                        .setContentTitle("Hora de beber água 💧") // Título
                        .setContentText("Passaram-se $minutos minutos!") // Mensagem
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .build()

                    // ---- VERIFICA PERMISSÃO ANTES DE NOTIFICAR ----
                    // Isso remove o warning e evita erro caso o usuário negue a permissão.
                    if (NotificationManagerCompat.from(this).areNotificationsEnabled()) {
                        NotificationManagerCompat.from(this).notify(2001, notificacao)
                    } else {
                        Toast.makeText(
                            this,
                            "As notificações estão desativadas pelo usuário.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                }, delay)

            }

            .setNegativeButton("Cancelar", null) // Botão de cancelar
            .show()
    }


    // Criação do canal que é necessário para envio de notificações.
    private fun criarCanalDeNotificacao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                "canal_hidratacao",
                "Lembretes de Hidratação",
                NotificationManager.IMPORTANCE_HIGH
            )

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(canal)
        }
    }
}
