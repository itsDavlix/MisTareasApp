package ni.edu.uam.mistareasapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ni.edu.uam.mistareasapp.ui.theme.MisTareasAppTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MisTareasAppTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Assignment,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Gestor de Tareas",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        )
                    }
                ) { innerPadding ->
                    TaskApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

data class Task(
    val name: String,
    val description: String,
    val startDate: String,
    val endDate: String,
    val status: TaskStatus
)

enum class TaskStatus(val label: String) {
    WAITING("En espera"),
    IN_PROGRESS("En progreso"),
    FINISHED("Finalizado")
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TaskApp(modifier: Modifier = Modifier) {
    var taskName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var startDateMillis by remember { mutableStateOf<Long?>(null) }
    var endDateMillis by remember { mutableStateOf<Long?>(null) }
    var selectedStatus by remember { mutableStateOf(TaskStatus.WAITING) }
    val taskHistory = remember { mutableStateListOf<Task>() }
    var expandedTaskIndex by remember { mutableStateOf<Int?>(null) }
    var editingTaskIndex by remember { mutableStateOf<Int?>(null) }
    var deletingTaskIndex by remember { mutableStateOf<Int?>(null) }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        
        // Input Form Card
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Detalles de la Tarea",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                
                CustomTextField(
                    value = taskName,
                    onValueChange = { taskName = it },
                    label = "Nombre de la tarea",
                    placeholder = "Ej. Estudiar para examen",
                    icon = Icons.Default.Edit,
                    imeAction = ImeAction.Next
                )

                CustomTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Descripción",
                    placeholder = "¿Qué debes hacer?",
                    icon = Icons.Default.Description,
                    imeAction = ImeAction.Next,
                    singleLine = false
                )

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    if (maxWidth < 360.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DatePickerField(
                                value = startDateMillis,
                                onDateSelected = { startDateMillis = it },
                                label = "Inicio",
                                placeholder = "Selecciona fecha",
                                icon = Icons.Default.CalendarToday
                            )
                            DatePickerField(
                                value = endDateMillis,
                                onDateSelected = { endDateMillis = it },
                                label = "Fin",
                                placeholder = "Selecciona fecha",
                                icon = Icons.Default.Event
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            DatePickerField(
                                value = startDateMillis,
                                onDateSelected = { startDateMillis = it },
                                label = "Inicio",
                                placeholder = "Selecciona fecha",
                                icon = Icons.Default.CalendarToday,
                                modifier = Modifier.weight(1f)
                            )
                            DatePickerField(
                                value = endDateMillis,
                                onDateSelected = { endDateMillis = it },
                                label = "Fin",
                                placeholder = "Selecciona fecha",
                                icon = Icons.Default.Event,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                TaskStatusDropdown(
                    selectedStatus = selectedStatus,
                    onStatusSelected = { selectedStatus = it }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            taskName = ""
                            description = ""
                            startDateMillis = null
                            endDateMillis = null
                            selectedStatus = TaskStatus.WAITING
                            message = ""
                            expandedTaskIndex = null
                            isError = false
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Limpiar")
                    }
                    
                    Button(
                        onClick = {
                            val hasRequiredFields = taskName.isNotBlank() && description.isNotBlank()
                            val hasDates = startDateMillis != null && endDateMillis != null
                            val datesInOrder = hasDates && startDateMillis!! <= endDateMillis!!

                            if (hasRequiredFields && hasDates && datesInOrder) {
                                val task = Task(
                                    taskName,
                                    description,
                                    formatDate(startDateMillis!!),
                                    formatDate(endDateMillis!!),
                                    selectedStatus
                                )
                                taskHistory.add(0, task)
                                expandedTaskIndex = 0
                                message = "¡Tarea registrada con éxito!"
                                isError = false
                            } else if (!hasRequiredFields) {
                                message = "Por favor, completa los campos obligatorios"
                                isError = true
                            } else if (!hasDates) {
                                message = "Selecciona las fechas de inicio y fin"
                                isError = true
                            } else {
                                message = "La fecha de inicio no puede ser posterior a la fecha de fin"
                                isError = true
                            }
                        },
                        modifier = Modifier.weight(1.5f),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Registrar")
                    }
                }
            }
        }

        // Status Message
        AnimatedVisibility(
            visible = message.isNotEmpty(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isError) MaterialTheme.colorScheme.errorContainer 
                                     else MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isError) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isError) MaterialTheme.colorScheme.onErrorContainer 
                                else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = taskHistory.isNotEmpty(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                ),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Historial de Tareas",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${taskHistory.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        taskHistory.forEachIndexed { index, task ->
                            val isExpanded = expandedTaskIndex == index
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = CardDefaults.outlinedCardBorder()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = task.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = { editingTaskIndex = index }) {
                                                Icon(
                                                    imageVector = Icons.Default.Edit,
                                                    contentDescription = "Editar tarea"
                                                )
                                            }
                                            IconButton(onClick = { deletingTaskIndex = index }) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Eliminar tarea"
                                                )
                                            }
                                            FilledTonalIconButton(
                                                onClick = {
                                                    expandedTaskIndex = if (isExpanded) null else index
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                    contentDescription = if (isExpanded) "Contraer" else "Expandir"
                                                )
                                            }
                                        }
                                    }

                                    AnimatedVisibility(
                                        visible = isExpanded,
                                        enter = fadeIn() + expandVertically(),
                                        exit = fadeOut() + shrinkVertically()
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            HorizontalDivider(
                                                thickness = 0.5.dp,
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                            )
                                            TaskDetailItem("NOMBRE", task.name)
                                            TaskDetailItem("DESCRIPCIÓN", task.description)
                                            TaskDetailItem("ESTADO", task.status.label)
                                            Row(modifier = Modifier.fillMaxWidth()) {
                                                TaskDetailItem("INICIO", task.startDate, Modifier.weight(1f))
                                                Spacer(Modifier.width(12.dp))
                                                TaskDetailItem("FIN", task.endDate, Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        editingTaskIndex?.let { index ->
            val taskToEdit = taskHistory.getOrNull(index)
            if (taskToEdit != null) {
                EditTaskDialog(
                    initialTask = taskToEdit,
                    onDismiss = { editingTaskIndex = null },
                    onSave = { updatedTask ->
                        taskHistory[index] = updatedTask
                        message = "Tarea actualizada correctamente"
                        isError = false
                        editingTaskIndex = null
                    },
                    onValidationError = {
                        message = it
                        isError = true
                    }
                )
            }
        }

        deletingTaskIndex?.let { index ->
            val taskToDelete = taskHistory.getOrNull(index)
            if (taskToDelete != null) {
                AlertDialog(
                    onDismissRequest = { deletingTaskIndex = null },
                    title = { Text("Eliminar tarea") },
                    text = { Text("¿Seguro que deseas eliminar \"${taskToDelete.name}\"?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                taskHistory.removeAt(index)
                                expandedTaskIndex = when {
                                    expandedTaskIndex == index -> null
                                    expandedTaskIndex != null && expandedTaskIndex!! > index -> expandedTaskIndex!! - 1
                                    else -> expandedTaskIndex
                                }
                                editingTaskIndex = when {
                                    editingTaskIndex == index -> null
                                    editingTaskIndex != null && editingTaskIndex!! > index -> editingTaskIndex!! - 1
                                    else -> editingTaskIndex
                                }
                                deletingTaskIndex = null
                                message = "Tarea eliminada correctamente"
                                isError = false
                            }
                        ) {
                            Text("Eliminar")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { deletingTaskIndex = null }) {
                            Text("Cancelar")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Default,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { 
            Text(
                placeholder, 
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            ) 
        },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary) },
        modifier = modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(
            imeAction = imeAction,
            keyboardType = KeyboardType.Text
        ),
        singleLine = singleLine,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
@Suppress("UNUSED_VALUE")
@OptIn(ExperimentalMaterial3Api::class)
fun DatePickerField(
    value: Long?,
    onDateSelected: (Long) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val showPicker = remember { mutableStateOf(false) }

    if (showPicker.value) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = value)

        DatePickerDialog(
            onDismissRequest = { showPicker.value = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let(onDateSelected)
                        showPicker.value = false
                    },
                    enabled = datePickerState.selectedDateMillis != null
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker.value = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    OutlinedTextField(
        value = value?.let(::formatDate) ?: "",
        onValueChange = { },
        label = { Text(label) },
        placeholder = {
            Text(
                placeholder,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            )
        },
        leadingIcon = {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        },
        trailingIcon = {
            IconButton(onClick = { showPicker.value = true }) {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Abrir calendario"
                )
            }
        },
        readOnly = true,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TaskStatusDropdown(
    selectedStatus: TaskStatus,
    onStatusSelected: (TaskStatus) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedStatus.label,
            onValueChange = { },
            readOnly = true,
            label = { Text("Estado de la tarea") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            TaskStatus.entries.forEach { status ->
                DropdownMenuItem(
                    text = { Text(status.label) },
                    onClick = {
                        onStatusSelected(status)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun EditTaskDialog(
    initialTask: Task,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit,
    onValidationError: (String) -> Unit
) {
    var taskName by remember(initialTask) { mutableStateOf(initialTask.name) }
    var description by remember(initialTask) { mutableStateOf(initialTask.description) }
    var startDateMillis by remember(initialTask) { mutableStateOf(parseDateToMillis(initialTask.startDate)) }
    var endDateMillis by remember(initialTask) { mutableStateOf(parseDateToMillis(initialTask.endDate)) }
    var selectedStatus by remember(initialTask) { mutableStateOf(initialTask.status) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar tarea") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                CustomTextField(
                    value = taskName,
                    onValueChange = { taskName = it },
                    label = "Nombre de la tarea",
                    placeholder = "Ej. Estudiar para examen",
                    icon = Icons.Default.Edit,
                    imeAction = ImeAction.Next
                )

                CustomTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Descripción",
                    placeholder = "¿Qué debes hacer?",
                    icon = Icons.Default.Description,
                    imeAction = ImeAction.Next,
                    singleLine = false
                )

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    if (maxWidth < 360.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DatePickerField(
                                value = startDateMillis,
                                onDateSelected = { startDateMillis = it },
                                label = "Inicio",
                                placeholder = "Selecciona fecha",
                                icon = Icons.Default.CalendarToday
                            )
                            DatePickerField(
                                value = endDateMillis,
                                onDateSelected = { endDateMillis = it },
                                label = "Fin",
                                placeholder = "Selecciona fecha",
                                icon = Icons.Default.Event
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DatePickerField(
                                value = startDateMillis,
                                onDateSelected = { startDateMillis = it },
                                label = "Inicio",
                                placeholder = "Selecciona fecha",
                                icon = Icons.Default.CalendarToday,
                                modifier = Modifier.weight(1f)
                            )
                            DatePickerField(
                                value = endDateMillis,
                                onDateSelected = { endDateMillis = it },
                                label = "Fin",
                                placeholder = "Selecciona fecha",
                                icon = Icons.Default.Event,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                TaskStatusDropdown(
                    selectedStatus = selectedStatus,
                    onStatusSelected = { selectedStatus = it }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val hasRequiredFields = taskName.isNotBlank() && description.isNotBlank()
                    val hasDates = startDateMillis != null && endDateMillis != null
                    val datesInOrder = hasDates && startDateMillis!! <= endDateMillis!!

                    if (hasRequiredFields && hasDates && datesInOrder) {
                        onSave(
                            Task(
                                name = taskName,
                                description = description,
                                startDate = formatDate(startDateMillis!!),
                                endDate = formatDate(endDateMillis!!),
                                status = selectedStatus
                            )
                        )
                    } else if (!hasRequiredFields) {
                        onValidationError("Por favor, completa los campos obligatorios")
                    } else if (!hasDates) {
                        onValidationError("Selecciona las fechas de inicio y fin")
                    } else {
                        onValidationError("La fecha de inicio no puede ser posterior a la fecha de fin")
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

private fun formatDate(dateMillis: Long): String {
    return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(dateMillis))
}

private fun parseDateToMillis(dateText: String): Long? {
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
        isLenient = false
    }
    return formatter.parse(dateText)?.time
}

@Composable
fun TaskDetailItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.secondary
            ,maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value.ifBlank { "No definida" },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TaskAppPreview() {
    MisTareasAppTheme {
        Surface {
            TaskApp()
        }
    }
}
