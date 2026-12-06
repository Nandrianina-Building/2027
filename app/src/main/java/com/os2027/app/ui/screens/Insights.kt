package com.os2027.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.os2027.app.data.L
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.BarChart
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.PageHeader
import com.os2027.app.ui.components.ProgressBar
import com.os2027.app.ui.components.moneyFormatter
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import java.time.YearMonth

/** Toutes les statistiques sont calculées à partir des données réelles saisies. */
@Composable
fun InsightsScreen(vm: AppViewModel) {
    val tasks by vm.tasks.collectAsState()
    val goals by vm.goals.collectAsState()
    val projects by vm.projects.collectAsState()
    val journal by vm.journal.collectAsState()
    val tx by vm.tx.collectAsState()
    val money = moneyFormatter()
    val today = D.today()

    Column(Modifier.fillMaxSize()) {
        PageHeader("Bilan", "Ce que vos données racontent")
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ---- Tâches ----
            item {
                val days = (6 downTo 0).map { today - it }
                val counts = days.map { d -> tasks.count { it.done && it.doneAt != null && D.dayOf(it.doneAt) == d }.toFloat() }
                val total = tasks.size
                val done = tasks.count { it.done }
                OsCard {
                    Text("Tâches terminées sur 7 jours", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                    Spacer(Modifier.height(4.dp))
                    if (total == 0) {
                        Text("Ajoutez des tâches pour voir votre rythme.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                    } else {
                        Text(
                            "${counts.sum().toInt()} cette semaine · $done sur $total au total",
                            style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
                        )
                        Spacer(Modifier.height(14.dp))
                        BarChart(listOf(counts), listOf(Os.c.accent), days.map { D.weekdayShort(it) })
                        Spacer(Modifier.height(12.dp))
                        ProgressBar(done / total.toFloat())
                        Spacer(Modifier.height(4.dp))
                        Text("${(done * 100 / total)} % des tâches sont terminées", style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                    }
                }
            }
            // ---- Finances ----
            item {
                val months = (5 downTo 0).map { YearMonth.now().minusMonths(it.toLong()) }
                val income = months.map { ym -> tx.filter { it.type == 1 && YearMonth.from(D.date(it.day)) == ym }.sumOf { it.amountCents } }
                val expense = months.map { ym -> tx.filter { it.type == 0 && YearMonth.from(D.date(it.day)) == ym }.sumOf { it.amountCents } }
                OsCard {
                    Text("Revenus et dépenses", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                    Spacer(Modifier.height(4.dp))
                    if (tx.isEmpty()) {
                        Text("Enregistrez des transactions pour comparer vos mois.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                    } else {
                        Row {
                            Text("Revenus", style = MaterialTheme.typography.labelMedium, color = Os.c.good)
                            Spacer(Modifier.width(14.dp))
                            Text("Dépenses", style = MaterialTheme.typography.labelMedium, color = Os.c.bad)
                        }
                        Spacer(Modifier.height(12.dp))
                        BarChart(
                            listOf(income.map { it.toFloat() }, expense.map { it.toFloat() }),
                            listOf(Os.c.good, Os.c.bad),
                            months.map { D.monthShortOf(it) }
                        )
                        Spacer(Modifier.height(10.dp))
                        val net = income.last() - expense.last()
                        Text(
                            "Ce mois-ci : solde " + (if (net < 0) "−" else "") + money(kotlin.math.abs(net)),
                            style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
                        )
                    }
                }
            }
            // ---- Objectifs & projets ----
            item {
                OsCard {
                    Text("Objectifs et projets", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                    Spacer(Modifier.height(10.dp))
                    if (goals.isEmpty() && projects.isEmpty()) {
                        Text("Créez un objectif ou un projet pour suivre vos avancées.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                    } else {
                        Row(Modifier.fillMaxWidth()) {
                            Count(goals.count { it.status == 0 }, "objectifs en cours", Modifier.weight(1f))
                            Count(goals.count { it.status == 1 }, "atteints", Modifier.weight(1f))
                            Count(goals.count { it.status == 2 }, "abandonnés", Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth()) {
                            Count(projects.count { it.status == 1 }, "projets en cours", Modifier.weight(1f))
                            Count(projects.count { it.status == 2 }, "terminés", Modifier.weight(1f))
                            Count(projects.count { it.status == 3 }, "abandonnés", Modifier.weight(1f))
                        }
                    }
                }
            }
            // ---- Humeur ----
            item {
                val recent = journal.filter { it.day >= today - 29 }
                OsCard {
                    Text("Humeur sur 30 jours", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                    Spacer(Modifier.height(6.dp))
                    if (recent.isEmpty()) {
                        Text("Écrivez dans le journal pour suivre votre humeur.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
                    } else {
                        val avg = recent.map { it.mood }.average()
                        val idx = Math.round(avg).toInt().coerceIn(0, 4)
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text(L.MOODS[idx], style = MaterialTheme.typography.displaySmall)
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text(L.MOOD_NAMES[idx], style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
                                Text(
                                    "${recent.size} entrée${if (recent.size > 1) "s" else ""} dans le journal",
                                    style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Count(value: Int, label: String, modifier: Modifier) {
    Column(modifier) {
        Text(value.toString(), style = MaterialTheme.typography.headlineLarge, color = Os.c.ink)
        Text(label, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
    }
}
