package com.os2027.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.os2027.app.data.EventEntity
import com.os2027.app.data.GoalEntity
import com.os2027.app.data.JournalEntity
import com.os2027.app.data.L
import com.os2027.app.data.TaskEntity
import com.os2027.app.ui.AppPage
import com.os2027.app.ui.AppTab
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.HUB_MODULES
import com.os2027.app.ui.components.CheckDot
import com.os2027.app.ui.components.CircleAction
import com.os2027.app.ui.components.GlassCard
import com.os2027.app.ui.components.OsCard
import com.os2027.app.ui.components.ProgressBar
import com.os2027.app.ui.components.moneyFormatter
import com.os2027.app.ui.theme.LocalDateFmt
import com.os2027.app.ui.theme.Os
import com.os2027.app.util.D
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.temporal.ChronoUnit

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onOpen: (AppPage) -> Unit,
    onTab: (AppTab) -> Unit,
    onModule: (String) -> Unit
) {
    val s by vm.settings.collectAsState()
    val tasks by vm.tasks.collectAsState()
    val events by vm.events.collectAsState()
    val goals by vm.goals.collectAsState()
    val journal by vm.journal.collectAsState()
    val projects by vm.projects.collectAsState()
    val notes by vm.notes.collectAsState()
    val today = D.today()
    val order = s.widgetOrder.split(",").filter { it.isNotBlank() }
    val off = s.widgetOff.split(",").toSet()

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "greeting") {
            Greeting(s.name, s.pinHash.isNotEmpty(), { onOpen(AppPage.Search) }, { vm.lock() }, { onTab(AppTab.Profile) })
        }
        order.filter { it !in off }.forEach { id ->
            item(key = id) {
                when (id) {
                    "year" -> YearCard(tasks, events, today)
                    "actions" -> QuickActions(onTab, onOpen)
                    "today" -> TodayWidget(vm, tasks, today) { onTab(AppTab.Tasks) }
                    "habits" -> HabitsWidget(vm) { onOpen(AppPage.Habits) }
                    "events" -> EventsWidget(events, today) { onTab(AppTab.Calendar) }
                    "goals" -> GoalsWidget(goals) { onOpen(AppPage.Goals) }
                    "finance" -> FinanceWidget(vm) { onOpen(AppPage.Finance) }
                    "stats" -> StatsWidget(
                        done = tasks.count { it.done },
                        open = tasks.count { !it.done },
                        goalsOn = goals.count { it.status == 0 },
                        goalsDone = goals.count { it.status == 1 },
                        projectsDone = projects.count { it.status == 2 },
                        notes = notes.count { !it.archived }
                    )
                    "journal" -> JournalWidget(journal.firstOrNull { it.day == today }) { onOpen(AppPage.Journal) }
                    "shortcuts" -> Shortcuts(onOpen, onModule)
                    else -> {}
                }
            }
        }
    }
}

@Composable
private fun Greeting(name: String, hasPin: Boolean, onSearch: () -> Unit, onLock: () -> Unit, onProfile: () -> Unit) {
    val hour = LocalTime.now().hour
    val hello = when {
        hour < 5 -> "Bonne nuit"
        hour < 12 -> "Bonjour"
        hour < 18 -> "Bon après-midi"
        else -> "Bonsoir"
    }
    val today = D.today()
    Column(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("2027 OS", style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
            IconButton(onClick = onSearch) { Icon(Icons.Rounded.Search, "Rechercher", tint = Os.c.ink) }
            if (hasPin) IconButton(onClick = onLock) { Icon(Icons.Rounded.Lock, "Verrouiller", tint = Os.c.ink) }
            Box(
                Modifier.size(38.dp).clip(CircleShape).background(Os.c.accent).clickable(onClick = onProfile),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    name.trim().firstOrNull()?.uppercase() ?: "?",
                    style = MaterialTheme.typography.titleSmall, color = Os.c.onAccent
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(D.longDay(today) + " " + D.date(today).year, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        Text(
            if (name.isBlank()) hello else "$hello, $name",
            style = MaterialTheme.typography.headlineLarge, color = Os.c.ink
        )
    }
}

@Composable
private fun YearCard(tasks: List<TaskEntity>, events: List<EventEntity>, today: Long) {
    val now = LocalDate.now()
    val start = LocalDate.of(2027, 1, 1)
    val before = now.isBefore(start)
    val big: String
    val small: String
    val progress: Float
    val caption: String
    if (before) {
        val left = ChronoUnit.DAYS.between(now, start)
        big = left.toString()
        small = if (left == 1L) "jour avant 2027" else "jours avant 2027"
        progress = (1f - left / 365f).coerceIn(0f, 1f)
        caption = "Prochaine étape : le 1er janvier 2027"
    } else {
        val doy = now.dayOfYear
        val len = now.lengthOfYear()
        big = doy.toString()
        small = "jour sur $len"
        progress = doy / len.toFloat()
        caption = "Année ${now.year}"
    }
    val dueToday = tasks.count { !it.done && it.dueDay != null && it.dueDay <= today }
    val eventsToday = events.count { it.day == today }
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Votre année", style = MaterialTheme.typography.titleMedium, color = Os.c.ink, modifier = Modifier.weight(1f))
            Text("${(progress * 100).toInt()} %", style = MaterialTheme.typography.titleMedium, color = Os.c.ink)
        }
        Spacer(Modifier.height(18.dp))
        Text(small.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        Text(big, style = MaterialTheme.typography.displayLarge, color = Os.c.ink)
        Spacer(Modifier.height(10.dp))
        ProgressBar(progress, color = Os.c.ink, height = 6.dp, modifier = Modifier.fillMaxWidth(0.62f))
        Spacer(Modifier.height(26.dp))
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text("Aujourd'hui", style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
                Text(
                    if (dueToday == 0) "Aucune tâche urgente" else "$dueToday tâche${if (dueToday > 1) "s" else ""}",
                    style = MaterialTheme.typography.titleSmall, color = Os.c.ink
                )
            }
            Column(Modifier.weight(1f)) {
                Text("Agenda", style = MaterialTheme.typography.labelMedium, color = Os.c.inkSoft)
                Text(
                    if (eventsToday == 0) "Aucun événement" else "$eventsToday événement${if (eventsToday > 1) "s" else ""}",
                    style = MaterialTheme.typography.titleSmall, color = Os.c.ink
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(caption, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
    }
}

@Composable
private fun QuickActions(onTab: (AppTab) -> Unit, onOpen: (AppPage) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        PillAction("Briefing") { onOpen(AppPage.Briefing) }
        PillAction("Tâches") { onTab(AppTab.Tasks) }
        PillAction("Agenda") { onTab(AppTab.Calendar) }
        PillAction("Dépenses") { onOpen(AppPage.Finance) }
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(Os.c.accent).clickable { onTab(AppTab.Tasks) },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Add, "Nouvelle tâche", tint = Os.c.onAccent) }
    }
}

@Composable
private fun PillAction(text: String, onClick: () -> Unit) {
    Text(
        text, style = MaterialTheme.typography.labelLarge, color = Os.c.ink,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Os.c.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp)
    )
}

@Composable
private fun WidgetCard(title: String, action: String?, onAction: () -> Unit, content: @Composable () -> Unit) {
    OsCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = Os.c.ink, modifier = Modifier.weight(1f))
            if (action != null) {
                Text(
                    action, style = MaterialTheme.typography.labelLarge, color = Os.c.inkSoft,
                    modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onAction).padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun TodayWidget(vm: AppViewModel, tasks: List<TaskEntity>, today: Long, onAll: () -> Unit) {
    val due = tasks
        .filter { !it.done && it.dueDay != null && it.dueDay <= today }
        .sortedWith(compareBy<TaskEntity>({ it.dueDay ?: 0L }, { -it.priority }))
    val fmt = LocalDateFmt.current
    WidgetCard("Aujourd'hui", "Tâches", onAll) {
        if (due.isEmpty()) {
            Text(
                "Rien d'urgent. Ajoutez une tâche avec une échéance pour la voir ici.",
                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                due.take(5).forEach { t ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CheckDot(false) { vm.toggleTask(t) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(t.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, maxLines = 2)
                            if (t.dueDay != null && t.dueDay < today) {
                                Text("En retard · " + D.rel(t.dueDay, fmt), style = MaterialTheme.typography.bodySmall, color = Os.c.bad)
                            }
                        }
                    }
                }
                if (due.size > 5) {
                    Text("+ ${due.size - 5} autres", style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                }
            }
        }
    }
}

@Composable
private fun HabitsWidget(vm: AppViewModel, onAll: () -> Unit) {
    val items by vm.items.collectAsState()
    val logs by vm.habitLogs.collectAsState()
    val today = D.today()
    val habits = items.filter { it.module == "habits" }
    val done = logs.filter { it.day == today }.map { it.itemId }.toSet()
    WidgetCard("Habitudes", "Toutes", onAll) {
        if (habits.isEmpty()) {
            Text("Aucune habitude suivie pour l'instant.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                habits.take(5).forEach { h ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CheckDot(h.id in done) { vm.toggleHabit(h.id, today, h.id in done) }
                        Spacer(Modifier.width(12.dp))
                        Text(h.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun EventsWidget(events: List<EventEntity>, today: Long, onAll: () -> Unit) {
    val upcoming = events.filter { it.day != null && it.day >= today && it.day <= today + 30 }.take(4)
    val undated = events.count { it.day == null }
    WidgetCard("À venir", "Agenda", onAll) {
        if (upcoming.isEmpty()) {
            Text("Aucun événement dans les 30 prochains jours.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                upcoming.forEach { e ->
                    val day = e.day ?: today
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(
                            Modifier.width(50.dp).clip(RoundedCornerShape(16.dp)).background(Os.c.surfaceHigh).padding(vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(D.dayOfMonth(day).toString(), style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
                            Text(D.monthShort(day), style = MaterialTheme.typography.labelSmall, color = Os.c.inkSoft)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(e.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, maxLines = 1)
                            val meta = listOfNotNull(
                                e.startMin?.let { D.minutesToText(it) },
                                e.location.ifBlank { null },
                                if (e.planned) "prévisionnel" else null
                            ).joinToString(" · ")
                            if (meta.isNotEmpty()) Text(meta, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
                        }
                    }
                }
            }
        }
        if (undated > 0) {
            Spacer(Modifier.height(10.dp))
            Text(
                "$undated événement${if (undated > 1) "s" else ""} sans date à planifier",
                style = MaterialTheme.typography.bodySmall, color = Os.c.warn
            )
        }
    }
}

@Composable
private fun GoalsWidget(goals: List<GoalEntity>, onAll: () -> Unit) {
    val active = goals.filter { it.status == 0 }.take(3)
    WidgetCard("Objectifs en cours", "Tous", onAll) {
        if (active.isEmpty()) {
            Text("Aucun objectif en cours. Fixez-en un pour suivre votre progression.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                active.forEach { g ->
                    Column {
                        Row {
                            Text(g.title, style = MaterialTheme.typography.bodyLarge, color = Os.c.ink, modifier = Modifier.weight(1f), maxLines = 1)
                            Text("${g.progress}%", style = MaterialTheme.typography.labelLarge, color = Os.c.inkSoft)
                        }
                        Spacer(Modifier.height(6.dp))
                        ProgressBar(g.progress / 100f)
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceWidget(vm: AppViewModel, onOpen: () -> Unit) {
    val tx by vm.tx.collectAsState()
    val money = moneyFormatter()
    val ym = YearMonth.now()
    val month = tx.filter { YearMonth.from(D.date(it.day)) == ym }
    val income = month.filter { it.type == 1 }.sumOf { it.amountCents }
    val expense = month.filter { it.type == 0 }.sumOf { it.amountCents }
    WidgetCard("Finances du mois", "Détails", onOpen) {
        if (month.isEmpty()) {
            Text("Aucune transaction ce mois-ci.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        } else {
            Row(Modifier.fillMaxWidth()) {
                MoneyCell("Revenus", money(income), Os.c.good, Modifier.weight(1f))
                MoneyCell("Dépenses", money(expense), Os.c.bad, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Solde du mois : " + (if (income - expense < 0) "−" else "") + money(kotlin.math.abs(income - expense)),
                style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft
            )
        }
    }
}

@Composable
private fun MoneyCell(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
        Text(value, style = MaterialTheme.typography.titleLarge, color = color, maxLines = 1)
    }
}

@Composable
private fun StatsWidget(done: Int, open: Int, goalsOn: Int, goalsDone: Int, projectsDone: Int, notes: Int) {
    WidgetCard("Chiffres clés", null, {}) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth()) {
                StatCell(done, "tâches faites", Modifier.weight(1f))
                StatCell(open, "tâches restantes", Modifier.weight(1f))
                StatCell(notes, "notes", Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth()) {
                StatCell(goalsOn, "objectifs en cours", Modifier.weight(1f))
                StatCell(goalsDone, "objectifs atteints", Modifier.weight(1f))
                StatCell(projectsDone, "projets terminés", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StatCell(value: Int, label: String, modifier: Modifier) {
    Column(modifier) {
        Text(value.toString(), style = MaterialTheme.typography.headlineLarge, color = Os.c.ink)
        Text(label, style = MaterialTheme.typography.bodySmall, color = Os.c.inkSoft)
    }
}

@Composable
private fun JournalWidget(entry: JournalEntity?, onOpen: () -> Unit) {
    WidgetCard("Journal du jour", if (entry == null) "Écrire" else "Ouvrir", onOpen) {
        if (entry == null) {
            Text("Pas encore d'entrée aujourd'hui. Notez votre humeur et ce qui compte.", style = MaterialTheme.typography.bodyMedium, color = Os.c.inkSoft)
        } else {
            Row(verticalAlignment = Alignment.Top) {
                Text(L.MOODS[entry.mood.coerceIn(0, 4)], style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.width(12.dp))
                Text(
                    entry.content.ifBlank { L.MOOD_NAMES[entry.mood.coerceIn(0, 4)] },
                    style = MaterialTheme.typography.bodyMedium, color = Os.c.ink, maxLines = 3
                )
            }
        }
    }
}

@Composable
private fun Shortcuts(onOpen: (AppPage) -> Unit, onModule: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Modules", style = MaterialTheme.typography.titleLarge, color = Os.c.ink)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            CircleAction(Icons.Rounded.Flag, "Objectifs") { onOpen(AppPage.Goals) }
            CircleAction(Icons.Rounded.Code, "Projets") { onOpen(AppPage.Projects) }
            CircleAction(Icons.Rounded.Repeat, "Habitudes") { onOpen(AppPage.Habits) }
            CircleAction(Icons.Rounded.MenuBook, "Journal") { onOpen(AppPage.Journal) }
            CircleAction(Icons.Rounded.StickyNote2, "Notes") { onOpen(AppPage.Notes) }
            CircleAction(Icons.Rounded.AccountBalanceWallet, "Finances") { onOpen(AppPage.Finance) }
            CircleAction(Icons.Rounded.Description, "Documents") { onOpen(AppPage.Documents) }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            HUB_MODULES.forEach { m -> CircleAction(m.icon, m.title) { onModule(m.key) } }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            CircleAction(Icons.Rounded.WbSunny, "Briefing") { onOpen(AppPage.Briefing) }
            CircleAction(Icons.Rounded.Assessment, "Bilans") { onOpen(AppPage.Review) }
            CircleAction(Icons.Rounded.Timeline, "Chronologie") { onOpen(AppPage.Timeline) }
        }
    }
}
