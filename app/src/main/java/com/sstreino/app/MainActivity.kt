package com.sstreino.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {
    private val bg = Color.rgb(11,16,17)
    private val card = Color.rgb(21,30,31)
    private val green = Color.rgb(183,244,90)
    private lateinit var root: LinearLayout
    private val prefs by lazy { getSharedPreferences("ss_treino", MODE_PRIVATE) }
    private var level = "Iniciante"
    private val days = listOf(
        "SEGUNDA • PUSH" to listOf("Flexão inclinada","Flexão tradicional","Pike push-up","Prancha"),
        "TERÇA • LEGS" to listOf("Agachamento livre","Afundo","Ponte de glúteos","Panturrilha"),
        "QUINTA • PULL" to listOf("Remada com elástico","Superman","Rosca com elástico","Prancha lateral"),
        "SÁBADO • CORE + FULL BODY" to listOf("Mountain climber","Dead bug","Agachamento","Flexão inclinada")
    )
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); showHome() }
    private fun base(title: String) {
        root = LinearLayout(this).apply { orientation=1; setPadding(20,24,20,20); setBackgroundColor(bg) }
        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
        text(root,"SS TREINO",13,green,true)
        text(root,title,27,Color.WHITE,true)
    }
    private fun text(parent: LinearLayout, value:String, size:Int, color:Int, bold:Boolean=false) {
        parent.addView(TextView(this).apply { text=value; textSize=size.toFloat(); setTextColor(color); if(bold) setTypeface(null,1); setPadding(0,8,0,8) })
    }
    private fun button(parent:LinearLayout, value:String, action:()->Unit) {
        parent.addView(Button(this).apply { text=value; setTextColor(Color.BLACK); setBackgroundColor(green); setOnClickListener { action() } })
    }
    private fun showHome() {
        base("Seu treino. Sua evolução.")
        text(root,"Escolha seu nível",16,Color.LTGRAY,true)
        val levels=listOf("Iniciante","Intermediário","Avançado")
        val spinner=Spinner(this)
        spinner.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,levels)
        spinner.setSelection(levels.indexOf(prefs.getString("level","Iniciante")))
        spinner.onItemSelectedListener=object: android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(p0: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(p0: android.widget.AdapterView<*>?,v:android.view.View?,pos:Int,id:Long) { level=levels[pos]; prefs.edit().putString("level",level).apply() }
        }
        root.addView(spinner)
        text(root,"PLANO SEMANAL • 4 DIAS",13,green,true)
        days.forEachIndexed { i, day ->
            val box=LinearLayout(this).apply { orientation=1; setPadding(14,8,14,8); setBackgroundColor(card) }
            text(box,day.first,17,Color.WHITE,true)
            text(box,""+day.second.size+" exercícios • 40–50 min",13,Color.LTGRAY)
            button(box,"ABRIR TREINO") { showDay(i) }
            root.addView(box)
        }
        button(root,"HISTÓRICO E EVOLUÇÃO") { showHistory() }
    }
    private fun showDay(index:Int) {
        base(days[index].first)
        text(root,"Nível: "+level+" • Registre suas repetições",13,green)
        val repsFields=mutableListOf<Pair<String,EditText>>()
        days[index].second.forEachIndexed { n, name ->
            val box=LinearLayout(this).apply { orientation=1; setPadding(12,8,12,8); setBackgroundColor(card) }
            text(box,""+(n+1)+". "+name,17,Color.WHITE,true)
            val input=EditText(this).apply {
                hint="Repetições por série (ex.: 10, 8, 8)"
                setText(prefs.getString("d"+index+"_e"+n,"")); setTextColor(Color.WHITE); setHintTextColor(Color.GRAY)
                inputType=InputType.TYPE_CLASS_TEXT
            }
            box.addView(input)
            repsFields.add(name to input)
            val done=CheckBox(this).apply { text="Exercício concluído"; setTextColor(Color.WHITE) }
            box.addView(done)
            root.addView(box)
        }
        button(root,"SALVAR TREINO") {
            repsFields.forEachIndexed { n,p -> prefs.edit().putString("d"+index+"_e"+n,p.second.text.toString()).apply() }
            val key="history_"+System.currentTimeMillis()
            prefs.edit().putString(key,days[index].first+" • treino registrado").apply()
            Toast.makeText(this,"Treino salvo no aparelho!",Toast.LENGTH_LONG).show()
        }
        button(root,"VOLTAR") { showHome() }
    }
    private fun showHistory() {
        base("Histórico e evolução")
        val entries=prefs.all.filterKeys { it.startsWith("history_") }.toSortedMap(compareByDescending { it })
        if(entries.isEmpty()) text(root,"Ainda não há treinos registrados.",15,Color.LTGRAY)
        entries.values.forEach { text(root,it.toString(),15,Color.WHITE) }
        text(root,"Os registros ficam salvos localmente neste aparelho.",12,green)
        button(root,"VOLTAR") { showHome() }
    }
}
