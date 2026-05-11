package com.jeevabindu.app

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.core.net.toUri
import androidx.activity.compose.setContent
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.jeevabindu.app.data.model.UserProfile
import com.jeevabindu.app.ui.components.LocationPickerActivity
import com.jeevabindu.app.ui.screens.*
import com.jeevabindu.app.ui.theme.*
import com.jeevabindu.app.viewmodel.MainViewModel
import com.jeevabindu.app.viewmodel.Screen
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JeevaBinduTheme {
                JeevaBinduMain()
            }
        }
    }
}

@Composable
fun JeevaBinduMain(vm: MainViewModel = viewModel()) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val scope = rememberCoroutineScope()

    val screen by vm.screen.collectAsStateWithLifecycle()
    val profile by vm.profile.collectAsStateWithLifecycle()
    val alerts by vm.alerts.collectAsStateWithLifecycle()
    val donors by vm.donors.collectAsStateWithLifecycle()
    val chatMessages by vm.chatMessages.collectAsStateWithLifecycle()
    val isChatLoading by vm.isChatLoading.collectAsStateWithLifecycle()
    val isLoading by vm.isLoading.collectAsStateWithLifecycle()
    val isUpdating by vm.isUpdating.collectAsStateWithLifecycle()

    // Listen to auth state
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { fa ->
            vm.onAuthStateChanged(fa.currentUser)
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    // Credential Manager (modern Google Sign-In)
    val credentialManager = remember { CredentialManager.create(context.applicationContext) }

    fun Context.findActivity(): Activity? {
        var context = this
        while (context is ContextWrapper) {
            if (context is Activity) return context
            context = context.baseContext
        }
        return null
    }

    fun launchGoogleSignIn() {
        val activity = context.findActivity()
        if (activity == null) {
            Log.e("Auth", "Context is not an activity")
            return
        }

        scope.launch {
            vm.setSignInLoading(true)
            try {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false) // show ALL Google accounts on device
                    .setServerClientId(context.getString(R.string.default_web_client_id))
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(
                    request = request,
                    context = activity
                )

                val credential = result.credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                    val firebaseCredential = GoogleAuthProvider.getCredential(
                        googleIdTokenCredential.idToken, null
                    )
                    auth.signInWithCredential(firebaseCredential).await()
                    // Navigation will be handled by AuthStateListener which calls onAuthStateChanged
                } else {
                    Log.e("Auth", "Unexpected credential type: ${credential.type}")
                    vm.setSignInLoading(false)
                }
            } catch (e: GetCredentialCancellationException) {
                Log.d("Auth", "Sign-in cancelled by user")
                vm.setSignInLoading(false)
            } catch (e: Exception) {
                Log.e("Auth", "Google Sign-In failed", e)
                vm.setSignInLoading(false)
            }
        }
    }


    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BrandGray
    ) {
        when (screen) {
            Screen.Landing -> LandingScreen(
                onGoogleSignIn = { launchGoogleSignIn() },
                isLoading = isLoading
            )
            Screen.Onboarding -> {
                val user = auth.currentUser
                if (user != null) {
                    OnboardingScreen(
                        uid = user.uid,
                        displayName = user.displayName ?: "",
                        email = user.email ?: "",
                        onComplete = { vm.saveProfile(it) },
                        isLoading = isLoading
                    )
                } else {
                    // Fallback if user somehow becomes null
                    vm.onAuthStateChanged(null)
                }
            }
            Screen.Main -> {
                val p = profile
                if (p != null) {
                    MainScaffold(
                        profile = p,
                        photoUrl = auth.currentUser?.photoUrl?.toString() ?: "",
                        alerts = alerts,
                        donors = donors,
                        chatMessages = chatMessages,
                        isChatLoading = isChatLoading,
                        isLoading = isLoading,
                        isUpdating = isUpdating,
                        onRespond = { vm.respondToAlert(it) },
                        onResolve = { vm.resolveAlert(it) },
                        onPostAlert = { vm.postAlert(it) },
                        onSaveProfile = {vm.saveProfile(it)},
                        onSendChat = { vm.sendChatMessage(it) },
                        onToggleStatus = { vm.toggleStatus() },
                        onMarkDonated = { vm.markDonated() },
                        onLogout = {
                            auth.signOut()
                            scope.launch {
                                try {
                                    val clearRequest = ClearCredentialStateRequest()
                                    credentialManager.clearCredentialState(clearRequest)
                                } catch (e: Exception) {
                                    Log.e("Auth", "Clear credential state failed", e)
                                }
                            }
                        }
                    )
                } else {
                    // Loading state while profile is being fetched even if screen is Main
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BrandRed)
                    }
                }
            }
        }
    }
}

enum class Tab(val label: String, val icon: ImageVector) {
    Dashboard("Feed", Icons.Default.Favorite),
    Chat("Aware", Icons.Default.Email),
    Profile("Profile", Icons.Default.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    profile: com.jeevabindu.app.data.model.UserProfile,
    photoUrl: String,
    alerts: List<com.jeevabindu.app.data.model.EmergencyAlert>,
    donors: List<com.jeevabindu.app.data.model.UserProfile>,
    chatMessages: List<com.jeevabindu.app.data.model.ChatMessage>,
    isChatLoading: Boolean,
    isLoading: Boolean,
    isUpdating: Boolean,
    onRespond: (String) -> Unit,
    onResolve: (String) -> Unit,
    onPostAlert: (com.jeevabindu.app.data.model.EmergencyAlert) -> Unit,
    onSaveProfile: (com.jeevabindu.app.data.model.UserProfile) -> Unit,
    onSendChat: (String) -> Unit,
    onToggleStatus: () -> Unit,
    onMarkDonated: () -> Unit,
    onLogout: () -> Unit
) {
    var activeTab by remember { mutableStateOf(Tab.Dashboard) }
    var showRequestSheet by remember { mutableStateOf(false) }
    var showUpdateProfileSheet by remember {mutableStateOf(false)}
    var location by remember { mutableStateOf(profile.location) }
    var latitude by remember { mutableStateOf<Double?>(profile.latitude) }
    var longitude by remember { mutableStateOf<Double?>(profile.longitude) }

    val context = androidx.compose.ui.platform.LocalContext.current

    val locationPickerLauncher =
        androidx.activity.compose.rememberLauncherForActivityResult(
            contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == android.app.Activity.RESULT_OK) {

                val data = result.data
                latitude = if (data?.hasExtra("lat") == true)
                    data.getDoubleExtra("lat", 0.0)
                else null

                longitude = if (data?.hasExtra("lng") == true)
                    data.getDoubleExtra("lng", 0.0)
                else null

                location = data?.getStringExtra("locationName")?:"Unknown"
            }
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_droplet),
                            contentDescription = null,
                            tint = BrandRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                "Jeeva-Bindu",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Slate900
                            )
                            Text(
                                "RAPID RESPONSE NETWORK",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Slate400,
                                letterSpacing = 1.2.sp
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { activeTab = Tab.Profile }) {
                        if (photoUrl.isNotEmpty()) {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = "Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(Icons.Default.AccountCircle, contentDescription = null)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = White,
                    titleContentColor = Slate900
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = White.copy(alpha = 0.95f),
                tonalElevation = 0.dp,
                modifier = Modifier
            ) {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        icon = {
                            Icon(
                                tab.icon,
                                contentDescription = tab.label,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                tab.label.uppercase(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrandRed,
                            selectedTextColor = BrandRed,
                            indicatorColor = Red50,
                            unselectedIconColor = Slate400,
                            unselectedTextColor = Slate400
                        )
                    )
                }
            }
        },
        containerColor = BrandGray
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(200))
                },
                label = "tabContent"
            ) { tab ->
                when (tab) {
                    Tab.Dashboard -> DashboardScreen(
                        alerts = alerts,
                        donors = donors,
                        currentUser = profile,
                        onOpenMaps = { lat, lng ->

                            if (lat == null || lng == null) return@DashboardScreen

                            val gmmIntentUri =
                                "google.navigation:q=$lat,$lng&mode=d".toUri()

                            val mapIntent = Intent(
                                Intent.ACTION_VIEW,
                                gmmIntentUri
                            ).apply {
                                setPackage("com.google.android.apps.maps")
                            }

                            if (mapIntent.resolveActivity(context.packageManager) != null) {
                                context.startActivity(mapIntent)
                            } else {

                                // Fallback browser maps
                                val webUri =
                                    "https://www.google.com/maps/dir/?api=1&destination=$lat,$lng".toUri()

                                val webIntent = Intent(Intent.ACTION_VIEW, webUri)

                                context.startActivity(webIntent)
                            }
                        },
                        onRespond = onRespond,
                        onResolve = onResolve,
                        onRequest = { showRequestSheet = true }
                    )
                    Tab.Chat -> AwarenessChatScreen(
                        user = profile,
                        messages = chatMessages,
                        onSend = onSendChat,
                        isLoading = isChatLoading
                    )
                    Tab.Profile -> ProfileScreen(
                        user = profile,
                        photoUrl = photoUrl,
                        onToggleStatus = onToggleStatus,
                        onMarkDonated = onMarkDonated,
                        onRequest = {showUpdateProfileSheet=true},
                        onLogout = onLogout,
                        isUpdating = isUpdating
                    )
                }
            }
        }

        if (showRequestSheet) {
            RequestBottomSheet(
                currentUser = profile,
                latitude = latitude,
                longitude = longitude,
                location= location,
                onPickLocation = {
                    val intent = android.content.Intent(
                        context,
                        LocationPickerActivity::class.java
                    )
                    locationPickerLauncher.launch(intent)
                },
                onDismiss = { showRequestSheet = false },
                onSubmit = {
                    onPostAlert(it)
                    showRequestSheet = false
                },
                isLoading = isLoading
            )
        }

        if (showUpdateProfileSheet) {
            UpdateProfileSheet(
                currentUser = profile,
                latitude = latitude,
                longitude = longitude,
                location= location,
                onDismiss = { showUpdateProfileSheet = false },
                onPickLocation = {
                    val intent = android.content.Intent(
                        context,
                        LocationPickerActivity::class.java
                    )
                    locationPickerLauncher.launch(intent)
                },
                onSubmit = {
                    onSaveProfile(it)
                    showUpdateProfileSheet = false
                },
                isLoading = isLoading
            )
        }
    }
}
