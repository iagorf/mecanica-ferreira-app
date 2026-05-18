package com.example.loginapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class TelaPerfil : AppCompatActivity() {

    private lateinit var emailUser: TextView
    private lateinit var usuarioUser: TextView
    private lateinit var bt_sair: Button

    private lateinit var btnAgendarServico: Button
    private lateinit var btnMeusCaminhoes: Button
    private lateinit var btnHistorico: Button
    private lateinit var btnContato: Button

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tela_perfil)

        supportActionBar?.hide()

        iniciarComponentes()

        db = FirebaseFirestore.getInstance()

        // ABRIR TELA AGENDAR SERVIÇO
        btnAgendarServico.setOnClickListener {

            val intent = Intent(this, TelaAgendarServico::class.java)
            startActivity(intent)
        }

        // ABRIR TELA MEUS CAMINHÕES
        btnMeusCaminhoes.setOnClickListener {

            val intent = Intent(this, TelaMeusCaminhoes::class.java)
            startActivity(intent)
        }

        // ABRIR TELA HISTÓRICO
        btnHistorico.setOnClickListener {

            val intent = Intent(this, TelaHistorico::class.java)
            startActivity(intent)
        }

        // ABRIR TELA CONTATO
        btnContato.setOnClickListener {

            val intent = Intent(this, TelaContato::class.java)
            startActivity(intent)
        }

        // SAIR
        bt_sair.setOnClickListener {

            FirebaseAuth.getInstance().signOut()

            val intent = Intent(this, FormLogin::class.java)
            startActivity(intent)
            finish()
        }
    }

    override fun onStart() {
        super.onStart()

        val userEmail = FirebaseAuth.getInstance().currentUser?.email

        emailUser.text = userEmail

        if (userEmail != null) {
            buscarNomeDoEmail(userEmail)
        }
    }

    private fun buscarNomeDoEmail(email: String) {

        val usuariosRef = db.collection("Usuarios")

        val query = usuariosRef.whereEqualTo("email", email)

        query.get()
            .addOnSuccessListener { querySnapshot ->

                if (!querySnapshot.isEmpty) {

                    val documento = querySnapshot.documents[0]

                    val nome = documento.getString("nome")

                    if (nome != null) {
                        usuarioUser.text = nome
                    }

                } else {
                    println("Nenhum documento encontrado para o e-mail $email")
                }
            }
            .addOnFailureListener { e ->
                println("Erro ao buscar documento: $e")
            }
    }

    private fun iniciarComponentes() {

        emailUser = findViewById(R.id.textEmailUser)
        usuarioUser = findViewById(R.id.textNomeUser)
        bt_sair = findViewById(R.id.bt_sair)

        btnAgendarServico = findViewById(R.id.btnAgendarServico)
        btnMeusCaminhoes = findViewById(R.id.btnMeusCaminhoes)
        btnHistorico = findViewById(R.id.btnHistorico)
        btnContato = findViewById(R.id.btnContato)
    }
}