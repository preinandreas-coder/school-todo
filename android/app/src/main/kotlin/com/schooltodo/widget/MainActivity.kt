package com.schooltodo.widget

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

/**
 * Minimale Start-Aktivität. Dient nur als Einstiegspunkt der App.
 * Das eigentliche Test-Widget wird über den Startbildschirm hinzugefügt:
 * Startbildschirm lange drücken -> "Widgets" -> School-ToDo.
 */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this).apply {
            text = "School-ToDo Test-Widget ist installiert. ✅\n\n" +
                "So fügst du das Widget hinzu:\n" +
                "1. Startbildschirm lange gedrückt halten\n" +
                "2. \"Widgets\" antippen\n" +
                "3. \"School-ToDo\" suchen\n" +
                "4. Widget auf den Startbildschirm ziehen"
            textSize = 18f
            setPadding(56, 96, 56, 56)
        }
        setContentView(tv)
    }
}
