package com.example.loginapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth

class FormLogin : AppCompatActivity() {

    private lateinit var edit_email: EditText
    private lateinit var edit_senha: EditText
    private lateinit var bt_entrada: Button
    private lateinit var tvCriarConta: TextView
    private lateinit var progressbar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_login)

        supportActionBar?.hide()

        IniciarComponentes()

        tvCriarConta.setOnClickListener {

            val intent = Intent(this, CadastroActivity::class.java)
            startActivity(intent)
        }

        bt_entrada.setOnClickListener { view ->

            val email = edit_email.text.toString()
            val senha = edit_senha.text.toString()

            if (email.isEmpty() || senha.isEmpty()) {

                val mensagemErro = "Campos não preenchidos"

                Snackbar.make(view, mensagemErro, Snackbar.LENGTH_LONG).show()

            } else {

                progressbar.visibility = View.VISIBLE

                AutenticarUsuario(view)
            }
        }
    }

    private fun AutenticarUsuario(view: View) {

        val email = edit_email.text.toString()
        val senha = edit_senha.text.toString()

        FirebaseAuth.getInstance()
            .signInWithEmailAndPassword(email, senha)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    progressbar.visibility = View.GONE

                    val intent = Intent(this, TelaPerfil::class.java)

                    startActivity(intent)

                    finish()

                } else {

                    progressbar.visibility = View.GONE

                    val mensagemErro =
                        task.exception?.message ?: "Erro ao autenticar usuário"

                    Snackbar.make(
                        view,
                        mensagemErro,
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun IniciarComponentes() {

        edit_email = findViewById(R.id.edit_email_login)

        edit_senha = findViewById(R.id.edit_senha_login)

        bt_entrada = findViewById(R.id.bt_entrada)

        tvCriarConta = findViewById(R.id.tvCriarConta)

        progressbar = findViewById(R.id.progressbar)
    }
}