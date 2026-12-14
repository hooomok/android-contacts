package ru.yandex.practicum.contacts.presentation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.yandex.practicum.contacts.R
import ru.yandex.practicum.contacts.data.models.Contact
import ru.yandex.practicum.contacts.presentation.ui.theme.ContactsTheme

class ContactActivity : ComponentActivity() {
    companion object {
        fun intent(context: Context, contact: Contact) =
            Intent(context, ContactActivity::class.java)
                .putExtra(Intent.EXTRA_TITLE, contact.displayName)
                .putExtra(Intent.EXTRA_PHONE_NUMBER, contact.phoneNumber)
                .putExtra(Intent.EXTRA_EMAIL, contact.email)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val phone = intent.getStringExtra(Intent.EXTRA_PHONE_NUMBER).orEmpty()
        val email = intent.getStringExtra(Intent.EXTRA_EMAIL)
        val name = intent.getStringExtra(Intent.EXTRA_TITLE).orEmpty()
        setContent {
            ContactsTheme {
                ContactScreen(
                    name, phone, email,
                    onBack = { finish() },
                    onDial = { openDialer(phone) },
                    onEmail = {
                        openExternal(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + Uri.encode(email.orEmpty(), "@"))))
                    }
                )
            }
        }
    }
}

internal fun Context.openDialer(phone: String) {
    openExternal(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null)))
}

private fun Context.openExternal(action: Intent) {
    try {
        startActivity(action)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, R.string.no_handler, Toast.LENGTH_SHORT).show()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContactScreen(
    name: String,
    phone: String,
    email: String?,
    onBack: () -> Unit,
    onDial: () -> Unit,
    onEmail: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.contact_details)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                }
            )
        }
    ) { insets ->
        Column(
            modifier = Modifier.fillMaxSize().padding(insets)
                .verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_avatar),
                contentDescription = null,
                modifier = Modifier.size(96.dp),
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
            )
            Text(name, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            if (phone != name) Text(phone, style = MaterialTheme.typography.titleMedium)
            if (email != null) Text(email, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Button(onClick = onDial, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Phone, null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.dial))
            }
            OutlinedButton(onClick = onEmail, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Email, null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.write_email))
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Preview(widthDp = 640, heightDp = 360, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ContactPreview() {
    ContactsTheme {
        ContactScreen("Анна Орлова", "+7 900 000-00-00", "anna@example.com", {}, {}, {})
    }
}
