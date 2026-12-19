package app.anynear.i18n

/** Login with anynear at a service (ADR 0122). */
interface LoginTexts {
    fun title(service: String): String
    val loading: String
    val nameLabel: String
    val nameHint: String
    val pickNumber: String
    val footnote: String
    fun reason(service: String): String
    val confirming: String
    fun done(service: String): String
    val needsLock: String
    val wrongNumber: String
    val expired: String
    val rejected: String
    val tooMany: String
    val offline: String
    val noChain: String
    val badName: String
    val invalid: String
    val notSetUp: String

    // Organisations (ADR 0130): linking this identity to a membership, signing in as a member.
    fun linkTitle(org: String): String
    fun linkAs(name: String, email: String): String
    val linkFootnote: String
    fun linkReason(org: String): String
    fun linkDone(org: String): String
    val linkedTitle: String
    fun orgLine(org: String): String
    val orgFootnote: String
    val orgRejected: String

    // The organisations of this person in „Mein Profil“: there may be several.
    val orgsTitle: String
    val orgsFooter: String
    fun orgMember(name: String, email: String): String
    val orgGone: String
    val orgLeave: String
    val orgRemove: String
    fun orgLeaveTitle(org: String): String
    val orgLeaveText: String
    val orgGoneText: String
    fun orgLeaveReason(org: String): String
    fun orgLeft(org: String): String
    val orgLeaveOffline: String
    val orgLeaveRejected: String

    // The switch between private and the organisations, and where a circle or contact belongs.
    val sidePrivate: String
    val sideRow: String
    val sideTitle: String
    val sideFooter: String
    val sideSwitchTitle: String
    val sideActive: String
    val orgsNoneFooter: String
    val orgLinkRow: String
    val orgLinkHint: String
    val orgLinkScanHelp: String
}

internal object LoginTextsDe : LoginTexts {
    override fun title(service: String) = "Bei $service anmelden?"
    override val loading = "Anmeldung wird geladen …"
    override val nameLabel = "Dein Name dort"
    override val nameHint = "So sehen dich andere dort. 1 bis 40 Zeichen."
    override val pickNumber = "Tippe auf die Zahl, die auf der Seite steht."
    override val footnote = "Ohne Passwort und ohne E-Mail-Adresse. Der Dienst erfährt nur diesen Namen."
    override fun reason(service: String) = "Bei $service anmelden"
    override val confirming = "Wird bestätigt …"
    override fun done(service: String) = "Du bist bei $service angemeldet. Die Seite geht von selbst weiter."
    override val needsLock = "Richte zuerst eine Gerätesperre ein (PIN, Muster oder Fingerabdruck)."
    override val wrongNumber = "Das war nicht die Zahl von der Seite. Starte die Anmeldung dort neu."
    override val expired = "Die Anmeldung ist abgelaufen. Starte sie auf der Seite neu."
    override val rejected = "Die Anmeldung hat nicht geklappt. Prüfe, ob Datum und Uhrzeit auf deinem Handy stimmen."
    override val tooMany = "Zu viele Versuche. Warte eine Minute und versuch es dann noch einmal."
    override val offline = "Gerade keine Verbindung. Versuch es gleich noch einmal."
    override val noChain = "Mit diesem Gerät geht die Anmeldung gerade nicht. Starte anynear neu und versuch es noch einmal."
    override val badName = "Dein Name dort braucht 1 bis 40 Zeichen."
    override val invalid = "Dieser Anmelde-Link funktioniert nicht."
    override val notSetUp = "Richte anynear zuerst ein. Danach kannst du dich anmelden."
    override fun linkTitle(org: String) = "Mit $org verknüpfen?"
    override fun linkAs(name: String, email: String) = if (email.isEmpty()) "Du verknüpfst dich als $name." else "Du verknüpfst dich als $name ($email)."
    override val linkFootnote = "Danach meldest du dich bei dieser Organisation mit anynear an. Deine Kontakte und Nachrichten sieht sie nicht."
    override fun linkReason(org: String) = "Mit $org verknüpfen"
    override fun linkDone(org: String) = "Du bist mit $org verknüpft. Die Seite geht von selbst weiter."
    override val linkedTitle = "Verknüpft"
    override fun orgLine(org: String) = "Als Mitglied von $org"
    override val orgFootnote = "Ohne Passwort. Die Organisation kennt dich als ihr Mitglied; deine Kontakte und Nachrichten sieht sie nicht."
    override val orgRejected = "Das hat nicht geklappt. Entweder ist anynear mit dieser Organisation nicht verknüpft, oder Datum und Uhrzeit auf deinem Handy stimmen nicht."
    override val orgsTitle = "Organisationen"
    override val orgsFooter = "Mit diesen Organisationen bist du verknüpft und meldest dich dort mit anynear an."
    override fun orgMember(name: String, email: String) = listOf(name, email).filter { it.isNotBlank() }.joinToString(" · ")
    override val orgGone = "Kein Zugang mehr"
    override val orgLeave = "Verlassen"
    override val orgRemove = "Entfernen"
    override fun orgLeaveTitle(org: String) = "$org verlassen?"
    override val orgLeaveText = "Du kannst dich dort danach nicht mehr mit anynear anmelden. Kreise und Kontakte dieser Organisation verschwinden aus der App, auf all deinen Geräten. Zurück kommst du nur mit einer neuen Einladung."
    override val orgGoneText = "Die Organisation hat deinen Zugang gesperrt oder entfernt. Der Eintrag verschwindet auf all deinen Geräten, mit den Kreisen und Kontakten dieser Organisation."
    override fun orgLeaveReason(org: String) = "$org verlassen"
    override fun orgLeft(org: String) = "Du hast $org verlassen."
    override val orgLeaveOffline = "Gerade keine Verbindung. Verlassen geht nur mit Verbindung zur Organisation."
    override val orgLeaveRejected = "Die Organisation hat das nicht angenommen. Prüfe die Uhrzeit auf diesem Gerät."
    override val sidePrivate = "Privat"
    override val sideRow = "Gehört zu"
    override val sideTitle = "Wohin gehört das?"
    override val sideFooter = "Es erscheint nur in dieser Ansicht. Die anderen merken davon nichts."
    override val sideSwitchTitle = "Profil wechseln"
    override val sideActive = "Gerade offen"
    override val orgsNoneFooter = "Gehörst du zu einer Firma, Feuerwehr oder Kommune mit anynear? Verknüpfe sie hier und wechsle dann zwischen Privat und Organisation."
    override val orgLinkRow = "Organisation verknüpfen"
    override val orgLinkHint = "QR-Code aus deiner Einladung scannen"
    override val orgLinkScanHelp = "Öffne den Link aus deiner Einladung am Computer und halte die Kamera auf den QR-Code dort."
}

internal object LoginTextsEn : LoginTexts {
    override fun title(service: String) = "Sign in to $service?"
    override val loading = "Loading sign-in …"
    override val nameLabel = "Your name there"
    override val nameHint = "This is how others see you there. 1 to 40 characters."
    override val pickNumber = "Tap the number shown on the page."
    override val footnote = "No password and no email address. The service only learns this name."
    override fun reason(service: String) = "Sign in to $service"
    override val confirming = "Confirming …"
    override fun done(service: String) = "You are signed in to $service. The page continues on its own."
    override val needsLock = "Set up a screen lock first (PIN, pattern or fingerprint)."
    override val wrongNumber = "That was not the number on the page. Start signing in there again."
    override val expired = "The sign-in has expired. Start it again on the page."
    override val rejected = "Signing in did not work. Check that the date and time on your phone are right."
    override val tooMany = "Too many tries. Wait a minute and try again."
    override val offline = "No connection right now. Try again in a moment."
    override val noChain = "Signing in does not work on this device right now. Restart anynear and try again."
    override val badName = "Your name there needs 1 to 40 characters."
    override val invalid = "This sign-in link does not work."
    override val notSetUp = "Set up anynear first. Then you can sign in."
    override fun linkTitle(org: String) = "Link with $org?"
    override fun linkAs(name: String, email: String) = if (email.isEmpty()) "You link as $name." else "You link as $name ($email)."
    override val linkFootnote = "Afterwards you sign in to this organization with anynear. It does not see your contacts or messages."
    override fun linkReason(org: String) = "Link with $org"
    override fun linkDone(org: String) = "You are linked with $org. The page continues on its own."
    override val linkedTitle = "Linked"
    override fun orgLine(org: String) = "As a member of $org"
    override val orgFootnote = "No password. The organization knows you as its member; it does not see your contacts or messages."
    override val orgRejected = "That did not work. Either anynear is not linked with this organization, or the date and time on your phone are wrong."
    override val orgsTitle = "Organizations"
    override val orgsFooter = "You are linked with these organizations and sign in there with anynear."
    override fun orgMember(name: String, email: String) = listOf(name, email).filter { it.isNotBlank() }.joinToString(" · ")
    override val orgGone = "No access any more"
    override val orgLeave = "Leave"
    override val orgRemove = "Remove"
    override fun orgLeaveTitle(org: String) = "Leave $org?"
    override val orgLeaveText = "After that you can no longer sign in there with anynear. Circles and contacts of this organization go away from the app, on all your devices. You only get back with a new invitation."
    override val orgGoneText = "The organization has locked or removed your access. The entry goes away on all your devices, with the circles and contacts of this organization."
    override fun orgLeaveReason(org: String) = "Leave $org"
    override fun orgLeft(org: String) = "You have left $org."
    override val orgLeaveOffline = "No connection right now. Leaving needs a connection to the organization."
    override val orgLeaveRejected = "The organization did not accept this. Check the time on this device."
    override val sidePrivate = "Private"
    override val sideRow = "Belongs to"
    override val sideTitle = "Where does this belong?"
    override val sideFooter = "It only shows in this view. The others do not notice."
    override val sideSwitchTitle = "Switch profile"
    override val sideActive = "Open now"
    override val orgsNoneFooter = "Are you part of a company, fire department or municipality that uses anynear? Link it here, then switch between private and organization."
    override val orgLinkRow = "Link an organization"
    override val orgLinkHint = "Scan the QR code from your invitation"
    override val orgLinkScanHelp = "Open the link from your invitation on a computer and point the camera at the QR code there."
}
