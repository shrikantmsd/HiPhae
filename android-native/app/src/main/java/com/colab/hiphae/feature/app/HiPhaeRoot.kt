package com.colab.hiphae.feature.app
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.colab.hiphae.core.data.*
import kotlinx.coroutines.launch
private enum class Tab(val title:String) { Home("Home"),Health("Health"),Marketplace("Market"),Vault("Vault"),Rewards("Rewards"),More("More") }
data class UiState(val busy:Boolean=false,val signedIn:Boolean=false,val needsFamily:Boolean=false,val families:List<FamilyDto> = emptyList(),val error:String?=null)
class HiPhaeViewModel(private val repo:HiPhaeRepository=HiPhaeRepository()):ViewModel() {
 var ui by mutableStateOf(UiState()); private set
 init { if(SupabaseProvider.configured && runCatching { repo.currentUserId() }.getOrNull()!=null) { ui=ui.copy(signedIn=true); refresh() } }
 fun auth(email:String,password:String,signup:Boolean)=viewModelScope.launch {
  if(!SupabaseProvider.configured){ui=ui.copy(error="Supabase is not configured. Add the project URL and publishable key to Gradle properties.");return@launch}
  if(!email.contains("@") || password.length<8){ui=ui.copy(error="Enter a valid email and password of at least 8 characters.");return@launch}
  ui=ui.copy(busy=true,error=null)
  runCatching { if(signup) repo.signUp(email,password) else repo.signIn(email,password) }
   .onSuccess { val active=repo.currentUserId()!=null; ui=ui.copy(busy=false,signedIn=active,error=if(signup&&!active)"Verify your email, then sign in." else null); if(active) refresh() }
   .onFailure { ui=ui.copy(busy=false,error=it.message ?: "Authentication failed.") }
 }
 fun createFamily(name:String)=viewModelScope.launch {
  if(name.trim().length<2){ui=ui.copy(error="Enter a family name.");return@launch}
  ui=ui.copy(busy=true,error=null)
  runCatching { repo.createFamily(name) }.onSuccess { refresh() }.onFailure { ui=ui.copy(busy=false,error=it.message ?: "Could not create family.") }
 }
 fun refresh()=viewModelScope.launch {
  runCatching { repo.families() }.onSuccess { ui=ui.copy(busy=false,signedIn=true,families=it,needsFamily=it.isEmpty(),error=null) }.onFailure { ui=ui.copy(busy=false,error=it.message ?: "Could not load family data.") }
 }
 fun signOut()=viewModelScope.launch { runCatching { repo.signOut() }; ui=UiState() }
 fun dismissError(){ui=ui.copy(error=null)}
}
@Composable fun HiPhaeRoot(vm:HiPhaeViewModel=viewModel()) {
 val s=vm.ui
 when { !s.signedIn -> AuthScreen(s,vm::auth); s.needsFamily -> FamilyScreen(s,vm::createFamily); else -> Dashboard(s,vm::refresh,vm::signOut) }
 s.error?.let { AlertDialog(onDismissRequest=vm::dismissError,confirmButton={TextButton(onClick=vm::dismissError){Text("OK")}},title={Text("HiPhae")},text={Text(it)}) }
}
@Composable private fun AuthScreen(s:UiState,onAuth:(String,String,Boolean)->Unit) {
 var email by remember { mutableStateOf("") }; var password by remember { mutableStateOf("") }; var signup by remember { mutableStateOf(false) }
 Column(Modifier.fillMaxSize().padding(26.dp),verticalArrangement=Arrangement.Center) {
  Text("HiPhae",style=MaterialTheme.typography.displayMedium); Text("THE HYPHAE NETWORK",color=MaterialTheme.colorScheme.primary)
  Spacer(Modifier.height(28.dp)); Text(if(signup)"Create your account" else "Welcome back",style=MaterialTheme.typography.headlineSmall)
  OutlinedTextField(email,{email=it},Modifier.fillMaxWidth(),label={Text("Email")},singleLine=true)
  OutlinedTextField(password,{password=it},Modifier.fillMaxWidth(),label={Text("Password")},visualTransformation=PasswordVisualTransformation(),singleLine=true)
  Button(onClick={onAuth(email,password,signup)},Modifier.fillMaxWidth(),enabled=!s.busy){Text(if(s.busy)"Please wait…" else if(signup)"Create account" else "Sign in")}
  TextButton(onClick={signup=!signup}){Text(if(signup)"Already registered? Sign in" else "New to HiPhae? Create account")}
 }
}
@Composable private fun FamilyScreen(s:UiState,onCreate:(String)->Unit) {
 var name by remember { mutableStateOf("") }
 Column(Modifier.fillMaxSize().padding(26.dp),verticalArrangement=Arrangement.Center) {
  Text("Create your family",style=MaterialTheme.typography.headlineMedium)
  Text("Set up your private family space. Add members and dependents in the next onboarding milestone.")
  Spacer(Modifier.height(18.dp)); OutlinedTextField(name,{name=it},Modifier.fillMaxWidth(),label={Text("Family name")})
  Button(onClick={onCreate(name)},Modifier.fillMaxWidth(),enabled=!s.busy){Text(if(s.busy)"Creating…" else "Create family")}
 }
}
@Composable private fun Dashboard(s:UiState,refresh:()->Unit,signOut:()->Unit) {
 var tab by remember { mutableStateOf(Tab.Home) }
 val icons=listOf(Icons.Outlined.Home,Icons.Outlined.FavoriteBorder,Icons.Outlined.ShoppingBag,Icons.Outlined.Shield,Icons.Outlined.CardGiftcard,Icons.Outlined.Menu)
 Scaffold(bottomBar={NavigationBar { Tab.entries.forEachIndexed { i,t -> NavigationBarItem(selected=tab==t,onClick={tab=t},icon={Icon(icons[i],contentDescription=t.title)},label={Text(t.title)}) } }}) { pad ->
  Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(22.dp)) {
   Text("HiPhae",style=MaterialTheme.typography.headlineLarge); Text("THE HYPHAE NETWORK",color=MaterialTheme.colorScheme.primary)
   Spacer(Modifier.height(24.dp))
   when(tab) {
    Tab.Home -> { Text("Your family ecosystem",style=MaterialTheme.typography.headlineSmall); Spacer(Modifier.height(12.dp)); Card(Modifier.fillMaxWidth()){Column(Modifier.padding(18.dp)){Text("Connected family spaces",style=MaterialTheme.typography.titleMedium);s.families.forEach{Text("• "+it.name,Modifier.padding(top=8.dp))}}}; Spacer(Modifier.height(18.dp)); OutlinedButton(onClick=refresh){Text("Refresh dashboard")} }
    Tab.Health -> { Text("Family health",style=MaterialTheme.typography.headlineSmall); Text("Health profiles, appointments and medications.",color=MaterialTheme.colorScheme.onSurfaceVariant) }
    Tab.Marketplace -> MarketplaceScreen()
    Tab.Vault -> { Text("The Vault",style=MaterialTheme.typography.headlineSmall); Text("Secure documents, policies, invoices and reports.",color=MaterialTheme.colorScheme.onSurfaceVariant) }
    Tab.Rewards -> { Text("Family rewards",style=MaterialTheme.typography.headlineSmall); Text("Wellness activities and family achievements.",color=MaterialTheme.colorScheme.onSurfaceVariant) }
    Tab.More -> { Text("More from HiPhae",style=MaterialTheme.typography.headlineSmall); Text("Family settings, privacy and integrations.",color=MaterialTheme.colorScheme.onSurfaceVariant) }
   }
   Spacer(Modifier.height(18.dp)); TextButton(onClick=signOut){Text("Sign out")}
  }
 }
}
@Composable private fun MarketplaceScreen() {
 val categories=listOf("All","Insurance","Medical devices","Diagnostics","Home care","Wellness")
 var selected by remember { mutableStateOf("All") }
 Text("Marketplace",style=MaterialTheme.typography.headlineSmall)
 Text("Products and services for every stage of family health.",color=MaterialTheme.colorScheme.onSurfaceVariant)
 Spacer(Modifier.height(16.dp))
 Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
  categories.forEach { category -> FilterChip(selected=selected==category,onClick={selected=category},label={Text(category)}) }
 }
 Spacer(Modifier.height(16.dp)); Text("Explore categories",style=MaterialTheme.typography.titleMedium)
 val tiles=listOf("Insurance" to "Health, family and senior-care protection","Medical devices" to "Monitoring devices and home diagnostics","Diagnostics" to "Lab tests and home sample collection","Home care" to "Equipment rentals and care services","Wellness" to "Preventive health and wellness products")
 tiles.filter { selected=="All" || it.first==selected }.forEach { (title,description) ->
  Card(Modifier.fillMaxWidth().padding(bottom=10.dp)) { Column(Modifier.padding(16.dp)) { Text(title,style=MaterialTheme.typography.titleMedium); Text(description,color=MaterialTheme.colorScheme.onSurfaceVariant); Text("Partner and product listings will appear here.",style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.primary) } }
 }
 Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) { Text("Trusted partner marketplace",style=MaterialTheme.typography.titleMedium); Text("Verified businesses and eligible individual providers, with platform checkout or direct vendor payment where permitted.",color=MaterialTheme.colorScheme.onSurfaceVariant) } }
}
