package com.example.contactapp.ui

import android.content.ActivityNotFoundException
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.example.contactapp.R
import com.example.contactapp.data.entity.Contact
import com.example.contactapp.utils.CameraHelper
import com.example.contactapp.utils.ContactValidator
import com.example.contactapp.utils.ValidationResult
import com.example.contactapp.viewmodel.ContactViewModel
import com.example.contactapp.viewmodel.OperationEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditContactScreen(
    contactId: Int,
    viewModel: ContactViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val existingContact by viewModel.getContactById(contactId).observeAsState()
    val isSaving by viewModel.isSaving.observeAsState(false)
    val operationEvent by viewModel.operationEvent.observeAsState()

    var initialized by rememberSaveable(contactId) { mutableStateOf(false) }
    var fullName by rememberSaveable(contactId) { mutableStateOf("") }
    var phoneNumber by rememberSaveable(contactId) { mutableStateOf("") }
    var email by rememberSaveable(contactId) { mutableStateOf("") }
    var address by rememberSaveable(contactId) { mutableStateOf("") }
    var notes by rememberSaveable(contactId) { mutableStateOf("") }
    var groupName by rememberSaveable(contactId) { mutableStateOf(Contact.DEFAULT_GROUP) }
    var isFavorite by rememberSaveable(contactId) { mutableStateOf(false) }

    var originalAvatarPath by rememberSaveable(contactId) { mutableStateOf<String?>(null) }
    var avatarPath by rememberSaveable(contactId) { mutableStateOf<String?>(null) }
    var pendingCameraPath by rememberSaveable(contactId) { mutableStateOf<String?>(null) }
    var submittedOnce by rememberSaveable(contactId) { mutableStateOf(false) }
    var duplicateWarning by remember { mutableStateOf<OperationEvent.DuplicateFound?>(null) }

    // Populate form state exactly once so unsaved edits survive screen rotation
    LaunchedEffect(existingContact) {
        val loaded = existingContact
        if (loaded != null && !initialized) {
            fullName = loaded.fullName
            phoneNumber = loaded.phoneNumber
            email = loaded.email
            address = loaded.address
            notes = loaded.notes
            groupName = loaded.groupName
            isFavorite = loaded.isFavorite
            originalAvatarPath = loaded.avatarPath
            avatarPath = loaded.avatarPath
            initialized = true
        }
    }

    val takePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val capturedPath = pendingCameraPath
        pendingCameraPath = null
        if (success && !capturedPath.isNullOrBlank()) {
            val previous = avatarPath
            avatarPath = capturedPath
            // Never delete originalAvatarPath here — only delete unsaved temp replacements
            if (!previous.isNullOrBlank() && previous != originalAvatarPath && previous != capturedPath) {
                scope.launch(Dispatchers.IO) {
                    CameraHelper.deleteAvatarFile(context.applicationContext, previous)
                }
            }
        } else {
            scope.launch(Dispatchers.IO) {
                CameraHelper.deleteAvatarFile(context.applicationContext, capturedPath)
            }
        }
    }

    val pickGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val copiedPath = withContext(Dispatchers.IO) {
                    CameraHelper.copyUriToAvatarFile(context.applicationContext, uri)
                }
                if (copiedPath != null) {
                    val previous = avatarPath
                    avatarPath = copiedPath
                    if (!previous.isNullOrBlank() && previous != originalAvatarPath && previous != copiedPath) {
                        withContext(Dispatchers.IO) {
                            CameraHelper.deleteAvatarFile(context.applicationContext, previous)
                        }
                    }
                } else {
                    snackbarHostState.showSnackbar("Could not read selected image.")
                }
            }
        }
    }

    fun cleanupUnsavedAndGoBack() {
        val unsavedNewAvatar = avatarPath?.takeIf { it != originalAvatarPath }
        val unsavedTemp = pendingCameraPath
        scope.launch(Dispatchers.IO) {
            CameraHelper.deleteAvatarFile(context.applicationContext, unsavedNewAvatar)
            CameraHelper.deleteAvatarFile(context.applicationContext, unsavedTemp)
        }
        onBack()
    }

    BackHandler(onBack = ::cleanupUnsavedAndGoBack)

    LaunchedEffect(operationEvent) {
        when (val event = operationEvent) {
            is OperationEvent.Updated -> {
                viewModel.consumeOperationEvent()
                onBack()
            }
            is OperationEvent.DuplicateFound -> {
                duplicateWarning = event
                viewModel.consumeOperationEvent()
            }
            is OperationEvent.Error -> {
                snackbarHostState.showSnackbar(event.message)
                viewModel.consumeOperationEvent()
            }
            else -> Unit
        }
    }

    val validation = if (submittedOnce) {
        ContactValidator.validate(fullName, phoneNumber, email)
    } else {
        ValidationResult()
    }

    fun buildUpdatedContact(): Contact? {
        val loaded = existingContact ?: return null
        // Preserve exact ID so Room updates the existing row instead of inserting a new one
        return loaded.copy(
            fullName = fullName,
            phoneNumber = phoneNumber,
            email = email,
            address = address,
            notes = notes,
            avatarPath = avatarPath,
            isFavorite = isFavorite,
            groupName = groupName
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit contact") },
                navigationIcon = {
                    IconButton(onClick = ::cleanupUnsavedAndGoBack) {
                        Icon(painterResource(R.drawable.ic_back), contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (!initialized && existingContact == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        ContactFormContent(
            fullName = fullName,
            phoneNumber = phoneNumber,
            email = email,
            address = address,
            notes = notes,
            groupName = groupName,
            isFavorite = isFavorite,
            avatarPath = avatarPath,
            validation = validation,
            isSaving = isSaving,
            submitLabel = "Save changes",
            cameraButtonLabel = "Change photo",
            onFullNameChange = { fullName = it },
            onPhoneChange = { phoneNumber = it },
            onEmailChange = { email = it },
            onAddressChange = { address = it },
            onNotesChange = { notes = it },
            onGroupChange = { groupName = it },
            onFavoriteChange = { isFavorite = it },
            onTakePhotoClick = {
                try {
                    val file = CameraHelper.createAvatarFile(context)
                    val uri = CameraHelper.getUriForFile(context, file)
                    pendingCameraPath = file.absolutePath
                    takePhotoLauncher.launch(uri)
                } catch (_: ActivityNotFoundException) {
                    CameraHelper.deleteAvatarFile(context, pendingCameraPath)
                    pendingCameraPath = null
                    scope.launch { snackbarHostState.showSnackbar("No camera app available.") }
                } catch (e: Exception) {
                    CameraHelper.deleteAvatarFile(context, pendingCameraPath)
                    pendingCameraPath = null
                    scope.launch {
                        snackbarHostState.showSnackbar(e.message ?: "Unable to launch camera.")
                    }
                }
            },
            onPickGalleryClick = {
                try {
                    pickGalleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                } catch (_: ActivityNotFoundException) {
                    scope.launch { snackbarHostState.showSnackbar("No photo picker available.") }
                }
            },
            onRemovePhotoClick = {
                val previous = avatarPath
                avatarPath = null
                if (!previous.isNullOrBlank() && previous != originalAvatarPath) {
                    scope.launch(Dispatchers.IO) {
                        CameraHelper.deleteAvatarFile(context.applicationContext, previous)
                    }
                }
            },
            onSubmitClick = {
                submittedOnce = true
                if (ContactValidator.validate(fullName, phoneNumber, email).isValid) {
                    buildUpdatedContact()?.let { updated ->
                        viewModel.updateContact(
                            contact = updated,
                            oldAvatarPathToDelete = originalAvatarPath,
                            appContext = context.applicationContext
                        )
                    }
                }
            },
            modifier = Modifier.padding(innerPadding)
        )

        duplicateWarning?.let { warning ->
            AlertDialog(
                onDismissRequest = { duplicateWarning = null },
                title = { Text("Duplicate phone number") },
                text = {
                    Text(
                        "\"${warning.existingName}\" already uses ${warning.existingPhone}. " +
                            "Do you still want to save these changes?"
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            duplicateWarning = null
                            buildUpdatedContact()?.let { updated ->
                                viewModel.updateContact(
                                    contact = updated,
                                    oldAvatarPathToDelete = originalAvatarPath,
                                    appContext = context.applicationContext,
                                    ignoreDuplicate = true
                                )
                            }
                        }
                    ) {
                        Text("Save anyway")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { duplicateWarning = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
