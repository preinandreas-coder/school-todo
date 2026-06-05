package com.schooltodo.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.CheckBox
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

/** Eine Beispiel-Aufgabe (nur für die Test-Optik, noch ohne Firebase). */
data class SampleTask(val key: String, val title: String, val due: String, val defaultDone: Boolean = false)

private val sampleTasks = listOf(
    SampleTask("t1", "Klassenarbeit 7b vorbereiten", "heute 08:00"),
    SampleTask("t2", "Hefte 5a einsammeln", "morgen"),
    SampleTask("t3", "Elternbrief Ausflug", "08.06."),
    SampleTask("t4", "Noten Deutsch eintragen", "erledigt", defaultDone = true),
)

private val titleColor = ColorProvider(Color(0xFF1E2233))
private val subColor = ColorProvider(Color(0xFF8A90A2))

class TaskWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent { Content() }
    }

    @Composable
    private fun Content() {
        val prefs = currentState<Preferences>()
        val openCount = sampleTasks.count { task ->
            !(prefs[booleanPreferencesKey(task.key)] ?: task.defaultDone)
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color.White)
                .cornerRadius(20.dp)
                .padding(14.dp)
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📚 Meine Aufgaben",
                    style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp, color = titleColor)
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = "$openCount offen",
                    style = TextStyle(fontSize = 12.sp, color = subColor)
                )
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            sampleTasks.forEach { task ->
                val done = prefs[booleanPreferencesKey(task.key)] ?: task.defaultDone
                Row(
                    modifier = GlanceModifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CheckBox(
                        checked = done,
                        onCheckedChange = actionRunCallback<ToggleTaskAction>(
                            actionParametersOf(taskKeyParam to task.key)
                        ),
                        text = task.title,
                        style = TextStyle(fontSize = 14.sp, color = titleColor)
                    )
                    Spacer(modifier = GlanceModifier.defaultWeight())
                    Text(
                        text = task.due,
                        style = TextStyle(fontSize = 11.sp, color = subColor)
                    )
                }
            }
        }
    }
}

val taskKeyParam = ActionParameters.Key<String>("taskKey")

/** Wird beim Antippen einer Checkbox ausgeführt: Erledigt-Status umschalten. */
class ToggleTaskAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val key = parameters[taskKeyParam] ?: return
        val defaultDone = sampleTasks.firstOrNull { it.key == key }?.defaultDone ?: false
        updateAppWidgetState(context, glanceId) { prefs ->
            val prefKey = booleanPreferencesKey(key)
            val current = prefs[prefKey] ?: defaultDone
            prefs[prefKey] = !current
        }
        TaskWidget().update(context, glanceId)
    }
}
