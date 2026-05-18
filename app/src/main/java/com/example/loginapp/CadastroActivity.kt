package com.example.loginapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CadastroActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var nome: EditText
    private lateinit var email: EditText
    private lateinit var senha: EditText
    private lateinit var confirmarSenha: EditText
    private lateinit var btnCadastrar: Button
    private lateinit var tvVoltarLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        nome = findViewById(R.id.etNomeCadastro)
        email = findViewById(R.id.etEmailCadastro)
        senha = findViewById(R.id.etSenhaCadastro)
        confirmarSenha = findViewById(R.id.etConfirmarSenhaCadastro)
        btnCadastrar = findViewById(R.id.btnCadastrar)
        tvVoltarLogin = findViewById(R.id.tvVoltarLogin)

        btnCadastrar.setOnClickListener { view ->
            val nomeTexto = nome.text.toString().trim()
            val emailTexto = email.text.toString().trim()
            val senhaTexto = senha.text.toString().trim()
            val confirmarSenhaTexto = confirmarSenha.text.toString().trim()

            if (nomeTexto.isEmpty() || emailTexto.isEmpty() || senhaTexto.isEmpty() || confirmarSenhaTexto.isEmpty()) {
                Snackbar.make(view, "Preencha todos os campos", Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (senhaTexto != confirmarSenhaTexto) {
                Snackbar.make(view, "As senhas não coincidem", Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (senhaTexto.length < 6) {
                Snackbar.make(view, "A senha deve ter no mínimo 6 caracteres", Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }

            cadastrarUsuario(view)
        }

        tvVoltarLogin.setOnClickListener {
            startActivity(Intent(this, FormLogin::class.java))
            finish()
        }
    }

    private fun cadastrarUsuario(view: View) {
        val nomeTexto = nome.text.toString().trim()
        val emailTexto = email.text.toString().trim()
        val senhaTexto = senha.text.toString().trim()

        btnCadastrar.isEnabled = false

        auth.createUserWithEmailAndPassword(emailTexto, senhaTexto)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {
                    salvarDadosUsuario(view, nomeTexto, emailTexto)
                } else {
                    btnCadastrar.isEnabled = true
                    Snackbar.make(
                        view,
                        "Erro ao cadastrar: ${task.exception?.message}",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun salvarDadosUsuario(view: View, nomeTexto: String, emailTexto: String) {
        val usuarioID = auth.currentUser?.uid

        if (usuarioID != null) {
            val usuario = hashMapOf(
                "nome" to nomeTexto,
                "email" to emailTexto,
                "uid" to usuarioID
            )

            db.collection("Usuarios")
                .add(usuario)
                .addOnSuccessListener {
                    btnCadastrar.isEnabled = true
                    Snackbar.make(view, "Cadastro realizado com sucesso!", Snackbar.LENGTH_LONG).show()

                    startActivity(Intent(this, FormLogin::class.java))
                    finish()
                }
                .addOnFailureListener { erro ->
                    btnCadastrar.isEnabled = true
                    Snackbar.make(
                        view,
                        "Erro ao salvar no Firestore: ${erro.message}",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
        } else {
            btnCadastrar.isEnabled = true
            Snackbar.make(view, "Erro: usuário não autenticado", Snackbar.LENGTH_LONG).show()
        }
    }
}