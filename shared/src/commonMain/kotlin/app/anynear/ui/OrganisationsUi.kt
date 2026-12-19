package app.anynear.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import app.anynear.mesh.PeerId
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import app.anynear.anmp.core.Organisation
import app.anynear.app.AppController
import app.anynear.i18n.texts
import kotlinx.coroutines.launch

/**
 * The organisations this person is linked to (ADR 0130 §4), in „Mein Profil“. There may be several; each has its
 * own row and is left on its own. Nothing is shown to a person without an organisation. The list comes from the
 * core and is there without a connection; only leaving needs one.
 */
@Composable
internal fun OrganisationsSection(controller: AppController) {
    val orgs by controller.organisations.collectAsState()
    var leaving by remember { mutableStateOf<Organisation?>(null) }
    LaunchedEffect(Unit) { controller.refreshOrganisations() }
    var linking by remember { mutableStateOf(false) }
    AppSection(texts.login.orgsTitle, footer = if (orgs.isEmpty()) texts.login.orgsNoneFooter else texts.login.orgsFooter) {
        orgs.forEach { o ->
            AppRow(
                title = o.name.ifBlank { o.org.take(8) },
                subtitle = if (o.gone) texts.login.orgGone else texts.login.orgMember(o.memberName, o.memberEmail).ifBlank { null },
                icon = AppIcons.Person,
                trailing = { AppButton(if (o.gone) texts.login.orgRemove else texts.login.orgLeave, { leaving = o }, kind = ButtonKind.Quiet) },
            )
        }
        // Linking starts on the page of the organisation (invitation or profile there), which shows the code.
        AppRow(title = texts.login.orgLinkRow, subtitle = texts.login.orgLinkHint, icon = AppIcons.Kamera, onClick = { linking = true })
    }
    if (linking) QrScanDialog(controller, help = texts.login.orgLinkScanHelp) { linking = false }
    leaving?.let { o -> LeaveOrganisationDialog(controller, o) { leaving = null } }
}

@Composable
private fun LeaveOrganisationDialog(controller: AppController, o: Organisation, onDismiss: () -> Unit) {
    val name = o.name.ifBlank { o.org.take(8) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    // Leaving ends the sign-in at the organisation for every own device: only after the device lock.
    val leave = rememberLockCheck {
        scope.launch {
            busy = true
            error = controller.leaveOrganisation(o.org)
            busy = false
            if (error == null) {
                controller.showNotice(texts.login.orgLeft(name))
                onDismiss()
            }
        }
    }
    AppDialog(
        onDismissRequest = onDismiss,
        title = { Text(texts.login.orgLeaveTitle(name)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (o.gone) texts.login.orgGoneText else texts.login.orgLeaveText)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (busy) CircularProgressIndicator()
            }
        },
        confirmButton = { AppButton(if (o.gone) texts.login.orgRemove else texts.login.orgLeave, { if (!busy) leave(texts.login.orgLeaveReason(name)) }, kind = ButtonKind.Danger) },
        dismissButton = { AppButton(texts.common.cancel, onDismiss, kind = ButtonKind.Quiet) },
    )
}

/**
 * The profiles of the person, from the own picture in the tab bar (ADR 0130 §4): a sheet from below with the private
 * profile and one row per organisation; a tap switches, and the whole app follows. Below them the way to link another
 * organisation and to the own profile. A sheet, not a dialog: it is a place to choose from, nothing to confirm.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SideSwitchSheet(controller: AppController, onDismiss: () -> Unit, onOpenProfile: () -> Unit, onSwitched: () -> Unit) {
    val orgs by controller.organisations.collectAsState()
    val active by controller.activeOrg.collectAsState()
    val unread by controller.sideUnread.collectAsState()
    val ownName by controller.ownName.collectAsState()
    val ownImage by controller.ownImage.collectAsState()
    val ownDevice by controller.myDeviceId.collectAsState()
    var linking by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    fun choose(org: String) {
        if (org != active) {
            controller.setActiveOrg(org)
            onSwitched()
        }
        onDismiss()
    }
    val state: @Composable (String) -> Unit = { org ->
        val n = unread[org] ?: 0
        when {
            org == active -> Icon(AppIcons.Haken, contentDescription = texts.login.sideActive, tint = scheme.secondary)
            n > 0 -> Text(n.toString(), style = MaterialTheme.typography.labelLarge, color = scheme.secondary)
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = scheme.surface) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
            Text(texts.login.sideSwitchTitle, Modifier.padding(horizontal = 20.dp, vertical = 8.dp), style = MaterialTheme.typography.titleMedium)
            AppRow(
                title = ownName.ifBlank { texts.login.sidePrivate },
                subtitle = texts.login.sidePrivate,
                leading = { PersonAvatar(controller, PeerId.device(ownDevice.orEmpty()), ownImage, 40.dp) },
                trailing = { state("") },
                onClick = { choose("") },
            )
            orgs.forEach { o ->
                AppRow(
                    title = o.name.ifBlank { o.org.take(8) },
                    subtitle = o.memberEmail.ifBlank { o.memberName }.ifBlank { null },
                    leading = { PersonAvatar(controller, o.org, isCircle = true, image = null, size = 40.dp) },
                    trailing = { state(o.org) },
                    onClick = { choose(o.org) },
                )
            }
            // A profile that is not there yet: a dashed circle with a plus where the others have their picture.
            AppRow(title = texts.login.orgLinkRow, subtitle = texts.login.orgLinkHint, leading = { AddProfileAvatar(40.dp) }, onClick = { linking = true })
            AppRow(title = texts.settings.myProfile, icon = AppIcons.Person, chevron = true, onClick = { onDismiss(); onOpenProfile() })
        }
    }
    if (linking) QrScanDialog(controller, help = texts.login.orgLinkScanHelp) { linking = false; onDismiss() }
}

@Composable
private fun AddProfileAvatar(size: Dp) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        Modifier.size(size).drawBehind {
            val stroke = 1.5.dp.toPx()
            drawCircle(color, radius = (this.size.minDimension - stroke) / 2, style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))))
        },
        contentAlignment = Alignment.Center,
    ) { Icon(AppIcons.Plus, contentDescription = null, tint = color, modifier = Modifier.size(size / 2)) }
}

/** Slot for „Gehört zu“ on the page of a channel, which does not know the controller; set in [App]. */
internal val LocalChannelSide = androidx.compose.runtime.staticCompositionLocalOf<(@Composable (channelId: String) -> Unit)?> { null }

/** „Gehört zu“ on the page of a circle ([circleId]) or a person ([peer]): private or one of the organisations. */
@Composable
internal fun SideRow(controller: AppController, circleId: String? = null, peer: String? = null, channelId: String? = null) {
    val orgs by controller.organisations.collectAsState()
    var picking by remember { mutableStateOf(false) }
    var side by remember(circleId, peer, channelId) { mutableStateOf(circleId?.let(controller::sideOfCircle) ?: channelId?.let(controller::sideOfChannel) ?: peer?.let(controller::sideOfPeer).orEmpty()) }
    if (orgs.isEmpty()) return
    val options = listOf("" to texts.login.sidePrivate) + orgs.map { it.org to it.name.ifBlank { it.org.take(8) } }
    AppSection {
        AppRow(title = texts.login.sideRow, subtitle = options.firstOrNull { it.first == side }?.second, icon = AppIcons.Kreis, chevron = true, onClick = { picking = true })
    }
    if (picking) {
        ChoiceDialog(
            title = texts.login.sideTitle,
            options = options,
            selected = side,
            onDismiss = { picking = false },
            footer = { Text(texts.login.sideFooter, style = MaterialTheme.typography.bodySmall) },
        ) { org ->
            side = org
            circleId?.let { controller.moveCircle(it, org) } ?: channelId?.let { controller.moveChannel(it, org) } ?: peer?.let { controller.movePeer(it, org) }
            picking = false
        }
    }
}
